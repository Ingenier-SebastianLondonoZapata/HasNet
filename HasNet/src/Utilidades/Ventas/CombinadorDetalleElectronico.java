package Utilidades.Ventas;

import Modelo.DocumentosElectronicos.ModeloDescuentos;
import Modelo.DocumentosElectronicos.ModeloDetalleProductos;
import Utilidades.Utilidades;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class CombinadorDetalleElectronico {

    private CombinadorDetalleElectronico() {
    }

    public static List<ModeloDetalleProductos> combinar(List<ModeloDetalleProductos> lineas) {
        Map<String, ModeloDetalleProductos> combinadas = new LinkedHashMap<>();
        for (ModeloDetalleProductos linea : lineas) {
            String clave = clave(linea);
            ModeloDetalleProductos existente = combinadas.get(clave);
            if (existente == null) {
                combinadas.put(clave, linea);
            } else {
                sumar(existente, linea);
            }
        }
        return new ArrayList<>(combinadas.values());
    }

    private static String clave(ModeloDetalleProductos linea) {
        ModeloDescuentos descuento = primerDescuento(linea);
        return String.join("|",
                texto(linea.getCodigoArticulo()),
                texto(linea.getDescripcionArticulo()),
                texto(linea.getObservacionDetalle()),
                numero(linea.getPrecioUnitario()),
                numero(linea.getPorcentajeIva()),
                numero(linea.getPorcentajeConsumo()),
                texto(linea.getUnidadMedida()),
                numero(linea.getUnidadesEmpaque()),
                descuento == null ? "" : texto(descuento.getPorcentaje()) + "/" + texto(descuento.getCodigoDescuento()));
    }

    private static void sumar(ModeloDetalleProductos destino, ModeloDetalleProductos origen) {
        BigDecimal cantidad = Utilidades.convertirBigDecimal(destino.getCantidad()).add(Utilidades.convertirBigDecimal(origen.getCantidad()));
        destino.setCantidad(cantidad.stripTrailingZeros().toPlainString());
        destino.setValorTotalArticulo(suma(destino.getValorTotalArticulo(), origen.getValorTotalArticulo()));
        destino.setValorTotalBruto(suma(destino.getValorTotalBruto(), origen.getValorTotalBruto()));
        destino.setValorIva(suma(destino.getValorIva(), origen.getValorIva()));
        destino.setValorConsumo(suma(destino.getValorConsumo(), origen.getValorConsumo()));
        destino.setValorTotalImpuestosRetenciones(suma(destino.getValorTotalImpuestosRetenciones(), origen.getValorTotalImpuestosRetenciones()));

        ModeloDescuentos descuentoDestino = primerDescuento(destino);
        ModeloDescuentos descuentoOrigen = primerDescuento(origen);
        if (descuentoDestino != null && descuentoOrigen != null) {
            descuentoDestino.setValorDescuento(sumaTexto(descuentoDestino.getValorDescuento(), descuentoOrigen.getValorDescuento()));
            descuentoDestino.setValorBase(sumaTexto(descuentoDestino.getValorBase(), descuentoOrigen.getValorBase()));
        }

        Object[][] impuestosDestino = destino.getImpuestosProducto();
        Object[][] impuestosOrigen = origen.getImpuestosProducto();
        if (impuestosDestino != null && impuestosOrigen != null) {
            for (Object[] impuesto : impuestosDestino) {
                if (impuesto == null || impuesto[3] == null) {
                    continue;
                }
                for (Object[] otro : impuestosOrigen) {
                    if (otro != null && impuesto[3].equals(otro[3])) {
                        impuesto[0] = suma(decimal(impuesto[0]), decimal(otro[0]));
                        impuesto[1] = suma(decimal(impuesto[1]), decimal(otro[1]));
                    }
                }
            }
        }
    }

    private static ModeloDescuentos primerDescuento(ModeloDetalleProductos linea) {
        ModeloDescuentos[] descuentos = linea.getDescuentoProducto();
        return descuentos == null || descuentos.length == 0 ? null : descuentos[0];
    }

    private static BigDecimal suma(BigDecimal a, BigDecimal b) {
        return (a == null ? BigDecimal.ZERO : a).add(b == null ? BigDecimal.ZERO : b);
    }

    private static String sumaTexto(String a, String b) {
        BigDecimal total = decimalPunto(a).add(decimalPunto(b)).setScale(2, RoundingMode.HALF_UP);
        return total.toPlainString();
    }

    private static BigDecimal decimalPunto(String valor) {
        try {
            return valor == null || valor.trim().isEmpty() ? BigDecimal.ZERO : new BigDecimal(valor.trim());
        } catch (NumberFormatException e) {
            return BigDecimal.ZERO;
        }
    }

    private static BigDecimal decimal(Object valor) {
        if (valor instanceof BigDecimal) {
            return (BigDecimal) valor;
        }
        return valor == null ? BigDecimal.ZERO : Utilidades.convertirBigDecimal(valor.toString());
    }

    private static String numero(BigDecimal valor) {
        return valor == null ? "" : valor.stripTrailingZeros().toPlainString();
    }

    private static String texto(String valor) {
        return valor == null ? "" : valor.trim();
    }
}
