package Impresiones.ImpresionesNotasCredito;

import Utilidades.DatosMaestra;
import Impresiones.GeneradorReporteBase;
import clases.Instancias;
import java.util.HashMap;
import java.util.Map;

public class GeneradorReporteNotaCredito extends GeneradorReporteBase {

    public static final String FORMATO_CARTA = "";
    public static final String FORMATO_MEDIA_CARTA = "MediaCarta";
    public static final String FORMATO_POS = "Pos";

    public GeneradorReporteNotaCredito(Instancias instancias) {
        super(instancias);
    }

    public void imprimirNotaCredito(String factura, String observaciones, String info, String copia, boolean imprimirDirecto) {
        verNotaCredito(factura, observaciones, info, null, copia, imprimirDirecto);
    }

    public void verNotaCredito(String factura, String observaciones, String info, String formato) {
        verNotaCredito(factura, observaciones, info, formato, "", false);
    }

    private void verNotaCredito(String factura, String observaciones, String info, String formato, String copia, boolean imprimirDirecto) {
        Map<String, Object> parametros = new HashMap<>();
        parametros.put("factura", factura.replace("NC-", ""));
        parametros.put("numFactura", factura);
        parametros.put("observaciones", observaciones);
        parametros.put("regimen", instancias.getRegimen().equals("") ? "" : "SinIva");
        parametros.put("urlImagen", logo());
        parametros.put("info", info);
        parametros.put("copia", copia);
        parametros.put("informacionLegalHasNet", instancias.getReporte().getInformacionLegalHasNet());
        parametros.put("simbolo", instancias.getSimbolo());
        parametros.put("cadenaDecimales", instancias.getCadenaDecimales());
        ejecutar("nc" + (formato == null ? formatoPredeterminado() : formato), parametros, imprimirDirecto);
    }

    private String formatoPredeterminado() {
        String tipo = DatosMaestra.getTipoImpresionPredeterminado();
        if ("pos".equals(tipo)) {
            return FORMATO_POS;
        }
        if ("facturaCompleta".equals(tipo)) {
            return FORMATO_CARTA;
        }
        return FORMATO_MEDIA_CARTA;
    }
}
