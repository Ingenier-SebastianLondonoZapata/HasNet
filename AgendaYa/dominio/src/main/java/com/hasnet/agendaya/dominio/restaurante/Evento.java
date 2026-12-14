package com.hasnet.agendaya.dominio.restaurante;

import java.time.LocalDateTime;
import java.util.Objects;

public record Evento(Long idEvento, long idEmpresa, TipoEvento tipo, long idReferencia, LocalDateTime fechaCreacion) {

    public Evento {
        Objects.requireNonNull(tipo, "tipo");
        Objects.requireNonNull(fechaCreacion, "fechaCreacion");
    }

    public static Evento pedidoCreado(Pedido pedido) {
        return new Evento(null, pedido.idEmpresa(), TipoEvento.PEDIDO_CREADO, pedido.idPedido(), pedido.fechaCreacion());
    }
}
