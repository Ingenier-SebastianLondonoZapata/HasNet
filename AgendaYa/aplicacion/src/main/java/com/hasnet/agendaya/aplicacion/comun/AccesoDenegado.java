package com.hasnet.agendaya.aplicacion.comun;

public class AccesoDenegado extends RuntimeException {

    public AccesoDenegado(String mensaje) {
        super(mensaje);
    }
}
