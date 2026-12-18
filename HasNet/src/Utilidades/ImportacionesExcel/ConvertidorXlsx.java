package Utilidades.ImportacionesExcel;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.io.Writer;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;
import org.apache.poi.hssf.usermodel.HSSFCell;
import org.apache.poi.hssf.usermodel.HSSFCellStyle;
import org.apache.poi.hssf.usermodel.HSSFFont;
import org.apache.poi.hssf.usermodel.HSSFRow;
import org.apache.poi.hssf.usermodel.HSSFSheet;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.hssf.util.HSSFColor;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.apache.poi.ss.usermodel.VerticalAlignment;

public final class ConvertidorXlsx {

    private static final short COLOR_AUTOMATICO = 0x7FFF;
    private static final short COLOR_NEGRO = 8;

    private final HSSFWorkbook libro;
    private final Map<Integer, List<String>> validaciones = new LinkedHashMap<>();
    private final Map<Integer, List<String>> formatos = new LinkedHashMap<>();
    private final List<String> dxfs = new ArrayList<>();
    private final List<String> fuentes = new ArrayList<>();
    private final List<String> rellenos = new ArrayList<>();
    private final List<String> formatosNumero = new ArrayList<>();
    private final List<String> estilos = new ArrayList<>();
    private final Map<Short, Integer> estiloPorIndice = new LinkedHashMap<>();
    private int prioridad = 1;

    ConvertidorXlsx(HSSFWorkbook libro) {
        this.libro = libro;
        fuentes.add("<font><sz val=\"10\"/><name val=\"Arial\"/></font>");
        rellenos.add("<fill><patternFill patternType=\"none\"/></fill>");
        rellenos.add("<fill><patternFill patternType=\"gray125\"/></fill>");
        estilos.add("<xf numFmtId=\"0\" fontId=\"0\" fillId=\"0\" borderId=\"0\" xfId=\"0\"/>");
    }

    public HSSFWorkbook libro() {
        return libro;
    }

    public void validacionLista(int hoja, String rango, String origen, String titulo, String mensaje) {
        agregarValidacion(hoja, "list", rango, origen, titulo, mensaje);
    }

    public void listaAbierta(int hoja, String rango, String origen) {
        validaciones.computeIfAbsent(hoja, h -> new ArrayList<>()).add("<dataValidation type=\"list\" allowBlank=\"1\" showErrorMessage=\"0\" sqref=\""
                + rango + "\"><formula1>" + xml(origen) + "</formula1></dataValidation>");
    }

    public void validacionFecha(int hoja, String rango, String titulo, String mensaje) {
        validaciones.computeIfAbsent(hoja, h -> new ArrayList<>()).add("<dataValidation type=\"date\" operator=\"greaterThan\" allowBlank=\"1\" showInputMessage=\"1\" showErrorMessage=\"1\""
                + " errorTitle=\"" + xml(titulo) + "\" error=\"" + xml(mensaje) + "\" promptTitle=\"" + xml(titulo) + "\" prompt=\"" + xml(mensaje)
                + "\" sqref=\"" + rango + "\"><formula1>1</formula1></dataValidation>");
    }

    public void validacionPersonalizada(int hoja, String rango, String formula, String titulo, String mensaje) {
        agregarValidacion(hoja, "custom", rango, formula, titulo, mensaje);
    }

    public static String rangoColumna(int columna, int primeraFila, int ultimaFila) {
        return referencia(columna, primeraFila) + ":" + referencia(columna, ultimaFila);
    }

    public static String rangoOpciones(String hoja, int columna, int cantidad) {
        String letra = referencia(columna, 0).replaceAll("[0-9]", "");
        return "'" + hoja + "'!$" + letra + "$2:$" + letra + "$" + (cantidad + 1);
    }

    public static String letra(int columna) {
        return referencia(columna, 0).replaceAll("[0-9]", "");
    }

