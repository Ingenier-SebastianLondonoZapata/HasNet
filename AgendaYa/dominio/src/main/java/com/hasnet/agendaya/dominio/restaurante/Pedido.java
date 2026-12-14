package com.hasnet.agendaya.dominio.restaurante;

import com.hasnet.agendaya.dominio.comun.ReglaNegocioException;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

public record Pedido(
        Long idPedido,
        long idEmpresa,
        Long idMesa,
        String codigoMesa,
        String nombreMesa,
        TipoPedido tipo,
        EstadoPedido estado,
        String nombreCliente,
        String telefonoCliente,
        String observaciones,
        List<LineaPedido> lineas,
        BigDecimal total,
        String tokenSeguimiento,
        LocalDateTime fechaCreacion) {

    public static final int LINEAS_MAXIMAS = 30;
    private static final int LONGITUD_NOMBRE = 150;
    private static final int LONGITUD_TELEFONO = 30;
    private static final int LONGITUD_OBSERVACIONES = 500;

    public Pedido {
        Objects.requireNonNull(tipo, "tipo");
        Objects.requireNonNull(estado, "estado");
        Objects.requireNonNull(tokenSeguimiento, "tokenSeguimiento");
        Objects.requireNonNull(fechaCreacion, "fechaCreacion");
        lineas = List.copyOf(lineas);
    }

    public static Pedido nuevo(Empresa empresa, Mesa mesa, List<LineaPedido> lineas, String nombreCliente,
            String telefonoCliente, String observaciones, String tokenSeguimiento, LocalDateTime fecha) {
        if (!empresa.activa()) {
            throw new ReglaNegocioException("La empresa no está recibiendo pedidos");
        }
        if (lineas == null || lineas.isEmpty()) {
            throw new ReglaNegocioException("El pedido debe tener al menos un producto");
        }
        if (lineas.size() > LINEAS_MAXIMAS) {
            throw new ReglaNegocioException("El pedido no puede tener más de " + LINEAS_MAXIMAS + " productos distintos");
        }
        String nombre = Textos.recortar(nombreCliente, LONGITUD_NOMBRE);
        String telefono = Textos.recortar(telefonoCliente, LONGITUD_TELEFONO);
        TipoPedido tipo;
        if (mesa != null) {
            if (!mesa.activa() || mesa.idEmpresa() != empresa.idEmpresa()) {
                throw new ReglaNegocioException("La mesa no está disponible para pedidos");
            }
            tipo = TipoPedido.MESA;
        } else {
            if (nombre == null || telefono == null) {
                throw new ReglaNegocioException("Para un pedido general se requiere nombre y teléfono");
            }
            tipo = TipoPedido.GENERAL;
        }
        BigDecimal total = lineas.stream().map(LineaPedido::subtotal).reduce(BigDecimal.ZERO, BigDecimal::add);
        return new Pedido(null, empresa.idEmpresa(), mesa == null ? null : mesa.idMesa(), mesa == null ? null : mesa.codigoExterno(),
                mesa == null ? null : mesa.nombre(), tipo, EstadoPedido.POR_CONFIRMAR, nombre, telefono,
                Textos.recortar(observaciones, LONGITUD_OBSERVACIONES), lineas, total, tokenSeguimiento, fecha);
    }

    public Pedido confirmar() {
        return cambiarEstado(EstadoPedido.CONFIRMADO);
    }

    public Pedido rechazar() {
        return cambiarEstado(EstadoPedido.RECHAZADO);
    }

    private Pedido cambiarEstado(EstadoPedido nuevo) {
        if (estado == nuevo) {
            return this;
        }
        if (estado != EstadoPedido.POR_CONFIRMAR) {
            throw new ReglaNegocioException("El pedido ya fue " + estado.name().toLowerCase().replace('_', ' '));
        }
        return new Pedido(idPedido, idEmpresa, idMesa, codigoMesa, nombreMesa, tipo, nuevo, nombreCliente, telefonoCliente,
                observaciones, lineas, total, tokenSeguimiento, fechaCreacion);
    }

    public Pedido conId(long id) {
        return new Pedido(id, idEmpresa, idMesa, codigoMesa, nombreMesa, tipo, estado, nombreCliente, telefonoCliente,
                observaciones, lineas, total, tokenSeguimiento, fechaCreacion);
    }
}
