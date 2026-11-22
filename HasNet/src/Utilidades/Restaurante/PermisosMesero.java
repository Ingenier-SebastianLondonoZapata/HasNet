package Utilidades.Restaurante;

import Dao.Terceros.DaoContactos;
import Utilidades.DatosMaestra;
import clases.Instancias;

public final class PermisosMesero {

    public static final String CARGO_MESERO = "MESERO";
    private static final String USUARIO_ADMINISTRADOR = "ADMIN";

    private PermisosMesero() {
    }

    public static boolean esMesero() {
        Instancias instancias = Instancias.getInstancias();
        String usuario = instancias.getUsuario();
        if (usuario == null || usuario.isEmpty() || USUARIO_ADMINISTRADOR.equals(usuario)) {
            return false;
        }
        if (instancias.getConfiguraciones() == null || !instancias.getConfiguraciones().isRestaurante()) {
            return false;
        }
        return new DaoContactos().usuarioTieneCargo(usuario, CARGO_MESERO);
    }

    public static boolean soloVeMesas() {
        return DatosMaestra.isSoloMesas() && esMesero();
    }

    public static boolean puedeRealizarDomicilios() {
        Instancias instancias = Instancias.getInstancias();
        if (USUARIO_ADMINISTRADOR.equals(instancias.getUsuario())) {
            return true;
        }
        if (instancias.getConfiguraciones() == null || !instancias.getConfiguraciones().isRestaurante()) {
            return true;
        }
        return instancias.getUsuarioLog() != null && instancias.getUsuarioLog().isDomicilios();
    }

    public static boolean puedeFacturarMesas() {
        return DatosMaestra.isFacturarMesas() || !esMesero();
    }
}
