package huerto.reserva;

/** Se lanza cuando no hay conexiones libres después de esperar el tiempo máximo. */
public class ReservaAgotadaException extends RuntimeException {

    public ReservaAgotadaException(String mensaje) {
        super(mensaje);
    }
}
