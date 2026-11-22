package Impresiones;

import java.io.OutputStream;
import java.math.BigDecimal;
import net.sf.jasperreports.engine.JRException;
import net.sf.jasperreports.engine.JRExporterParameter;
import net.sf.jasperreports.engine.JRPrintText;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.export.JExcelApiExporter;
import net.sf.jasperreports.engine.export.JRXlsExporterParameter;

public class ExportadorExcel extends JExcelApiExporter {

    public static void exportar(JasperPrint reporte, OutputStream salida) throws JRException {
        ExportadorExcel exportador = new ExportadorExcel();
        exportador.setParameter(JRExporterParameter.JASPER_PRINT, reporte);
        exportador.setParameter(JRXlsExporterParameter.OUTPUT_STREAM, salida);
        exportador.setParameter(JRXlsExporterParameter.IS_ONE_PAGE_PER_SHEET, false);
        exportador.setParameter(JRXlsExporterParameter.IS_DETECT_CELL_TYPE, true);
        exportador.setParameter(JRXlsExporterParameter.IS_IGNORE_CELL_BORDER, false);
        exportador.setParameter(JRXlsExporterParameter.IS_WHITE_PAGE_BACKGROUND, false);
        exportador.exportReport();
    }

    @Override
    protected String getConvertedPattern(JRPrintText texto, String patron) {
        String convertido = super.getConvertedPattern(texto, patron);
        return seVeComoEntero(texto.getValue(), convertido) ? sinDecimalesOpcionales(convertido) : convertido;
    }

    static boolean seVeComoEntero(Object valor, String patron) {
        if (esEntero(valor)) {
            return true;
        }
        if (!(valor instanceof Number) || patron == null) {
            return false;
        }
        int decimales = decimalesOpcionales(patron);
        if (decimales <= 0) {
            return false;
        }
        try {
            BigDecimal redondeado = new BigDecimal(valor.toString()).setScale(decimales, java.math.RoundingMode.HALF_UP);
            return esEntero(redondeado);
        } catch (NumberFormatException e) {
            return false;
        }
    }

    private static int decimalesOpcionales(String patron) {
        String seccion = patron.split(";", 2)[0];
        int punto = posicionPuntoDecimal(seccion);
        if (punto < 0) {
            return 0;
        }
        int cantidad = 0;
        for (int i = punto + 1; i < seccion.length() && seccion.charAt(i) == '#'; i++) {
            cantidad++;
        }
        return cantidad;
    }

    static boolean esEntero(Object valor) {
        if (valor instanceof Integer || valor instanceof Long || valor instanceof Short || valor instanceof Byte
                || valor instanceof java.math.BigInteger) {
            return true;
        }
        if (valor instanceof BigDecimal) {
            BigDecimal numero = (BigDecimal) valor;
            return numero.signum() == 0 || numero.stripTrailingZeros().scale() <= 0;
        }
        if (valor instanceof Number) {
            double numero = ((Number) valor).doubleValue();
            return !Double.isInfinite(numero) && numero == Math.rint(numero);
        }
        return false;
    }

    static String sinDecimalesOpcionales(String patron) {
        if (patron == null || patron.isEmpty()) {
            return patron;
        }
        StringBuilder resultado = new StringBuilder();
        StringBuilder seccion = new StringBuilder();
        boolean entreComillas = false;
        for (char caracter : patron.toCharArray()) {
            if (caracter == '\'' || caracter == '"') {
                entreComillas = !entreComillas;
            }
            if (caracter == ';' && !entreComillas) {
                resultado.append(ajustarSeccion(seccion.toString())).append(';');
                seccion.setLength(0);
            } else {
                seccion.append(caracter);
            }
        }
        return resultado.append(ajustarSeccion(seccion.toString())).toString();
    }

    private static String ajustarSeccion(String seccion) {
        int punto = posicionPuntoDecimal(seccion);
        if (punto < 0) {
            return seccion;
        }
        int fin = punto + 1;
        while (fin < seccion.length() && seccion.charAt(fin) == '#') {
            fin++;
        }
        boolean soloOpcionales = fin > punto + 1 && (fin == seccion.length() || !esDigitoDePatron(seccion.charAt(fin)));
        return soloOpcionales ? seccion.substring(0, punto) + seccion.substring(fin) : seccion;
    }

    private static int posicionPuntoDecimal(String seccion) {
        boolean entreComillas = false;
        for (int i = 0; i < seccion.length(); i++) {
            char caracter = seccion.charAt(i);
            if (caracter == '\'' || caracter == '"') {
                entreComillas = !entreComillas;
            } else if (caracter == '.' && !entreComillas) {
                return i;
            }
        }
        return -1;
    }

    private static boolean esDigitoDePatron(char caracter) {
        return caracter == '0' || caracter == '#' || caracter == '?';
    }
}