    public void formatoCondicional(int hoja, String rango, String formula, String fondo, String letra) {
        int dxf = dxfs.size();
        dxfs.add("<dxf><font><color rgb=\"FF" + letra + "\"/></font><fill><patternFill patternType=\"solid\"><fgColor rgb=\"FF" + fondo
                + "\"/><bgColor rgb=\"FF" + fondo + "\"/></patternFill></fill></dxf>");
        formatos.computeIfAbsent(hoja, h -> new ArrayList<>()).add("<conditionalFormatting sqref=\"" + rango + "\"><cfRule type=\"expression\" dxfId=\""
                + dxf + "\" priority=\"" + (prioridad++) + "\" stopIfTrue=\"1\"><formula>" + xml(formula) + "</formula></cfRule></conditionalFormatting>");
    }

    private void agregarValidacion(int hoja, String tipo, String rango, String formula, String titulo, String mensaje) {
        validaciones.computeIfAbsent(hoja, h -> new ArrayList<>()).add("<dataValidation type=\"" + tipo + "\" allowBlank=\"1\" showInputMessage=\"1\" showErrorMessage=\"1\""
                + " errorTitle=\"" + xml(titulo) + "\" error=\"" + xml(mensaje) + "\" promptTitle=\"" + xml(titulo) + "\" prompt=\"" + xml(mensaje)
                + "\" sqref=\"" + rango + "\"><formula1>" + xml(formula) + "</formula1></dataValidation>");
    }

    public void escribir(File destino) throws IOException {
        List<String> hojas = new ArrayList<>();
        for (int i = 0; i < libro.getNumberOfSheets(); i++) {
            hojas.add(hoja(i));
        }

        try (OutputStream salida = new FileOutputStream(destino); ZipOutputStream zip = new ZipOutputStream(salida)) {
            StringBuilder tipos = new StringBuilder("<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>"
                    + "<Types xmlns=\"http://schemas.openxmlformats.org/package/2006/content-types\">"
                    + "<Default Extension=\"rels\" ContentType=\"application/vnd.openxmlformats-package.relationships+xml\"/>"
                    + "<Default Extension=\"xml\" ContentType=\"application/xml\"/>"
                    + "<Override PartName=\"/xl/workbook.xml\" ContentType=\"application/vnd.openxmlformats-officedocument.spreadsheetml.sheet.main+xml\"/>"
                    + "<Override PartName=\"/xl/styles.xml\" ContentType=\"application/vnd.openxmlformats-officedocument.spreadsheetml.styles+xml\"/>");
            StringBuilder relaciones = new StringBuilder("<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>"
                    + "<Relationships xmlns=\"http://schemas.openxmlformats.org/package/2006/relationships\">");
            StringBuilder listaHojas = new StringBuilder();
            for (int i = 0; i < hojas.size(); i++) {
                tipos.append("<Override PartName=\"/xl/worksheets/sheet").append(i + 1)
                        .append(".xml\" ContentType=\"application/vnd.openxmlformats-officedocument.spreadsheetml.worksheet+xml\"/>");
                relaciones.append("<Relationship Id=\"rId").append(i + 1)
                        .append("\" Type=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships/worksheet\" Target=\"worksheets/sheet")
                        .append(i + 1).append(".xml\"/>");
                listaHojas.append("<sheet name=\"").append(xml(libro.getSheetName(i))).append("\" sheetId=\"").append(i + 1).append("\"")
                        .append(libro.isSheetHidden(i) ? " state=\"hidden\"" : "").append(" r:id=\"rId").append(i + 1).append("\"/>");
            }
            tipos.append("</Types>");
            relaciones.append("<Relationship Id=\"rId").append(hojas.size() + 1)
                    .append("\" Type=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships/styles\" Target=\"styles.xml\"/></Relationships>");

            entrada(zip, "[Content_Types].xml", tipos.toString());
            entrada(zip, "_rels/.rels", "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>"
                    + "<Relationships xmlns=\"http://schemas.openxmlformats.org/package/2006/relationships\">"
                    + "<Relationship Id=\"rId1\" Type=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships/officeDocument\" Target=\"xl/workbook.xml\"/>"
                    + "</Relationships>");
            entrada(zip, "xl/workbook.xml", "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>"
                    + "<workbook xmlns=\"http://schemas.openxmlformats.org/spreadsheetml/2006/main\" xmlns:r=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships\">"
                    + "<bookViews><workbookView activeTab=\"0\"/></bookViews><sheets>" + listaHojas + "</sheets></workbook>");
            entrada(zip, "xl/_rels/workbook.xml.rels", relaciones.toString());
            entrada(zip, "xl/styles.xml", estilos());
            for (int i = 0; i < hojas.size(); i++) {
                entrada(zip, "xl/worksheets/sheet" + (i + 1) + ".xml", hojas.get(i));
            }
        }
    }

