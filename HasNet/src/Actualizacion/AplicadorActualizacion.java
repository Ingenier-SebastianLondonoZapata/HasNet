package Actualizacion;

import Vista.Actualizacion.VistaActualizacion;
import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.DirectoryNotEmptyException;
import java.nio.file.FileSystemException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.stream.Stream;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

public final class AplicadorActualizacion {

    private static final String CARPETA_LIB = "lib";
    private static final String SUFIJO_RESPALDO = ".anterior";
    private static final long ESPERA_MAXIMA_MS = 120000;

    private final Path instalacion;
    private final Path paquete;
    private final String version;
    private VistaActualizacion vista;

    private AplicadorActualizacion(Path instalacion, Path paquete, String version) {
        this.instalacion = instalacion;
        this.paquete = paquete;
        this.version = version;
    }

    public static void main(String[] args) {
        if (args.length != 3) {
            System.exit(2);
        }
        new AplicadorActualizacion(Paths.get(args[0]), Paths.get(args[1]), args[2]).ejecutar();
    }

    private void ejecutar() {
        mostrarVentana();
        registrar("Inicio de la actualización a " + version + " en " + instalacion);
        boolean exito = false;
        try {
            aplicar();
            exito = true;
            registrar("Actualización a " + version + " aplicada");
        } catch (Exception ex) {
            registrar("Falló la actualización a " + version + ": " + detalle(ex));
            mostrarError("No se pudo instalar la actualización " + version + ". El sistema se abrirá con la versión anterior.\n\n" + ex.getMessage());
        }
        if (exito) {
            try {
                Files.deleteIfExists(paquete);
            } catch (IOException ex) {
                registrar("No se pudo borrar el paquete descargado: " + ex.getMessage());
            }
        }
        iniciarSistema();
        System.exit(0);
    }

    private void aplicar() throws IOException, InterruptedException {
        Path jar = instalacion.resolve(ServicioActualizacion.NOMBRE_JAR);
        Path jarRespaldo = instalacion.resolve(ServicioActualizacion.NOMBRE_JAR + SUFIJO_RESPALDO);
        Path lib = instalacion.resolve(CARPETA_LIB);
        Path libRespaldo = instalacion.resolve(CARPETA_LIB + SUFIJO_RESPALDO);

        vista.mostrarIndeterminado("Esperando a que el sistema se cierre...");
        Files.deleteIfExists(jarRespaldo);
        borrarCarpeta(libRespaldo);
        esperarYMover(jar, jarRespaldo);

        vista.mostrarIndeterminado("Instalando la nueva versión...");
        try {
            if (Files.isDirectory(lib)) {
                Files.move(lib, libRespaldo);
            }
            extraer();
            if (!Files.isRegularFile(jar)) {
                throw new IOException("El paquete no contiene " + ServicioActualizacion.NOMBRE_JAR);
            }
        } catch (IOException | RuntimeException ex) {
            restaurar(jar, jarRespaldo, lib, libRespaldo);
            throw ex;
        }
    }

    private void esperarYMover(Path origen, Path destino) throws IOException, InterruptedException {
        long limite = System.currentTimeMillis() + ESPERA_MAXIMA_MS;
        while (true) {
            try {
                Files.move(origen, destino);
                return;
            } catch (FileSystemException ex) {
                if (System.currentTimeMillis() > limite) {
                    throw new IOException("El sistema anterior no se cerró a tiempo", ex);
                }
                Thread.sleep(500);
            }
        }
    }

    private void extraer() throws IOException {
        Path base = instalacion.toAbsolutePath().normalize();
        try (ZipInputStream zip = new ZipInputStream(Files.newInputStream(paquete))) {
            ZipEntry entrada;
            while ((entrada = zip.getNextEntry()) != null) {
                String nombre = entrada.getName().replace('\\', '/');
                boolean permitido = nombre.equals(ServicioActualizacion.NOMBRE_JAR) || nombre.startsWith(CARPETA_LIB + "/");
                Path destino = base.resolve(nombre).normalize();
                if (!permitido || !destino.startsWith(base)) {
                    throw new IOException("El paquete contiene una ruta no permitida: " + nombre);
                }
                if (entrada.isDirectory()) {
                    Files.createDirectories(destino);
                } else {
                    Files.createDirectories(destino.getParent());
                    Files.copy(zip, destino, StandardCopyOption.REPLACE_EXISTING);
                }
            }
        }
    }

    private void restaurar(Path jar, Path jarRespaldo, Path lib, Path libRespaldo) {
        try {
            if (Files.exists(jarRespaldo)) {
                Files.move(jarRespaldo, jar, StandardCopyOption.REPLACE_EXISTING);
            }
            if (Files.isDirectory(libRespaldo)) {
                borrarCarpeta(lib);
                Files.move(libRespaldo, lib);
            }
            registrar("Se restauró la versión anterior");
        } catch (IOException ex) {
            registrar("No se pudo restaurar la versión anterior: " + detalle(ex));
        }
    }

    private void iniciarSistema() {
        try {
            Path salida = ServicioActualizacion.carpetaDescargas().resolve("inicio-sistema.log");
            new ProcessBuilder(ServicioActualizacion.ejecutableJava(), "-jar", instalacion.resolve(ServicioActualizacion.NOMBRE_JAR).toString())
                    .directory(instalacion.toFile())
                    .redirectErrorStream(true)
                    .redirectOutput(ProcessBuilder.Redirect.to(salida.toFile()))
                    .start();
            registrar("Sistema iniciado con la versión " + version);
        } catch (IOException ex) {
            registrar("No se pudo abrir el sistema: " + detalle(ex));
            mostrarError("La actualización terminó pero no se pudo abrir el sistema. Ábralo desde el acceso directo.");
        }
    }

    private static void borrarCarpeta(Path carpeta) throws IOException {
        if (!Files.exists(carpeta)) {
            return;
        }
        try (Stream<Path> rutas = Files.walk(carpeta)) {
            for (Path ruta : (Iterable<Path>) rutas.sorted(Comparator.reverseOrder())::iterator) {
                try {
                    Files.delete(ruta);
                } catch (DirectoryNotEmptyException ex) {
                    throw new IOException("No se pudo borrar " + ruta, ex);
                }
            }
        }
    }

    private void mostrarVentana() {
        try {
            SwingUtilities.invokeAndWait(() -> {
                vista = new VistaActualizacion(version);
                vista.setVisible(true);
            });
        } catch (Exception ex) {
            registrar("No se pudo mostrar la ventana de actualización: " + ex.getMessage());
        }
    }

    private void mostrarError(String mensaje) {
        try {
            SwingUtilities.invokeAndWait(() -> {
                if (vista != null) {
                    vista.setVisible(false);
                }
                JOptionPane.showMessageDialog(null, mensaje, "HasNet - Actualización", JOptionPane.ERROR_MESSAGE);
            });
        } catch (Exception ex) {
            registrar("No se pudo mostrar el error: " + ex.getMessage());
        }
    }

    static void registrar(String mensaje) {
        try {
            Path log = ServicioActualizacion.carpetaDescargas().resolve("actualizacion.log");
            Files.write(log, (LocalDateTime.now() + " " + mensaje + System.lineSeparator()).getBytes(StandardCharsets.UTF_8),
                    StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (IOException ex) {
            System.err.println(mensaje);
        }
    }

    private static String detalle(Exception ex) {
        StringWriter texto = new StringWriter();
        ex.printStackTrace(new PrintWriter(texto));
        return texto.toString();
    }
}
