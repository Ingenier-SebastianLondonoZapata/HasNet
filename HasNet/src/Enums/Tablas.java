package Enums;

public enum Tablas {

    PONDERADO("bdPonderado"),
    ULTIMO_PONDERADO("bdUltimoPonderado"),
    CONSECUTIVOS("bdConsecutivos"),
    DETALLE_PRODUCTO("bdDetalleProductos"),
    DISCOSTEO("bdDisCosteo"),
    PRECARGAR_DETALLE("bdPreCompraDetalle"),
    PRODUCTOS("bdProductos"),
    PRODUCTO_LISTAS("bdProductosListas"),
    CODIGOS_RELACIONADOS("bdCodigosRelacionados"),
    BODEGAS("bdBodegas"),
    INVENTARIO("bdinventario"),
    INVENTARIO_INICIAL("bdInventarioInicial"),
    INGRESO("bdIngreso"),
    COMPRA("bdCompra"),
    ARMADO("bdCosteo"),
    ARMADO_PRODUCTO("bdCosteoProd"),
    TRASLADOS("bdTraslados"),
    TRASLADOS_DETALLE("bdTrasladosDetalle"),
    COLORES("bdColores"),
    TALLA("bdTalla");

    private final String nombre;

    Tablas(String nombre) {
        this.nombre = nombre;
    }

    public String getNombre() {
        return nombre;
    }

    public static Tablas fromValue(String valor) {
        for (Tablas tipo : values()) {
            if (tipo.nombre.equals(valor)) {
                return tipo;
            }
        }

        throw new IllegalArgumentException("Tabla no soportada: " + valor);
    }
}