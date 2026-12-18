package Utilidades.BaseDatos;

import clases.metodosGenerales;
import Modelo.Maestra.modeloConfiguracion;
import clases.big;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class SQL1 {

    private metodosGenerales metodos = new metodosGenerales();
    private static MySql_connection1 mysql;

    public void obtenerConexion() {
        this.mysql = MySql_connection1.getMySql_connection();
    }

    public MySql_connection1 getMysql() {
        return mysql;
    }

    public String obtenerFecha() {
        String instruccion_sql = "SELECT CURRENT_DATE() AS FECHA; ";
        String[] colName = {"FECHA"};
        boolean[] cadena = {true};
        return GetRegistro(colName, cadena, instruccion_sql)[0].toString();
    }

    private void reiniciarMesDocumentos(String idCliente) {
        try (PreparedStatement actualizacion = mysql.getConnection().prepareStatement(
                "UPDATE bdClientes SET numeroFEMensuales = documentosPorMesFE, mesFEActual = TIMESTAMPDIFF(MONTH, inicioCoberturaFE, CURDATE()) "
                + "WHERE idCliente = ? AND documentosPorMesFE > 0 AND inicioCoberturaFE IS NOT NULL AND CURDATE() >= inicioCoberturaFE "
                + "AND CURDATE() < vigenciaFEMensuales AND TIMESTAMPDIFF(MONTH, inicioCoberturaFE, CURDATE()) > mesFEActual")) {
            actualizacion.setString(1, idCliente);
            actualizacion.executeUpdate();
        } catch (SQLException | NullPointerException e) {
            System.out.println(e);
        }
    }

    public Object[] obtenerNumeroConsecutivo(String idCliente) {
        DescuentosDocumentosElectronicos.reintentarPendientes();
        reiniciarMesDocumentos(idCliente);
        try (PreparedStatement consulta = mysql.getConnection().prepareStatement(
                "SELECT numeroFEDisponibles + IF(vigenciaFEMensuales >= CURDATE(), numeroFEMensuales, 0) FROM bdClientes WHERE idCliente = ?")) {
            consulta.setString(1, idCliente);
            try (ResultSet resultado = consulta.executeQuery()) {
                int disponibles = resultado.next() ? resultado.getInt(1) : 0;
                if (disponibles > 0) {
                    disponibles = Math.max(0, disponibles - DescuentosDocumentosElectronicos.pendientesPorDescontar(idCliente));
                }
                return new Object[]{String.valueOf(disponibles)};
            }
        } catch (SQLException | NullPointerException e) {
            System.out.println(e);
            return new Object[]{"0"};
        }
    }

    public boolean consumirDocumentoElectronico(String idCliente) {
        reiniciarMesDocumentos(idCliente);
        try {
            try (PreparedStatement mensual = mysql.getConnection().prepareStatement(
                    "UPDATE bdClientes SET numeroFEMensuales = numeroFEMensuales - 1 "
                    + "WHERE idCliente = ? AND numeroFEMensuales > 0 AND vigenciaFEMensuales >= CURDATE()")) {
                mensual.setString(1, idCliente);
                if (mensual.executeUpdate() > 0) {
                    return true;
                }
            }
            try (PreparedStatement fijo = mysql.getConnection().prepareStatement(
                    "UPDATE bdClientes SET numeroFEDisponibles = numeroFEDisponibles - 1 WHERE idCliente = ? AND numeroFEDisponibles > 0")) {
                fijo.setString(1, idCliente);
                return fijo.executeUpdate() > 0;
            }
        } catch (SQLException | NullPointerException e) {
            System.out.println(e);
            return false;
        }
    }

    public int obtenerTerminalesPagadas(String idCliente) throws SQLException {
        try (PreparedStatement consulta = mysql.getConnection().prepareStatement("SELECT terminalesPagadas FROM bdClientes WHERE idCliente = ?")) {
            consulta.setString(1, idCliente);
            try (ResultSet resultado = consulta.executeQuery()) {
                if (!resultado.next()) {
                    throw new SQLException("El cliente no está registrado en la base de pagos");
                }
                return resultado.getInt(1);
            }
        } catch (NullPointerException ex) {
            throw new SQLException("No hay conexión con la base de pagos", ex);
        }
    }

    public boolean agregarRegistroFactura(String idCliente, String numeroFactura, String fecha) {
        String instruccion_sql = "insert into bdRegistrosClientes(idCliente, numeroFactura, fecha) values (?,?,?);";
        return Agregar_Registro(new Object[]{idCliente, recortarNumeroFactura(numeroFactura), fecha}, null, instruccion_sql);
    }

    private static final int LARGO_NUMERO_FACTURA_RESPALDO = 30;
    private static volatile Integer largoNumeroFactura;

    private String recortarNumeroFactura(String numeroFactura) {
        String valor = numeroFactura == null ? "" : numeroFactura.trim();
        int largo = largoNumeroFactura();
        return valor.length() > largo ? valor.substring(0, largo) : valor;
    }

    private int largoNumeroFactura() {
        Integer largo = largoNumeroFactura;
        if (largo != null) {
            return largo;
        }
        try (PreparedStatement consulta = mysql.getConnection().prepareStatement(
                "SELECT CHARACTER_MAXIMUM_LENGTH FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() "
                + "AND TABLE_NAME = 'bdRegistrosClientes' AND COLUMN_NAME = 'numeroFactura'")) {
            try (ResultSet resultado = consulta.executeQuery()) {
                if (resultado.next() && resultado.getLong(1) > 0) {
                    largo = (int) Math.min(resultado.getLong(1), Integer.MAX_VALUE);
                    largoNumeroFactura = largo;
                    return largo;
                }
            }
        } catch (SQLException | RuntimeException ex) {
            java.util.logging.Logger.getLogger(SQL1.class.getName()).log(java.util.logging.Level.WARNING,
                    "No se pudo consultar el tamaño de bdRegistrosClientes.numeroFactura", ex);
        }
        return LARGO_NUMERO_FACTURA_RESPALDO;
    }

    public modeloConfiguracion obtenerConfiguracionCliente(String idCliente) {
        modeloConfiguracion modelo = new modeloConfiguracion();
        String instruccion_sql = "select regimen, (SELECT valor FROM bdParametrosGlobales WHERE clave = 'INFORMACION_LEGAL') AS informacionLegal, "
                + "tipoImpresion, nit, nombre, telefono, fechaInicio, diasAntesAlertaBloqueo,"
                + "diasDespuesGabelaBloqueo, numeroFEDisponibles, congeladas, medico, veterinaria, parqueadero, ordenServicio, creditos, separe, pedido, agenda, restaurante, "
                + "recordatorios, laboratorio, servicioAutomotor, oftalmologia, inventarioBodegas, productosSerial, facturacionLote, "
                + "facturaElectronica, pruebasFacturacion from bdClientes where idCliente = '" + idCliente + "' ";
        String[] colName = {"regimen", "informacionLegal", "tipoImpresion", "nit", "nombre", "telefono", "fechaInicio", "diasAntesAlertaBloqueo", "diasDespuesGabelaBloqueo",
            "numeroFEDisponibles", "congeladas", "medico", "veterinaria", "parqueadero", "ordenServicio", "creditos", "separe", "pedido", "agenda", "restaurante",
            "recordatorios", "laboratorio", "servicioAutomotor", "oftalmologia", "inventarioBodegas", "productosSerial", "facturacionLote",
            "facturaElectronica", "pruebasFacturacion"};
        boolean[] cadena = {true, true, true, true, true, true, true, true, true, true, false, false, false, false, false, false, false, false, false, false,
            false, false, false, false, false, false, false, false, false
        };

        modeloConfiguracion configuracion = modelo.llenarConfiguracion(GetRegistro(colName, cadena, instruccion_sql));
        cargarPermisoMultiempresa(configuracion, idCliente);
        return configuracion;
    }

    private void cargarPermisoMultiempresa(modeloConfiguracion configuracion, String idCliente) {
        try (PreparedStatement consulta = mysql.getConnection().prepareStatement(
                "SELECT multiempresa, numeroEmpresas FROM bdClientes WHERE idCliente = ?")) {
            consulta.setString(1, idCliente);
            try (ResultSet resultado = consulta.executeQuery()) {
                if (resultado.next()) {
                    configuracion.setMultiempresa(resultado.getBoolean("multiempresa"));
                    configuracion.setNumeroEmpresas(Math.max(0, resultado.getInt("numeroEmpresas")));
                }
            }
        } catch (SQLException | NullPointerException e) {
            configuracion.setMultiempresa(false);
            configuracion.setNumeroEmpresas(0);
            System.out.println("Permiso de multiempresa no disponible: " + e.getMessage());
        }
    }

    public Object[][] obtenerRegistroPago(String idCliente) {
        String colName[] = {"idPago", "nit", "nombre", "fechaLimite", "diasAntesAlertaBloqueo", "diasDespuesGabelaBloqueo", "bdClientes.idCliente", "fechaPago", "tipoIdentificacion"};
        String origen = " bdPagos INNER JOIN bdClientes ON bdPagos.idCliente = bdClientes.idCliente ";
        return getDatos(colName, origen,
                "SELECT idPago, nit, nombre, fechaLimite, diasAntesAlertaBloqueo, diasDespuesGabelaBloqueo, bdClientes.idCliente, fechaPago, tipoIdentificacion "
                + "FROM bdPagos INNER JOIN bdClientes ON bdPagos.idCliente = bdClientes.idCliente WHERE estado = 'PENDIENTE' "
                + "and bdClientes.idCliente = '" + idCliente + "' ",
                " WHERE estado = 'PENDIENTE' and bdClientes.idCliente = '" + idCliente + "' ");
    }

    private Object[] GetRegistro(String colName[], boolean cadena[], String sql) {
        Object[] data = new Object[colName.length];
        try {
            PreparedStatement pstm = mysql.getConnection().prepareStatement(sql);
            ResultSet res = pstm.executeQuery();
            while (res.next()) {
                for (int j = 0; j <= colName.length - 1; j++) {
                    if (cadena[j]) {
                        data[j] = res.getString(colName[j]);
                    } else {
                        data[j] = res.getBoolean(colName[j]);
                    }
                }
            }
            res.close();
            pstm.close();
        } catch (SQLException e) {
            System.out.println(e);
        }
        return data;
    }

    public Object[][] getDatos(String colName[], String tabla, String sql, String condicion) {
        int registros = 0;
        //obtenemos la cantidad de registros existentes en la tabla
        try {
            PreparedStatement pstm = mysql.getConnection().prepareStatement("SELECT count(*) as total FROM " + tabla + condicion);
            ResultSet res = pstm.executeQuery();
            res.next();
            registros = res.getInt("total");
            res.close();
            pstm.close();
        } catch (SQLException e) {
            System.out.println(e);
        }

        Object[][] data = new String[registros][colName.length];
        String col[] = new String[colName.length];

        //realizamos la consulta sql y llenamos los datos en "Object"
        try {
            PreparedStatement pstm = mysql.getConnection().prepareStatement(sql);
            ResultSet res = pstm.executeQuery();
            int i = 0;
            while (res.next()) {
                for (int j = 0; j <= colName.length - 1; j++) {
                    col[j] = res.getString(colName[j]);
                    data[i][j] = col[j];
                }
                i++;
            }
            res.close();
            pstm.close();
        } catch (SQLException e) {
            System.out.println(e);
        }
        return data;
    }

    private boolean Actualizar_Registro(Object[] datos, Object[] valores, String instruccion_sql) {
        boolean ok = false;
        try {
            int i = 1;
            PreparedStatement pstm = mysql.getConnection().prepareStatement(instruccion_sql);

            if (datos != null) {
                for (i = 1; i < datos.length; i++) {

                    try {
                        pstm.setBoolean(i, (boolean) datos[i]);
                    } catch (Exception e) {
                        try {
                            pstm.setInt(i, (int) datos[i]);
                        } catch (Exception ex) {
                            try {
                                pstm.setString(i, (String) datos[i]);
                            } catch (ArrayIndexOutOfBoundsException ee) {
                            }
                        }
                    }
                }
            }

            if (valores != null) {
                for (Object valor : valores) {
                    try {
                        pstm.setBigDecimal(i++, big.getBigDecimal(valor));
                    } catch (NumberFormatException d) {
                        System.out.println(d + " Error, no es numero");
                    }
                }
            }

            pstm.execute();
            pstm.close();
            ok = true;
        } catch (SQLException e) {
            System.out.println(e);
        }
        return ok;
    }

    public boolean Agregar_Registro(Object[] datos, Object[] valores, String instruccion_sql) {

        boolean ok = false;
        try {
            try (PreparedStatement pstm = mysql.getConnection().prepareStatement(instruccion_sql)) {
                int i = 0;

                for (i = 0; i < datos.length; i++) {

                    if (datos[i] == null) {
                        pstm.setString(i + 1, (String) null);
                    } else {
                        try {
                            pstm.setBoolean(i + 1, (boolean) datos[i]);
                        } catch (ClassCastException e) {
                            try {
                                pstm.setFloat(i + 1, (float) datos[i]);
                            } catch (ClassCastException ex) {
                                try {
                                    pstm.setInt(i + 1, (int) datos[i]);
                                } catch (ClassCastException exe) {
                                    try {
                                        pstm.setString(i + 1, (String) datos[i]);
                                    } catch (ClassCastException exep) {
                                        pstm.setDouble(i + 1, (double) datos[i]);

                                    }
                                }
                            }
                        }
                    }
                }

                i++;

                if (valores != null) {
                    for (Object valor : valores) {

                        try {
                            pstm.setBigDecimal(i++, big.getBigDecimal(valor));
                        } catch (NumberFormatException d) {
                            System.out.println(d + " Error, no es numero");
                        }
                    }
                }
                pstm.execute();
            }

            ok = true;
        } catch (SQLException e) {
            System.out.println(e);
        }
        return ok;
    }
}
