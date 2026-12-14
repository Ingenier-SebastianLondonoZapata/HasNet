package com.hasnet.agendaya.aplicacion.usuarios;

import com.hasnet.agendaya.aplicacion.comun.Acceso;
import com.hasnet.agendaya.aplicacion.comun.AccesoDenegado;
import com.hasnet.agendaya.aplicacion.comun.NoAutenticado;
import com.hasnet.agendaya.aplicacion.comun.NoEncontrado;
import com.hasnet.agendaya.aplicacion.comun.puertos.salida.GeneradorTokens;
import com.hasnet.agendaya.aplicacion.comun.puertos.salida.Transacciones;
import com.hasnet.agendaya.aplicacion.restaurante.VerificadorLicencia;
import com.hasnet.agendaya.aplicacion.restaurante.puertos.entrada.GestionEmpresas;
import com.hasnet.agendaya.aplicacion.restaurante.puertos.salida.RepositorioEmpresas;
import com.hasnet.agendaya.aplicacion.usuarios.puertos.entrada.Autenticacion;
import com.hasnet.agendaya.aplicacion.usuarios.puertos.entrada.GestionUsuarios;
import com.hasnet.agendaya.aplicacion.usuarios.puertos.salida.CifradorClaves;
import com.hasnet.agendaya.aplicacion.usuarios.puertos.salida.RepositorioSesiones;
import com.hasnet.agendaya.aplicacion.usuarios.puertos.salida.RepositorioSesiones.SesionGuardada;
import com.hasnet.agendaya.aplicacion.usuarios.puertos.salida.RepositorioUsuarios;
import com.hasnet.agendaya.dominio.comun.ReglaNegocioException;
import com.hasnet.agendaya.dominio.restaurante.Empresa;
import com.hasnet.agendaya.dominio.usuarios.Rol;
import com.hasnet.agendaya.dominio.usuarios.Usuario;
import java.time.Clock;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

public class UsuariosServicio implements Autenticacion, GestionUsuarios {

    public static final Duration DURACION_SESION = Duration.ofHours(12);
    public static final Duration DURACION_SESION_RECORDADA = Duration.ofDays(30);
    private static final String CREDENCIALES_INVALIDAS = "Usuario o contraseña incorrectos";

    private final RepositorioUsuarios usuarios;
    private final RepositorioSesiones sesiones;
    private final RepositorioEmpresas empresas;
    private final GestionEmpresas gestionEmpresas;
    private final VerificadorLicencia verificador;
    private final CifradorClaves cifrador;
    private final GeneradorTokens tokens;
    private final Transacciones transacciones;
    private final Clock reloj;
    private final String hashSenuelo;

    public UsuariosServicio(RepositorioUsuarios usuarios, RepositorioSesiones sesiones, RepositorioEmpresas empresas,
            GestionEmpresas gestionEmpresas, VerificadorLicencia verificador, CifradorClaves cifrador,
            GeneradorTokens tokens, Transacciones transacciones, Clock reloj) {
        this.usuarios = Objects.requireNonNull(usuarios);
        this.sesiones = Objects.requireNonNull(sesiones);
        this.empresas = Objects.requireNonNull(empresas);
        this.gestionEmpresas = Objects.requireNonNull(gestionEmpresas);
        this.verificador = Objects.requireNonNull(verificador);
        this.cifrador = Objects.requireNonNull(cifrador);
        this.tokens = Objects.requireNonNull(tokens);
        this.transacciones = Objects.requireNonNull(transacciones);
        this.reloj = Objects.requireNonNull(reloj);
        this.hashSenuelo = cifrador.cifrar(tokens.nuevaClave());
    }

