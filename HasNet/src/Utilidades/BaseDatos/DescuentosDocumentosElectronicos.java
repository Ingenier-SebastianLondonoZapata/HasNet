package Utilidades.BaseDatos;

import Utilidades.Constantes;
import clases.Instancias;
import clases.metodosGenerales;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.ReentrantLock;
import java.util.logging.Level;
import java.util.logging.Logger;

public final class DescuentosDocumentosElectronicos {

    private static final Logger LOGGER = Logger.getLogger(DescuentosDocumentosElectronicos.class.getName());
    private static final String TABLA = Constantes.tablaPrincipal("bdDescuentosElectronicosPendientes");
    private static final String BLOQUEO = "hasnet_descuentos_electronicos";
    private static final int MINUTOS_REINTENTO = 5;
    private static final ReentrantLock EN_PROCESO = new ReentrantLock();

    private static volatile boolean tablaVerificada;
    private static ScheduledExecutorService reintentos;

    private DescuentosDocumentosElectronicos() {
    }

    public static boolean registrarConsumo(String documento) {
        String idCliente = Constantes.leerIdentificadorCliente();
        String fecha = metodosGenerales.fechaHora();
        SQL1 pagos = Instancias.getInstancias().getSqlPagos();
        boolean registrado = pagos.agregarRegistroFactura(idCliente, documento, fecha);
        boolean descontado = pagos.consumirDocumentoElectronico(idCliente);
        if (registrado && descontado) {
            return true;
        }
        guardarPendiente(idCliente, documento, fecha, !registrado, !descontado);
        return false;
    }

    public static int pendientesPorDescontar(String idCliente) {
        try (Connection conexion = MySql_connection.crearConexionPrincipal()) {
            asegurarTabla(conexion);
            try (PreparedStatement consulta = conexion.prepareStatement(
                    "SELECT COUNT(*) FROM " + TABLA + " WHERE idCliente = ? AND descuentoPendiente = 1")) {
                consulta.setString(1, idCliente);
                try (ResultSet resultado = consulta.executeQuery()) {
                    return resultado.next() ? resultado.getInt(1) : 0;
                }
            }
        } catch (SQLException | RuntimeException ex) {
            LOGGER.log(Level.WARNING, "No se pudo consultar los descuentos electrónicos pendientes", ex);
            return 0;
        }
    }

    public static synchronized void iniciarReintentos() {
        if (reintentos != null) {
            return;
        }
        reintentos = Executors.newSingleThreadScheduledExecutor(tarea -> {
            Thread hilo = new Thread(tarea, "reintento-descuentos-electronicos");
            hilo.setDaemon(true);
            return hilo;
        });
        reintentos.scheduleWithFixedDelay(DescuentosDocumentosElectronicos::reintentarPendientes, 0, MINUTOS_REINTENTO, TimeUnit.MINUTES);
    }

    public static void reintentarPendientes() {
        if (!EN_PROCESO.tryLock()) {
            return;
        }
        try (Connection conexion = MySql_connection.crearConexionPrincipal()) {
            asegurarTabla(conexion);
            List<Pendiente> pendientes = leerPendientes(conexion);
            if (pendientes.isEmpty() || !bloquear(conexion)) {
                return;
            }
            try {
                procesar(conexion, leerPendientes(conexion));
            } finally {
                liberar(conexion);
            }
        } catch (SQLException | RuntimeException ex) {
            LOGGER.log(Level.WARNING, "No se pudo reintentar los descuentos electrónicos pendientes", ex);
        } finally {
            EN_PROCESO.unlock();
        }
    }

    private static void procesar(Connection conexion, List<Pendiente> pendientes) throws SQLException {
        SQL1 pagos = Instancias.getInstancias().getSqlPagos();
        for (Pendiente pendiente : pendientes) {
            boolean registroFallido = false;
            if (pendiente.registroPendiente) {
                if (pagos.agregarRegistroFactura(pendiente.idCliente, pendiente.documento, pendiente.fecha)) {
                    actualizar(conexion, "UPDATE " + TABLA + " SET registroPendiente = 0 WHERE id = ?", pendiente.id);
                } else {
                    registroFallido = true;
                }
            }
            if (pendiente.descuentoPendiente) {
                if (!pagos.consumirDocumentoElectronico(pendiente.idCliente)) {
                    marcarIntento(conexion, pendiente.id);
                    return;
                }
                actualizar(conexion, "UPDATE " + TABLA + " SET descuentoPendiente = 0 WHERE id = ?", pendiente.id);
            }
            if (registroFallido) {
                marcarIntento(conexion, pendiente.id);
                continue;
            }
            actualizar(conexion, "DELETE FROM " + TABLA + " WHERE id = ? AND registroPendiente = 0 AND descuentoPendiente = 0", pendiente.id);
            LOGGER.log(Level.INFO, "Descuento electrónico pendiente aplicado: {0}", pendiente.documento);
        }
    }

