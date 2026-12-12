package Utilidades.ImportacionesExcel;

import Controlador.Alertas.ControladorAlertas;
import java.awt.Component;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.logging.Level;
import java.util.logging.Logger;
import Utilidades.SelectorArchivos;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;

public final class DescargadorPlantillas {

    public static final String CARPETA = "/Plantillas/";
    public static final String CARGAR_INVENTARIO = "CARGAR_INVENTARIO.xlsx";
    public static final String CARGAR_INVENTARIO_DETALLADO = "CARGAR_INVENTARIO_DETALLADO.xlsx";
    public static final String CARGAR_COMPRA = "CARGAR_COMPRA.xlsx";
    public static final String CARGAR_COMPRA_DETALLADA = "CARGAR_COMPRA_DETALLADA.xlsx";
    public static final String CREAR_PRODUCTOS = "CREAR_PRODUCTOS.xlsx";
    public static final String CREAR_PRODUCTOS_CON_INVENTARIO = "CREAR_PRODUCTOS_CON_INVENTARIO.xlsx";

    private static final String EXTENSION = ".xlsx";
    private static final Logger LOGGER = Logger.getLogger(DescargadorPlantillas.class.getName());

    private DescargadorPlantillas() {
    }

    public interface Personalizador {

        void personalizar(HSSFWorkbook libro, ConvertidorXlsx xlsx) throws IOException;
    }

    public static void descargar(Component padre, String nombreArchivo) {
        descargar(padre, nombreArchivo, null);
    }

    public static void descargar(Component padre, String nombreArchivo, Personalizador personalizador) {
        File destino = SelectorArchivos.guardar(padre, "Guardar plantilla", nombreArchivo, "Excel", "xlsx");
        if (destino == null) {
            return;
        }

        try {
            if (generar(nombreArchivo, personalizador, destino)) {
                ControladorAlertas.alert("La plantilla se guardó, pero no se pudo completar con los datos del sistema");
            }
        } catch (IOException | RuntimeException ex) {
            LOGGER.log(Level.SEVERE, null, ex);
            ControladorAlertas.alertFail("No se pudo guardar la plantilla: " + ex.getMessage());
            return;
        }

        ControladorAlertas.alertSuccess("Plantilla guardada en " + destino.getPath());
        abrir(destino);
    }

    static boolean generar(String nombreArchivo, Personalizador personalizador, File destino) throws IOException {
        String recurso = nombreArchivo.substring(0, nombreArchivo.length() - EXTENSION.length()) + ".xls";
        HSSFWorkbook libro;
        try (InputStream plantilla = DescargadorPlantillas.class.getResourceAsStream(CARPETA + recurso)) {
            if (plantilla == null) {
                throw new IOException("No se encontró la plantilla " + recurso + " dentro de la aplicación");
            }
            libro = new HSSFWorkbook(plantilla);
        }

        ConvertidorXlsx xlsx = new ConvertidorXlsx(libro);
        boolean incompleta = false;
        if (personalizador != null) {
            try {
                personalizador.personalizar(libro, xlsx);
            } catch (IOException | RuntimeException ex) {
                LOGGER.log(Level.SEVERE, "No se pudo completar la plantilla con los datos del sistema", ex);
                incompleta = true;
            }
        }

        usarArial(libro);
        for (int i = 1; i < libro.getNumberOfSheets(); i++) {
            libro.setSheetHidden(i, true);
        }
        xlsx.escribir(destino);
        return incompleta;
    }

    static void usarArial(HSSFWorkbook libro) {
        for (short i = 0; i <= libro.getNumberOfFonts(); i++) {
            if (i == 4) {
                continue;
            }
            try {
                libro.getFontAt(i).setFontName("Arial");
            } catch (RuntimeException ex) {
                LOGGER.log(Level.FINE, "Fuente sin registro en el indice " + i, ex);
            }
        }
    }

    private static void abrir(File archivo) {
        try {
            if (System.getProperty("os.name", "").toLowerCase().contains("win")) {
                new ProcessBuilder("rundll32", "url.dll,FileProtocolHandler", archivo.getAbsolutePath()).start();
            } else if (java.awt.Desktop.isDesktopSupported() && java.awt.Desktop.getDesktop().isSupported(java.awt.Desktop.Action.OPEN)) {
                java.awt.Desktop.getDesktop().open(archivo);
            } else {
                ControladorAlertas.alert("No se pudo abrir el archivo automáticamente, ábralo desde " + archivo.getPath());
            }
        } catch (IOException | RuntimeException ex) {
            LOGGER.log(Level.SEVERE, null, ex);
            ControladorAlertas.alert("La plantilla se guardó, pero no se pudo abrir automáticamente: " + ex.getMessage());
        }
    }
}
