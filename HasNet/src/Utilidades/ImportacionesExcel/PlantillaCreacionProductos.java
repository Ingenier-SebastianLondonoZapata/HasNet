package Utilidades.ImportacionesExcel;

import Dao.Productos.DaoGrupo;
import Dao.Productos.DaoProducto;
import Utilidades.Constantes;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.sql.SQLException;
import java.util.List;
import org.apache.poi.hssf.usermodel.DVConstraint;
import org.apache.poi.hssf.usermodel.HSSFCell;
import org.apache.poi.hssf.usermodel.HSSFDataValidation;
import org.apache.poi.hssf.usermodel.HSSFRow;
import org.apache.poi.hssf.usermodel.HSSFSheet;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.ss.util.CellRangeAddressList;

public class PlantillaCreacionProductos implements DescargadorPlantillas.Personalizador {

    private static final int COLUMNA_GRUPO = 3;
    private static final int COLUMNA_SUBGRUPO = 4;
    private static final int COLUMNA_UNIDAD = 5;
    private static final int COLUMNA_IVA = 7;
    private static final int COLUMNA_IMPOCONSUMO = 8;
    private static final int OPCIONES_IVA = 1;
    private static final int OPCIONES_IMPOCONSUMO = 2;
    private static final int FILAS_OPCIONES_A_LIMPIAR = 50;
    private static final int PRIMERA_FILA_DATOS = 1;
    private static final int ULTIMA_FILA_DATOS = 1001;

    private final DaoGrupo daoGrupo = new DaoGrupo();
    private final DaoProducto daoProducto = new DaoProducto();

    @Override
    public void personalizar(File archivo) throws IOException {
        List<String> grupos;
        List<String> subgrupos;
        List<String> unidades;
        try {
            grupos = daoGrupo.obtenerNombresGrupos();
            subgrupos = daoGrupo.obtenerNombresSubgrupos();
            unidades = daoProducto.obtenerNombresUnidadesMedida();
        } catch (SQLException ex) {
            throw new IOException("No se pudieron consultar los grupos, subgrupos y unidades de medida: " + ex.getMessage(), ex);
        }
        personalizar(archivo, grupos, subgrupos, unidades);
    }

    void personalizar(File archivo, List<String> grupos, List<String> subgrupos, List<String> unidades) throws IOException {
        HSSFWorkbook libro;
        try (InputStream in = new FileInputStream(archivo)) {
            libro = new HSSFWorkbook(in);
        }

        HSSFSheet hoja = libro.getSheetAt(0);
        HSSFSheet opciones = libro.getSheetAt(1);

        escribirOpciones(opciones, COLUMNA_GRUPO, "Grupos", grupos);
        escribirOpciones(opciones, COLUMNA_SUBGRUPO, "Subgrupos", subgrupos);
        escribirOpciones(opciones, COLUMNA_UNIDAD, "Unidades de medida", unidades);
        escribirTarifas(opciones, OPCIONES_IVA, "Tipos de ivas", Constantes.TARIFAS_IVAS_PERMITIDOS);
        escribirTarifas(opciones, OPCIONES_IMPOCONSUMO, "Tipos de impoconsumo", Constantes.TARIFAS_IMPOCONSUMO_PERMITIDOS);

        agregarLista(hoja, opciones, COLUMNA_GRUPO, COLUMNA_GRUPO, grupos.size(), "Grupo", "Seleccione una opción de la lista.");
        agregarLista(hoja, opciones, COLUMNA_SUBGRUPO, COLUMNA_SUBGRUPO, subgrupos.size(), "Subgrupo", "Seleccione una opción de la lista.");
        agregarLista(hoja, opciones, COLUMNA_UNIDAD, COLUMNA_UNIDAD, unidades.size(), "Unidad de medida", "Seleccione una opción de la lista.");
        agregarLista(hoja, opciones, COLUMNA_IVA, OPCIONES_IVA, Constantes.TARIFAS_IVAS_PERMITIDOS.size(), "% Iva",
                "Seleccione una tarifa de IVA de la lista: " + Constantes.TARIFAS_IVAS_PERMITIDOS);
        agregarLista(hoja, opciones, COLUMNA_IMPOCONSUMO, OPCIONES_IMPOCONSUMO, Constantes.TARIFAS_IMPOCONSUMO_PERMITIDOS.size(), "% Impoconsumo",
                "Seleccione una tarifa de impoconsumo de la lista: " + Constantes.TARIFAS_IMPOCONSUMO_PERMITIDOS);

        try (OutputStream out = new FileOutputStream(archivo)) {
            libro.write(out);
        }
    }

    private void escribirOpciones(HSSFSheet opciones, int columna, String titulo, List<String> valores) {
        celda(opciones, 0, columna).setCellValue(titulo);
        for (int i = 0; i < valores.size(); i++) {
            celda(opciones, i + 1, columna).setCellValue(valores.get(i));
        }
    }

    private void escribirTarifas(HSSFSheet opciones, int columna, String titulo, List<Integer> tarifas) {
        for (int fila = 1; fila <= FILAS_OPCIONES_A_LIMPIAR; fila++) {
            HSSFRow row = opciones.getRow(fila);
            if (row != null && row.getCell(columna) != null) {
                row.removeCell(row.getCell(columna));
            }
        }
        celda(opciones, 0, columna).setCellValue(titulo);
        for (int i = 0; i < tarifas.size(); i++) {
            celda(opciones, i + 1, columna).setCellValue(tarifas.get(i));
        }
    }

    private HSSFCell celda(HSSFSheet hoja, int fila, int columna) {
        HSSFRow row = hoja.getRow(fila) != null ? hoja.getRow(fila) : hoja.createRow(fila);
        return row.getCell(columna) != null ? row.getCell(columna) : row.createCell(columna);
    }

    private void agregarLista(HSSFSheet hoja, HSSFSheet opciones, int columna, int columnaOpciones, int cantidad, String titulo, String mensaje) {
        if (cantidad == 0) {
            return;
        }

        char letra = (char) ('A' + columnaOpciones);
        String rango = "'" + opciones.getSheetName() + "'!$" + letra + "$2:$" + letra + "$" + (cantidad + 1);

        HSSFDataValidation validacion = new HSSFDataValidation(
                new CellRangeAddressList(PRIMERA_FILA_DATOS, ULTIMA_FILA_DATOS, columna, columna),
                DVConstraint.createFormulaListConstraint(rango));
        validacion.setSuppressDropDownArrow(false);
        validacion.setEmptyCellAllowed(true);
        validacion.setShowErrorBox(true);
        validacion.createErrorBox(titulo, mensaje);
        hoja.addValidationData(validacion);
    }
}
