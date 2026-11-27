package Enums;

import java.util.ArrayList;
import java.util.List;

public enum ColumnaPlantillaProductos {

    CODIGO("Codigo"),
    CODIGO_BARRAS("Codigo de barras"),
    DESCRIPCION("Descripcion"),
    GRUPO("Grupo"),
    SUBGRUPO("Subgrupo"),
    UNIDAD_MEDIDA("Unidad medida"),
    TIPO_PRODUCTO("Tipo de producto"),
    PUNTO_MINIMO("Punto minimo"),
    IVA("% Iva"),
    IMPOCONSUMO("% Impoconsumo"),
    LISTA_PRECIO("Lista de precio"),
    INVENTARIO_INICIAL("Inventario Inicial"),
    COSTO("Costo");

    private final String encabezado;

    ColumnaPlantillaProductos(String encabezado) {
        this.encabezado = encabezado;
    }

    public String getEncabezado() {
        return encabezado;
    }

    public boolean esDeInventario() {
        return this == INVENTARIO_INICIAL;
    }

    public boolean esObligatoriaEnArchivo() {
        return !esDeInventario() && this != GRUPO && this != SUBGRUPO && this != COSTO && this != PUNTO_MINIMO;
    }

    public static List<ColumnaPlantillaProductos> columnas(boolean conInventario) {
        List<ColumnaPlantillaProductos> columnas = new ArrayList<>();
        for (ColumnaPlantillaProductos columna : values()) {
            if (conInventario || !columna.esDeInventario()) {
                columnas.add(columna);
            }
        }
        return columnas;
    }
}
