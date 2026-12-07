package huerto.reserva;

import huerto.recursos.ConexionBD;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.Semaphore;
import java.util.concurrent.TimeUnit;

/**
 * OBJECT POOL: reserva controlada de conexiones.
 *
 * - Capacidad máxima fija: nunca existen más de "capacidad" conexiones.
 * - Las conexiones se crean bajo demanda y luego se reutilizan.
 * - Exclusión: una conexión sale de "libres" y entra en "enUso" hasta que se devuelve,
 *   así no puede entregarse a dos consumidores a la vez.
 * - POLÍTICA DE AGOTAMIENTO: si no hay conexiones libres, el consumidor ESPERA hasta
 *   "esperaMaximaMs"; si pasa ese tiempo, se lanza ReservaAgotadaException.
 */
public class ReservaConexiones {

    private final int capacidad;
    private final long esperaMaximaMs;
    private final Semaphore permisos;                       // cuenta las conexiones disponibles
    private final Deque<ConexionBD> libres = new ArrayDeque<>();
    private final Set<ConexionBD> enUso = new HashSet<>();
    private int creadas = 0;

    public ReservaConexiones(int capacidad, long esperaMaximaMs) {
        if (capacidad <= 0) {
            throw new IllegalArgumentException("La capacidad debe ser mayor que cero");
        }
        if (esperaMaximaMs < 0) {
            throw new IllegalArgumentException("La espera máxima no puede ser negativa");
        }
        this.capacidad = capacidad;
        this.esperaMaximaMs = esperaMaximaMs;
        this.permisos = new Semaphore(capacidad, true);
    }

    public ConexionBD adquirir() {
        boolean obtenido;
        try {
            obtenido = permisos.tryAcquire(esperaMaximaMs, TimeUnit.MILLISECONDS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new ReservaAgotadaException("La espera de una conexión fue interrumpida");
        }
        if (!obtenido) {
            throw new ReservaAgotadaException("Reserva agotada: las " + capacidad
                    + " conexiones están en uso (se esperó " + esperaMaximaMs + " ms)");
        }

        ConexionBD conexion;
        int numeroNuevo = 0;
        synchronized (this) {
            conexion = libres.pollFirst();
            if (conexion == null) {
                numeroNuevo = ++creadas;
            }
        }
        if (conexion == null) {
            try {
                conexion = new ConexionBD(numeroNuevo);   // creación costosa, fuera del bloqueo
            } catch (RuntimeException e) {
                synchronized (this) {
                    creadas--;
                }
                permisos.release();
                throw e;
            }
        }
        synchronized (this) {
            enUso.add(conexion);
        }
        conexion.registrarUso();
        return conexion;
    }

    public void devolver(ConexionBD conexion) {
        synchronized (this) {
            if (!enUso.remove(conexion)) {
                throw new IllegalStateException("La conexión no está en uso o no pertenece a esta reserva");
            }
            libres.addLast(conexion);
        }
        permisos.release();
    }

    public int capacidad() {
        return capacidad;
    }

    public int disponibles() {
        return permisos.availablePermits();
    }

    public synchronized int enUso() {
        return enUso.size();
    }

    public synchronized int creadas() {
        return creadas;
    }
}
