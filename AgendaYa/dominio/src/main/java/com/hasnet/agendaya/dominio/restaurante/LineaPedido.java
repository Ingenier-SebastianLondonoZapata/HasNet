package com.hasnet.agendaya.dominio.restaurante;

import com.hasnet.agendaya.dominio.comun.ReglaNegocioException;
import java.math.BigDecimal;
import java.util.Objects;

public record LineaPedido(
        long idProductoMenu,
        String codigo,
        String nombre,
        int cantidad,
        BigDecimal precioUnitario,
        String observacion) {

    public static final int CANTIDAD_MAXIMA = 50;
    public static final int LONGITUD_OBSERVACION = 250;

    public LineaPedido {
        Objects.requireNonNull(codigo, "codigo");
        Objects.requireNonNull(nombre, "nombre");
        Objects.requireNonNull(precioUnitario, "precioUnitario");
        if (cantidad < 1 || cantidad > CANTIDAD_MAXIMA) {
            throw new ReglaNegocioException("La cantidad de " + nombre + " debe estar entre 1 y " + CANTIDAD_MAXIMA);
        }
        observacion = Textos.recortar(observacion, LONGITUD_OBSERVACION);
    }

    public static LineaPedido de(ProductoMenu producto, int cantidad, String observacion) {
        if (!producto.disponible()) {
            throw new ReglaNegocioException("El producto " + producto.nombre() + " no está disponible");
        }
        return new LineaPedido(producto.idProductoMenu(), producto.codigo(), producto.nombre(), cantidad,
                producto.precio(), observacion);
    }

    public BigDecimal subtotal() {
        return precioUnitario.multiply(BigDecimal.valueOf(cantidad));
    }
}
