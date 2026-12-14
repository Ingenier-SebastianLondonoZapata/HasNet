package com.hasnet.agendaya.aplicacion.comun;

public class NoAutenticado extends RuntimeException {

    public NoAutenticado(String mensaje) {
        super(mensaje);
    }
}
