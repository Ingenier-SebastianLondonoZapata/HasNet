package com.hasnet.agendaya.dominio.restaurante;

import java.util.Objects;

public record Mesa(
        Long idMesa,
        long idEmpresa,
        String codigoExterno,
        String nombre,
        String ubicacion,
        String token,
        boolean activa) {

    public Mesa {
        Objects.requireNonNull(nombre, "nombre");
        Objects.requireNonNull(token, "token");
    }
}
