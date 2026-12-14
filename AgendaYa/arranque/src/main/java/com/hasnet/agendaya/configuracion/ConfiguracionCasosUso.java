package com.hasnet.agendaya.configuracion;

import com.hasnet.agendaya.aplicacion.comun.puertos.salida.GeneradorTokens;
import com.hasnet.agendaya.aplicacion.comun.puertos.salida.LimitadorSolicitudes;
import com.hasnet.agendaya.aplicacion.comun.puertos.salida.Transacciones;
import com.hasnet.agendaya.aplicacion.licencia.ConsultarLicenciaServicio;
import com.hasnet.agendaya.aplicacion.licencia.puertos.entrada.ConsultarLicencia;
import com.hasnet.agendaya.aplicacion.licencia.puertos.salida.RepositorioLicencias;
import com.hasnet.agendaya.aplicacion.restaurante.GestionCatalogoServicio;
import com.hasnet.agendaya.aplicacion.restaurante.GestionEmpresasServicio;
import com.hasnet.agendaya.aplicacion.restaurante.PedidosEmpresaServicio;
import com.hasnet.agendaya.aplicacion.restaurante.PedidosPublicosServicio;
import com.hasnet.agendaya.aplicacion.restaurante.VerificadorLicencia;
import com.hasnet.agendaya.aplicacion.restaurante.puertos.entrada.GestionCatalogo;
import com.hasnet.agendaya.aplicacion.restaurante.puertos.entrada.GestionEmpresas;
import com.hasnet.agendaya.aplicacion.restaurante.puertos.entrada.PedidosEmpresa;
import com.hasnet.agendaya.aplicacion.restaurante.puertos.entrada.PedidosPublicos;
import com.hasnet.agendaya.aplicacion.restaurante.puertos.salida.RepositorioEmpresas;
import com.hasnet.agendaya.aplicacion.restaurante.puertos.salida.RepositorioEventos;
import com.hasnet.agendaya.aplicacion.restaurante.puertos.salida.RepositorioMenu;
import com.hasnet.agendaya.aplicacion.restaurante.puertos.salida.RepositorioMesas;
import com.hasnet.agendaya.aplicacion.restaurante.puertos.salida.RepositorioPedidos;
import com.hasnet.agendaya.aplicacion.salud.ConsultarSaludServicio;
import com.hasnet.agendaya.aplicacion.salud.puertos.entrada.ConsultarSalud;
import com.hasnet.agendaya.aplicacion.salud.puertos.salida.EstadoBaseDatos;
import com.hasnet.agendaya.aplicacion.usuarios.UsuariosServicio;
import com.hasnet.agendaya.aplicacion.usuarios.puertos.salida.CifradorClaves;
import com.hasnet.agendaya.aplicacion.usuarios.puertos.salida.RepositorioSesiones;
import com.hasnet.agendaya.aplicacion.usuarios.puertos.salida.RepositorioUsuarios;
import java.time.Clock;
import java.time.ZoneId;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ConfiguracionCasosUso {

    @Bean
    Clock reloj(@Value("${agendaya.zona-horaria}") String zona) {
        return Clock.system(ZoneId.of(zona));
    }

    @Bean
    ConsultarLicencia consultarLicencia(RepositorioLicencias repositorio, Clock reloj) {
        return new ConsultarLicenciaServicio(repositorio, reloj);
    }

    @Bean
    ConsultarSalud consultarSalud(EstadoBaseDatos baseDatos, Clock reloj) {
        return new ConsultarSaludServicio(baseDatos, reloj);
    }

    @Bean
    VerificadorLicencia verificadorLicencia(ConsultarLicencia consultarLicencia) {
        return new VerificadorLicencia(consultarLicencia);
    }

    @Bean
    GestionEmpresas gestionEmpresas(RepositorioEmpresas empresas, GeneradorTokens tokens, VerificadorLicencia verificador) {
        return new GestionEmpresasServicio(empresas, tokens, verificador);
    }

    @Bean
    GestionCatalogo gestionCatalogo(RepositorioMenu menu, RepositorioMesas mesas, GeneradorTokens tokens,
            Transacciones transacciones) {
        return new GestionCatalogoServicio(menu, mesas, tokens, transacciones);
    }

    @Bean
    PedidosPublicos pedidosPublicos(RepositorioEmpresas empresas, RepositorioMesas mesas, RepositorioMenu menu,
            RepositorioPedidos pedidos, RepositorioEventos eventos, VerificadorLicencia verificador,
            GeneradorTokens tokens, LimitadorSolicitudes limitador, Transacciones transacciones, Clock reloj) {
        return new PedidosPublicosServicio(empresas, mesas, menu, pedidos, eventos, verificador, tokens, limitador,
                transacciones, reloj);
    }

    @Bean
    UsuariosServicio usuariosServicio(RepositorioUsuarios usuarios, RepositorioSesiones sesiones,
            RepositorioEmpresas empresas, GestionEmpresas gestionEmpresas, VerificadorLicencia verificador,
            CifradorClaves cifrador, GeneradorTokens tokens, Transacciones transacciones, Clock reloj) {
        return new UsuariosServicio(usuarios, sesiones, empresas, gestionEmpresas, verificador, cifrador, tokens,
                transacciones, reloj);
    }

    @Bean
    PedidosEmpresa pedidosEmpresa(RepositorioPedidos pedidos, RepositorioEventos eventos, Transacciones transacciones,
            Clock reloj) {
        return new PedidosEmpresaServicio(pedidos, eventos, transacciones, reloj);
    }
}
