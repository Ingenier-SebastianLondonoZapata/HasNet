package Impresiones;

import java.io.OutputStream;
import java.math.BigDecimal;
import net.sf.jasperreports.engine.JRException;
import net.sf.jasperreports.engine.JRPrintText;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.export.JRXlsExporter;
import net.sf.jasperreports.export.SimpleExporterInput;
import net.sf.jasperreports.export.SimpleOutputStreamExporterOutput;
import net.sf.jasperreports.export.SimpleXlsReportConfiguration;

public class ExportadorExcel extends JRXlsExporter {

    public static void exportar(JasperPrint reporte, OutputStream salida) throws JRException {
        SimpleXlsReportConfiguration configuracion = new SimpleXlsReportConfiguration();
        configuracion.setOnePagePerSheet(false);
        configuracion.setDetectCellType(true);
        configuracion.setIgnoreCellBorder(false);
        configuracion.setWhitePageBackground(false);

        ExportadorExcel exportador = new ExportadorExcel();
        exportador.setExporterInput(new SimpleExporterInput(reporte));
        exportador.setExporterOutput(new SimpleOutputStreamExporterOutput(salida));
        exportador.setConfiguration(configuracion);
        exportador.exportReport();
    }

    @Override
    protected String getConvertedPattern(JRPrintText texto, String patron) {
        String convertido = super.getConvertedPattern(texto, patron);
        if (texto.getValue() instanceof java.util.Date) {
            return marcadorAmPm(convertido);
        }
        return seVeComoEntero(texto.getValue(), convertido) ? sinDecimalesOpcionales(convertido) : convertido;
    }

    static String marcadorAmPm(String patron) {
        if (patron == null || patron.indexOf('a') < 0) {
            return patron;
        }
        StringBuilder resultado = new StringBuilder();
        boolean entreComillas = false;
        for (int i = 0; i < patron.length(); i++) {
            char caracter = patron.charAt(i);
            if (caracter == '\'' || caracter == '"') {
                entreComillas = !entreComillas;
                resultado.append(caracter);
            } else if (caracter == 'a' && !entreComillas) {
                while (i + 1 < patron.length() && patron.charAt(i + 1) == 'a') {
                    i++;
                }
                resultado.append("AM/PM");
            } else {
                resultado.append(caracter);
            }
        }
        return resultado.toString();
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
