package com.hasnet.agendaya.adaptadores.entrada.rest;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

@Component
public class FiltroClaveInterna extends OncePerRequestFilter {

    static final String ENCABEZADO = "X-Clave-Interna";
    private static final String RUTA_INTERNA = "/api/interno/";
    private static final Logger LOG = LoggerFactory.getLogger(FiltroClaveInterna.class);

    private final byte[] clave;

    public FiltroClaveInterna(@Value("${agendaya.api.clave-interna:}") String clave) {
        this.clave = clave.trim().getBytes(StandardCharsets.UTF_8);
        if (this.clave.length == 0) {
            LOG.warn("No hay clave interna configurada (agendaya.api.clave-interna); las rutas /api/interno quedan bloqueadas");
        } else {
            LOG.info("Clave interna configurada ({} caracteres)", this.clave.length);
        }
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest solicitud) {
        return !solicitud.getRequestURI().startsWith(solicitud.getContextPath() + RUTA_INTERNA);
    }

    @Override
    protected void doFilterInternal(HttpServletRequest solicitud, HttpServletResponse respuesta, FilterChain cadena)
            throws ServletException, IOException {
        String recibida = solicitud.getHeader(ENCABEZADO);
        if (clave.length == 0) {
            rechazar(respuesta, "no hay clave interna configurada");
            return;
        }
        if (recibida == null || recibida.isBlank()) {
            rechazar(respuesta, "no llegó el encabezado " + ENCABEZADO);
            return;
        }
        byte[] bytesRecibidos = recibida.trim().getBytes(StandardCharsets.UTF_8);
        if (!MessageDigest.isEqual(clave, bytesRecibidos)) {
            rechazar(respuesta, "la clave no coincide (recibida " + bytesRecibidos.length
                    + " caracteres, configurada " + clave.length + ")");
            return;
        }
        cadena.doFilter(solicitud, respuesta);
    }

    private void rechazar(HttpServletResponse respuesta, String motivo) throws IOException {
        LOG.warn("Solicitud interna rechazada: {}", motivo);
        respuesta.sendError(HttpServletResponse.SC_UNAUTHORIZED);
    }
}
