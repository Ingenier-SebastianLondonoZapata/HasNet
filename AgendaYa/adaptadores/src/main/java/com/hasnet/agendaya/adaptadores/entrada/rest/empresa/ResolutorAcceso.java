package com.hasnet.agendaya.adaptadores.entrada.rest.empresa;

import com.hasnet.agendaya.aplicacion.comun.Acceso;
import com.hasnet.agendaya.aplicacion.usuarios.puertos.entrada.Autenticacion;
import org.springframework.core.MethodParameter;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.support.WebDataBinderFactory;
import org.springframework.web.context.request.NativeWebRequest;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.method.support.ModelAndViewContainer;

@Component
public class ResolutorAcceso implements HandlerMethodArgumentResolver {

    public static final String ENCABEZADO_CLAVE = "X-Clave-Empresa";
    private static final String PREFIJO_BEARER = "Bearer ";

    private final Autenticacion autenticacion;

    public ResolutorAcceso(Autenticacion autenticacion) {
        this.autenticacion = autenticacion;
    }

    public static String tokenSesion(String autorizacion) {
        if (autorizacion == null || !autorizacion.regionMatches(true, 0, PREFIJO_BEARER, 0, PREFIJO_BEARER.length())) {
            return null;
        }
        return autorizacion.substring(PREFIJO_BEARER.length()).strip();
    }

    @Override
    public boolean supportsParameter(MethodParameter parametro) {
        return Acceso.class.equals(parametro.getParameterType());
    }

    @Override
    public Object resolveArgument(MethodParameter parametro, ModelAndViewContainer contenedor, NativeWebRequest solicitud,
            WebDataBinderFactory fabrica) {
        return autenticacion.autenticar(solicitud.getHeader(ENCABEZADO_CLAVE),
                tokenSesion(solicitud.getHeader("Authorization")));
    }
}
