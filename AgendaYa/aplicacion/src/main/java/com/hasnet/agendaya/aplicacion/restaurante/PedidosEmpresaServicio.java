package com.hasnet.agendaya.aplicacion.restaurante;

import com.hasnet.agendaya.aplicacion.comun.NoEncontrado;
import com.hasnet.agendaya.aplicacion.comun.puertos.salida.Transacciones;
import com.hasnet.agendaya.aplicacion.restaurante.puertos.entrada.PedidosEmpresa;
import com.hasnet.agendaya.aplicacion.restaurante.puertos.salida.RepositorioEventos;
import com.hasnet.agendaya.aplicacion.restaurante.puertos.salida.RepositorioPedidos;
import com.hasnet.agendaya.dominio.restaurante.Evento;
import com.hasnet.agendaya.dominio.restaurante.Pedido;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.UnaryOperator;

public class PedidosEmpresaServicio implements PedidosEmpresa {

    public static final int LIMITE_MAXIMO = 50;
    public static final int HORAS_MAXIMAS = 72;
    public static final int PEDIDOS_RECIENTES_MAXIMOS = 100;

    private final RepositorioPedidos pedidos;
    private final RepositorioEventos eventos;
    private final Transacciones transacciones;
    private final Clock reloj;

    public PedidosEmpresaServicio(RepositorioPedidos pedidos, RepositorioEventos eventos, Transacciones transacciones,
            Clock reloj) {
        this.pedidos = Objects.requireNonNull(pedidos);
        this.eventos = Objects.requireNonNull(eventos);
        this.transacciones = Objects.requireNonNull(transacciones);
        this.reloj = Objects.requireNonNull(reloj);
    }

    @Override
    public List<EventoPedido> pendientes(long idEmpresa, int limite) {
        int tope = Math.max(1, Math.min(limite, LIMITE_MAXIMO));
        List<EventoPedido> resultado = new ArrayList<>();
        for (Evento evento : eventos.pendientes(idEmpresa, tope)) {
            Pedido pedido = pedidos.porId(idEmpresa, evento.idReferencia()).orElse(null);
            resultado.add(new EventoPedido(evento, pedido));
        }
        return resultado;
    }

    @Override
    public List<Pedido> recientes(long idEmpresa, int horas) {
        int ventana = Math.max(1, Math.min(horas, HORAS_MAXIMAS));
        return pedidos.recientes(idEmpresa, LocalDateTime.now(reloj).minusHours(ventana), PEDIDOS_RECIENTES_MAXIMOS);
    }

    @Override
    public void confirmarEntrega(long idEmpresa, long idEvento) {
        if (!eventos.marcarEntregado(idEmpresa, idEvento, LocalDateTime.now(reloj))) {
            throw new NoEncontrado("No existe el evento pendiente " + idEvento);
        }
    }

    @Override
    public Pedido confirmar(long idEmpresa, long idPedido) {
        return cambiar(idEmpresa, idPedido, Pedido::confirmar);
    }

    @Override
    public Pedido rechazar(long idEmpresa, long idPedido) {
        return cambiar(idEmpresa, idPedido, Pedido::rechazar);
    }

    private Pedido cambiar(long idEmpresa, long idPedido, UnaryOperator<Pedido> accion) {
        return transacciones.ejecutar(() -> {
            Pedido actual = pedidos.porId(idEmpresa, idPedido)
                    .orElseThrow(() -> new NoEncontrado("No existe el pedido " + idPedido));
            Pedido nuevo = accion.apply(actual);
            if (nuevo.estado() != actual.estado()) {
                pedidos.actualizarEstado(idPedido, nuevo.estado());
            }
            return nuevo;
        });
    }
}
