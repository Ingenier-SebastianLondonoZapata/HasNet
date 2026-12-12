package Utilidades;

import Controlador.Alertas.ControladorAlertas;
import java.awt.Component;
import java.io.File;
import java.io.IOException;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.swing.JFileChooser;
import javax.swing.filechooser.FileNameExtensionFilter;

public final class SelectorArchivos {

    private static final Logger LOGGER = Logger.getLogger(SelectorArchivos.class.getName());
    private static final String NOMBRE_CARPETA = "Seleccionar carpeta";
    private static File ultimaCarpeta;


    private SelectorArchivos() {
    }

    public static File guardar(Component padre, String titulo, String nombreSugerido, String descripcion, String extension) {
        try {
            List<File> nativos = nativo(DialogoWindows.Modo.GUARDAR, titulo, nombreSugerido, filtro(descripcion, extension), extension);
            if (nativos != null) {
                return primero(nativos);
            }
        } catch (IOException | RuntimeException ex) {
            LOGGER.log(Level.WARNING, "No se pudo abrir el selector de Windows, se usa el de Java", ex);
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            return null;
        }

        JFileChooser selector = selector(titulo, descripcion, extension);
        selector.setSelectedFile(new File(selector.getCurrentDirectory(), nombreSugerido));
        if (selector.showSaveDialog(padre) != JFileChooser.APPROVE_OPTION) {
            return null;
        }
        File destino = selector.getSelectedFile().getAbsoluteFile();
        if (extension != null && !destino.getName().toLowerCase().endsWith("." + extension.toLowerCase())) {
            destino = new File(destino.getPath() + "." + extension);
        }
        if (destino.exists() && !ControladorAlertas.option("El archivo " + destino.getName() + " ya existe. ¿Desea reemplazarlo?")) {
            return null;
        }
        return recordar(destino);
    }

    public static File abrir(Component padre, String titulo, String descripcion, String... extensiones) {
        return primero(abrir(padre, titulo, false, descripcion, extensiones));
    }

    public static List<File> abrirVarios(Component padre, String titulo, String descripcion, String... extensiones) {
        List<File> archivos = abrir(padre, titulo, true, descripcion, extensiones);
        return archivos == null ? Collections.<File>emptyList() : archivos;
    }

    public static File carpeta(Component padre, String titulo) {
        try {
            List<File> nativos = nativo(DialogoWindows.Modo.CARPETA, titulo, NOMBRE_CARPETA, "Carpetas|*.carpeta-hasnet", null);
            if (nativos != null) {
                File elegido = primero(nativos);
                if (elegido == null) {
                    return null;
                }
                File carpeta = elegido.isDirectory() ? elegido : elegido.getParentFile();
                ultimaCarpeta = carpeta;
                return carpeta;
            }
        } catch (IOException | RuntimeException ex) {
            LOGGER.log(Level.WARNING, "No se pudo abrir el selector de Windows, se usa el de Java", ex);
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            return null;
        }

        JFileChooser selector = selector(titulo, null);
        selector.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
        selector.setAcceptAllFileFilterUsed(false);
        if (selector.showOpenDialog(padre) != JFileChooser.APPROVE_OPTION) {
            return null;
        }
        File carpeta = selector.getSelectedFile().getAbsoluteFile();
        ultimaCarpeta = carpeta;
        return carpeta;
    }

    private static List<File> abrir(Component padre, String titulo, boolean varios, String descripcion, String... extensiones) {
        try {
            List<File> nativos = nativo(varios ? DialogoWindows.Modo.ABRIR_VARIOS : DialogoWindows.Modo.ABRIR, titulo, "", filtro(descripcion, extensiones),
                    extensiones.length == 0 ? null : extensiones[0]);
            if (nativos != null) {
                if (!nativos.isEmpty()) {
                    recordar(nativos.get(0));
                }
                return nativos;
            }
        } catch (IOException | RuntimeException ex) {
            LOGGER.log(Level.WARNING, "No se pudo abrir el selector de Windows, se usa el de Java", ex);
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            return null;
        }

        JFileChooser selector = selector(titulo, descripcion, extensiones);
        selector.setMultiSelectionEnabled(varios);
        if (selector.showOpenDialog(padre) != JFileChooser.APPROVE_OPTION) {
            return null;
        }
        List<File> archivos = varios ? Arrays.asList(selector.getSelectedFiles()) : Collections.singletonList(selector.getSelectedFile().getAbsoluteFile());
        if (!archivos.isEmpty()) {
            recordar(archivos.get(0));
        }
        return archivos;
    }

    private static String filtro(String descripcion, String... extensiones) {
        if (extensiones == null || extensiones.length == 0 || extensiones[0] == null) {
            return "Todos los archivos (*.*)|*.*";
        }
        StringBuilder patrones = new StringBuilder();
        for (String extension : extensiones) {
            patrones.append(patrones.length() == 0 ? "" : ";").append("*.").append(extension);
        }
        return (descripcion == null ? "Archivos" : descripcion) + " (" + patrones.toString().replace(";", ", ") + ")|" + patrones;
    }

    private static JFileChooser selector(String titulo, String descripcion, String... extensiones) {
        JFileChooser selector = ultimaCarpeta == null ? new JFileChooser() : new JFileChooser(ultimaCarpeta);
        selector.setDialogTitle(titulo);
        if (extensiones != null && extensiones.length > 0 && extensiones[0] != null) {
            selector.setFileFilter(new FileNameExtensionFilter(descripcion == null ? "Archivos" : descripcion, extensiones));
        }
        return selector;
    }

    private static File primero(List<File> archivos) {
        return archivos == null || archivos.isEmpty() ? null : archivos.get(0);
    }

    private static File recordar(File archivo) {
        if (archivo != null && archivo.getParentFile() != null) {
            ultimaCarpeta = archivo.getParentFile();
        }
        return archivo;
    }

    private static List<File> nativo(DialogoWindows.Modo modo, String titulo, String nombre, String filtro, String extension) throws IOException, InterruptedException {
        return DialogoWindows.mostrar(modo, titulo, nombre, filtro, extension, ultimaCarpeta);
    }}
