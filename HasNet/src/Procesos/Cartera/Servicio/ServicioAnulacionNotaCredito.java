package Procesos.Cartera.Servicio;

import Dao.Productos.DaoProducto;
import Enums.TipoDocumento;
import Modelo.Inventario.DetalleProducto;
import Modelo.Inventario.MovimientoInventario;
import Modelo.Productos.ModeloProducto;
import Procesos.Inventario.Servicio.ServicioInventario;
import Utilidades.BaseDatos.MySql_connection;
import Utilidades.Constantes;
import Utilidades.Contactos.Bodegas;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

public class ServicioAnulacionNotaCredito {

    private static final Logger LOGGER = Logger.getLogger(ServicioAnulacionNotaCredito.class.getName());
    private static final String PRODUCTO_EFECTIVO = "EFECTIVO";

    private final DaoProducto daoProducto = new DaoProducto();
    private final String usuario;

    public ServicioAnulacionNotaCredito(String usuario) {
        this.usuario = usuario;
    }

    private Connection conexion() {
        return MySql_connection.getInstancia(Constantes.BASE_DATOS_PRINCIPAL).getConnection();
    }

    public String validarAnulacion(String notaCredito) {
        String sql = "SELECT COALESCE(anulada, 0) AS anulada, COALESCE(valor, 0) AS valor, COALESCE(restante, 0) AS restante "
                + "FROM bdNc WHERE Id = ?";
        try (PreparedStatement stmt = conexion().prepareStatement(sql)) {
            stmt.setString(1, notaCredito);
            try (ResultSet rs = stmt.executeQuery()) {
                if (!rs.next()) {
                    return "La nota crédito " + notaCredito + " no existe";
                }
                if (rs.getBoolean("anulada")) {
                    return "La nota crédito ya se encuentra anulada";
                }
                if (rs.getBigDecimal("valor").compareTo(rs.getBigDecimal("restante")) != 0) {
                    return "La nota crédito ya fue utilizada como medio de pago y no se puede anular";
                }
                return null;
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error al validar la nota crédito " + notaCredito, e);
            return "Error al consultar la nota crédito: " + e.getMessage();
        }
    }

    public String anular(String notaCredito) {
        String bloqueo = validarAnulacion(notaCredito);
        if (bloqueo != null) {
            return bloqueo;
        }

        String idBodega = Bodegas.predeterminada();
        List<MovimientoInventario> movimientos;
        try {
            movimientos = obtenerMovimientos(notaCredito, idBodega);
            moverInventario(movimientos, TipoDocumento.ANULAR_NOTA_CREDITO, notaCredito, idBodega);
        } catch (SQLException | RuntimeException e) {
            LOGGER.log(Level.SEVERE, "Error al reversar el inventario de la nota crédito " + notaCredito, e);
            return "No se pudo reversar el inventario de la nota crédito: " + e.getMessage();
        }

        if (marcarAnulada(notaCredito)) {
            return null;
        }

        try {
            moverInventario(obtenerMovimientos(notaCredito, idBodega), TipoDocumento.NOTA_CREDITO, notaCredito, idBodega);
        } catch (SQLException | RuntimeException e) {
            LOGGER.log(Level.SEVERE, "Error al restaurar el inventario de la nota crédito " + notaCredito, e);
            return "No se pudo anular la nota crédito y el inventario quedó reversado; revise el inventario de sus productos";
        }
        return "No se pudo anular la nota crédito; puede que ya esté anulada o que se haya utilizado";
    }

    private boolean marcarAnulada(String notaCredito) {
        String sql = "UPDATE bdNc SET anulada = 1, restante = 0 WHERE Id = ? AND COALESCE(anulada, 0) = 0 AND valor = restante";
        try (PreparedStatement stmt = conexion().prepareStatement(sql)) {
            stmt.setString(1, notaCredito);
            return stmt.executeUpdate() == 1;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error al anular la nota crédito " + notaCredito, e);
            return false;
        }
    }

    private void moverInventario(List<MovimientoInventario> movimientos, TipoDocumento tipo, String notaCredito, String idBodega) throws SQLException {
        if (movimientos.isEmpty()) {
            return;
        }
        new ServicioInventario(movimientos, new ArrayList<DetalleProducto>(), tipo, notaCredito, idBodega, usuario, null).procesarMovimiento();
    }

    private List<MovimientoInventario> obtenerMovimientos(String notaCredito, String idBodega) throws SQLException {
        String sql = "SELECT producto, COALESCE(descripcion, '') AS descripcion, ABS(COALESCE(cant2, 0)) AS cantidad, "
                + "COALESCE(idProd, '') AS idProd FROM bdNotasCredito WHERE NC = ? ORDER BY Id";
        List<MovimientoInventario> movimientos = new ArrayList<>();
        String idEfectivo = daoProducto.obtenerDatosProducto(PRODUCTO_EFECTIVO, idBodega).getIdSistema();

        try (PreparedStatement stmt = conexion().prepareStatement(sql)) {
            stmt.setString(1, notaCredito);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    String idProducto = rs.getString("producto");
                    BigDecimal cantidad = rs.getBigDecimal("cantidad");
                    if (idProducto == null || idProducto.trim().isEmpty() || idProducto.equals(idEfectivo)
                            || PRODUCTO_EFECTIVO.equals(rs.getString("descripcion")) || cantidad.signum() == 0) {
                        continue;
                    }
                    ModeloProducto producto = daoProducto.obtenerDatosProducto(idProducto, idBodega);
                    movimientos.add(new MovimientoInventario(producto, cantidad, BigDecimal.ZERO, rs.getString("idProd")));
                }
            }
        }
        return movimientos;
    }
}
