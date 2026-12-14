package com.hasnet.agendaya.adaptadores.entrada.rest.publico;

import com.hasnet.agendaya.aplicacion.restaurante.puertos.entrada.PedidosPublicos;
import com.hasnet.agendaya.aplicacion.restaurante.puertos.entrada.PedidosPublicos.ItemPedido;
import com.hasnet.agendaya.aplicacion.restaurante.puertos.entrada.PedidosPublicos.MenuPublico;
import com.hasnet.agendaya.aplicacion.restaurante.puertos.entrada.PedidosPublicos.NuevoPedido;
import com.hasnet.agendaya.aplicacion.restaurante.puertos.entrada.PedidosPublicos.PedidoRegistrado;
import com.hasnet.agendaya.dominio.restaurante.Pedido;
import com.hasnet.agendaya.dominio.restaurante.ProductoMenu;
import jakarta.servlet.http.HttpServletRequest;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/publico")
public class PublicoControlador {

    private final PedidosPublicos pedidosPublicos;

    public PublicoControlador(PedidosPublicos pedidosPublicos) {
        this.pedidosPublicos = pedidosPublicos;
    }

    @GetMapping("/mesas/{token}/menu")
    public MenuRespuesta menuMesa(@PathVariable String token) {
        return MenuRespuesta.de(pedidosPublicos.menuDeMesa(token));
    }

    @GetMapping("/restaurantes/{token}/menu")
    public MenuRespuesta menuGeneral(@PathVariable String token) {
        return MenuRespuesta.de(pedidosPublicos.menuGeneral(token));
    }

    @PostMapping("/pedidos")
    @ResponseStatus(HttpStatus.CREATED)
    public PedidoRegistrado crear(@RequestBody SolicitudPedido solicitud, HttpServletRequest peticion) {
        return pedidosPublicos.crear(new NuevoPedido(solicitud.tokenMesa(), solicitud.tokenEmpresa(), solicitud.items(),
                solicitud.nombreCliente(), solicitud.telefonoCliente(), solicitud.observaciones(),
                peticion.getRemoteAddr()));
    }

    @GetMapping("/pedidos/{token}")
    public SeguimientoRespuesta seguimiento(@PathVariable String token) {
        return SeguimientoRespuesta.de(pedidosPublicos.seguimiento(token));
    }

    public record SolicitudPedido(String tokenMesa, String tokenEmpresa, List<ItemPedido> items, String nombreCliente,
            String telefonoCliente, String observaciones) {
    }

    public record MenuRespuesta(String nombreEmpresa, String nombreMesa, String tipo, List<CategoriaRespuesta> categorias) {

        static MenuRespuesta de(MenuPublico menu) {
            return new MenuRespuesta(menu.nombreEmpresa(), menu.nombreMesa(), menu.tipo().name(),
                    menu.categorias().stream()
                            .map(c -> new CategoriaRespuesta(c.nombre(),
                                    c.productos().stream().map(ProductoRespuesta::de).toList()))
                            .toList());
        }
    }

    public record CategoriaRespuesta(String nombre, List<ProductoRespuesta> productos) {
    }

    public record ProductoRespuesta(long id, String nombre, String descripcion, BigDecimal precio, String imagenUrl) {

        static ProductoRespuesta de(ProductoMenu producto) {
            return new ProductoRespuesta(producto.idProductoMenu(), producto.nombre(), producto.descripcion(),
                    producto.precio(), producto.imagenUrl());
        }
    }

    public record SeguimientoRespuesta(String estado, String mesa, BigDecimal total, LocalDateTime fecha,
            List<LineaSeguimiento> lineas) {

        static SeguimientoRespuesta de(Pedido pedido) {
            return new SeguimientoRespuesta(pedido.estado().name(), pedido.nombreMesa(), pedido.total(),
                    pedido.fechaCreacion(),
                    pedido.lineas().stream()
                            .map(l -> new LineaSeguimiento(l.nombre(), l.cantidad(), l.precioUnitario(), l.observacion()))
                            .toList());
        }
    }

    public record LineaSeguimiento(String nombre, int cantidad, BigDecimal precioUnitario, String observacion) {
    }
}
