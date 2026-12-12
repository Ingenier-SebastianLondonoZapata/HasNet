package Utilidades.ImportacionesExcel;

import Enums.ColumnaPlantillaProductos;
import Modelo.Productos.FilaImportacionRechazada;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.util.List;
import org.apache.poi.hssf.usermodel.HSSFCellStyle;
import org.apache.poi.hssf.usermodel.HSSFFont;
import org.apache.poi.hssf.usermodel.HSSFRow;
import org.apache.poi.hssf.usermodel.HSSFSheet;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;

public final class EscritorProductosRechazados {

    public static final String COLUMNA_MOTIVO = "Motivo";

    private EscritorProductosRechazados() {
    }

    public static void escribir(File destino, boolean conInventario, List<FilaImportacionRechazada> filas) throws IOException {
        List<ColumnaPlantillaProductos> columnas = ColumnaPlantillaProductos.columnas(conInventario);

        try (HSSFWorkbook libro = new HSSFWorkbook()) {
            HSSFSheet hoja = libro.createSheet("Hoja1");
            HSSFFont fuente = libro.createFont();
            fuente.setFontName("Arial");
            fuente.setFontHeightInPoints((short) 10);
            fuente.setBold(true);
            HSSFCellStyle negrita = libro.createCellStyle();
            negrita.setFont(fuente);

            HSSFRow encabezado = hoja.createRow(0);
            for (int c = 0; c < columnas.size(); c++) {
                encabezado.createCell(c).setCellValue(columnas.get(c).getEncabezado());
                encabezado.getCell(c).setCellStyle(negrita);
                hoja.setColumnWidth(c, (columnas.get(c) == ColumnaPlantillaProductos.DESCRIPCION ? 40 : 18) * 256);
            }
            encabezado.createCell(columnas.size()).setCellValue(COLUMNA_MOTIVO);
            encabezado.getCell(columnas.size()).setCellStyle(negrita);
            hoja.setColumnWidth(columnas.size(), 70 * 256);

            int fila = 1;
            for (FilaImportacionRechazada rechazada : filas) {
                HSSFRow registro = hoja.createRow(fila);
                for (int c = 0; c < columnas.size(); c++) {
                    Object valor = rechazada.getFila().getValor(columnas.get(c));
                    if (valor instanceof Double) {
                        registro.createCell(c).setCellValue((Double) valor);
                    } else if (valor != null) {
                        registro.createCell(c).setCellValue(valor.toString());
                    }
                }
                registro.createCell(columnas.size()).setCellValue("Fila " + rechazada.getFila().getNumeroFila() + ": " + rechazada.getMotivo());
                fila++;
            }

            try (OutputStream salida = new FileOutputStream(destino)) {
                libro.write(salida);
            }
        } catch (RuntimeException ex) {
            throw new IOException("No se pudo escribir el archivo " + destino.getName() + ": " + ex.getMessage(), ex);
        }
    }
}
