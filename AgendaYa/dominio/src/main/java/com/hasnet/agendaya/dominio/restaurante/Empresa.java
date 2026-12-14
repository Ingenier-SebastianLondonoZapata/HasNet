package com.hasnet.agendaya.dominio.restaurante;

import java.util.Objects;

public record Empresa(
        Long idEmpresa,
        String idCliente,
        String nit,
        String nombre,
        String slug,
        String tokenPedidos,
        boolean usaHasNet,
        boolean activa) {

    public Empresa {
        Objects.requireNonNull(idCliente, "idCliente");
        Objects.requireNonNull(nombre, "nombre");
        Objects.requireNonNull(tokenPedidos, "tokenPedidos");
    }
}
