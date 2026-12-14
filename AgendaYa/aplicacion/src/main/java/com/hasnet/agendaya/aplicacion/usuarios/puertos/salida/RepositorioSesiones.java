package com.hasnet.agendaya.aplicacion.usuarios.puertos.salida;

import java.time.LocalDateTime;
import java.util.Optional;

public interface RepositorioSesiones {

    void crear(String huella, long idUsuario, LocalDateTime creada, LocalDateTime expira);

    Optional<SesionGuardada> porHuella(String huella);

    void eliminar(String huella);

    void eliminarDeUsuario(long idUsuario, String huellaConservada);

    void eliminarVencidas(LocalDateTime ahora);

    record SesionGuardada(long idUsuario, LocalDateTime expira) {
    }
}
