package Impresiones.ImpresionesAbonos;

import Utilidades.DatosMaestra;
import Impresiones.GeneradorReporteBase;
import clases.Instancias;
import clases.big;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import net.sf.jasperreports.engine.data.JRMapCollectionDataSource;
import net.sf.jasperreports.engine.util.JRStringUtil;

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

    public void verCertificadoDeuda(DatosCredito datos) {
        Map<String, Object> parametros = parametrosCredito(datos);
        parametros.put("dirigidoA", datos.getDirigidoA());
        parametros.put("cuerpo", cuerpoCertificado(datos));
        parametros.put("cierre", "Se expide a solicitud del interesado el "
                + LocalDate.now().format(DateTimeFormatter.ofPattern("d 'de' MMMM 'de' yyyy", new Locale("es", "CO"))) + ".");
        parametros.put("hayPendientes", !datos.getCuotasPendientes().isEmpty());
        ejecutarConDatos("certificadoDeuda", parametros, new JRMapCollectionDataSource(datos.getCuotasPendientes()));
    }

    public void verEstadoCuenta(DatosCredito datos) {
        Map<String, Object> parametros = parametrosCredito(datos);
        parametros.put("cliente", datos.getCliente());
        parametros.put("tipoIdentificacion", etiquetaIdentificacion(datos.getTipoIdentificacion()));
        parametros.put("documento", datos.getDocumento());
        parametros.put("telefono", unir(datos.getTelefono(), datos.getCelular()));
        parametros.put("direccion", datos.getDireccion());
        parametros.put("vendedor", datos.getVendedor());
        parametros.put("fechaPrimerPago", datos.getFechaPrimerPago());
        parametros.put("valorFinanciado", datos.getValorFinanciado());
        parametros.put("interes", vacio(datos.getInteres()) ? "" : datos.getInteres() + " %");
        parametros.put("totalCuotas", datos.getTotalCuotas());
        parametros.put("cuotasPagadas", datos.getCuotasPagadas());
        parametros.put("cuotasPendientes", String.valueOf(datos.getCuotasPendientes().size()));
        parametros.put("totalCredito", datos.getTotalCredito());
        parametros.put("totalAbonado", datos.getTotalAbonado());
        parametros.put("totalMora", datos.getTotalMora());
        ejecutarConDatos("estadoCuenta", parametros, new JRMapCollectionDataSource(datos.getCuotas()));
    }

    private Map<String, Object> parametrosCredito(DatosCredito datos) {
        Map<String, Object> parametros = parametrosBase("");
        parametros.put("contrato", datos.getContrato());
        parametros.put("fecha", LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")));
        parametros.put("saldo", datos.getSaldo());
        parametros.put("empresa", DatosMaestra.getNombreEmpresa());
        return parametros;
    }

    private static String unir(String primero, String segundo) {
        if (vacio(primero) || primero.trim().equals("0")) {
            return vacio(segundo) || segundo.trim().equals("0") ? "" : segundo.trim();
        }
        if (vacio(segundo) || segundo.trim().equals("0") || segundo.trim().equals(primero.trim())) {
            return primero.trim();
        }
        return primero.trim() + " - " + segundo.trim();
    }

    private static String etiquetaIdentificacion(String tipo) {
        if (vacio(tipo) || "nit".equalsIgnoreCase(tipo.trim())) {
            return "CC/NIT:";
        }
        String t = tipo.trim().toLowerCase();
        if (t.startsWith("cédula de ciudadan")) {
            return "C.C.:";
        }
        if (t.startsWith("cédula de extranj")) {
            return "C.E.:";
        }
        if (t.startsWith("pasaporte")) {
            return "Pasaporte:";
        }
        return "Documento:";
    }

    private static String cuerpoCertificado(DatosCredito datos) {
        StringBuilder texto = new StringBuilder();
        texto.append(xml(DatosMaestra.getNombreEmpresa()));
        if (!vacio(DatosMaestra.getNitEmpresa())) {
            texto.append(", identificada con NIT ").append(xml(DatosMaestra.getNitEmpresa()));
        }
        texto.append(", certifica que ").append(negrita(datos.getCliente()))
                .append(", identificado(a) con ").append(xml(nombreTipoIdentificacion(datos.getTipoIdentificacion())))
                .append(" No. ").append(negrita(datos.getDocumento()))
                .append(", tiene con nuestra empresa el crédito No. ").append(negrita(datos.getContrato()));
        if (!vacio(datos.getValorFinanciado())) {
            texto.append(", por un valor financiado de ").append(xml(datos.getValorFinanciado()));
        }
        if (!vacio(datos.getTotalCuotas())) {
            texto.append(", pactado en ").append(xml(datos.getTotalCuotas())).append(" cuota(s)");
            if (!vacio(datos.getFechaPrimerPago())) {
                texto.append(" a partir del ").append(xml(datos.getFechaPrimerPago()));
            }
            if (!vacio(datos.getCuotasPagadas())) {
                texto.append(", de las cuales ha pagado ").append(xml(datos.getCuotasPagadas()));
            }
        }
        texto.append(".\n\n");
        int pendientes = datos.getCuotasPendientes().size();
        if (pendientes > 0) {
            texto.append("A la fecha tiene ").append(pendientes).append(pendientes == 1 ? " cuota pendiente" : " cuotas pendientes")
                    .append(" por un saldo total de ").append(negrita(big.setMonedaExacta(datos.getSaldo())))
                    .append(", como se detalla a continuación:");
        } else {
            texto.append("A la fecha el crédito se encuentra ").append(negrita("totalmente pagado"))
                    .append(" y el cliente está a paz y salvo con la empresa por este concepto.");
        }
        return texto.toString();
    }

    private static String nombreTipoIdentificacion(String tipo) {
        if (vacio(tipo)) {
            return "documento de identidad";
        }
        if ("nit".equalsIgnoreCase(tipo.trim())) {
            return "NIT";
        }
        return tipo.trim().substring(0, 1).toLowerCase() + tipo.trim().substring(1);
    }

    private static String negrita(String valor) {
        return "<style isBold=\"true\">" + xml(valor) + "</style>";
    }

    private static String xml(String valor) {
        return JRStringUtil.xmlEncode(valor == null ? "" : valor);
    }

    private static boolean vacio(String valor) {
        return valor == null || valor.trim().isEmpty();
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
