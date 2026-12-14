package com.hasnet.agendaya.aplicacion.usuarios.puertos.salida;

import com.hasnet.agendaya.dominio.usuarios.Usuario;
import java.util.List;
import java.util.Optional;

public interface RepositorioUsuarios {

    Optional<Usuario> porUsuario(String usuario);

    Optional<Usuario> porId(long idUsuario);

    List<Usuario> listar(long idEmpresa);

    long insertar(Usuario usuario);

    void actualizar(Usuario usuario);
}
