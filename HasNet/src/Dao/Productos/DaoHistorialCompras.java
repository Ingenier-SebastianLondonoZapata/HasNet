package Dao.Productos;

import Dao.Generales.DaoGenerales;
import Modelo.Ventas.ModeloDatosDocumento;
import Modelo.Ventas.ModeloTablaDocumentos;
import Utilidades.BaseDatos.MySql_connection;
import Utilidades.Constantes;
import Utilidades.Fechas;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.table.DefaultTableModel;

public class DaoHistorialCompras {

    public static final String ESTADO_REALIZADO = "REALIZADO";

    private final DaoGenerales daoGenerales = new DaoGenerales();

    private Connection conexion() {
        return MySql_connection.getInstancia(Constantes.BASE_DATOS_PRINCIPAL).getConnection();
    }

    public List<ModeloTablaDocumentos> obtenerDocumentos(String prefijo, String condicion) {
        String sql = "SELECT i.id, i.fechaFactura, i.usuario, i.total, i.terminal, i.tipoComprobante, T.id AS nit, T.nombre AS nombre "
                + "FROM bdIngreso i LEFT JOIN bdTerceros T ON i.proveedor = T.idSistema "
                + "WHERE i.id LIKE ? " + (condicion == null || condicion.trim().isEmpty() ? "" : "AND " + condicion + " ")
                + "ORDER BY i.fechaFactura DESC, i.hora DESC";

        List<ModeloTablaDocumentos> documentos = new ArrayList<>();
        try (PreparedStatement stmt = conexion().prepareStatement(sql)) {
            stmt.setString(1, prefijo + "%");
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    ModeloTablaDocumentos documento = new ModeloTablaDocumentos();
                    documento.setFactura(rs.getString("id"));
                    documento.setFechaFactura(rs.getString("fechaFactura"));
                    documento.setIdentificadorCliente(rs.getString("nit"));
                    documento.setNombreCliente(rs.getString("nombre"));
                    documento.setVendedor(rs.getString("usuario"));
                    documento.setTotalGeneral(valor(rs.getBigDecimal("total")));
                    documento.setTerminal(rs.getString("terminal"));
                    documento.setTurno("");
                    documento.setTipoFactura(rs.getString("tipoComprobante"));
                    documentos.add(documento);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al obtener las compras: " + e.getMessage());
        }

        return documentos;
    }

    public ModeloDatosDocumento obtenerDatosDocumento(String idDocumento) {
        String sql = "SELECT id, proveedor, usuario, fechaFactura, fechaVencimiento, observaciones, subtotal, descuentos, iva, "
                + "impoconsumo, total, anulada, bodega, estado, concepto FROM bdIngreso WHERE id = ?";

        try (PreparedStatement stmt = conexion().prepareStatement(sql)) {
            stmt.setString(1, idDocumento);
            try (ResultSet rs = stmt.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }

                ModeloDatosDocumento datos = new ModeloDatosDocumento();
                datos.setIdentificadorFactura(rs.getString("id"));
                datos.setIdentificadorCliente(rs.getString("proveedor"));
                datos.setVendedor(rs.getString("usuario"));
                datos.setFechaFactura(Fechas.formatearFecha1(rs.getString("fechaFactura")));
                datos.setFechaVencimiento(Fechas.formatearFecha1(rs.getString("fechaVencimiento")));
                datos.setObservaciones(rs.getString("observaciones"));
                datos.setResolucion("");
                datos.setSubtotalGeneral(valor(rs.getBigDecimal("subtotal")));
                datos.setDescuentoGeneral(valor(rs.getBigDecimal("descuentos")));
                datos.setIvaGeneral(valor(rs.getBigDecimal("iva")));
                datos.setImpoconsumoGeneral(valor(rs.getBigDecimal("impoconsumo")));
                datos.setTotalGeneral(valor(rs.getBigDecimal("total")));
                datos.setEsAnulado(rs.getBoolean("anulada"));
                datos.setBodega(rs.getString("bodega"));
                datos.setEstadoGeneral(rs.getString("estado") == null ? "" : rs.getString("estado"));
                datos.setEstado2(rs.getString("concepto"));
                return datos;
            }
        } catch (SQLException e) {
            System.err.println("Error al obtener la compra " + idDocumento + ": " + e.getMessage());
            return null;
        }
    }

    public DefaultTableModel obtenerDetallesEnTabla(String idDocumento) {
        String[] nombreColumnasBD = {
            "Codigo", "descripcion", "lista", "cantidad", "subtotal", "descuento",
            "porcIva", "iva", "impoconsumo", "idProd", "preparacion", "idCosteo",
            "total", "cant2", "idSistema"
        };

        String[] nombreColumnasTabla = {
            "Codigo", "Descripcion", "Valor/Unit", "Cant", "Subtotal", "Descuento",
            "%", "IVA", "INC", "idProd", "preparacion", "idCosteo",
            "Total", "Cant2", "idSistema"
        };

        String sql = "SELECT P.Codigo AS Codigo, c.descripcion AS descripcion, COALESCE(c.valor, 0) AS lista, "
                + "COALESCE(c.cantidad, 0) AS cantidad, COALESCE(c.subtotal, 0) AS subtotal, COALESCE(c.descuento, 0) AS descuento, "
                + "COALESCE(c.porIva, 0) AS porcIva, COALESCE(c.iva, 0) AS iva, COALESCE(c.impoconsumo, 0) AS impoconsumo, "
                + "'' AS idProd, '' AS preparacion, '' AS idCosteo, COALESCE(c.total, 0) AS total, "
                + "COALESCE(c.cant2, 0) AS cant2, P.idSistema AS idSistema "
                + "FROM bdCompra c INNER JOIN bdProductos P ON c.producto = P.idSistema "
                + "WHERE c.ingreso = '" + idDocumento.replace("'", "''") + "' ORDER BY c.Id";

        Object[][] datos = daoGenerales.obtenerDatosTabla(nombreColumnasBD, sql);

        return new DefaultTableModel(datos, nombreColumnasTabla) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    private static BigDecimal valor(BigDecimal numero) {
        return numero == null ? BigDecimal.ZERO : numero;
    }
}
