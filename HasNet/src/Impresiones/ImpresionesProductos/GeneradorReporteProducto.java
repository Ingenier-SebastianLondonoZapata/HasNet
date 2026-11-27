package Impresiones.ImpresionesProductos;

import Dao.Productos.DaoAjusteInventario;
import Enums.Reportes;
import Impresiones.GeneradorReporteBase;
import Utilidades.DatosMaestra;
import clases.Instancias;
import java.util.HashMap;
import java.util.Map;

public class GeneradorReporteProducto extends GeneradorReporteBase {

    public static final String FORMATO_CARTA = "carta";
    public static final String FORMATO_MEDIA_CARTA = "mediaCarta";
    public static final String FORMATO_POS = "pos";

    public GeneradorReporteProducto(Instancias instancias) {
        super(instancias);
    }

    public void verAjusteInventario(String factura) {
        verAjusteInventario(factura, formatoPredeterminado());
    }

    public void verAjusteInventario(String factura, String formato) {
        Map<String, Object> parametros = new HashMap<>();
        parametros.put("factura", factura.replace("TRAS-", ""));
        parametros.put("numFactura", factura);
        parametros.put("info", instancias.getInformacionEmpresa());
        parametros.put("urlImagen", logo());
        parametros.put("informacionLegalHasNet", instancias.getReporte().getInformacionLegalHasNet());
        parametros.put("simbolo", instancias.getSimbolo());
        parametros.put("cadenaDecimales", instancias.getCadenaDecimales());
        parametros.put("mostrarCodigo", DatosMaestra.isImprimirCodigo());
        ejecutar(nombreReporteAjuste(formato), parametros);
    }

    private String nombreReporteAjuste(String formato) {
        if (FORMATO_POS.equals(formato)) {
            return Reportes.AJUSTES_INVENTARIO_POS.getNombre();
        }
        if (FORMATO_MEDIA_CARTA.equals(formato)) {
            return Reportes.AJUSTES_INVENTARIO_MEDIA_CARTA.getNombre();
        }
        return Reportes.AJUSTES_INVENTARIO.getNombre();
    }

    private String formatoPredeterminado() {
        String tipo = DatosMaestra.getTipoImpresionPredeterminado();
        if ("pos".equals(tipo)) {
            return FORMATO_POS;
        }
        if ("facturaCompleta".equals(tipo)) {
            return FORMATO_CARTA;
        }
        return FORMATO_MEDIA_CARTA;
    }

    public void verIngresoDetalle(String factura) {
        if (!new DaoAjusteInventario().tieneDetalleProductos(factura)) {
            return;
        }
        Map<String, String> parametros = new HashMap<>();
        parametros.put("numFactura", factura);
        ejecutar(Reportes.AJUSTES_INVENTARIO_DETALLE.getNombre(), parametros);
    }
}
