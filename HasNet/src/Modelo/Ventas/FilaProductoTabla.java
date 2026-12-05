package Modelo.Ventas;

import java.math.BigDecimal;

public class FilaProductoTabla {

    private final String idProducto;
    private final String preparacion;
    private final BigDecimal cantidad;
    private final String descripcion;
    private final BigDecimal unidadesPorPresentacion;

    public FilaProductoTabla(String idProducto, String preparacion, BigDecimal cantidad, String descripcion) {
        this(idProducto, preparacion, cantidad, descripcion, BigDecimal.ONE);
    }

    public FilaProductoTabla(String idProducto, String preparacion, BigDecimal cantidad, String descripcion,
            BigDecimal unidadesPorPresentacion) {
        this.idProducto = idProducto;
        this.preparacion = preparacion;
        this.cantidad = cantidad;
        this.descripcion = descripcion;
        this.unidadesPorPresentacion = unidadesPorPresentacion == null || unidadesPorPresentacion.signum() <= 0
                ? BigDecimal.ONE : unidadesPorPresentacion;
    }

    public String getIdProducto() { return idProducto; }
    public String getPreparacion() { return preparacion; }
    public BigDecimal getCantidad() { return cantidad; }
    public String getDescripcion() { return descripcion; }
    public BigDecimal getUnidadesPorPresentacion() { return unidadesPorPresentacion; }
}
