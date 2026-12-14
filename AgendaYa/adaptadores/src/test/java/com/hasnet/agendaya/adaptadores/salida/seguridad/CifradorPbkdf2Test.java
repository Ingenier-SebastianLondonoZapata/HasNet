package com.hasnet.agendaya.adaptadores.salida.seguridad;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class CifradorPbkdf2Test {

    private final CifradorPbkdf2 cifrador = new CifradorPbkdf2();

    @Test
    void verificaLaClaveCorrectaYUsaSalDistinta() {
        String hash = cifrador.cifrar("clave-segura ñ");

        assertTrue(hash.startsWith("pbkdf2-sha256$310000$"));
        assertTrue(cifrador.verificar("clave-segura ñ", hash));
        assertFalse(cifrador.verificar("clave-segura", hash));
        assertNotEquals(hash, cifrador.cifrar("clave-segura ñ"));
    }

    @Test
    void rechazaHashesMalFormados() {
        assertFalse(cifrador.verificar("x", null));
        assertFalse(cifrador.verificar("x", "texto-plano"));
        assertFalse(cifrador.verificar("x", "pbkdf2-sha256$abc$$"));
    }
}
