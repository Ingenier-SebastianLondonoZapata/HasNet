package com.hasnet.agendaya.dominio.usuarios;

import com.hasnet.agendaya.dominio.comun.ReglaNegocioException;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Locale;
import java.util.Objects;
import java.util.regex.Pattern;

public record Usuario(
        Long idUsuario,
        long idEmpresa,
        String usuario,
        String nombre,
        Rol rol,
        String hashClave,
        boolean activo,
        int intentosFallidos,
        LocalDateTime bloqueadoHasta,
        LocalDateTime ultimoIngreso) {

    public static final int INTENTOS_MAXIMOS = 5;
    public static final Duration BLOQUEO = Duration.ofMinutes(15);
    public static final int CLAVE_MINIMA = 8;
    public static final int CLAVE_MAXIMA = 128;
    private static final Pattern FORMATO_USUARIO = Pattern.compile("[a-z0-9][a-z0-9._-]{2,59}");

    public Usuario {
        Objects.requireNonNull(usuario, "usuario");
        Objects.requireNonNull(nombre, "nombre");
        Objects.requireNonNull(rol, "rol");
        Objects.requireNonNull(hashClave, "hashClave");
    }

    public static String normalizarUsuario(String usuario) {
        String limpio = usuario == null ? "" : usuario.strip().toLowerCase(Locale.ROOT);
        if (!FORMATO_USUARIO.matcher(limpio).matches()) {
            throw new ReglaNegocioException(
                    "El usuario debe tener de 3 a 60 caracteres: minúsculas, números, punto, guion o guion bajo");
        }
        return limpio;
    }

    public static String normalizarNombre(String nombre) {
        if (nombre == null || nombre.isBlank()) {
            throw new ReglaNegocioException("El nombre es obligatorio");
        }
        String limpio = nombre.strip();
        if (limpio.length() > 100) {
            throw new ReglaNegocioException("El nombre admite máximo 100 caracteres");
        }
        return limpio;
    }

    public static void validarClave(String clave) {
        if (clave == null || clave.length() < CLAVE_MINIMA) {
            throw new ReglaNegocioException("La contraseña debe tener al menos " + CLAVE_MINIMA + " caracteres");
        }
        if (clave.length() > CLAVE_MAXIMA) {
            throw new ReglaNegocioException("La contraseña admite máximo " + CLAVE_MAXIMA + " caracteres");
        }
        if (clave.isBlank()) {
            throw new ReglaNegocioException("La contraseña no puede ser solo espacios");
        }
    }

    public boolean bloqueado(LocalDateTime ahora) {
        return bloqueadoHasta != null && ahora.isBefore(bloqueadoHasta);
    }

    public Usuario conFallo(LocalDateTime ahora) {
        int intentos = intentosFallidos + 1;
        if (intentos >= INTENTOS_MAXIMOS) {
            return new Usuario(idUsuario, idEmpresa, usuario, nombre, rol, hashClave, activo, 0, ahora.plus(BLOQUEO),
                    ultimoIngreso);
        }
        return new Usuario(idUsuario, idEmpresa, usuario, nombre, rol, hashClave, activo, intentos, bloqueadoHasta,
                ultimoIngreso);
    }

    public Usuario conIngreso(LocalDateTime ahora) {
        return new Usuario(idUsuario, idEmpresa, usuario, nombre, rol, hashClave, activo, 0, null, ahora);
    }

    public Usuario conDatos(String nuevoNombre, Rol nuevoRol, boolean nuevoActivo) {
        return new Usuario(idUsuario, idEmpresa, usuario, nuevoNombre, nuevoRol, hashClave, nuevoActivo,
                intentosFallidos, bloqueadoHasta, ultimoIngreso);
    }

    public Usuario conClave(String nuevoHash) {
        return new Usuario(idUsuario, idEmpresa, usuario, nombre, rol, nuevoHash, activo, 0, null, ultimoIngreso);
    }
}