    private String hoja(int indice) {
        HSSFSheet hoja = libro.getSheetAt(indice);
        StringBuilder xml = new StringBuilder("<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>"
                + "<worksheet xmlns=\"http://schemas.openxmlformats.org/spreadsheetml/2006/main\" xmlns:r=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships\">");
        xml.append("<sheetViews><sheetView workbookViewId=\"0\"").append(indice == 0 ? " tabSelected=\"1\"" : "").append("/></sheetViews>");
        xml.append("<sheetFormatPr defaultRowHeight=\"").append(hoja.getDefaultRowHeightInPoints()).append("\"/>");

        int ultimaColumna = -1;
        for (int r = 0; r <= hoja.getLastRowNum(); r++) {
            HSSFRow fila = hoja.getRow(r);
            if (fila != null) {
                ultimaColumna = Math.max(ultimaColumna, fila.getLastCellNum() - 1);
            }
        }
        if (ultimaColumna >= 0) {
            xml.append("<cols>");
            for (int c = 0; c <= ultimaColumna; c++) {
                xml.append("<col min=\"").append(c + 1).append("\" max=\"").append(c + 1).append("\" width=\"")
                        .append(hoja.getColumnWidth(c) / 256.0).append("\" customWidth=\"1\"/>");
            }
            xml.append("</cols>");
        }

        xml.append("<sheetData>");
        for (int r = 0; r <= hoja.getLastRowNum(); r++) {
            HSSFRow fila = hoja.getRow(r);
            if (fila == null) {
                continue;
            }
            xml.append("<row r=\"").append(r + 1).append("\" ht=\"").append(fila.getHeightInPoints()).append("\" customHeight=\"1\">");
            for (int c = 0; c < fila.getLastCellNum(); c++) {
                HSSFCell celda = fila.getCell(c);
                if (celda != null) {
                    celda(xml, celda, referencia(c, r));
                }
            }
            xml.append("</row>");
        }
        xml.append("</sheetData>");

        for (String formato : formatos.getOrDefault(indice, new ArrayList<>())) {
            xml.append(formato);
        }
        List<String> propias = validaciones.get(indice);
        if (propias != null) {
            xml.append("<dataValidations count=\"").append(propias.size()).append("\">");
            for (String validacion : propias) {
                xml.append(validacion);
            }
            xml.append("</dataValidations>");
        }
        xml.append("<pageMargins left=\"0.7\" right=\"0.7\" top=\"0.75\" bottom=\"0.75\" header=\"0.3\" footer=\"0.3\"/></worksheet>");
        return xml.toString();
    }

