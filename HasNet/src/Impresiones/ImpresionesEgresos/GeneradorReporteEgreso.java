package Impresiones.ImpresionesEgresos;

import Impresiones.GeneradorReporteBase;
import Utilidades.DatosMaestra;
import clases.Instancias;
import java.util.HashMap;
import java.util.Map;

public class GeneradorReporteEgreso extends GeneradorReporteBase {

    public static final String FORMATO_CARTA = "";
    public static final String FORMATO_MEDIA_CARTA = "MediaCarta";
    public static final String FORMATO_POS = "Pos";

    public GeneradorReporteEgreso(Instancias instancias) {
        super(instancias);
    }

    public void verEgreso(String egreso, String letras, boolean imprimir, String formato) {
        verEgreso(egreso, letras, imprimir, formato, "");
    }

    public void verEgreso(String egreso, String letras, boolean imprimir, String formato, String copia) {
        Map<String, Object> parametros = new HashMap<>();
        parametros.put("copia", copia);
        parametros.put("factura", egreso.replace("EGR-", ""));
        parametros.put("numFactura", egreso);
        parametros.put("urlImagen", logo());
        parametros.put("info", instancias.getInformacionEmpresa());
        parametros.put("letras", letras);
        parametros.put("informacionLegalHasNet", instancias.getReporte().getInformacionLegalHasNet());
        parametros.put("simbolo", instancias.getSimbolo());
        parametros.put("cadenaDecimales", instancias.getCadenaDecimales());
        ejecutar("egreso" + (formato == null ? formatoPredeterminado() : formato), parametros, imprimir);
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
