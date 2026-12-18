package Dao.Documentos;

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
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.swing.table.DefaultTableModel;

public class DaoHistorialMovimientos {

    private static final Logger LOGGER = Logger.getLogger(DaoHistorialMovimientos.class.getName());

    public enum Movimiento {
        AJUSTE("TRAS-"),
        ARMADO("CST-"),
        EGRESO("EGR-"),
        ABONO("ABONO-"),
        PAGO("PAGO-"),
        NOTA_CREDITO("NC-"),
        CUADRE("CUADRE-");

        private final String prefijo;

        Movimiento(String prefijo) {
            this.prefijo = prefijo;
        }

        public String getPrefijo() {
            return prefijo;
        }
    }

    private static final String[] COLUMNAS_DETALLE_BD = {
        "Codigo", "descripcion", "lista", "cantidad", "subtotal", "descuento",
        "porcIva", "iva", "impoconsumo", "idProd", "preparacion", "idCosteo",
        "total", "cant2", "idSistema"
    };

    private static final String[] COLUMNAS_DETALLE_ARMADO = {
        "Código", "Insumo", "Cant. por unidad", "Cant. total", "Costo unitario", "Descuento",
        "%", "IVA", "INC", "idProd", "preparacion", "idCosteo",
        "Costo total", "Cant2", "idSistema"
    };

    private static final String[] COLUMNAS_DETALLE_AJUSTE = {
        "Código", "Producto", "Valor/Unit", "Cant", "Subtotal", "Descuento",
        "%", "IVA", "INC", "idProd", "preparacion", "idCosteo",
        "Total", "Cant2", "idSistema"
    };

    private static final String[] COLUMNAS_DETALLE_EGRESO = {
        "Código", "Concepto", "Valor", "Cant", "Subtotal", "Descuento",
        "%", "IVA", "INC", "idProd", "preparacion", "idCosteo",
        "Total", "Cant2", "idSistema"
    };

    private static final String[] COLUMNAS_DETALLE_ABONO = {
        "Documento", "Concepto", "Valor", "Cant", "Subtotal", "Descuento",
        "%", "IVA", "INC", "idProd", "preparacion", "idCosteo",
        "Valor", "Cant2", "idSistema"
    };

    private static final String[] COLUMNAS_DETALLE_NOTA_CREDITO = {
        "Código", "Producto", "Valor/Unit", "Cant", "Subtotal", "Descuento",
        "%", "IVA", "INC", "idProd", "preparacion", "idCosteo",
        "Total", "Cant2", "idSistema"
    };

    private static final String[] COLUMNAS_DETALLE_CUADRE = {
        "Medio", "Medio de pago", "Debe haber", "Cant", "Usted contó", "Diferencia",
        "%", "IVA", "INC", "idProd", "preparacion", "idCosteo",
        "Diferencia", "Cant2", "idSistema"
    };

    private static final String NOTA_CREDITO_ELECTRONICA = "(EXISTS (SELECT 1 FROM bdDocumentosElectronicos de WHERE de.documento = n.Id) "
            + "OR EXISTS (SELECT 1 FROM bdDocumentos f WHERE f.factura = n.factura AND f.tipoComprobante IN ('"
            + Constantes.FACTURACION_ELECTRONICA + "', '" + Constantes.FACTURACION_ELECTRONICA_POS + "')))";

    private static final String DEBE_EFECTIVO = "CAST(COALESCE(c.efectivoSistema, 0) AS DECIMAL(20,2)) + COALESCE(c.propinas, 0) - COALESCE(c.recogida, 0)";

    private final DaoGenerales daoGenerales = new DaoGenerales();

    private Connection conexion() {
        return MySql_connection.getInstancia(Constantes.BASE_DATOS_PRINCIPAL).getConnection();
    }

    public boolean esNotaCreditoElectronica(String documento) {
        String sql = "SELECT 1 FROM bdNc n WHERE n.Id = ? AND " + NOTA_CREDITO_ELECTRONICA;
        try (PreparedStatement stmt = conexion().prepareStatement(sql)) {
            stmt.setString(1, documento);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error al verificar si la nota crédito " + documento + " es electrónica", e);
            return false;
        }
    }

