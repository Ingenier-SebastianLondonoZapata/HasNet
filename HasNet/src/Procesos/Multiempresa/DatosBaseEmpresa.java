package Procesos.Multiempresa;

import Modelo.Maestra.modeloConfiguracion;
import Utilidades.Constantes;
import Utilidades.Contactos.Bodegas;
import clases.Instancias;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

final class DatosBaseEmpresa {

    private static final Logger LOGGER = Logger.getLogger(DatosBaseEmpresa.class.getName());

    private static final String[][] RESOLUCIONES_BASE = {
        {"FACTURA NORMAL", "Factura Normal"},
        {"COMPRA NORMAL", "Compra Normal"}
    };

    private static final String CARGO_VENDEDOR = "VENDEDOR";
    private static final String CARGO_DOMICILIARIO = "DOMICILIARIO";
    private static final String CARGO_MESERO = "MESERO";
    private static final String CARGO_TECNICO = "TECNICO";
    private static final String CARGO_MECANICO = "MECANICO";
    private static final String CARGO_MEDICO = "MEDICO";
    private static final String CARGO_PELUQUERO = "PELUQUERO";

    private static final String ID_SISTEMA_CLIENTE_CONTADO = "TERC-00000001";
    private static final String NOMBRE_CLIENTE_CONTADO = Constantes.NOMBRE_CLIENTE_POR_DEFECTO;
    private static final String[][] DATOS_CLIENTE_CONTADO = {
        {"tipo", "Nit"},
        {"completa", Constantes.NOMBRE_CLIENTE_POR_DEFECTO},
        {"pNombre", "CUANTÍAS"},
        {"pApellido", "MENORES"},
        {"departamento", "ANTIOQUIA"},
        {"ciudad", "MEDELLIN"},
        {"categoria", "050013"},
        {"email", "abc@gmail.com"},
        {"direccion", "abc # 00 - 00"},
        {"pais", "Colombia"},
        {"zona", "Urbana"}
    };
    private static final String NOMBRE_BODEGA_PRINCIPAL = "BODEGA PRINCIPAL";
    private static final String USUARIO_SISTEMA = "ADMIN";

    private DatosBaseEmpresa() {
    }

    static void asegurar(Connection conexion, String esquema) throws SQLException {
        asegurarResoluciones(conexion, esquema);
        Map<String, Boolean> cargos = cargosPorModulo();
        if (cargos != null) {
            asegurarCargos(conexion, esquema, cargos);
        }
        asegurarClienteContado(conexion, esquema);
        asegurarBodegaPrincipal(conexion, esquema);
    }

    private static void asegurarResoluciones(Connection conexion, String esquema) throws SQLException {
        String tabla = EsquemaEmpresa.tabla(esquema, "bdResoluciones");
        for (String[] resolucion : RESOLUCIONES_BASE) {
            try (PreparedStatement insertar = conexion.prepareStatement("INSERT INTO " + tabla
                    + " (descripcionResolucion, tipoResolucion, disenho, numeroResolucion, prefijo, fechaInicio, fechaFinal, "
                    + "numeracionDel, numeracionHasta, consecutivo, estado) "
                    + "SELECT ?, ?, '', '0000000000000', '', CURDATE(), CURDATE(), 1, 99999999, 1, 1 FROM DUAL "
                    + "WHERE NOT EXISTS (SELECT 1 FROM " + tabla + " WHERE tipoResolucion = ?)")) {
                insertar.setString(1, resolucion[0]);
                insertar.setString(2, resolucion[1]);
                insertar.setString(3, resolucion[1]);
                if (insertar.executeUpdate() > 0) {
                    LOGGER.log(Level.INFO, "Resolución base {0} creada en {1}", new Object[]{resolucion[1], esquema});
                }
            }
        }
    }

    private static Map<String, Boolean> cargosPorModulo() {
        modeloConfiguracion configuracion = Instancias.getInstancias().getConfiguracionCliente();
        if (configuracion == null) {
            return null;
        }
        boolean ordenServicio = configuracion.isOrdenServicio();
        Map<String, Boolean> cargos = new LinkedHashMap<>();
        cargos.put(CARGO_VENDEDOR, true);
        cargos.put(CARGO_DOMICILIARIO, true);
        cargos.put(CARGO_MESERO, configuracion.isRestaurante());
        cargos.put(CARGO_TECNICO, ordenServicio && !configuracion.isServicioAutomotor());
        cargos.put(CARGO_MECANICO, ordenServicio && configuracion.isServicioAutomotor());
        cargos.put(CARGO_MEDICO, configuracion.isMedico());
        cargos.put(CARGO_PELUQUERO, configuracion.isVeterinaria());
        return cargos;
    }

