package com.hasnet.agendaya.adaptadores.entrada.rest.empresa;

import com.hasnet.agendaya.adaptadores.entrada.rest.EnlacesPublicos;
import com.hasnet.agendaya.aplicacion.comun.Acceso;
import com.hasnet.agendaya.aplicacion.usuarios.puertos.entrada.Autenticacion;
import com.hasnet.agendaya.aplicacion.usuarios.puertos.entrada.Autenticacion.SesionIniciada;
import com.hasnet.agendaya.dominio.restaurante.Empresa;
import java.time.LocalDateTime;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/sesion")
public class SesionControlador {

    private final Autenticacion autenticacion;
    private final EnlacesPublicos enlaces;

    public SesionControlador(Autenticacion autenticacion, EnlacesPublicos enlaces) {
        this.autenticacion = autenticacion;
        this.enlaces = enlaces;
    }

    @PostMapping
    public SesionRespuesta iniciar(@RequestBody SolicitudIngreso solicitud) {
        SesionIniciada sesion = autenticacion.iniciar(solicitud.usuario(), solicitud.clave(),
                Boolean.TRUE.equals(solicitud.recordar()));
        return new SesionRespuesta(sesion.token(), sesion.expira(), perfil(sesion.acceso()));
    }

    @GetMapping
    public PerfilRespuesta actual(Acceso acceso) {
        acceso.exigirUsuario();
        return perfil(acceso);
    }

    @DeleteMapping
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void cerrar(@RequestHeader(value = "Authorization", required = false) String autorizacion) {
        autenticacion.cerrar(ResolutorAcceso.tokenSesion(autorizacion));
    }

    @PutMapping("/clave")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void cambiarClave(Acceso acceso, @RequestBody CambioClave cambio) {
        autenticacion.cambiarClave(acceso, cambio.actual(), cambio.nueva());
    }

    private PerfilRespuesta perfil(Acceso acceso) {
        Empresa empresa = acceso.empresa();
        return new PerfilRespuesta(acceso.idUsuario(), acceso.nombre(), acceso.rol() == null ? null : acceso.rol().name(),
                new EmpresaPerfil(empresa.idEmpresa(), empresa.nombre(), empresa.usaHasNet(),
                        enlaces.general(empresa.tokenPedidos())));
    }

    public record SolicitudIngreso(String usuario, String clave, Boolean recordar) {
    }

    public record CambioClave(String actual, String nueva) {
    }

    public record SesionRespuesta(String token, LocalDateTime expira, PerfilRespuesta perfil) {
    }

    public record PerfilRespuesta(Long idUsuario, String nombre, String rol, EmpresaPerfil empresa) {
    }

    public record EmpresaPerfil(long idEmpresa, String nombre, boolean usaHasNet, String urlPedidos) {
    }
}
