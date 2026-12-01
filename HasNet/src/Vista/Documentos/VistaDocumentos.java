package Vista.Documentos;

import Dao.Ventas.DaoPlanSepare;
import Dao.Documentos.DaoDocumentos;
import Dao.Productos.DaoProducto;
import Dao.Productos.DaoHistorialCompras;
import Impresiones.ImpresionesIngresos.GeneradorReporteIngreso;
import Impresiones.ImpresionesProductos.GeneradorReporteProducto;
import Procesos.Compras.Servicio.ServicioAnulacionCompras;

import Controlador.Alertas.ControladorAlertas;
import Enums.EstadosTipoDocumento;
import Enums.TipoDocumento;
import Utilidades.Contactos.Bodegas;
import Impresiones.ImpresionesFacturas.DatosImpresionFactura;
import Impresiones.ImpresionesFacturas.GeneradorReporteFactura;
import Modelo.Inventario.DetalleProducto;
import Modelo.Inventario.MovimientoInventario;
import Modelo.Contactos.ModeloContacto;
import Modelo.Documentos.ModeloDocumento;
import Modelo.Ventas.ModeloDatosDocumento;
import Modelo.Ventas.ModeloTablaDocumentos;
import Utilidades.DatosMaestra;
import Utilidades.CambiarColorTablaReimpresionYAnulacion;
import Utilidades.Constantes;
import Utilidades.Fechas;
import Utilidades.Utilidades;
import Vista.Productos.VistaInventarioInicial;
import Vista.Solicitudes.VistaSolicitarPermisos;
import clases.Cartera.ndCxc;
import clases.Instancias;
import clases.big;
import clases.metodosGenerales;
import Modelo.Productos.ModeloProducto;
import Dao.Ventas.DaoReimpresiones;
import Procesos.Inventario.Servicio.CargadorProducto;
import Procesos.Inventario.Servicio.ServicioDiscosteo;
import Procesos.Inventario.Servicio.ServicioInventario;
import Modelo.Solicitudes.AccionesPermisos;
import Modelo.FacturacionMasiva.DocumentoSeleccionado;
import Procesos.Facturacion.Vista.SelectorComprobanteFacturacion;
import Procesos.Facturacion.Servicio.ServicioFacturacionDocumentos;
import Procesos.Facturacion.Servicio.ServicioFacturacionMasiva;
import java.awt.Dimension;
import java.awt.Rectangle;
import java.awt.event.KeyEvent;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.swing.JComponent;
import javax.swing.JOptionPane;
import javax.swing.RowFilter;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;

public class VistaDocumentos extends javax.swing.JInternalFrame {
    private static final String TIPO_COMPRA = "COMPRA";
    private static final String TIPO_ORDEN_COMPRA = "ORDEN DE COMPRA";
    private static final String TIPO_AJUSTE = "AJUSTE DE INVENTARIO";
    private static final String TIPO_ARMADO = "ARMADO";
    private static final String TIPO_EGRESO = "EGRESO";
    private static final String TIPO_ABONO = "ABONO";
    private static final String TIPO_PAGO = "PAGO";
    private static final String MODULO_VENTAS = "VENTAS";
    private static final String MODULO_COMPRAS = "COMPRAS";
    private static final String MODULO_INVENTARIO = "INVENTARIO";
    private static final String MODULO_TESORERIA = "TESORERÍA";
    private static final String MODULO_CARTERA = "CARTERA";
    private static final List<String> MODULOS = java.util.Arrays.asList(MODULO_VENTAS, MODULO_COMPRAS, MODULO_INVENTARIO, MODULO_TESORERIA,
            MODULO_CARTERA);

    private static final String ESTADO_REALIZADA = "REALIZADA";

    private boolean recargandoFiltros;
    private final DaoProducto daoProducto = new DaoProducto();
    private final DaoDocumentos daoDocumentos = new DaoDocumentos();
    private final DaoHistorialCompras daoHistorialCompras = new DaoHistorialCompras();
    private final Dao.Documentos.DaoHistorialMovimientos daoHistorialMovimientos = new Dao.Documentos.DaoHistorialMovimientos();

    private final DaoReimpresiones daoReimpresiones = new DaoReimpresiones();
    private DefaultTableModel modeloTablaDocumentos;

    DecimalFormat df = new DecimalFormat("#.00");

    private String NUMERO_DOCUMENTO_SELECCIONADO = "";
    private String BODEGA_SELECCIONADA = "";
    private String CORREO_ELECTRONICO = "";
    private boolean detectarClicABoton = false;
    private ModeloDatosDocumento datosDocumento;

    DefaultTableModel modeloPro;

    metodosGenerales metodos = new metodosGenerales();
    Instancias instancias;
    TableRowSorter modeloOrdenado;
    private String infoEmpresa;

    //Barra de titulo
    private JComponent Barra = ((javax.swing.plaf.basic.BasicInternalFrameUI) getUI()).getNorthPane();
    private final int posicionFact = 1;

    public boolean isDetectarClicABoton() {
        return detectarClicABoton;
    }

    public void setDetectarClicABoton(boolean detectarClicABoton) {
        this.detectarClicABoton = detectarClicABoton;
    }

    public VistaDocumentos() {
        initComponents();

        Barra = ((javax.swing.plaf.basic.BasicInternalFrameUI) getUI()).getNorthPane();
        Barra.setSize(0, 0);
        Barra.setPreferredSize(new Dimension(0, 0));
        setBorder(null);
        repaint();

        tblDocumentos.setDefaultRenderer(Object.class, new CambiarColorTablaReimpresionYAnulacion());

        instancias = Instancias.getInstancias();
        txtVendedor.setText(this.instancias.getUsuario());

        cargarTiposDocumentos();

        tapPanel.setSelectedIndex(0);
        tapPanel.setEnabledAt(0, false);
        tapPanel.setEnabledAt(1, false);

        if (!instancias.getRegimen().equals("")) {
            txtIva.setVisible(false);
            txtTotalIva.setVisible(false);
            txtIva1.setVisible(false);
            txtTotalImpo.setVisible(false);
        }

        filtrar.setSelected(true);

        aplicarTitulosDocumento();
    }

    private void cargarTiposDocumentos() {
        recargarFiltrosDocumento();
        mostrarOInactivarCamposDocumentosFactura(false);
    }

    private boolean esEstadoPendiente() {
        return EstadosTipoDocumento.PENDIENTE.getNombre().equals(cmbEstadoDocumento.getSelectedItem());
    }

    private List<String> obtenerTiposModulo(String modulo, boolean pendiente) {
        Modelo.Usuarios.ModeloUsuarioSesion usuario = instancias.getUsuarioLog();
        List<String> tipos = new ArrayList<>();

        switch (modulo) {
            case MODULO_VENTAS:
                if (!pendiente) {
                    tipos.add("FACTURA");
                    tipos.add("NOTA DÉBITO");
                }
                tipos.add("COTIZACIÓN");
                if (instancias.getConfiguraciones().isPedido()) {
                    tipos.add("PEDIDOS");
                }
                if (instancias.getConfiguraciones().isSepare()) {
                    tipos.add("PLAN SEPARE");
                }
                if (instancias.getConfiguraciones().isOrdenServicio()) {
                    tipos.add("ORDEN DE SERVICIO");
                }
                break;
            case MODULO_COMPRAS:
                if (!pendiente && puedeVerCompras()) {
                    tipos.add(TIPO_COMPRA);
                }
                if (usuario == null || usuario.isOrdenesCompras()) {
                    tipos.add(TIPO_ORDEN_COMPRA);
                }
                break;
            case MODULO_INVENTARIO:
                if (pendiente) {
                    break;
                }
                if (usuario == null || usuario.isAjustesEntrada() || usuario.isAjustesSalida()) {
                    tipos.add(TIPO_AJUSTE);
                }
                if (usuario == null || usuario.isArmados()) {
                    tipos.add(TIPO_ARMADO);
                }
                break;
            case MODULO_TESORERIA:
                if (!pendiente && (usuario == null || usuario.isEgresos())) {
                    tipos.add(TIPO_EGRESO);
                }
                break;
            case MODULO_CARTERA:
                if (pendiente) {
                    break;
                }
                if (usuario == null || usuario.isAbonosCxC()) {
                    tipos.add(TIPO_ABONO);
                }
                if (usuario == null || usuario.isAbonosCxP()) {
                    tipos.add(TIPO_PAGO);
                }
                break;
            default:
                break;
        }
        return tipos;
    }

    private List<String> obtenerModulos() {
        List<String> modulos = new ArrayList<>();
        for (String modulo : MODULOS) {
            if (!obtenerTiposModulo(modulo, false).isEmpty()) {
                modulos.add(modulo);
            }
        }
        return modulos;
    }

    private List<String> obtenerEstadosModulo(String modulo) {
        List<String> estados = new ArrayList<>();
        estados.add(ESTADO_REALIZADA);
        if (!obtenerTiposModulo(modulo, true).isEmpty()) {
            estados.add(EstadosTipoDocumento.PENDIENTE.getNombre());
        }
        return estados;
    }

    private void recargarFiltrosDocumento() {
        recargandoFiltros = true;
        try {
            List<String> modulos = obtenerModulos();
            reemplazarOpciones(cmbModulo, modulos);

            String modulo = String.valueOf(cmbModulo.getSelectedItem());
            reemplazarOpciones(cmbEstadoDocumento, obtenerEstadosModulo(modulo));
            reemplazarOpciones(cmbTipoDocumento, obtenerTiposModulo(modulo, esEstadoPendiente()));

            boolean variosModulos = modulos.size() > 1;
            lbModulo.setVisible(variosModulos);
            cmbModulo.setVisible(variosModulos);
        } finally {
            recargandoFiltros = false;
        }
        aplicarTitulosDocumento();
    }

    private TitulosDocumento obtenerTitulosDocumento() {
        switch (String.valueOf(cmbTipoDocumento.getSelectedItem())) {
            case "NOTA DÉBITO":
                return TitulosDocumento.NOTA_DEBITO;
            case "COTIZACIÓN":
                return TitulosDocumento.COTIZACION;
            case "PEDIDOS":
                return TitulosDocumento.PEDIDO;
            case "PLAN SEPARE":
                return TitulosDocumento.PLAN_SEPARE;
            case "ORDEN DE SERVICIO":
                return TitulosDocumento.ORDEN_SERVICIO;
            case TIPO_COMPRA:
                return TitulosDocumento.COMPRA;
            case TIPO_ORDEN_COMPRA:
                return TitulosDocumento.ORDEN_COMPRA;
            case TIPO_AJUSTE:
                return TitulosDocumento.AJUSTE;
            case TIPO_ARMADO:
                return TitulosDocumento.ARMADO;
            case TIPO_EGRESO:
                return TitulosDocumento.EGRESO;
            case TIPO_ABONO:
                return TitulosDocumento.ABONO;
            case TIPO_PAGO:
                return TitulosDocumento.PAGO;
            default:
                return TitulosDocumento.FACTURA;
        }
    }

    private void aplicarTitulosDocumento() {
        TitulosDocumento titulos = obtenerTitulosDocumento();
        aplicarTitulosListado(titulos);
        aplicarTitulosVistaPrevia(titulos);
        consultarMaestros();

        chkSoloFacturasElectronicas.setText(titulos.textoFiltroElectronico());
        chkSoloFacturasElectronicas.setVisible(instancias.getConfiguraciones().isFacturaElectronica() && titulos.tieneFiltroElectronico());
        actualizarTituloListado();
    }

    public void actualizarTituloListado() {
        if (!isSelected() || tapPanel.getSelectedIndex() != 0 || instancias.getMenu() == null) {
            return;
        }

        Object tipo = cmbTipoDocumento.getSelectedItem();
        String titulo = "HISTORIAL DE MOVIMIENTOS";
        if (tipo != null && !tipo.toString().trim().isEmpty()) {
            titulo += " - " + tipo;
            if (esEstadoPendiente()) {
                titulo += " PENDIENTES";
            }
        }
        instancias.getMenu().cambiarTitulo(titulo);
    }

    private boolean filtraSoloDocumentosSoporte() {
        return chkSoloFacturasElectronicas.isSelected() && obtenerTitulosDocumento().admiteDocumentoSoporte();
    }

    private void aplicarTitulosListado(TitulosDocumento titulos) {
        if (!titulos.filtroNombre().equals(lbNit4.getText())) {
            txtIdentificadorCliente.setText("");
            txtNombreCliente.setText("");
        }

        lbNit4.setText(titulos.filtroNombre());
        lbNit3.setText(titulos.filtroIdentificador());
        lbNit3.setVisible(titulos.tieneIdentificador());
        txtIdentificadorCliente.setVisible(titulos.tieneIdentificador());

        cambiarTituloColumna(1, titulos.columnaDocumento());
        cambiarTituloColumna(3, titulos.columnaIdentificador());
        cambiarTituloColumna(4, titulos.columnaNombre());
        cambiarTituloColumna(5, titulos.columnaResponsable());
        cambiarTituloColumna(6, titulos.columnaTotal());

        if (titulos.tieneIdentificador()) {
            fijarAnchoColumnaDocumentos(3, 15, 150, 170);
        } else {
            fijarAnchoColumnaDocumentos(3, 0, 0, 0);
        }

        int anchoTerminal = titulos.tieneTerminal() ? 100 : 0;
        fijarAnchoColumnaDocumentos(7, anchoTerminal, anchoTerminal, anchoTerminal);
        tblDocumentos.getTableHeader().repaint();
    }

    private void aplicarTitulosVistaPrevia(TitulosDocumento titulos) {
        jPanel6.setTitulo(titulos.tituloPanel());
        lbVendedor.setText(titulos.etiquetaResponsable());
        lbSubtotal1.setText(titulos.etiquetaFecha());

        javax.swing.JComponent[] datosTercero = {lbNit, txtNit, lbNombre, txtNombre, lbDireccion, txtDireccion, lbTelefono, txtTelefono};
        for (javax.swing.JComponent componente : datosTercero) {
            componente.setVisible(titulos.tieneTercero());
        }

        javax.swing.JComponent[] datosVencimiento = {lbSubtotal2, txtVencimiento, txtDiasPlazo1, txtDiasPlazo};
        for (javax.swing.JComponent componente : datosVencimiento) {
            componente.setVisible(titulos.tieneVencimiento());
        }
    }

    private void cambiarTituloColumna(int columna, String titulo) {
        tblDocumentos.getColumnModel().getColumn(columna).setHeaderValue(titulo);
    }

    private void fijarAnchoColumnaDocumentos(int columna, int minimo, int preferido, int maximo) {
        javax.swing.table.TableColumn columnaTabla = tblDocumentos.getColumnModel().getColumn(columna);
        columnaTabla.setMinWidth(0);
        columnaTabla.setMaxWidth(maximo);
        columnaTabla.setMinWidth(minimo);
        columnaTabla.setPreferredWidth(preferido);
    }

    private void reemplazarOpciones(javax.swing.JComboBox combo, List<String> opciones) {
        if (tieneOpciones(combo, opciones)) {
            return;
        }

        Object anterior = combo.getSelectedItem();
        combo.setModel(new javax.swing.DefaultComboBoxModel(opciones.toArray()));
        if (opciones.contains(anterior)) {
            combo.setSelectedItem(anterior);
        }
    }
    private boolean tieneOpciones(javax.swing.JComboBox combo, List<String> opciones) {
        if (combo.getItemCount() != opciones.size()) {
            return false;
        }
        for (int i = 0; i < opciones.size(); i++) {
            if (!opciones.get(i).equals(combo.getItemAt(i))) {
                return false;
            }
        }
        return true;
    }

