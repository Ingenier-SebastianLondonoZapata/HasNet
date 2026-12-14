package com.hasnet.agendaya.aplicacion.usuarios.puertos.entrada;

import com.hasnet.agendaya.aplicacion.comun.Acceso;
import java.time.LocalDateTime;

public interface Autenticacion {

    SesionIniciada iniciar(String usuario, String clave, boolean recordar);

    Acceso autenticar(String claveApi, String tokenSesion);

    void cerrar(String tokenSesion);

    void cambiarClave(Acceso acceso, String claveActual, String claveNueva);

    record SesionIniciada(String token, LocalDateTime expira, Acceso acceso) {
    }
}
