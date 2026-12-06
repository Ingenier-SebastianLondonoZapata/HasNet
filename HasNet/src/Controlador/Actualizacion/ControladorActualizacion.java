package Controlador.Actualizacion;

import Actualizacion.ManifiestoActualizacion;
import Actualizacion.ServicioActualizacion;
import Actualizacion.VersionSistema;
import Controlador.Alertas.ControladorAlertas;
import Vista.Actualizacion.VistaActualizacion;
import java.nio.file.Path;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.swing.SwingUtilities;

public final class ControladorActualizacion {

    private static final Logger LOGGER = Logger.getLogger(ControladorActualizacion.class.getName());

    private ControladorActualizacion() {
    }

    public static void verificarAlIniciar(Runnable continuar) {
        Path instalacion = ServicioActualizacion.carpetaInstalacion();
        if (instalacion == null) {
            continuar.run();
            return;
        }
        Thread hilo = new Thread(() -> {
            ManifiestoActualizacion manifiesto = consultar();
            if (manifiesto == null) {
                SwingUtilities.invokeLater(continuar);
            } else if (!ServicioActualizacion.puedeEscribir(instalacion)) {
                LOGGER.log(Level.WARNING, "Sin permiso de escritura en {0} para actualizar", instalacion);
                SwingUtilities.invokeLater(() -> {
                    ControladorAlertas.alertFail("Hay una actualización disponible (" + VersionSistema.actual() + " → " + manifiesto.getVersion()
                            + ") pero este usuario de Windows no tiene permiso para modificar " + instalacion + ". Comuníquese con soporte.");
                    continuar.run();
                });
            } else {
                actualizar(instalacion, manifiesto, continuar);
            }
        }, "busqueda-actualizacion");
        hilo.setDaemon(true);
        hilo.start();
    }

    private static ManifiestoActualizacion consultar() {
        try {
            return ServicioActualizacion.buscarActualizacion();
        } catch (Exception ex) {
            LOGGER.log(Level.WARNING, "No se pudo consultar si hay actualizaciones", ex);
            return null;
        }
    }

    private static void actualizar(Path instalacion, ManifiestoActualizacion manifiesto, Runnable continuar) {
        VistaActualizacion[] vista = new VistaActualizacion[1];
        try {
            SwingUtilities.invokeAndWait(() -> {
                vista[0] = new VistaActualizacion(manifiesto.getVersion());
                vista[0].mostrarMensaje("Descargando la nueva versión...");
                vista[0].setVisible(true);
            });
            Path paquete = ServicioActualizacion.descargar(manifiesto, vista[0]::mostrarProgreso);
            vista[0].mostrarIndeterminado("Reiniciando el sistema para instalar...");
            ServicioActualizacion.lanzarAplicador(instalacion, paquete, manifiesto.getVersion());
            System.exit(0);
        } catch (Exception ex) {
            LOGGER.log(Level.SEVERE, "No se pudo descargar la actualización " + manifiesto.getVersion(), ex);
            SwingUtilities.invokeLater(() -> {
                if (vista[0] != null) {
                    vista[0].dispose();
                }
                ControladorAlertas.alertFail("No se pudo descargar la actualización " + manifiesto.getVersion()
                        + ". El sistema se abrirá con la versión actual y lo intentará de nuevo en el próximo inicio.");
                continuar.run();
            });
        }
    }
}
