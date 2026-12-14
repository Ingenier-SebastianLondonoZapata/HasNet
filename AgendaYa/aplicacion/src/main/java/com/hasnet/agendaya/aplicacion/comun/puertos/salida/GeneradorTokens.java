package com.hasnet.agendaya.aplicacion.comun.puertos.salida;

public interface GeneradorTokens {

    String nuevoToken();

    String nuevaClave();

    String huella(String clave);
}
