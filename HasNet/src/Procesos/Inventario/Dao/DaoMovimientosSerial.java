package Procesos.Inventario.Dao;

import Enums.HistoricoPonderados;
import Enums.Tablas;
import Enums.TipoDocumento;
import Estrategia.AbstractDao;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

public class DaoMovimientosSerial extends AbstractDao {

    public enum Movimiento {
        INVENTARIO_INICIAL, COMPRAS, AJUSTES_ENTRADA, ANULADAS, NOTAS_CREDITO,
        VENTAS, AJUSTES_SALIDA,
        PLAN_SEPARE, CONGELADAS, PEDIDOS
    }

    private static final Logger LOGGER = Logger.getLogger(DaoMovimientosSerial.class.getName());
    private static final String TIPO_INVENTARIO_INICIAL = "INVENTARIO INICIAL";
    private static final String AJUSTE_ENTRADA = "Ajustes Entrada";
    private static final String AJUSTE_SALIDA = "Ajuste Salida";

    private static final String DETALLES_DEL_SERIAL = "(SELECT Id FROM " + Tablas.DETALLE_PRODUCTO.getNombre() + " WHERE imei = ?)";
    private static final String COLUMNAS_DOCUMENTO = "d.factura, t.id, t.nombre, DATE_FORMAT(d.fechaFactura, '%d/%m/%Y'), "
            + "d.subtotalGeneral, d.descuentoGeneral, d.ivaGeneral, d.totalGeneral, d.usuario, d.notaAnulacion";

    public Map<Movimiento, List<Object[]>> consultar(String serial) {
        Map<Movimiento, List<Object[]>> movimientos = new EnumMap<>(Movimiento.class);
        String valor = serial == null ? "" : serial.trim();

        movimientos.put(Movimiento.INVENTARIO_INICIAL, consultar(sqlInventarioInicial(), valor));
        movimientos.put(Movimiento.COMPRAS, consultar(sqlCompras(), valor));
        movimientos.put(Movimiento.AJUSTES_ENTRADA, consultar(sqlAjustes(AJUSTE_ENTRADA, true), valor, valor, valor, valor));
        movimientos.put(Movimiento.ANULADAS, consultar(sqlDocumentos(Arrays.asList(TipoDocumento.FACTURACION, TipoDocumento.NOTA_DEBITO), 1), valor, valor, valor));
        movimientos.put(Movimiento.NOTAS_CREDITO, consultar(sqlNotasCredito(), valor, valor));
        movimientos.put(Movimiento.VENTAS, consultar(sqlDocumentos(Arrays.asList(TipoDocumento.FACTURACION, TipoDocumento.NOTA_DEBITO), 0), valor, valor, valor));
        movimientos.put(Movimiento.AJUSTES_SALIDA, consultar(sqlAjustes(AJUSTE_SALIDA, false), valor, valor, valor));
        movimientos.put(Movimiento.PLAN_SEPARE, consultar(sqlDocumentos(Arrays.asList(TipoDocumento.PLAN_SEPARE), null), valor, valor, valor));
        movimientos.put(Movimiento.CONGELADAS, consultar(sqlDocumentos(Arrays.asList(TipoDocumento.MESA), null), valor, valor, valor));
        movimientos.put(Movimiento.PEDIDOS, consultar(sqlDocumentos(Arrays.asList(TipoDocumento.PEDIDO), null), valor, valor, valor));
        return movimientos;
    }

    static String sqlInventarioInicial() {
        return "SELECT 'INVENTARIO INICIAL', '', p.Descripcion, DATE_FORMAT(dp.fecha, '%d/%m/%Y'), 0, 0, 0, 0, dp.usuario, '' "
                + "FROM " + Tablas.DETALLE_PRODUCTO.getNombre() + " dp "
                + "LEFT JOIN " + Tablas.PRODUCTOS.getNombre() + " p ON p.idSistema = dp.producto "
                + "WHERE dp.imei = ? AND dp.numIngreso = '" + HistoricoPonderados.INVENTARIO_INICIAL.getNombre() + "' "
                + "ORDER BY dp.fecha";
    }

