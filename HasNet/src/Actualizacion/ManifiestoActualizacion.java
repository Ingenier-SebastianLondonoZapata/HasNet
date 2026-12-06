package Actualizacion;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.KeyFactory;
import java.security.PublicKey;
import java.security.Signature;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;
import java.util.Properties;

public final class ManifiestoActualizacion {

    public static final String NOMBRE_ARCHIVO = "actualizacion.properties";
    public static final String ALGORITMO_FIRMA = "SHA256withRSA";

    private static final String LLAVE_PUBLICA = ""
            + "MIIBojANBgkqhkiG9w0BAQEFAAOCAY8AMIIBigKCAYEAkk9Yga6p64mq7IW+DfzIoe04lkwYxEYCd3P1YpIfoNrHG3"
            + "tELsI0ByG2LoIJflLS1hn8hvt9+idqrdhRxyaKqYLB1CW7kZgeQnEfjf1v5S6TIGuNOR2J8bPqX5uNFk/YJiGDSOZ5"
            + "1kxU/cwpU9IOA8HTkfnOvoymvSNxXjn/PNMShTIdngm4XlfSaJHBq8AcCocNO/LhWiWW7kF/1GxRCCyVw/GzOX2+7w"
            + "MCbxvGgkBmBpg9s5wFJ06uGWuQI2oLMpMg3mutZQkvvzFjN4ZEZGPKs9DEGMos87Gl3HQkbJXkhI/930Qx43iephkK"
            + "JXd44WZwmAT8VIczJ3AmehtPILNng3sgIuykzToj/HHlR95x4tIjTa1qRyhw8+RRRKvn1Pb4xGkhV2x3P7283BwHx3"
            + "76YhaFJD9o4UH4HEjz+v2d1XbUT7s5Bwfp3a4/C/K8zzE0jn7GZWYiAWAr8AfpDlSfJAQ4ENRaqPQGjg17dCX3rbRk"
            + "SlsfAkMXHcHwrSeHAgMBAAE=";

    private final String version;
    private final String archivo;
    private final String sha256;
    private final long tamano;

    private ManifiestoActualizacion(String version, String archivo, String sha256, long tamano) {
        this.version = version;
        this.archivo = archivo;
        this.sha256 = sha256;
        this.tamano = tamano;
    }

    public static String contenidoFirmado(String version, String archivo, String sha256, long tamano) {
        return "HasNet|" + version + "|" + archivo + "|" + sha256 + "|" + tamano;
    }

    public static ManifiestoActualizacion leer(InputStream entrada) throws IOException {
        Properties propiedades = new Properties();
        try (InputStreamReader lector = new InputStreamReader(entrada, StandardCharsets.UTF_8)) {
            propiedades.load(lector);
        }
        String version = obligatorio(propiedades, "version");
        String archivo = obligatorio(propiedades, "archivo");
        String sha256 = obligatorio(propiedades, "sha256").toLowerCase();
        String firma = obligatorio(propiedades, "firma");
        long tamano;
        try {
            tamano = Long.parseLong(obligatorio(propiedades, "tamano"));
        } catch (NumberFormatException ex) {
            throw new IOException("Manifiesto de actualización con tamaño inválido");
        }
        if (!VersionSistema.esValida(version) || !archivo.matches("[A-Za-z0-9._-]+\\.zip") || !sha256.matches("[0-9a-f]{64}")) {
            throw new IOException("Manifiesto de actualización con datos inválidos");
        }
        if (!firmaValida(contenidoFirmado(version, archivo, sha256, tamano), firma)) {
            throw new IOException("La firma del manifiesto de actualización no es válida");
        }
        return new ManifiestoActualizacion(version, archivo, sha256, tamano);
    }

    private static boolean firmaValida(String contenido, String firmaBase64) {
        try {
            PublicKey publica = KeyFactory.getInstance("RSA").generatePublic(new X509EncodedKeySpec(Base64.getDecoder().decode(LLAVE_PUBLICA)));
            Signature verificador = Signature.getInstance(ALGORITMO_FIRMA);
            verificador.initVerify(publica);
            verificador.update(contenido.getBytes(StandardCharsets.UTF_8));
            return verificador.verify(Base64.getDecoder().decode(firmaBase64));
        } catch (GeneralSecurityException | IllegalArgumentException ex) {
            return false;
        }
    }

    private static String obligatorio(Properties propiedades, String clave) throws IOException {
        String valor = propiedades.getProperty(clave);
        if (valor == null || valor.trim().isEmpty()) {
            throw new IOException("Al manifiesto de actualización le falta " + clave);
        }
        return valor.trim();
    }

    public String getVersion() {
        return version;
    }

    public String getArchivo() {
        return archivo;
    }

    public String getSha256() {
        return sha256;
    }

    public long getTamano() {
        return tamano;
    }
}
