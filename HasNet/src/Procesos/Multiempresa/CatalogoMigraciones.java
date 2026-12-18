package Procesos.Multiempresa;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public final class CatalogoMigraciones {

    private static final List<Migracion> MIGRACIONES = Collections.unmodifiableList(Arrays.<Migracion>asList(
            new Migracion("2026.11.19-permiso-reporte-cumpleanos",
                    "ALTER TABLE bdUsuario ADD COLUMN IF NOT EXISTS reporteCumpleanos TINYINT(1) NOT NULL DEFAULT 0",
                    "UPDATE bdUsuario SET reporteCumpleanos = 1 WHERE reporteClientes = 1 OR reporteEmpleados = 1"),
            new Migracion("2026.11.19-permiso-domicilios",
                    "ALTER TABLE bdUsuario ADD COLUMN IF NOT EXISTS domicilios TINYINT(1) NOT NULL DEFAULT 0",
                    "UPDATE bdUsuario SET domicilios = 1"),
            new Migracion("2026.11.22-costo-insumo-armado",
                    "ALTER TABLE bdCosteoProd ADD COLUMN IF NOT EXISTS costoTotal DECIMAL(18,4) NULL DEFAULT NULL"),
            new Migracion("2026.11.22-eliminar-vista-condiscosteo",
                    "DROP VIEW IF EXISTS conDisCosteo"),
            new Migracion("2026.11.22-renombrar-modelocontable-a-tipocomprobante",
                    "ALTER TABLE bdDocumentos CHANGE COLUMN IF EXISTS modeloContable tipoComprobante VARCHAR(50) CHARACTER SET utf8 NULL DEFAULT NULL",
                    "ALTER TABLE bdAbonos CHANGE COLUMN IF EXISTS modeloContable tipoComprobante VARCHAR(50) CHARACTER SET utf8 NULL DEFAULT NULL",
                    "ALTER TABLE bdIngreso CHANGE COLUMN IF EXISTS modeloContable tipoComprobante VARCHAR(50) CHARACTER SET utf8 NULL DEFAULT NULL",
                    "ALTER TABLE bdEgreso CHANGE COLUMN IF EXISTS modeloContable tipoComprobante VARCHAR(50) CHARACTER SET utf8 NULL DEFAULT NULL",
                    "ALTER TABLE bdEgreso ADD COLUMN IF NOT EXISTS cuadre VARCHAR(50) CHARACTER SET utf8 NULL DEFAULT NULL",
                    "UPDATE bdEgreso SET cuadre = tipoComprobante, tipoComprobante = '' WHERE tipoComprobante NOT IN ('', 'Documento Soporte', 'Egreso Normal')"),
            new Migracion("2026.11.23-ampliar-detalle-ajustes",
                    "ALTER TABLE bdTrasladosDetalle MODIFY COLUMN detalle VARCHAR(1000) CHARACTER SET utf8 NULL DEFAULT NULL",
                    "ALTER TABLE bdTrasladosDetalle MODIFY COLUMN observacion VARCHAR(1000) CHARACTER SET utf8 NULL DEFAULT NULL"),
            new Migracion("2026.11.24-codigos-relacionados",
                    "CREATE TABLE IF NOT EXISTS bdCodigosRelacionados ("
                    + "Id INT(11) NOT NULL AUTO_INCREMENT, "
                    + "producto VARCHAR(255) NOT NULL, "
                    + "codigo VARCHAR(255) NOT NULL, "
                    + "usuario VARCHAR(255) NULL DEFAULT NULL, "
                    + "fecha DATETIME NULL DEFAULT NULL, "
                    + "PRIMARY KEY (Id), "
                    + "UNIQUE KEY uk_codigo_relacionado (codigo), "
                    + "KEY idx_codigo_relacionado_producto (producto)"
                    + ") ENGINE=InnoDB DEFAULT CHARSET=utf8"),
            new Migracion("2026.11.25-reporte-compras-detallado-sin-duplicar",
                    "CREATE OR REPLACE VIEW repIngresosDetalleTotales AS "
                    + "SELECT numIngreso, producto, SUM(cantidadComprada) AS totalDetalle "
                    + "FROM bdDetalleProductos WHERE numIngreso LIKE 'ING-%' GROUP BY numIngreso, producto",
                    "CREATE OR REPLACE VIEW repIngresosDetallado AS " + Consultas.REPORTE_COMPRAS_DETALLADO),
            new Migracion("2026.11.26-reporte-compras-detallado-compras-sin-lineas",
                    "CREATE OR REPLACE VIEW repIngresosDetallado AS " + Consultas.REPORTE_COMPRAS_DETALLADO),
            new Migracion("2026.11.26-reporte-compras-detallado-numero-con-prefijo",
                    "CREATE OR REPLACE VIEW repIngresosDetallado AS " + Consultas.REPORTE_COMPRAS_DETALLADO),
            new Migracion("2026.11.29-eliminar-vista-estado-cuotas-creditos",
                    "DROP VIEW IF EXISTS estadoCuotasCreditos"),
            new Migracion("2026.12.01-impoconsumo-egresos",
                    "ALTER TABLE bdEgresoCods ADD COLUMN IF NOT EXISTS tipoImpuesto VARCHAR(20) CHARACTER SET utf8 NOT NULL DEFAULT 'IVA'",
                    "ALTER TABLE bdEgreso ADD COLUMN IF NOT EXISTS impoconsumo DECIMAL(18,0) NOT NULL DEFAULT 0",
                    "CREATE OR REPLACE VIEW egresos AS " + Consultas.EGRESOS),
            new Migracion("2026.12.02-impresion-gastos",
                    "ALTER TABLE bdMaestraImpresiones ADD COLUMN IF NOT EXISTS previsualizarGasto TINYINT(1) NOT NULL DEFAULT 1",
                    "ALTER TABLE bdMaestraImpresiones ADD COLUMN IF NOT EXISTS preguntarCopiasGasto TINYINT(1) NOT NULL DEFAULT 0",
                    "ALTER TABLE bdMaestraImpresiones ADD COLUMN IF NOT EXISTS numeroCopiasGasto INT(11) NOT NULL DEFAULT 0"),
            new Migracion("2026.12.03-cuadre-anuladas-y-separes",
                    "UPDATE bdDocumentos SET cuadreAnulacion = NULL WHERE anulada = 0 AND cuadreAnulacion IS NOT NULL AND cuadreAnulacion <> ''",
                    "UPDATE bdDocumentos SET estadoGeneral = 'PENDIENTE' WHERE tipoDocumento = 'separe' AND estadoGeneral = 'REALIZADO'"),
            new Migracion("2026.12.03-impresion-abonos",
                    "ALTER TABLE bdMaestraImpresiones ADD COLUMN IF NOT EXISTS previsualizarAbono TINYINT(1) NOT NULL DEFAULT 1",
                    "ALTER TABLE bdMaestraImpresiones ADD COLUMN IF NOT EXISTS preguntarCopiasAbono TINYINT(1) NOT NULL DEFAULT 0",
                    "ALTER TABLE bdMaestraImpresiones ADD COLUMN IF NOT EXISTS numeroCopiasAbono INT(11) NOT NULL DEFAULT 0"),
            new Migracion("2026.12.03-bases-sin-denominaciones",
                    "ALTER TABLE bdBaseCuadreCaja DROP COLUMN IF EXISTS `50mil`, DROP COLUMN IF EXISTS `20mil`, DROP COLUMN IF EXISTS `10mil`, "
                    + "DROP COLUMN IF EXISTS `5mil`, DROP COLUMN IF EXISTS `2mil`, DROP COLUMN IF EXISTS `1mil`, DROP COLUMN IF EXISTS `1000pesos`, "
                    + "DROP COLUMN IF EXISTS `500pesos`, DROP COLUMN IF EXISTS `200pesos`, DROP COLUMN IF EXISTS `100pesos`, DROP COLUMN IF EXISTS `50pesos`"),
            new Migracion("2026.12.04-impresion-notas",
                    "ALTER TABLE bdMaestraImpresiones ADD COLUMN IF NOT EXISTS previsualizarNotaDebito TINYINT(1) NOT NULL DEFAULT 1",
                    "ALTER TABLE bdMaestraImpresiones ADD COLUMN IF NOT EXISTS preguntarCopiasNotaDebito TINYINT(1) NOT NULL DEFAULT 0",
                    "ALTER TABLE bdMaestraImpresiones ADD COLUMN IF NOT EXISTS numeroCopiasNotaDebito INT(11) NOT NULL DEFAULT 0",
                    "ALTER TABLE bdMaestraImpresiones ADD COLUMN IF NOT EXISTS previsualizarNotaCredito TINYINT(1) NOT NULL DEFAULT 1",
                    "ALTER TABLE bdMaestraImpresiones ADD COLUMN IF NOT EXISTS preguntarCopiasNotaCredito TINYINT(1) NOT NULL DEFAULT 0",
                    "ALTER TABLE bdMaestraImpresiones ADD COLUMN IF NOT EXISTS numeroCopiasNotaCredito INT(11) NOT NULL DEFAULT 0"),
            new Migracion("2026.12.04-permisos-nota-debito",
                    "UPDATE bdUsuario SET notasDebito = 1 WHERE notasCredito = 1",
                    "UPDATE bdUsuario SET reporteNotasDebito = 1 WHERE reporteNotasCredito = 1"),
            new Migracion("2026.12.07-eliminar-codigo-barras-productos",
                    "ALTER TABLE bdProductos DROP COLUMN IF EXISTS codigoBarras"),
            new Migracion("2026.12.07-codigo-producto-detalle-documentos",
                    "ALTER TABLE bdDocumentosDetalle ADD COLUMN IF NOT EXISTS codigoProducto VARCHAR(255) CHARACTER SET utf8 NULL DEFAULT NULL AFTER producto"),
            new Migracion("2026.12.09-ciudad-empresa-maestra",
                    "ALTER TABLE bdMaestra ADD COLUMN IF NOT EXISTS ciudadEmpresa VARCHAR(100) CHARACTER SET utf8 NULL DEFAULT NULL AFTER telefonoEmpresa"),
            new Migracion("2026.12.09-ciudad-empresa-medellin",
                    "ALTER TABLE bdMaestra MODIFY COLUMN ciudadEmpresa VARCHAR(100) CHARACTER SET utf8 NULL DEFAULT 'MEDELLIN'",
                    "UPDATE bdMaestra SET ciudadEmpresa = 'MEDELLIN' WHERE ciudadEmpresa IS NULL OR TRIM(ciudadEmpresa) = ''"),
            new Migracion("2026.12.09-observaciones-egreso",
                    "ALTER TABLE bdEgreso ADD COLUMN IF NOT EXISTS observaciones VARCHAR(300) CHARACTER SET utf8 NULL DEFAULT NULL AFTER tipo"),
            new Migracion("2026.12.16-medio-pago-transferencia",
                    "ALTER TABLE bdDocumentos ADD COLUMN IF NOT EXISTS transferenciaGeneral DECIMAL(18,3) NULL DEFAULT 0 AFTER targetaGeneral",
                    "ALTER TABLE bdEgreso ADD COLUMN IF NOT EXISTS tarjetaCredito DECIMAL(18,2) NULL DEFAULT 0 AFTER banco",
                    "ALTER TABLE bdEgreso ADD COLUMN IF NOT EXISTS transferencia DECIMAL(18,2) NULL DEFAULT 0 AFTER tarjetaCredito",
                    "ALTER TABLE bdCuadre ADD COLUMN IF NOT EXISTS transferencia DECIMAL(18,2) NULL DEFAULT 0 AFTER tarjeta",
                    "ALTER TABLE bdCuadre ADD COLUMN IF NOT EXISTS transferenciaSistema DECIMAL(18,2) NULL DEFAULT 0 AFTER tarjetaSistema",
                    "ALTER TABLE bdCuadre ADD COLUMN IF NOT EXISTS contTransferencia INT(11) NULL DEFAULT 0 AFTER contTarjeta",
                    "ALTER TABLE bdCuadre ADD COLUMN IF NOT EXISTS gastoEfectivo DECIMAL(18,2) NULL DEFAULT NULL AFTER gasto"),
            new Migracion("2026.12.17-transferencia-abonos-pagos",
                    "ALTER TABLE bdAbonos ADD COLUMN IF NOT EXISTS transferencia DECIMAL(18,3) NULL DEFAULT 0 AFTER targeta",
                    "ALTER TABLE bdIngreso ADD COLUMN IF NOT EXISTS transferencia DECIMAL(18,3) NULL DEFAULT 0 AFTER tarjeta"),
            new Migracion("2026.12.18-cliente-cuantias-menores",
                    "UPDATE bdTerceros SET id = '222222222222', nombre = 'CUANTÍAS MENORES' "
                    + "WHERE id = '1010' AND NOT EXISTS (SELECT 1 FROM (SELECT idSistema FROM bdTerceros WHERE id = '222222222222') existente)",
                    "UPDATE bdTerceros SET completa = 'CUANTÍAS MENORES' WHERE id = '222222222222' AND completa = 'VENTAS DE CONTADO'",
                    "UPDATE bdDocumentos SET cliente = '222222222222' WHERE cliente = '1010'",
                    "UPDATE bdDocumentosDetalle SET tercero = '222222222222' WHERE tercero = '1010'",
                    "UPDATE bdAbonos SET cliente = '222222222222' WHERE cliente = '1010'",
                    "UPDATE bdAbono SET cliente = '222222222222' WHERE cliente = '1010'",
                    "UPDATE bdAbonoGeneral SET tercero = '222222222222' WHERE tercero = '1010'",
                    "UPDATE bdNc SET cliente = '222222222222' WHERE cliente = '1010'",
                    "UPDATE bdIngreso SET proveedor = '222222222222' WHERE proveedor = '1010'",
                    "UPDATE bdEgreso SET nit = '222222222222' WHERE nit = '1010'",
                    "UPDATE bdEgreso SET razon = 'CUANTÍAS MENORES' WHERE razon = 'VENTAS DE CONTADO'"),
            new Migracion("2026.12.18-tabla-documentos-electronicos",
                    "CREATE TABLE IF NOT EXISTS bdDocumentosElectronicos ("
                    + "documento VARCHAR(100) NOT NULL, "
                    + "tipo VARCHAR(40) NOT NULL, "
                    + "prefijo VARCHAR(10) NOT NULL DEFAULT '', "
                    + "numero VARCHAR(50) NOT NULL, "
                    + "cufe VARCHAR(255) NULL, "
                    + "pdf LONGBLOB NULL, "
                    + "fechaRegistro DATETIME NOT NULL, "
                    + "fechaDescarga DATETIME NULL, "
                    + "PRIMARY KEY (documento)"
                    + ") ENGINE=InnoDB DEFAULT CHARSET=utf8")
    ));

    public static final class Consultas {

        public static final String EGRESOS = "SELECT c.egreso AS egreso, e.nit AS nit, e.razon AS razon, e.telefono AS telefono, "
                + "e.direccion AS direccion, e.total AS total, e.subtotal AS subtotal, e.iva AS iva, e.impoconsumo AS impoconsumo, "
                + "e.cred1 AS cred1, e.cred2 AS cred2, e.deb1 AS deb1, e.deb2 AS deb2, e.cheque AS cheque, e.banco AS banco, "
                + "e.tarjetaCredito AS tarjetaCredito, e.transferencia AS transferencia, "
                + "e.efectivo AS efectivo, e.fecha AS fecha, c.codigo AS codigo, c.descripcion AS descripcion, c.valor AS valor, "
                + "ce.concepto AS concepto, c.codigoUsuario AS codigoUsuario, c.subtotal AS sub, c.iva AS ivaa, "
                + "c.tipoImpuesto AS tipoImpuesto, c.factura AS factura, e.egreso AS egreso1, SUBSTR(e.egreso, 5) AS egreso2 "
                + "FROM bdEgreso e LEFT JOIN bdEgresoCods c ON c.egreso = e.Id "
                + "LEFT JOIN codsEgresos ce ON c.codigo = ce.codigo";

        private static final String FACTOR = "IF(d.Id IS NULL OR td.totalDetalle IS NULL OR td.totalDetalle = 0, 1, d.cantidadComprada / td.totalDetalle)";

        public static final String REPORTE_COMPRAS_DETALLADO = "SELECT c.ingreso AS ingreso, "
                + "CAST(REGEXP_REPLACE(SUBSTR(i.id, 5), '[^0-9]', '') AS SIGNED) AS ordenId, "
                + "c.producto AS producto, c.descripcion AS descripcion, "
                + "ROUND(c.cant2 * " + FACTOR + ", 4) AS cantidad, "
                + "c.valor AS valor, "
                + "ROUND(c.subtotal * " + FACTOR + ", 2) AS subtotal, "
                + "ROUND(c.iva * " + FACTOR + ", 2) AS iva, "
                + "ROUND(c.impoconsumo * " + FACTOR + ", 2) AS impoconsumo, "
                + "ROUND(c.total * " + FACTOR + ", 2) AS total, "
                + "i.fechaFactura AS fechaFactura, i.proveedor AS proveedor, t.nombre AS nombre, "
                + "YEAR(i.fechaFactura) AS `Año`, MONTH(i.fechaFactura) AS Mes, "
                + "p.grupo AS Grupo, p.Sub_grupo AS Sub_grupo, i.anulada AS anulada, i.terminal AS terminal, "
                + "i.bodega AS bodega, i.concepto AS concepto, p.ubicacion1 AS ubicacion1, p.referencia AS referencia, p.L1 AS L1, "
                + "ROUND(c.descuento * " + FACTOR + ", 2) AS descuento, "
                + "i.total AS totalIng, i.descuentos AS descuentosIng, i.iva AS ivaIng, i.impoconsumo AS impoconsumoIng, "
                + "i.subtotal AS subtotalIng, i.rtIva AS rtIva, i.rtFuente AS rtFuente, i.porRtFuente AS porRtFuente, "
                + "i.tipo AS tipo, i.hora AS hora, p.Codigo AS CodigoProd, t.id AS IdProveedor, "
                + "d.imei AS imei, d.color AS color, d.talla AS talla "
                + "FROM bdIngreso i "
                + "INNER JOIN bdCompra c ON i.id = c.ingreso "
                + "LEFT JOIN bdProductos p ON c.producto = p.idSistema "
                + "LEFT JOIN bdTerceros t ON i.proveedor = t.idSistema "
                + "LEFT JOIN bdDetalleProductos d ON d.producto = c.producto AND d.numIngreso = c.ingreso "
                + "LEFT JOIN repIngresosDetalleTotales td ON td.producto = c.producto AND td.numIngreso = c.ingreso "
                + "WHERE c.ingreso LIKE 'ING-%' "
                + "UNION ALL "
                + "SELECT i.id AS ingreso, "
                + "CAST(REGEXP_REPLACE(SUBSTR(i.id, 5), '[^0-9]', '') AS SIGNED) AS ordenId, "
                + "NULL AS producto, 'SIN PRODUCTOS REGISTRADOS' AS descripcion, "
                + "0 AS cantidad, 0 AS valor, "
                + "i.subtotal AS subtotal, i.iva AS iva, i.impoconsumo AS impoconsumo, i.total AS total, "
                + "i.fechaFactura AS fechaFactura, i.proveedor AS proveedor, t.nombre AS nombre, "
                + "YEAR(i.fechaFactura) AS `Año`, MONTH(i.fechaFactura) AS Mes, "
                + "NULL AS Grupo, NULL AS Sub_grupo, i.anulada AS anulada, i.terminal AS terminal, "
                + "i.bodega AS bodega, i.concepto AS concepto, NULL AS ubicacion1, NULL AS referencia, NULL AS L1, "
                + "i.descuentos AS descuento, "
                + "i.total AS totalIng, i.descuentos AS descuentosIng, i.iva AS ivaIng, i.impoconsumo AS impoconsumoIng, "
                + "i.subtotal AS subtotalIng, i.rtIva AS rtIva, i.rtFuente AS rtFuente, i.porRtFuente AS porRtFuente, "
                + "i.tipo AS tipo, i.hora AS hora, NULL AS CodigoProd, t.id AS IdProveedor, "
                + "NULL AS imei, NULL AS color, NULL AS talla "
                + "FROM bdIngreso i "
                + "LEFT JOIN bdTerceros t ON i.proveedor = t.idSistema "
                + "WHERE i.id LIKE 'ING-%' AND NOT EXISTS (SELECT 1 FROM bdCompra c WHERE c.ingreso = i.id)";

        private Consultas() {
        }
    }

    private CatalogoMigraciones() {
    }

    public static List<Migracion> todas() {
        return MIGRACIONES;
    }
}
