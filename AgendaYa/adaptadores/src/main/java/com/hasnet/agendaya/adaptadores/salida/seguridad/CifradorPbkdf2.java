package com.hasnet.agendaya.adaptadores.salida.seguridad;

import com.hasnet.agendaya.aplicacion.usuarios.puertos.salida.CifradorClaves;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import org.springframework.stereotype.Component;

@Component
public class CifradorPbkdf2 implements CifradorClaves {

    private static final String ALGORITMO = "PBKDF2WithHmacSHA256";
    private static final String PREFIJO = "pbkdf2-sha256";
    private static final int ITERACIONES = 310_000;
    private static final int BYTES_SAL = 16;
    private static final int BITS_LLAVE = 256;

    private final SecureRandom aleatorio = new SecureRandom();

    @Override
    public String cifrar(String clave) {
        byte[] sal = new byte[BYTES_SAL];
        aleatorio.nextBytes(sal);
        byte[] llave = derivar(clave, sal, ITERACIONES);
        Base64.Encoder codificador = Base64.getEncoder().withoutPadding();
        return PREFIJO + "$" + ITERACIONES + "$" + codificador.encodeToString(sal) + "$" + codificador.encodeToString(llave);
    }

    @Override
    public boolean verificar(String clave, String hash) {
        if (clave == null || hash == null) {
            return false;
        }
        String[] partes = hash.split("\\$");
        if (partes.length != 4 || !PREFIJO.equals(partes[0])) {
            return false;
        }
        try {
            int iteraciones = Integer.parseInt(partes[1]);
            Base64.Decoder decodificador = Base64.getDecoder();
            byte[] sal = decodificador.decode(partes[2]);
            byte[] esperado = decodificador.decode(partes[3]);
            return MessageDigest.isEqual(esperado, derivar(clave, sal, iteraciones));
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    private static byte[] derivar(String clave, byte[] sal, int iteraciones) {
        PBEKeySpec especificacion = new PBEKeySpec(clave.toCharArray(), sal, iteraciones, BITS_LLAVE);
        try {
            return SecretKeyFactory.getInstance(ALGORITMO).generateSecret(especificacion).getEncoded();
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("No se pudo cifrar la contraseña", e);
        } finally {
            especificacion.clearPassword();
        }
    }
}
