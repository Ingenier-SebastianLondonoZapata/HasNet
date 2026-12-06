package Utilidades.ImportacionesExcel;

import Dao.Productos.DaoProducto;
import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import org.apache.poi.hssf.usermodel.HSSFCell;
import org.apache.poi.hssf.usermodel.HSSFRow;
import org.apache.poi.hssf.usermodel.HSSFSheet;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellType;

final class ListasColorTalla {

    private static final int PRIMERA_FILA_DATOS = 1;
    private static final int ULTIMA_FILA_DATOS = 2500;

    private final List<String> colores;
    private final List<String> tallas;

    ListasColorTalla(List<String> colores, List<String> tallas) {
        this.colores = colores;
        this.tallas = tallas;
    }

    static ListasColorTalla consultar(DaoProducto daoProducto) throws IOException {
        try {
            return new ListasColorTalla(daoProducto.obtenerNombresColores(), daoProducto.obtenerNombresTallas());
        } catch (SQLException ex) {
            throw new IOException("No se pudieron consultar los colores y tallas: " + ex.getMessage(), ex);
        }
    }

    void agregar(HSSFSheet hoja, HSSFSheet opciones, ConvertidorXlsx xlsx, int primeraColumnaOpciones) {
        agregar(hoja, opciones, xlsx, "Color", "Colores", colores, primeraColumnaOpciones);
        agregar(hoja, opciones, xlsx, "Talla", "Tallas", tallas, primeraColumnaOpciones + 1);
    }

    private void agregar(HSSFSheet hoja, HSSFSheet opciones, ConvertidorXlsx xlsx, String titulo, String tituloOpciones, List<String> valores, int columnaOpciones) {
        celda(opciones, 0, columnaOpciones).setCellValue(tituloOpciones);
        for (int i = 0; i < valores.size(); i++) {
            celda(opciones, i + 1, columnaOpciones).setCellValue(valores.get(i));
        }
        opciones.setColumnWidth(columnaOpciones, 6000);

        int columna = buscarColumna(hoja, titulo);
        if (columna < 0 || valores.isEmpty()) {
            return;
        }

        xlsx.listaAbierta(0, ConvertidorXlsx.rangoColumna(columna, PRIMERA_FILA_DATOS, ULTIMA_FILA_DATOS),
                ConvertidorXlsx.rangoOpciones(opciones.getSheetName(), columnaOpciones, valores.size()));
    }

    private static int buscarColumna(HSSFSheet hoja, String titulo) {
        HSSFRow encabezado = hoja.getRow(0);
        if (encabezado == null) {
            return -1;
        }
        for (Cell celda : encabezado) {
            if (celda.getCellType() == CellType.STRING && titulo.equalsIgnoreCase(celda.getStringCellValue().trim())) {
                return celda.getColumnIndex();
            }
        }
        return -1;
    }

    private static HSSFCell celda(HSSFSheet hoja, int fila, int columna) {
        HSSFRow row = hoja.getRow(fila) != null ? hoja.getRow(fila) : hoja.createRow(fila);
        return row.getCell(columna) != null ? row.getCell(columna) : row.createCell(columna);
    }
}
