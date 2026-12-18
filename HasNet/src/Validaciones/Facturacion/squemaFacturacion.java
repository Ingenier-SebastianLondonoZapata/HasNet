package Validaciones.Facturacion;

import Utilidades.DatosMaestra;
import Utilidades.Utilidades;
import Controlador.Alertas.ControladorAlertas;
import Enums.TipoDocumento;
import Modelo.Contactos.ModeloContacto;
import Modelo.Ventas.ModeloValidacionFactura;
import Modelo.Ventas.ResultadoValidacionInventario;
import Utilidades.Constantes;
import clases.Instancias;
import clases.big;
import clases.metodosGenerales;
import Procesos.Inventario.Servicio.ServicioActualizacionPonderado;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.swing.JTable;

public class squemaFacturacion extends javax.swing.JPanel {

    Instancias instancias = Instancias.getInstancias();
    private final ServicioActualizacionPonderado servicioActualizacionPonderado = new ServicioActualizacionPonderado();
    private final String simboloMoneda = instancias.getSimbolo();

    public squemaFacturacion() {
        initComponents();
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 400, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 300, Short.MAX_VALUE)
        );
    }// </editor-fold>//GEN-END:initComponents

    public boolean validaciones_facturacion(ModeloValidacionFactura datos) {
        List<Object> errores = new ArrayList<>();
        List<Object> alertas = new ArrayList<>();
        recolectarValidacionesGenerales(datos, errores, alertas);
        return mostrarResultado(errores, alertas);
    }

    public boolean validacionesCompletas(ModeloValidacionFactura datos, JTable tablaProductos, String tipoComprobante,
            ResultadoValidacionInventario inventario, boolean facturarSinInventario) {
        List<Object> errores = new ArrayList<>();
        List<Object> alertas = new ArrayList<>();
        recolectarValidacionesGenerales(datos, errores, alertas);
        recolectarValidacionesDetalle(tablaProductos, tipoComprobante, datos.getTipoProceso(), inventario, facturarSinInventario,
                datos.isSaltarPasos(), errores, alertas);
        return mostrarResultado(errores, alertas);
    }

    private boolean mostrarResultado(List<Object> errores, List<Object> alertas) {
        if (!errores.isEmpty()) {
            ControladorAlertas.alertaGrandeListado("Se presentaron los siguientes errores...", errores, false);
            return false;
        }

        if (!alertas.isEmpty()) {
            return ControladorAlertas.alertaGrandeListado("Se presentaron las siguientes alertas...", alertas, true);
        }

        return true;
    }

    private void recolectarValidacionesGenerales(ModeloValidacionFactura datos, List<Object> errores, List<Object> alertas) {
        if (datos.isValidarCliente() && !clienteCargado(datos.getDatosCliente())) {
            errores.add(MENSAJE_CLIENTE_NO_CARGADO);
        }

        if (TipoDocumento.MESA.getValor().equals(datos.getTipoProceso()) && "DOMICILIO".equals(datos.getTitulo())) {
            if (datos.getNit().isEmpty() || datos.getNit().equals(USUARIO_POR_DEFECTO)) {
                errores.add("Debe asociar un cliente");
            }
            if (datos.getVendedor().trim().isEmpty()) {
                errores.add("Debe seleccionar el domiciliario");
            }
        }

        if (TipoDocumento.CUENTA_COBRO.getValor().equals(datos.getTipoProceso())) {
            if (datos.getNit().isEmpty() || datos.getNit().equals(USUARIO_POR_DEFECTO)) {
                errores.add("Debe asociar un cliente");
            }

            if (datos.getCantIncremento().isEmpty()) {
                errores.add("Falta la cantidad para el incremento");
            }
        }

        if (!datos.isSaltarPasos() && datos.isCheckCupo() && TipoDocumento.FACTURACION.getValor().equals(datos.getTipoProceso())
                && !datos.getDiasPlazo().equals("0") && !datos.getDiasPlazo().isEmpty()) {
            if (valorMoneda(datos.getCupo()).compareTo(BigDecimal.ZERO) <= 0) {
                alertas.add("No tiene cupo de credito");
            }
        }

        if (TipoDocumento.PLAN_SEPARE.getValor().equals(datos.getTipoProceso())) {
            agregarErroresPlanSepare(errores, datos.getNit(), datos.getDiasPlazo());
        }

        if (datos.isFacturaCredito() && valorMoneda(datos.getInteres()).signum() == 0) {
            alertas.add("Interés del 0%");
        }

        if (datos.isSisteCredito() && datos.getDiasPlazoInt() <= 0) {
            errores.add("Debe ingresar los días de plazo para facturar por Sistecredito");
        }

        if (datos.isFacturaCredito()) {
            String nitCliente = datos.getNit() != null ? datos.getNit().trim() : "";
            if (nitCliente.equals(USUARIO_POR_DEFECTO) || nitCliente.startsWith(USUARIO_POR_DEFECTO + "-")) {
                errores.add("El crédito requiere un cliente diferente a " + Constantes.NOMBRE_CLIENTE_POR_DEFECTO + " (" + Constantes.CLIENTE_POR_DEFECTO + ")");
            }
            boolean sinCuotas = datos.getCuotas().equals("0") || datos.getCuotas().isEmpty();
            if (sinCuotas) {
                errores.add("No ha ingresado el número de cuotas");
            }
            if (datos.getTipoPlazoIndex() == 0) {
                errores.add("No ha seleccionado el tipo de plazo");
            }
            if (datos.getFechaDesenvolso().equals(metodosGenerales.fecha())) {
                errores.add("La fecha del primer pago debe ser posterior a hoy");
            }
            if (!sinCuotas && datos.getTipoPlazoIndex() != 0 && datos.getFilasTablaCuotas() <= 0) {
                errores.add("El valor a financiar debe ser mayor a cero (revise la cuota inicial)");
            }
        }
    }
    private static final String USUARIO_POR_DEFECTO = Constantes.CLIENTE_POR_DEFECTO;
    private static final String MENSAJE_CLIENTE_NO_CARGADO = "No ha cargado ningún cliente";

    private BigDecimal valorMoneda(String texto) {
        String valor = texto != null ? texto.trim() : "";
        if (valor.isEmpty() || valor.equals(simboloMoneda)) {
            return BigDecimal.ZERO;
        }
        try {
            return big.getMoneda(valor);
        } catch (RuntimeException e) {
            return BigDecimal.ZERO;
        }
    }

    private void agregarErroresPlanSepare(List<Object> errores, String nit, String diasPlazo) {
        String nitCliente = nit != null ? nit.trim() : "";
        if (nitCliente.equals(USUARIO_POR_DEFECTO) || nitCliente.startsWith(USUARIO_POR_DEFECTO + "-")) {
            errores.add("El plan separe requiere un cliente diferente a " + Constantes.NOMBRE_CLIENTE_POR_DEFECTO + " (" + Constantes.CLIENTE_POR_DEFECTO + ")");
        }
        String plazo = diasPlazo != null ? diasPlazo.trim() : "";
        if (plazo.isEmpty() || plazo.equals("0")) {
            errores.add("No ha ingresado días de plazo");
        }
    }

    private boolean clienteCargado(ModeloContacto datosCliente) {
        return null != datosCliente && null != datosCliente.getIdSistema();
    }

    public boolean validarClienteCargado(ModeloContacto datosCliente) {
        if (clienteCargado(datosCliente)) {
            return true;
        }

        List<Object> errores = new ArrayList<>();
        errores.add(MENSAJE_CLIENTE_NO_CARGADO);
        ControladorAlertas.alertaGrandeListado("Se presentaron los siguientes errores...", errores, false);
        return false;
    }

    private String obtenerValorTabla(JTable tablaProductos, String campoTabla, int posicionProducto, boolean esNotaCredito) {
        switch (campoTabla) {
            case "ID_SISTEMA":
                if (esNotaCredito) {
                    return tablaProductos.getValueAt(posicionProducto, Constantes.COLUMNA_ID_SISTEMA_NOTA_CREDITO).toString();
                } else {
                    return tablaProductos.getValueAt(posicionProducto, Constantes.COLUMNA_ID_SISTEMA).toString();
                }
            case "DESCRIPCION_PRODUCTO":
                return tablaProductos.getValueAt(posicionProducto, Constantes.COLUMNA_DESCRIPCION_PRODUCTO).toString();
            case "UNIDAD_MEDIDA":
                if (esNotaCredito) {
                    return tablaProductos.getValueAt(posicionProducto, 21).toString();
                } else {
                    return tablaProductos.getValueAt(posicionProducto, Constantes.COLUMNA_UNIDAD_MEDIDA).toString();
                }
            case "PORCENTAJE_IVA":
                if (esNotaCredito) {
                    return tablaProductos.getValueAt(posicionProducto, 6).toString();
                } else {
                    return tablaProductos.getValueAt(posicionProducto, Constantes.COLUMNA_PORCENTAJE_IVA).toString();
                }
            case "PORCENTAJE_IMPOCONSUMO":
                if (esNotaCredito) {
                    return tablaProductos.getValueAt(posicionProducto, 8).toString();
                } else {
                    return tablaProductos.getValueAt(posicionProducto, Constantes.COLUMNA_PORCENTAJE_IMPOCONSUMO).toString();
                }
            default:
                return "";
        }
    }

    private static final int COLUMNA_MARCA_UTILIDAD = 15;
    private static final String MARCA_UTILIDAD_MIN = "ERROR1";
    private static final String MARCA_UTILIDAD_MAX = "ERROR2";

    public boolean validaciones_detalle_facturacion(JTable tablaProductos, String tipoComprobante, String tipoProceso) {
        return validaciones_detalle_facturacion(tablaProductos, tipoComprobante, tipoProceso, null, false, false);
    }

    public boolean validaciones_detalle_facturacion(JTable tablaProductos, String tipoComprobante, String tipoProceso,
            ResultadoValidacionInventario inventario, boolean facturarSinInventario, boolean saltarPasosFactura) {
        List<Object> errores = new ArrayList<>();
        List<Object> alertas = new ArrayList<>();
        recolectarValidacionesDetalle(tablaProductos, tipoComprobante, tipoProceso, inventario, facturarSinInventario,
                saltarPasosFactura, errores, alertas);
        return mostrarResultado(errores, alertas);
    }

    private void recolectarValidacionesDetalle(JTable tablaProductos, String tipoComprobante, String tipoProceso,
            ResultadoValidacionInventario inventario, boolean facturarSinInventario, boolean saltarPasosFactura,
            List<Object> errores_validacion, List<Object> alertas_validacion) {
        boolean esNotaCredito = tipoProceso.equals(TipoDocumento.NOTA_CREDITO.getValor());

        if (tablaProductos.getRowCount() == 0 && !tipoProceso.equals(TipoDocumento.NOTA_CREDITO.getValor())) {
            errores_validacion.add("No ha cargado ningún producto");
        }

        for (int i = 0; i < tablaProductos.getRowCount(); i++) {
            String descripcionProducto = obtenerValorTabla(tablaProductos, "DESCRIPCION_PRODUCTO", i, esNotaCredito);
            String unidadMedida = obtenerValorTabla(tablaProductos, "UNIDAD_MEDIDA", i, esNotaCredito);

            if (descripcionProducto.length() > Constantes.LONGITUD_MAXIMA_DESCRIPCION_PRODUCTOS) {
                errores_validacion.add("El producto '" + descripcionProducto + "' supera los 255 caracteres!");
            }

            BigDecimal valorProducto = big.getMoneda(tablaProductos.getValueAt(i, Constantes.COLUMNA_VALOR_PRODUCTO).toString());
            if (valorProducto.compareTo(BigDecimal.ZERO) <= 0) {
                errores_validacion.add("El valor unitario del producto '" + descripcionProducto + "' debe ser mayor a " + simboloMoneda + "0");
            }

            if (Constantes.esFacturacionElectronica(tipoComprobante)
                    && (tipoProceso.equals(TipoDocumento.FACTURACION.getValor())
                    || tipoProceso.equals(TipoDocumento.NOTA_DEBITO.getValor())
                    || tipoProceso.equals(TipoDocumento.NOTA_CREDITO.getValor()))) {
                if (descripcionProducto.length() < Constantes.LONGITUD_MINIMA_DESCRIPCION_PRODUCTOS) {
                    errores_validacion.add("El producto '" + descripcionProducto + "' debe tener descripción más larga");
                }

                if ("".equals(unidadMedida)) {
                    errores_validacion.add("El producto '" + descripcionProducto + "' debe tener unidad de medida");
                }

                String codigoUnidadMedida = instancias.getSql().getDatosMedidas(unidadMedida);
                if (null == codigoUnidadMedida) {
                    errores_validacion.add("El producto '" + descripcionProducto + "' debe tener unidad de medida válida");
                }

                int porcentajeIva = Integer.parseInt(obtenerValorTabla(tablaProductos, "PORCENTAJE_IVA", i, esNotaCredito));
                int porcentajeImpoconsumo = Integer.parseInt(obtenerValorTabla(tablaProductos, "PORCENTAJE_IMPOCONSUMO", i, esNotaCredito));

                if (!Constantes.TARIFAS_IVAS_PERMITIDOS.contains(porcentajeIva)) {
                    errores_validacion.add("El IVA " + porcentajeIva + "% del producto '" + descripcionProducto + "' no es válido. "
                            + "Los permitidos son: " + Constantes.TARIFAS_IVAS_PERMITIDOS.toString());
                }

                if (!Constantes.TARIFAS_IMPOCONSUMO_PERMITIDOS.contains(porcentajeImpoconsumo)) {
                    errores_validacion.add("El IMPOCONSUMO " + porcentajeImpoconsumo + "% del producto '" + descripcionProducto + "' "
                            + "no es válido. Los permitidos son: " + Constantes.TARIFAS_IMPOCONSUMO_PERMITIDOS.toString());
                }
            }

            String idSistema = obtenerValorTabla(tablaProductos, "ID_SISTEMA", i, esNotaCredito);
            try {
                BigDecimal costoProducto = servicioActualizacionPonderado.obtenerOCrearUltimoPonderado(idSistema, instancias.getUsuario()).getNuevoPonderado();
                if (valorProducto.compareTo(costoProducto) < 0 && !saltarPasosFactura) {
                    alertas_validacion.add("El producto '" + descripcionProducto + "' se esta facturando por debajo del costo");
                }
            } catch (SQLException ex) {
                Logger.getLogger(squemaFacturacion.class.getName()).log(Level.SEVERE, null, ex);
                errores_validacion.add("No se pudo consultar el último ponderado del producto '" + descripcionProducto + "'");
            }

            boolean permiteUtilidadSobrepasada = DatosMaestra.isFacturarUtilidadSobrepasada();
            boolean revisarUtilidad = !saltarPasosFactura && !esNotaCredito
                    && (!permiteUtilidadSobrepasada || DatosMaestra.isAlertarUtilidadSobrepasada());
            if (revisarUtilidad) {
                Object marcaUtilidad = tablaProductos.getValueAt(i, COLUMNA_MARCA_UTILIDAD);
                if (marcaUtilidad != null) {
                    String mensaje = null;
                    if (MARCA_UTILIDAD_MIN.equals(marcaUtilidad.toString())) {
                        mensaje = "El producto '" + descripcionProducto + "' tiene utilidad mínima sobrepasada";
                    } else if (MARCA_UTILIDAD_MAX.equals(marcaUtilidad.toString())) {
                        mensaje = "El producto '" + descripcionProducto + "' tiene utilidad máxima sobrepasada";
                    }
                    if (mensaje != null) {
                        if (permiteUtilidadSobrepasada) {
                            alertas_validacion.add(mensaje);
                        } else {
                            errores_validacion.add(mensaje);
                        }
                    }
                }
            }
        }

        agregarMensajesInventario(inventario, tipoProceso, facturarSinInventario, errores_validacion, alertas_validacion);
    }

    private void agregarMensajesInventario(ResultadoValidacionInventario inventario, String tipoProceso,
            boolean facturarSinInventario, List<Object> errores, List<Object> alertas) {

        if (inventario == null || !inventario.hayProductosSinInventario()) {
            return;
        }

        if (TipoDocumento.COTIZACION.getValor().equals(tipoProceso)) {
            return;
        }

        List<Object> destino = facturarSinInventario ? alertas : errores;

        for (Object[] prod : inventario.getProductosSinInventario()) {
            destino.add(prod[1] + " (disponible: " + Utilidades.formatearCantidadVista(prod[2].toString())
                    + ", necesario: " + Utilidades.formatearCantidadVista(prod[3].toString()) + ")");
        }
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    // End of variables declaration//GEN-END:variables
}
