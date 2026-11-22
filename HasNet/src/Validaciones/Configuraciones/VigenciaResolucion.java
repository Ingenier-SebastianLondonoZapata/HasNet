package Validaciones.Configuraciones;

import Controlador.Alertas.ControladorAlertas;
import Dao.Configuraciones.DaoResoluciones;
import Modelo.Maestra.ModeloResolucion;
import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;

public final class VigenciaResolucion {

    private static final Logger LOGGER = Logger.getLogger(VigenciaResolucion.class.getName());

    private VigenciaResolucion() {
    }

    public static boolean validar(Object idResolucion) {
        String error = obtenerError(idResolucion);
        if (error != null) {
            ControladorAlertas.alertFail(error);
            return false;
        }
        return true;
    }

    public static String obtenerError(Object idResolucion) {
        int id;
        try {
            id = Integer.parseInt(String.valueOf(idResolucion));
        } catch (NumberFormatException ex) {
            return "Seleccione una resolución para continuar.";
        }

        try {
            ModeloResolucion vencida = new DaoResoluciones().obtenerResolucionVencida(id);
            return vencida == null ? null
                    : "La resolución \"" + vencida.getDescripcionResolucion() + "\" venció el " + vencida.getFechaFinal()
                    + ". Seleccione otra, o actualícela o inactívela en Configuraciones.";
        } catch (SQLException ex) {
            LOGGER.log(Level.SEVERE, "No se pudo verificar la vigencia de la resolución " + id, ex);
            return "No fue posible verificar la vigencia de la resolución. Intente nuevamente.";
        }
    }
}
