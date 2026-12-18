package Utilidades.ImportacionesExcel;

import Dao.Productos.DaoProducto;
import java.io.IOException;
import java.text.Normalizer;
import org.apache.poi.hssf.usermodel.HSSFCell;
import org.apache.poi.hssf.usermodel.HSSFCellStyle;
import org.apache.poi.hssf.usermodel.HSSFRow;
import org.apache.poi.hssf.usermodel.HSSFSheet;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.HorizontalAlignment;

public class PlantillaInventarioDetallado implements DescargadorPlantillas.Personalizador {

    private static final int PRIMERA_FILA_DATOS = 1;
    private static final int ULTIMA_FILA_DATOS = 2500;
    private static final String FORMATO_FECHA = "dd/mm/yyyy";

    private final DaoProducto daoProducto = new DaoProducto();

    @Override
    public void personalizar(HSSFWorkbook libro, ConvertidorXlsx xlsx) throws IOException {
        personalizar(libro, xlsx, ListasColorTalla.consultar(daoProducto));
    }

    void personalizar(HSSFWorkbook libro, ConvertidorXlsx xlsx, ListasColorTalla listas) {
        HSSFSheet opciones = libro.getNumberOfSheets() > 1 ? libro.getSheetAt(1) : libro.createSheet("Opciones");
        listas.agregar(libro.getSheetAt(0), opciones, xlsx, 0);
        columnaFecha(libro, xlsx);
    }

    static void columnaFecha(HSSFWorkbook libro, ConvertidorXlsx xlsx) {
        HSSFSheet hoja = libro.getSheetAt(0);
        int columna = buscarColumna(hoja, "fechavencimiento", "fechavence");
        if (columna < 0) {
            return;
        }

        HSSFCellStyle estilo = libro.createCellStyle();
        estilo.setDataFormat(libro.createDataFormat().getFormat(FORMATO_FECHA));
        estilo.setAlignment(HorizontalAlignment.CENTER);

        for (int fila = PRIMERA_FILA_DATOS; fila <= ULTIMA_FILA_DATOS; fila++) {
            HSSFRow row = hoja.getRow(fila) != null ? hoja.getRow(fila) : hoja.createRow(fila);
            HSSFCell celda = row.getCell(columna) != null ? row.getCell(columna) : row.createCell(columna);
            celda.setCellStyle(estilo);
        }

        xlsx.validacionFecha(0, ConvertidorXlsx.rangoColumna(columna, PRIMERA_FILA_DATOS, ULTIMA_FILA_DATOS),
                "Fecha de vencimiento", "Seleccione la fecha en el calendario (doble clic) o escríbala como dd/mm/aaaa");
    }

    private static int buscarColumna(HSSFSheet hoja, String... nombres) {
        HSSFRow encabezado = hoja.getRow(0);
        if (encabezado == null) {
            return -1;
        }
        for (Cell celda : encabezado) {
            if (celda.getCellType() != CellType.STRING) {
                continue;
            }
            String titulo = Normalizer.normalize(celda.getStringCellValue(), Normalizer.Form.NFD).replaceAll("\\p{M}", "")
                    .toLowerCase().replaceAll("[^a-z0-9]", "");
            for (String nombre : nombres) {
                if (nombre.equals(titulo)) {
                    return celda.getColumnIndex();
                }
            }
        }
        return -1;
    }
}
