package Actualizacion;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URISyntaxException;
import java.net.URL;
import java.net.URLConnection;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;

public final class ServicioActualizacion {

    public static final String NOMBRE_JAR = "HasNet.jar";

    private static final String URL_PUBLICACIONES = "https://github.com/gestion-hasnet/HasNet-Actualizaciones/releases/latest/download/";
    private static final int TIEMPO_CONEXION = 5000;
    private static final int TIEMPO_LECTURA_MANIFIESTO = 8000;
    private static final int TIEMPO_LECTURA_PAQUETE = 30000;
    private static final String ARCHIVO_ULTIMA_BUSQUEDA = "ultima-busqueda.txt";

    private ServicioActualizacion() {
    }

    public static Path carpetaInstalacion() {
        try {
            Path origen = Paths.get(ServicioActualizacion.class.getProtectionDomain().getCodeSource().getLocation().toURI());
            if (Files.isRegularFile(origen) && NOMBRE_JAR.equalsIgnoreCase(origen.getFileName().toString())) {
                return origen.getParent();
            }
        } catch (URISyntaxException | RuntimeException ex) {
            return null;
        }
        return null;
    }

    public static Path carpetaDescargas() throws IOException {
        String base = System.getenv("LOCALAPPDATA");
        Path carpeta = base == null || base.trim().isEmpty()
                ? Paths.get(System.getProperty("java.io.tmpdir"), "HasNet", "actualizaciones")
                : Paths.get(base, "HasNet", "actualizaciones");
        Files.createDirectories(carpeta);
        return carpeta;
    }

    public static boolean yaSeBuscoHoy() {
        if (Boolean.getBoolean("hasnet.actualizaciones.forzar")) {
            return false;
        }
        try {
            Path registro = carpetaDescargas().resolve(ARCHIVO_ULTIMA_BUSQUEDA);
            return Files.isRegularFile(registro)
                    && LocalDate.now().toString().equals(new String(Files.readAllBytes(registro), StandardCharsets.UTF_8).trim());
        } catch (IOException | RuntimeException ex) {
            return false;
        }
    }

    public static void registrarBusqueda() throws IOException {
        Files.write(carpetaDescargas().resolve(ARCHIVO_ULTIMA_BUSQUEDA), LocalDate.now().toString().getBytes(StandardCharsets.UTF_8));
    }

    public static boolean puedeEscribir(Path carpeta) {
        try {
            Path prueba = Files.createTempFile(carpeta, "permiso", ".tmp");
            Files.delete(prueba);
            return true;
        } catch (IOException | RuntimeException ex) {
            return false;
        }
    }

    public static ManifiestoActualizacion buscarActualizacion() throws IOException {
        URLConnection conexion = abrir(urlBase() + ManifiestoActualizacion.NOMBRE_ARCHIVO, TIEMPO_LECTURA_MANIFIESTO);
        if (conexion instanceof HttpURLConnection && ((HttpURLConnection) conexion).getResponseCode() == HttpURLConnection.HTTP_NOT_FOUND) {
            return null;
        }
        ManifiestoActualizacion manifiesto;
        try (InputStream entrada = conexion.getInputStream()) {
            manifiesto = ManifiestoActualizacion.leer(entrada);
        }
        return VersionSistema.comparar(manifiesto.getVersion(), VersionSistema.actual()) > 0 ? manifiesto : null;
    }

