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
                    "DROP VIEW IF EXISTS estadoCuotasCreditos")
    ));

    public static final class Consultas {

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
