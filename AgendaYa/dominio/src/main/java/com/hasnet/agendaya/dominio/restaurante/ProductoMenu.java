package com.hasnet.agendaya.dominio.restaurante;

import com.hasnet.agendaya.dominio.comun.ReglaNegocioException;
import java.math.BigDecimal;
import java.util.Objects;

public record ProductoMenu(
        Long idProductoMenu,
        long idEmpresa,
        String codigo,
        String nombre,
        String descripcion,
        String categoria,
        BigDecimal precio,
        String imagenUrl,
        boolean disponible,
        int orden) {

    public ProductoMenu {
        Objects.requireNonNull(codigo, "codigo");
        Objects.requireNonNull(nombre, "nombre");
        Objects.requireNonNull(precio, "precio");
        if (precio.signum() < 0) {
            throw new ReglaNegocioException("El precio del producto " + codigo + " no puede ser negativo");
        }
        if (categoria == null || categoria.isBlank()) {
            categoria = "GENERAL";
        }
    }
}
