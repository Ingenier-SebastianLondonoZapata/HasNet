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
                    "UPDATE bdEgreso SET cuadre = tipoComprobante, tipoComprobante = '' WHERE tipoComprobante NOT IN ('', 'Documento Soporte', 'Egreso Normal')")
    ));

    private CatalogoMigraciones() {
    }

    public static List<Migracion> todas() {
        return MIGRACIONES;
    }
}
