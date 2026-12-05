package Impresiones.ImpresionesAbonos;

import Utilidades.DatosMaestra;
import Impresiones.GeneradorReporteBase;
import clases.Instancias;
import java.util.HashMap;
import java.util.Map;

public class GeneradorReporteAbono extends GeneradorReporteBase {

    public static final String FORMATO_CARTA = "carta";
    public static final String FORMATO_MEDIA_CARTA = "mediaCarta";
    public static final String FORMATO_POS = "pos";

    public GeneradorReporteAbono(Instancias instancias) {
        super(instancias);
    }

    public void verAbono(String abono, String tipo, String info) {
        verAbonoFormato(abono, tipo, formatoPredeterminado());
    }

    public void verAbonoGeneral(String abono, String tipo, String info) {
        verAbonoFormato(abono, tipo, formatoPredeterminado());
    }

    public void verAbonoFormato(String abono, String tipo, String formato) {
        verAbonoFormato(abono, tipo, formato, false);
    }

    public void imprimirAbono(String abono, String tipo, boolean imprimirDirecto) {
        verAbonoFormato(abono, tipo, formatoPredeterminado(), imprimirDirecto);
    }

    private void verAbonoFormato(String abono, String tipo, String formato, boolean imprimirDirecto) {
        Map<String, Object> parametros = parametrosBase(tipo);
        parametros.put("abono", abono);
        ejecutar("abonoNuevo" + sufijo(formato), parametros, imprimirDirecto);
    }

    public void verPago(String pago, String tipo) {
        verPago(pago, tipo, formatoPredeterminado());
    }

    public void verPago(String pago, String tipo, String formato) {
        verPago(pago, tipo, formato, false);
    }

    public void imprimirPago(String pago, String tipo, boolean imprimirDirecto) {
        verPago(pago, tipo, formatoPredeterminado(), imprimirDirecto);
    }

    private void verPago(String pago, String tipo, String formato, boolean imprimirDirecto) {
        Map<String, Object> parametros = parametrosBase(tipo);
        parametros.put("pago", pago);
        ejecutar("pagoNuevo" + sufijo(formato), parametros, imprimirDirecto);
    }

    private static String sufijo(String formato) {
        if (FORMATO_POS.equals(formato)) {
            return "Pos";
        }
        if (FORMATO_MEDIA_CARTA.equals(formato)) {
            return "MediaCarta";
        }
        return "";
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

    private Map<String, Object> parametrosBase(String tipo) {
        Map<String, Object> parametros = new HashMap<>();
        parametros.put("info", instancias.getInformacionEmpresa());
        parametros.put("tipo", tipo);
        parametros.put("urlImagen", logo());
        parametros.put("simbolo", instancias.getSimbolo());
        parametros.put("cadenaDecimales", instancias.getCadenaDecimales());
        parametros.put("informacionLegalHasNet", instancias.getReporte().getInformacionLegalHasNet());
        return parametros;
    }
}
