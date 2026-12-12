package Actualizacion;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public final class VersionSistema {

    private static final String SIN_VERSION = "0";
    private static String actual;

    private VersionSistema() {
    }

    public static synchronized String actual() {
        if (actual == null) {
            actual = leerVersion();
        }
        return actual;
    }

    private static String leerVersion() {
        try (InputStream entrada = VersionSistema.class.getResourceAsStream("version.properties")) {
            if (entrada == null) {
                return SIN_VERSION;
            }
            Properties propiedades = new Properties();
            propiedades.load(entrada);
            String version = propiedades.getProperty("version", SIN_VERSION).trim();
            return esValida(version) ? version : SIN_VERSION;
        } catch (IOException ex) {
            return SIN_VERSION;
        }
    }

    public static boolean esValida(String version) {
        return version != null && version.matches("\\d{1,9}(\\.\\d{1,9}){0,4}");
    }

    public static int comparar(String a, String b) {
        String[] partesA = a.split("\\.");
        String[] partesB = b.split("\\.");
        for (int i = 0; i < Math.max(partesA.length, partesB.length); i++) {
            long valorA = i < partesA.length ? Long.parseLong(partesA[i]) : 0;
            long valorB = i < partesB.length ? Long.parseLong(partesB[i]) : 0;
            if (valorA != valorB) {
                return valorA < valorB ? -1 : 1;
            }
        }
        return 0;
    }
}
