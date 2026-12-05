package Modelo.Inventario;

import Modelo.Productos.ModeloProducto;
import java.math.BigDecimal;
import java.math.RoundingMode;

public class LineaInventarioInicial {

    private final ModeloProducto producto;
    private final BigDecimal cantidad;
    private final BigDecimal costoUnidad;
    private final int plu;
    private final BigDecimal unidadesPorPresentacion;
    private final String descripcion;

    public LineaInventarioInicial(ModeloProducto producto, BigDecimal cantidad, BigDecimal costoUnidad) {
        this(producto, cantidad, costoUnidad, 1, BigDecimal.ONE, producto.getDescripcion());
    }

    public LineaInventarioInicial(ModeloProducto producto, BigDecimal cantidad, BigDecimal costoUnidad, int plu,
            BigDecimal unidadesPorPresentacion, String descripcion) {
        this.producto = producto;
        this.cantidad = cantidad;
        this.costoUnidad = costoUnidad;
        this.plu = plu;
        this.unidadesPorPresentacion = unidadesPorPresentacion == null || unidadesPorPresentacion.signum() <= 0
                ? BigDecimal.ONE : unidadesPorPresentacion;
        this.descripcion = descripcion == null || descripcion.isEmpty() ? producto.getDescripcion() : descripcion;
    }

    public ModeloProducto getProducto() {
        return producto;
    }

    public BigDecimal getCantidad() {
        return cantidad;
    }

    public BigDecimal getCostoUnidad() {
        return costoUnidad;
    }

    public int getPlu() {
        return plu;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public BigDecimal getUnidades() {
        return cantidad.multiply(unidadesPorPresentacion);
    }

    public BigDecimal getCostoUnidadReal() {
        return costoUnidad.divide(unidadesPorPresentacion, 2, RoundingMode.HALF_UP);
    }

    public BigDecimal getTotalCosto() {
        return cantidad.multiply(costoUnidad);
    }
}
