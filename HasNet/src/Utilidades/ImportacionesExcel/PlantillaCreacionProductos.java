package Utilidades.ImportacionesExcel;

import Dao.Productos.DaoGrupo;
import Dao.Productos.DaoProducto;
import Enums.ColumnaPlantillaProductos;
import Utilidades.Constantes;
import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import org.apache.poi.hssf.usermodel.HSSFCell;
import org.apache.poi.hssf.usermodel.HSSFRow;
import org.apache.poi.hssf.usermodel.HSSFSheet;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.ss.usermodel.CellType;

public class PlantillaCreacionProductos implements DescargadorPlantillas.Personalizador {

    private static final int OPCIONES_TIPO = 0;
    private static final int OPCIONES_IVA = 1;
    private static final int OPCIONES_IMPOCONSUMO = 2;
    private static final int OPCIONES_GRUPO = 3;
    private static final int OPCIONES_SUBGRUPO = 4;
    private static final int OPCIONES_UNIDAD = 5;
    private static final int FILAS_OPCIONES_A_LIMPIAR = 50;
    private static final int PRIMERA_FILA_DATOS = 1;
    private static final int ULTIMA_FILA_DATOS = 1001;
    private static final String ENCABEZADO_TIPO = "tipo de producto";
    private static final String ENCABEZADO_INVENTARIO = "inventario inicial";

    private final DaoGrupo daoGrupo = new DaoGrupo();
    private final DaoProducto daoProducto = new DaoProducto();

    @Override
    public void personalizar(HSSFWorkbook libro, ConvertidorXlsx xlsx) throws IOException {
        agregarTiposEInventario(libro, xlsx);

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
        agregarDatosDelSistema(libro, xlsx, grupos, subgrupos, unidades);
    }

    void agregarTiposEInventario(HSSFWorkbook libro, ConvertidorXlsx xlsx) {
        HSSFSheet hoja = libro.getSheetAt(0);
        HSSFSheet opciones = libro.getSheetAt(1);

        int columnaTipo = columna(hoja, ENCABEZADO_TIPO);
        if (columnaTipo < 0) {
            return;
        }
        agregarLista(xlsx, opciones, columnaTipo, OPCIONES_TIPO, cantidadOpciones(opciones, OPCIONES_TIPO),
                "Tipo de producto", "Seleccione un tipo de producto de la lista.");

        int columnaInventario = columna(hoja, ENCABEZADO_INVENTARIO);
        if (columnaInventario < 0) {
            return;
        }
        String tipo = "$" + ConvertidorXlsx.referencia(columnaTipo, PRIMERA_FILA_DATOS);
        String inventario = ConvertidorXlsx.referencia(columnaInventario, PRIMERA_FILA_DATOS);
        String noEsNormal = "AND(" + tipo + "<>\"\",UPPER(" + tipo + ")<>\"NORMAL\")";
        String rangoInventario = ConvertidorXlsx.rangoColumna(columnaInventario, PRIMERA_FILA_DATOS, ULTIMA_FILA_DATOS);

        xlsx.validacionPersonalizada(0, rangoInventario, "OR(NOT(" + noEsNormal + ")," + inventario + "=0)", "Inventario inicial",
                "Los productos de tipo diferente a Normal se crean con inventario 0. Cargue sus unidades desde Inventario inicial.");
        xlsx.formatoCondicional(0, rangoInventario, "AND(" + noEsNormal + "," + inventario + "<>0)", "FFC7CE", "9C0006");
        xlsx.formatoCondicional(0, rangoInventario, noEsNormal, "D9D9D9", "808080");
    }

