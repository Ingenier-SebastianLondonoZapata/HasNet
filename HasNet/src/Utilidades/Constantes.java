package Utilidades;

import Utilidades.Seguridad.IdentidadInstalacion;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Constantes {

    public static final int MAX_DECIMALES_CANTIDAD = 4;

    public static final String CLIENTE_POR_DEFECTO = "222222222222";

    public static final String NOMBRE_CLIENTE_POR_DEFECTO = "CUANTÍAS MENORES";

    public static final String FACTURACION_NORMAL = "Facturación Normal";
    public static final String FACTURACION_ELECTRONICA = "Facturación Electrónica";
    public static final String FACTURACION_ELECTRONICA_POS = "Facturación Electrónica POS";
    public static final String DOCUMENTO_SOPORTE = "Documento Soporte";

    public static final String EGRESO_NORMAL = "Egreso Normal";
    public static final String COMPRA_NORMAL = "Compra Normal";
    public static final String FACTURA_NORMAL = "Factura Normal";

    public static final String BASE_DATOS_PRINCIPAL = "bdHasNet";

    public static final String TABLA_USUARIOS = tablaPrincipal("bdUsuario");
    public static final String TABLA_TERMINALES = tablaPrincipal("bdTerminales");
    public static final String TABLA_EMPRESAS = tablaPrincipal("bdMultiEmpresa");
    public static final String TABLA_USUARIOS_EMPRESA = tablaPrincipal("bdUsuarioEmpresa");

    public static String tablaPrincipal(String tabla) {
        return "`" + BASE_DATOS_PRINCIPAL + "`.`" + tabla + "`";
    }

    public static final int CANAL_PRUEBAS = 37;
    public static final int CANAL_PRODUCCION = 37;

    public static final int LONGITUD_MAXIMA_DESCRIPCION_PRODUCTOS = 255;
    public static final int LONGITUD_MINIMA_DESCRIPCION_PRODUCTOS = 5;

    public static final int COLUMNA_CODIGO_PRODUCTO = 0;
    public static final int COLUMNA_DESCRIPCION_PRODUCTO = 1;
    public static final int COLUMNA_VALOR_PRODUCTO = 2;
    public static final int COLUMNA_CANTIDAD = 3;
    public static final int COLUMNA_SUBTOTAL = 4;
    public static final int COLUMNA_DESCUENTO_PORCENTAJE = 5;
    public static final int COLUMNA_PORCENTAJE_IVA = 7;
    public static final int COLUMNA_VALOR_IMPOCONSUMO = 8;
    public static final int COLUMNA_TOTAL = 9;
    public static final int COLUMNA_COPAGO = 17;
    public static final int COLUMNA_PAGO_TERCERO = 19;
    public static final int COLUMNA_UTILIDAD_PAGO_TERCERO = 20;
    public static final int COLUMNA_PORCENTAJE_IMPOCONSUMO = 23;
    public static final int COLUMNA_ORDEN = 24;
    public static final int COLUMNA_AVISO = 25;
    public static final int COLUMNA_FECHA_ENTREGA = 26;

    public static final int COLUMNA_ID_SISTEMA = 32;
    public static final int COLUMNA_ID_SISTEMA_NOTA_CREDITO = 0;

    public static final int COLUMNA_VALOR_IVA = 33;
    public static final int COLUMNA_UNIDAD_MEDIDA = 35;

    public static final List<Integer> TARIFAS_IVAS_PERMITIDOS = Arrays.asList(0, 5, 16, 19, 20, 35);
    public static final List<Integer> TARIFAS_IMPOCONSUMO_PERMITIDOS = Arrays.asList(0, 2, 4, 8, 16);

    public static boolean esFacturacionElectronica(String tipoFacturacion) {
        return FACTURACION_ELECTRONICA.equals(tipoFacturacion) || FACTURACION_ELECTRONICA_POS.equals(tipoFacturacion);
    }

    public static boolean esResolucionSinVencimiento(String tipoResolucion) {
        return FACTURA_NORMAL.equals(tipoResolucion) || COMPRA_NORMAL.equals(tipoResolucion);
    }

    public static boolean esDocumentoSoporte(String tipoDocumento) {
        return DOCUMENTO_SOPORTE.equals(tipoDocumento);
    }

    public static String obtenerRegimen(boolean esResponsableIva) {
        String regimenAdquirente = "SIMPLE";
        if (esResponsableIva) {
            regimenAdquirente = "ORDINARIO";
        }

        return regimenAdquirente;
    }

    public static String leerIdentificadorCliente() {
        return IdentidadInstalacion.obtenerIdentificadorCliente();
    }

    public static String obtenerIdTerminal() {
        return IdentidadInstalacion.obtenerIdTerminal();
    }

    public static Map<String, String> obtenerListadoPrefijosDocumento() {
        Map<String, String> prefijos = new HashMap<>();
        prefijos.put("FACTURA", "FACT-");
        prefijos.put("PLAN SEPARE", "SEPARE-");
        prefijos.put("COTIZACIÓN", "COTI-");
        prefijos.put("PEDIDOS", "PEDIDO-");
        prefijos.put("ORDEN DE SERVICIO", "OSERV-");
        prefijos.put("NOTA DÉBITO", "ND-");
        prefijos.put("COMPRA", "ING-");
        prefijos.put("ORDEN DE COMPRA", "ORDENCOMPRA-");
        prefijos.put("AJUSTE DE INVENTARIO", "TRAS-");
        prefijos.put("ARMADO", "CST-");
        prefijos.put("EGRESO", "EGR-");
        prefijos.put("GASTOS", "EGR-");
        prefijos.put("ABONO", "ABONO-");
        prefijos.put("PAGO", "PAGO-");
        prefijos.put("NOTA CRÉDITO", "NC-");
        prefijos.put("CUADRE DE CAJA", "CUADRE-");
        return prefijos;
    }
}
