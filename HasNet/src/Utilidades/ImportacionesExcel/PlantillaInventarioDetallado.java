package Utilidades.ImportacionesExcel;

import Dao.Productos.DaoProducto;
import java.io.IOException;
import org.apache.poi.hssf.usermodel.HSSFSheet;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;

public class PlantillaInventarioDetallado implements DescargadorPlantillas.Personalizador {

    private final DaoProducto daoProducto = new DaoProducto();

    @Override
    public void personalizar(HSSFWorkbook libro, ConvertidorXlsx xlsx) throws IOException {
        personalizar(libro, xlsx, ListasColorTalla.consultar(daoProducto));
    }

    void personalizar(HSSFWorkbook libro, ConvertidorXlsx xlsx, ListasColorTalla listas) {
        HSSFSheet opciones = libro.getNumberOfSheets() > 1 ? libro.getSheetAt(1) : libro.createSheet("Opciones");
        listas.agregar(libro.getSheetAt(0), opciones, xlsx, 0);
    }
}
