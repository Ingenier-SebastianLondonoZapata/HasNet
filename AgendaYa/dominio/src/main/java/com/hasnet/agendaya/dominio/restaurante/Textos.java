package com.hasnet.agendaya.dominio.restaurante;

final class Textos {

    private Textos() {
    }

    static String recortar(String texto, int maximo) {
        if (texto == null) {
            return null;
        }
        String limpio = texto.strip();
        if (limpio.isEmpty()) {
            return null;
        }
        return limpio.length() > maximo ? limpio.substring(0, maximo) : limpio;
    }
}
