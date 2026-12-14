package com.hasnet.agendaya.adaptadores.salida.seguridad;

import com.hasnet.agendaya.aplicacion.comun.puertos.salida.GeneradorTokens;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.HexFormat;
import org.springframework.stereotype.Component;

@Component
public class GeneradorTokensSeguro implements GeneradorTokens {

    private final SecureRandom aleatorio = new SecureRandom();

    @Override
    public String nuevoToken() {
        return HexFormat.of().formatHex(bytes(16));
    }

    @Override
    public String nuevaClave() {
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes(32));
    }

    @Override
    public String huella(String clave) {
        try {
            MessageDigest sha = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(sha.digest(clave.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 no está disponible", e);
        }
    }

    private byte[] bytes(int cantidad) {
        byte[] datos = new byte[cantidad];
        aleatorio.nextBytes(datos);
        return datos;
    }
}