    private void celda(StringBuilder xml, HSSFCell celda, String referencia) {
        String estilo = " s=\"" + estilo(celda.getCellStyle()) + "\"";
        switch (celda.getCellType()) {
            case STRING:
                xml.append("<c r=\"").append(referencia).append("\"").append(estilo).append(" t=\"inlineStr\"><is><t xml:space=\"preserve\">")
                        .append(xml(celda.getStringCellValue())).append("</t></is></c>");
                break;
            case NUMERIC:
                xml.append("<c r=\"").append(referencia).append("\"").append(estilo).append("><v>").append(numero(celda.getNumericCellValue())).append("</v></c>");
                break;
            case BOOLEAN:
                xml.append("<c r=\"").append(referencia).append("\"").append(estilo).append(" t=\"b\"><v>").append(celda.getBooleanCellValue() ? 1 : 0).append("</v></c>");
                break;
            case FORMULA:
                xml.append("<c r=\"").append(referencia).append("\"").append(estilo).append("><f>").append(xml(celda.getCellFormula())).append("</f></c>");
                break;
            default:
                xml.append("<c r=\"").append(referencia).append("\"").append(estilo).append("/>");
        }
    }

    private int estilo(HSSFCellStyle estilo) {
        Integer existente = estiloPorIndice.get(estilo.getIndex());
        if (existente != null) {
            return existente;
        }

        HSSFFont fuente = estilo.getFont(libro);
        StringBuilder f = new StringBuilder("<font>");
        if (fuente.getBold()) {
            f.append("<b/>");
        }
        if (fuente.getItalic()) {
            f.append("<i/>");
        }
        f.append("<sz val=\"").append(fuente.getFontHeightInPoints()).append("\"/>");
        String colorFuente = color(fuente.getColor());
        if (colorFuente != null) {
            f.append("<color rgb=\"FF").append(colorFuente).append("\"/>");
        }
        f.append("<name val=\"").append(xml(fuente.getFontName())).append("\"/></font>");
        int idFuente = indice(fuentes, f.toString());

        int idRelleno = 0;
        String colorRelleno = color(estilo.getFillForegroundColor());
        if (estilo.getFillPattern() == FillPatternType.SOLID_FOREGROUND && colorRelleno != null) {
            idRelleno = indice(rellenos, "<fill><patternFill patternType=\"solid\"><fgColor rgb=\"FF" + colorRelleno + "\"/><bgColor indexed=\"64\"/></patternFill></fill>");
        }

        int idFormato = formatoNumero(estilo.getDataFormatString());

        String horizontal = horizontal(estilo.getAlignment());
        String vertical = vertical(estilo.getVerticalAlignment());
        StringBuilder xf = new StringBuilder("<xf numFmtId=\"").append(idFormato).append("\" fontId=\"").append(idFuente).append("\" fillId=\"").append(idRelleno)
                .append("\" borderId=\"0\" xfId=\"0\" applyNumberFormat=\"1\" applyFont=\"1\" applyFill=\"1\" applyAlignment=\"1\"><alignment");
        if (horizontal != null) {
            xf.append(" horizontal=\"").append(horizontal).append("\"");
        }
        xf.append(" vertical=\"").append(vertical).append("\"");
        if (estilo.getWrapText()) {
            xf.append(" wrapText=\"1\"");
        }
        xf.append("/></xf>");

        int id = indice(estilos, xf.toString());
        estiloPorIndice.put(estilo.getIndex(), id);
        return id;
    }

    private int formatoNumero(String codigo) {
        if (codigo == null || codigo.equalsIgnoreCase("General")) {
            return 0;
        }
        switch (codigo) {
            case "0":
                return 1;
            case "0.00":
                return 2;
            case "#,##0":
                return 3;
            case "#,##0.00":
                return 4;
            case "@":
                return 49;
            default:
                return 164 + indice(formatosNumero, codigo);
        }
    }

