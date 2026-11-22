package Procesos.Inventario.Servicio;

public class AnulacionArmadoNoPermitidaException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public AnulacionArmadoNoPermitidaException(String mensaje) {
        super(mensaje);
    }
}
