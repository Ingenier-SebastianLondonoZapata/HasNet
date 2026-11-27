package Impresiones.ImpresionesIngresos;

import Utilidades.DatosMaestra;
import Impresiones.GeneradorReporteBase;
import clases.Instancias;
import java.util.HashMap;
import java.util.Map;

public class GeneradorReporteIngreso extends GeneradorReporteBase {

    public static final String FORMATO_CARTA = "";
    public static final String FORMATO_MEDIA_CARTA = "MediaCarta";
    public static final String FORMATO_POS = "Pos";

    public GeneradorReporteIngreso(Instancias instancias) {
        super(instancias);
    }

    public void verIngreso(String factura, String tipoCompra, String formato) {
        ejecutar("ingreso" + (formato == null ? FORMATO_CARTA : formato), parametrosIngreso(factura, tipoCompra));
    }

    private Map<String, Object> parametrosIngreso(String factura, String tipoCompra) {
        boolean esIngreso = tipoCompra.equals("ingreso");
        Map<String, Object> parametros = new HashMap<>();
        parametros.put("factura", factura.replace(esIngreso ? "ING-" : "ORDENCOMPRA-", ""));
        parametros.put("numFactura", factura);
        parametros.put("tipoCompra", esIngreso ? "Ingreso" : "Orden Compra");
        parametros.put("info", instancias.getInformacionEmpresa());
        parametros.put("urlImagen", logo());
        parametros.put("informacionLegalHasNet", instancias.getReporte().getInformacionLegalHasNet());
        parametros.put("simbolo", instancias.getSimbolo());
        parametros.put("cadenaDecimales", instancias.getCadenaDecimales());
        parametros.put("mostrarCodigo", DatosMaestra.isImprimirCodigo());
        parametros.put("mostrarImpuestos", instancias.getRegimen().isEmpty());
        return parametros;
    }
}