    @Override
    public SesionIniciada iniciar(String usuario, String clave, boolean recordar) {
        LocalDateTime ahora = LocalDateTime.now(reloj);
        String claveRecibida = clave == null ? "" : clave;
        Optional<Usuario> encontrado = buscarPorLogin(usuario);
        if (encontrado.isEmpty()) {
            cifrador.verificar(claveRecibida, hashSenuelo);
            throw new NoAutenticado(CREDENCIALES_INVALIDAS);
        }
        Usuario actual = encontrado.get();
        if (actual.bloqueado(ahora)) {
            throw new NoAutenticado("Demasiados intentos fallidos. Intenta de nuevo en "
                    + minutosRestantes(actual, ahora) + " minuto(s)");
        }
        if (!cifrador.verificar(claveRecibida, actual.hashClave())) {
            Usuario conFallo = actual.conFallo(ahora);
            usuarios.actualizar(conFallo);
            if (conFallo.bloqueado(ahora)) {
                throw new NoAutenticado("Demasiados intentos fallidos. El usuario queda bloqueado "
                        + Usuario.BLOQUEO.toMinutes() + " minutos");
            }
            throw new NoAutenticado(CREDENCIALES_INVALIDAS);
        }
        if (!actual.activo()) {
            throw new NoAutenticado("El usuario está inactivo, comunícate con el administrador");
        }
        Empresa empresa = empresaHabilitada(actual.idEmpresa());
        String token = tokens.nuevaClave();
        String huella = tokens.huella(token);
        LocalDateTime expira = ahora.plus(recordar ? DURACION_SESION_RECORDADA : DURACION_SESION);
        transacciones.ejecutar(() -> {
            usuarios.actualizar(actual.conIngreso(ahora));
            sesiones.eliminarVencidas(ahora);
            sesiones.crear(huella, actual.idUsuario(), ahora, expira);
            return null;
        });
        return new SesionIniciada(token, expira,
                new Acceso(empresa, actual.idUsuario(), actual.nombre(), actual.rol(), huella));
    }

    @Override
    public Acceso autenticar(String claveApi, String tokenSesion) {
        if (tokenSesion != null && !tokenSesion.isBlank()) {
            return autenticarSesion(tokenSesion.strip());
        }
        if (claveApi != null && !claveApi.isBlank()) {
            return Acceso.sistema(gestionEmpresas.autenticar(claveApi));
        }
        throw new NoAutenticado("Debes iniciar sesión");
    }

    @Override
    public void cerrar(String tokenSesion) {
        if (tokenSesion != null && !tokenSesion.isBlank()) {
            sesiones.eliminar(tokens.huella(tokenSesion.strip()));
        }
    }

    @Override
    public void cambiarClave(Acceso acceso, String claveActual, String claveNueva) {
        acceso.exigirUsuario();
        Usuario actual = usuarios.porId(acceso.idUsuario())
                .orElseThrow(() -> new NoAutenticado("Debes iniciar sesión"));
        if (!cifrador.verificar(claveActual == null ? "" : claveActual, actual.hashClave())) {
            throw new ReglaNegocioException("La contraseña actual no es correcta");
        }
        Usuario.validarClave(claveNueva);
        transacciones.ejecutar(() -> {
            usuarios.actualizar(actual.conClave(cifrador.cifrar(claveNueva)));
            sesiones.eliminarDeUsuario(actual.idUsuario(), acceso.huellaSesion());
            return null;
        });
    }

    @Override
    public List<Usuario> listar(Acceso acceso) {
        acceso.exigirAdministrador();
        return usuarios.listar(acceso.idEmpresa()).stream()
                .sorted(Comparator.comparing(Usuario::activo).reversed().thenComparing(Usuario::nombre))
                .toList();
    }

    @Override
    public Usuario crear(Acceso acceso, NuevoUsuario nuevo) {
        acceso.exigirAdministrador();
        return crearInicial(acceso.idEmpresa(), nuevo);
    }

