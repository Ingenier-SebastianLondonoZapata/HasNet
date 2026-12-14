package com.hasnet.agendaya.aplicacion.usuarios.puertos.entrada;

import com.hasnet.agendaya.aplicacion.comun.Acceso;
import com.hasnet.agendaya.dominio.usuarios.Rol;
import com.hasnet.agendaya.dominio.usuarios.Usuario;
import java.util.List;

public interface GestionUsuarios {

    List<Usuario> listar(Acceso acceso);

    Usuario crear(Acceso acceso, NuevoUsuario nuevo);

    Usuario crearInicial(long idEmpresa, NuevoUsuario nuevo);

    Usuario actualizar(Acceso acceso, long idUsuario, CambioUsuario cambio);

    record NuevoUsuario(String usuario, String nombre, Rol rol, String clave) {
    }

    record CambioUsuario(String nombre, Rol rol, Boolean activo, String nuevaClave) {
    }
}