    private boolean puedeVerCompras() {
        return instancias.getUsuarioLog() == null || instancias.getUsuarioLog().isCompras();
    }

    private Dao.Documentos.DaoHistorialMovimientos.Movimiento movimientoSeleccionado() {
        Object seleccion = cmbTipoDocumento.getSelectedItem();
        if (TIPO_AJUSTE.equals(seleccion)) {
            return Dao.Documentos.DaoHistorialMovimientos.Movimiento.AJUSTE;
        }
        if (TIPO_ARMADO.equals(seleccion)) {
            return Dao.Documentos.DaoHistorialMovimientos.Movimiento.ARMADO;
        }
        if (TIPO_EGRESO.equals(seleccion)) {
            return Dao.Documentos.DaoHistorialMovimientos.Movimiento.EGRESO;
        }
        if (TIPO_ABONO.equals(seleccion)) {
            return Dao.Documentos.DaoHistorialMovimientos.Movimiento.ABONO;
        }
        if (TIPO_PAGO.equals(seleccion)) {
            return Dao.Documentos.DaoHistorialMovimientos.Movimiento.PAGO;
        }
        return null;
    }

    private boolean esMovimientoSeleccionado() {
        return movimientoSeleccionado() != null;
    }

    private void actualizarTablaMovimientos() {
        String fechaInicial = filtrar.isSelected() ? metodos.desdeDate(dtInicio.getCurrent()) : null;
        String fechaFinal = filtrar.isSelected() ? metodos.desdeDate(dtFinal.getCurrent()) : null;
        String terminal = "ADMIN".equals(instancias.getUsuario()) ? null : String.valueOf(instancias.getTerminal());

        List<ModeloTablaDocumentos> documentos = daoHistorialMovimientos.obtenerDocumentos(movimientoSeleccionado(),
                fechaInicial, fechaFinal, terminal, chkSoloAnuladas.isSelected(), filtraSoloDocumentosSoporte());

        limpiarDatosTabla();
        cargarDocumentosTabla(documentos);
        asignarFiltrosTablaDocumentos();
    }

    private void reimprimirMovimiento() {
        if (datosDocumento.isEsAnulado()) {
            ControladorAlertas.alert("El documento se encuentra anulado");
            return;
        }

        String documento = datosDocumento.getIdentificadorFactura();
        switch (movimientoSeleccionado()) {
            case AJUSTE:
                reimprimirAjuste(documento);
                break;
            case ARMADO:
                new Impresiones.ImpresionesArmado.GeneradorReporteArmado(instancias).ver_Armado(documento, pos.isSelected() ? "Pos" : "");
                break;
            case ABONO:
                new Impresiones.ImpresionesAbonos.GeneradorReporteAbono(instancias).verAbonoFormato(documento, "Reimpresión", formatoImpresionCartera());
                break;
            case PAGO:
                new Impresiones.ImpresionesAbonos.GeneradorReporteAbono(instancias).verPago(documento, "Reimpresión", formatoImpresionCartera());
                break;
            default:
                String totalEnLetras = new clases.convertirNumeroALetras().Convertir(datosDocumento.getTotalGeneral().toPlainString());
                new Impresiones.ImpresionesEgresos.GeneradorReporteEgreso(instancias).ver_Egreso(documento, instancias.getInformacionEmpresa(),
                        totalEnLetras, false, pos.isSelected() ? "Pos" : "");
                break;
        }
    }

    private String formatoImpresionCartera() {
        if (pos.isSelected()) {
            return Impresiones.ImpresionesAbonos.GeneradorReporteAbono.FORMATO_POS;
        }
        if (mediaCarta.isSelected()) {
            return Impresiones.ImpresionesAbonos.GeneradorReporteAbono.FORMATO_MEDIA_CARTA;
        }
        return Impresiones.ImpresionesAbonos.GeneradorReporteAbono.FORMATO_CARTA;
    }

    private void reimprimirAjuste(String documento) {
        Modelo.Productos.ModeloAjusteInventario ajuste;
        try {
            ajuste = new Procesos.Inventario.Servicio.ServicioAjusteInventario().obtener(documento);
        } catch (SQLException ex) {
            Logger.getLogger(VistaDocumentos.class.getName()).log(Level.SEVERE, null, ex);
            ControladorAlertas.alertFail("Error al consultar el ajuste: " + ex.getMessage());
            return;
        }

        if (ajuste == null) {
            ControladorAlertas.alertFail("El documento no existe");
            return;
        }

        GeneradorReporteProducto reportes = new GeneradorReporteProducto(instancias);
        String formato = pos.isSelected() ? GeneradorReporteProducto.FORMATO_POS
                : mediaCarta.isSelected() ? GeneradorReporteProducto.FORMATO_MEDIA_CARTA : GeneradorReporteProducto.FORMATO_CARTA;
        reportes.verAjusteInventario(documento, formato);
        if (instancias.getConfiguraciones().isProductosDetallados() && ajuste.esEntrada()) {
            reportes.verIngresoDetalle(documento);
        }
    }

    private void anularMovimiento() {
        if (datosDocumento.isEsAnulado()) {
            ControladorAlertas.alert("El documento se encuentra anulado");
            return;
        }

        String documento = datosDocumento.getIdentificadorFactura();
        boolean anulado;
        switch (movimientoSeleccionado()) {
            case AJUSTE:
                anulado = anularAjuste(documento);
                break;
            case ARMADO:
                anulado = anularArmado(documento);
                break;
            case ABONO:
                anulado = anularAbono(documento);
                break;
            case PAGO:
                anulado = anularPago(documento);
                break;
            default:
                String referencia = datosDocumento.getEstado2();
                anulado = anularEgreso(referencia == null || referencia.isEmpty() ? documento : referencia);
                break;
        }

        if (anulado) {
            tapPanel.setSelectedIndex(0);
            actualizarTablaDocumentos();
        }
    }

    private boolean anularAjuste(String documento) {
        if (!ControladorAlertas.option("¿Anular este ajuste?")) {
            return false;
        }
        try {
            new Procesos.Inventario.Servicio.ServicioAjusteInventario().anular(documento);
        } catch (SQLException | RuntimeException ex) {
            Logger.getLogger(VistaDocumentos.class.getName()).log(Level.SEVERE, null, ex);
            ControladorAlertas.alertFail("Hubo un problema al anular el ajuste: " + ex.getMessage());
            return false;
        }
        ControladorAlertas.alertSuccess("Ajuste anulado con éxito");
        return true;
    }

    private boolean anularArmado(String documento) {
        if (!ControladorAlertas.option("¿Desea anular el armado?")) {
            return false;
        }
        try {
            new Procesos.Inventario.Servicio.ServicioArmado().anular(documento);
        } catch (Procesos.Inventario.Servicio.AnulacionArmadoNoPermitidaException ex) {
            ControladorAlertas.alertFail(ex.getMessage());
            return false;
        } catch (SQLException | RuntimeException ex) {
            Logger.getLogger(VistaDocumentos.class.getName()).log(Level.SEVERE, null, ex);
            ControladorAlertas.alertFail("Error al anular el armado: " + ex.getMessage());
            return false;
        }
        ControladorAlertas.alertSuccess("Armado anulado con éxito");
        return true;
    }

    private boolean anularAbono(String documento) {
        Procesos.Cartera.Servicio.ServicioAnulacionCartera servicio = new Procesos.Cartera.Servicio.ServicioAnulacionCartera(instancias);
        String bloqueo = servicio.validarAnulacionAbono(documento);
        if (bloqueo != null) {
            ControladorAlertas.alert(bloqueo);
            return false;
        }
        if (!ControladorAlertas.option("¿Desea anular este abono?")) {
            return false;
        }
        String error = servicio.anularAbono(documento);
        if (error != null) {
            ControladorAlertas.alertFail(error);
            return false;
        }
        ControladorAlertas.alertSuccess("Abono anulado con éxito");
        return true;
    }

    private boolean anularPago(String documento) {
        Procesos.Cartera.Servicio.ServicioAnulacionCartera servicio = new Procesos.Cartera.Servicio.ServicioAnulacionCartera(instancias);
        String egreso = servicio.obtenerEgresoPago(documento);
        String mensaje = egreso.isEmpty() ? "¿Desea anular el pago?" : "¿Anular el pago y el egreso #" + egreso + "?";
        if (!ControladorAlertas.option(mensaje)) {
            return false;
        }
        String error = servicio.anularPago(documento, egreso);
        if (error != null) {
            ControladorAlertas.alertFail(error);
            return false;
        }
        ControladorAlertas.alertSuccess("Pago anulado con éxito");
        return true;
    }

    private boolean anularEgreso(String documento) {
        Procesos.Tesoreria.Servicio.ServicioAnulacionEgresos servicio = new Procesos.Tesoreria.Servicio.ServicioAnulacionEgresos(instancias);
        String pago = servicio.obtenerPagoAsociado(documento);
        String mensaje = pago.isEmpty() ? "¿Anular egreso?" : "¿Anular egreso y " + pago + "?";
        if (!ControladorAlertas.option(mensaje)) {
            return false;
        }
        if (!servicio.anular(documento)) {
            ControladorAlertas.alertFail("Hubo un problema al anular el egreso");
            return false;
        }
        ControladorAlertas.alertSuccess(pago.isEmpty() ? "Egreso anulado con éxito" : "Egreso y " + pago + " anulados con éxito");
        return true;
    }

    public void consultarMaestros() {
        boolean visible = DatosMaestra.isConsecutivoAdicional() && obtenerTitulosDocumento().tieneConsecutivoManual();
        if (!visible) {
            txtConseManual.setText("");
        }

        txtConseManual.setVisible(visible);
        lbNit7.setVisible(visible);

        int ancho = visible ? 130 : 0;
        fijarAnchoColumnaDocumentos(8, ancho, ancho, ancho);
    }

    public void setTipo() {
        if (DatosMaestra.getTipoImpresionPredeterminado().equals("pos")) {
            pos.setSelected(true);
        } else if (DatosMaestra.getTipoImpresionPredeterminado().equals("facturaCompleta")) {
            carta.setSelected(true);
        } else {
            mediaCarta.setSelected(true);
        }
    }

    private List<TipoDocumento> determinarTiposSeleccionados() {
        Object seleccion = cmbTipoDocumento.getSelectedItem();
        if (seleccion == null) {
            return Collections.emptyList();
        }

        switch (seleccion.toString()) {
            case "FACTURA":
                return Collections.singletonList(TipoDocumento.FACTURACION);
            case "NOTA DÉBITO":
                return Collections.singletonList(TipoDocumento.NOTA_DEBITO);
            case "PLAN SEPARE":
                return Collections.singletonList(TipoDocumento.PLAN_SEPARE);
            case "COTIZACIÓN":
                return Collections.singletonList(TipoDocumento.COTIZACION);
            case "PEDIDOS":
                return Collections.singletonList(TipoDocumento.PEDIDO);
            case "ORDEN DE SERVICIO":
                return Collections.singletonList(TipoDocumento.ORDER_SERVICIO);
            default:
                return Collections.emptyList();
        }
    }

    private boolean esFacturaONotaDebitoSeleccionada() {
        Object seleccion = cmbTipoDocumento.getSelectedItem();
        return "FACTURA".equals(seleccion) || "NOTA DÉBITO".equals(seleccion);
    }

    private void agregarCondicionPorEstado(StringBuilder builder) {
        Object seleccion = cmbEstadoDocumento.getSelectedItem();
        if (seleccion == null) {
            return;
        }

        String estadoDocumento = seleccion.toString();

        if (EstadosTipoDocumento.PENDIENTE.getNombre().equals(estadoDocumento)) {
            builder.append("estadoGeneral = '")
                    .append(EstadosTipoDocumento.PENDIENTE.getNombre())
                    .append("'");
            return;
        }

        List<String> estados = new ArrayList<>();
        estados.add(EstadosTipoDocumento.FACTURADA.getNombre());
        estados.add(EstadosTipoDocumento.ANULADA.getNombre());

        if ("FACTURA".equals(cmbTipoDocumento.getSelectedItem()) || "NOTA DÉBITO".equals(cmbTipoDocumento.getSelectedItem())) {
            estados.add(EstadosTipoDocumento.PENDIENTE.getNombre());
        }

        builder.append("(");

        for (int i = 0; i < estados.size(); i++) {
            if (i > 0) {
                builder.append(" OR ");
            }

            builder.append("estadoGeneral = '")
                    .append(estados.get(i))
                    .append("'");
        }

        builder.append(")");
    }

    private void agregarCondicionPorTipoDocumento(StringBuilder builder) {
        Object seleccion = cmbTipoDocumento.getSelectedItem();
        if (seleccion == null) {
            return;
        }

        String tipo = seleccion.toString();
        if (null != tipo) {
            switch (tipo) {
                case "FACTURA":
                    if (builder.length() > 0) {
                        builder.append("AND ");
                    }
                    builder.append("factura LIKE 'FACT-%' ");
                    break;
                case "NOTA DÉBITO":
                    if (builder.length() > 0) {
                        builder.append("AND ");
                    }
                    builder.append("factura LIKE 'ND-%' ");
                    break;
            }
        }
    }

    private void agregarCondicionPorFechas(StringBuilder builder) {
        if (!filtrar.isSelected()) {
            return;
        }

        String fechaInicio = metodos.desdeDate(dtInicio.getCurrent());
        String fechaFin = metodos.desdeDate(dtFinal.getCurrent());

        if (builder.length() > 0) {
            builder.append("AND ");
        }
        builder.append("fechaFactura >= '")
                .append(fechaInicio)
                .append("' AND fechaFactura <= '")
                .append(fechaFin)
                .append("' ");
    }

    private void agregarCondicionPorTerminal(StringBuilder builder) {
        boolean esAdmin = "ADMIN".equals(instancias.getUsuario());
        if (esAdmin) {
            return;
        }

        if (builder.length() > 0) {
            builder.append("AND ");
        }
        builder.append("F.terminal = '")
                .append(instancias.getTerminal())
                .append("' ");
    }

    private void agregarCondicionAnuladas(StringBuilder builder) {

        boolean soloAnuladas = chkSoloAnuladas.isSelected();
        if (!soloAnuladas) {
            return;
        }

        if (builder.length() > 0) {
            builder.append("AND ");
        }

        builder.append("anulada = true ");
    }

    private void agregarCondicionFacturasElectronicas(StringBuilder builder) {
        boolean soloFacturasElectronicas = chkSoloFacturasElectronicas.isSelected() && chkSoloFacturasElectronicas.isVisible();
        if (!soloFacturasElectronicas) {
            return;
        }

        if (builder.length() > 0) {
            builder.append("AND ");
        }

        builder.append("(tipoComprobante = '" + Constantes.FACTURACION_ELECTRONICA + "' "
                + "OR tipoComprobante = '" + Constantes.FACTURACION_ELECTRONICA_POS + "') ");
    }

    public void actualizarTablaDocumentos() {
        if (!detectarClicABoton) {
            return;
        }

        consultarMaestros();

        if (esCompraSeleccionada()) {
            actualizarTablaCompras();
            return;
        }

        if (esMovimientoSeleccionado()) {
            actualizarTablaMovimientos();
            return;
        }

        List<TipoDocumento> tipos = determinarTiposSeleccionados();
        if (tipos.isEmpty()) {
            return;
        }

        StringBuilder condicionBuilder = new StringBuilder();

        agregarCondicionPorEstado(condicionBuilder);
        agregarCondicionPorTipoDocumento(condicionBuilder);
        agregarCondicionPorFechas(condicionBuilder);
        agregarCondicionPorTerminal(condicionBuilder);
        agregarCondicionAnuladas(condicionBuilder);
        agregarCondicionFacturasElectronicas(condicionBuilder);

        String condicion = condicionBuilder.toString().trim();
        if (!condicion.isEmpty()) {
            condicion = "WHERE " + condicion;
        }

        System.out.println("Condiciones documentos: " + condicion);
        List<ModeloTablaDocumentos> documentos = daoReimpresiones.obtenerDocumentos(tipos, esFacturaONotaDebitoSeleccionada(), condicion);

        limpiarDatosTabla();
        cargarDocumentosTabla(documentos);
        asignarFiltrosTablaDocumentos();
    }