    void agregarDatosDelSistema(HSSFWorkbook libro, ConvertidorXlsx xlsx, List<String> grupos, List<String> subgrupos, List<String> unidades) {
        HSSFSheet hoja = libro.getSheetAt(0);
        HSSFSheet opciones = libro.getSheetAt(1);

        escribirOpciones(opciones, OPCIONES_GRUPO, "Grupos", grupos);
        escribirOpciones(opciones, OPCIONES_SUBGRUPO, "Subgrupos", subgrupos);
        escribirOpciones(opciones, OPCIONES_UNIDAD, "Unidades de medida", unidades);
        escribirTarifas(opciones, OPCIONES_IVA, "Tipos de ivas", Constantes.TARIFAS_IVAS_PERMITIDOS);
        escribirTarifas(opciones, OPCIONES_IMPOCONSUMO, "Tipos de impoconsumo", Constantes.TARIFAS_IMPOCONSUMO_PERMITIDOS);

        agregarLista(xlsx, opciones, columna(hoja, ColumnaPlantillaProductos.GRUPO), OPCIONES_GRUPO, grupos.size(),
                "Grupo", "Seleccione una opción de la lista.");
        agregarLista(xlsx, opciones, columna(hoja, ColumnaPlantillaProductos.SUBGRUPO), OPCIONES_SUBGRUPO, subgrupos.size(),
                "Subgrupo", "Seleccione una opción de la lista.");
        agregarLista(xlsx, opciones, columna(hoja, ColumnaPlantillaProductos.UNIDAD_MEDIDA), OPCIONES_UNIDAD, unidades.size(),
                "Unidad de medida", "Seleccione una opción de la lista.");
        agregarLista(xlsx, opciones, columna(hoja, ColumnaPlantillaProductos.IVA), OPCIONES_IVA, Constantes.TARIFAS_IVAS_PERMITIDOS.size(),
                "% Iva", "Seleccione una tarifa de IVA de la lista: " + Constantes.TARIFAS_IVAS_PERMITIDOS);
        agregarLista(xlsx, opciones, columna(hoja, ColumnaPlantillaProductos.IMPOCONSUMO), OPCIONES_IMPOCONSUMO,
                Constantes.TARIFAS_IMPOCONSUMO_PERMITIDOS.size(), "% Impoconsumo",
                "Seleccione una tarifa de impoconsumo de la lista: " + Constantes.TARIFAS_IMPOCONSUMO_PERMITIDOS);
    }

    private int columna(HSSFSheet hoja, ColumnaPlantillaProductos columna) {
        return columna(hoja, columna.getEncabezado());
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

    private int cantidadOpciones(HSSFSheet opciones, int columna) {
        int cantidad = 0;
        for (int fila = 1; fila <= opciones.getLastRowNum(); fila++) {
            HSSFRow row = opciones.getRow(fila);
            HSSFCell celda = row == null ? null : row.getCell(columna);
            if (celda == null || celda.toString().trim().isEmpty()) {
                break;
            }
            cantidad++;
        }
        return cantidad;
    }

    private int columna(HSSFSheet hoja, String encabezado) {
        HSSFRow fila = hoja.getRow(0);
        if (fila == null) {
            return -1;
        }
        for (int c = 0; c < fila.getLastCellNum(); c++) {
            HSSFCell celda = fila.getCell(c);
            if (celda != null && celda.getCellType() == CellType.STRING
                    && celda.getStringCellValue().trim().equalsIgnoreCase(encabezado)) {
                return c;
            }
        }
        return -1;
    }

    private HSSFCell celda(HSSFSheet hoja, int fila, int columna) {
        HSSFRow row = hoja.getRow(fila) != null ? hoja.getRow(fila) : hoja.createRow(fila);
        return row.getCell(columna) != null ? row.getCell(columna) : row.createCell(columna);
    }

    private void agregarLista(ConvertidorXlsx xlsx, HSSFSheet opciones, int columna, int columnaOpciones, int cantidad, String titulo, String mensaje) {
        if (cantidad == 0 || columna < 0) {
            return;
        }
        xlsx.validacionLista(0, ConvertidorXlsx.rangoColumna(columna, PRIMERA_FILA_DATOS, ULTIMA_FILA_DATOS),
                ConvertidorXlsx.rangoOpciones(opciones.getSheetName(), columnaOpciones, cantidad), titulo, mensaje);
    }
}
