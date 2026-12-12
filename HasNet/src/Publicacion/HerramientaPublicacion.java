package Publicacion;

import Actualizacion.ManifiestoActualizacion;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.GeneralSecurityException;
import java.security.KeyFactory;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.MessageDigest;
import java.security.PrivateKey;
import java.security.Signature;
import java.security.spec.PKCS8EncodedKeySpec;
import java.util.Base64;

public final class HerramientaPublicacion {

    private HerramientaPublicacion() {
    }

    public static void main(String[] args) throws Exception {
        if (args.length == 2 && "generar-llaves".equals(args[0])) {
            generarLlaves(Paths.get(args[1]));
            return;
        }
        if (args.length == 4 && "manifiesto".equals(args[0])) {
            crearManifiesto(Paths.get(args[1]), args[2], Paths.get(args[3]));
            return;
        }
        System.err.println("Uso:");
        System.err.println("  generar-llaves <archivo-llave-privada>");
        System.err.println("  manifiesto <archivo-llave-privada> <version> <paquete.zip>");
        System.exit(2);
    }

    private static void generarLlaves(Path destino) throws GeneralSecurityException, IOException {
        if (Files.exists(destino)) {
            throw new IllegalStateException("Ya existe " + destino + ". No se sobrescribe para no perder la llave con la que firman las versiones publicadas.");
        }
        KeyPairGenerator generador = KeyPairGenerator.getInstance("RSA");
        generador.initialize(3072);
        KeyPair par = generador.generateKeyPair();
        Files.write(destino, Base64.getEncoder().encode(par.getPrivate().getEncoded()));
        System.out.println(Base64.getEncoder().encodeToString(par.getPublic().getEncoded()));
    }

    private static void crearManifiesto(Path llave, String version, Path paquete) throws GeneralSecurityException, IOException {
        PrivateKey privada = KeyFactory.getInstance("RSA").generatePrivate(
                new PKCS8EncodedKeySpec(Base64.getMimeDecoder().decode(Files.readAllBytes(llave))));
        String archivo = paquete.getFileName().toString();
        String sha256 = sha256(paquete);
        long tamano = Files.size(paquete);

        Signature firma = Signature.getInstance(ManifiestoActualizacion.ALGORITMO_FIRMA);
        firma.initSign(privada);
        firma.update(ManifiestoActualizacion.contenidoFirmado(version, archivo, sha256, tamano).getBytes(StandardCharsets.UTF_8));

        String manifiesto = "version=" + version + "\n"
                + "archivo=" + archivo + "\n"
                + "sha256=" + sha256 + "\n"
                + "tamano=" + tamano + "\n"
                + "firma=" + Base64.getEncoder().encodeToString(firma.sign()) + "\n";
        Path salida = paquete.resolveSibling(ManifiestoActualizacion.NOMBRE_ARCHIVO);
        try (OutputStream out = Files.newOutputStream(salida)) {
            out.write(manifiesto.getBytes(StandardCharsets.UTF_8));
        }
        ManifiestoActualizacion.leer(Files.newInputStream(salida));
        System.out.println(salida);
    }

    private static String sha256(Path archivo) throws GeneralSecurityException, IOException {
        MessageDigest digest = MessageDigest.getInstance("SHA-256");
        try (InputStream in = Files.newInputStream(archivo)) {
            byte[] buffer = new byte[65536];
            int leidos;
            while ((leidos = in.read(buffer)) != -1) {
                digest.update(buffer, 0, leidos);
            }
        }
        StringBuilder hex = new StringBuilder();
        for (byte b : digest.digest()) {
            hex.append(String.format("%02x", b));
        }
        return hex.toString();
    }
}