    private boolean esCompraSeleccionada() {
        Object seleccion = cmbTipoDocumento.getSelectedItem();
        return TIPO_COMPRA.equals(seleccion) || TIPO_ORDEN_COMPRA.equals(seleccion);
    }

    private boolean esOrdenCompraSeleccionada() {
        return TIPO_ORDEN_COMPRA.equals(cmbTipoDocumento.getSelectedItem());
    }

    private String prefijoCompraSeleccionada() {
        return esOrdenCompraSeleccionada() ? "ORDENCOMPRA-" : "ING-";
    }

    private String tipoProcesoCompraSeleccionada() {
        return esOrdenCompraSeleccionada() ? TipoDocumento.ORDEN_COMPRA.getValor() : TipoDocumento.COMPRA.getValor();
    }

    private void actualizarTablaCompras() {
        List<String> condiciones = new ArrayList<>();

        if (esOrdenCompraSeleccionada()) {
            Object estado = cmbEstadoDocumento.getSelectedItem();
            if (EstadosTipoDocumento.PENDIENTE.getNombre().equals(estado)) {
                condiciones.add("COALESCE(i.estado, '') <> '" + DaoHistorialCompras.ESTADO_REALIZADO + "' AND COALESCE(i.anulada, 0) = 0");
            } else {
                condiciones.add("(i.estado = '" + DaoHistorialCompras.ESTADO_REALIZADO + "' OR i.anulada = 1)");
            }
        }

        if (filtrar.isSelected()) {
            condiciones.add("i.fechaFactura >= '" + metodos.desdeDate(dtInicio.getCurrent())
                    + "' AND i.fechaFactura <= '" + metodos.desdeDate(dtFinal.getCurrent()) + "'");
        }

        if (!"ADMIN".equals(instancias.getUsuario())) {
            condiciones.add("i.terminal = '" + String.valueOf(instancias.getTerminal()).replace("'", "''") + "'");
        }

        if (chkSoloAnuladas.isSelected()) {
            condiciones.add("i.anulada = 1");
        }

        if (filtraSoloDocumentosSoporte()) {
            condiciones.add("i.tipoComprobante = '" + Constantes.DOCUMENTO_SOPORTE + "'");
        }

        List<ModeloTablaDocumentos> documentos = daoHistorialCompras.obtenerDocumentos(prefijoCompraSeleccionada(), String.join(" AND ", condiciones));

        limpiarDatosTabla();
        cargarDocumentosTabla(documentos);
        asignarFiltrosTablaDocumentos();
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        buttonGroup1 = new javax.swing.ButtonGroup();
        jPopupMenu1 = new javax.swing.JPopupMenu();
        jMenuItem1 = new javax.swing.JMenuItem();
        jMenuItem2 = new javax.swing.JMenuItem();
        jPanel3 = new javax.swing.JPanel();
        tapPanel = new javax.swing.JTabbedPane();
        jPanel2 = new javax.swing.JPanel();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblDocumentos = new Vista.Estilos.Componentes.TablaEstilo();
        jPanel1 = new Vista.Estilos.Componentes.PanelTarjeta();
        lbNit2 = new Vista.Estilos.Componentes.Etiqueta();
        txtConsecutivo = new Vista.Estilos.Componentes.CampoTexto();
        lbNit3 = new Vista.Estilos.Componentes.Etiqueta();
        txtIdentificadorCliente = new Vista.Estilos.Componentes.CampoTexto();
        lbNit4 = new Vista.Estilos.Componentes.Etiqueta();
        txtNombreCliente = new Vista.Estilos.Componentes.CampoTexto();
        lbNit7 = new Vista.Estilos.Componentes.Etiqueta();
        txtConseManual = new Vista.Estilos.Componentes.CampoTexto();
        lbModulo = new Vista.Estilos.Componentes.Etiqueta();
        cmbModulo = new Vista.Estilos.Componentes.CampoLista();
        lbNit6 = new Vista.Estilos.Componentes.Etiqueta();
        cmbTipoDocumento = new Vista.Estilos.Componentes.CampoLista();
        lbNit10 = new Vista.Estilos.Componentes.Etiqueta();
        cmbEstadoDocumento = new Vista.Estilos.Componentes.CampoLista();
        jPanel4 = new Vista.Estilos.Componentes.PanelTarjeta();
        filtrar = new javax.swing.JCheckBox();
        lbNit8 = new Vista.Estilos.Componentes.Etiqueta();
        dtInicio = new datechooser.beans.DateChooserCombo();
        lbNit9 = new Vista.Estilos.Componentes.Etiqueta();
        dtFinal = new datechooser.beans.DateChooserCombo();
        chkSoloAnuladas = new javax.swing.JCheckBox();
        chkSoloFacturasElectronicas = new javax.swing.JCheckBox();
        btnFacturar = new Vista.Estilos.Componentes.BotonAccion();
        chkUnificarFacturas = new javax.swing.JCheckBox();
        pnlFormulario1 = new javax.swing.JPanel();
        jPanel5 = new javax.swing.JPanel();
        jScrollPane2 = new javax.swing.JScrollPane();
        tblProductos = new Vista.Estilos.Componentes.TablaEstilo();
        jPanel6 = new Vista.Estilos.Componentes.PanelTarjeta();
        lbNit = new Vista.Estilos.Componentes.Etiqueta();
        txtNit = new Vista.Estilos.Componentes.CampoTexto();
        lbNombre = new Vista.Estilos.Componentes.Etiqueta();
        lbDireccion = new Vista.Estilos.Componentes.Etiqueta();
        lbVendedor = new Vista.Estilos.Componentes.Etiqueta();
        txtNombre = new Vista.Estilos.Componentes.CampoTexto();
        txtDireccion = new Vista.Estilos.Componentes.CampoTexto();
        txtVendedor = new Vista.Estilos.Componentes.CampoTexto();
        lbTelefono = new Vista.Estilos.Componentes.Etiqueta();
        txtTelefono = new Vista.Estilos.Componentes.CampoTexto();
        btnBuscTerceros1 = new Vista.Estilos.Componentes.BotonAccion();
        jPanel9 = new Vista.Estilos.Componentes.PanelTarjeta();
        lbSubtotal1 = new Vista.Estilos.Componentes.Etiqueta();
        lbSubtotal2 = new Vista.Estilos.Componentes.Etiqueta();
        lbSubtotal = new Vista.Estilos.Componentes.Etiqueta();
        txtFechaFactura = new Vista.Estilos.Componentes.CampoTexto();
        txtVencimiento = new Vista.Estilos.Componentes.CampoTexto();
        txtSubTotal = new Vista.Estilos.Componentes.CampoTexto();
        lbTotalDescuento = new Vista.Estilos.Componentes.Etiqueta();
        txtTotalDescuentos = new Vista.Estilos.Componentes.CampoTexto();
        txtIva = new Vista.Estilos.Componentes.Etiqueta();
        txtIva1 = new Vista.Estilos.Componentes.Etiqueta();
        etiqTotal = new Vista.Estilos.Componentes.Etiqueta();
        txtTotal = new Vista.Estilos.Componentes.CampoTexto();
        txtTotalImpo = new Vista.Estilos.Componentes.CampoTexto();
        txtTotalIva = new Vista.Estilos.Componentes.CampoTexto();
        txtDiasPlazo1 = new Vista.Estilos.Componentes.Etiqueta();
        txtDiasPlazo = new Vista.Estilos.Componentes.CampoTexto();
        jPanel7 = new Vista.Estilos.Componentes.PanelTarjeta();
        pos = new javax.swing.JRadioButton();
        carta = new javax.swing.JRadioButton();
        mediaCarta = new javax.swing.JRadioButton();
        btnReimprimir = new Vista.Estilos.Componentes.BotonAccion();
        btnAnular = new Vista.Estilos.Componentes.BotonAccion();
        lbFacturaRelacionada = new Vista.Estilos.Componentes.Etiqueta();
        jPanel8 = new Vista.Estilos.Componentes.PanelTarjeta();
        jScrollPane4 = new javax.swing.JScrollPane();
        txtObservaciones = new javax.swing.JTextArea();
        lblDocumentoAnulado = new Vista.Estilos.Componentes.Etiqueta();

        jMenuItem1.setText("Ascendente");
        jPopupMenu1.add(jMenuItem1);

        jMenuItem2.setText("Descendente");
        jPopupMenu1.add(jMenuItem2);

        setTitle("Factura");

        jPanel3.setBackground(new java.awt.Color(251, 252, 253));

        jPanel2.setBackground(new java.awt.Color(255, 255, 255));

        tblDocumentos.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        tblDocumentos.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "FACTURA", "FACTURA", "FECHA", "NIT CLIENTE", "CLIENTE", "VENDEDOR", "TOTAL", "TERMINAL", "CONSE. MANUAL", "TIPO_FACTURA", "SELECCIONAR", "ESTADO"
            }
        ) {
            Class[] types = new Class [] {
                java.lang.Object.class, java.lang.Object.class, java.lang.Object.class, java.lang.Object.class, java.lang.Object.class, java.lang.Object.class, java.lang.Object.class, java.lang.Object.class, java.lang.Object.class, java.lang.Object.class, java.lang.Boolean.class, java.lang.Object.class
            };
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false, false, false, false, false, true, false
            };

            public Class getColumnClass(int columnIndex) {
                return types [columnIndex];
            }

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tblDocumentos.setRowHeight(24);
        tblDocumentos.getTableHeader().setReorderingAllowed(false);
        tblDocumentos.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tblDocumentosMouseClicked(evt);
            }
        });
        jScrollPane1.setViewportView(tblDocumentos);
        if (tblDocumentos.getColumnModel().getColumnCount() > 0) {
            tblDocumentos.getColumnModel().getColumn(0).setMinWidth(0);
            tblDocumentos.getColumnModel().getColumn(0).setPreferredWidth(0);
            tblDocumentos.getColumnModel().getColumn(0).setMaxWidth(0);
            tblDocumentos.getColumnModel().getColumn(1).setPreferredWidth(150);
            tblDocumentos.getColumnModel().getColumn(1).setMaxWidth(170);
            tblDocumentos.getColumnModel().getColumn(2).setMinWidth(85);
            tblDocumentos.getColumnModel().getColumn(2).setPreferredWidth(85);
            tblDocumentos.getColumnModel().getColumn(2).setMaxWidth(85);
            tblDocumentos.getColumnModel().getColumn(3).setPreferredWidth(150);
            tblDocumentos.getColumnModel().getColumn(3).setMaxWidth(170);
            tblDocumentos.getColumnModel().getColumn(6).setPreferredWidth(130);
            tblDocumentos.getColumnModel().getColumn(6).setMaxWidth(150);
            tblDocumentos.getColumnModel().getColumn(7).setMinWidth(100);
            tblDocumentos.getColumnModel().getColumn(7).setPreferredWidth(100);
            tblDocumentos.getColumnModel().getColumn(7).setMaxWidth(100);
            tblDocumentos.getColumnModel().getColumn(8).setMinWidth(130);
            tblDocumentos.getColumnModel().getColumn(8).setPreferredWidth(130);
            tblDocumentos.getColumnModel().getColumn(8).setMaxWidth(130);
            tblDocumentos.getColumnModel().getColumn(9).setMinWidth(0);
            tblDocumentos.getColumnModel().getColumn(9).setPreferredWidth(0);
            tblDocumentos.getColumnModel().getColumn(9).setMaxWidth(0);
            tblDocumentos.getColumnModel().getColumn(10).setMinWidth(0);
            tblDocumentos.getColumnModel().getColumn(10).setPreferredWidth(0);
            tblDocumentos.getColumnModel().getColumn(10).setMaxWidth(0);
            tblDocumentos.getColumnModel().getColumn(11).setMinWidth(0);
            tblDocumentos.getColumnModel().getColumn(11).setPreferredWidth(0);
            tblDocumentos.getColumnModel().getColumn(11).setMaxWidth(0);
        }

        jPanel1.setTitulo("Filtros");

        lbNit2.setFont(new java.awt.Font("Arial", 0, 16)); // NOI18N
        lbNit2.setText("Número del documento:");

        txtConsecutivo.setFont(new java.awt.Font("Century Gothic", 0, 14)); // NOI18N
        txtConsecutivo.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtConsecutivoKeyReleased(evt);
            }
        });

        lbNit3.setFont(new java.awt.Font("Arial", 0, 16)); // NOI18N
        lbNit3.setText("Cédula o Nit:");

        txtIdentificadorCliente.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        txtIdentificadorCliente.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtIdentificadorClienteKeyReleased(evt);
            }
        });

        lbNit4.setFont(new java.awt.Font("Arial", 0, 16)); // NOI18N
        lbNit4.setText("Nombre del cliente:");

        txtNombreCliente.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        txtNombreCliente.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtNombreClienteKeyReleased(evt);
            }
        });

        lbNit7.setFont(new java.awt.Font("Arial", 0, 16)); // NOI18N
        lbNit7.setText("Consecutivo manual:");

        txtConseManual.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        txtConseManual.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtConseManualKeyReleased(evt);
            }
        });

        lbModulo.setFont(new java.awt.Font("Arial", 0, 16)); // NOI18N
        lbModulo.setText("Módulo:");

        cmbModulo.setFont(new java.awt.Font("Century Gothic", 0, 14)); // NOI18N
        cmbModulo.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "VENTAS", "COMPRAS", "INVENTARIO", "TESORERÍA", "CARTERA" }));
        cmbModulo.addItemListener(new java.awt.event.ItemListener() {
            public void itemStateChanged(java.awt.event.ItemEvent evt) {
                cmbModuloItemStateChanged(evt);
            }
        });

        lbNit6.setFont(new java.awt.Font("Arial", 0, 16)); // NOI18N
        lbNit6.setText("Tipo de documento:");

        cmbTipoDocumento.setFont(new java.awt.Font("Century Gothic", 0, 14)); // NOI18N
        cmbTipoDocumento.addItemListener(new java.awt.event.ItemListener() {
            public void itemStateChanged(java.awt.event.ItemEvent evt) {
                cmbTipoDocumentoItemStateChanged(evt);
            }
        });

        lbNit10.setFont(new java.awt.Font("Arial", 0, 16)); // NOI18N
        lbNit10.setText("Estado del documento:");

        cmbEstadoDocumento.setFont(new java.awt.Font("Century Gothic", 0, 14)); // NOI18N
        cmbEstadoDocumento.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "REALIZADA", "PENDIENTE" }));
        cmbEstadoDocumento.addItemListener(new java.awt.event.ItemListener() {
            public void itemStateChanged(java.awt.event.ItemEvent evt) {
                cmbEstadoDocumentoItemStateChanged(evt);
            }
        });


        filtrar.setBackground(new java.awt.Color(255, 255, 255));
        filtrar.setFont(new java.awt.Font("Arial", 1, 14)); // NOI18N
        filtrar.setText("¿Desea aplicar el filtro por rango de fecha?");
        filtrar.addItemListener(new java.awt.event.ItemListener() {
            public void itemStateChanged(java.awt.event.ItemEvent evt) {
                filtrarItemStateChanged(evt);
            }
        });

        lbNit8.setFont(new java.awt.Font("Arial", 0, 16)); // NOI18N
        lbNit8.setText("Fecha inicial:");

        dtInicio.setFieldFont(new java.awt.Font("Tahoma", java.awt.Font.PLAIN, 12));
        dtInicio.addCommitListener(new datechooser.events.CommitListener() {
            public void onCommit(datechooser.events.CommitEvent evt) {
                dtInicioOnCommit(evt);
            }
        });

        lbNit9.setFont(new java.awt.Font("Arial", 0, 16)); // NOI18N
        lbNit9.setText("Fecha final:");

        dtFinal.setFieldFont(new java.awt.Font("Tahoma", java.awt.Font.PLAIN, 12));
        dtFinal.addCommitListener(new datechooser.events.CommitListener() {
            public void onCommit(datechooser.events.CommitEvent evt) {
                dtFinalOnCommit(evt);
            }
        });

        chkSoloAnuladas.setBackground(new java.awt.Color(255, 255, 255));
        chkSoloAnuladas.setFont(new java.awt.Font("Arial", 1, 14)); // NOI18N
        chkSoloAnuladas.setText("¿Ver solo anulados?");
        chkSoloAnuladas.addItemListener(new java.awt.event.ItemListener() {
            public void itemStateChanged(java.awt.event.ItemEvent evt) {
                chkSoloAnuladasItemStateChanged(evt);
            }
        });

        chkSoloFacturasElectronicas.setBackground(new java.awt.Color(255, 255, 255));
        chkSoloFacturasElectronicas.setFont(new java.awt.Font("Arial", 1, 14)); // NOI18N
        chkSoloFacturasElectronicas.setText("¿Ver solo facturas electrónicas?");
        chkSoloFacturasElectronicas.addItemListener(new java.awt.event.ItemListener() {
            public void itemStateChanged(java.awt.event.ItemEvent evt) {
                chkSoloFacturasElectronicasItemStateChanged(evt);
            }
        });

        javax.swing.GroupLayout jPanel4Layout = new javax.swing.GroupLayout(jPanel4);
        jPanel4.setLayout(jPanel4Layout);
        jPanel4Layout.setHorizontalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addGap(10, 10, 10)
                .addComponent(filtrar)
                .addGap(18, 18, 18)
                .addComponent(lbNit8)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(dtInicio, javax.swing.GroupLayout.PREFERRED_SIZE, 118, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(23, 23, 23)
                .addComponent(lbNit9, javax.swing.GroupLayout.PREFERRED_SIZE, 89, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(dtFinal, javax.swing.GroupLayout.PREFERRED_SIZE, 111, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(39, 39, 39)
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(chkSoloFacturasElectronicas)
                    .addComponent(chkSoloAnuladas))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel4Layout.setVerticalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addGap(10, 10, 10)
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(chkSoloAnuladas, javax.swing.GroupLayout.PREFERRED_SIZE, 25, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                        .addComponent(dtFinal, javax.swing.GroupLayout.PREFERRED_SIZE, 0, Short.MAX_VALUE)
                        .addComponent(lbNit9, javax.swing.GroupLayout.PREFERRED_SIZE, 25, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                        .addComponent(dtInicio, javax.swing.GroupLayout.PREFERRED_SIZE, 0, Short.MAX_VALUE)
                        .addComponent(lbNit8, javax.swing.GroupLayout.PREFERRED_SIZE, 25, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(filtrar, javax.swing.GroupLayout.PREFERRED_SIZE, 25, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(chkSoloFacturasElectronicas, javax.swing.GroupLayout.PREFERRED_SIZE, 25, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
        );

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jPanel4, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(lbNit2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(lbNit10, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(lbModulo, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(lbNit6))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(cmbModulo, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(cmbTipoDocumento, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(cmbEstadoDocumento, 0, 200, Short.MAX_VALUE)
                            .addComponent(txtConsecutivo))
                        .addGap(27, 27, 27)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(lbNit7, javax.swing.GroupLayout.DEFAULT_SIZE, 159, Short.MAX_VALUE)
                            .addComponent(lbNit4, javax.swing.GroupLayout.DEFAULT_SIZE, 190, Short.MAX_VALUE)
                            .addComponent(lbNit3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(txtIdentificadorCliente, javax.swing.GroupLayout.PREFERRED_SIZE, 133, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(txtConseManual, javax.swing.GroupLayout.PREFERRED_SIZE, 133, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(txtNombreCliente, javax.swing.GroupLayout.PREFERRED_SIZE, 559, javax.swing.GroupLayout.PREFERRED_SIZE))))
                .addContainerGap(29, Short.MAX_VALUE))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                .addGap(6, 6, 6)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(cmbModulo, javax.swing.GroupLayout.PREFERRED_SIZE, 24, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lbModulo, javax.swing.GroupLayout.PREFERRED_SIZE, 24, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(2, 2, 2)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(cmbEstadoDocumento, javax.swing.GroupLayout.PREFERRED_SIZE, 24, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(lbNit10, javax.swing.GroupLayout.PREFERRED_SIZE, 24, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(2, 2, 2)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                .addComponent(cmbTipoDocumento, javax.swing.GroupLayout.PREFERRED_SIZE, 24, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addComponent(lbNit4, javax.swing.GroupLayout.PREFERRED_SIZE, 24, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addComponent(txtNombreCliente, javax.swing.GroupLayout.PREFERRED_SIZE, 24, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addComponent(lbNit6, javax.swing.GroupLayout.PREFERRED_SIZE, 24, javax.swing.GroupLayout.PREFERRED_SIZE)))
                    .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(lbNit3, javax.swing.GroupLayout.PREFERRED_SIZE, 24, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(txtIdentificadorCliente, javax.swing.GroupLayout.DEFAULT_SIZE, 24, Short.MAX_VALUE)))
                .addGap(1, 1, 1)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                    .addComponent(txtConsecutivo, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.PREFERRED_SIZE, 24, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lbNit2, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.PREFERRED_SIZE, 24, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(javax.swing.GroupLayout.Alignment.LEADING, jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(lbNit7, javax.swing.GroupLayout.DEFAULT_SIZE, 24, Short.MAX_VALUE)
                        .addComponent(txtConseManual, javax.swing.GroupLayout.PREFERRED_SIZE, 24, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jPanel4, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(5, 5, 5))
        );

        btnFacturar.setText("PASAR A FACTURA");
        btnFacturar.setToolTipText("Ctrl+G");
        btnFacturar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnFacturarActionPerformed(evt);
            }
        });

        chkUnificarFacturas.setFont(new java.awt.Font("Tahoma", 0, 17)); // NOI18N
        chkUnificarFacturas.setText("Unificar factura para documentos del mismo cliente");

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGap(10, 10, 10)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jScrollPane1, javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(jPanel1, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(10, 10, 10))
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel2Layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(chkUnificarFacturas, javax.swing.GroupLayout.PREFERRED_SIZE, 418, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(btnFacturar, javax.swing.GroupLayout.PREFERRED_SIZE, 141, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 262, Short.MAX_VALUE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnFacturar, javax.swing.GroupLayout.PREFERRED_SIZE, 46, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(chkUnificarFacturas, javax.swing.GroupLayout.PREFERRED_SIZE, 46, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap())
        );

        tapPanel.addTab("Listado de documentos", jPanel2);

        pnlFormulario1.setBackground(new java.awt.Color(255, 255, 255));

        jPanel5.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                jPanel5MouseEntered(evt);
            }
        });
        jPanel5.addMouseMotionListener(new java.awt.event.MouseMotionAdapter() {
            public void mouseMoved(java.awt.event.MouseEvent evt) {
                jPanel5MouseMoved(evt);
            }
        });
        jPanel5.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusGained(java.awt.event.FocusEvent evt) {
                jPanel5FocusGained(evt);
            }
        });
        jPanel5.setBackground(new java.awt.Color(255, 255, 255));
        jPanel5.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        tblProductos.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        tblProductos.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {

            }
        ));
        tblProductos.setRowHeight(24);
        tblProductos.getTableHeader().setReorderingAllowed(false);
        jScrollPane2.setViewportView(tblProductos);

        jPanel6.setTitulo("Información del cliente");

        lbNit.setFont(new java.awt.Font("Arial", 0, 16)); // NOI18N
        lbNit.setText("CC/Nit:");

        txtNit.setEditable(false);
        txtNit.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        txtNit.setName("CC/NIT"); // NOI18N
        txtNit.setSelectionColor(new java.awt.Color(0, 0, 0));
        txtNit.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtNitKeyReleased(evt);
            }
        });

        lbNombre.setFont(new java.awt.Font("Arial", 0, 16)); // NOI18N
        lbNombre.setText("Nombre:");

        lbDireccion.setFont(new java.awt.Font("Arial", 0, 16)); // NOI18N
        lbDireccion.setText("Dirección:");

        lbVendedor.setFont(new java.awt.Font("Arial", 0, 16)); // NOI18N
        lbVendedor.setText("Vendedor:");

        txtNombre.setEditable(false);
        txtNombre.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        txtNombre.setName("Nombre"); // NOI18N
        txtNombre.setSelectionColor(new java.awt.Color(0, 0, 0));

        txtDireccion.setEditable(false);
        txtDireccion.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        txtDireccion.setName("Direccion"); // NOI18N
        txtDireccion.setSelectionColor(new java.awt.Color(0, 0, 0));

        txtVendedor.setEditable(false);
        txtVendedor.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        txtVendedor.setName("Vendedor"); // NOI18N
        txtVendedor.setSelectionColor(new java.awt.Color(0, 0, 0));

        lbTelefono.setFont(new java.awt.Font("Arial", 0, 16)); // NOI18N
        lbTelefono.setText("Telefono:");

        txtTelefono.setEditable(false);
        txtTelefono.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        txtTelefono.setName("Telefono"); // NOI18N
        txtTelefono.setSelectionColor(new java.awt.Color(0, 0, 0));

        btnBuscTerceros1.setText("REGRESAR AL LISTADO");
        btnBuscTerceros1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnBuscTerceros1ActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel6Layout = new javax.swing.GroupLayout(jPanel6);
        jPanel6.setLayout(jPanel6Layout);
        jPanel6Layout.setHorizontalGroup(
            jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel6Layout.createSequentialGroup()
                .addGap(5, 5, 5)
                .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel6Layout.createSequentialGroup()
                        .addComponent(btnBuscTerceros1, javax.swing.GroupLayout.PREFERRED_SIZE, 230, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addGroup(jPanel6Layout.createSequentialGroup()
                        .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(lbNombre, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(lbDireccion, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(lbVendedor, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(lbNit, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                        .addGap(10, 10, 10)
                        .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel6Layout.createSequentialGroup()
                                .addComponent(txtNit, javax.swing.GroupLayout.PREFERRED_SIZE, 113, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addComponent(lbTelefono)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(txtTelefono, javax.swing.GroupLayout.DEFAULT_SIZE, 138, Short.MAX_VALUE))
                            .addComponent(txtDireccion)
                            .addComponent(txtNombre)
                            .addComponent(txtVendedor, javax.swing.GroupLayout.Alignment.TRAILING))
                        .addGap(5, 5, 5))))
        );
        jPanel6Layout.setVerticalGroup(
            jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel6Layout.createSequentialGroup()
                .addGap(19, 19, 19)
                .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(lbNit, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(txtNit)
                    .addComponent(txtTelefono, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lbTelefono, javax.swing.GroupLayout.PREFERRED_SIZE, 22, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(3, 3, 3)
                .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lbNombre)
                    .addComponent(txtNombre, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(3, 3, 3)
                .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(txtDireccion)
                    .addComponent(lbDireccion, javax.swing.GroupLayout.PREFERRED_SIZE, 25, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(3, 3, 3)
                .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(lbVendedor, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(txtVendedor, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(btnBuscTerceros1, javax.swing.GroupLayout.PREFERRED_SIZE, 49, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(8, 8, 8))
        );

        jPanel9.setTitulo("Información del documento");

        lbSubtotal1.setFont(new java.awt.Font("Arial", 0, 16)); // NOI18N
        lbSubtotal1.setText("Fecha factura:");

        lbSubtotal2.setFont(new java.awt.Font("Arial", 0, 16)); // NOI18N
        lbSubtotal2.setText("Vencimiento:");

        lbSubtotal.setFont(new java.awt.Font("Arial", 0, 16)); // NOI18N
        lbSubtotal.setText("Subtotal sin IVA:");

        txtFechaFactura.setEditable(false);
        txtFechaFactura.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N

        txtVencimiento.setEditable(false);
        txtVencimiento.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N

        txtSubTotal.setEditable(false);
        txtSubTotal.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        txtSubTotal.setText("0");
        txtSubTotal.setSelectionColor(new java.awt.Color(0, 0, 0));

        lbTotalDescuento.setFont(new java.awt.Font("Arial", 0, 16)); // NOI18N
        lbTotalDescuento.setText("Total descuentos:");

        txtTotalDescuentos.setEditable(false);
        txtTotalDescuentos.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        txtTotalDescuentos.setText("0");
        txtTotalDescuentos.setSelectionColor(new java.awt.Color(0, 0, 0));

        txtIva.setFont(new java.awt.Font("Arial", 0, 16)); // NOI18N
        txtIva.setText("IVA:");

        txtIva1.setFont(new java.awt.Font("Arial", 0, 16)); // NOI18N
        txtIva1.setText("Impoconsumo:");

        etiqTotal.setFont(new java.awt.Font("Arial", 0, 16)); // NOI18N
        etiqTotal.setText("Total:");

        txtTotal.setEditable(false);
        txtTotal.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        txtTotal.setText("0");
        txtTotal.setSelectionColor(new java.awt.Color(0, 0, 0));

        txtTotalImpo.setEditable(false);
        txtTotalImpo.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        txtTotalImpo.setText("0");
        txtTotalImpo.setSelectionColor(new java.awt.Color(0, 0, 0));

        txtTotalIva.setEditable(false);
        txtTotalIva.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        txtTotalIva.setText("0");
        txtTotalIva.setSelectionColor(new java.awt.Color(0, 0, 0));

        txtDiasPlazo1.setFont(new java.awt.Font("Arial", 0, 16)); // NOI18N
        txtDiasPlazo1.setText("Días de plazo:");

        txtDiasPlazo.setEditable(false);
        txtDiasPlazo.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        txtDiasPlazo.setName("Plazo"); // NOI18N
        txtDiasPlazo.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtDiasPlazoKeyReleased(evt);
            }
            public void keyTyped(java.awt.event.KeyEvent evt) {
                txtDiasPlazoKeyTyped(evt);
            }
        });

        javax.swing.GroupLayout jPanel9Layout = new javax.swing.GroupLayout(jPanel9);
        jPanel9.setLayout(jPanel9Layout);
        jPanel9Layout.setHorizontalGroup(
            jPanel9Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel9Layout.createSequentialGroup()
                .addGap(5, 5, 5)
                .addGroup(jPanel9Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(lbSubtotal1, javax.swing.GroupLayout.DEFAULT_SIZE, 124, Short.MAX_VALUE)
                    .addComponent(lbSubtotal2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(txtDiasPlazo1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(lbSubtotal, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(lbTotalDescuento, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(txtIva, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(txtIva1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(etiqTotal, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(23, 23, 23)
                .addGroup(jPanel9Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(txtFechaFactura, javax.swing.GroupLayout.DEFAULT_SIZE, 128, Short.MAX_VALUE)
                    .addComponent(txtVencimiento, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(txtDiasPlazo, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(txtSubTotal, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(txtTotalDescuentos, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(txtTotalIva, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(txtTotalImpo, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(txtTotal, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(5, 5, 5))
        );
        jPanel9Layout.setVerticalGroup(
            jPanel9Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel9Layout.createSequentialGroup()
                .addGap(5, 5, 5)
                .addGroup(jPanel9Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(lbSubtotal1, javax.swing.GroupLayout.DEFAULT_SIZE, 25, Short.MAX_VALUE)
                    .addComponent(txtFechaFactura, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(1, 1, 1)
                .addGroup(jPanel9Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(lbSubtotal2, javax.swing.GroupLayout.DEFAULT_SIZE, 25, Short.MAX_VALUE)
                    .addComponent(txtVencimiento, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(1, 1, 1)
                .addGroup(jPanel9Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(txtDiasPlazo1, javax.swing.GroupLayout.DEFAULT_SIZE, 25, Short.MAX_VALUE)
                    .addComponent(txtDiasPlazo, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(1, 1, 1)
                .addGroup(jPanel9Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(lbSubtotal, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(txtSubTotal))
                .addGap(1, 1, 1)
                .addGroup(jPanel9Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(txtTotalDescuentos)
                    .addComponent(lbTotalDescuento, javax.swing.GroupLayout.PREFERRED_SIZE, 25, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(1, 1, 1)
                .addGroup(jPanel9Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(txtTotalIva)
                    .addComponent(txtIva, javax.swing.GroupLayout.PREFERRED_SIZE, 25, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(1, 1, 1)
                .addGroup(jPanel9Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txtTotalImpo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtIva1, javax.swing.GroupLayout.PREFERRED_SIZE, 25, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(1, 1, 1)
                .addGroup(jPanel9Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(etiqTotal, javax.swing.GroupLayout.PREFERRED_SIZE, 25, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtTotal, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(3, 3, 3))
        );

        jPanel7.setTitulo("Reimpresión");

        pos.setBackground(new java.awt.Color(255, 255, 255));
        buttonGroup1.add(pos);
        pos.setFont(new java.awt.Font("Arial", 0, 12)); // NOI18N
        pos.setText("POS");
        pos.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                posActionPerformed(evt);
            }
        });

        carta.setBackground(new java.awt.Color(255, 255, 255));
        buttonGroup1.add(carta);
        carta.setFont(new java.awt.Font("Arial", 0, 12)); // NOI18N
        carta.setText("CARTA");
        carta.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cartaActionPerformed(evt);
            }
        });

        mediaCarta.setBackground(new java.awt.Color(255, 255, 255));
        buttonGroup1.add(mediaCarta);
        mediaCarta.setFont(new java.awt.Font("Arial", 0, 12)); // NOI18N
        mediaCarta.setSelected(true);
        mediaCarta.setText("MEDIA CARTA");
        mediaCarta.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                mediaCartaActionPerformed(evt);
            }
        });

        btnReimprimir.setText("REIMPRIMIR");
        btnReimprimir.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnReimprimirActionPerformed(evt);
            }
        });

        btnAnular.setText("ANULAR ");
        btnAnular.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnAnularActionPerformed(evt);
            }
        });

        lbFacturaRelacionada.setBackground(new java.awt.Color(204, 255, 204));
        lbFacturaRelacionada.setFont(new java.awt.Font("Arial", 1, 14)); // NOI18N
        lbFacturaRelacionada.setText("TEXTO");
        lbFacturaRelacionada.setOpaque(true);

        javax.swing.GroupLayout jPanel7Layout = new javax.swing.GroupLayout(jPanel7);
        jPanel7.setLayout(jPanel7Layout);
        jPanel7Layout.setHorizontalGroup(
            jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel7Layout.createSequentialGroup()
                .addGap(5, 5, 5)
                .addGroup(jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                    .addComponent(btnReimprimir, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(jPanel7Layout.createSequentialGroup()
                        .addComponent(pos)
                        .addGap(18, 18, 18)
                        .addComponent(carta, javax.swing.GroupLayout.PREFERRED_SIZE, 73, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(10, 10, 10)
                .addGroup(jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel7Layout.createSequentialGroup()
                        .addComponent(mediaCarta)
                        .addGap(115, 115, 115))
                    .addGroup(jPanel7Layout.createSequentialGroup()
                        .addComponent(btnAnular, javax.swing.GroupLayout.DEFAULT_SIZE, 116, Short.MAX_VALUE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(lbFacturaRelacionada, javax.swing.GroupLayout.DEFAULT_SIZE, 80, Short.MAX_VALUE)
                        .addGap(28, 28, 28))))
        );
        jPanel7Layout.setVerticalGroup(
            jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel7Layout.createSequentialGroup()
                .addGap(6, 6, 6)
                .addGroup(jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(pos)
                    .addComponent(carta)
                    .addComponent(mediaCarta))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(lbFacturaRelacionada, javax.swing.GroupLayout.DEFAULT_SIZE, 55, Short.MAX_VALUE)
                    .addComponent(btnAnular, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(btnReimprimir, javax.swing.GroupLayout.DEFAULT_SIZE, 55, Short.MAX_VALUE))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        jPanel8.setTitulo("Observaciones del documento");

        txtObservaciones.setColumns(20);
        txtObservaciones.setLineWrap(true);
        txtObservaciones.setRows(3);
        txtObservaciones.setText("\n");
        txtObservaciones.setDisabledTextColor(new java.awt.Color(0, 0, 0));
        txtObservaciones.setEnabled(false);
        jScrollPane4.setViewportView(txtObservaciones);

        javax.swing.GroupLayout jPanel8Layout = new javax.swing.GroupLayout(jPanel8);
        jPanel8.setLayout(jPanel8Layout);
        jPanel8Layout.setHorizontalGroup(
            jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel8Layout.createSequentialGroup()
                .addGap(5, 5, 5)
                .addComponent(jScrollPane4)
                .addGap(10, 10, 10))
        );
        jPanel8Layout.setVerticalGroup(
            jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel8Layout.createSequentialGroup()
                .addComponent(jScrollPane4)
                .addGap(5, 5, 5))
        );

        lblDocumentoAnulado.setBackground(new java.awt.Color(241, 148, 138));
        lblDocumentoAnulado.setFont(new java.awt.Font("Arial", 1, 16)); // NOI18N
        lblDocumentoAnulado.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblDocumentoAnulado.setText("EL DOCUMENTO SE ENCUENTRA ANULADO");
        lblDocumentoAnulado.setOpaque(true);

        javax.swing.GroupLayout pnlFormulario1Layout = new javax.swing.GroupLayout(pnlFormulario1);
        pnlFormulario1.setLayout(pnlFormulario1Layout);
        pnlFormulario1Layout.setHorizontalGroup(
            pnlFormulario1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlFormulario1Layout.createSequentialGroup()
                .addComponent(jPanel5, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(pnlFormulario1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblDocumentoAnulado, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(pnlFormulario1Layout.createSequentialGroup()
                        .addComponent(jPanel6, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(5, 5, 5)
                        .addComponent(jPanel9, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(5, 5, 5)
                        .addGroup(pnlFormulario1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(pnlFormulario1Layout.createSequentialGroup()
                                .addComponent(jPanel7, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 11, Short.MAX_VALUE))
                            .addComponent(jPanel8, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
                    .addComponent(jScrollPane2))
                .addGap(10, 10, 10))
        );
        pnlFormulario1Layout.setVerticalGroup(
            pnlFormulario1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlFormulario1Layout.createSequentialGroup()
                .addComponent(lblDocumentoAnulado, javax.swing.GroupLayout.PREFERRED_SIZE, 33, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(5, 5, 5)
                .addGroup(pnlFormulario1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jPanel5, javax.swing.GroupLayout.PREFERRED_SIZE, 17, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(pnlFormulario1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                        .addComponent(jPanel9, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(jPanel6, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addGroup(pnlFormulario1Layout.createSequentialGroup()
                            .addComponent(jPanel7, javax.swing.GroupLayout.PREFERRED_SIZE, 120, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGap(3, 3, 3)
                            .addComponent(jPanel8, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane2, javax.swing.GroupLayout.DEFAULT_SIZE, 245, Short.MAX_VALUE)
                .addContainerGap())
        );

        tapPanel.addTab("Vista Previa", pnlFormulario1);

        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addGap(5, 5, 5)
                .addComponent(tapPanel)
                .addGap(10, 10, 10))
        );
        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addGap(10, 10, 10)
                .addComponent(tapPanel)
                .addGap(5, 5, 5))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(jPanel3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(4, 4, 4))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void posActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_posActionPerformed

    }//GEN-LAST:event_posActionPerformed

    private void cartaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cartaActionPerformed

    }//GEN-LAST:event_cartaActionPerformed

    private void mediaCartaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_mediaCartaActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_mediaCartaActionPerformed

    private void txtNombreClienteKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtNombreClienteKeyReleased
        modeloTablaDocumentos = (DefaultTableModel) tblDocumentos.getModel();
        modeloOrdenado = new TableRowSorter<>(modeloTablaDocumentos);
        tblDocumentos.setRowSorter(modeloOrdenado);

        modeloOrdenado.setRowFilter(RowFilter.regexFilter("(?i)" + txtNombreCliente.getText(), 4));
    }//GEN-LAST:event_txtNombreClienteKeyReleased

    private void txtIdentificadorClienteKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtIdentificadorClienteKeyReleased
        modeloOrdenado.setRowFilter(RowFilter.regexFilter("(?i)" + txtIdentificadorCliente.getText(), 3));
    }//GEN-LAST:event_txtIdentificadorClienteKeyReleased

    private void txtConsecutivoKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtConsecutivoKeyReleased
        modeloOrdenado.setRowFilter(RowFilter.regexFilter("(?i)" + txtConsecutivo.getText(), 1));
        txtNombreCliente.setText("");
        txtIdentificadorCliente.setText("");
        txtConseManual.setText("");

        try {
            int i;
            for (i = 0; i < tblDocumentos.getRowCount(); i++) {
                if (cmbTipoDocumento.getSelectedItem().equals("FACTURA")) {
                    if (tblDocumentos.getValueAt(i, posicionFact).equals("FACT-" + txtConsecutivo.getText())) {
                        tblDocumentos.setColumnSelectionInterval(0, 0);
                        tblDocumentos.setRowSelectionInterval(i, i);
                        tblDocumentos.getSelectionModel().setSelectionInterval(i, i);
                        tblDocumentos.scrollRectToVisible(new Rectangle(tblDocumentos.getCellRect(i, 0, true)));
                        break;
                    }
                } else if (cmbTipoDocumento.getSelectedItem().equals("PLAN SEPARE")) {
                    if (tblDocumentos.getValueAt(i, posicionFact).equals("SEPARE-" + txtConsecutivo.getText())) {
                        tblDocumentos.setColumnSelectionInterval(0, 0);
                        tblDocumentos.setRowSelectionInterval(i, i);
                        tblDocumentos.getSelectionModel().setSelectionInterval(i, i);
                        tblDocumentos.scrollRectToVisible(new Rectangle(tblDocumentos.getCellRect(i, 0, true)));
                        break;
                    }
                }
            }

            if (evt.getKeyCode() == KeyEvent.VK_ENTER) {
                verInformacionDetalladaDocumento();
            }
        } catch (Exception e) {

        }
    }//GEN-LAST:event_txtConsecutivoKeyReleased

    private void txtConseManualKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtConseManualKeyReleased
        modeloOrdenado.setRowFilter(RowFilter.regexFilter("(?i)" + txtConseManual.getText(), 8));
        txtNombreCliente.setText("");
        txtIdentificadorCliente.setText("");
        txtConsecutivo.setText("");
    }//GEN-LAST:event_txtConseManualKeyReleased

    private void jPanel5MouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jPanel5MouseEntered

    }//GEN-LAST:event_jPanel5MouseEntered

    private void jPanel5MouseMoved(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jPanel5MouseMoved

    }//GEN-LAST:event_jPanel5MouseMoved

    private void jPanel5FocusGained(java.awt.event.FocusEvent evt) {//GEN-FIRST:event_jPanel5FocusGained

    }//GEN-LAST:event_jPanel5FocusGained

    private void btnReimprimirActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnReimprimirActionPerformed
        boolean esRestaurante = instancias.getConfiguraciones().isRestaurante();

        boolean usaTurno = DatosMaestra.isTurnoActivo();
        boolean usaSegundoNumeroFactura = DatosMaestra.isConsecutivoAdicional();

        String titulo = "";
        if (esRestaurante && usaTurno) {
            titulo = "Turno";
        } else if (!esRestaurante && usaSegundoNumeroFactura) {
            titulo = "Otro consecutivo";
        }

        String encabezado = datosDocumento.isEsAnulado() ? "Reimpresión (Anulada)" : "Reimpresión";
        String impresoraEstablecida = obtenerImpresoraEstablecida();

        String tipoImpresion = obtenerTipoImpresion();
        String informacionLegal = instancias.getLegal() == null ? "" : instancias.getLegal();
        String pieDePagina = instancias.getPie() == null ? "" : instancias.getPie();

        String tipoOpcion = cmbTipoDocumento.getSelectedItem().toString();
        switch (tipoOpcion) {
            case "FACTURA":
            case "NOTA DÉBITO": {
                String prefijoPorDocumento = tipoOpcion.equals("FACTURA") ? "FACT-" : "ND-";
                String documento = prefijoPorDocumento + NUMERO_DOCUMENTO_SELECCIONADO;
                
                Boolean notaDebito = cmbTipoDocumento.getSelectedItem().equals("NOTA DÉBITO");

                new GeneradorReporteFactura(instancias).ver_Factura(txtObservaciones.getText(), infoEmpresa, informacionLegal, encabezado, pieDePagina, tipoImpresion,
                        documento, false, titulo, impresoraEstablecida, notaDebito);

                if (!notaDebito) {
                    String contratoCredito = instancias.getSql().getContratoCreditoFactura(documento);
                    if (!contratoCredito.isEmpty() && ControladorAlertas.option("¿Imprimir aprobación de crédito?")) {
                        new Impresiones.ImpresionesCreditos.GeneradorReporteCredito(instancias).verCredito(contratoCredito, carta.isSelected());
                    }
                }
                break;
            }

            case "PLAN SEPARE":
                reimprimirDocumento(TipoDocumento.PLAN_SEPARE, "SEPARE-" + NUMERO_DOCUMENTO_SELECCIONADO, instancias.getInformacionEmpresa(),
                        informacionLegal, pieDePagina, encabezado, tipoImpresion, impresoraEstablecida);
                break;

            case "COTIZACIÓN":
                reimprimirDocumento(TipoDocumento.COTIZACION, "COTI-" + NUMERO_DOCUMENTO_SELECCIONADO, instancias.getInformacionEmpresa(),
                        informacionLegal, pieDePagina, encabezado, tipoImpresion, impresoraEstablecida);
                break;

            case "PEDIDOS":
                reimprimirDocumento(TipoDocumento.PEDIDO, "PEDIDO-" + NUMERO_DOCUMENTO_SELECCIONADO, instancias.getInformacionEmpresa(),
                        informacionLegal, pieDePagina, encabezado, tipoImpresion, impresoraEstablecida);
                break;

            case "ORDEN DE SERVICIO":
                reimprimirDocumento(TipoDocumento.ORDER_SERVICIO, "OSERV-" + NUMERO_DOCUMENTO_SELECCIONADO, instancias.getInformacionEmpresa(),
                        informacionLegal, pieDePagina, encabezado, tipoImpresion, impresoraEstablecida);
                break;

            case TIPO_COMPRA:
            case TIPO_ORDEN_COMPRA:
                reimprimirCompra();
                break;

            case TIPO_AJUSTE:
            case TIPO_ARMADO:
            case TIPO_EGRESO:
            case TIPO_ABONO:
            case TIPO_PAGO:
                reimprimirMovimiento();
                break;

            default:
        }
    }//GEN-LAST:event_btnReimprimirActionPerformed

    private void reimprimirCompra() {
        if (datosDocumento.isEsAnulado()) {
            ControladorAlertas.alert("El documento se encuentra anulado");
            return;
        }

        String documento = datosDocumento.getIdentificadorFactura();
        String tipoProceso = tipoProcesoCompraSeleccionada();
        String formato = pos.isSelected() ? GeneradorReporteIngreso.FORMATO_POS
                : mediaCarta.isSelected() ? GeneradorReporteIngreso.FORMATO_MEDIA_CARTA : GeneradorReporteIngreso.FORMATO_CARTA;
        new GeneradorReporteIngreso(instancias).verIngreso(documento, tipoProceso, formato);

        if (!esOrdenCompraSeleccionada() && instancias.getConfiguraciones().isProductosDetallados()) {
            new GeneradorReporteProducto(instancias).verIngresoDetalle(documento);
        }
    }

    private void anularCompraSeleccionada() {
        String documento = datosDocumento.getIdentificadorFactura();
        ServicioAnulacionCompras servicio = new ServicioAnulacionCompras(instancias);

        if (servicio.estaAnulado(documento)) {
            ControladorAlertas.alert("El documento se encuentra anulado");
            return;
        }

        boolean ordenCompra = esOrdenCompraSeleccionada();
        if (!ControladorAlertas.option(ordenCompra ? "¿Anular esta orden de compra?" : "¿Anular esta compra?")) {
            return;
        }

        boolean anulado = ordenCompra ? servicio.anularOrdenCompra(documento) : servicio.anularCompra(documento);
        if (anulado) {
            tapPanel.setSelectedIndex(0);
            actualizarTablaDocumentos();
        }
    }

    private void reimprimirDocumento(TipoDocumento tipo, String documento, String informacionEmpresa, String informacionLegal,
            String pieDePagina, String encabezado, String nombreReporte, String impresora) {
        DatosImpresionFactura datos = new DatosImpresionFactura()
                .setTipoDocumento(tipo)
                .setFactura(documento)
                .setNombreReporte(nombreReporte)
                .setImpresora(impresora)
                .setInformacionEmpresa(informacionEmpresa)
                .setObservaciones(txtObservaciones.getText())
                .setLegal(informacionLegal)
                .setPie(pieDePagina);
        new GeneradorReporteFactura(instancias).imprimirFactura(datos, encabezado, false);
    }

    private void tblDocumentosMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tblDocumentosMouseClicked
        Object tipoSeleccionado = cmbTipoDocumento.getSelectedItem();
        if (tipoSeleccionado != null) {
            String tipo = tipoSeleccionado.toString();
            String prefijo = Constantes.obtenerListadoPrefijosDocumento().get(tipo);

            if (prefijo != null && tblDocumentos.getSelectedRow() != -1) {
                String valor = (String) tblDocumentos.getValueAt(tblDocumentos.getSelectedRow(), posicionFact);
                txtConsecutivo.setText(valor.replaceFirst("^" + prefijo, ""));
            }
        }

        if (evt.getClickCount() == 2 && tblDocumentos.getSelectedColumn() != 9 && tblDocumentos.getSelectedColumn() != 10) {
            verInformacionDetalladaDocumento();
        }
    }//GEN-LAST:event_tblDocumentosMouseClicked

    private void cmbModuloItemStateChanged(java.awt.event.ItemEvent evt) {//GEN-FIRST:event_cmbModuloItemStateChanged
        if (recargandoFiltros || evt.getStateChange() != java.awt.event.ItemEvent.SELECTED) {
            return;
        }

        recargarFiltrosDocumento();
        actualizarAccionesDocumentosPendientes();
        actualizarTablaDocumentos();
    }//GEN-LAST:event_cmbModuloItemStateChanged

    private void cmbTipoDocumentoItemStateChanged(java.awt.event.ItemEvent evt) {//GEN-FIRST:event_cmbTipoDocumentoItemStateChanged
        if (recargandoFiltros || evt.getStateChange() != java.awt.event.ItemEvent.SELECTED) {
            return;
        }

        aplicarTitulosDocumento();
        actualizarAccionesDocumentosPendientes();
        actualizarTablaDocumentos();
    }//GEN-LAST:event_cmbTipoDocumentoItemStateChanged

    private void actualizarAccionesDocumentosPendientes() {
        Object tipo = cmbTipoDocumento.getSelectedItem();
        boolean pendiente = EstadosTipoDocumento.PENDIENTE.getNombre().equals(cmbEstadoDocumento.getSelectedItem());

        if (esOrdenCompraSeleccionada()) {
            mostrarOInactivarCamposDocumentosFactura(pendiente && puedeVerCompras());
            chkUnificarFacturas.setVisible(false);
            btnFacturar.setText("PASAR A COMPRA");
            return;
        }

        btnFacturar.setText("PASAR A FACTURA");
        if (tipo == null || "PLAN SEPARE".equals(tipo.toString()) || esCompraSeleccionada() || esMovimientoSeleccionado()) {
            mostrarOInactivarCamposDocumentosFactura(false);
        } else {
            mostrarOInactivarCamposDocumentosFactura(pendiente);
        }
    }

    private void pasarOrdenCompraACompra() {
        List<DocumentoSeleccionado> seleccionados = recolectarDocumentosSeleccionados();
        if (seleccionados.size() != 1) {
            ControladorAlertas.alert("Seleccione una sola orden de compra. Cada compra corresponde a una factura del proveedor.");
            return;
        }

        if (!puedeVerCompras() || instancias.getIngresoContenedor() == null) {
            ControladorAlertas.alert("No tiene permisos para registrar compras");
            return;
        }

        String ordenCompra = seleccionados.get(0).getIdDocumento();
        if (!instancias.getIngresos().cargarOrdenCompraEnCompra(ordenCompra)) {
            return;
        }

        try {
            instancias.getIngresoContenedor().setSelected(true);
        } catch (java.beans.PropertyVetoException ex) {
            java.util.logging.Logger.getLogger(VistaDocumentos.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        instancias.getMenu().cambiarTitulo("COMPRA");
    }

    private void dtInicioOnCommit(datechooser.events.CommitEvent evt) {//GEN-FIRST:event_dtInicioOnCommit
        actualizarTablaDocumentos();
    }//GEN-LAST:event_dtInicioOnCommit

    private void dtFinalOnCommit(datechooser.events.CommitEvent evt) {//GEN-FIRST:event_dtFinalOnCommit
        actualizarTablaDocumentos();
    }//GEN-LAST:event_dtFinalOnCommit

    private void txtNitKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtNitKeyReleased

    }//GEN-LAST:event_txtNitKeyReleased

    private void btnBuscTerceros1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBuscTerceros1ActionPerformed
        tapPanel.setSelectedIndex(0);
        actualizarTituloListado();
    }//GEN-LAST:event_btnBuscTerceros1ActionPerformed

    private void txtDiasPlazoKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtDiasPlazoKeyReleased

    }//GEN-LAST:event_txtDiasPlazoKeyReleased

    private void txtDiasPlazoKeyTyped(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtDiasPlazoKeyTyped

    }//GEN-LAST:event_txtDiasPlazoKeyTyped

    private void filtrarItemStateChanged(java.awt.event.ItemEvent evt) {//GEN-FIRST:event_filtrarItemStateChanged
        actualizarTablaDocumentos();
    }//GEN-LAST:event_filtrarItemStateChanged

    private void btnAnularActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAnularActionPerformed
        if (esCompraSeleccionada()) {
            anularCompraSeleccionada();
            return;
        }

        if (esMovimientoSeleccionado()) {
            anularMovimiento();
            return;
        }

        if (cmbTipoDocumento.getSelectedItem().toString().equals("FACTURA")
                && new DaoPlanSepare().esFacturaDePlanSepare(datosDocumento.getIdentificadorFactura())) {
            ControladorAlertas.alert("No se puede anular la factura porque proviene de un plan separe");
            return;
        }

        if (!confirmarAbonosAntesDeAnular()) {
            return;
        }

        if (!instancias.getUsuario().equals("ADMIN")) {
            AccionesPermisos accion = new AccionesPermisos(false, false, false);
            VistaSolicitarPermisos permisos = new VistaSolicitarPermisos(null, TipoDocumento.ANULAR_FACTURACION.getValor(), accion, "FACT-" + NUMERO_DOCUMENTO_SELECCIONADO, BigDecimal.ZERO);
            permisos.setLocationRelativeTo(null);
            permisos.setVisible(true);
        } else {
            if (!ControladorAlertas.option("¿Desea continuar?")) {
                return;
            } else {
                String nota = metodos.msgIngresar(null, "NOTA: ");
                if (nota == null || nota.isEmpty()) {
                    return;
                }

                anularFactura(nota);
            }
        }
    }//GEN-LAST:event_btnAnularActionPerformed

    private boolean confirmarAbonosAntesDeAnular() {
        Object tipo = cmbTipoDocumento.getSelectedItem();
        boolean esPlanSepare = "PLAN SEPARE".equals(tipo);
        if (!esPlanSepare && !"FACTURA".equals(tipo)) {
            return true;
        }

        Object[][] abonos = instancias.getSql().getAbonosVigentesDocumento(datosDocumento.getIdentificadorFactura());
        if (abonos.length == 0) {
            return true;
        }

        List<Object> detalle = new ArrayList<>();
        for (Object[] abono : abonos) {
            detalle.add(abono[0] + "   " + fechaAbono(abono[1]) + "   " + big.setMoneda(new BigDecimal(String.valueOf(abono[2]))));
        }

        String documento = esPlanSepare ? "El plan separe" : "La factura";
        return ControladorAlertas.alertaGrandeListado(documento + " tiene " + abonos.length + (abonos.length == 1 ? " abono registrado" : " abonos registrados")
                + ". Anularlo no elimina los abonos; si necesita eliminarlos debe anularlos manualmente desde Historial de movimientos (Abonos).",
                detalle, true);
    }

    private String fechaAbono(Object fecha) {
        String texto = fecha == null ? "" : fecha.toString();
        if (texto.matches("\\d{4}-\\d{2}-\\d{2}.*")) {
            return texto.substring(8, 10) + "/" + texto.substring(5, 7) + "/" + texto.substring(0, 4);
        }
        return texto;
    }

    private void cmbEstadoDocumentoItemStateChanged(java.awt.event.ItemEvent evt) {//GEN-FIRST:event_cmbEstadoDocumentoItemStateChanged
        if (recargandoFiltros || evt.getStateChange() != java.awt.event.ItemEvent.SELECTED) {
            return;
        }

        recargarFiltrosDocumento();
        actualizarAccionesDocumentosPendientes();
        actualizarTablaDocumentos();
    }//GEN-LAST:event_cmbEstadoDocumentoItemStateChanged

    private void chkSoloAnuladasItemStateChanged(java.awt.event.ItemEvent evt) {//GEN-FIRST:event_chkSoloAnuladasItemStateChanged
        actualizarTablaDocumentos();
    }//GEN-LAST:event_chkSoloAnuladasItemStateChanged

    private void btnFacturarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnFacturarActionPerformed
        if (esOrdenCompraSeleccionada()) {
            pasarOrdenCompraACompra();
            return;
        }
        iniciarFacturacion();
    }//GEN-LAST:event_btnFacturarActionPerformed

    private void chkSoloFacturasElectronicasItemStateChanged(java.awt.event.ItemEvent evt) {//GEN-FIRST:event_chkSoloFacturasElectronicasItemStateChanged
        actualizarTablaDocumentos();
    }//GEN-LAST:event_chkSoloFacturasElectronicasItemStateChanged

    private void actualizarEstadosDocumento(String nota) {
        String opcionSeleccionada = cmbTipoDocumento.getSelectedItem().toString();

        switch (opcionSeleccionada) {
            case "PLAN SEPARE":
                if (!daoDocumentos.anularPorFactura(Collections.singletonList(TipoDocumento.PLAN_SEPARE), datosDocumento.getIdentificadorFactura(),
                        metodos.fechaConsulta(metodosGenerales.fecha()), instancias.getUsuario(), nota,
                        (String) instancias.getSql().getNumConsecutivo("ANULA")[0], null)) {
                    ControladorAlertas.alert("Error al anular el plan separe");
                    return;
                }

                if (!txtDiasPlazo.getText().equals("") || !txtDiasPlazo.getText().equals("0")) {
                    if (!instancias.getSql().modificarEstadoCxcFactura(datosDocumento.getIdentificadorFactura(), "ANULADA")) {
                        ControladorAlertas.alert("Error al anular la cuenta pendiente");
                    }
                }

                break;
            case "PLANTILLAS":
                break;
            case "COTIZACIÓN":
                if (!daoDocumentos.anularPorFactura(Collections.singletonList(TipoDocumento.COTIZACION), datosDocumento.getIdentificadorFactura(),
                        metodos.fechaConsulta(metodosGenerales.fecha()), instancias.getUsuario(), nota,
                        (String) instancias.getSql().getNumConsecutivo("ANULA")[0], EstadosTipoDocumento.ANULADA.getNombre())) {
                    ControladorAlertas.alert("Error al anular la cotización plan separe");
                }

                break;
            case "PEDIDOS":
                if (!daoDocumentos.anularPorFactura(Collections.singletonList(TipoDocumento.PEDIDO), datosDocumento.getIdentificadorFactura(),
                        metodos.fechaConsulta(metodosGenerales.fecha()), instancias.getUsuario(), nota,
                        (String) instancias.getSql().getNumConsecutivo("ANULA")[0], EstadosTipoDocumento.ANULADA.getNombre())) {
                    ControladorAlertas.alert("Error al anular el pedido");
                }

                break;
            case "FACTURA":
                if (!daoDocumentos.anularPorFactura(DaoDocumentos.TIPOS_FACTURA, datosDocumento.getIdentificadorFactura(),
                        metodos.fechaConsulta(metodosGenerales.fecha()), instancias.getUsuario(), nota,
                        (String) instancias.getSql().getNumConsecutivo("ANULA")[0], null)) {
                    ControladorAlertas.alert("Error al anular la factura");
                    return;
                }

                if (!txtDiasPlazo.getText().equals("") || !txtDiasPlazo.getText().equals("0")) {
                    if (!instancias.getSql().modificarEstadoCxcFactura(datosDocumento.getIdentificadorFactura(), "ANULADA")) {
                        ControladorAlertas.alert("Error al anular la cuenta pendiente");
                    }
                }

                break;
            default:
                break;
        }
    }

    private void actualizarInventarioMovimiento() {
        String idBodega = Bodegas.resolver(BODEGA_SELECCIONADA, instancias.getConfiguraciones().isInventarioBodegas());

        if (cmbTipoDocumento.getSelectedItem().equals("FACTURA")) {
            // Anula los documentos de costeo de los discosteos (efecto ajeno al inventario)
            for (int i = 0; i < tblProductos.getRowCount(); i++) {
            ModeloProducto producto = daoProducto.obtenerDatosProducto(obtenerValorTabla(i, 14), idBodega);
                String tipoProducto = producto.getUsuario() == null ? "ADMIN" : producto.getUsuario();

                if (!tipoProducto.equals("ADMIN")) {
                    String idCosteo = obtenerValorTabla(i, 11);
                    if (!idCosteo.equals("")) {
                        instancias.getSql().anularDocumento(idCosteo, "bdCosteo");
                    }
                }
            }

            TipoDocumento tipoMovimiento = TipoDocumento.ANULAR_FACTURACION;
            String numeroAnulacion = "Anulación-" + (String) instancias.getSql().getNumConsecutivo("ANULA")[0];

            try {
                List<MovimientoInventario> productos = generarListadoProductos(idBodega);
                ServicioInventario servicioInventario = new ServicioInventario(productos, new ArrayList<DetalleProducto>(),
                        tipoMovimiento, numeroAnulacion, idBodega, instancias.getUsuario(), null);
                servicioInventario.procesarMovimiento();
            } catch (SQLException ex) {
                Logger.getLogger(VistaDocumentos.class.getName()).log(Level.SEVERE, null, ex);
            }
        } else if (cmbTipoDocumento.getSelectedItem().equals("PLAN SEPARE")) {
            TipoDocumento tipoMovimiento = TipoDocumento.ANULAR_PLAN_SEPARE;
            String numeroAnulacion = "Anulación-" + (String) instancias.getSql().getNumConsecutivo("ANULA")[0];

            try {
                List<MovimientoInventario> productos = generarListadoProductos(idBodega);
                ServicioInventario servicioInventario = new ServicioInventario(productos, new ArrayList<DetalleProducto>(), tipoMovimiento,
                        numeroAnulacion, idBodega, instancias.getUsuario(), null);
                servicioInventario.procesarMovimiento();
            } catch (SQLException ex) {
                Logger.getLogger(VistaInventarioInicial.class.getName()).log(Level.SEVERE, null, ex);
            }
        } else if (cmbTipoDocumento.getSelectedItem().equals("PEDIDOS")) {
            TipoDocumento tipoMovimiento = TipoDocumento.ANULAR_PEDIDO;
            String numeroAnulacion = "Anulación-" + (String) instancias.getSql().getNumConsecutivo("ANULA")[0];

            try {
                List<MovimientoInventario> productos = generarListadoProductos(idBodega);
                ServicioInventario servicioInventario = new ServicioInventario(productos, new ArrayList<DetalleProducto>(), tipoMovimiento,
                        numeroAnulacion, idBodega, instancias.getUsuario(), null);
                servicioInventario.procesarMovimiento();
            } catch (SQLException ex) {
                Logger.getLogger(VistaInventarioInicial.class.getName()).log(Level.SEVERE, null, ex);
            }
        }
    }

    public void anularFactura(String nota) {

        actualizarEstadosDocumento(nota);
        actualizarInventarioMovimiento();

        ControladorAlertas.alertSuccess("Registro anulado con éxito");
        tapPanel.setSelectedIndex(0);
        actualizarTablaDocumentos();

        if (!instancias.getSql().aumentarConsecutivo("ANULA", Integer.parseInt((String) instancias.getSql().getNumConsecutivo("ANULA")[0]) + 1)) {
            ControladorAlertas.alertFail("Hubo un problema al guardar en el consecutivo de la anulación");
        }

    }

    private List<MovimientoInventario> generarListadoProductos(String idBodega) throws SQLException {

        List<MovimientoInventario> movimientos = new ArrayList<>();

        ServicioDiscosteo servicioDiscosteo = new ServicioDiscosteo(new CargadorProducto() {
            @Override
            public ModeloProducto cargar(String codigo, String idBodega) {
                return daoProducto.obtenerDatosProducto(codigo, idBodega);
            }
        });

        for (int i = 0; i < tblProductos.getRowCount(); i++) {
            ModeloProducto producto = daoProducto.obtenerDatosProducto(obtenerValorTabla(i, 14), idBodega);
            BigDecimal cantidad = Utilidades.convertirBigDecimal(obtenerValorTabla(i, 13));
            String idDetalleProducto = obtenerValorTabla(i, 9);

            movimientos.add(new MovimientoInventario(producto, cantidad, BigDecimal.ZERO, idDetalleProducto));

            String preparacion = obtenerValorTabla(i, 10);
            movimientos.addAll(servicioDiscosteo.explotarSiEsDiscosteo(producto, preparacion, idBodega, cantidad));
        }

        return movimientos;
    }

    private void mostrarOInactivarCamposDocumentosFactura(boolean esVisible) {
        if (esVisible) {
            fijarAnchoColumnaDocumentos(10, 120, 120, 140);
        } else {
            fijarAnchoColumnaDocumentos(10, 0, 0, 0);
        }

        btnFacturar.setVisible(esVisible);
        chkUnificarFacturas.setVisible(esVisible);
    }

    private String obtenerValorTabla(int row, int col) {
        Object value = tblProductos.getValueAt(row, col);
        return value != null ? value.toString() : "";
    }

    public String obtenerNombreImpresion() {
        String tipoDocumento = String.valueOf(cmbTipoDocumento.getSelectedItem());
        boolean esCarta = carta.isSelected();
        boolean esPos = pos.isSelected();
        int cantidadProductos = tblProductos.getRowCount();
        String regimen = instancias.getRegimen();
        switch (tipoDocumento) {
            case "FACTURA":
            case "NOTA DÉBITO":
            case "PLAN SEPARE":
            case "COTIZACIÓN":
            case "PEDIDOS":
            case "ORDEN DE SERVICIO":
                if (esPos) {
                    return "pos" + regimen;
                }
                if (esCarta || cantidadProductos > 6) {
                    return "facturaCompleta" + regimen;
                }
                return "factura" + regimen;

            default:
                return "";
        }
    }

    private String obtenerTipoImpresion() {
        return obtenerNombreImpresion();
    }

    private String obtenerImpresoraEstablecida() {
        Object valor = null;

        if (pos.isSelected()) {
            valor = DatosMaestra.getImpresoraPos();
        } else if (mediaCarta.isSelected()) {
            valor = DatosMaestra.getImpresoraMediaCarta();
        } else if (carta.isSelected()) {
            valor = DatosMaestra.getImpresoraCarta();
        }

        return valor != null ? valor.toString() : "";
    }

    private void consultarInformacionDocumento() {
        Object seleccion = cmbTipoDocumento.getSelectedItem();
        if (seleccion == null) {
            return;
        }

        String tipo = seleccion.toString();
        String consecutivo = txtConsecutivo.getText();
        String nombreTitulo;

        if (esCompraSeleccionada()) {
            String numeroCompra = prefijoCompraSeleccionada() + consecutivo;
            ModeloDatosDocumento compra = daoHistorialCompras.obtenerDatosDocumento(numeroCompra);
            if (compra == null) {
                return;
            }
            datosDocumento = compra;
            instancias.getMenu().cambiarTitulo("REIMPRESIÓN DE " + numeroCompra);
            return;
        }

        if (esMovimientoSeleccionado()) {
            Dao.Documentos.DaoHistorialMovimientos.Movimiento movimiento = movimientoSeleccionado();
            String numeroMovimiento = movimiento.getPrefijo() + consecutivo;
            ModeloDatosDocumento datosMovimiento = daoHistorialMovimientos.obtenerDatosDocumento(movimiento, numeroMovimiento);
            if (datosMovimiento == null) {
                return;
            }
            datosDocumento = datosMovimiento;
            instancias.getMenu().cambiarTitulo("REIMPRESIÓN DE " + numeroMovimiento);
            return;
        }

        DaoDocumentos dao = new DaoDocumentos();
        ModeloDocumento documento;
        String numero;

        switch (tipo) {
            case "FACTURA":
            case "NOTA DÉBITO":
                numero = (tipo.equals("FACTURA") ? "FACT-" : "ND-") + consecutivo;
                documento = dao.obtenerPorFactura(DaoDocumentos.TIPOS_FACTURA, numero);
                break;

            case "PLAN SEPARE":
                numero = "SEPARE-" + consecutivo;
                documento = dao.obtenerPorFactura(TipoDocumento.PLAN_SEPARE, numero);
                break;

            case "COTIZACIÓN":
                numero = "COTI-" + consecutivo;
                documento = dao.obtenerPorFactura(TipoDocumento.COTIZACION, numero);
                break;

            case "PEDIDOS":
                numero = "PEDIDO-" + consecutivo;
                documento = dao.obtenerPorFactura(TipoDocumento.PEDIDO, numero);
                break;

            case "ORDEN DE SERVICIO":
                numero = "OSERV-" + consecutivo;
                documento = dao.obtenerPorFactura(TipoDocumento.ORDER_SERVICIO, numero);
                break;

            default:
                return;
        }

        if (documento == null) {
            return;
        }

        nombreTitulo = "REIMPRESIÓN DE " + numero;
        datosDocumento = ModeloDatosDocumento.construirModelo(documento);
        instancias.getMenu().cambiarTitulo(nombreTitulo);
    }

    private void llenarProductosDocumento() {
        if (esCompraSeleccionada()) {
            tblProductos.setModel(daoHistorialCompras.obtenerDetallesEnTabla(datosDocumento.getIdentificadorFactura()));
        } else if (esMovimientoSeleccionado()) {
            Dao.Documentos.DaoHistorialMovimientos.Movimiento movimiento = movimientoSeleccionado();
            tblProductos.setModel(daoHistorialMovimientos.obtenerDetallesEnTabla(movimiento, datosDocumento.getIdentificadorFactura()));
            if (movimiento == Dao.Documentos.DaoHistorialMovimientos.Movimiento.ARMADO) {
                configurarDetalleArmado();
                return;
            }
        } else {
            List<TipoDocumento> tipos = determinarTiposSeleccionados();
            if (tipos.isEmpty()) {
                return;
            }
            tblProductos.setModel(daoReimpresiones.obtenerDetallesDocumentoEnTabla(tipos, datosDocumento.getIdentificadorFactura()));
        }

        for (int i = 0; i < tblProductos.getRowCount(); i++) {
            tblProductos.setValueAt(big.setMoneda(big.getMoneda(tblProductos.getValueAt(i, 2).toString().replace(".", ","))), i, 2);
            tblProductos.setValueAt(Utilidades.formatearCantidadVista(tblProductos.getValueAt(i, 3).toString()), i, 3);
            tblProductos.setValueAt(big.setMoneda(big.getMoneda(tblProductos.getValueAt(i, 4).toString().replace(".", ","))), i, 4);
            tblProductos.setValueAt(big.setMoneda(big.getMoneda(tblProductos.getValueAt(i, 5).toString().replace(".", ","))), i, 5);
            tblProductos.setValueAt(big.setMoneda(big.getMoneda(tblProductos.getValueAt(i, 7).toString().replace(".", ","))), i, 7);
            tblProductos.setValueAt(big.setMoneda(big.getMoneda(tblProductos.getValueAt(i, 8).toString().replace(".", ","))), i, 8);
            tblProductos.setValueAt(big.setMoneda(big.getMoneda(tblProductos.getValueAt(i, 12).toString().replace(".", ","))), i, 12);
        }

        if (!DatosMaestra.isImprimirCodigo()) {
            tblProductos.getColumnModel().getColumn(0).setMinWidth(0);
            tblProductos.getColumnModel().getColumn(0).setPreferredWidth(0);
            tblProductos.getColumnModel().getColumn(0).setMaxWidth(0);
        }

        if (!instancias.getRegimen().equals("")) {
            tblProductos.getColumnModel().getColumn(6).setMinWidth(0);
            tblProductos.getColumnModel().getColumn(6).setPreferredWidth(0);
            tblProductos.getColumnModel().getColumn(6).setMaxWidth(0);
            tblProductos.getColumnModel().getColumn(7).setMinWidth(0);
            tblProductos.getColumnModel().getColumn(7).setPreferredWidth(0);
            tblProductos.getColumnModel().getColumn(7).setMaxWidth(0);
        }

        if (!instancias.getRegimen().equals("")) {
            tblProductos.getColumnModel().getColumn(6).setMinWidth(0);
            tblProductos.getColumnModel().getColumn(6).setPreferredWidth(0);
            tblProductos.getColumnModel().getColumn(6).setMaxWidth(0);
            tblProductos.getColumnModel().getColumn(7).setMinWidth(0);
            tblProductos.getColumnModel().getColumn(7).setPreferredWidth(0);
            tblProductos.getColumnModel().getColumn(7).setMaxWidth(0);
            tblProductos.getColumnModel().getColumn(8).setMinWidth(0);
            tblProductos.getColumnModel().getColumn(8).setPreferredWidth(0);
            tblProductos.getColumnModel().getColumn(8).setMaxWidth(0);
        } else {
            tblProductos.getColumnModel().getColumn(6).setMinWidth(20);
            tblProductos.getColumnModel().getColumn(6).setPreferredWidth(50);
            tblProductos.getColumnModel().getColumn(6).setMaxWidth(70);
            tblProductos.getColumnModel().getColumn(7).setMinWidth(80);
            tblProductos.getColumnModel().getColumn(7).setPreferredWidth(100);
            tblProductos.getColumnModel().getColumn(7).setMaxWidth(140);
            tblProductos.getColumnModel().getColumn(8).setMinWidth(80);
            tblProductos.getColumnModel().getColumn(8).setPreferredWidth(100);
            tblProductos.getColumnModel().getColumn(8).setMaxWidth(140);
        }

        tblProductos.getColumnModel().getColumn(2).setMinWidth(80);
        tblProductos.getColumnModel().getColumn(2).setPreferredWidth(100);
        tblProductos.getColumnModel().getColumn(2).setMaxWidth(140);
        tblProductos.getColumnModel().getColumn(3).setMinWidth(20);
        tblProductos.getColumnModel().getColumn(3).setPreferredWidth(60);
        tblProductos.getColumnModel().getColumn(3).setMaxWidth(80);
        tblProductos.getColumnModel().getColumn(4).setMinWidth(80);
        tblProductos.getColumnModel().getColumn(4).setPreferredWidth(115);
        tblProductos.getColumnModel().getColumn(4).setMaxWidth(140);
        tblProductos.getColumnModel().getColumn(5).setMinWidth(80);
        tblProductos.getColumnModel().getColumn(5).setPreferredWidth(115);
        tblProductos.getColumnModel().getColumn(5).setMaxWidth(140);
        tblProductos.getColumnModel().getColumn(9).setMinWidth(0);
        tblProductos.getColumnModel().getColumn(9).setPreferredWidth(0);
        tblProductos.getColumnModel().getColumn(9).setMaxWidth(0);
        tblProductos.getColumnModel().getColumn(10).setMinWidth(0);
        tblProductos.getColumnModel().getColumn(10).setPreferredWidth(0);
        tblProductos.getColumnModel().getColumn(10).setMaxWidth(0);
        tblProductos.getColumnModel().getColumn(11).setMinWidth(0);
        tblProductos.getColumnModel().getColumn(11).setPreferredWidth(0);
        tblProductos.getColumnModel().getColumn(11).setMaxWidth(0);
        tblProductos.getColumnModel().getColumn(12).setMinWidth(80);
        tblProductos.getColumnModel().getColumn(12).setPreferredWidth(115);
        tblProductos.getColumnModel().getColumn(12).setMaxWidth(140);
        tblProductos.getColumnModel().getColumn(13).setMinWidth(0);
        tblProductos.getColumnModel().getColumn(13).setPreferredWidth(0);
        tblProductos.getColumnModel().getColumn(13).setMaxWidth(0);
        tblProductos.getColumnModel().getColumn(14).setMinWidth(0);
        tblProductos.getColumnModel().getColumn(14).setPreferredWidth(0);
        tblProductos.getColumnModel().getColumn(14).setMaxWidth(0);
    }

    private void configurarDetalleArmado() {
        for (int fila = 0; fila < tblProductos.getRowCount(); fila++) {
            tblProductos.setValueAt(Utilidades.formatearCantidadVista(tblProductos.getValueAt(fila, 2).toString()), fila, 2);
            tblProductos.setValueAt(Utilidades.formatearCantidadVista(tblProductos.getValueAt(fila, 3).toString()), fila, 3);
            tblProductos.setValueAt(formatearCostoArmado(tblProductos.getValueAt(fila, 4)), fila, 4);
            tblProductos.setValueAt(formatearCostoArmado(tblProductos.getValueAt(fila, 12)), fila, 12);
        }

        for (int columna = 0; columna < tblProductos.getColumnCount(); columna++) {
            javax.swing.table.TableColumn columnaTabla = tblProductos.getColumnModel().getColumn(columna);
            boolean oculta = columna > 4 && columna != 12;
            if (oculta || (columna == 0 && !DatosMaestra.isImprimirCodigo())) {
                columnaTabla.setMinWidth(0);
                columnaTabla.setPreferredWidth(0);
                columnaTabla.setMaxWidth(0);
            } else if (columna >= 2) {
                columnaTabla.setMinWidth(120);
                columnaTabla.setPreferredWidth(150);
                columnaTabla.setMaxWidth(180);
            }
        }
    }

    private String formatearCostoArmado(Object costo) {
        return costo == null ? "No registrado" : big.setMoneda(new BigDecimal(costo.toString()));
    }

    private void llenarDatosDocumento() {
        if (datosDocumento == null) {
            return;
        }

        txtVendedor.setText(datosDocumento.getVendedor());
        txtFechaFactura.setText(datosDocumento.getFechaFactura());
        txtVencimiento.setText(datosDocumento.getFechaVencimiento());
        txtSubTotal.setText(big.setMoneda(datosDocumento.getSubtotalGeneral()));
        txtTotalDescuentos.setText(big.setMoneda(datosDocumento.getDescuentoGeneral()));
        txtTotalIva.setText(big.setMoneda(datosDocumento.getIvaGeneral()));
        txtTotalImpo.setText(big.setMoneda(datosDocumento.getImpoconsumoGeneral()));
        txtTotal.setText(big.setMoneda(datosDocumento.getTotalGeneral()));
        lblDocumentoAnulado.setVisible(datosDocumento.isEsAnulado());
        btnReimprimir.setVisible(true);

        if (esCompraSeleccionada()) {
            boolean realizada = esOrdenCompraSeleccionada() && DaoHistorialCompras.ESTADO_REALIZADO.equals(datosDocumento.getEstadoGeneral());
            lbFacturaRelacionada.setVisible(realizada);
            lbFacturaRelacionada.setText("CARGADA EN COMPRA");
            btnAnular.setVisible(!realizada && !datosDocumento.isEsAnulado());
        } else if (esMovimientoSeleccionado()) {
            lbFacturaRelacionada.setVisible(false);
            btnAnular.setVisible(!datosDocumento.isEsAnulado());        } else if (datosDocumento.getEstadoGeneral().equals(EstadosTipoDocumento.FACTURADA.getNombre())) {
            btnAnular.setVisible(false);
            lbFacturaRelacionada.setVisible(true);

            String facturaRelacionada = "";
            if (datosDocumento.getEstado2() != null && !datosDocumento.getEstado2().isEmpty()) {
                facturaRelacionada = datosDocumento.getEstado2();
            }

            if (facturaRelacionada.isEmpty()) {
                lbFacturaRelacionada.setText("FACTURADO");
            } else {
                lbFacturaRelacionada.setText("FACTURADO: " + datosDocumento.getEstado2());
            }
        } else {
            lbFacturaRelacionada.setVisible(false);
            btnAnular.setVisible(!datosDocumento.isEsAnulado());
        }

        BODEGA_SELECCIONADA = Bodegas.resolver(datosDocumento.getBodega(), instancias.getConfiguraciones().isInventarioBodegas());

        String obs = datosDocumento.getObservaciones();
        if (obs != null && !"null".equalsIgnoreCase(obs.trim())) {
            txtObservaciones.setText(obs);
        } else {
            txtObservaciones.setText("");
        }
    }

    private void llenarDatosContacto() {
        NUMERO_DOCUMENTO_SELECCIONADO = txtConsecutivo.getText();
        String identificador = datosDocumento.getIdentificadorCliente();
        if (identificador == null || identificador.trim().isEmpty()) {
            txtNit.setText("");
            txtNombre.setText("");
            txtDireccion.setText("");
            txtTelefono.setText("");
            txtDiasPlazo.setText("0");
            CORREO_ELECTRONICO = "";
            return;
        }

        ModeloContacto datosContacto = instancias.getSql().getDatosTercero(identificador);

        txtNit.setText(datosContacto.getId());
        CORREO_ELECTRONICO = datosContacto.getEmail() == null ? "" : datosContacto.getEmail();

        if (datosContacto.getNombre() != null) {
            txtNombre.setText(datosContacto.getNombre());
            txtDireccion.setText(datosContacto.getDireccion());
            txtTelefono.setText(datosContacto.getTelefono());
        }

        try {
            ndCxc nodoCxc = instancias.getSql().getDatosCxc(datosDocumento.getIdentificadorFactura());
            txtDiasPlazo.setText("" + nodoCxc.getPlazo());
        } catch (Exception ex) {
            txtDiasPlazo.setText("0");
        }
    }

    private void verInformacionDetalladaDocumento() {

        consultarInformacionDocumento();
        llenarProductosDocumento();
        llenarDatosDocumento();
        llenarDatosContacto();

        tapPanel.setSelectedIndex(1);
        infoEmpresa = metodosGenerales.convertToMultiline(instancias.getInformacionEmpresaReimpresion() + "\n" + datosDocumento.getResolucion());
    }

    private void limpiarDatosTabla() {
        modeloTablaDocumentos = (DefaultTableModel) tblDocumentos.getModel();
        int j = tblDocumentos.getRowCount();
        for (int i = 0; i < j; i++) {
            modeloTablaDocumentos.removeRow(0);
        }
    }

    private void cargarDocumentosTabla(List<ModeloTablaDocumentos> documentos) {
        for (ModeloTablaDocumentos doc : documentos) {
            modeloTablaDocumentos.addRow(new Object[]{
                doc.getFactura(),
                doc.getFactura(),
                Fechas.formatearFecha1((String) doc.getFechaFactura()),
                doc.getIdentificadorCliente(),
                doc.getNombreCliente(),
                doc.getVendedor(),
                big.setMoneda(doc.getTotalGeneral()),
                doc.getTerminal(),
                doc.getTurno(),
                doc.getTipoFactura(),
                Boolean.FALSE
            });
        }
    }

    private void asignarFiltrosTablaDocumentos() {
        tblDocumentos.setAutoCreateRowSorter(true);
        modeloOrdenado = new TableRowSorter<>(modeloTablaDocumentos);
        tblDocumentos.setRowSorter(modeloOrdenado);
    }

    private void iniciarFacturacion() {
        List<DocumentoSeleccionado> seleccionados = recolectarDocumentosSeleccionados();

        if (seleccionados.isEmpty()) {
            ControladorAlertas.alert("Seleccione al menos un documento para facturar.");
            return;
        }

        String tipoCombo = cmbTipoDocumento.getSelectedItem() != null
                ? cmbTipoDocumento.getSelectedItem().toString() : "";

        if (!esTipoConvertibleAFactura(tipoCombo)) {
            JOptionPane.showMessageDialog(this,
                    "El tipo de documento '" + tipoCombo + "' no se puede convertir a factura.",
                    "Tipo no soportado", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int indexComprobante = solicitarSeleccionComprobante(new ServicioFacturacionDocumentos(instancias), seleccionados);
        if (indexComprobante < 0) {
            return;
        }

        boolean unificar = chkUnificarFacturas.isSelected();
        int totalDocs = seleccionados.size();
        String mensaje = unificar
                ? "Se facturarán " + totalDocs + " documento(s) agrupando por cliente. ¿Continuar?"
                : "Se generará una factura por cada uno de los " + totalDocs + " documento(s). ¿Continuar?";

        int confirmacion = JOptionPane.showConfirmDialog(this, mensaje, "Confirmar facturación",
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (confirmacion != JOptionPane.YES_OPTION) {
            return;
        }

        boolean imprimir = ControladorAlertas.option("¿Desea imprimir la factura?");

        ServicioFacturacionMasiva servicio = new ServicioFacturacionMasiva(instancias);
        if (unificar) {
            servicio.procesarUnificado(seleccionados, tipoCombo, indexComprobante, imprimir);
        } else {
            servicio.procesarIndividual(seleccionados, tipoCombo, indexComprobante, imprimir);
        }

        actualizarTablaDocumentos();
    }

    private List<DocumentoSeleccionado> recolectarDocumentosSeleccionados() {
        List<DocumentoSeleccionado> resultado = new ArrayList<>();
        int totalFilas = tblDocumentos.getRowCount();
        for (int i = 0; i < totalFilas; i++) {
            Object checkValue = tblDocumentos.getValueAt(i, 10);
            if (Boolean.TRUE.equals(checkValue)) {
                String idDocumento = tblDocumentos.getValueAt(i, 0) != null ? tblDocumentos.getValueAt(i, 0).toString() : "";
                String nit = tblDocumentos.getValueAt(i, 3) != null ? tblDocumentos.getValueAt(i, 3).toString() : "";
                String nombre = tblDocumentos.getValueAt(i, 4) != null ? tblDocumentos.getValueAt(i, 4).toString() : "";
                if (!idDocumento.isEmpty()) {
                    resultado.add(new DocumentoSeleccionado(idDocumento, nit, nombre));
                }
            }
        }
        return resultado;
    }

    private boolean esTipoConvertibleAFactura(String tipoCombo) {
        switch (tipoCombo) {
            case "PEDIDOS":
            case "COTIZACIÓN":
            case "ORDEN DE SERVICIO":
                return true;
            default:
                return false;
        }
    }

    private int solicitarSeleccionComprobante(ServicioFacturacionDocumentos servicio, List<DocumentoSeleccionado> seleccionados) {
        List<String> nits = new ArrayList<>();
        for (DocumentoSeleccionado doc : seleccionados) {
            nits.add(doc.getNitCliente());
        }

        return SelectorComprobanteFacturacion.solicitar(this, servicio, nits);
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private Vista.Estilos.Componentes.BotonAccion btnAnular;
    private Vista.Estilos.Componentes.BotonAccion btnBuscTerceros1;
    private Vista.Estilos.Componentes.BotonAccion btnFacturar;
    private Vista.Estilos.Componentes.BotonAccion btnReimprimir;
    private javax.swing.ButtonGroup buttonGroup1;
    private javax.swing.JRadioButton carta;
    private javax.swing.JCheckBox chkSoloAnuladas;
    private javax.swing.JCheckBox chkSoloFacturasElectronicas;
    private javax.swing.JCheckBox chkUnificarFacturas;
    private Vista.Estilos.Componentes.CampoLista cmbEstadoDocumento;
    private Vista.Estilos.Componentes.CampoLista cmbModulo;
    private Vista.Estilos.Componentes.CampoLista cmbTipoDocumento;
    private datechooser.beans.DateChooserCombo dtFinal;
    private datechooser.beans.DateChooserCombo dtInicio;
    private Vista.Estilos.Componentes.Etiqueta etiqTotal;
    private javax.swing.JCheckBox filtrar;
    private javax.swing.JMenuItem jMenuItem1;
    private javax.swing.JMenuItem jMenuItem2;
    private Vista.Estilos.Componentes.PanelTarjeta jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private Vista.Estilos.Componentes.PanelTarjeta jPanel4;
    private javax.swing.JPanel jPanel5;
    private Vista.Estilos.Componentes.PanelTarjeta jPanel6;
    private Vista.Estilos.Componentes.PanelTarjeta jPanel7;
    private Vista.Estilos.Componentes.PanelTarjeta jPanel8;
    private Vista.Estilos.Componentes.PanelTarjeta jPanel9;
    private javax.swing.JPopupMenu jPopupMenu1;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JScrollPane jScrollPane4;
    private Vista.Estilos.Componentes.Etiqueta lbDireccion;
    private Vista.Estilos.Componentes.Etiqueta lbFacturaRelacionada;
    private Vista.Estilos.Componentes.Etiqueta lbNit;
    private Vista.Estilos.Componentes.Etiqueta lbNit10;
    private Vista.Estilos.Componentes.Etiqueta lbNit2;
    private Vista.Estilos.Componentes.Etiqueta lbNit3;
    private Vista.Estilos.Componentes.Etiqueta lbNit4;
    private Vista.Estilos.Componentes.Etiqueta lbModulo;
    private Vista.Estilos.Componentes.Etiqueta lbNit6;
    private Vista.Estilos.Componentes.Etiqueta lbNit7;
    private Vista.Estilos.Componentes.Etiqueta lbNit8;
    private Vista.Estilos.Componentes.Etiqueta lbNit9;
    private Vista.Estilos.Componentes.Etiqueta lbNombre;
    private Vista.Estilos.Componentes.Etiqueta lbSubtotal;
    private Vista.Estilos.Componentes.Etiqueta lbSubtotal1;
    private Vista.Estilos.Componentes.Etiqueta lbSubtotal2;
    private Vista.Estilos.Componentes.Etiqueta lbTelefono;
    private Vista.Estilos.Componentes.Etiqueta lbTotalDescuento;
    private Vista.Estilos.Componentes.Etiqueta lbVendedor;
    private Vista.Estilos.Componentes.Etiqueta lblDocumentoAnulado;
    private javax.swing.JRadioButton mediaCarta;
    private javax.swing.JPanel pnlFormulario1;
    private javax.swing.JRadioButton pos;
    private javax.swing.JTabbedPane tapPanel;
    private Vista.Estilos.Componentes.TablaEstilo tblDocumentos;
    private Vista.Estilos.Componentes.TablaEstilo tblProductos;
    private Vista.Estilos.Componentes.CampoTexto txtConseManual;
    private Vista.Estilos.Componentes.CampoTexto txtConsecutivo;
    private Vista.Estilos.Componentes.CampoTexto txtDiasPlazo;
    private Vista.Estilos.Componentes.Etiqueta txtDiasPlazo1;
    private Vista.Estilos.Componentes.CampoTexto txtDireccion;
    private Vista.Estilos.Componentes.CampoTexto txtFechaFactura;
    private Vista.Estilos.Componentes.CampoTexto txtIdentificadorCliente;
    private Vista.Estilos.Componentes.Etiqueta txtIva;
    private Vista.Estilos.Componentes.Etiqueta txtIva1;
    private Vista.Estilos.Componentes.CampoTexto txtNit;
    private Vista.Estilos.Componentes.CampoTexto txtNombre;
    private Vista.Estilos.Componentes.CampoTexto txtNombreCliente;
    private javax.swing.JTextArea txtObservaciones;
    private Vista.Estilos.Componentes.CampoTexto txtSubTotal;
    private Vista.Estilos.Componentes.CampoTexto txtTelefono;
    private Vista.Estilos.Componentes.CampoTexto txtTotal;
    private Vista.Estilos.Componentes.CampoTexto txtTotalDescuentos;
    private Vista.Estilos.Componentes.CampoTexto txtTotalImpo;
    private Vista.Estilos.Componentes.CampoTexto txtTotalIva;
    private Vista.Estilos.Componentes.CampoTexto txtVencimiento;
    private Vista.Estilos.Componentes.CampoTexto txtVendedor;
    // End of variables declaration//GEN-END:variables
}
