package Utilidades.ImportacionesExcel;

import java.io.File;
import java.io.IOException;
import java.util.logging.Level;
import java.util.logging.Logger;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.poifs.filesystem.POIFSFileSystem;

class LibroExcelXls implements LibroExcel {

    private final POIFSFileSystem archivoPoi;
    private final HSSFWorkbook libro;

    LibroExcelXls(File archivo) throws IOException {
        POIFSFileSystem sistema = null;
        try {
            sistema = new POIFSFileSystem(archivo, true);
            libro = new HSSFWorkbook(sistema.getRoot(), true);
            archivoPoi = sistema;
        } catch (IOException | RuntimeException ex) {
            if (sistema != null) {
                sistema.close();
            }
            throw new IOException("El archivo no es un Excel válido (.xls o .xlsx)", ex);
        }
    }

    @Override
    public int cantidadHojas() {
        return libro.getNumberOfSheets();
    }

    @Override
    public HojaExcel hoja(int indice) throws IOException {
        if (indice < 0 || indice >= libro.getNumberOfSheets()) {
            throw new IOException("El archivo no tiene la hoja " + (indice + 1));
        }
        return new HojaExcelXls(libro.getSheetAt(indice));
    }

    @Override
    public void close() {
        try {
            libro.close();
            archivoPoi.close();
        } catch (IOException ex) {
            Logger.getLogger(LibroExcelXls.class.getName()).log(Level.WARNING, "No se pudo cerrar el libro", ex);
        }
    }
}
