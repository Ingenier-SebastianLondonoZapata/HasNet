package com.hasnet.agendaya.adaptadores.entrada.rest.interno;

import com.hasnet.agendaya.adaptadores.entrada.rest.EnlacesPublicos;
import com.hasnet.agendaya.aplicacion.restaurante.puertos.entrada.GestionEmpresas;
import com.hasnet.agendaya.aplicacion.restaurante.puertos.entrada.GestionEmpresas.EmpresaRegistrada;
import com.hasnet.agendaya.aplicacion.restaurante.puertos.entrada.GestionEmpresas.NuevaEmpresa;
import com.hasnet.agendaya.aplicacion.usuarios.puertos.entrada.GestionUsuarios;
import com.hasnet.agendaya.aplicacion.usuarios.puertos.entrada.GestionUsuarios.NuevoUsuario;
import com.hasnet.agendaya.dominio.usuarios.Usuario;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/interno/empresas")
public class EmpresasInternoControlador {

    private final GestionEmpresas gestionEmpresas;
    private final GestionUsuarios gestionUsuarios;
    private final EnlacesPublicos enlaces;

    public EmpresasInternoControlador(GestionEmpresas gestionEmpresas, GestionUsuarios gestionUsuarios,
            EnlacesPublicos enlaces) {
        this.gestionEmpresas = gestionEmpresas;
        this.gestionUsuarios = gestionUsuarios;
        this.enlaces = enlaces;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public EmpresaCreada registrar(@RequestBody NuevaEmpresa solicitud) {
        EmpresaRegistrada registrada = gestionEmpresas.registrar(solicitud);
        return new EmpresaCreada(registrada.idEmpresa(), registrada.slug(), registrada.claveApi(),
                enlaces.general(registrada.tokenPedidos()));
    }

    @PostMapping("/{idEmpresa}/clave-api")
    public Map<String, String> regenerarClave(@PathVariable long idEmpresa) {
        return Map.of("claveApi", gestionEmpresas.regenerarClaveApi(idEmpresa));
    }

    @PostMapping("/{idEmpresa}/usuarios")
    @ResponseStatus(HttpStatus.CREATED)
    public Map<String, Object> crearUsuario(@PathVariable long idEmpresa, @RequestBody NuevoUsuario nuevo) {
        Usuario usuario = gestionUsuarios.crearInicial(idEmpresa, nuevo);
        return Map.of("idUsuario", usuario.idUsuario(), "usuario", usuario.usuario(), "rol", usuario.rol().name());
    }

    public record EmpresaCreada(long idEmpresa, String slug, String claveApi, String urlPedidos) {
    }
}
