package huerto.recursos;

import java.util.concurrent.atomic.AtomicInteger;

/**
 * RECURSO REUTILIZABLE: simula una conexión a la base de datos de Sabor del Huerto.
 * Crearla es costoso (se simula con una espera), por eso conviene reutilizarla.
 */
public class ConexionBD {

    private final int id;
    private int vecesUsada = 0;
    private final AtomicInteger usuariosSimultaneos = new AtomicInteger();

    public ConexionBD(int id) {
        this.id = id;
        System.out.println("  [creando conexión #" + id + " – operación costosa...]");
        dormir(300);
    }

    public String ejecutarConsulta(String consulta) {
        // Si dos consumidores usaran la misma conexión a la vez, se detecta aquí
        if (usuariosSimultaneos.incrementAndGet() > 1) {
            usuariosSimultaneos.decrementAndGet();
            throw new IllegalStateException("La conexión #" + id + " está siendo usada por más de un consumidor");
        }
        try {
            dormir(300);
            return "Conexión #" + id + " ejecutó: " + consulta;
        } finally {
            usuariosSimultaneos.decrementAndGet();
        }
    }

    public void registrarUso() {
        vecesUsada++;
    }

    public int id() {
        return id;
    }

    public int vecesUsada() {
        return vecesUsada;
    }

    private static void dormir(long milisegundos) {
        try {
            Thread.sleep(milisegundos);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Operación interrumpida", e);
        }
    }
}
