package com.hasnet.agendaya.adaptadores.entrada.rest.empresa;

import com.hasnet.agendaya.aplicacion.comun.Acceso;
import com.hasnet.agendaya.aplicacion.usuarios.puertos.entrada.GestionUsuarios;
import com.hasnet.agendaya.aplicacion.usuarios.puertos.entrada.GestionUsuarios.CambioUsuario;
import com.hasnet.agendaya.aplicacion.usuarios.puertos.entrada.GestionUsuarios.NuevoUsuario;
import com.hasnet.agendaya.dominio.usuarios.Usuario;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/empresa/usuarios")
public class UsuariosControlador {

    private final GestionUsuarios gestionUsuarios;

    public UsuariosControlador(GestionUsuarios gestionUsuarios) {
        this.gestionUsuarios = gestionUsuarios;
    }

    @GetMapping
    public List<UsuarioRespuesta> listar(Acceso acceso) {
        return gestionUsuarios.listar(acceso).stream().map(UsuarioRespuesta::de).toList();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public UsuarioRespuesta crear(Acceso acceso, @RequestBody NuevoUsuario nuevo) {
        return UsuarioRespuesta.de(gestionUsuarios.crear(acceso, nuevo));
    }

    @PutMapping("/{idUsuario}")
    public UsuarioRespuesta actualizar(Acceso acceso, @PathVariable long idUsuario, @RequestBody CambioUsuario cambio) {
        return UsuarioRespuesta.de(gestionUsuarios.actualizar(acceso, idUsuario, cambio));
    }

    public record UsuarioRespuesta(long idUsuario, String usuario, String nombre, String rol, boolean activo,
            LocalDateTime ultimoIngreso, LocalDateTime bloqueadoHasta) {

        static UsuarioRespuesta de(Usuario u) {
            return new UsuarioRespuesta(u.idUsuario(), u.usuario(), u.nombre(), u.rol().name(), u.activo(),
                    u.ultimoIngreso(), u.bloqueadoHasta());
        }
    }
}