    private static void asegurarCargos(Connection conexion, String esquema, Map<String, Boolean> cargos) throws SQLException {
        String tabla = EsquemaEmpresa.tabla(esquema, "bdCargo");
        Map<String, List<Integer>> existentes = new HashMap<>();
        Map<Integer, String> nombres = new HashMap<>();
        try (PreparedStatement consulta = conexion.prepareStatement("SELECT Id, nombreCargo FROM " + tabla);
                ResultSet rs = consulta.executeQuery()) {
            while (rs.next()) {
                int id = rs.getInt("Id");
                String nombre = rs.getString("nombreCargo");
                existentes.computeIfAbsent(normalizar(nombre), k -> new ArrayList<>()).add(id);
                nombres.put(id, nombre);
            }
        }

        for (Map.Entry<String, Boolean> entrada : cargos.entrySet()) {
            String cargo = entrada.getKey();
            List<Integer> ids = existentes.getOrDefault(normalizar(cargo), new ArrayList<>());

            if (!entrada.getValue()) {
                for (Integer id : ids) {
                    if (tieneEmpleados(conexion, esquema, nombres.get(id))) {
                        LOGGER.log(Level.INFO, "Cargo {0} se conserva en {1}: tiene empleados asignados", new Object[]{nombres.get(id), esquema});
                        continue;
                    }
                    ejecutar(conexion, "DELETE FROM " + tabla + " WHERE Id = ?", id);
                    LOGGER.log(Level.INFO, "Cargo {0} eliminado en {1} por módulo inactivo", new Object[]{nombres.get(id), esquema});
                }
                continue;
            }

            if (ids.isEmpty()) {
                try (PreparedStatement insertar = conexion.prepareStatement("INSERT INTO " + tabla + " (nombreCargo, inmodificable) VALUES (?, 1)")) {
                    insertar.setString(1, cargo);
                    insertar.executeUpdate();
                }
                LOGGER.log(Level.INFO, "Cargo obligatorio {0} creado en {1}", new Object[]{cargo, esquema});
                continue;
            }

            Integer principal = ids.get(0);
            if (!cargo.equals(nombres.get(principal))) {
                try (PreparedStatement renombrar = conexion.prepareStatement("UPDATE " + tabla + " SET nombreCargo = ? WHERE Id = ?")) {
                    renombrar.setString(1, cargo);
                    renombrar.setInt(2, principal);
                    renombrar.executeUpdate();
                }
                try (PreparedStatement empleados = conexion.prepareStatement("UPDATE " + EsquemaEmpresa.tabla(esquema, "bdTerceros")
                        + " SET cargo = ? WHERE cargo = ?")) {
                    empleados.setString(1, cargo);
                    empleados.setString(2, nombres.get(principal));
                    empleados.executeUpdate();
                }
            }
            ejecutar(conexion, "UPDATE " + tabla + " SET inmodificable = 1 WHERE Id = ? AND (inmodificable IS NULL OR inmodificable = 0)", principal);
            for (Integer duplicado : ids.subList(1, ids.size())) {
                ejecutar(conexion, "DELETE FROM " + tabla + " WHERE Id = ?", duplicado);
            }
        }
    }

    private static boolean tieneEmpleados(Connection conexion, String esquema, String cargo) throws SQLException {
        try (PreparedStatement consulta = conexion.prepareStatement("SELECT 1 FROM " + EsquemaEmpresa.tabla(esquema, "bdTerceros")
                + " WHERE cargo = ? LIMIT 1")) {
            consulta.setString(1, cargo);
            try (ResultSet rs = consulta.executeQuery()) {
                return rs.next();
            }
        }
    }

    private static void ejecutar(Connection conexion, String sql, int id) throws SQLException {
        try (PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setInt(1, id);
            sentencia.executeUpdate();
        }
    }

    private static void asegurarClienteContado(Connection conexion, String esquema) throws SQLException {
        String tabla = EsquemaEmpresa.tabla(esquema, "bdTerceros");
        quitarDigitoClienteContado(conexion, tabla);
        try (PreparedStatement insertar = conexion.prepareStatement("INSERT INTO " + tabla
                + " (idSistema, id, nombre, fecha, cupo, activo, terminal, tipoTercero) "
                + "SELECT ?, ?, ?, CURDATE(), 0, 0, 'TERM-1', 'TERCERO' FROM DUAL "
                + "WHERE NOT EXISTS (SELECT 1 FROM " + tabla + " WHERE id = ? OR idSistema = ?)")) {
            insertar.setString(1, ID_SISTEMA_CLIENTE_CONTADO);
            insertar.setString(2, Constantes.CLIENTE_POR_DEFECTO);
            insertar.setString(3, NOMBRE_CLIENTE_CONTADO);
            insertar.setString(4, Constantes.CLIENTE_POR_DEFECTO);
            insertar.setString(5, ID_SISTEMA_CLIENTE_CONTADO);
            if (insertar.executeUpdate() > 0) {
                LOGGER.log(Level.INFO, "Cliente {0} creado en {1}", new Object[]{Constantes.CLIENTE_POR_DEFECTO, esquema});
            }
        }
        completarDatosClienteContado(conexion, tabla);
        asegurarConsecutivoMinimo(conexion, esquema, "TERCERO", 2);
    }

