package com.hasnet.agendaya.aplicacion.comun;

import com.hasnet.agendaya.dominio.restaurante.Empresa;
import com.hasnet.agendaya.dominio.usuarios.Rol;
import java.util.Objects;

public record Acceso(Empresa empresa, Long idUsuario, String nombre, Rol rol, String huellaSesion) {

    public Acceso {
        Objects.requireNonNull(empresa, "empresa");
    }

    public static Acceso sistema(Empresa empresa) {
        return new Acceso(empresa, null, "HasNet", null, null);
    }

    public long idEmpresa() {
        return empresa.idEmpresa();
    }

    public boolean esSistema() {
        return idUsuario == null;
    }

    public boolean esAdministrador() {
        return esSistema() || rol == Rol.ADMIN;
    }

    public void exigirAdministrador() {
        if (!esAdministrador()) {
            throw new AccesoDenegado("Esta acción solo la puede hacer un administrador");
        }
    }

    public void exigirUsuario() {
        if (esSistema()) {
            throw new AccesoDenegado("Esta acción requiere iniciar sesión con un usuario");
        }
    }
}
