package com.hasnet.agendaya.dominio.usuarios;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.hasnet.agendaya.dominio.comun.ReglaNegocioException;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;

class UsuarioTest {

    private static final LocalDateTime AHORA = LocalDateTime.of(2026, 12, 13, 12, 0);

    @Test
    void normalizaYValidaUsuario() {
        assertEquals("arepas.admin", Usuario.normalizarUsuario("  Arepas.Admin "));
        assertThrows(ReglaNegocioException.class, () -> Usuario.normalizarUsuario("ab"));
        assertThrows(ReglaNegocioException.class, () -> Usuario.normalizarUsuario("con espacio"));
        assertThrows(ReglaNegocioException.class, () -> Usuario.validarClave("corta"));
    }

    @Test
    void bloqueaTrasCincoFallosYSeLiberaConElTiempo() {
        Usuario usuario = new Usuario(1L, 1L, "ana", "Ana", Rol.MESERO, "h", true, 0, null, null);
        for (int i = 0; i < Usuario.INTENTOS_MAXIMOS; i++) {
            assertFalse(usuario.bloqueado(AHORA));
            usuario = usuario.conFallo(AHORA);
        }
        assertTrue(usuario.bloqueado(AHORA.plusMinutes(14)));
        assertFalse(usuario.bloqueado(AHORA.plusMinutes(15)));
        Usuario ingreso = usuario.conIngreso(AHORA.plusMinutes(20));
        assertEquals(0, ingreso.intentosFallidos());
        assertEquals(AHORA.plusMinutes(20), ingreso.ultimoIngreso());
    }
}
