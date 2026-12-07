package huerto.aplicacion;

import huerto.recursos.ConexionBD;
import huerto.reserva.ReservaConexiones;

/**
 * CONSUMIDOR de la reserva. Adquiere una conexión, la usa y SIEMPRE la devuelve (finally).
 */
public class ServicioReportes {

    private final ReservaConexiones reserva;

    public ServicioReportes(ReservaConexiones reserva) {
        this.reserva = reserva;
    }

    public String generarReporte(String nombreReporte) {
        ConexionBD conexion = reserva.adquirir();
        try {
            return conexion.ejecutarConsulta("reporte \"" + nombreReporte + "\"");
        } finally {
            reserva.devolver(conexion);
        }
    }
}
