package Dao.Documentos;

import Modelo.FacturacionElectronica.Salida.ModeloDocumentoElectronico;
import Utilidades.BaseDatos.MySql_connection;
import Utilidades.Constantes;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.logging.Level;
import java.util.logging.Logger;

public class DaoDocumentosElectronicos {

    private static final Logger LOGGER = Logger.getLogger(DaoDocumentosElectronicos.class.getName());
    private static final Set<String> BASES_VERIFICADAS = ConcurrentHashMap.newKeySet();

    private Connection conexion() throws SQLException {
        Connection conexion = MySql_connection.getInstancia(Constantes.BASE_DATOS_PRINCIPAL).getConnection();
        if (conexion == null) {
            throw new SQLException("Sin conexión a la base de datos");
        }
        asegurarTabla(conexion);
        return conexion;
    }

    private static void asegurarTabla(Connection conexion) throws SQLException {
        String base = String.valueOf(conexion.getCatalog());
        if (BASES_VERIFICADAS.contains(base)) {
            return;
        }
        try (Statement sentencia = conexion.createStatement()) {
            sentencia.execute("CREATE TABLE IF NOT EXISTS bdDocumentosElectronicos ("
                    + "documento VARCHAR(100) NOT NULL, "
                    + "tipo VARCHAR(40) NOT NULL, "
                    + "prefijo VARCHAR(10) NOT NULL DEFAULT '', "
                    + "numero VARCHAR(50) NOT NULL, "
                    + "cufe VARCHAR(255) NULL, "
                    + "pdf LONGBLOB NULL, "
                    + "fechaRegistro DATETIME NOT NULL, "
                    + "fechaDescarga DATETIME NULL, "
                    + "PRIMARY KEY (documento)"
                    + ") ENGINE=InnoDB DEFAULT CHARSET=utf8");
        }
        BASES_VERIFICADAS.add(base);
    }

    public boolean registrar(String documento, String tipo, String prefijo, String numero) {
        String sql = "INSERT INTO bdDocumentosElectronicos (documento, tipo, prefijo, numero, fechaRegistro) VALUES (?, ?, ?, ?, NOW()) "
                + "ON DUPLICATE KEY UPDATE tipo = VALUES(tipo), prefijo = VALUES(prefijo), numero = VALUES(numero), "
                + "fechaRegistro = VALUES(fechaRegistro), cufe = NULL, pdf = NULL, fechaDescarga = NULL";
        try (PreparedStatement ps = conexion().prepareStatement(sql)) {
            ps.setString(1, documento);
            ps.setString(2, tipo);
            ps.setString(3, prefijo == null ? "" : prefijo);
            ps.setString(4, numero);
            return ps.executeUpdate() > 0;
        } catch (SQLException ex) {
            LOGGER.log(Level.SEVERE, "No se pudo registrar el documento electrónico " + documento, ex);
            return false;
        }
    }

    public ModeloDocumentoElectronico obtener(String documento) {
        String sql = "SELECT documento, tipo, prefijo, numero, cufe, pdf FROM bdDocumentosElectronicos WHERE documento = ?";
        try (PreparedStatement ps = conexion().prepareStatement(sql)) {
            ps.setString(1, documento);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                ModeloDocumentoElectronico modelo = new ModeloDocumentoElectronico();
                modelo.setDocumento(rs.getString("documento"));
                modelo.setTipo(rs.getString("tipo"));
                modelo.setPrefijo(rs.getString("prefijo"));
                modelo.setNumero(rs.getString("numero"));
                modelo.setCufe(rs.getString("cufe"));
                modelo.setPdf(rs.getBytes("pdf"));
                return modelo;
            }
        } catch (SQLException ex) {
            LOGGER.log(Level.SEVERE, "No se pudo consultar el documento electrónico " + documento, ex);
            return null;
        }
    }

    public String obtenerCufe(String documento) {
        ModeloDocumentoElectronico guardado = obtener(documento);
        return guardado == null || guardado.getCufe() == null ? "" : guardado.getCufe().trim();
    }

    public boolean guardarCufe(String documento, String tipo, String prefijo, String numero, String cufe) {
        String sql = "INSERT INTO bdDocumentosElectronicos (documento, tipo, prefijo, numero, cufe, fechaRegistro) "
                + "VALUES (?, ?, ?, ?, ?, NOW()) ON DUPLICATE KEY UPDATE cufe = VALUES(cufe)";
        try (PreparedStatement ps = conexion().prepareStatement(sql)) {
            ps.setString(1, documento);
            ps.setString(2, tipo);
            ps.setString(3, prefijo == null ? "" : prefijo);
            ps.setString(4, numero);
            ps.setString(5, cufe);
            return ps.executeUpdate() > 0;
        } catch (SQLException ex) {
            LOGGER.log(Level.SEVERE, "No se pudo guardar el CUFE del documento electrónico " + documento, ex);
            return false;
        }
    }

    public boolean guardarPdf(ModeloDocumentoElectronico modelo) {
        String sql = "INSERT INTO bdDocumentosElectronicos (documento, tipo, prefijo, numero, cufe, pdf, fechaRegistro, fechaDescarga) "
                + "VALUES (?, ?, ?, ?, ?, ?, NOW(), NOW()) "
                + "ON DUPLICATE KEY UPDATE cufe = VALUES(cufe), pdf = VALUES(pdf), fechaDescarga = VALUES(fechaDescarga)";
        try (PreparedStatement ps = conexion().prepareStatement(sql)) {
            ps.setString(1, modelo.getDocumento());
            ps.setString(2, modelo.getTipo());
            ps.setString(3, modelo.getPrefijo() == null ? "" : modelo.getPrefijo());
            ps.setString(4, modelo.getNumero());
            ps.setString(5, modelo.getCufe());
            ps.setBytes(6, modelo.getPdf());
            return ps.executeUpdate() > 0;
        } catch (SQLException ex) {
            LOGGER.log(Level.SEVERE, "No se pudo guardar el PDF del documento electrónico " + modelo.getDocumento(), ex);
            return false;
        }
    }
}
