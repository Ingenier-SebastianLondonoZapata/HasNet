/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package Dao.Egresos;

import Dao.Generales.DaoGenerales;
import Modelo.Egresos.ModeloDetalleEgreso;
import Modelo.Egresos.ModeloEgreso;
import Utilidades.BaseDatos.MySql_connection;
import Utilidades.Constantes;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

/**
 *
 * @author sebastian.londono
 */
public class DaoEgresos {

    DaoGenerales daoGenerales = new DaoGenerales();
    private Connection conexion() {        return MySql_connection.getInstancia(Constantes.BASE_DATOS_PRINCIPAL).getConnection();    }

    public boolean agregarDetalleEgreso(ModeloDetalleEgreso detalleEgreso) {
        String sql = "INSERT INTO bdEgresoCods (egreso, codigo, descripcion, valor, "
                + "subtotal, iva, porcentajeIva, factura, codigoUsuario, tipoImpuesto) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (PreparedStatement stmt = conexion().prepareStatement(sql)) {
            stmt.setString(1, detalleEgreso.getEgreso());
            stmt.setString(2, detalleEgreso.getCodigo());
            stmt.setString(3, detalleEgreso.getDescripcion());
            stmt.setBigDecimal(4, detalleEgreso.getValor());
            stmt.setBigDecimal(5, detalleEgreso.getSubtotal());
            stmt.setBigDecimal(6, detalleEgreso.getIva());
            stmt.setInt(7, detalleEgreso.getPorcentajeIva());
            stmt.setString(8, detalleEgreso.getFactura());
            stmt.setString(9, detalleEgreso.getCodigoUsuario());
            stmt.setString(10, detalleEgreso.getTipoImpuesto());

            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            System.err.println("Error al insertar el detalle del egreso: " + e.getMessage());
            return false;
        }
    }

    public boolean agregarEgreso(ModeloEgreso egreso) {
        String sql = "INSERT INTO bdEgreso (Id, nit, razon, telefono, direccion, cred1, cred2, deb1, deb2, fecha, documento, "
                + "usuario, terminal, estado, tipo, ingresoAsociado, egreso, tipoComprobante, observaciones, "
                + "total, cheque, banco, efectivo, subtotal, iva, impoconsumo, tarjetaCredito, transferencia) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (PreparedStatement stmt = conexion().prepareStatement(sql)) {
            stmt.setString(1, egreso.getId());
            stmt.setString(2, egreso.getNit());
            stmt.setString(3, egreso.getRazon());
            stmt.setString(4, egreso.getTelefono());
            stmt.setString(5, egreso.getDireccion());
            stmt.setString(6, egreso.getCred1());
            stmt.setString(7, egreso.getCred2());
            stmt.setString(8, egreso.getDeb1());
            stmt.setString(9, egreso.getDeb2());
            stmt.setString(10, egreso.getFecha());
            stmt.setString(11, egreso.getDocumento());
            stmt.setString(12, egreso.getUsuario());
            stmt.setString(13, egreso.getTerminal());
            stmt.setString(14, egreso.getEstado());
            stmt.setString(15, egreso.getTipo());
            stmt.setString(16, egreso.getIngresoAsociado());
            stmt.setString(17, egreso.getEgreso());
            stmt.setString(18, egreso.getTipoComprobante());
            stmt.setString(19, vacioANulo(egreso.getObservaciones()));
            stmt.setBigDecimal(20, valor(egreso.getTotal()));
            stmt.setBigDecimal(21, valor(egreso.getCheque()));
            stmt.setBigDecimal(22, valor(egreso.getBanco()));
            stmt.setBigDecimal(23, valor(egreso.getEfectivo()));
            stmt.setBigDecimal(24, valor(egreso.getSubtotal()));
            stmt.setBigDecimal(25, valor(egreso.getIva()));
            stmt.setBigDecimal(26, valor(egreso.getImpoconsumo()));
            stmt.setBigDecimal(27, valor(egreso.getTarjetaCredito()));
            stmt.setBigDecimal(28, valor(egreso.getTransferencia()));

            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            System.err.println("Error al insertar el egreso: " + e.getMessage());
            return false;
        }
    }

    private static BigDecimal valor(BigDecimal numero) {
        return numero == null ? BigDecimal.ZERO : numero;
    }

    private static String vacioANulo(String texto) {
        return texto == null || texto.trim().isEmpty() ? null : texto.trim();
    }
}
