package com.hasnet.agendaya.aplicacion.restaurante.puertos.entrada;

import com.hasnet.agendaya.dominio.restaurante.EstadoPedido;
import com.hasnet.agendaya.dominio.restaurante.Pedido;
import com.hasnet.agendaya.dominio.restaurante.ProductoMenu;
import com.hasnet.agendaya.dominio.restaurante.TipoPedido;
import java.math.BigDecimal;
import java.util.List;

public interface PedidosPublicos {

    MenuPublico menuDeMesa(String tokenMesa);

    MenuPublico menuGeneral(String tokenEmpresa);

    PedidoRegistrado crear(NuevoPedido nuevoPedido);

    Pedido seguimiento(String tokenSeguimiento);

    record MenuPublico(String nombreEmpresa, String nombreMesa, TipoPedido tipo, List<CategoriaMenu> categorias) {
    }

    record CategoriaMenu(String nombre, List<ProductoMenu> productos) {
    }

    record ItemPedido(Long idProductoMenu, Integer cantidad, String observacion) {
    }

    record NuevoPedido(String tokenMesa, String tokenEmpresa, List<ItemPedido> items, String nombreCliente,
            String telefonoCliente, String observaciones, String origen) {
    }

    record PedidoRegistrado(String tokenSeguimiento, EstadoPedido estado, BigDecimal total) {
    }
}
