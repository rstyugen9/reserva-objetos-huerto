package huerto;

import huerto.aplicacion.ServicioReportes;
import huerto.recursos.ConexionBD;
import huerto.reserva.ReservaAgotadaException;
import huerto.reserva.ReservaConexiones;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

/** Demuestra adquisición, agotamiento, devolución, reutilización y uso concurrente. */
public class Main {

    public static void main(String[] args) throws InterruptedException {
        ReservaConexiones reserva = new ReservaConexiones(2, 500);
        System.out.println("Reserva creada: capacidad " + reserva.capacidad()
                + ", espera máxima 500 ms\n");

        System.out.println("=== 1. Adquisición ===");
        ConexionBD a = reserva.adquirir();
        System.out.println("Consumidor A obtuvo la conexión #" + a.id());
        ConexionBD b = reserva.adquirir();
        System.out.println("Consumidor B obtuvo la conexión #" + b.id());
        mostrarEstado(reserva);

        System.out.println("\n=== 2. Política de agotamiento ===");
        System.out.println("Consumidor C pide una conexión (no hay libres, espera 500 ms)...");
        try {
            reserva.adquirir();
        } catch (ReservaAgotadaException e) {
            System.out.println("Rechazado: " + e.getMessage());
        }

        System.out.println("\n=== 3. Devolución y reutilización ===");
        reserva.devolver(a);
        System.out.println("Consumidor A devolvió la conexión #" + a.id());
        ConexionBD c = reserva.adquirir();
        System.out.println("Consumidor C obtuvo la conexión #" + c.id()
                + " (veces usada: " + c.vecesUsada() + ", ¿reutilizada?: " + (c == a ? "sí" : "no") + ")");
        System.out.println("Conexiones creadas en total: " + reserva.creadas());
        mostrarEstado(reserva);

        System.out.println("\n=== 4. Devolución inválida ===");
        reserva.devolver(b);
        try {
            reserva.devolver(b);
        } catch (IllegalStateException e) {
            System.out.println("Rechazado: " + e.getMessage());
        }
        reserva.devolver(c);
        mostrarEstado(reserva);

        System.out.println("\n=== 5. Consumidores concurrentes (5 reportes, 2 conexiones) ===");
        ReservaConexiones reservaConcurrente = new ReservaConexiones(2, 5000);
        ServicioReportes servicio = new ServicioReportes(reservaConcurrente);
        AtomicInteger generados = new AtomicInteger();
        AtomicInteger conflictos = new AtomicInteger();
        List<Thread> hilos = new ArrayList<>();
        for (int i = 1; i <= 5; i++) {
            final int numero = i;
            Thread hilo = new Thread(() -> {
                try {
                    String resultado = servicio.generarReporte("Ventas " + numero);
                    generados.incrementAndGet();
                    System.out.println("Consumidor-" + numero + ": " + resultado);
                } catch (IllegalStateException e) {
                    conflictos.incrementAndGet();
                    System.out.println("Consumidor-" + numero + ": CONFLICTO " + e.getMessage());
                } catch (ReservaAgotadaException e) {
                    System.out.println("Consumidor-" + numero + ": " + e.getMessage());
                }
            });
            hilos.add(hilo);
            hilo.start();
        }
        for (Thread hilo : hilos) {
            hilo.join();
        }
        System.out.println("Reportes generados: " + generados.get()
                + " | conflictos de exclusividad: " + conflictos.get()
                + " | conexiones creadas: " + reservaConcurrente.creadas()
                + " (capacidad " + reservaConcurrente.capacidad() + ")");
    }

    private static void mostrarEstado(ReservaConexiones reserva) {
        System.out.println("Estado -> en uso: " + reserva.enUso()
                + ", disponibles: " + reserva.disponibles() + ", capacidad: " + reserva.capacidad());
    }
}