    public static Path descargar(ManifiestoActualizacion manifiesto, BiConsumer<Long, Long> progreso) throws IOException {
        Path carpeta = carpetaDescargas();
        Path destino = carpeta.resolve(manifiesto.getArchivo());
        if (Files.isRegularFile(destino) && Files.size(destino) == manifiesto.getTamano() && sha256(destino).equals(manifiesto.getSha256())) {
            progreso.accept(manifiesto.getTamano(), manifiesto.getTamano());
            return destino;
        }
        Path parcial = carpeta.resolve(manifiesto.getArchivo() + ".parcial");
        URLConnection conexion = abrir(urlBase() + manifiesto.getArchivo(), TIEMPO_LECTURA_PAQUETE);
        MessageDigest digest = nuevoDigest();
        long descargados = 0;
        try (InputStream entrada = conexion.getInputStream(); OutputStream salida = Files.newOutputStream(parcial)) {
            byte[] buffer = new byte[65536];
            int leidos;
            while ((leidos = entrada.read(buffer)) != -1) {
                descargados += leidos;
                if (descargados > manifiesto.getTamano()) {
                    throw new IOException("El paquete descargado es más grande de lo esperado");
                }
                salida.write(buffer, 0, leidos);
                digest.update(buffer, 0, leidos);
                progreso.accept(descargados, manifiesto.getTamano());
            }
        } catch (IOException ex) {
            Files.deleteIfExists(parcial);
            throw ex;
        }
        if (descargados != manifiesto.getTamano() || !hex(digest.digest()).equals(manifiesto.getSha256())) {
            Files.deleteIfExists(parcial);
            throw new IOException("El paquete descargado está incompleto o fue alterado");
        }
        Files.move(parcial, destino, StandardCopyOption.REPLACE_EXISTING);
        return destino;
    }

    public static void lanzarAplicador(Path instalacion, Path paquete, String version) throws IOException {
        Path carpeta = carpetaDescargas();
        Path copia = carpeta.resolve("ActualizadorHasNet.jar");
        Files.copy(instalacion.resolve(NOMBRE_JAR), copia, StandardCopyOption.REPLACE_EXISTING);
        List<String> comando = new ArrayList<>();
        comando.add(ejecutableJava());
        comando.add("-cp");
        comando.add(copia.toString());
        comando.add(AplicadorActualizacion.class.getName());
        comando.add(instalacion.toString());
        comando.add(paquete.toString());
        comando.add(version);
        new ProcessBuilder(comando)
                .directory(carpeta.toFile())
                .redirectErrorStream(true)
                .redirectOutput(ProcessBuilder.Redirect.appendTo(carpeta.resolve("actualizador-salida.log").toFile()))
                .start();
    }

    public static String ejecutableJava() {
        Path bin = Paths.get(System.getProperty("java.home"), "bin");
        Path javaw = bin.resolve("javaw.exe");
        return Files.isRegularFile(javaw) ? javaw.toString() : bin.resolve("java").toString();
    }

    public static String sha256(Path archivo) throws IOException {
        MessageDigest digest = nuevoDigest();
        try (InputStream entrada = Files.newInputStream(archivo)) {
            byte[] buffer = new byte[65536];
            int leidos;
            while ((leidos = entrada.read(buffer)) != -1) {
                digest.update(buffer, 0, leidos);
            }
        }
        return hex(digest.digest());
    }

    private static String urlBase() {
        String personalizada = System.getProperty("hasnet.actualizaciones.url");
        String base = personalizada == null || personalizada.trim().isEmpty() ? URL_PUBLICACIONES : personalizada.trim();
        return base.endsWith("/") ? base : base + "/";
    }

    private static URLConnection abrir(String direccion, int tiempoLectura) throws IOException {
        URLConnection conexion = new URL(direccion).openConnection();
        conexion.setConnectTimeout(TIEMPO_CONEXION);
        conexion.setReadTimeout(tiempoLectura);
        conexion.setUseCaches(false);
        conexion.setRequestProperty("User-Agent", "HasNet/" + VersionSistema.actual());
        if (conexion instanceof HttpURLConnection) {
            ((HttpURLConnection) conexion).setInstanceFollowRedirects(true);
        }
        return conexion;
    }

    private static MessageDigest nuevoDigest() throws IOException {
        try {
            return MessageDigest.getInstance("SHA-256");
        } catch (NoSuchAlgorithmException ex) {
            throw new IOException(ex);
        }
    }

    private static String hex(byte[] bytes) {
        StringBuilder texto = new StringBuilder();
        for (byte b : bytes) {
            texto.append(String.format("%02x", b));
        }
        return texto.toString();
    }
}
