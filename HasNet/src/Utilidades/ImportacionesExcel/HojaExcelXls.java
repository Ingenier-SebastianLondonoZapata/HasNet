package Utilidades.ImportacionesExcel;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.DateUtil;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;

class HojaExcelXls implements HojaExcel {

    private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final Sheet hoja;
    private final DataFormatter formateador;
    private final int filas;
    private final int columnas;

    HojaExcelXls(Sheet hoja) {
        this.hoja = hoja;
        this.formateador = new DataFormatter();
        this.formateador.setUseCachedValuesForFormulaCells(true);
        int ultimaFila = 0;
        int ultimaColumna = 0;
        for (Row fila : hoja) {
            for (Cell celda : fila) {
                if (celda.getCellType() != CellType.BLANK && !contenidoDe(celda).isEmpty()) {
                    ultimaFila = Math.max(ultimaFila, fila.getRowNum() + 1);
                    ultimaColumna = Math.max(ultimaColumna, celda.getColumnIndex() + 1);
                }
            }
        }
        this.filas = ultimaFila;
        this.columnas = ultimaColumna;
    }

    @Override
    public int filas() {
        return filas;
    }

    @Override
    public int columnas() {
        return columnas;
    }

    private Cell celda(int columna, int fila) {
        if (fila < 0 || columna < 0 || fila >= filas || columna >= columnas) {
            return null;
        }
        Row registro = hoja.getRow(fila);
        return registro == null ? null : registro.getCell(columna);
    }

    private static CellType tipo(Cell celda) {
        return celda.getCellType() == CellType.FORMULA ? celda.getCachedFormulaResultType() : celda.getCellType();
    }

    private static boolean esFecha(Cell celda) {
        return tipo(celda) == CellType.NUMERIC && DateUtil.isCellDateFormatted(celda);
    }

    @Override
    public String contenido(int columna, int fila) {
        Cell celda = celda(columna, fila);
        return celda == null ? "" : contenidoDe(celda);
    }

    private String contenidoDe(Cell celda) {
        CellType tipo = tipo(celda);
        if (tipo == CellType.STRING) {
            return celda.getStringCellValue();
        }
        if (tipo == CellType.BOOLEAN) {
            return celda.getBooleanCellValue() ? "TRUE" : "FALSE";
        }
        if (tipo == CellType.NUMERIC) {
            if (esFecha(celda)) {
                return celda.getLocalDateTimeCellValue().toLocalDate().format(FORMATO_FECHA);
            }
            return new BigDecimal(Double.toString(celda.getNumericCellValue())).stripTrailingZeros().toPlainString();
        }
        String texto = formateador.formatCellValue(celda);
        return texto == null ? "" : texto;
    }

    @Override
    public Double numero(int columna, int fila) {
        Cell celda = celda(columna, fila);
        if (celda == null || tipo(celda) != CellType.NUMERIC || esFecha(celda)) {
            return null;
        }
        return celda.getNumericCellValue();
    }

    @Override
    public LocalDate fecha(int columna, int fila) {
        Cell celda = celda(columna, fila);
        if (celda == null || !esFecha(celda)) {
            return null;
        }
        return celda.getLocalDateTimeCellValue().toLocalDate();
    }
}