    private static void completarDatosClienteContado(Connection conexion, String tabla) throws SQLException {
        StringBuilder sql = new StringBuilder("UPDATE ").append(tabla).append(" SET ");
        for (int i = 0; i < DATOS_CLIENTE_CONTADO.length; i++) {
            String columna = DATOS_CLIENTE_CONTADO[i][0];
            sql.append(i > 0 ? ", " : "").append(columna).append(" = IF(").append(columna).append(" IS NULL OR TRIM(")
                    .append(columna).append(") = '', ?, ").append(columna).append(")");
        }
        sql.append(" WHERE id = ?");
        try (PreparedStatement completar = conexion.prepareStatement(sql.toString())) {
            for (int i = 0; i < DATOS_CLIENTE_CONTADO.length; i++) {
                completar.setString(i + 1, DATOS_CLIENTE_CONTADO[i][1]);
            }
            completar.setString(DATOS_CLIENTE_CONTADO.length + 1, Constantes.CLIENTE_POR_DEFECTO);
            completar.executeUpdate();
        }
    }

    private static void quitarDigitoClienteContado(Connection conexion, String tabla) throws SQLException {
        try (PreparedStatement consultar = conexion.prepareStatement("SELECT 1 FROM " + tabla + " WHERE id = ?")) {
            consultar.setString(1, Constantes.CLIENTE_POR_DEFECTO);
            try (ResultSet rs = consultar.executeQuery()) {
                if (rs.next()) {
                    return;
                }
            }
        }
        try (PreparedStatement actualizar = conexion.prepareStatement("UPDATE " + tabla
                + " SET id = ? WHERE idSistema = ? AND id LIKE ?")) {
            actualizar.setString(1, Constantes.CLIENTE_POR_DEFECTO);
            actualizar.setString(2, ID_SISTEMA_CLIENTE_CONTADO);
            actualizar.setString(3, Constantes.CLIENTE_POR_DEFECTO + "-%");
            if (actualizar.executeUpdate() > 0) {
                LOGGER.log(Level.INFO, "Cliente {0} sin dígito de verificación en {1}", new Object[]{Constantes.CLIENTE_POR_DEFECTO, tabla});
            }
        }
    }

    private static void asegurarBodegaPrincipal(Connection conexion, String esquema) throws SQLException {
        String tabla = EsquemaEmpresa.tabla(esquema, "bdBodegas");
        try (PreparedStatement insertar = conexion.prepareStatement("INSERT INTO " + tabla
                + " (codigo, contacto, nombre, tipoBodega, estado, usuario) "
                + "SELECT ?, NULL, ?, ?, 1, ? FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM " + tabla + " WHERE codigo = ?)")) {
            insertar.setString(1, Bodegas.PRINCIPAL);
            insertar.setString(2, NOMBRE_BODEGA_PRINCIPAL);
            insertar.setString(3, Bodegas.TIPO_INTERNA);
            insertar.setString(4, USUARIO_SISTEMA);
            insertar.setString(5, Bodegas.PRINCIPAL);
            if (insertar.executeUpdate() > 0) {
                LOGGER.log(Level.INFO, "Bodega {0} creada en {1}", new Object[]{Bodegas.PRINCIPAL, esquema});
            }
        }
        asegurarConsecutivoMinimo(conexion, esquema, "BODEGA", 2);
    }

    private static void asegurarConsecutivoMinimo(Connection conexion, String esquema, String id, int minimo) throws SQLException {
        try (PreparedStatement actualizar = conexion.prepareStatement("UPDATE " + EsquemaEmpresa.tabla(esquema, "bdConsecutivos")
                + " SET numero = ? WHERE Id = ? AND CAST(numero AS UNSIGNED) < ?")) {
            actualizar.setString(1, String.valueOf(minimo));
            actualizar.setString(2, id);
            actualizar.setInt(3, minimo);
            actualizar.executeUpdate();
        }
    }

    private static String normalizar(String texto) {
        if (texto == null) {
            return "";
        }
        String sinTildes = Normalizer.normalize(texto.trim(), Normalizer.Form.NFD).replaceAll("\\p{M}", "");
        return sinTildes.toUpperCase(Locale.ROOT);
    }
}
