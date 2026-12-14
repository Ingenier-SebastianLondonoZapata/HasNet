package com.hasnet.agendaya.adaptadores.entrada.rest.empresa;

import com.hasnet.agendaya.aplicacion.restaurante.puertos.entrada.PedidosEmpresa;
import com.hasnet.agendaya.aplicacion.comun.Acceso;
import com.hasnet.agendaya.dominio.restaurante.LineaPedido;
import com.hasnet.agendaya.dominio.restaurante.Pedido;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/empresa")
public class PedidosEmpresaControlador {

    private final PedidosEmpresa pedidosEmpresa;

    public PedidosEmpresaControlador(PedidosEmpresa pedidosEmpresa) {
        this.pedidosEmpresa = pedidosEmpresa;
    }

    @GetMapping("/eventos")
    public List<EventoRespuesta> eventos(Acceso acceso, @RequestParam(defaultValue = "20") int limite) {
        return pedidosEmpresa.pendientes(acceso.idEmpresa(), limite).stream()
                .map(e -> new EventoRespuesta(e.evento().idEvento(), e.evento().tipo().name(),
                        e.evento().fechaCreacion(), e.pedido() == null ? null : PedidoRespuesta.de(e.pedido())))
                .toList();
    }

    @GetMapping("/pedidos")
    public List<PedidoRespuesta> recientes(Acceso acceso, @RequestParam(defaultValue = "12") int horas) {
        return pedidosEmpresa.recientes(acceso.idEmpresa(), horas).stream().map(PedidoRespuesta::de).toList();
    }

    @PostMapping("/eventos/{idEvento}/entregado")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void entregado(Acceso acceso, @PathVariable long idEvento) {
        pedidosEmpresa.confirmarEntrega(acceso.idEmpresa(), idEvento);
    }

    @PostMapping("/pedidos/{idPedido}/confirmar")
    public PedidoRespuesta confirmar(Acceso acceso, @PathVariable long idPedido) {
        return PedidoRespuesta.de(pedidosEmpresa.confirmar(acceso.idEmpresa(), idPedido));
    }

    @PostMapping("/pedidos/{idPedido}/rechazar")
    public PedidoRespuesta rechazar(Acceso acceso, @PathVariable long idPedido) {
        return PedidoRespuesta.de(pedidosEmpresa.rechazar(acceso.idEmpresa(), idPedido));
    }

    public record EventoRespuesta(long idEvento, String tipo, LocalDateTime fecha, PedidoRespuesta pedido) {
    }

    public record PedidoRespuesta(long idPedido, String tipo, String estado, String codigoMesa, String nombreMesa,
            String nombreCliente, String telefonoCliente, String observaciones, BigDecimal total,
            LocalDateTime fecha, List<LineaRespuesta> lineas) {

        static PedidoRespuesta de(Pedido pedido) {
            return new PedidoRespuesta(pedido.idPedido(), pedido.tipo().name(), pedido.estado().name(),
                    pedido.codigoMesa(), pedido.nombreMesa(), pedido.nombreCliente(), pedido.telefonoCliente(),
                    pedido.observaciones(), pedido.total(), pedido.fechaCreacion(),
                    pedido.lineas().stream().map(LineaRespuesta::de).toList());
        }
    }

    public record LineaRespuesta(String codigo, String nombre, int cantidad, BigDecimal precioUnitario,
            String observacion) {

        static LineaRespuesta de(LineaPedido linea) {
            return new LineaRespuesta(linea.codigo(), linea.nombre(), linea.cantidad(), linea.precioUnitario(),
                    linea.observacion());
        }
    }
}
