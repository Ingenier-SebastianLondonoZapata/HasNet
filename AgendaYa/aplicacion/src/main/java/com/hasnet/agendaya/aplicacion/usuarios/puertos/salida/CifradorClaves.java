package com.hasnet.agendaya.aplicacion.usuarios.puertos.salida;

public interface CifradorClaves {

    String cifrar(String clave);

    boolean verificar(String clave, String hash);
}