    public List<ModeloTablaDocumentos> obtenerDocumentos(Movimiento movimiento, String fechaInicial, String fechaFinal,
            String terminal, boolean soloAnulados, boolean soloElectronicos) {
        List<String> condiciones = new ArrayList<>();
        List<String> parametros = new ArrayList<>();
        String sql;

        switch (movimiento) {
            case AJUSTE:
                sql = "SELECT t.id AS id, t.fecha AS fecha, '' AS nit, "
                        + "CASE WHEN t.tipo = 'Ajustes Entrada' THEN 'AJUSTE DE ENTRADA' ELSE 'AJUSTE DE SALIDA' END AS nombre, "
                        + "t.usuario AS usuario, COALESCE(t.valor, 0) AS total, t.terminal AS terminal, t.tipo AS tipoDocumento "
                        + "FROM bdTraslados t";
                condiciones.add("t.id LIKE 'TRAS-%'");
                condiciones.add("t.tipo IN ('Ajustes Entrada', 'Ajuste Salida')");
                agregarFiltros(condiciones, parametros, "t", "t.fecha", fechaInicial, fechaFinal, terminal, true, soloAnulados);
                break;
            case ARMADO:
                sql = "SELECT c.Id AS id, c.fecha AS fecha, P.Codigo AS nit, P.Descripcion AS nombre, c.usuario AS usuario, "
                        + "COALESCE(c.total, 0) AS total, '' AS terminal, 'ARMADO' AS tipoDocumento "
                        + "FROM bdCosteo c LEFT JOIN bdProductos P ON P.idSistema = c.producto";
                condiciones.add("c.Id LIKE 'CST-%'");
                agregarFiltros(condiciones, parametros, "c", "c.fecha", fechaInicial, fechaFinal, terminal, false, soloAnulados);
                break;
            default:
                sql = "SELECT e.Id AS id, e.fecha AS fecha, e.nit AS nit, e.razon AS nombre, e.usuario AS usuario, "
                        + "COALESCE(e.total, 0) AS total, e.terminal AS terminal, e.tipo AS tipoDocumento "
                        + "FROM bdEgreso e";
                condiciones.add("e.Id LIKE 'EGR-%'");
                if (soloElectronicos) {
                    condiciones.add("e.tipoComprobante = ?");
                    parametros.add(Constantes.DOCUMENTO_SOPORTE);
                }
                agregarFiltros(condiciones, parametros, "e", "e.fecha", fechaInicial, fechaFinal, terminal, true, soloAnulados);
                break;
            case ABONO:
                sql = "SELECT a.factura AS id, a.fechaFactura AS fecha, t.id AS nit, t.nombre AS nombre, a.usuario AS usuario, "
                        + "COALESCE(a.total, 0) AS total, a.terminal AS terminal, 'ABONO' AS tipoDocumento "
                        + "FROM bdAbonos a LEFT JOIN bdTerceros t ON t.idSistema = a.cliente";
                condiciones.add("a.factura LIKE 'ABONO-%'");
                agregarFiltros(condiciones, parametros, "a", "a.fechaFactura", fechaInicial, fechaFinal, terminal, true, soloAnulados);
                break;
            case PAGO:
                sql = "SELECT i.id AS id, i.fechaFactura AS fecha, t.id AS nit, t.nombre AS nombre, i.usuario AS usuario, "
                        + "COALESCE(i.total, 0) AS total, i.terminal AS terminal, 'PAGO' AS tipoDocumento "
                        + "FROM bdIngreso i LEFT JOIN bdTerceros t ON t.idSistema = i.proveedor";
                condiciones.add("i.id LIKE 'PAGO-%'");
                agregarFiltros(condiciones, parametros, "i", "i.fechaFactura", fechaInicial, fechaFinal, terminal, true, soloAnulados);
                break;
            case CUADRE:
                sql = "SELECT c.id AS id, c.fecha AS fecha, '' AS nit, "
                        + "CASE WHEN COALESCE(c.diferencia, 0) = 0 THEN CONCAT('HORA ', COALESCE(c.hora, ''), ' - SIN DIFERENCIA') "
                        + "ELSE CONCAT('HORA ', COALESCE(c.hora, ''), ' - DIFERENCIA $ ', FORMAT(c.diferencia, 0, 'de_DE')) END AS nombre, "
                        + "c.usuario AS usuario, COALESCE(c.total, 0) AS total, c.terminal AS terminal, 'CUADRE DE CAJA' AS tipoDocumento "
                        + "FROM bdCuadre c";
                condiciones.add("c.id LIKE 'CUADRE-%'");
                if (soloAnulados) {
                    condiciones.add("1 = 0");
                }
                agregarFiltros(condiciones, parametros, "c", "c.fecha", fechaInicial, fechaFinal, terminal, true, false);
                break;
            case NOTA_CREDITO:
                sql = "SELECT n.Id AS id, n.fecha AS fecha, t.id AS nit, t.nombre AS nombre, n.usuario AS usuario, "
                        + "COALESCE(n.valor, 0) AS total, n.terminal AS terminal, "
                        + "CASE WHEN " + NOTA_CREDITO_ELECTRONICA + " THEN '" + Constantes.FACTURACION_ELECTRONICA + "' ELSE 'NOTA CRÉDITO' END AS tipoDocumento "
                        + "FROM bdNc n LEFT JOIN bdTerceros t ON t.idSistema = n.cliente";
                condiciones.add("n.Id LIKE 'NC-%'");
                if (soloElectronicos) {
                    condiciones.add(NOTA_CREDITO_ELECTRONICA);
                }
                agregarFiltros(condiciones, parametros, "n", "n.fecha", fechaInicial, fechaFinal, terminal, true, soloAnulados);
                break;
        }

        String orden = movimiento == Movimiento.CUADRE ? "CAST(SUBSTRING(id, 8) AS UNSIGNED) DESC" : "fecha DESC, id DESC";
        sql += " WHERE " + String.join(" AND ", condiciones) + " ORDER BY " + orden;

        List<ModeloTablaDocumentos> documentos = new ArrayList<>();
        try (PreparedStatement stmt = conexion().prepareStatement(sql)) {
            for (int i = 0; i < parametros.size(); i++) {
                stmt.setString(i + 1, parametros.get(i));
            }
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    ModeloTablaDocumentos documento = new ModeloTablaDocumentos();
                    documento.setFactura(rs.getString("id"));
                    documento.setFechaFactura(rs.getString("fecha"));
                    documento.setIdentificadorCliente(texto(rs.getString("nit")));
                    documento.setNombreCliente(texto(rs.getString("nombre")));
                    documento.setVendedor(texto(rs.getString("usuario")));
                    documento.setTotalGeneral(valor(rs.getBigDecimal("total")));
                    documento.setTerminal(texto(rs.getString("terminal")));
                    documento.setTurno("");
                    documento.setTipoFactura(texto(rs.getString("tipoDocumento")));
                    documentos.add(documento);
                }
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error al obtener el historial de " + movimiento, e);
        }
        return documentos;
    }

    private static void agregarFiltros(List<String> condiciones, List<String> parametros, String alias, String campoFecha, String fechaInicial,
            String fechaFinal, String terminal, boolean tieneTerminal, boolean soloAnulados) {
        if (fechaInicial != null && fechaFinal != null) {
            condiciones.add(campoFecha + " >= ? AND " + campoFecha + " <= ?");
            parametros.add(fechaInicial);
            parametros.add(fechaFinal);
        }
        if (tieneTerminal && terminal != null) {
            condiciones.add(alias + ".terminal = ?");
            parametros.add(terminal);
        }
        if (soloAnulados) {
            condiciones.add("COALESCE(" + alias + ".anulada, 0) = 1");
        }
    }

    public ModeloDatosDocumento obtenerDatosDocumento(Movimiento movimiento, String documento) {
        String sql;
        switch (movimiento) {
            case AJUSTE:
                sql = "SELECT t.id AS id, '' AS cliente, t.usuario AS usuario, t.fecha AS fecha, "
                        + "CASE WHEN t.tipo = 'Ajustes Entrada' THEN 'AJUSTE DE ENTRADA' ELSE 'AJUSTE DE SALIDA' END AS observaciones, "
                        + "COALESCE(t.valor, 0) AS subtotal, 0 AS iva, COALESCE(t.valor, 0) AS total, COALESCE(t.anulada, 0) AS anulada, "
                        + "t.origen AS bodega FROM bdTraslados t WHERE t.id = ?";
                break;
            case ARMADO:
                sql = "SELECT c.Id AS id, '' AS cliente, c.usuario AS usuario, c.fecha AS fecha, "
                        + "CONCAT('ARMADO DE ', COALESCE(c.unidades, 0), ' UNIDAD(ES) DE ', COALESCE(P.Descripcion, '')) AS observaciones, "
                        + "COALESCE(c.total, 0) AS subtotal, 0 AS iva, COALESCE(c.total, 0) AS total, COALESCE(c.anulada, 0) AS anulada, "
                        + "c.bodega AS bodega FROM bdCosteo c LEFT JOIN bdProductos P ON P.idSistema = c.producto WHERE c.Id = ?";
                break;
            default:
                sql = "SELECT e.Id AS id, e.cred1 AS cliente, e.usuario AS usuario, e.fecha AS fecha, "
                        + "COALESCE(NULLIF(TRIM(e.observaciones), ''), e.tipo, '') AS observaciones, COALESCE(e.subtotal, 0) AS subtotal, COALESCE(e.iva, 0) AS iva, "
                        + "COALESCE(e.total, 0) AS total, COALESCE(e.anulada, 0) AS anulada, '' AS bodega, e.egreso AS referencia "
                        + "FROM bdEgreso e WHERE e.Id = ?";
                break;
            case ABONO:
                sql = "SELECT a.factura AS id, a.cliente AS cliente, a.usuario AS usuario, a.fechaFactura AS fecha, "
                        + "CONCAT('ABONO A ', COALESCE((SELECT b.numFactura FROM bdAbono b WHERE b.abono = a.factura LIMIT 1), '')) AS observaciones, "
                        + "COALESCE(a.total, 0) AS subtotal, 0 AS iva, COALESCE(a.total, 0) AS total, COALESCE(a.anulada, 0) AS anulada, "
                        + "'' AS bodega, '' AS referencia FROM bdAbonos a WHERE a.factura = ?";
                break;
            case PAGO:
                sql = "SELECT i.id AS id, i.proveedor AS cliente, i.usuario AS usuario, i.fechaFactura AS fecha, "
                        + "CONCAT('PAGO A ', COALESCE((SELECT b.numFactura FROM bdAbono b WHERE b.abono = i.id LIMIT 1), '')) AS observaciones, "
                        + "COALESCE(i.total, 0) AS subtotal, 0 AS iva, COALESCE(i.total, 0) AS total, COALESCE(i.anulada, 0) AS anulada, "
                        + "'' AS bodega, '' AS referencia FROM bdIngreso i WHERE i.id = ?";
                break;
            case CUADRE:
                sql = "SELECT c.id AS id, '' AS cliente, c.usuario AS usuario, c.fecha AS fecha, "
                        + "CONCAT('CUADRE DE CAJA DEL ', c.fecha, ' A LAS ', COALESCE(c.hora, '')) AS observaciones, "
                        + "COALESCE(c.total, 0) AS subtotal, 0 AS iva, COALESCE(c.total, 0) AS total, 0 AS anulada, "
                        + "'' AS bodega, '' AS referencia FROM bdCuadre c WHERE c.id = ?";
                break;
            case NOTA_CREDITO:
                sql = "SELECT n.Id AS id, n.cliente AS cliente, n.usuario AS usuario, n.fecha AS fecha, "
                        + "COALESCE(n.observaciones, '') AS observaciones, "
                        + "COALESCE((SELECT -SUM(d.subtotal) FROM bdNotasCredito d WHERE d.NC = n.Id), 0) AS subtotal, "
                        + "COALESCE((SELECT -SUM(d.iva) FROM bdNotasCredito d WHERE d.NC = n.Id), 0) AS iva, "
                        + "COALESCE(n.valor, 0) AS total, COALESCE(n.anulada, 0) AS anulada, n.bodega AS bodega, "
                        + "n.factura AS referencia FROM bdNc n WHERE n.Id = ?";
                break;
        }

        try (PreparedStatement stmt = conexion().prepareStatement(sql)) {
            stmt.setString(1, documento);
            try (ResultSet rs = stmt.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                ModeloDatosDocumento datos = new ModeloDatosDocumento();
                datos.setIdentificadorFactura(rs.getString("id"));
                datos.setIdentificadorCliente(texto(rs.getString("cliente")));
                datos.setVendedor(texto(rs.getString("usuario")));
                datos.setFechaFactura(Fechas.formatearFecha1(rs.getString("fecha")));
                datos.setFechaVencimiento(Fechas.formatearFecha1(rs.getString("fecha")));
                datos.setObservaciones(texto(rs.getString("observaciones")));
                datos.setResolucion("");
                datos.setSubtotalGeneral(valor(rs.getBigDecimal("subtotal")));
                datos.setDescuentoGeneral(BigDecimal.ZERO);
                datos.setIvaGeneral(valor(rs.getBigDecimal("iva")));
                datos.setImpoconsumoGeneral(BigDecimal.ZERO);
                datos.setTotalGeneral(valor(rs.getBigDecimal("total")));
                datos.setEsAnulado(rs.getBoolean("anulada"));
                datos.setBodega(texto(rs.getString("bodega")));
                datos.setEstadoGeneral("");
                datos.setEstado2(movimiento == Movimiento.EGRESO || movimiento == Movimiento.NOTA_CREDITO ? texto(rs.getString("referencia")) : "");
                return datos;
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error al obtener el documento " + documento, e);
            return null;
        }
    }

    public DefaultTableModel obtenerDetallesEnTabla(Movimiento movimiento, String documento) {
        String id = documento.replace("'", "''");
        String sql;
        switch (movimiento) {
            case AJUSTE:
                sql = "SELECT P.Codigo AS Codigo, COALESCE(NULLIF(d.descripcion, ''), P.Descripcion) AS descripcion, "
                        + "COALESCE(d.lista, 0) AS lista, COALESCE(d.cantidad, 0) AS cantidad, COALESCE(d.subtotal, 0) AS subtotal, "
                        + "0 AS descuento, COALESCE(d.porcIva, 0) AS porcIva, COALESCE(d.iva, 0) AS iva, "
                        + "COALESCE(d.impoconsumo, 0) AS impoconsumo, '' AS idProd, '' AS preparacion, '' AS idCosteo, "
                        + "COALESCE(d.total, 0) AS total, COALESCE(d.cantidad2, 0) AS cant2, P.idSistema AS idSistema "
                        + "FROM bdTrasladosDetalle d INNER JOIN bdProductos P ON d.producto = P.idSistema "
                        + "WHERE d.traslado = '" + id + "'";
                break;
            case ARMADO:
                sql = "SELECT P.Codigo AS Codigo, P.Descripcion AS descripcion, "
                        + "COALESCE(d.cantidad, 0) AS lista, COALESCE(d.total, 0) AS cantidad, "
                        + "d.costoTotal / NULLIF(d.total, 0) AS subtotal, 0 AS descuento, 0 AS porcIva, 0 AS iva, 0 AS impoconsumo, "
                        + "'' AS idProd, '' AS preparacion, '' AS idCosteo, d.costoTotal AS total, "
                        + "COALESCE(d.total, 0) AS cant2, P.idSistema AS idSistema "
                        + "FROM bdCosteoProd d INNER JOIN bdProductos P ON d.producto = P.idSistema "
                        + "WHERE d.documento = '" + id + "'";
                break;
            default:
                sql = "SELECT COALESCE(NULLIF(ce.codigoUsuario, ''), d.codigo) AS Codigo, "
                        + "COALESCE(NULLIF(ce.concepto, ''), d.descripcion) AS descripcion, COALESCE(d.valor, 0) AS lista, 1 AS cantidad, "
                        + "COALESCE(d.valor, 0) AS subtotal, 0 AS descuento, 0 AS porcIva, COALESCE(d.iva, 0) AS iva, "
                        + "0 AS impoconsumo, '' AS idProd, '' AS preparacion, '' AS idCosteo, COALESCE(d.subtotal, 0) AS total, "
                        + "1 AS cant2, d.codigo AS idSistema "
                        + "FROM bdEgresoCods d LEFT JOIN codsEgresos ce ON ce.codigo = d.codigo "
                        + "WHERE d.egreso IN ('" + id + "', "
                        + "(SELECT e.egreso FROM bdEgreso e WHERE e.Id = '" + id + "' LIMIT 1))";
                break;
            case ABONO:
                sql = "SELECT c.factura2 AS Codigo, 'ABONO A FACTURA' AS descripcion, COALESCE(c.valor, 0) AS lista, 1 AS cantidad, "
                        + "COALESCE(c.valor, 0) AS subtotal, 0 AS descuento, 0 AS porcIva, 0 AS iva, 0 AS impoconsumo, "
                        + "'' AS idProd, '' AS preparacion, '' AS idCosteo, COALESCE(c.valor, 0) AS total, 1 AS cant2, "
                        + "c.factura2 AS idSistema FROM bdCxc c WHERE c.recibo = '" + id + "' AND c.tipo = 'ABONO' ORDER BY c.Id";
                break;
            case PAGO:
                sql = "SELECT p.ingreso AS Codigo, 'PAGO A COMPRA' AS descripcion, COALESCE(p.valor, 0) AS lista, 1 AS cantidad, "
                        + "COALESCE(p.valor, 0) AS subtotal, 0 AS descuento, 0 AS porcIva, 0 AS iva, 0 AS impoconsumo, "
                        + "'' AS idProd, '' AS preparacion, '' AS idCosteo, COALESCE(p.valor, 0) AS total, 1 AS cant2, "
                        + "p.ingreso AS idSistema FROM bdCxp p WHERE p.recibo = '" + id + "' AND p.tipo = 'PAGO' ORDER BY p.Id";
                break;
            case NOTA_CREDITO:
                sql = "SELECT COALESCE(P.Codigo, d.producto) AS Codigo, d.descripcion AS descripcion, ABS(COALESCE(d.lista, 0)) AS lista, "
                        + "ABS(COALESCE(d.cant2, 0)) AS cantidad, ABS(COALESCE(d.subtotal, 0)) AS subtotal, "
                        + "ABS(COALESCE(d.descuento, 0)) AS descuento, COALESCE(d.porcIva, 0) AS porcIva, ABS(COALESCE(d.iva, 0)) AS iva, "
                        + "ABS(COALESCE(d.impoconsumo, 0)) AS impoconsumo, '' AS idProd, '' AS preparacion, '' AS idCosteo, "
                        + "ABS(COALESCE(d.total, 0)) AS total, ABS(COALESCE(d.cant2, 0)) AS cant2, d.producto AS idSistema "
                        + "FROM bdNotasCredito d LEFT JOIN bdProductos P ON P.idSistema = d.producto "
                        + "WHERE d.NC = '" + id + "' ORDER BY d.Id";
                break;
        }

        if (movimiento == Movimiento.CUADRE) {
            sql = "SELECT * FROM (" + "SELECT 'EFECTIVO' AS Codigo, 'EFECTIVO' AS descripcion, " + DEBE_EFECTIVO + " AS lista, 1 AS cantidad, "
                        + "COALESCE(c.efectivo, 0) AS subtotal, COALESCE(c.efectivo, 0) - (" + DEBE_EFECTIVO + ") AS descuento, 0 AS porcIva, 0 AS iva, 0 AS impoconsumo, "
                        + "'' AS idProd, '' AS preparacion, '' AS idCosteo, COALESCE(c.efectivo, 0) - (" + DEBE_EFECTIVO + ") AS total, 1 AS cant2, 'EFECTIVO' AS idSistema, 1 AS orden "
                        + "FROM bdCuadre c WHERE c.id = '" + id + "'"
                        + " UNION ALL " + "SELECT 'CHEQUE' AS Codigo, 'CHEQUE' AS descripcion, CAST(COALESCE(c.chequeSistema, 0) AS DECIMAL(20,2)) AS lista, 1 AS cantidad, "
                        + "COALESCE(c.cheque, 0) AS subtotal, COALESCE(c.cheque, 0) - (CAST(COALESCE(c.chequeSistema, 0) AS DECIMAL(20,2))) AS descuento, 0 AS porcIva, 0 AS iva, 0 AS impoconsumo, "
                        + "'' AS idProd, '' AS preparacion, '' AS idCosteo, COALESCE(c.cheque, 0) - (CAST(COALESCE(c.chequeSistema, 0) AS DECIMAL(20,2))) AS total, 1 AS cant2, 'CHEQUE' AS idSistema, 2 AS orden "
                        + "FROM bdCuadre c WHERE c.id = '" + id + "'"
                        + " UNION ALL " + "SELECT 'TARJETA' AS Codigo, 'TARJETA' AS descripcion, CAST(COALESCE(c.tarjetaSistema, 0) AS DECIMAL(20,2)) AS lista, 1 AS cantidad, "
                        + "COALESCE(c.tarjeta, 0) AS subtotal, COALESCE(c.tarjeta, 0) - (CAST(COALESCE(c.tarjetaSistema, 0) AS DECIMAL(20,2))) AS descuento, 0 AS porcIva, 0 AS iva, 0 AS impoconsumo, "
                        + "'' AS idProd, '' AS preparacion, '' AS idCosteo, COALESCE(c.tarjeta, 0) - (CAST(COALESCE(c.tarjetaSistema, 0) AS DECIMAL(20,2))) AS total, 1 AS cant2, 'TARJETA' AS idSistema, 3 AS orden "
                        + "FROM bdCuadre c WHERE c.id = '" + id + "'"
                        + " UNION ALL " + "SELECT 'NC' AS Codigo, 'NOTA CRÉDITO' AS descripcion, CAST(COALESCE(c.ncSistema, 0) AS DECIMAL(20,2)) AS lista, 1 AS cantidad, "
                        + "COALESCE(c.nc, 0) AS subtotal, COALESCE(c.nc, 0) - (CAST(COALESCE(c.ncSistema, 0) AS DECIMAL(20,2))) AS descuento, 0 AS porcIva, 0 AS iva, 0 AS impoconsumo, "
                        + "'' AS idProd, '' AS preparacion, '' AS idCosteo, COALESCE(c.nc, 0) - (CAST(COALESCE(c.ncSistema, 0) AS DECIMAL(20,2))) AS total, 1 AS cant2, 'NC' AS idSistema, 4 AS orden "
                        + "FROM bdCuadre c WHERE c.id = '" + id + "'"
                        + ") medios ORDER BY orden";
        }

        Object[][] datos = daoGenerales.obtenerDatosTabla(COLUMNAS_DETALLE_BD, sql);
        return new DefaultTableModel(datos, obtenerTitulosDetalle(movimiento)) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    private static String[] obtenerTitulosDetalle(Movimiento movimiento) {
        switch (movimiento) {
            case AJUSTE:
                return COLUMNAS_DETALLE_AJUSTE;
            case ARMADO:
                return COLUMNAS_DETALLE_ARMADO;
            case ABONO:
            case PAGO:
                return COLUMNAS_DETALLE_ABONO;
            case NOTA_CREDITO:
                return COLUMNAS_DETALLE_NOTA_CREDITO;
            case CUADRE:
                return COLUMNAS_DETALLE_CUADRE;
            default:
                return COLUMNAS_DETALLE_EGRESO;
        }
    }

    private static BigDecimal valor(BigDecimal numero) {
        return numero == null ? BigDecimal.ZERO : numero;
    }

    private static String texto(String valor) {
        return valor == null ? "" : valor;
    }
}
