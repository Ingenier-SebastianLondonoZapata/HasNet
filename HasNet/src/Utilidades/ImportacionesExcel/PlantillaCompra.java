package Utilidades.ImportacionesExcel;

import Dao.Productos.DaoProducto;
import Utilidades.Constantes;
import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import org.apache.poi.hssf.usermodel.HSSFCell;
import org.apache.poi.hssf.usermodel.HSSFRow;
import org.apache.poi.hssf.usermodel.HSSFSheet;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;

public class PlantillaCompra implements DescargadorPlantillas.Personalizador {

    private static final int PRIMERA_FILA_DATOS = 1;
    private static final int ULTIMA_FILA_DATOS = 2500;

    private static final int OPCIONES_MEDIDA = 0;
    private static final int OPCIONES_IVA = 1;
    private static final int OPCIONES_IMPOCONSUMO = 2;

    private static final int OPCIONES_COLOR = 3;

    private final boolean productosDetallados;
    private final int columnaIva;
    private final int columnaImpoconsumo;
    private final int columnaMedida;
    private final DaoProducto daoProducto = new DaoProducto();

    public PlantillaCompra(boolean productosDetallados) {
        this.productosDetallados = productosDetallados;
        int primera = productosDetallados ? 9 : 3;
        this.columnaIva = primera;
        this.columnaImpoconsumo = primera + 1;
        this.columnaMedida = primera + 3;
    }

    @Override
    public void personalizar(HSSFWorkbook libro, ConvertidorXlsx xlsx) throws IOException {
        List<String> unidades;
        try {
            unidades = daoProducto.obtenerNombresUnidadesMedida();
        } catch (SQLException ex) {
            throw new IOException("No se pudieron consultar las unidades de medida: " + ex.getMessage(), ex);
        }
        personalizar(libro, xlsx, unidades, productosDetallados ? ListasColorTalla.consultar(daoProducto) : null);
    }

    void personalizar(HSSFWorkbook libro, ConvertidorXlsx xlsx, List<String> unidades, ListasColorTalla listasColorTalla) {
        HSSFSheet hoja = libro.getSheetAt(0);
        HSSFSheet opciones = libro.getSheetAt(1);

        escribirOpciones(opciones, OPCIONES_MEDIDA, "Unidades de medida", unidades);
        escribirOpciones(opciones, OPCIONES_IVA, "Iva %", texto(Constantes.TARIFAS_IVAS_PERMITIDOS));
        escribirOpciones(opciones, OPCIONES_IMPOCONSUMO, "Impoconsumo %", texto(Constantes.TARIFAS_IMPOCONSUMO_PERMITIDOS));

        agregarLista(xlsx, opciones, columnaMedida, OPCIONES_MEDIDA, unidades.size(), "Medida", "Seleccione una unidad de medida de la lista.");
        agregarLista(xlsx, opciones, columnaIva, OPCIONES_IVA, Constantes.TARIFAS_IVAS_PERMITIDOS.size(), "Iva %",
                "Seleccione una tarifa de IVA de la lista: " + Constantes.TARIFAS_IVAS_PERMITIDOS);
        agregarLista(xlsx, opciones, columnaImpoconsumo, OPCIONES_IMPOCONSUMO, Constantes.TARIFAS_IMPOCONSUMO_PERMITIDOS.size(), "Impoconsumo %",
                "Seleccione una tarifa de impoconsumo de la lista: " + Constantes.TARIFAS_IMPOCONSUMO_PERMITIDOS);
        if (listasColorTalla != null) {
            listasColorTalla.agregar(hoja, opciones, xlsx, OPCIONES_COLOR);
            PlantillaInventarioDetallado.columnaFecha(libro, xlsx);
        }
    }

    private List<String> texto(List<Integer> tarifas) {
        List<String> valores = new ArrayList<>();
        for (Integer tarifa : tarifas) {
            valores.add(String.valueOf(tarifa));
        }
        return valores;
    }

    private void escribirOpciones(HSSFSheet opciones, int columna, String titulo, List<String> valores) {
        celda(opciones, 0, columna).setCellValue(titulo);
        for (int i = 0; i < valores.size(); i++) {
            HSSFCell celda = celda(opciones, i + 1, columna);
            try {
                celda.setCellValue(Double.parseDouble(valores.get(i)));
            } catch (NumberFormatException e) {
                celda.setCellValue(valores.get(i));
            }
        }
        opciones.setColumnWidth(columna, 6000);
    }

    private void agregarLista(ConvertidorXlsx xlsx, HSSFSheet opciones, int columna, int columnaOpciones, int cantidad, String titulo, String mensaje) {
        if (cantidad == 0) {
            return;
        }
        xlsx.validacionLista(0, ConvertidorXlsx.rangoColumna(columna, PRIMERA_FILA_DATOS, ULTIMA_FILA_DATOS),
                ConvertidorXlsx.rangoOpciones(opciones.getSheetName(), columnaOpciones, cantidad), titulo, mensaje);
    }

    private HSSFCell celda(HSSFSheet hoja, int fila, int columna) {
        HSSFRow row = hoja.getRow(fila) != null ? hoja.getRow(fila) : hoja.createRow(fila);
        return row.getCell(columna) != null ? row.getCell(columna) : row.createCell(columna);
    }
}