    static String sqlCompras() {
        return "SELECT i.id, t.id, t.nombre, DATE_FORMAT(i.fechaFactura, '%d/%m/%Y'), i.subtotal, i.descuentos, i.iva, i.total, i.usuario, "
                + "IF(i.anulada, 'ANULADA', '') "
                + "FROM " + Tablas.INGRESO.getNombre() + " i "
                + "LEFT JOIN bdTerceros t ON t.idSistema = i.proveedor "
                + "WHERE i.id LIKE 'ING-%' AND COALESCE(i.tipo, '') <> '" + TIPO_INVENTARIO_INICIAL + "' "
                + "AND i.id IN (SELECT numIngreso FROM " + Tablas.DETALLE_PRODUCTO.getNombre() + " WHERE imei = ?) "
                + "ORDER BY i.fechaFactura, i.hora";
    }

    static String sqlAjustes(String tipo, boolean incluirOrigen) {
        return "SELECT tr.Id, tr.origen, tr.tipo, DATE_FORMAT(tr.fecha, '%d/%m/%Y'), tr.valor, 0, 0, tr.valor, tr.usuario, "
                + "IF(tr.anulada, 'ANULADO', '') "
                + "FROM " + Tablas.TRASLADOS.getNombre() + " tr "
                + "WHERE tr.tipo = '" + tipo + "' AND (tr.Id IN (SELECT td.traslado FROM " + Tablas.TRASLADOS_DETALLE.getNombre() + " td "
                + "WHERE td.idProd IN " + DETALLES_DEL_SERIAL + " OR td.detalle = ? OR td.detalle LIKE CONCAT('%SERIAL: ', ?, ',%'))"
                + (incluirOrigen ? " OR tr.Id IN (SELECT numIngreso FROM " + Tablas.DETALLE_PRODUCTO.getNombre() + " WHERE imei = ?)" : "")
                + ") ORDER BY tr.fecha, tr.hora";
    }

    static String sqlDocumentos(List<TipoDocumento> tipos, Integer anulada) {
        List<String> literales = new ArrayList<>();
        for (TipoDocumento tipo : tipos) {
            literales.add("'" + tipo.getValor() + "'");
        }
        return "SELECT " + COLUMNAS_DOCUMENTO + " FROM bdDocumentos d "
                + "LEFT JOIN bdTerceros t ON t.idSistema = d.cliente "
                + "WHERE d.tipoDocumento IN (" + String.join(", ", literales) + ")"
                + (anulada == null ? "" : " AND d.anulada = " + anulada)
                + " AND d.idDocumento IN (SELECT dd.idDocumento FROM bdDocumentosDetalle dd WHERE dd.idProd IN " + DETALLES_DEL_SERIAL
                + " OR ((dd.idProd IS NULL OR dd.idProd = '' OR dd.idProd = '0') AND (dd.detalle = ? OR dd.detalle LIKE CONCAT(?, '-%'))))"
                + " ORDER BY d.fechaFactura, d.horaFactura";
    }

    static String sqlNotasCredito() {
        return "SELECT c.Id, t.id, t.nombre, DATE_FORMAT(c.fecha, '%d/%m/%Y'), c.valor, 0, 0, c.valor, c.usuario, IF(c.anulada, 'ANULADA', '') "
                + "FROM bdNc c LEFT JOIN bdTerceros t ON t.idSistema = c.cliente "
                + "WHERE c.Id IN (SELECT n.NC FROM bdNotasCredito n WHERE n.idProd IN " + DETALLES_DEL_SERIAL + " OR n.imei = ?) "
                + "ORDER BY c.fecha";
    }

    private List<Object[]> consultar(String sql, String... parametros) {
        List<Object[]> filas = new ArrayList<>();
        try (PreparedStatement ps = getConnection().prepareStatement(sql)) {
            for (int i = 0; i < parametros.length; i++) {
                ps.setString(i + 1, parametros[i]);
            }
            try (ResultSet rs = ps.executeQuery()) {
                int columnas = rs.getMetaData().getColumnCount();
                while (rs.next()) {
                    Object[] fila = new Object[columnas];
                    for (int c = 0; c < columnas; c++) {
                        fila[c] = rs.getObject(c + 1);
                    }
                    filas.add(fila);
                }
            }
        } catch (SQLException ex) {
            LOGGER.log(Level.SEVERE, "Error consultando movimientos del serial", ex);
        }
        return filas;
    }
}