    private String estilos() {
        StringBuilder xml = new StringBuilder("<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>"
                + "<styleSheet xmlns=\"http://schemas.openxmlformats.org/spreadsheetml/2006/main\">");
        if (!formatosNumero.isEmpty()) {
            xml.append("<numFmts count=\"").append(formatosNumero.size()).append("\">");
            for (int i = 0; i < formatosNumero.size(); i++) {
                xml.append("<numFmt numFmtId=\"").append(164 + i).append("\" formatCode=\"").append(xml(formatosNumero.get(i))).append("\"/>");
            }
            xml.append("</numFmts>");
        }
        lista(xml, "fonts", fuentes);
        lista(xml, "fills", rellenos);
        xml.append("<borders count=\"1\"><border><left/><right/><top/><bottom/><diagonal/></border></borders>");
        xml.append("<cellStyleXfs count=\"1\"><xf numFmtId=\"0\" fontId=\"0\" fillId=\"0\" borderId=\"0\"/></cellStyleXfs>");
        lista(xml, "cellXfs", estilos);
        xml.append("<cellStyles count=\"1\"><cellStyle name=\"Normal\" xfId=\"0\" builtinId=\"0\"/></cellStyles>");
        lista(xml, "dxfs", dxfs);
        xml.append("</styleSheet>");
        return xml.toString();
    }

    private static void lista(StringBuilder xml, String nombre, List<String> elementos) {
        xml.append("<").append(nombre).append(" count=\"").append(elementos.size()).append("\">");
        for (String elemento : elementos) {
            xml.append(elemento);
        }
        xml.append("</").append(nombre).append(">");
    }

    private String color(short indice) {
        if (indice == COLOR_AUTOMATICO || indice == COLOR_NEGRO) {
            return null;
        }
        HSSFColor color = libro.getCustomPalette().getColor(indice);
        if (color == null) {
            return null;
        }
        short[] rgb = color.getTriplet();
        return String.format("%02X%02X%02X", rgb[0], rgb[1], rgb[2]);
    }

    private static String horizontal(HorizontalAlignment alineacion) {
        switch (alineacion) {
            case LEFT:
                return "left";
            case CENTER:
                return "center";
            case RIGHT:
                return "right";
            default:
                return null;
        }
    }

    private static String vertical(VerticalAlignment alineacion) {
        switch (alineacion) {
            case TOP:
                return "top";
            case CENTER:
                return "center";
            default:
                return "bottom";
        }
    }

    private static int indice(List<String> lista, String valor) {
        int existente = lista.indexOf(valor);
        if (existente >= 0) {
            return existente;
        }
        lista.add(valor);
        return lista.size() - 1;
    }

    public static String referencia(int columna, int fila) {
        StringBuilder letras = new StringBuilder();
        for (int c = columna + 1; c > 0; c = (c - 1) / 26) {
            letras.insert(0, (char) ('A' + (c - 1) % 26));
        }
        return letras.toString() + (fila + 1);
    }

    private static String numero(double valor) {
        if (Double.isNaN(valor) || Double.isInfinite(valor)) {
            return "0";
        }
        return BigDecimal.valueOf(valor).stripTrailingZeros().toPlainString();
    }

    private static String xml(String texto) {
        if (texto == null) {
            return "";
        }
        StringBuilder limpio = new StringBuilder(texto.length());
        for (char c : texto.toCharArray()) {
            switch (c) {
                case '&':
                    limpio.append("&amp;");
                    break;
                case '<':
                    limpio.append("&lt;");
                    break;
                case '>':
                    limpio.append("&gt;");
                    break;
                case '"':
                    limpio.append("&quot;");
                    break;
                default:
                    if (c >= 0x20 || c == '\t' || c == '\n' || c == '\r') {
                        limpio.append(c);
                    }
            }
        }
        return limpio.toString();
    }

    private static void entrada(ZipOutputStream zip, String nombre, String contenido) throws IOException {
        zip.putNextEntry(new ZipEntry(nombre));
        Writer escritor = new OutputStreamWriter(zip, StandardCharsets.UTF_8);
        escritor.write(contenido);
        escritor.flush();
        zip.closeEntry();
    }
}
