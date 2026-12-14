package com.hasnet.agendaya.aplicacion.usuarios;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.hasnet.agendaya.aplicacion.comun.Acceso;
import com.hasnet.agendaya.aplicacion.comun.AccesoDenegado;
import com.hasnet.agendaya.aplicacion.comun.NoAutenticado;
import com.hasnet.agendaya.aplicacion.licencia.ConsultarLicenciaServicio;
import com.hasnet.agendaya.aplicacion.restaurante.GestionEmpresasServicio;
import com.hasnet.agendaya.aplicacion.restaurante.Memoria;
import com.hasnet.agendaya.aplicacion.restaurante.VerificadorLicencia;
import com.hasnet.agendaya.aplicacion.restaurante.puertos.entrada.GestionEmpresas.EmpresaRegistrada;
import com.hasnet.agendaya.aplicacion.restaurante.puertos.entrada.GestionEmpresas.NuevaEmpresa;
import com.hasnet.agendaya.aplicacion.usuarios.puertos.entrada.Autenticacion.SesionIniciada;
import com.hasnet.agendaya.aplicacion.usuarios.puertos.entrada.GestionUsuarios.CambioUsuario;
import com.hasnet.agendaya.aplicacion.usuarios.puertos.entrada.GestionUsuarios.NuevoUsuario;
import com.hasnet.agendaya.aplicacion.usuarios.puertos.salida.CifradorClaves;
import com.hasnet.agendaya.aplicacion.usuarios.puertos.salida.RepositorioSesiones;
import com.hasnet.agendaya.aplicacion.usuarios.puertos.salida.RepositorioUsuarios;
import com.hasnet.agendaya.dominio.comun.ReglaNegocioException;
import com.hasnet.agendaya.dominio.licencia.Licencia;
import com.hasnet.agendaya.dominio.usuarios.Rol;
import com.hasnet.agendaya.dominio.usuarios.Usuario;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class UsuariosServicioTest {

    private static final ZoneId BOGOTA = ZoneId.of("America/Bogota");

    private final Memoria.Empresas empresas = new Memoria.Empresas();
    private final Memoria.Tokens tokens = new Memoria.Tokens();
    private final UsuariosEnMemoria usuarios = new UsuariosEnMemoria();
    private final SesionesEnMemoria sesiones = new SesionesEnMemoria();
    private final AtomicReference<Instant> ahora = new AtomicReference<>(
            LocalDate.of(2026, 12, 13).atTime(10, 0).atZone(BOGOTA).toInstant());
    private final Clock reloj = new Clock() {
        @Override
        public ZoneId getZone() {
            return BOGOTA;
        }

        @Override
        public Clock withZone(ZoneId zona) {
            return this;
        }

        @Override
        public Instant instant() {
            return ahora.get();
        }
    };

    private UsuariosServicio servicio;
    private EmpresaRegistrada empresa;
    private Usuario admin;

    @BeforeEach
    void preparar() {
        Licencia licencia = new Licencia("c1", "Arepas", LocalDate.of(2027, 5, 17), 5, 5, true, false);
        VerificadorLicencia verificador = new VerificadorLicencia(new ConsultarLicenciaServicio(id -> Optional.of(licencia), reloj));
        GestionEmpresasServicio gestionEmpresas = new GestionEmpresasServicio(empresas, tokens, verificador);
        CifradorClaves cifrador = new CifradorClaves() {
            @Override
            public String cifrar(String clave) {
                return "c:" + clave;
            }

            @Override
            public boolean verificar(String clave, String hash) {
                return ("c:" + clave).equals(hash);
            }
        };
        servicio = new UsuariosServicio(usuarios, sesiones, empresas, gestionEmpresas, verificador, cifrador, tokens,
                new Memoria.SinTransaccion(), reloj);
        empresa = gestionEmpresas.registrar(new NuevaEmpresa("c1", "900", "Arepas", "arepas", false));
        admin = servicio.crearInicial(empresa.idEmpresa(), new NuevoUsuario(" Dueno.Arepas ", "Dueño", Rol.ADMIN, "clave-segura"));
    }

    @Test
    void iniciaSesionYAutenticaConElToken() {
        SesionIniciada sesion = servicio.iniciar("DUENO.arepas", "clave-segura", false);

        assertEquals("dueno.arepas", admin.usuario());
        assertEquals(LocalDateTime.of(2026, 12, 13, 22, 0), sesion.expira());
        Acceso acceso = servicio.autenticar(null, sesion.token());
        assertEquals(admin.idUsuario(), acceso.idUsuario());
        assertTrue(acceso.esAdministrador());
        assertEquals(LocalDateTime.of(2026, 12, 13, 10, 0), usuarios.porId(admin.idUsuario()).orElseThrow().ultimoIngreso());

        servicio.cerrar(sesion.token());
        assertThrows(NoAutenticado.class, () -> servicio.autenticar(null, sesion.token()));
    }

    @Test
    void sesionVenceYRecordarDuraTreintaDias() {
        SesionIniciada normal = servicio.iniciar("dueno.arepas", "clave-segura", false);
        SesionIniciada recordada = servicio.iniciar("dueno.arepas", "clave-segura", true);

        ahora.set(ahora.get().plusSeconds(13 * 3600));
        assertThrows(NoAutenticado.class, () -> servicio.autenticar(null, normal.token()));
        assertEquals(admin.idUsuario(), servicio.autenticar(null, recordada.token()).idUsuario());
    }

    @Test
    void credencialesInvalidasYBloqueoTrasCincoFallos() {
        NoAutenticado inexistente = assertThrows(NoAutenticado.class, () -> servicio.iniciar("nadie", "x", false));
        NoAutenticado incorrecta = assertThrows(NoAutenticado.class, () -> servicio.iniciar("dueno.arepas", "mala", false));
        assertEquals(inexistente.getMessage(), incorrecta.getMessage());

        for (int i = 0; i < 4; i++) {
            assertThrows(NoAutenticado.class, () -> servicio.iniciar("dueno.arepas", "mala", false));
        }
        NoAutenticado bloqueado = assertThrows(NoAutenticado.class,
                () -> servicio.iniciar("dueno.arepas", "clave-segura", false));
        assertTrue(bloqueado.getMessage().contains("Demasiados intentos"));

        ahora.set(ahora.get().plusSeconds(16 * 60));
        assertEquals(admin.idUsuario(), servicio.iniciar("dueno.arepas", "clave-segura", false).acceso().idUsuario());
    }

    @Test
    void meseroNoAdministraYAdminNoSeDesactivaASiMismo() {
        Acceso acceso = servicio.iniciar("dueno.arepas", "clave-segura", false).acceso();
        Usuario mesero = servicio.crear(acceso, new NuevoUsuario("mesero1", "Carlos", Rol.MESERO, "clave-mesero"));
        Acceso accesoMesero = servicio.iniciar("mesero1", "clave-mesero", false).acceso();

        assertFalse(accesoMesero.esAdministrador());
        assertThrows(AccesoDenegado.class, () -> servicio.listar(accesoMesero));
        assertThrows(AccesoDenegado.class, () -> servicio.crear(accesoMesero,
                new NuevoUsuario("otro", "Otro", Rol.ADMIN, "clave-otro1")));
        assertThrows(ReglaNegocioException.class, () -> servicio.actualizar(acceso, admin.idUsuario(),
                new CambioUsuario(null, Rol.MESERO, null, null)));
        assertThrows(ReglaNegocioException.class, () -> servicio.crear(acceso,
                new NuevoUsuario("mesero1", "Repetido", Rol.MESERO, "clave-mesero")));
        assertEquals(2, servicio.listar(acceso).size());
        assertEquals(mesero.idUsuario(), accesoMesero.idUsuario());
    }

    @Test
    void desactivarOCambiarClaveCierraLasSesionesDelUsuario() {
        Acceso acceso = servicio.iniciar("dueno.arepas", "clave-segura", false).acceso();
        Usuario mesero = servicio.crear(acceso, new NuevoUsuario("mesero1", "Carlos", Rol.MESERO, "clave-mesero"));
        SesionIniciada sesionMesero = servicio.iniciar("mesero1", "clave-mesero", false);

        servicio.actualizar(acceso, mesero.idUsuario(), new CambioUsuario(null, null, false, null));
        assertThrows(NoAutenticado.class, () -> servicio.autenticar(null, sesionMesero.token()));
        assertThrows(NoAutenticado.class, () -> servicio.iniciar("mesero1", "clave-mesero", false));

        SesionIniciada otraSesionAdmin = servicio.iniciar("dueno.arepas", "clave-segura", false);
        servicio.cambiarClave(acceso, "clave-segura", "clave-nueva-123");
        assertThrows(NoAutenticado.class, () -> servicio.autenticar(null, otraSesionAdmin.token()));
        assertEquals(admin.idUsuario(), servicio.autenticar(null,
                servicio.iniciar("dueno.arepas", "clave-nueva-123", false).token()).idUsuario());
        assertThrows(ReglaNegocioException.class, () -> servicio.cambiarClave(acceso, "mala", "otra-clave-1"));
    }

    @Test
    void claveApiSigueFuncionandoParaHasNet() {
        Acceso sistema = servicio.autenticar(empresa.claveApi(), null);

        assertTrue(sistema.esSistema());
        assertTrue(sistema.esAdministrador());
        assertThrows(NoAutenticado.class, () -> servicio.autenticar(null, null));
        assertThrows(AccesoDenegado.class, () -> servicio.cambiarClave(sistema, "a", "b"));
    }

    private static final class UsuariosEnMemoria implements RepositorioUsuarios {
        private final Map<Long, Usuario> datos = new LinkedHashMap<>();

        @Override
        public Optional<Usuario> porUsuario(String usuario) {
            return datos.values().stream().filter(u -> u.usuario().equals(usuario)).findFirst();
        }

        @Override
        public Optional<Usuario> porId(long idUsuario) {
            return Optional.ofNullable(datos.get(idUsuario));
        }

        @Override
        public List<Usuario> listar(long idEmpresa) {
            return datos.values().stream().filter(u -> u.idEmpresa() == idEmpresa).toList();
        }

        @Override
        public long insertar(Usuario u) {
            long id = datos.size() + 1L;
            datos.put(id, new Usuario(id, u.idEmpresa(), u.usuario(), u.nombre(), u.rol(), u.hashClave(), u.activo(),
                    u.intentosFallidos(), u.bloqueadoHasta(), u.ultimoIngreso()));
            return id;
        }

        @Override
        public void actualizar(Usuario usuario) {
            datos.put(usuario.idUsuario(), usuario);
        }
    }

    private static final class SesionesEnMemoria implements RepositorioSesiones {
        private final Map<String, SesionGuardada> datos = new LinkedHashMap<>();

        @Override
        public void crear(String huella, long idUsuario, LocalDateTime creada, LocalDateTime expira) {
            datos.put(huella, new SesionGuardada(idUsuario, expira));
        }

        @Override
        public Optional<SesionGuardada> porHuella(String huella) {
            return Optional.ofNullable(datos.get(huella));
        }

        @Override
        public void eliminar(String huella) {
            datos.remove(huella);
        }

        @Override
        public void eliminarDeUsuario(long idUsuario, String huellaConservada) {
            datos.entrySet().removeIf(e -> e.getValue().idUsuario() == idUsuario && !e.getKey().equals(huellaConservada));
        }

        @Override
        public void eliminarVencidas(LocalDateTime momento) {
            datos.values().removeIf(s -> !momento.isBefore(s.expira()));
        }
    }
}