    @Override
    public Usuario crearInicial(long idEmpresa, NuevoUsuario nuevo) {
        empresas.porId(idEmpresa).orElseThrow(() -> new NoEncontrado("No existe la empresa " + idEmpresa));
        String login = Usuario.normalizarUsuario(nuevo.usuario());
        String nombre = Usuario.normalizarNombre(nuevo.nombre());
        if (nuevo.rol() == null) {
            throw new ReglaNegocioException("Debes elegir el rol del usuario");
        }
        Usuario.validarClave(nuevo.clave());
        if (usuarios.porUsuario(login).isPresent()) {
            throw new ReglaNegocioException("El usuario " + login + " ya existe, elige otro");
        }
        Usuario usuario = new Usuario(null, idEmpresa, login, nombre, nuevo.rol(), cifrador.cifrar(nuevo.clave()),
                true, 0, null, null);
        long id = usuarios.insertar(usuario);
        return usuarios.porId(id).orElseThrow(() -> new IllegalStateException("No se pudo leer el usuario creado"));
    }

    @Override
    public Usuario actualizar(Acceso acceso, long idUsuario, CambioUsuario cambio) {
        acceso.exigirAdministrador();
        Usuario actual = usuarios.porId(idUsuario)
                .filter(u -> u.idEmpresa() == acceso.idEmpresa())
                .orElseThrow(() -> new NoEncontrado("No existe el usuario " + idUsuario));
        String nombre = cambio.nombre() == null ? actual.nombre() : Usuario.normalizarNombre(cambio.nombre());
        Rol rol = cambio.rol() == null ? actual.rol() : cambio.rol();
        boolean activo = cambio.activo() == null ? actual.activo() : cambio.activo();
        boolean esElMismo = Objects.equals(acceso.idUsuario(), idUsuario);
        if (esElMismo && (rol != Rol.ADMIN || !activo)) {
            throw new ReglaNegocioException("No puedes quitarte el rol de administrador ni desactivar tu propio usuario");
        }
        Usuario nuevo = actual.conDatos(nombre, rol, activo);
        boolean cambiaClave = cambio.nuevaClave() != null && !cambio.nuevaClave().isEmpty();
        if (cambiaClave) {
            Usuario.validarClave(cambio.nuevaClave());
            nuevo = nuevo.conClave(cifrador.cifrar(cambio.nuevaClave()));
        }
        Usuario guardar = nuevo;
        boolean cerrarSesiones = cambiaClave || !activo || rol != actual.rol();
        transacciones.ejecutar(() -> {
            usuarios.actualizar(guardar);
            if (cerrarSesiones) {
                sesiones.eliminarDeUsuario(idUsuario, esElMismo ? acceso.huellaSesion() : null);
            }
            return null;
        });
        return guardar;
    }

    private Acceso autenticarSesion(String token) {
        LocalDateTime ahora = LocalDateTime.now(reloj);
        String huella = tokens.huella(token);
        SesionGuardada sesion = sesiones.porHuella(huella)
                .orElseThrow(() -> new NoAutenticado("Tu sesión terminó, ingresa de nuevo"));
        if (!ahora.isBefore(sesion.expira())) {
            sesiones.eliminar(huella);
            throw new NoAutenticado("Tu sesión terminó, ingresa de nuevo");
        }
        Usuario usuario = usuarios.porId(sesion.idUsuario())
                .filter(Usuario::activo)
                .orElseThrow(() -> new NoAutenticado("Tu usuario ya no está activo"));
        Empresa empresa = empresaHabilitada(usuario.idEmpresa());
        return new Acceso(empresa, usuario.idUsuario(), usuario.nombre(), usuario.rol(), huella);
    }

    private Empresa empresaHabilitada(long idEmpresa) {
        Empresa empresa = empresas.porId(idEmpresa)
                .orElseThrow(() -> new NoAutenticado("La empresa del usuario no existe"));
        if (!empresa.activa()) {
            throw new AccesoDenegado("La empresa está inactiva en Agenda Ya");
        }
        verificador.exigirRestaurante(empresa.idCliente());
        return empresa;
    }

    private Optional<Usuario> buscarPorLogin(String usuario) {
        try {
            return usuarios.porUsuario(Usuario.normalizarUsuario(usuario));
        } catch (ReglaNegocioException e) {
            return Optional.empty();
        }
    }

    private static long minutosRestantes(Usuario usuario, LocalDateTime ahora) {
        return Math.max(1, Duration.between(ahora, usuario.bloqueadoHasta()).toMinutes() + 1);
    }
}
