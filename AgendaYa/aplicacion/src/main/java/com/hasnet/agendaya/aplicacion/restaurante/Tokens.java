package com.hasnet.agendaya.aplicacion.restaurante;

import java.util.regex.Pattern;

final class Tokens {

    private static final Pattern FORMATO = Pattern.compile("[0-9a-f]{32}");

    private Tokens() {
    }

    static boolean valido(String token) {
        return token != null && FORMATO.matcher(token).matches();
    }
}
