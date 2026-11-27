package Utilidades.DetalleProducto;

import Enums.DetalleTipoProducto;
import java.util.ArrayList;
import java.util.List;

public final class DescripcionDetalle {

    private DescripcionDetalle() {
    }

    public static String describir(String tipo, String imei, String lote, String talla, String color, String temp, String fechaVence) {
        String tipoProducto = tipo == null ? "" : tipo;
        List<String> partes = new ArrayList<>();
        if (tipoProducto.equals(DetalleTipoProducto.SERIAL.getValue()) || tipoProducto.equals(DetalleTipoProducto.SERIAL_COLOR.getValue())) {
            agregar(partes, "SERIAL", imei);
            agregar(partes, "COLOR", color);
        } else if (tipoProducto.equals(DetalleTipoProducto.IMEI.getValue())) {
            agregar(partes, "IMEI", imei);
            agregar(partes, "COLOR", color);
        } else if (tipoProducto.equals(DetalleTipoProducto.TALLA.getValue())) {
            agregar(partes, "TALLA", vacio(talla) ? color : talla);
        } else if (tipoProducto.equals(DetalleTipoProducto.FECHA_LOTE.getValue())) {
            agregar(partes, "LOTE", lote);
            agregar(partes, "VENCE", fechaVence);
            agregar(partes, "TEMP", temp);
        } else {
            agregar(partes, "IMEI", imei);
            agregar(partes, "LOTE", lote);
            agregar(partes, "VENCE", fechaVence);
            agregar(partes, "TALLA", talla);
            agregar(partes, "COLOR", color);
        }
        return String.join(", ", partes);
    }

    private static void agregar(List<String> partes, String etiqueta, String valor) {
        if (!vacio(valor)) {
            partes.add(etiqueta + ": " + valor.trim());
        }
    }

    private static boolean vacio(String valor) {
        return valor == null || valor.trim().isEmpty();
    }
}
