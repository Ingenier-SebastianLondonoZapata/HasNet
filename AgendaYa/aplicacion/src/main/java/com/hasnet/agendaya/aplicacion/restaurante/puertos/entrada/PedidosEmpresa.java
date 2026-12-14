package com.hasnet.agendaya.aplicacion.restaurante.puertos.entrada;

import com.hasnet.agendaya.dominio.restaurante.Evento;
import com.hasnet.agendaya.dominio.restaurante.Pedido;
import java.util.List;

public interface PedidosEmpresa {

    List<EventoPedido> pendientes(long idEmpresa, int limite);

    List<Pedido> recientes(long idEmpresa, int horas);

    void confirmarEntrega(long idEmpresa, long idEvento);

    Pedido confirmar(long idEmpresa, long idPedido);

    Pedido rechazar(long idEmpresa, long idPedido);

    record EventoPedido(Evento evento, Pedido pedido) {
    }
}
