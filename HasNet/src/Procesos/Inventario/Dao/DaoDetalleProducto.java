package Procesos.Inventario.Dao;

import Enums.EstadosDetalleProducto;
import Enums.Tablas;
import Estrategia.AbstractDao;
import Modelo.Inventario.DetalleProducto;
import Modelo.Inventario.FiltroReporteInventario;
import Utilidades.BaseDatos.FiltrosSql;
import Utilidades.Constantes;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class DaoDetalleProducto extends AbstractDao {

    /**
     * Reporte de inventario detallado armado sobre bdDetalleProductos y bdProductos; reemplaza a la
     * vista inventarioDetallado, que no estaba versionada. Solo trae el detalle que sigue en
     * existencia (mismo criterio que {@link #existeImeiOSerialEnInventario}).
     */
    public static String consultaReporteInventarioDetallado(FiltroReporteInventario filtro) {
        return "(SELECT p.Codigo AS Codigo, p.idSistema AS idSistema, p.Descripcion AS Descripcion, "
                + "CAST(COALESCE(d.cantidadDisponible, 0) AS DECIMAL(18, " + Constantes.MAX_DECIMALES_CANTIDAD + ")) AS cantidad, "
                + "d.imei AS imei, d.color AS color, d.talla AS talla, d.lote AS lote, "
                + "DATE_FORMAT(d.fechaVencimiento, '%d/%m/%Y') AS fechaVencimiento, "
                + "d.temperatura AS temperatura, d.estado AS estado, d.bodega AS bodega, p.Proveedor AS Proveedor "
                + "FROM " + Tablas.DETALLE_PRODUCTO.getNombre() + " d "
                + "INNER JOIN " + Tablas.PRODUCTOS.getNombre() + " p ON p.idSistema = d.producto "
                + "LEFT JOIN " + Tablas.INVENTARIO.getNombre() + " i ON i.idSistema = p.idSistema AND i.idBodega = d.bodega"
                + condicionesDetalle(filtro) + ") AS inventarioDetallado";
    }

    private static String condicionesDetalle(FiltroReporteInventario filtro) {
        List<String> condiciones = new ArrayList<>();
        condiciones.add("d.estado IN (" + FiltrosSql.literal(EstadosDetalleProducto.DISPONIBLE.getNombre())
                + ", " + FiltrosSql.literal(EstadosDetalleProducto.EN_PEDIDO.getNombre()) + ")");
        condiciones.add("d.bodega = " + FiltrosSql.literal(filtro.getBodega()));

        FiltrosSql.agregarEn(condiciones, DaoInventario.estado(), filtro.getEstados());
        if (filtro.tieneRangoInventario()) {
            condiciones.add("(COALESCE(i.inventario, 0) >= " + filtro.getInventarioDesde().toPlainString()
                    + " AND COALESCE(i.inventario, 0) <= " + filtro.getInventarioHasta().toPlainString() + ")");
        }

        FiltrosSql.agregarEn(condiciones, "d.imei", filtro.getImeis());
        FiltrosSql.agregarEn(condiciones, "d.color", filtro.getColores());
        FiltrosSql.agregarEn(condiciones, "p.idSistema", filtro.getProductos());
        FiltrosSql.agregarEn(condiciones, "p.grupo", filtro.getGrupos());
        FiltrosSql.agregarEn(condiciones, "p.Proveedor", filtro.getProveedores());

        return FiltrosSql.donde(condiciones);
    }

    private static final String ESTADOS_ACTIVOS = "'" + EstadosDetalleProducto.DISPONIBLE.getNombre() + "', '"
            + EstadosDetalleProducto.EN_PEDIDO.getNombre() + "', '"
            + EstadosDetalleProducto.EN_PLAN_SEPARE.getNombre() + "', '"
            + EstadosDetalleProducto.EN_MESA.getNombre() + "', '"
            + EstadosDetalleProducto.EN_TRANSITO.getNombre() + "'";

    public BigDecimal cantidadDisponible(String idDetalle) {
        String sql = "SELECT cantidadDisponible FROM " + Tablas.DETALLE_PRODUCTO.getNombre()
                + " WHERE Id = ? AND estado = '" + EstadosDetalleProducto.DISPONIBLE.getNombre() + "'";
        try (PreparedStatement ps = getConnection().prepareStatement(sql)) {
            ps.setString(1, idDetalle);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next() && rs.getBigDecimal(1) != null) {
                    return rs.getBigDecimal(1);
                }
            }
        } catch (SQLException ex) {
            java.util.logging.Logger.getLogger(DaoDetalleProducto.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        return BigDecimal.ZERO;
    }

    public boolean existeImeiOSerialEnInventario(String imeiOSerial) throws SQLException {
        String sql = "SELECT 1 FROM " + Tablas.DETALLE_PRODUCTO.getNombre() + " WHERE imei = ? AND estado IN (" + ESTADOS_ACTIVOS + ") LIMIT 1";

        try (PreparedStatement ps = getConnection().prepareStatement(sql)) {
            ps.setString(1, imeiOSerial);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public List<String> obtenerImeisRegistrados(List<String> imeis, String documentoExcluido) throws SQLException {
        List<String> registrados = new ArrayList<>();
        if (imeis.isEmpty()) {
            return registrados;
        }

        StringBuilder marcadores = new StringBuilder();
        for (int i = 0; i < imeis.size(); i++) {
            marcadores.append(i == 0 ? "?" : ", ?");
        }

        String sql = "SELECT DISTINCT imei FROM " + Tablas.DETALLE_PRODUCTO.getNombre()
                + " WHERE imei IN (" + marcadores + ") AND estado IN (" + ESTADOS_ACTIVOS + ")"
                + " AND (? IS NULL OR numIngreso IS NULL OR numIngreso <> ?)";

        try (PreparedStatement ps = getConnection().prepareStatement(sql)) {
            int indice = 1;
            for (String imei : imeis) {
                ps.setString(indice++, imei);
            }
            ps.setString(indice++, documentoExcluido);
            ps.setString(indice, documentoExcluido);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    registrados.add(rs.getString("imei"));
                }
            }
        }
        return registrados;
    }

    public void eliminarDetallesEnTransito(String documento) throws SQLException {
        String sql = "DELETE FROM " + Tablas.DETALLE_PRODUCTO.getNombre() + " WHERE numIngreso = ? AND estado = ?";

        try (PreparedStatement ps = getConnection().prepareStatement(sql)) {
            ps.setString(1, documento);
            ps.setString(2, EstadosDetalleProducto.EN_TRANSITO.getNombre());
            ps.executeUpdate();
        }
    }

    public void anularDetallesEnTransito(String documento) throws SQLException {
        anularDetallesPorEstado(documento, EstadosDetalleProducto.EN_TRANSITO);
    }

    public void anularDetallesDisponibles(String documento) throws SQLException {
        anularDetallesPorEstado(documento, EstadosDetalleProducto.DISPONIBLE);
    }

    private void anularDetallesPorEstado(String documento, EstadosDetalleProducto estado) throws SQLException {
        String sql = "UPDATE " + Tablas.DETALLE_PRODUCTO.getNombre() + " SET estado = ? WHERE numIngreso = ? AND estado = ?";

        try (PreparedStatement ps = getConnection().prepareStatement(sql)) {
            ps.setString(1, EstadosDetalleProducto.ANULADO.getNombre());
            ps.setString(2, documento);
            ps.setString(3, estado.getNombre());
            ps.executeUpdate();
        }
    }

    public boolean existeColor(String nombre) throws SQLException {
        return existeNombre(Tablas.COLORES, nombre);
    }

    public void crearColor(String nombre) throws SQLException {
        insertarNombre(Tablas.COLORES, nombre);
    }

    public boolean existeTalla(String nombre) throws SQLException {
        return existeNombre(Tablas.TALLA, nombre);
    }

    public void crearTalla(String nombre) throws SQLException {
        insertarNombre(Tablas.TALLA, nombre);
    }

    private boolean existeNombre(Tablas tabla, String nombre) throws SQLException {
        try (PreparedStatement ps = getConnection().prepareStatement("SELECT 1 FROM " + tabla.getNombre() + " WHERE nombre = ? LIMIT 1")) {
            ps.setString(1, nombre);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    private void insertarNombre(Tablas tabla, String nombre) throws SQLException {
        try (PreparedStatement ps = getConnection().prepareStatement("INSERT INTO " + tabla.getNombre() + " (nombre) VALUES (?)")) {
            ps.setString(1, nombre);
            ps.executeUpdate();
        }
    }

    public void actualizarConsecutivo(Connection conn, int cantidadRegistros) throws SQLException {
        String sql = "UPDATE " + Tablas.CONSECUTIVOS.getNombre() + " SET numero = numero + ? WHERE Id = 'DETALLEPROD'";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, cantidadRegistros);
            ps.executeUpdate();
        }
    }

    public List<DetalleProducto> obtenerDetalleProductosDocumento(String documento) {
        List<DetalleProducto> detalles = new ArrayList<>();
        String sql = "SELECT producto, descripcion, cantidadComprada, imei, lote, fechaVencimiento, temperatura, color, talla "
                + "FROM " + Tablas.DETALLE_PRODUCTO.getNombre() + " WHERE numIngreso = ?";

        try (PreparedStatement ps = getConnection().prepareStatement(sql)) {
            ps.setString(1, documento);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    detalles.add(new DetalleProducto(
                            null,
                            rs.getString("producto"),
                            rs.getString("descripcion"),
                            rs.getString("imei"),
                            rs.getString("lote"),
                            rs.getString("color"),
                            rs.getString("talla"),
                            rs.getDate("fechaVencimiento") != null ? rs.getDate("fechaVencimiento").toLocalDate() : null,
                            rs.getString("temperatura"),
                            null,
                            null,
                            rs.getBigDecimal("cantidadComprada"),
                            null
                    ));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al obtener precompra detalle: " + e.getMessage());
        }
        return detalles;
    }

    public List<DetalleProducto> obtenerDetalleProductosPrecargados(String ingreso) {
        List<DetalleProducto> detalles = new ArrayList<>();
        String sql = "SELECT producto, descripcion, cantidadComprada, imei, lote, fechaVencimiento, temperatura, color, talla "
                + "FROM " + Tablas.PRECARGAR_DETALLE.getNombre() + " WHERE ingreso = ?";

        try (PreparedStatement ps = getConnection().prepareStatement(sql)) {
            ps.setString(1, ingreso);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    detalles.add(new DetalleProducto(
                            null,
                            rs.getString("producto"),
                            rs.getString("descripcion"),
                            rs.getString("imei"),
                            rs.getString("lote"),
                            rs.getString("color"),
                            rs.getString("talla"),
                            rs.getDate("fechaVencimiento") != null ? rs.getDate("fechaVencimiento").toLocalDate() : null,
                            rs.getString("temperatura"),
                            null,
                            null,
                            rs.getBigDecimal("cantidadComprada"),
                            null
                    ));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al obtener precompra detalle: " + e.getMessage());
        }
        return detalles;
    }

    public boolean guardarListaDetallesPrecargados(String ingreso, List<DetalleProducto> detalles) {
        if (detalles.isEmpty()) {
            return true;
        }

        String sql = "INSERT INTO " + Tablas.PRECARGAR_DETALLE.getNombre()
                + "(ingreso, producto, descripcion, cantidadComprada, imei, lote, fechaVencimiento, temperatura, color, talla) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (PreparedStatement ps = getConnection().prepareStatement(sql)) {
            for (DetalleProducto detalle : detalles) {
                ps.setString(1, ingreso);
                ps.setString(2, detalle.getProducto());
                ps.setString(3, detalle.getDescripcion());
                ps.setBigDecimal(4, detalle.getCantidad());
                ps.setString(5, detalle.getImei());
                ps.setString(6, detalle.getLote());
                ps.setDate(7, detalle.getFechaVencimiento() != null ? Date.valueOf(detalle.getFechaVencimiento()) : null);
                ps.setString(8, detalle.getTemperatura());
                ps.setString(9, detalle.getColor());
                ps.setString(10, detalle.getTalla());
                ps.addBatch();
            }
            ps.executeBatch();
            return true;
        } catch (SQLException e) {
            System.err.println("Error al guardar lista precarga detalle: " + e.getMessage());
            return false;
        }
    }

    public void guardarDetalle(Connection conn, DetalleProducto detalle, String usuario, String numeroDocumento) throws SQLException {

        String sql = "INSERT INTO " + Tablas.DETALLE_PRODUCTO.getNombre() + "(Id, producto, descripcion, imei, lote, color, talla, fechaVencimiento, temperatura, "
                + "estado, numIngreso, bodega, usuario, fecha, cantidadComprada, cantidadDisponible) VALUES(?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, detalle.getConsecutivo());
            ps.setString(2, detalle.getProducto());
            ps.setString(3, detalle.getDescripcion());
            ps.setString(4, detalle.getImei());
            ps.setString(5, detalle.getLote());
            ps.setString(6, detalle.getColor());
            ps.setString(7, detalle.getTalla());
            ps.setDate(8, detalle.getFechaVencimiento() != null ? Date.valueOf(detalle.getFechaVencimiento()) : null);
            ps.setString(9, detalle.getTemperatura());
            ps.setString(10, detalle.getEstado());
            ps.setString(11, numeroDocumento);
            ps.setString(12, detalle.getBodega());
            ps.setString(13, usuario);
            ps.setTimestamp(14, Timestamp.valueOf(LocalDateTime.now()));
            ps.setBigDecimal(15, detalle.getCantidad());
            ps.setBigDecimal(16, detalle.getCantidad());
            ps.executeUpdate();
        }
    }

}
