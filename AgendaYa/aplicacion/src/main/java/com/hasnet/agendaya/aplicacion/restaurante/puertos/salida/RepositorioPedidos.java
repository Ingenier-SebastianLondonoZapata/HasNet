package com.hasnet.agendaya.aplicacion.restaurante.puertos.salida;

import com.hasnet.agendaya.dominio.restaurante.EstadoPedido;
import com.hasnet.agendaya.dominio.restaurante.Pedido;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface RepositorioPedidos {

    long guardar(Pedido pedido);

    Optional<Pedido> porId(long idEmpresa, long idPedido);

    Optional<Pedido> porTokenSeguimiento(String token);

    List<Pedido> recientes(long idEmpresa, LocalDateTime desde, int limite);

    void actualizarEstado(long idPedido, EstadoPedido estado);
}