    private static List<Pendiente> leerPendientes(Connection conexion) throws SQLException {
        List<Pendiente> pendientes = new ArrayList<>();
        try (PreparedStatement consulta = conexion.prepareStatement("SELECT id, idCliente, documento, fecha, registroPendiente, descuentoPendiente FROM "
                + TABLA + " WHERE registroPendiente = 1 OR descuentoPendiente = 1 ORDER BY id");
                ResultSet resultado = consulta.executeQuery()) {
            while (resultado.next()) {
                Pendiente pendiente = new Pendiente();
                pendiente.id = resultado.getLong(1);
                pendiente.idCliente = resultado.getString(2);
                pendiente.documento = resultado.getString(3);
                pendiente.fecha = resultado.getString(4);
                pendiente.registroPendiente = resultado.getBoolean(5);
                pendiente.descuentoPendiente = resultado.getBoolean(6);
                pendientes.add(pendiente);
            }
        }
        return pendientes;
    }

    private static void guardarPendiente(String idCliente, String documento, String fecha, boolean registroPendiente, boolean descuentoPendiente) {
        try (Connection conexion = MySql_connection.crearConexionPrincipal()) {
            asegurarTabla(conexion);
            try (PreparedStatement insercion = conexion.prepareStatement("INSERT INTO " + TABLA
                    + " (idCliente, documento, fecha, registroPendiente, descuentoPendiente, intentos, fechaCreacion) VALUES (?, ?, ?, ?, ?, 0, NOW())")) {
                insercion.setString(1, idCliente);
                insercion.setString(2, documento);
                insercion.setString(3, fecha);
                insercion.setBoolean(4, registroPendiente);
                insercion.setBoolean(5, descuentoPendiente);
                insercion.executeUpdate();
            }
            LOGGER.log(Level.WARNING, "Descuento electrónico de {0} guardado como pendiente", documento);
        } catch (SQLException | RuntimeException ex) {
            LOGGER.log(Level.SEVERE, "No se pudo guardar el descuento electrónico pendiente de " + documento, ex);
        }
        iniciarReintentos();
    }

    private static void marcarIntento(Connection conexion, long id) throws SQLException {
        actualizar(conexion, "UPDATE " + TABLA + " SET intentos = intentos + 1, ultimoIntento = NOW() WHERE id = ?", id);
    }

    private static void actualizar(Connection conexion, String sql, long id) throws SQLException {
        try (PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setLong(1, id);
            sentencia.executeUpdate();
        }
    }

    private static void asegurarTabla(Connection conexion) throws SQLException {
        if (tablaVerificada) {
            return;
        }
        try (Statement sentencia = conexion.createStatement()) {
            sentencia.execute("CREATE TABLE IF NOT EXISTS " + TABLA + " (id BIGINT NOT NULL AUTO_INCREMENT, idCliente VARCHAR(50) NOT NULL, "
                    + "documento VARCHAR(100) NOT NULL, fecha VARCHAR(40) NULL, registroPendiente TINYINT(1) NOT NULL DEFAULT 0, "
                    + "descuentoPendiente TINYINT(1) NOT NULL DEFAULT 0, intentos INT NOT NULL DEFAULT 0, ultimoIntento DATETIME NULL, "
                    + "fechaCreacion DATETIME NOT NULL, PRIMARY KEY (id)) ENGINE=InnoDB DEFAULT CHARSET=utf8");
        }
        tablaVerificada = true;
    }

    private static boolean bloquear(Connection conexion) throws SQLException {
        try (PreparedStatement adquirir = conexion.prepareStatement("SELECT GET_LOCK(?, 0)")) {
            adquirir.setString(1, BLOQUEO);
            try (ResultSet resultado = adquirir.executeQuery()) {
                return resultado.next() && resultado.getInt(1) == 1;
            }
        }
    }

    private static void liberar(Connection conexion) {
        try (PreparedStatement liberar = conexion.prepareStatement("SELECT RELEASE_LOCK(?)")) {
            liberar.setString(1, BLOQUEO);
            liberar.executeQuery().close();
        } catch (SQLException ex) {
            LOGGER.log(Level.WARNING, "No se pudo liberar el bloqueo de descuentos electrónicos", ex);
        }
    }

    private static final class Pendiente {

        long id;
        String idCliente;
        String documento;
        String fecha;
        boolean registroPendiente;
        boolean descuentoPendiente;
    }
}
