package com.hasnet.agendaya.aplicacion.licencia;

public class LicenciaNoEncontrada extends RuntimeException {

    public LicenciaNoEncontrada(String idCliente) {
        super("No se encontró el registro de pago pendiente del cliente " + idCliente);
    }
}
