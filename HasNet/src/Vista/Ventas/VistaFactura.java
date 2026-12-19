package Vista.Ventas;

import Utilidades.Ventas.CombinadorDetalleElectronico;
import Utilidades.DetalleProducto.DescripcionDetalle;
import Impresiones.Documentos.ServicioImpresionDocumentos;
import Impresiones.Documentos.TipoDocumentoImpresion;
import Impresiones.ImpresionesFacturas.DatosImpresionFactura;
import Impresiones.ImpresionesFacturas.GeneradorReporteFactura;
import Vista.Restaurante.VistaCambiarMesa;
import Vista.Restaurante.PanelGruposCompacto;
import Vista.Restaurante.VistaImpresionComanda;
import Vista.Restaurante.VistaGruposProductos;
import Consumidor.FacturacionElectronica.ConsumidorFacturacionElectronica;
import Controlador.Alertas.ControladorAlertas;
import Enums.DetalleTipoProducto;
import Enums.EstadosTipoDocumento;
import Enums.TipoDocumento;
import Enums.TipoProducto;
import Utilidades.Contactos.Bodegas;
import Impresiones.ImpresionesCreditos.GeneradorReporteCredito;
import Impresiones.ImpresionesRestaurante.GeneradorReporteRestaurante;
import Modelo.DocumentosElectronicos.ModeloDescuentos;
import Modelo.DocumentosElectronicos.ModeloDetalleImpuestos;
import Modelo.DocumentosElectronicos.ModeloDetalleProductos;
import Modelo.FacturacionElectronica.Entrada.ModeloFacturacionElectronica;
import Modelo.InicioSesion.Terminal;
import Modelo.Inventario.DetalleProducto;
import Modelo.Inventario.InformacionAdicional;
import Modelo.Inventario.MovimientoInventario;
import Modelo.Inventario.UltimoPonderado;
import Modelo.Maestra.ModeloResolucion;
import Modelo.Contactos.ModeloContacto;
import Modelo.Ventas.CabeceraDocumento;
import Modelo.Ventas.DocumentoMovimiento;
import Modelo.Ventas.FilaProductoTabla;
import Modelo.Ventas.LineaProducto;
import Modelo.Ventas.ModeloComanda;
import Modelo.Ventas.ModeloValidacionFactura;
import Modelo.Ventas.MovimientoDocumento;
import Modelo.Ventas.OpcionPreparacion;
import Modelo.Ventas.ResultadoValidacionInventario;
import Modelo.Productos.ResultadoPluProducto;
import Modelo.Solicitudes.AccionesPermisos;
import Utilidades.Constantes;
import Utilidades.DatosMaestra;
import Utilidades.Restaurante.PermisosMesero;
import Utilidades.Contactos.SeleccionEmpleado;
import Utilidades.Utilidades;
import Utilidades.Ventas.ParserPreparacion;
import Validaciones.Facturacion.squemaFacturacion;
import Validaciones.FacturacionElectronica.squemaFacturacionElectronica;
import Vista.Productos.VistaInventarioInicial;
import Vista.Solicitudes.VistaSolicitarPermisos;
import clases.Cartera.ndCxc;
import clases.Instancias;
import clases.big;
import clases.credito.ndCuota;
import clases.credito.ndPrestamo;
import clases.metodosGenerales;
import Modelo.Productos.ModeloProducto;
import Dao.Configuraciones.DaoResoluciones;
import Dao.Documentos.DaoConsecutivoDocumento;
import Dao.Documentos.DaoDocumentos;
import Dao.Documentos.ReservaConsecutivo;
import Modelo.Documentos.ModeloCuentaCobro;
import Modelo.Documentos.ModeloDetalleDocumento;
import Modelo.Documentos.ModeloDocumento;
import Modelo.Documentos.ModeloFactura;
import Dao.InicioSesion.DaoInicioSesion;
import Dao.Ventas.DaoComanda;
import Dao.Ventas.DaoFactura;
import Dao.Ventas.DaoOrdenServicio;
import Utilidades.DocumentosElectronicos;
import Dao.Ventas.DaoCotizacion;
import Dao.Ventas.DaoPedido;
import Dao.Ventas.DaoPlanSepare;
import Dao.Productos.DaoProducto;
import Dao.Productos.DaoListaPrecio;
import Modelo.Productos.ModeloListaPrecio;
import Vista.Buscadores.BuscadoresCatalogo;
import Vista.Buscadores.VistaBuscadorCatalogo;
import formularios.Ventas.dlgTipoDescuento;
import Vista.Productos.VistaBuscadorProductos;
import Vista.Productos.VistaSeleccionarPLU;
import Vista.Contactos.VistaBuscadorContactos;
import Procesos.Inventario.Servicio.CargadorProducto;
import Procesos.Inventario.Servicio.ServicioActualizacionPonderado;
import Procesos.Inventario.Servicio.ServicioDiscosteo;
import Procesos.Inventario.Servicio.ServicioProcesadorComandas;
import Procesos.Inventario.Servicio.ServicioValidacionFactura;
import Procesos.Inventario.Vista.VistaMovimientoDetalleProducto;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import java.beans.PropertyVetoException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.SQLException;
import java.text.DecimalFormat;
import java.util.ArrayList;
import javax.swing.DefaultComboBoxModel;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Supplier;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.swing.DefaultCellEditor;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JScrollBar;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellEditor;
import javax.swing.table.TableCellRenderer;
import javax.swing.table.TableColumn;

public final class VistaFactura extends javax.swing.JPanel {

    DefaultTableModel modeloPro;
    DefaultTableModel modeloComprobantes;
    DefaultTableModel modeloCredito;
    metodosGenerales metodos = new metodosGenerales();
    Instancias instancias;

    private DecimalFormat formatoDosDecimales = new DecimalFormat("0.00");
    private String ID_CLIENTE_CARGADO = null;
    private ModeloContacto DATOS_CLIENTE_CARGADO = null;
    private String[] vendedoresDisponibles = new String[0];
    private String[] domiciliariosDisponibles = new String[0];
    private boolean DESCUENTO_GENERAL_CARGADO = false;
    private final squemaFacturacion squemaFacturacion = new squemaFacturacion();
    private final squemaFacturacionElectronica squemaFacturacionElectronica = new squemaFacturacionElectronica();
    private final ConsumidorFacturacionElectronica consumidorFacturacionElectronica = new ConsumidorFacturacionElectronica();
    private final ServicioActualizacionPonderado servicioActualizacionPonderado = new ServicioActualizacionPonderado();
    private final FuncionalidadVentas funcionalidadVentas = new FuncionalidadVentas();
    private final DocumentosElectronicos documentosElectronicos = new DocumentosElectronicos();

    private final DaoDocumentos daoDocumentos = new DaoDocumentos();
    private final DaoConsecutivoDocumento daoConsecutivoDocumento = new DaoConsecutivoDocumento();
    private final DaoResoluciones daoResoluciones = new DaoResoluciones();
    private final DaoInicioSesion daoInicioSesion = new DaoInicioSesion();
    private final DaoFactura daoFactura = new DaoFactura();
    private final Procesos.Inventario.Dao.DaoDetalleProducto daoDetalleProducto = new Procesos.Inventario.Dao.DaoDetalleProducto();
    private boolean validandoCantidadDetalle;
    private final DaoOrdenServicio daoOrdenServicio = new DaoOrdenServicio();
    private final DaoCotizacion daoCotizacion = new DaoCotizacion();
    private final DaoPedido daoPedido = new DaoPedido();
    private final DaoPlanSepare daoPlanSepare = new DaoPlanSepare();
    private final DaoProducto daoProducto = new DaoProducto();
    private final DaoListaPrecio daoListaPrecio = new DaoListaPrecio();

    private ConversorDocumentoAFactura conversorDocumentoAFactura;

    private final Set<String> productosDisenados = new HashSet<>();

    private String idCreditoGenerado = "";

    boolean topeDescuento = false;
    private int cantDias = 0;

    private final boolean esFacturaCredito;
    private List<LineaProducto> lineasOriginales = new ArrayList<>();
    private ModeloDocumento documentoCargado;

    private boolean focusDiasPlazo = false, cambioMesa = false, plu = false, mesaCongelada = false,
            saltarPasosFactura = false, solicitudPermiso = false, pasandoACongelada = false,
            facturacionDesdeDocumentos = false, omitirImpresion = false;

    // Comprobante con el que corrieron las validaciones (ver validarCambioAComprobanteElectronico).
    private String tipoComprobanteValidado = "";

    // Fila a borrar mientras está abierto el modal de solicitud de permiso (-1 si no hay).
    private int filaProductoPorBorrar = -1;

    private String tipoProceso, loteGeneral = "", permisoNumero = "",
            terminal = "", loteCuentasCobro = "", fechaFacturaAutomatica = "";

    private PanelGruposCompacto panelGruposEmbebido;

    //NODOS
    private String ndPeluqueria = "", ndGuarderia = "", ndHospitalizacion = "", diasHospitalizacion = "",
            horasHospitalizacion = "", simbolo = "";

    public String getPermisoNumero() {
        return permisoNumero;
    }

    public void setPermisoNumero(String permisoNumero) {
        this.permisoNumero = permisoNumero;
    }

    public boolean isSolicitudPermiso() {
        return solicitudPermiso;
    }

    public void setSolicitudPermiso(boolean solicitudPermiso) {
        this.solicitudPermiso = solicitudPermiso;
    }

    public boolean isCambioMesa() {
        return cambioMesa;
    }

    public void setCambioMesa(boolean cambioMesa) {
        this.cambioMesa = cambioMesa;
    }

    public VistaFactura(String tipo) {
        initComponents();
        Vista.Estilos.TotalEnLetras.aplicar(txtTotal, txtTotalInformacion, txtTotalCredito);
        actualizarListasPrecio();

        this.instancias = Instancias.getInstancias();
        this.terminal = instancias.getTerminal();
        this.simbolo = instancias.getSimbolo();

        this.conversorDocumentoAFactura = funcionalidadVentas.inicializarConversorDocumentos(instancias, daoOrdenServicio, daoPedido, daoCotizacion, daoPlanSepare);
        setearOpcionesAlIniciar();

        if (tipo.equals(TipoDocumento.CREDITO.getValor())) {
            this.esFacturaCredito = true;
            this.tipoProceso = TipoDocumento.FACTURACION.getValor();
        } else {
            this.esFacturaCredito = false;
            this.tipoProceso = tipo;
        }

        modeloComprobantes = (DefaultTableModel) tblComprobantes.getModel();

        if (this.tipoProceso.equals(TipoDocumento.FACTURACION.getValor()) || this.tipoProceso.equals(TipoDocumento.MESA.getValor())) {
            actualizarTablaResoluciones();
            if (tblComprobantes.getRowCount() > 0) {
                tblComprobantes.setValueAt(true, 0, 2);
            }
        } else if (esNotaDebito()) {
            actualizarTablaResoluciones();
        }

        modeloPro = (DefaultTableModel) tblProductos.getModel();
        modeloPro.addTableModelListener(e -> actualizarBotonesMesa());
        modeloPro.addTableModelListener(this::validarCantidadDetalleEditada);
        instalarRecalculoAlTerminarEdicion();
        cmbVendedor.addItemListener(e -> actualizarBotonesMesa());
        txtObservaciones.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            @Override
            public void insertUpdate(javax.swing.event.DocumentEvent e) {
                actualizarBotonesMesa();
            }

            @Override
            public void removeUpdate(javax.swing.event.DocumentEvent e) {
                actualizarBotonesMesa();
            }

            @Override
            public void changedUpdate(javax.swing.event.DocumentEvent e) {
                actualizarBotonesMesa();
            }
        });

        TableColumn tc = tblProductos.getColumnModel().getColumn(37);
        TableCellEditor tce = new DefaultCellEditor(cmbListas) {
            @Override
            public java.awt.Component getTableCellEditorComponent(javax.swing.JTable table, Object value, boolean isSelected, int row, int column) {
                cargarListasDelProducto(row, value);
                return super.getTableCellEditorComponent(table, value, isSelected, row, column);
            }
        };
        tc.setCellEditor(tce);

        txtFechaFactura.setText(metodosGenerales.fecha());
        txtVencimiento.setText(metodosGenerales.fecha());
        setBorder(null);
        repaint();

        txtNit.requestFocus();
        btnModificar.setVisible(false);
        btnReImprimir.setVisible(false);

        actualizarVistaSegunTipoDocumento(tipo);
        actualizarResolucion(0);
        actualizarConsecutivo(0);
        inicializarPanelGruposEmbebido();
        aplicarDisenoFormulario();

        this.registerKeyboardAction(accion("guardarFactura"), "guardarFactura", KeyStroke.getKeyStroke(KeyEvent.VK_F3, 0), JComponent.WHEN_IN_FOCUSED_WINDOW);
        this.registerKeyboardAction(accion("productos"), "productos", KeyStroke.getKeyStroke(KeyEvent.VK_F6, 0), JComponent.WHEN_IN_FOCUSED_WINDOW);
        this.registerKeyboardAction(accion("limpiar"), "limpiar", KeyStroke.getKeyStroke(KeyEvent.VK_F7, 0), JComponent.WHEN_IN_FOCUSED_WINDOW);
        this.registerKeyboardAction(accion("aumentarCantidad"), "aumentarCantidad", KeyStroke.getKeyStroke(KeyEvent.VK_F8, 0), JComponent.WHEN_IN_FOCUSED_WINDOW);
        this.registerKeyboardAction(accion("disminuirCantidad"), "disminuirCantidad", KeyStroke.getKeyStroke(KeyEvent.VK_F9, 0), JComponent.WHEN_IN_FOCUSED_WINDOW);
        this.registerKeyboardAction(accion("terceros"), "terceros", KeyStroke.getKeyStroke(KeyEvent.VK_F10, 0), JComponent.WHEN_IN_FOCUSED_WINDOW);
        this.registerKeyboardAction(accion("valor"), "valor", KeyStroke.getKeyStroke(KeyEvent.VK_F11, 0), JComponent.WHEN_IN_FOCUSED_WINDOW);
        this.registerKeyboardAction(accion("reimprimir"), "reimprimir", KeyStroke.getKeyStroke(KeyEvent.VK_F12, 0), JComponent.WHEN_IN_FOCUSED_WINDOW);
        this.registerKeyboardAction(accion("subir"), "subir", KeyStroke.getKeyStroke(KeyEvent.VK_UP, 0), JComponent.WHEN_IN_FOCUSED_WINDOW);
    }

    private void setearOpcionesAlIniciar() {
        tblProductos.setDefaultRenderer(Object.class, new ModificarTablaVistaFactura(32, productosDisenados, 27));
        tblProductos.getColumnModel().getColumn(1).setCellRenderer(new WordWrapCellRenderer(productosDisenados, 32));
        instalarAjusteAltoDescripcion();
        chkSisteCredito.setEnabled(false);
        lbCupo.setVisible(false);
        pnlOcultar.setVisible(false);
        instalarLimpiezaSeleccionAlCerrarMenu();

        txtTotal.addPropertyChangeListener("text", new java.beans.PropertyChangeListener() {
            @Override
            public void propertyChange(java.beans.PropertyChangeEvent evt) {
                txtTotalInformacion.setText(txtTotal.getText());
            }
        });

        btnCambiarMesa.setVisible(false);
        btnPasarACongelada.setVisible(false);

        pnlCuentaCobro.setVisible(false);
        jtblComprobantes.setVisible(false);

        if (instancias.getConfiguraciones().isFacturaElectronica()) {
            txtDescGeneral.setVisible(false);
        } else {
            txtPorcentaje.setEditable(true);
        }

        if (!DatosMaestra.isImprimirCodigo()) {
            establecerPropiedadTabla(0, 0, 0, 0);
        }

        if (!instancias.getConfiguraciones().isMedico()) {
            establecerPropiedadTabla(17, 0, 0, 0);
            txtCopago.setVisible(false);
        }

        if (instancias.getConfiguraciones().isProductosDetallados() || instancias.getConfiguraciones().isParqueadero()) {
            establecerPropiedadTabla(27, 80, 100, 300);
        } else {
            establecerPropiedadTabla(27, 0, 0, 0);
        }

        if (DatosMaestra.getMostrarUbicacion().equals("SI")) {
            establecerPropiedadTabla(10, 50, 125, 155);
        } else {
            establecerPropiedadTabla(10, 0, 0, 0);
        }

        if (DatosMaestra.isDescuentoPorcentaje()) {
            establecerPropiedadTabla(5, 70, 80, 95);
            establecerPropiedadTabla(6, 0, 0, 0);
        } else {
            establecerPropiedadTabla(5, 0, 0, 0);
            establecerPropiedadTabla(6, 100, 110, 130);
        }

        establecerPropiedadTabla(3, 50, 65, 90);
        establecerPropiedadTabla(37, 45, 55, 70);
        establecerPropiedadTabla(38, 55, 65, 90);
        establecerPropiedadTabla(39, 55, 65, 90);
    }

    private void aplicarDisenoFormulario() {
        java.awt.Color fondo = Vista.Estilos.EstiloFormulario.FONDO_PANTALLA;
        pnlFormulario.setBackground(fondo);
        jScrollPane2.getViewport().setBackground(fondo);
        jScrollPane2.setBorder(null);
        tapControl.setBackground(fondo);
        jPanel2.setBackground(fondo);
        jPanel2.setBorder(javax.swing.BorderFactory.createEmptyBorder());
        Vista.Estilos.EstiloFormulario.marcar(jPanel2);

        Vista.Estilos.EstiloFormulario.tarjeta(jPanel7, 0, 4);
        for (javax.swing.JLabel etiqueta : new javax.swing.JLabel[]{lbProducto1, lbProducto, lbVendedor1, lbCargarDocumento}) {
            Vista.Estilos.EstiloFormulario.etiqueta(etiqueta);
        }
        Vista.Estilos.EstiloFormulario.campo(txtCantidad, 16);
        Vista.Estilos.EstiloFormulario.campo(txtCodigoProducto, 15);
        Vista.Estilos.EstiloFormulario.campo(txtPorcentaje, 14);
        Vista.Estilos.EstiloFormulario.campo(txtCargar, 14);
        Vista.Estilos.EstiloFormulario.botonIcono(btnBusProd, Vista.Estilos.IconoAccion.Tipo.BUSCAR, "Buscar productos (F6)");
        Vista.Estilos.EstiloFormulario.boton(btnPasarACongelada, null, Vista.Estilos.EstiloFormulario.Variante.CONTORNO);
        Vista.Estilos.EstiloFormulario.boton(btnCambiarMesa, null, Vista.Estilos.EstiloFormulario.Variante.CONTORNO);

        Vista.Estilos.EstiloFormulario.tablaSinRenderizador(scrProductos1, tblProductos);
        javax.swing.table.TableColumn columnaLista = tblProductos.getColumnModel().getColumn(37);
        columnaLista.setMinWidth(55);
        columnaLista.setMaxWidth(55);
        columnaLista.setPreferredWidth(55);
        javax.swing.table.TableColumn columnaImpoconsumo = tblProductos.getColumnModel().getColumn(8);
        columnaImpoconsumo.setMinWidth(0);
        columnaImpoconsumo.setMaxWidth(0);
        columnaImpoconsumo.setPreferredWidth(0);
        Vista.Estilos.EstiloFormulario.anchoMinimoEncabezados(tblProductos);
        pnlGrupos.setBackground(fondo);

        Vista.Estilos.EstiloFormulario.boton(btnGuardar, Vista.Estilos.IconoAccion.Tipo.GUARDAR, Vista.Estilos.EstiloFormulario.Variante.PRIMARIO);
        Vista.Estilos.EstiloFormulario.boton(btnReImprimir, Vista.Estilos.IconoAccion.Tipo.IMPRIMIR, Vista.Estilos.EstiloFormulario.Variante.CONTORNO);
        Vista.Estilos.EstiloFormulario.boton(btnModificar, Vista.Estilos.IconoAccion.Tipo.EDITAR, Vista.Estilos.EstiloFormulario.Variante.CONTORNO);
        Vista.Estilos.EstiloFormulario.boton(btnLimpiar, Vista.Estilos.IconoAccion.Tipo.LIMPIAR, Vista.Estilos.EstiloFormulario.Variante.SECUNDARIO);
        Vista.Estilos.EstiloFormulario.boton(btnInformacionAdicional, Vista.Estilos.IconoAccion.Tipo.DOCUMENTO, Vista.Estilos.EstiloFormulario.Variante.CONTORNO);
        btnReImprimir.setToolTipText("F12");
        btnLimpiar.setToolTipText("F7");

        lbTotalDescuento1.setText("Unidades:");
        lbTotalDescuento2.setText("Productos:");
        Vista.Estilos.EstiloFormulario.etiquetaSecundaria(lbTotalDescuento1, 13);
        Vista.Estilos.EstiloFormulario.etiquetaSecundaria(lbTotalDescuento2, 13);
        Vista.Estilos.EstiloFormulario.valor(txtCantUnidades, 14);
        Vista.Estilos.EstiloFormulario.valor(txtCantProductos, 14);
        txtTotal.setFont(new java.awt.Font("Arial", java.awt.Font.BOLD, 24));
        txtTotal.setForeground(Vista.Estilos.EstiloModal.ENCABEZADO);
        jSeparator4.setForeground(Vista.Estilos.EstiloFormulario.BORDE_TARJETA);
        jSeparator4.setBackground(Vista.Estilos.EstiloFormulario.TARJETA);

        Vista.Estilos.EstiloFormulario.tarjeta(jPanel3, 8, 12);
        pnlBotones.setOpaque(false);
        jPanel8.setOpaque(false);
        reorganizarPie();
    }

    private void reorganizarPie() {
        javax.swing.JButton[] botones = {btnGuardar, btnReImprimir, btnModificar, btnLimpiar, btnInformacionAdicional};

        jPanel3.removeAll();
        javax.swing.GroupLayout botonesLayout = new javax.swing.GroupLayout(pnlBotones);
        pnlBotones.removeAll();
        pnlBotones.setLayout(botonesLayout);
        botonesLayout.setAutoCreateGaps(true);
        javax.swing.GroupLayout.SequentialGroup horizontal = botonesLayout.createSequentialGroup();
        javax.swing.GroupLayout.ParallelGroup vertical = botonesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER);
        for (javax.swing.JButton boton : botones) {
            horizontal.addComponent(boton);
            vertical.addComponent(boton, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE);
        }
        botonesLayout.setHorizontalGroup(horizontal);
        botonesLayout.setVerticalGroup(vertical);

        javax.swing.GroupLayout pieLayout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(pieLayout);
        pieLayout.setHorizontalGroup(pieLayout.createSequentialGroup()
                .addComponent(pnlBotones, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(12, 12, Short.MAX_VALUE)
                .addComponent(jPanel8, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(14)
                .addComponent(jSeparator4, javax.swing.GroupLayout.PREFERRED_SIZE, 2, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(14)
                .addComponent(txtTotal, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE));
        pieLayout.setVerticalGroup(pieLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                .addComponent(pnlBotones, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addComponent(jPanel8, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addComponent(jSeparator4, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addComponent(txtTotal, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE));

        jPanel3.revalidate();
        jPanel3.repaint();
    }

    private void establecerPropiedadTabla(int columna, int min, int pref, int max) {
        tblProductos.getColumnModel().getColumn(columna).setMinWidth(min);
        tblProductos.getColumnModel().getColumn(columna).setPreferredWidth(pref);
        tblProductos.getColumnModel().getColumn(columna).setMaxWidth(max);
    }

    private ActionListener accion(final String opc) {
        ActionListener a = new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                switch (opc) {
                    case "limpiar":
                        if ((btnLimpiar.isEnabled()) && (btnLimpiar.isVisible())) {
                            btnLimpiarActionPerformed(null);
                        }
                        break;
                    case "guardarFactura":
                        if ((btnGuardar.isEnabled()) && (btnGuardar.isVisible())) {
                            btnGuardarActionPerformed(null);
                        }
                        break;
                    case "productos":
                        if ((btnBusProd.isEnabled()) && (btnBusProd.isVisible())) {
                            btnBusProdActionPerformed(null);
                        }
                        break;
                    case "reimprimir": {
                        if (!tipoProceso.equals("mesa")) {
                            try {
                                instancias.getReimpresion().setSelected(true);
                            } catch (PropertyVetoException ex) {
                                Logger.getLogger(VistaFactura.class.getName()).log(Level.SEVERE, null, ex);
                            }
                        }
                    }
                    break;
                    case "terceros":
                        if ((btnBuscTerceros.isEnabled()) && (btnBuscTerceros.isVisible())) {
                            btnBuscTercerosActionPerformed(null);
                        }
                        break;
                    case "modificar":
                        if ((btnModificar.isEnabled()) && (btnModificar.isVisible())) {
                            btnModificarActionPerformed(null);
                        }
                        break;
                    case "valor":
                        if (tblProductos.getSelectedRow() > -1) {
                            tblProductos.editCellAt(tblProductos.getSelectedRow(), 2);
                            tblProductos.setColumnSelectionInterval(2, 2);
                            tblProductos.transferFocus();
                        }
                        break;
                    case "subir":
//                        if (tblProductos.getSelectedRow() > -1) {
////                            tblProductos.editCellAt(tblProductos.getSelectedRow());
//                            tblProductos.setColumnSelectionInterval(tblProductos.getSelectedRow() - 1, tblProductos.getSelectedRow() - 1);
//                            tblProductos.transferFocus();
//                        }
//                        break;
                    case "aumentarCantidad":
                        if (tblProductos.getSelectedRow() > -1) {
                            String idBodega = Bodegas.predeterminada();
                            ModeloProducto nodo = daoProducto.obtenerDatosProducto(tblProductos.getValueAt(tblProductos.getSelectedRow(), 32).toString(), idBodega);

                            if (!nodo.getUsuario().equals("ADMIN") && !tipoProceso.equals("cotizacion")) {
                                ControladorAlertas.alert("La cantidad no se puede aumentar");
                                return;
                            }

                            BigDecimal num = big.getBigDecimal(tblProductos.getValueAt(tblProductos.getSelectedRow(), 3));
                            num = num.add(BigDecimal.ONE);

                            if (num.compareTo(BigDecimal.ZERO) <= 0) {
                                tblProductos.setValueAt(BigDecimal.ONE, tblProductos.getSelectedRow(), 3);
                            } else {
                                tblProductos.setValueAt(num, tblProductos.getSelectedRow(), 3);
                            }

                            calcularTabla(tblProductos.getSelectedRow(), false);
                        }
                        break;
                    case "disminuirCantidad":
                        if (tblProductos.getSelectedRow() > -1) {
                            ModeloProducto nodo = daoProducto.obtenerDatosProducto(tblProductos.getValueAt(tblProductos.getSelectedRow(), 32).toString(), Bodegas.predeterminada());

                            if (!nodo.getUsuario().equals("ADMIN") && !tipoProceso.equals("cotizacion")) {
                                return;
                            }

                            BigDecimal num = big.getBigDecimal(tblProductos.getValueAt(tblProductos.getSelectedRow(), 3));
                            num = num.subtract(BigDecimal.ONE);

                            if (num.compareTo(BigDecimal.ZERO) <= 0) {
                                tblProductos.setValueAt(BigDecimal.ONE, tblProductos.getSelectedRow(), 3);
                            } else {
                                tblProductos.setValueAt(num, tblProductos.getSelectedRow(), 3);
                            }
                            calcularTabla(tblProductos.getSelectedRow(), false);

                        }
                        break;
                }
            }
        };
        return a;
    }

    private void instalarRecalculoAlTerminarEdicion() {
        tblProductos.putClientProperty("terminateEditOnFocusLost", Boolean.TRUE);
        tblProductos.addPropertyChangeListener("tableCellEditor", evento -> {
            if (evento.getNewValue() != null) {
                return;
            }
            final int fila = tblProductos.getEditingRow();
            final int columna = tblProductos.getEditingColumn();
            if (fila < 0) {
                return;
            }
            SwingUtilities.invokeLater(() -> recalcularFilaEditada(fila, columna));
        });
    }

    private void recalcularFilaEditada(int fila, int columna) {
        if (fila >= modeloPro.getRowCount() || modeloPro.getValueAt(fila, Constantes.COLUMNA_ID_SISTEMA) == null) {
            return;
        }
        if (columna == Constantes.COLUMNA_COPAGO) {
            actualizarCopago(fila);
        }
        calcularTabla(fila, false);
    }

    private void instalarAjusteAltoDescripcion() {
        tblProductos.getModel().addTableModelListener(new javax.swing.event.TableModelListener() {
            @Override
            public void tableChanged(javax.swing.event.TableModelEvent e) {
                if (e.getColumn() == javax.swing.event.TableModelEvent.ALL_COLUMNS || e.getColumn() == 1) {
                    SwingUtilities.invokeLater(new Runnable() {
                        @Override
                        public void run() {
                            ajustarAltoFilasDescripcion();
                        }
                    });
                }
            }
        });

        tblProductos.addComponentListener(new java.awt.event.ComponentAdapter() {
            @Override
            public void componentResized(java.awt.event.ComponentEvent e) {
                ajustarAltoFilasDescripcion();
            }
        });

        tblProductos.getColumnModel().addColumnModelListener(new javax.swing.event.TableColumnModelListener() {
            @Override
            public void columnAdded(javax.swing.event.TableColumnModelEvent e) {
            }

            @Override
            public void columnRemoved(javax.swing.event.TableColumnModelEvent e) {
            }

            @Override
            public void columnMoved(javax.swing.event.TableColumnModelEvent e) {
            }

            @Override
            public void columnMarginChanged(javax.swing.event.ChangeEvent e) {
                ajustarAltoFilasDescripcion();
            }

            @Override
            public void columnSelectionChanged(javax.swing.event.ListSelectionEvent e) {
            }
        });
    }

    private void ajustarAltoFilasDescripcion() {
        int ancho = tblProductos.getColumnModel().getColumn(1).getWidth();
        if (ancho <= 0) {
            return;
        }

        int altoMinimo = tblProductos.getRowHeight();
        for (int fila = 0; fila < tblProductos.getRowCount(); fila++) {
            int alto = Math.max(altoMinimo, WordWrapCellRenderer.altoRequerido(tblProductos, tblProductos.getValueAt(fila, 1), ancho));
            if (tblProductos.getRowHeight(fila) != alto) {
                tblProductos.setRowHeight(fila, alto);
            }
        }
    }

    static class WordWrapCellRenderer extends JTextArea implements TableCellRenderer {

        private static final Color VERDE_PRODUCTO_DISENADO = new Color(210, 245, 208);
        private static final int MARGEN_HORIZONTAL = 8;

        private final Set<String> productosDisenados;
        private final int columnaIdSistema;

        WordWrapCellRenderer(Set<String> productosDisenados, int columnaIdSistema) {
            this.productosDisenados = productosDisenados;
            this.columnaIdSistema = columnaIdSistema;
            setLineWrap(true);
            setWrapStyleWord(true);
            setOpaque(true);
        }

        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
            setFont(table.getFont());
            setText(value == null ? "" : value.toString());

            int ancho = table.getColumnModel().getColumn(column).getWidth();
            setBorder(javax.swing.BorderFactory.createEmptyBorder(0, MARGEN_HORIZONTAL, 0, MARGEN_HORIZONTAL));
            setSize(ancho, Short.MAX_VALUE);
            int altoTexto = getPreferredSize().height;
            int margenSuperior = Math.max(1, (table.getRowHeight(row) - altoTexto) / 2);
            setBorder(javax.swing.BorderFactory.createEmptyBorder(margenSuperior, MARGEN_HORIZONTAL, 1, MARGEN_HORIZONTAL));

            if (isSelected) {
                setForeground(table.getSelectionForeground());
                setBackground(table.getSelectionBackground());
            } else {
                setForeground(Vista.Estilos.EstiloModal.TEXTO);
                setBackground(esFilaDeProductoDisenado(table, row) ? VERDE_PRODUCTO_DISENADO : Vista.Estilos.EstiloFormulario.fondoFila(row));
            }

            return this;
        }

        static int altoRequerido(JTable table, Object value, int ancho) {
            JTextArea medida = new JTextArea();
            medida.setLineWrap(true);
            medida.setWrapStyleWord(true);
            medida.setFont(table.getFont());
            medida.setBorder(javax.swing.BorderFactory.createEmptyBorder(1, MARGEN_HORIZONTAL, 1, MARGEN_HORIZONTAL));
            medida.setText(value == null ? "" : value.toString());
            medida.setSize(ancho, Short.MAX_VALUE);
            return medida.getPreferredSize().height;
        }

        private boolean esFilaDeProductoDisenado(JTable table, int row) {
            Object idSistema = table.getValueAt(row, columnaIdSistema);
            return idSistema != null && productosDisenados.contains(idSistema.toString());
        }
    }

    public void actualizarVistaSegunTipoDocumento(String tipo) {
        boolean ordenServicioAutomotor = instancias.getConfiguraciones().isOrdenServicio()
                && instancias.getConfiguraciones().isServicioAutomotor();
        lbPlaca.setVisible(ordenServicioAutomotor);
        txtPlaca.setVisible(ordenServicioAutomotor);
        btnBuscarPlaca.setVisible(ordenServicioAutomotor);

        tapControl.remove(pnlCredito);
        tapControl.remove(pnlFacturacionAutomatica);

        if (this.esFacturaCredito) {
            tapControl.addTab("Datos Créditos", pnlCredito);
        }

        switch (tipo) {
            case "credito":
                lbTitulo.setText("CREDITOS");
                lbCargarDocumento.setVisible(false);
                txtCargar.setVisible(false);
                txtDiasPlazo.setEnabled(false);
                modeloCredito = (DefaultTableModel) tblCuotas.getModel();
                dtFechaDesenvolso.setFormat(2);
                dtFechaDesenvolso.setSelectedDate(metodos.haciaDate2(metodosGenerales.fecha()));
                break;
            case "facturacion":
                lbTitulo.setText("FACTURACIÓN");
                lbNumeroDocumento.setText(DatosMaestra.getTituloFactura());
                jtblComprobantes.setVisible(true);
                break;
            case "cotizacion":
                lbTitulo.setText("COTIZACIÓN");
                lbNumeroDocumento.setText("Cotización No.");
                btnGuardar.setText("GUARDAR");
                btnReImprimir.setVisible(false);
                lbFechaVencimiento.setVisible(false);
                txtVencimiento.setVisible(false);
                lbDiasPlazo.setEnabled(false);
                txtDiasPlazo.setEnabled(false);
                chkSisteCredito.setEnabled(false);
                txtTurno.setVisible(false);
                lbOtroConsecutivo.setVisible(false);

                break;
            case "orden":
                lbTitulo.setText("ORDEN DE SERVICIO");
                lbNumeroDocumento.setText("Orden No.");
                btnGuardar.setText("GUARDAR");
                lbFechaVencimiento.setVisible(false);
                txtVencimiento.setVisible(false);
                lbDiasPlazo.setEnabled(false);
                txtDiasPlazo.setEnabled(false);
                chkSisteCredito.setEnabled(false);
                btnReImprimir.setVisible(false);
                break;
            case "pedido":
                lbTitulo.setText("PEDIDOS");
                lbNumeroDocumento.setText("Pedido No.");
                btnGuardar.setText("GUARDAR");
                lbFechaVencimiento.setVisible(false);
                txtVencimiento.setVisible(false);
                lbDiasPlazo.setEnabled(false);
                txtDiasPlazo.setEnabled(false);
                chkSisteCredito.setEnabled(false);
                txtDescGeneral.setVisible(false);
                break;
            case "separe":
                lbTitulo.setText("PLAN SEPARE");
                lbNumeroDocumento.setText("Separe No.");
                btnGuardar.setText("GENERAR");
                btnReImprimir.setVisible(false);
                lbCargarDocumento.setVisible(false);
                txtCargar.setVisible(false);
                break;
            case "cuentaCobro":
                lbTitulo.setText("CUENTAS DE COBRO");
                lbNumeroDocumento.setText("Plantilla No.");
                btnGuardar.setText("GUARDAR");
                pnlCuentaCobro.setVisible(true);
                txtDiasPlazo.setEnabled(false);
                txtVencimiento.setVisible(false);
                lbFechaVencimiento.setVisible(false);
                lbOtroConsecutivo.setVisible(false);
                txtTurno.setVisible(false);
                btnReImprimir.setVisible(false);
                break;
            case "mesa":
                btnGuardar.setText("GUARDAR");
                lbCargarDocumento.setVisible(false);
                txtCargar.setVisible(false);

                if (instancias.getConfiguraciones().isRestaurante()) {
                    lbTitulo.setText(instancias.getTitulo() != null ? instancias.getTitulo() : "MESAS");
                    lbNumeroDocumento.setText("MESA No.");
                } else {
                    lbTitulo.setText("CONGELADA");
                    lbNumeroDocumento.setText("CONGELADA No.");
                }
                jtblComprobantes.setVisible(true);
                break;
            case "notaDebito":
                lbTitulo.setText("NOTAS DÉBITO");
                lbNumeroDocumento.setText("Nota Débito No.");
                btnReImprimir.setVisible(false);
                lbCargarDocumento.setVisible(false);
                txtCargar.setVisible(false);
                jtblComprobantes.setVisible(true);
                break;
        }

        actualizarCamposNotaDebito();

        if (DatosMaestra.isVentasContadoPredeterminado()) {
            cargar1010();
        }

        actualizarVistaConsecutivo();
    }

    public void borrarAdiciones() {
        tblProductos.removeEditor();

        for (int i = modeloPro.getRowCount() - 1; i >= 0; i--) {
            Object valor = modeloPro.getValueAt(i, 31);

            if ("PRODUCTO-AGREGADO".equals(valor)) {
                modeloPro.removeRow(i);
            }
        }
    }

    public void actualizarConsecutivo(int fila) {
        String prefijo = "", consecutivo = "";

        if (documentoCargado != null) {
            return;
        }

        if (null != tipoProceso) {
            switch (tipoProceso) {
                case "facturacion":
                    if (null != tblComprobantes.getValueAt(fila, 8)) {
                        prefijo = tblComprobantes.getValueAt(fila, 8).toString();
                    }

                    if (null == tblComprobantes.getValueAt(fila, 9)) {
                        ControladorAlertas.alert("Resolución sin consecutivo, verifique para que pueda continuar");
                        return;
                    } else {
                        consecutivo = tblComprobantes.getValueAt(fila, 9).toString();
                    }

                    lbNoFactura.setText(prefijo + consecutivo);
                    break;
                case "orden":
                    lbNoFactura.setText((String) instancias.getSql().getNumConsecutivo("OSERV")[0]);
                    break;
                case "cotizacion":
                    lbNoFactura.setText((String) instancias.getSql().getNumConsecutivo("COTI")[0]);
                    break;
                case "pedido":
                    lbNoFactura.setText((String) instancias.getSql().getNumConsecutivo("PEDIDO")[0]);
                    break;
                case "separe":
                    lbNoFactura.setText((String) instancias.getSql().getNumConsecutivo("SEPARE")[0]);
                    break;
                case "cuentaCobro":
                    lbNoFactura.setText((String) instancias.getSql().getNumConsecutivo("CCOBRO")[0]);
                    break;
                case "notaDebito":
                    lbNoFactura.setText(obtenerPrefijoNotaDebito() + instancias.getSql().getNumConsecutivo("ND")[0]);
                    break;
                case "mesa":
                    if (!mesaCongelada && !lbTitulo.getText().equals("DOMICILIO")) {
                        lbNoFactura.setText((String) instancias.getSql().getNumConsecutivo("CONGELADA")[0]);
                    }

                    if (lbTitulo.getText().equals("DOMICILIO")) {
                        if (null != tblComprobantes.getValueAt(fila, 8)) {
                            prefijo = tblComprobantes.getValueAt(fila, 8).toString();
                        }

                        if (null == tblComprobantes.getValueAt(fila, 9)) {
                            ControladorAlertas.alert("Resolución sin consecutivo, verifique para que pueda continuar");
                            return;
                        } else {
                            consecutivo = tblComprobantes.getValueAt(fila, 9).toString();
                        }

                        lbNoFactura.setText(prefijo + consecutivo);
                    }
                    break;
            }
        }
    }

    public int obtenerDocumento() {
        int fila = 0;
        for (int i = 0; i < tblComprobantes.getRowCount(); i++) {
            if ((Boolean) tblComprobantes.getValueAt(i, 2)) {
                fila = i;
            }
        }
        return fila;
    }

    public void generarImpresion(String factura) {
        String observaciones = txtObservaciones.getText();
        String legal = textoImpresion(instancias::getLegal);
        String pie = textoImpresion(instancias::getPie);
        ServicioImpresionDocumentos servicio = new ServicioImpresionDocumentos();

        switch (tipoProceso) {
            case "facturacion":
            case "mesa":
                imprimirFactura(funcionalidadVentas
                        .construirDatosImpresionFactura(instancias, rdMediaCarta.isSelected(), rdCarta.isSelected())
                        .setFactura(factura)
                        .setObservaciones(observaciones)
                        .setLegal(legal)
                        .setPie(pie)
                        .setGrupos(DatosMaestra.isImpresionPorGrupo() ? gruposDeProductos() : null));
                break;

            case "notaDebito":
                imprimirFactura(TipoDocumentoImpresion.NOTA_DEBITO, funcionalidadVentas
                        .construirDatosImpresionFactura(instancias, rdMediaCarta.isSelected(), rdCarta.isSelected())
                        .setTipoDocumento(TipoDocumento.NOTA_DEBITO)
                        .setTitulo("")
                        .setFactura(factura)
                        .setObservaciones(observaciones)
                        .setLegal(legal)
                        .setPie(pie));
                break;

            case "cotizacion":
                imprimirDocumento(TipoDocumentoImpresion.COTIZACION, datosDocumento(TipoDocumento.COTIZACION, factura,
                        instancias.getInformacionEmpresa(), observaciones, legal, pie));
                break;

            case "orden":
                imprimirDocumento(TipoDocumentoImpresion.ORDEN_SERVICIO, datosDocumento(TipoDocumento.ORDER_SERVICIO, factura,
                        instancias.getInformacionEmpresa(), observaciones, legal, pie));
                break;

            case "pedido":
                imprimirDocumento(TipoDocumentoImpresion.PEDIDO, datosDocumento(TipoDocumento.PEDIDO, factura,
                        instancias.getInformacionEmpresa(), observaciones, legal, pie));
                break;

            case "separe":
                imprimirDocumento(TipoDocumentoImpresion.PLAN_SEPARE, datosDocumento(TipoDocumento.PLAN_SEPARE, factura,
                        instancias.getInformacionEmpresa(), observaciones, legal, pie));
                break;
        }
    }

    private DatosImpresionFactura datosDocumento(TipoDocumento tipo, String numero, String informacionEmpresa,
            String observaciones, String legal, String pie) {
        return funcionalidadVentas
                .construirDatosImpresionFactura(instancias, rdMediaCarta.isSelected(), rdCarta.isSelected())
                .setTipoDocumento(tipo)
                .setTitulo("")
                .setInformacionEmpresa(metodosGenerales.convertToMultiline(informacionEmpresa))
                .setFactura(numero)
                .setObservaciones(observaciones)
                .setLegal(legal)
                .setPie(pie);
    }

    private void imprimirDocumento(TipoDocumentoImpresion tipoImpresion, DatosImpresionFactura datos) {
        GeneradorReporteFactura generador = new GeneradorReporteFactura(instancias);
        new ServicioImpresionDocumentos().imprimir(tipoImpresion, (copia, imprimirDirecto)
                -> generador.imprimirFactura(datos, ServicioImpresionDocumentos.etiquetaSoloCopias(copia), imprimirDirecto));
    }

    private boolean esMesaSinFacturar() {
        return TipoDocumento.MESA.getValor().equals(tipoProceso) && !"DOMICILIO".equals(lbTitulo.getText());
    }

    private void imprimirFactura(DatosImpresionFactura datos) {
        imprimirFactura(TipoDocumentoImpresion.FACTURA, datos);
    }

    private void imprimirFactura(TipoDocumentoImpresion tipo, DatosImpresionFactura datos) {
        GeneradorReporteFactura generador = new GeneradorReporteFactura(instancias);
        new ServicioImpresionDocumentos().imprimir(tipo, (copia, imprimirDirecto)
                -> generador.imprimirFactura(datos, ServicioImpresionDocumentos.etiquetaCopia(copia), imprimirDirecto));
    }

    private DatosImpresionFactura datosFacturaOrdenMedica(String factura) {
        return funcionalidadVentas
                .construirDatosImpresionFactura(instancias, rdMediaCarta.isSelected(), rdCarta.isSelected())
                .setTitulo("")
                .setFactura(factura)
                .setInformacionEmpresa(instancias.getInformacionEmpresaCompleto())
                .setObservaciones(txtObservaciones.getText())
                .setLegal(textoImpresion(instancias::getLegal))
                .setPie(textoImpresion(instancias::getPie));
    }

    private List<String> gruposDeProductos() {
        Set<String> grupos = new LinkedHashSet<>();
        for (int i = 0; i < tblProductos.getRowCount(); i++) {
            Object grupo = tblProductos.getValueAt(i, 34);
            grupos.add(grupo == null ? "" : grupo.toString());
        }
        return new ArrayList<>(grupos);
    }

    private String textoImpresion(Supplier<String> proveedor) {
        try {
            String valor = proveedor.get();
            return valor == null ? "" : valor;
        } catch (Exception e) {
            return "";
        }
    }

    public void setTipo() {
        if (DatosMaestra.getTipoImpresionPredeterminado().equals("pos")) {
            rdPos.setSelected(true);
        } else if (DatosMaestra.getTipoImpresionPredeterminado().equals("facturaCompleta")) {
            rdCarta.setSelected(true);
        } else {
            rdMediaCarta.setSelected(true);
        }
        aplicarBloqueoImpresion(filaResolucionSeleccionada());
    }

    private int filaResolucionSeleccionada() {
        for (int i = 0; i < tblComprobantes.getRowCount(); i++) {
            if (Boolean.TRUE.equals(tblComprobantes.getValueAt(i, 2))) {
                return i;
            }
        }
        return -1;
    }

    private void aplicarBloqueoImpresion(int fila) {
        Object tipo = !esNotaDebito() && fila >= 0 && fila < tblComprobantes.getRowCount() ? tblComprobantes.getValueAt(fila, 7) : null;
        boolean resolucionPos = Constantes.FACTURACION_ELECTRONICA_POS.equals(tipo);
        boolean resolucionElectronica = Constantes.FACTURACION_ELECTRONICA.equals(tipo);
        if (resolucionPos) {
            rdPos.setSelected(true);
        } else if (resolucionElectronica) {
            rdCarta.setSelected(true);
        }
        rdPos.setEnabled(!resolucionElectronica);
        rdCarta.setEnabled(!resolucionPos);
        rdMediaCarta.setEnabled(!resolucionPos && !resolucionElectronica);
    }

    public int getCantidadProductos() {
        return tblProductos.getRowCount();
    }

    public boolean isPlu() {
        return plu;
    }

    public void setPlu(boolean plu) {
        this.plu = plu;
    }

    public void setCantDias(int dias) {
        cantDias = dias;
    }

    BigDecimal NC = null;

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPopupMenu1 = new javax.swing.JPopupMenu();
        popBorrar = new javax.swing.JMenuItem();
        buttonGroup1 = new javax.swing.ButtonGroup();
        grupoTipoFactura = new javax.swing.ButtonGroup();
        grupoTipoImpresion = new javax.swing.ButtonGroup();
        grpCopago = new javax.swing.ButtonGroup();
        jScrollPane2 = new javax.swing.JScrollPane();
        pnlFormulario = new javax.swing.JPanel();
        tapControl = new javax.swing.JTabbedPane();
        jPanel2 = new Vista.Estilos.Componentes.PanelTarjeta();
        scrProductos1 = new javax.swing.JScrollPane();
        tblProductos = new Vista.Estilos.Componentes.TablaEstilo();
        pnlGrupos = new javax.swing.JPanel();
        jPanel7 = new Vista.Estilos.Componentes.PanelTarjeta();
        lbProducto1 = new Vista.Estilos.Componentes.Etiqueta();
        txtCantidad = new Vista.Estilos.Componentes.CampoTexto();
        lbProducto = new Vista.Estilos.Componentes.Etiqueta();
        txtCodigoProducto = new Vista.Estilos.Componentes.CampoTexto();
        btnBusProd = new Vista.Estilos.Componentes.BotonAccion();
        btnPasarACongelada = new Vista.Estilos.Componentes.BotonAccion();
        btnCambiarMesa = new Vista.Estilos.Componentes.BotonAccion();
        txtPorcentaje = new Vista.Estilos.Componentes.CampoTexto();
        lbVendedor1 = new Vista.Estilos.Componentes.Etiqueta();
        lbCargarDocumento = new Vista.Estilos.Componentes.Etiqueta();
        txtCargar = new Vista.Estilos.Componentes.CampoTexto();
        pnlCredito = new Vista.Estilos.Componentes.PanelTarjeta();
        lbVendedor8 = new Vista.Estilos.Componentes.Etiqueta();
        cmbTipoPlazo = new Vista.Estilos.Componentes.CampoLista();
        lbTelefono3 = new Vista.Estilos.Componentes.Etiqueta();
        txtCuotas = new Vista.Estilos.Componentes.CampoTexto();
        jScrollPane3 = new javax.swing.JScrollPane();
        tblCuotas = new Vista.Estilos.Componentes.TablaEstilo();
        txtInteres = new Vista.Estilos.Componentes.CampoTexto();
        lbDireccion3 = new Vista.Estilos.Componentes.Etiqueta();
        txtTotalIntereses = new Vista.Estilos.Componentes.CampoTexto();
        lbDireccion4 = new Vista.Estilos.Componentes.Etiqueta();
        txtValorCredito = new Vista.Estilos.Componentes.CampoTexto();
        lbDireccion5 = new Vista.Estilos.Componentes.Etiqueta();
        dtFechaDesenvolso = new datechooser.beans.DateChooserCombo();
        lbCelular1 = new Vista.Estilos.Componentes.Etiqueta();
        lbDireccion6 = new Vista.Estilos.Componentes.Etiqueta();
        txtCuotaInicial = new Vista.Estilos.Componentes.CampoTexto();
        txtTotalCredito = new Vista.Estilos.Componentes.CampoTexto();
        lbDireccion7 = new Vista.Estilos.Componentes.Etiqueta();
        lbDireccion8 = new Vista.Estilos.Componentes.Etiqueta();
        txtValorVenta = new Vista.Estilos.Componentes.CampoTexto();
        pnlFacturacionAutomatica = new javax.swing.JPanel();
        jPanel5 = new javax.swing.JPanel();
        jSeparator1 = new javax.swing.JSeparator();
        lbVendedor10 = new Vista.Estilos.Componentes.Etiqueta();
        dtHasta = new datechooser.beans.DateChooserCombo();
        chkSinEstablecer = new javax.swing.JCheckBox();
        dtDesde = new datechooser.beans.DateChooserCombo();
        lbVendedor9 = new Vista.Estilos.Componentes.Etiqueta();
        lbVendedor7 = new Vista.Estilos.Componentes.Etiqueta();
        cmbPeriodicidad = new Vista.Estilos.Componentes.CampoLista();
        lbVendedor11 = new Vista.Estilos.Componentes.Etiqueta();
        lbVendedor12 = new Vista.Estilos.Componentes.Etiqueta();
        txtCantIncremento = new Vista.Estilos.Componentes.CampoTexto();
        txtCantFacturados = new Vista.Estilos.Componentes.CampoTexto();
        lbVendedor13 = new Vista.Estilos.Componentes.Etiqueta();
        txtUltimaFacturaFecha = new Vista.Estilos.Componentes.CampoTexto();
        pnlOcultar = new javax.swing.JPanel();
        lbNoFactura = new Vista.Estilos.Componentes.CampoTexto();
        lbNumeroDocumento = new Vista.Estilos.Componentes.Etiqueta();
        pnlDatosAdicionales = new javax.swing.JPanel();
        lbNit = new Vista.Estilos.Componentes.Etiqueta();
        lbRazonSocial = new Vista.Estilos.Componentes.Etiqueta();
        txtNit = new Vista.Estilos.Componentes.CampoTexto();
        txtNombre = new Vista.Estilos.Componentes.CampoTexto();
        btnBuscTerceros = new Vista.Estilos.Componentes.BotonAccion();
        jSeparator2 = new javax.swing.JSeparator();
        jtblComprobantes = new javax.swing.JScrollPane();
        tblComprobantes = new Vista.Estilos.Componentes.TablaEstilo();
        lbObservaciones = new Vista.Estilos.Componentes.Etiqueta();
        lbCar = new Vista.Estilos.Componentes.Etiqueta();
        jScrollPane1 = new javax.swing.JScrollPane();
        txtObservaciones = new javax.swing.JTextArea();
        jSeparator3 = new javax.swing.JSeparator();
        lbDiasPlazo = new Vista.Estilos.Componentes.Etiqueta();
        txtDiasPlazo = new Vista.Estilos.Componentes.CampoTexto();
        lbFechaVencimiento = new Vista.Estilos.Componentes.Etiqueta();
        cmbVendedor = new Vista.Estilos.Componentes.CampoLista();
        jPanel6 = new javax.swing.JPanel();
        rdPos = new javax.swing.JRadioButton();
        rdCarta = new javax.swing.JRadioButton();
        rdMediaCarta = new javax.swing.JRadioButton();
        txtVencimiento = new Vista.Estilos.Componentes.CampoTexto();
        chkSisteCredito = new javax.swing.JCheckBox();
        lbCupo = new Vista.Estilos.Componentes.Etiqueta();
        jPanel1 = new javax.swing.JPanel();
        txtTotalInformacion = new Vista.Estilos.Componentes.Etiqueta();
        lbSubtotal = new Vista.Estilos.Componentes.Etiqueta();
        txtSubTotal = new Vista.Estilos.Componentes.Etiqueta();
        txtIva = new Vista.Estilos.Componentes.Etiqueta();
        txtTotalIva = new Vista.Estilos.Componentes.Etiqueta();
        lbTotalDescuento = new Vista.Estilos.Componentes.Etiqueta();
        txtTotalDescuentos = new Vista.Estilos.Componentes.Etiqueta();
        lbImpoconsumo = new Vista.Estilos.Componentes.Etiqueta();
        txtTotalImpoconsumo = new Vista.Estilos.Componentes.Etiqueta();
        cmbRtf = new Vista.Estilos.Componentes.CampoLista();
        txtRtf = new Vista.Estilos.Componentes.Etiqueta();
        chkReteIva = new javax.swing.JCheckBox();
        txtRiva = new Vista.Estilos.Componentes.Etiqueta();
        lbOtroConsecutivo = new Vista.Estilos.Componentes.Etiqueta();
        txtTurno = new Vista.Estilos.Componentes.CampoTexto();
        txtPlaca = new Vista.Estilos.Componentes.CampoTexto();
        lbPlaca = new Vista.Estilos.Componentes.Etiqueta();
        btnBuscarPlaca = new Vista.Estilos.Componentes.BotonAccion();
        cmbListas = new Vista.Estilos.Componentes.CampoLista();
        txtPlaca1 = new Vista.Estilos.Componentes.CampoTexto();
        txtCopago = new Vista.Estilos.Componentes.CampoTexto();
        lbTitulo = new Vista.Estilos.Componentes.Etiqueta();
        txtFechaFactura = new Vista.Estilos.Componentes.CampoTexto();
        pnlCuentaCobro = new javax.swing.JPanel();
        cmbMes = new Vista.Estilos.Componentes.CampoLista();
        txtCupo = new Vista.Estilos.Componentes.CampoTexto();
        txtCartera = new Vista.Estilos.Componentes.CampoTexto();
        cmbListaPrecio = new Vista.Estilos.Componentes.CampoLista();
        rdTipoNormal = new javax.swing.JRadioButton();
        rdTipoCopago = new javax.swing.JRadioButton();
        txtDescGeneral = new Vista.Estilos.Componentes.CampoTexto();
        pnlInformacionNotaDebito = new javax.swing.JPanel();
        lbFacturaRelacionada = new Vista.Estilos.Componentes.Etiqueta();
        txtRelacion = new Vista.Estilos.Componentes.CampoTexto();
        lbConceptoNotaDebito = new Vista.Estilos.Componentes.Etiqueta();
        cmbConcepto = new Vista.Estilos.Componentes.CampoLista();
        rdNotaDebitoPos = new javax.swing.JRadioButton();
        jPanel3 = new javax.swing.JPanel();
        btnInformacionAdicional = new Vista.Estilos.Componentes.BotonAccion();
        txtTotal = new Vista.Estilos.Componentes.Etiqueta();
        pnlBotones = new javax.swing.JPanel();
        btnLimpiar = new Vista.Estilos.Componentes.BotonAccion();
        btnGuardar = new Vista.Estilos.Componentes.BotonAccion();
        btnReImprimir = new Vista.Estilos.Componentes.BotonAccion();
        btnModificar = new Vista.Estilos.Componentes.BotonAccion();
        jSeparator4 = new javax.swing.JSeparator();
        jPanel8 = new javax.swing.JPanel();
        lbTotalDescuento1 = new Vista.Estilos.Componentes.Etiqueta();
        txtCantUnidades = new Vista.Estilos.Componentes.Etiqueta();
        lbTotalDescuento2 = new Vista.Estilos.Componentes.Etiqueta();
        txtCantProductos = new Vista.Estilos.Componentes.Etiqueta();

        popBorrar.setFont(new java.awt.Font("Arial", 1, 14)); // NOI18N
        popBorrar.setIcon(new javax.swing.ImageIcon(getClass().getResource("/imagenes/comun/eliminar-cancelar-icono-4935-16.png"))); // NOI18N
        popBorrar.setText("Borrar");
        popBorrar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                popBorrarActionPerformed(evt);
            }
        });
        jPopupMenu1.add(popBorrar);

        setBackground(new java.awt.Color(255, 255, 255));

        jScrollPane2.setBorder(null);

        pnlFormulario.setBackground(new java.awt.Color(251, 252, 253));

        tblProductos.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Codigo", "Descripción", "Valor/Unit", "Cant", "Subtotal", "Desc %", "Desc", "Iva %", "Impo", "Total", "Ubicación", "Referencia", "plu", "cant2", "ponderado", "Utilidad", "Estado", "Copago", "datoGrupo", "Pago Tercero", "Utilidad1", "Orden/Aviso", "Borrar", "Impo %", "Orden", "Aviso", "F. Entrega", "Detalle", "Lote", "IdProd", "paraComanda", "permisoDesc", "idSistema", "Iva", "Grupo", "Medida", "ControlInv", "Lista", "Actual", "Final"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, true, true, true, false, true, true, false, false, false, false, false, false, false, false, false, false, true, false, true, true, true, false, true, true, true, true, false, false, false, true, true, true, true, true, false, true, true, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tblProductos.setComponentPopupMenu(jPopupMenu1);
        tblProductos.setFont(new java.awt.Font("Arial", 0, 15)); // NOI18N
        tblProductos.setMinimumSize(new java.awt.Dimension(105, 203));
        tblProductos.setRowHeight(31);
        tblProductos.setScrollHorizontalAutomatico(true);
        tblProductos.getTableHeader().setReorderingAllowed(false);
        tblProductos.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tblProductosMouseClicked(evt);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                tblProductosMouseExited(evt);
            }
        });
        tblProductos.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                tblProductosKeyReleased(evt);
            }
        });
        scrProductos1.setViewportView(tblProductos);
        if (tblProductos.getColumnModel().getColumnCount() > 0) {
            tblProductos.getColumnModel().getColumn(0).setMinWidth(50);
            tblProductos.getColumnModel().getColumn(0).setPreferredWidth(100);
            tblProductos.getColumnModel().getColumn(0).setMaxWidth(200);
            tblProductos.getColumnModel().getColumn(1).setMinWidth(200);
            tblProductos.getColumnModel().getColumn(2).setMinWidth(80);
            tblProductos.getColumnModel().getColumn(2).setPreferredWidth(100);
            tblProductos.getColumnModel().getColumn(2).setMaxWidth(150);
            tblProductos.getColumnModel().getColumn(3).setMinWidth(35);
            tblProductos.getColumnModel().getColumn(3).setPreferredWidth(50);
            tblProductos.getColumnModel().getColumn(3).setMaxWidth(70);
            tblProductos.getColumnModel().getColumn(4).setMinWidth(80);
            tblProductos.getColumnModel().getColumn(4).setPreferredWidth(100);
            tblProductos.getColumnModel().getColumn(4).setMaxWidth(150);
            tblProductos.getColumnModel().getColumn(5).setMinWidth(50);
            tblProductos.getColumnModel().getColumn(5).setPreferredWidth(50);
            tblProductos.getColumnModel().getColumn(5).setMaxWidth(50);
            tblProductos.getColumnModel().getColumn(6).setMinWidth(100);
            tblProductos.getColumnModel().getColumn(6).setPreferredWidth(100);
            tblProductos.getColumnModel().getColumn(6).setMaxWidth(100);
            tblProductos.getColumnModel().getColumn(7).setMinWidth(0);
            tblProductos.getColumnModel().getColumn(7).setPreferredWidth(0);
            tblProductos.getColumnModel().getColumn(7).setMaxWidth(0);
            tblProductos.getColumnModel().getColumn(8).setMinWidth(0);
            tblProductos.getColumnModel().getColumn(8).setPreferredWidth(0);
            tblProductos.getColumnModel().getColumn(8).setMaxWidth(0);
            tblProductos.getColumnModel().getColumn(9).setMinWidth(80);
            tblProductos.getColumnModel().getColumn(9).setPreferredWidth(100);
            tblProductos.getColumnModel().getColumn(9).setMaxWidth(150);
            tblProductos.getColumnModel().getColumn(10).setMinWidth(50);
            tblProductos.getColumnModel().getColumn(10).setMaxWidth(125);
            tblProductos.getColumnModel().getColumn(11).setMinWidth(0);
            tblProductos.getColumnModel().getColumn(11).setPreferredWidth(0);
            tblProductos.getColumnModel().getColumn(11).setMaxWidth(0);
            tblProductos.getColumnModel().getColumn(12).setMinWidth(0);
            tblProductos.getColumnModel().getColumn(12).setPreferredWidth(0);
            tblProductos.getColumnModel().getColumn(12).setMaxWidth(0);
            tblProductos.getColumnModel().getColumn(13).setMinWidth(0);
            tblProductos.getColumnModel().getColumn(13).setPreferredWidth(0);
            tblProductos.getColumnModel().getColumn(13).setMaxWidth(0);
            tblProductos.getColumnModel().getColumn(14).setMinWidth(0);
            tblProductos.getColumnModel().getColumn(14).setPreferredWidth(0);
            tblProductos.getColumnModel().getColumn(14).setMaxWidth(0);
            tblProductos.getColumnModel().getColumn(15).setMinWidth(0);
            tblProductos.getColumnModel().getColumn(15).setPreferredWidth(0);
            tblProductos.getColumnModel().getColumn(15).setMaxWidth(0);
            tblProductos.getColumnModel().getColumn(16).setMinWidth(0);
            tblProductos.getColumnModel().getColumn(16).setPreferredWidth(0);
            tblProductos.getColumnModel().getColumn(16).setMaxWidth(0);
            tblProductos.getColumnModel().getColumn(17).setMinWidth(150);
            tblProductos.getColumnModel().getColumn(17).setPreferredWidth(150);
            tblProductos.getColumnModel().getColumn(17).setMaxWidth(150);
            tblProductos.getColumnModel().getColumn(18).setMinWidth(0);
            tblProductos.getColumnModel().getColumn(18).setPreferredWidth(0);
            tblProductos.getColumnModel().getColumn(18).setMaxWidth(0);
            tblProductos.getColumnModel().getColumn(19).setMinWidth(0);
            tblProductos.getColumnModel().getColumn(19).setPreferredWidth(0);
            tblProductos.getColumnModel().getColumn(19).setMaxWidth(0);
            tblProductos.getColumnModel().getColumn(20).setMinWidth(0);
            tblProductos.getColumnModel().getColumn(20).setPreferredWidth(0);
            tblProductos.getColumnModel().getColumn(20).setMaxWidth(0);
            tblProductos.getColumnModel().getColumn(21).setMinWidth(0);
            tblProductos.getColumnModel().getColumn(21).setPreferredWidth(0);
            tblProductos.getColumnModel().getColumn(21).setMaxWidth(0);
            tblProductos.getColumnModel().getColumn(22).setMinWidth(0);
            tblProductos.getColumnModel().getColumn(22).setPreferredWidth(0);
            tblProductos.getColumnModel().getColumn(22).setMaxWidth(0);
            tblProductos.getColumnModel().getColumn(23).setMinWidth(0);
            tblProductos.getColumnModel().getColumn(23).setPreferredWidth(0);
            tblProductos.getColumnModel().getColumn(23).setMaxWidth(0);
            tblProductos.getColumnModel().getColumn(24).setMinWidth(0);
            tblProductos.getColumnModel().getColumn(24).setPreferredWidth(0);
            tblProductos.getColumnModel().getColumn(24).setMaxWidth(0);
            tblProductos.getColumnModel().getColumn(25).setMinWidth(0);
            tblProductos.getColumnModel().getColumn(25).setPreferredWidth(0);
            tblProductos.getColumnModel().getColumn(25).setMaxWidth(0);
            tblProductos.getColumnModel().getColumn(26).setMinWidth(0);
            tblProductos.getColumnModel().getColumn(26).setPreferredWidth(0);
            tblProductos.getColumnModel().getColumn(26).setMaxWidth(0);
            tblProductos.getColumnModel().getColumn(27).setMinWidth(100);
            tblProductos.getColumnModel().getColumn(27).setPreferredWidth(250);
            tblProductos.getColumnModel().getColumn(27).setMaxWidth(300);
            tblProductos.getColumnModel().getColumn(28).setMinWidth(0);
            tblProductos.getColumnModel().getColumn(28).setPreferredWidth(0);
            tblProductos.getColumnModel().getColumn(28).setMaxWidth(0);
            tblProductos.getColumnModel().getColumn(29).setMinWidth(0);
            tblProductos.getColumnModel().getColumn(29).setPreferredWidth(0);
            tblProductos.getColumnModel().getColumn(29).setMaxWidth(0);
            tblProductos.getColumnModel().getColumn(30).setMinWidth(0);
            tblProductos.getColumnModel().getColumn(30).setPreferredWidth(0);
            tblProductos.getColumnModel().getColumn(30).setMaxWidth(0);
            tblProductos.getColumnModel().getColumn(31).setMinWidth(0);
            tblProductos.getColumnModel().getColumn(31).setPreferredWidth(0);
            tblProductos.getColumnModel().getColumn(31).setMaxWidth(0);
            tblProductos.getColumnModel().getColumn(32).setMinWidth(0);
            tblProductos.getColumnModel().getColumn(32).setPreferredWidth(0);
            tblProductos.getColumnModel().getColumn(32).setMaxWidth(0);
            tblProductos.getColumnModel().getColumn(33).setMinWidth(0);
            tblProductos.getColumnModel().getColumn(33).setPreferredWidth(0);
            tblProductos.getColumnModel().getColumn(33).setMaxWidth(0);
            tblProductos.getColumnModel().getColumn(34).setMinWidth(0);
            tblProductos.getColumnModel().getColumn(34).setPreferredWidth(0);
            tblProductos.getColumnModel().getColumn(34).setMaxWidth(0);
            tblProductos.getColumnModel().getColumn(35).setMinWidth(0);
            tblProductos.getColumnModel().getColumn(35).setPreferredWidth(0);
            tblProductos.getColumnModel().getColumn(35).setMaxWidth(0);
            tblProductos.getColumnModel().getColumn(36).setMinWidth(0);
            tblProductos.getColumnModel().getColumn(36).setPreferredWidth(0);
            tblProductos.getColumnModel().getColumn(36).setMaxWidth(0);
            tblProductos.getColumnModel().getColumn(37).setMinWidth(35);
            tblProductos.getColumnModel().getColumn(37).setPreferredWidth(35);
            tblProductos.getColumnModel().getColumn(37).setMaxWidth(35);
            tblProductos.getColumnModel().getColumn(38).setMinWidth(35);
            tblProductos.getColumnModel().getColumn(38).setPreferredWidth(50);
            tblProductos.getColumnModel().getColumn(38).setMaxWidth(80);
            tblProductos.getColumnModel().getColumn(39).setMinWidth(35);
            tblProductos.getColumnModel().getColumn(39).setPreferredWidth(50);
            tblProductos.getColumnModel().getColumn(39).setMaxWidth(80);
        }

        pnlGrupos.setBackground(new java.awt.Color(255, 255, 255));

        javax.swing.GroupLayout pnlGruposLayout = new javax.swing.GroupLayout(pnlGrupos);
        pnlGrupos.setLayout(pnlGruposLayout);
        pnlGruposLayout.setHorizontalGroup(
            pnlGruposLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 158, Short.MAX_VALUE)
        );
        pnlGruposLayout.setVerticalGroup(
            pnlGruposLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 0, Short.MAX_VALUE)
        );

        lbProducto1.setText("Cantidad:");
        lbProducto1.setFont(new java.awt.Font("Arial", 1, 14)); // NOI18N
        lbProducto1.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                lbProducto1KeyReleased(evt);
            }
        });

        txtCantidad.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        txtCantidad.setText("1");
        txtCantidad.setDisabledTextColor(new java.awt.Color(0, 0, 0));
        txtCantidad.setEnabled(false);
        txtCantidad.setFont(new java.awt.Font("Arial", 1, 16)); // NOI18N
        txtCantidad.setName("combo"); // NOI18N
        txtCantidad.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusGained(java.awt.event.FocusEvent evt) {
                txtCantidadFocusGained(evt);
            }
        });
        txtCantidad.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtCantidadActionPerformed(evt);
            }
        });
        txtCantidad.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                txtCantidadKeyPressed(evt);
            }
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtCantidadKeyReleased(evt);
            }
        });

        lbProducto.setText("Producto:");
        lbProducto.setFont(new java.awt.Font("Arial", 1, 14)); // NOI18N
        lbProducto.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                lbProductoMouseClicked(evt);
            }
        });
        lbProducto.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                lbProductoKeyReleased(evt);
            }
        });

        txtCodigoProducto.setFont(new java.awt.Font("Arial", 0, 16)); // NOI18N
        txtCodigoProducto.setName("combo"); // NOI18N
        txtCodigoProducto.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusGained(java.awt.event.FocusEvent evt) {
                txtCodigoProductoFocusGained(evt);
            }
        });
        txtCodigoProducto.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtCodigoProductoActionPerformed(evt);
            }
        });
        txtCodigoProducto.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtCodigoProductoKeyReleased(evt);
            }
        });

        btnBusProd.setIcon(new javax.swing.ImageIcon(getClass().getResource("/imagenes/comun/buscar1.png"))); // NOI18N
        btnBusProd.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnBusProdActionPerformed(evt);
            }
        });

        btnPasarACongelada.setText("Pasar a congelada");
        btnPasarACongelada.setAltoFijo(34);
        btnPasarACongelada.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnPasarACongeladaActionPerformed(evt);
            }
        });

        btnCambiarMesa.setText("Cambiar de mesa");
        btnCambiarMesa.setToolTipText("Ctrl+M");
        btnCambiarMesa.setAltoFijo(34);
        btnCambiarMesa.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        btnCambiarMesa.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCambiarMesaActionPerformed(evt);
            }
        });

        txtPorcentaje.setEditable(false);
        txtPorcentaje.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        txtPorcentaje.setFont(new java.awt.Font("Arial", 0, 18)); // NOI18N
        txtPorcentaje.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                txtPorcentajeMouseClicked(evt);
            }
        });
        txtPorcentaje.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtPorcentajeActionPerformed(evt);
            }
        });
        txtPorcentaje.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtPorcentajeKeyReleased(evt);
            }
            public void keyTyped(java.awt.event.KeyEvent evt) {
                txtPorcentajeKeyTyped(evt);
            }
        });

        lbVendedor1.setText("Descuento General:");
        lbVendedor1.setFont(new java.awt.Font("Arial", 1, 14)); // NOI18N

        lbCargarDocumento.setText("Cargar Documento:");
        lbCargarDocumento.setFont(new java.awt.Font("Arial", 1, 14)); // NOI18N

        txtCargar.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        txtCargar.setDisabledTextColor(new java.awt.Color(0, 0, 0));
        txtCargar.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        txtCargar.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtCargarKeyReleased(evt);
            }
        });

        javax.swing.GroupLayout jPanel7Layout = new javax.swing.GroupLayout(jPanel7);
        jPanel7.setLayout(jPanel7Layout);
        jPanel7Layout.setHorizontalGroup(
            jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel7Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(lbProducto1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(3, 3, 3)
                .addComponent(txtCantidad, javax.swing.GroupLayout.PREFERRED_SIZE, 44, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(20, 20, 20)
                .addComponent(lbProducto, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(3, 3, 3)
                .addComponent(txtCodigoProducto, javax.swing.GroupLayout.DEFAULT_SIZE, 155, Short.MAX_VALUE)
                .addGap(0, 0, 0)
                .addComponent(btnBusProd, javax.swing.GroupLayout.PREFERRED_SIZE, 42, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(10, 10, 10)
                .addComponent(btnPasarACongelada, javax.swing.GroupLayout.PREFERRED_SIZE, 161, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(btnCambiarMesa, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(27, 27, 27)
                .addComponent(lbVendedor1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(txtPorcentaje, javax.swing.GroupLayout.PREFERRED_SIZE, 54, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(25, 25, 25)
                .addComponent(lbCargarDocumento, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(txtCargar, javax.swing.GroupLayout.PREFERRED_SIZE, 64, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
        );
        jPanel7Layout.setVerticalGroup(
            jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel7Layout.createSequentialGroup()
                .addGap(10, 10, 10)
                .addGroup(jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(txtCantidad, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lbProducto, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(txtCodigoProducto, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnBusProd, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnPasarACongelada, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnCambiarMesa, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lbProducto1, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(lbCargarDocumento, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(txtCargar, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(lbVendedor1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(txtPorcentaje, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGap(5, 5, 5)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addComponent(jPanel7, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addContainerGap())
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addComponent(scrProductos1)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(pnlGrupos, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(11, 11, 11))))
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGap(5, 5, 5)
                .addComponent(jPanel7, javax.swing.GroupLayout.PREFERRED_SIZE, 54, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(scrProductos1, javax.swing.GroupLayout.DEFAULT_SIZE, 295, Short.MAX_VALUE)
                    .addComponent(pnlGrupos, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
        );

        tapControl.addTab("Productos", jPanel2);

        pnlCredito.setTitulo("Información del crédito");

        lbVendedor8.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        lbVendedor8.setText("Tipo de plazo *");
        lbVendedor8.setFont(new java.awt.Font("Arial", 1, 12)); // NOI18N

        cmbTipoPlazo.setModel(new javax.swing.DefaultComboBoxModel(new String[] { " ", "Días", "Semanal", "Quincenal", "Mensual" }));
        cmbTipoPlazo.setFont(new java.awt.Font("Arial", 0, 12)); // NOI18N
        cmbTipoPlazo.addItemListener(new java.awt.event.ItemListener() {
            public void itemStateChanged(java.awt.event.ItemEvent evt) {
                cmbTipoPlazoItemStateChanged(evt);
            }
        });
        cmbTipoPlazo.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                cmbTipoPlazoKeyReleased(evt);
            }
        });

        lbTelefono3.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        lbTelefono3.setText("Número de cuotas *");
        lbTelefono3.setFont(new java.awt.Font("Arial", 1, 12)); // NOI18N

        txtCuotas.setText("0");
        txtCuotas.setFont(new java.awt.Font("Arial", 0, 12)); // NOI18N
        txtCuotas.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtCuotasKeyReleased(evt);
            }
            public void keyTyped(java.awt.event.KeyEvent evt) {
                txtCuotasKeyTyped(evt);
            }
        });

        tblCuotas.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Cuota", "Fecha de pago", "Capital", "Interés", "Valor cuota", "Saldo capital", "Saldo por pagar"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tblCuotas.setFont(new java.awt.Font("Arial", 0, 12)); // NOI18N
        tblCuotas.setRowHeight(24);
        tblCuotas.getTableHeader().setReorderingAllowed(false);
        jScrollPane3.setViewportView(tblCuotas);

        txtInteres.setText("0");
        txtInteres.setFont(new java.awt.Font("Arial", 0, 12)); // NOI18N
        txtInteres.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtInteresKeyReleased(evt);
            }
            public void keyTyped(java.awt.event.KeyEvent evt) {
                txtInteresKeyTyped(evt);
            }
        });

        lbDireccion3.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        lbDireccion3.setText("Interés por cuota (%) *");
        lbDireccion3.setFont(new java.awt.Font("Arial", 1, 12)); // NOI18N

        txtTotalIntereses.setEditable(false);
        txtTotalIntereses.setFont(new java.awt.Font("Arial", 0, 12)); // NOI18N
        txtTotalIntereses.setName("Dirección"); // NOI18N
        txtTotalIntereses.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtTotalInteresesKeyReleased(evt);
            }
        });

        lbDireccion4.setText("Total intereses");
        lbDireccion4.setFont(new java.awt.Font("Arial", 1, 12)); // NOI18N

        txtValorCredito.setEditable(false);
        txtValorCredito.setFont(new java.awt.Font("Arial", 0, 12)); // NOI18N
        txtValorCredito.setName("Dirección"); // NOI18N
        txtValorCredito.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtValorCreditoKeyReleased(evt);
            }
        });

        lbDireccion5.setText("Valor financiado");
        lbDireccion5.setFont(new java.awt.Font("Arial", 1, 12)); // NOI18N

        dtFechaDesenvolso.setFieldFont(new java.awt.Font("Tahoma", java.awt.Font.PLAIN, 12));
        dtFechaDesenvolso.addCommitListener(new datechooser.events.CommitListener() {
            public void onCommit(datechooser.events.CommitEvent evt) {
                dtFechaDesenvolsoOnCommit(evt);
            }
        });

        lbCelular1.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        lbCelular1.setText("Fecha primer pago *");
        lbCelular1.setFont(new java.awt.Font("Arial", 1, 12)); // NOI18N

        lbDireccion6.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        lbDireccion6.setText("Cuota inicial");
        lbDireccion6.setFont(new java.awt.Font("Arial", 1, 12)); // NOI18N

        txtCuotaInicial.setText("0");
        txtCuotaInicial.setFont(new java.awt.Font("Arial", 0, 12)); // NOI18N
        txtCuotaInicial.setName("Dirección"); // NOI18N
        txtCuotaInicial.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtCuotaInicialKeyReleased(evt);
            }
            public void keyTyped(java.awt.event.KeyEvent evt) {
                txtCuotaInicialKeyTyped(evt);
            }
        });

        txtTotalCredito.setEditable(false);
        txtTotalCredito.setFont(new java.awt.Font("Arial", 0, 12)); // NOI18N
        txtTotalCredito.setName("Dirección"); // NOI18N
        txtTotalCredito.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtTotalCreditoKeyReleased(evt);
            }
        });

        lbDireccion7.setText("Total a pagar");
        lbDireccion7.setFont(new java.awt.Font("Arial", 1, 12)); // NOI18N

        lbDireccion8.setText("Valor venta");
        lbDireccion8.setFont(new java.awt.Font("Arial", 1, 12)); // NOI18N
        lbDireccion8.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                lbDireccion8MouseClicked(evt);
            }
        });

        txtValorVenta.setEditable(false);
        txtValorVenta.setText("0");
        txtValorVenta.setFont(new java.awt.Font("Arial", 0, 12)); // NOI18N
        txtValorVenta.setName("Dirección"); // NOI18N
        txtValorVenta.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtValorVentaKeyReleased(evt);
            }
        });

        javax.swing.GroupLayout pnlCreditoLayout = new javax.swing.GroupLayout(pnlCredito);
        pnlCredito.setLayout(pnlCreditoLayout);
        pnlCreditoLayout.setHorizontalGroup(
            pnlCreditoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlCreditoLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(pnlCreditoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jScrollPane3)
                    .addGroup(pnlCreditoLayout.createSequentialGroup()
                        .addGroup(pnlCreditoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(lbDireccion6, javax.swing.GroupLayout.PREFERRED_SIZE, 170, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(txtCuotaInicial, javax.swing.GroupLayout.PREFERRED_SIZE, 170, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(lbDireccion8, javax.swing.GroupLayout.PREFERRED_SIZE, 170, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(txtValorVenta, javax.swing.GroupLayout.PREFERRED_SIZE, 170, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(18, 18, 18)
                        .addGroup(pnlCreditoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(lbVendedor8, javax.swing.GroupLayout.PREFERRED_SIZE, 170, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(cmbTipoPlazo, javax.swing.GroupLayout.PREFERRED_SIZE, 170, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(lbDireccion5, javax.swing.GroupLayout.PREFERRED_SIZE, 170, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(txtValorCredito, javax.swing.GroupLayout.PREFERRED_SIZE, 170, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(18, 18, 18)
                        .addGroup(pnlCreditoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(lbTelefono3, javax.swing.GroupLayout.PREFERRED_SIZE, 170, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(txtCuotas, javax.swing.GroupLayout.PREFERRED_SIZE, 170, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(lbDireccion4, javax.swing.GroupLayout.PREFERRED_SIZE, 170, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(txtTotalIntereses, javax.swing.GroupLayout.PREFERRED_SIZE, 170, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(18, 18, 18)
                        .addGroup(pnlCreditoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(lbDireccion3, javax.swing.GroupLayout.PREFERRED_SIZE, 170, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(txtInteres, javax.swing.GroupLayout.PREFERRED_SIZE, 170, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(lbDireccion7, javax.swing.GroupLayout.PREFERRED_SIZE, 170, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(txtTotalCredito, javax.swing.GroupLayout.PREFERRED_SIZE, 170, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(18, 18, 18)
                        .addGroup(pnlCreditoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(lbCelular1, javax.swing.GroupLayout.PREFERRED_SIZE, 170, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(dtFechaDesenvolso, javax.swing.GroupLayout.PREFERRED_SIZE, 170, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(0, 0, Short.MAX_VALUE)))
                .addContainerGap())
        );
        pnlCreditoLayout.setVerticalGroup(
            pnlCreditoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlCreditoLayout.createSequentialGroup()
                .addGap(6, 6, 6)
                .addGroup(pnlCreditoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lbDireccion6, javax.swing.GroupLayout.PREFERRED_SIZE, 20, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lbVendedor8, javax.swing.GroupLayout.PREFERRED_SIZE, 20, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lbTelefono3, javax.swing.GroupLayout.PREFERRED_SIZE, 20, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lbDireccion3, javax.swing.GroupLayout.PREFERRED_SIZE, 20, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lbCelular1, javax.swing.GroupLayout.PREFERRED_SIZE, 20, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(2, 2, 2)
                .addGroup(pnlCreditoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(txtCuotaInicial, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(cmbTipoPlazo, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtCuotas, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtInteres, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(dtFechaDesenvolso, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(10, 10, 10)
                .addGroup(pnlCreditoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lbDireccion8, javax.swing.GroupLayout.PREFERRED_SIZE, 20, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lbDireccion5, javax.swing.GroupLayout.PREFERRED_SIZE, 20, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lbDireccion4, javax.swing.GroupLayout.PREFERRED_SIZE, 20, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lbDireccion7, javax.swing.GroupLayout.PREFERRED_SIZE, 20, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(2, 2, 2)
                .addGroup(pnlCreditoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(txtValorVenta, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtValorCredito, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtTotalIntereses, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtTotalCredito, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(12, 12, 12)
                .addComponent(jScrollPane3, javax.swing.GroupLayout.DEFAULT_SIZE, 203, Short.MAX_VALUE)
                .addGap(8, 8, 8))
        );

        tapControl.addTab("Datos Créditos", pnlCredito);

        pnlFacturacionAutomatica.setBackground(new java.awt.Color(255, 255, 255));

        jPanel5.setBackground(new java.awt.Color(255, 255, 255));

        jSeparator1.setForeground(new java.awt.Color(221, 226, 232));
        jSeparator1.setOrientation(javax.swing.SwingConstants.VERTICAL);

        lbVendedor10.setText("Hasta:");
        lbVendedor10.setFont(new java.awt.Font("Arial", 0, 16)); // NOI18N

        dtHasta.setFieldFont(new java.awt.Font("Arial", java.awt.Font.PLAIN, 12));
        dtHasta.addCommitListener(new datechooser.events.CommitListener() {
            public void onCommit(datechooser.events.CommitEvent evt) {
                dtHastaOnCommit(evt);
            }
        });

        chkSinEstablecer.setText("Sin establecer");

        dtDesde.setFieldFont(new java.awt.Font("Arial", java.awt.Font.PLAIN, 12));
        dtDesde.addCommitListener(new datechooser.events.CommitListener() {
            public void onCommit(datechooser.events.CommitEvent evt) {
                dtDesdeOnCommit(evt);
            }
        });

        lbVendedor9.setText("Desde:");
        lbVendedor9.setFont(new java.awt.Font("Arial", 0, 16)); // NOI18N

        lbVendedor7.setText("Periodicidad:");
        lbVendedor7.setFont(new java.awt.Font("Arial", 0, 16)); // NOI18N

        cmbPeriodicidad.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "Mensual", "Anual" }));
        cmbPeriodicidad.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N

        lbVendedor11.setText("Contador de facturas realizadas:");
        lbVendedor11.setFont(new java.awt.Font("Arial", 0, 16)); // NOI18N

        lbVendedor12.setText("Cant facturas para realizar incremento:");
        lbVendedor12.setFont(new java.awt.Font("Arial", 0, 16)); // NOI18N

        txtCantIncremento.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        txtCantIncremento.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        txtCantIncremento.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtCantIncrementoActionPerformed(evt);
            }
        });

        txtCantFacturados.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        txtCantFacturados.setDisabledTextColor(new java.awt.Color(0, 0, 0));
        txtCantFacturados.setEnabled(false);
        txtCantFacturados.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        txtCantFacturados.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtCantFacturadosActionPerformed(evt);
            }
        });

        lbVendedor13.setText("Fecha ultima factura:");
        lbVendedor13.setFont(new java.awt.Font("Arial", 0, 16)); // NOI18N

        txtUltimaFacturaFecha.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        txtUltimaFacturaFecha.setDisabledTextColor(new java.awt.Color(0, 0, 0));
        txtUltimaFacturaFecha.setEnabled(false);
        txtUltimaFacturaFecha.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        txtUltimaFacturaFecha.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtUltimaFacturaFechaActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel5Layout = new javax.swing.GroupLayout(jPanel5);
        jPanel5.setLayout(jPanel5Layout);
        jPanel5Layout.setHorizontalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel5Layout.createSequentialGroup()
                .addGap(10, 10, 10)
                .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(lbVendedor10, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(lbVendedor7, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(lbVendedor9, javax.swing.GroupLayout.PREFERRED_SIZE, 101, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(cmbPeriodicidad, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(dtDesde, javax.swing.GroupLayout.PREFERRED_SIZE, 0, Short.MAX_VALUE)
                    .addComponent(dtHasta, javax.swing.GroupLayout.PREFERRED_SIZE, 113, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(chkSinEstablecer)
                .addGap(32, 32, 32)
                .addComponent(jSeparator1, javax.swing.GroupLayout.PREFERRED_SIZE, 14, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel5Layout.createSequentialGroup()
                        .addComponent(lbVendedor13, javax.swing.GroupLayout.PREFERRED_SIZE, 257, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtUltimaFacturaFecha, javax.swing.GroupLayout.PREFERRED_SIZE, 128, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(jPanel5Layout.createSequentialGroup()
                        .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(lbVendedor11, javax.swing.GroupLayout.PREFERRED_SIZE, 319, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(lbVendedor12, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(txtCantFacturados, javax.swing.GroupLayout.PREFERRED_SIZE, 64, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(txtCantIncremento, javax.swing.GroupLayout.PREFERRED_SIZE, 64, javax.swing.GroupLayout.PREFERRED_SIZE))))
                .addContainerGap(416, Short.MAX_VALUE))
        );
        jPanel5Layout.setVerticalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel5Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel5Layout.createSequentialGroup()
                        .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(lbVendedor7, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(cmbPeriodicidad, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                        .addGap(3, 3, 3)
                        .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(dtDesde, javax.swing.GroupLayout.PREFERRED_SIZE, 25, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(lbVendedor9, javax.swing.GroupLayout.PREFERRED_SIZE, 25, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(3, 3, 3)
                        .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(dtHasta, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(lbVendedor10, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(chkSinEstablecer, javax.swing.GroupLayout.DEFAULT_SIZE, 25, Short.MAX_VALUE))
                        .addGap(82, 82, 82))
                    .addGroup(jPanel5Layout.createSequentialGroup()
                        .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                            .addComponent(jSeparator1, javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(javax.swing.GroupLayout.Alignment.LEADING, jPanel5Layout.createSequentialGroup()
                                .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                    .addComponent(lbVendedor13, javax.swing.GroupLayout.PREFERRED_SIZE, 25, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(txtUltimaFacturaFecha, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addGap(3, 3, 3)
                                .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                    .addComponent(lbVendedor11, javax.swing.GroupLayout.PREFERRED_SIZE, 25, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(txtCantFacturados, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addGap(2, 2, 2)
                                .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                    .addComponent(lbVendedor12, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(txtCantIncremento, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))))
                        .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))))
        );

        javax.swing.GroupLayout pnlFacturacionAutomaticaLayout = new javax.swing.GroupLayout(pnlFacturacionAutomatica);
        pnlFacturacionAutomatica.setLayout(pnlFacturacionAutomaticaLayout);
        pnlFacturacionAutomaticaLayout.setHorizontalGroup(
            pnlFacturacionAutomaticaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, pnlFacturacionAutomaticaLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jPanel5, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
        );
        pnlFacturacionAutomaticaLayout.setVerticalGroup(
            pnlFacturacionAutomaticaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlFacturacionAutomaticaLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jPanel5, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(118, Short.MAX_VALUE))
        );

        tapControl.addTab("Facturación Automatica", pnlFacturacionAutomatica);

        pnlOcultar.setBackground(new java.awt.Color(251, 252, 253));

        lbNoFactura.setEditable(false);
        lbNoFactura.setForeground(new java.awt.Color(255, 0, 0));
        lbNoFactura.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        lbNoFactura.setText("1");
        lbNoFactura.setFont(new java.awt.Font("Arial", 1, 20)); // NOI18N
        lbNoFactura.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyTyped(java.awt.event.KeyEvent evt) {
                lbNoFacturaKeyTyped(evt);
            }
            public void keyReleased(java.awt.event.KeyEvent evt) {
                lbNoFacturaKeyReleased(evt);
            }
        });

        lbNumeroDocumento.setText("Factura de venta No.");
        lbNumeroDocumento.setFont(new java.awt.Font("Arial", 0, 16)); // NOI18N
        lbNumeroDocumento.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                lbNumeroDocumentoMouseClicked(evt);
            }
        });
        lbNumeroDocumento.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                lbNumeroDocumentoKeyReleased(evt);
            }
        });

        pnlDatosAdicionales.setBackground(new java.awt.Color(251, 252, 253));

        lbNit.setText("CC ó Nit:");
        lbNit.setFont(new java.awt.Font("Arial", 0, 16)); // NOI18N
        lbNit.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                lbNitMouseClicked(evt);
            }
        });
        lbNit.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                lbNitKeyReleased(evt);
            }
        });

        lbRazonSocial.setText("Razón social:");
        lbRazonSocial.setFont(new java.awt.Font("Arial", 0, 16)); // NOI18N
        lbRazonSocial.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                lbRazonSocialKeyReleased(evt);
            }
        });

        txtNit.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        txtNit.setName("CC/NIT"); // NOI18N
        txtNit.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtNitActionPerformed(evt);
            }
        });
        txtNit.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyTyped(java.awt.event.KeyEvent evt) {
                txtNitKeyTyped(evt);
            }
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtNitKeyReleased(evt);
            }
        });

        txtNombre.setDisabledTextColor(new java.awt.Color(0, 0, 0));
        txtNombre.setEnabled(false);
        txtNombre.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        txtNombre.setName("Cliente"); // NOI18N
        txtNombre.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                txtNombreMouseClicked(evt);
            }
        });

        btnBuscTerceros.setIcon(new javax.swing.ImageIcon(getClass().getResource("/imagenes/comun/buscar1.png"))); // NOI18N
        btnBuscTerceros.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnBuscTercerosActionPerformed(evt);
            }
        });

        jSeparator2.setForeground(new java.awt.Color(221, 226, 232));

        tblComprobantes.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Id", "Comprobante", "", "Resolucion", "fechaFin", "desde", "hasta", "tipo", "prefijo", "conse", "plantilla"
            }
        ) {
            Class[] types = new Class [] {
                java.lang.Object.class, java.lang.Object.class, java.lang.Boolean.class, java.lang.Object.class, java.lang.Object.class, java.lang.Object.class, java.lang.Object.class, java.lang.Object.class, java.lang.Object.class, java.lang.Object.class, java.lang.Object.class
            };
            boolean[] canEdit = new boolean [] {
                false, false, true, false, false, false, false, false, false, false, true
            };

            public Class getColumnClass(int columnIndex) {
                return types [columnIndex];
            }

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tblComprobantes.setRowHeight(25);
        tblComprobantes.getTableHeader().setResizingAllowed(false);
        tblComprobantes.getTableHeader().setReorderingAllowed(false);
        tblComprobantes.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tblComprobantesMouseClicked(evt);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                tblComprobantesMouseExited(evt);
            }
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                tblComprobantesMouseEntered(evt);
            }
        });
        jtblComprobantes.setViewportView(tblComprobantes);
        if (tblComprobantes.getColumnModel().getColumnCount() > 0) {
            tblComprobantes.getColumnModel().getColumn(0).setMinWidth(0);
            tblComprobantes.getColumnModel().getColumn(0).setPreferredWidth(0);
            tblComprobantes.getColumnModel().getColumn(0).setMaxWidth(0);
            tblComprobantes.getColumnModel().getColumn(2).setMinWidth(20);
            tblComprobantes.getColumnModel().getColumn(2).setPreferredWidth(20);
            tblComprobantes.getColumnModel().getColumn(2).setMaxWidth(20);
            tblComprobantes.getColumnModel().getColumn(3).setMinWidth(0);
            tblComprobantes.getColumnModel().getColumn(3).setPreferredWidth(0);
            tblComprobantes.getColumnModel().getColumn(3).setMaxWidth(0);
            tblComprobantes.getColumnModel().getColumn(4).setMinWidth(0);
            tblComprobantes.getColumnModel().getColumn(4).setPreferredWidth(0);
            tblComprobantes.getColumnModel().getColumn(4).setMaxWidth(0);
            tblComprobantes.getColumnModel().getColumn(5).setMinWidth(0);
            tblComprobantes.getColumnModel().getColumn(5).setPreferredWidth(0);
            tblComprobantes.getColumnModel().getColumn(5).setMaxWidth(0);
            tblComprobantes.getColumnModel().getColumn(6).setMinWidth(0);
            tblComprobantes.getColumnModel().getColumn(6).setPreferredWidth(0);
            tblComprobantes.getColumnModel().getColumn(6).setMaxWidth(0);
            tblComprobantes.getColumnModel().getColumn(7).setMinWidth(0);
            tblComprobantes.getColumnModel().getColumn(7).setPreferredWidth(0);
            tblComprobantes.getColumnModel().getColumn(7).setMaxWidth(0);
            tblComprobantes.getColumnModel().getColumn(8).setMinWidth(0);
            tblComprobantes.getColumnModel().getColumn(8).setPreferredWidth(0);
            tblComprobantes.getColumnModel().getColumn(8).setMaxWidth(0);
            tblComprobantes.getColumnModel().getColumn(9).setMinWidth(0);
            tblComprobantes.getColumnModel().getColumn(9).setPreferredWidth(0);
            tblComprobantes.getColumnModel().getColumn(9).setMaxWidth(0);
            tblComprobantes.getColumnModel().getColumn(10).setMinWidth(0);
            tblComprobantes.getColumnModel().getColumn(10).setPreferredWidth(0);
            tblComprobantes.getColumnModel().getColumn(10).setMaxWidth(0);
        }

        lbObservaciones.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        lbObservaciones.setText("Observaciones");
        lbObservaciones.setFont(new java.awt.Font("Arial", 0, 16)); // NOI18N

        lbCar.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        lbCar.setText("300 ");
        lbCar.setFont(new java.awt.Font("Arial", 0, 16)); // NOI18N

        txtObservaciones.setColumns(20);
        txtObservaciones.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        txtObservaciones.setLineWrap(true);
        txtObservaciones.setRows(2);
        txtObservaciones.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtObservacionesKeyReleased(evt);
            }
        });
        jScrollPane1.setViewportView(txtObservaciones);

        jSeparator3.setForeground(new java.awt.Color(221, 226, 232));
        jSeparator3.setOrientation(javax.swing.SwingConstants.VERTICAL);

        lbDiasPlazo.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        lbDiasPlazo.setText("Días de plazo:");
        lbDiasPlazo.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        lbDiasPlazo.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                lbDiasPlazoMouseClicked(evt);
            }
        });

        txtDiasPlazo.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        txtDiasPlazo.setText("0");
        txtDiasPlazo.setDisabledTextColor(new java.awt.Color(0, 0, 0));
        txtDiasPlazo.setFont(new java.awt.Font("Arial", 1, 18)); // NOI18N
        txtDiasPlazo.setName("Plazo"); // NOI18N
        txtDiasPlazo.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtDiasPlazoActionPerformed(evt);
            }
        });
        txtDiasPlazo.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtDiasPlazoKeyReleased(evt);
            }
            public void keyTyped(java.awt.event.KeyEvent evt) {
                txtDiasPlazoKeyTyped(evt);
            }
        });

        lbFechaVencimiento.setText("Vence en:");
        lbFechaVencimiento.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N

        cmbVendedor.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        cmbVendedor.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                cmbVendedorMouseClicked(evt);
            }
        });
        cmbVendedor.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cmbVendedorActionPerformed(evt);
            }
        });

        jPanel6.setBackground(new java.awt.Color(251, 252, 253));

        grupoTipoImpresion.add(rdPos);
        rdPos.setFont(new java.awt.Font("Arial", 0, 12)); // NOI18N
        rdPos.setSelected(true);
        rdPos.setText("POS");
        rdPos.addItemListener(new java.awt.event.ItemListener() {
            public void itemStateChanged(java.awt.event.ItemEvent evt) {
                rdPosItemStateChanged(evt);
            }
        });

        grupoTipoImpresion.add(rdCarta);
        rdCarta.setFont(new java.awt.Font("Arial", 0, 12)); // NOI18N
        rdCarta.setText("CARTA");
        rdCarta.addItemListener(new java.awt.event.ItemListener() {
            public void itemStateChanged(java.awt.event.ItemEvent evt) {
                rdCartaItemStateChanged(evt);
            }
        });

        grupoTipoImpresion.add(rdMediaCarta);
        rdMediaCarta.setFont(new java.awt.Font("Arial", 0, 12)); // NOI18N
        rdMediaCarta.setText("1/2 CARTA");
        rdMediaCarta.addItemListener(new java.awt.event.ItemListener() {
            public void itemStateChanged(java.awt.event.ItemEvent evt) {
                rdMediaCartaItemStateChanged(evt);
            }
        });
        rdMediaCarta.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                rdMediaCartaActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel6Layout = new javax.swing.GroupLayout(jPanel6);
        jPanel6.setLayout(jPanel6Layout);
        jPanel6Layout.setHorizontalGroup(
            jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel6Layout.createSequentialGroup()
                .addGap(10, 10, 10)
                .addComponent(rdPos, javax.swing.GroupLayout.PREFERRED_SIZE, 50, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(10, 10, 10)
                .addComponent(rdCarta)
                .addGap(10, 10, 10)
                .addComponent(rdMediaCarta)
                .addGap(10, 10, 10))
        );
        jPanel6Layout.setVerticalGroup(
            jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel6Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(rdCarta, javax.swing.GroupLayout.DEFAULT_SIZE, 31, Short.MAX_VALUE)
                    .addComponent(rdMediaCarta, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(rdPos, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap())
        );

        txtVencimiento.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        txtVencimiento.setDisabledTextColor(new java.awt.Color(0, 0, 0));
        txtVencimiento.setEnabled(false);
        txtVencimiento.setFont(new java.awt.Font("Arial", 1, 14)); // NOI18N
        txtVencimiento.setName("Plazo"); // NOI18N
        txtVencimiento.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtVencimientoKeyReleased(evt);
            }
            public void keyTyped(java.awt.event.KeyEvent evt) {
                txtVencimientoKeyTyped(evt);
            }
        });

        chkSisteCredito.setFont(new java.awt.Font("Arial", 0, 12)); // NOI18N
        chkSisteCredito.setText("Siste Credito");

        lbCupo.setText("EL CLIENTE SUPERA EL CUPO");
        lbCupo.setFont(new java.awt.Font("Arial", 1, 12)); // NOI18N

        jPanel1.setBackground(new java.awt.Color(251, 252, 253));

        txtTotalInformacion.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        txtTotalInformacion.setText("Total: $ 0");
        txtTotalInformacion.setFont(new java.awt.Font("Arial", 1, 22)); // NOI18N

        lbSubtotal.setText("Subtotal:");
        lbSubtotal.setFont(new java.awt.Font("Arial", 0, 16)); // NOI18N

        txtSubTotal.setText("$ 0");
        txtSubTotal.setFont(new java.awt.Font("Arial", 0, 16)); // NOI18N

        txtIva.setText("IVA:");
        txtIva.setFont(new java.awt.Font("Arial", 0, 16)); // NOI18N

        txtTotalIva.setText("$ 0");
        txtTotalIva.setFont(new java.awt.Font("Arial", 0, 16)); // NOI18N

        lbTotalDescuento.setText("Descuentos:");
        lbTotalDescuento.setFont(new java.awt.Font("Arial", 0, 16)); // NOI18N
        lbTotalDescuento.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                lbTotalDescuentoMouseClicked(evt);
            }
        });

        txtTotalDescuentos.setText("$ 0");
        txtTotalDescuentos.setFont(new java.awt.Font("Arial", 0, 16)); // NOI18N

        lbImpoconsumo.setText("Impoconsumo:");
        lbImpoconsumo.setFont(new java.awt.Font("Arial", 0, 16)); // NOI18N

        txtTotalImpoconsumo.setText("$ 0");
        txtTotalImpoconsumo.setFont(new java.awt.Font("Arial", 0, 16)); // NOI18N

        cmbRtf.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "RtF", "0.5", "1", "1.5", "2", "2.5", "3", "3.5", "4", "6", "7", "10", "20" }));
        cmbRtf.setFont(new java.awt.Font("Arial", 0, 16)); // NOI18N
        cmbRtf.addItemListener(new java.awt.event.ItemListener() {
            public void itemStateChanged(java.awt.event.ItemEvent evt) {
                cmbRtfItemStateChanged(evt);
            }
        });
        cmbRtf.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cmbRtfActionPerformed(evt);
            }
        });

        txtRtf.setText("$ 0");
        txtRtf.setFont(new java.awt.Font("Arial", 0, 16)); // NOI18N

        chkReteIva.setBackground(new java.awt.Color(255, 255, 255));
        chkReteIva.setFont(new java.awt.Font("Arial", 0, 16)); // NOI18N
        chkReteIva.setText("Rete Iva");
        chkReteIva.setAlignmentY(0.0F);
        chkReteIva.setBorder(null);
        chkReteIva.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        chkReteIva.setHorizontalTextPosition(javax.swing.SwingConstants.LEFT);
        chkReteIva.addItemListener(new java.awt.event.ItemListener() {
            public void itemStateChanged(java.awt.event.ItemEvent evt) {
                chkReteIvaItemStateChanged(evt);
            }
        });
        chkReteIva.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                chkReteIvaActionPerformed(evt);
            }
        });

        txtRiva.setText("$ 0");
        txtRiva.setFont(new java.awt.Font("Arial", 0, 16)); // NOI18N

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(2, 2, 2)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(lbSubtotal, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(txtIva, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(lbImpoconsumo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(chkReteIva, javax.swing.GroupLayout.PREFERRED_SIZE, 101, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(lbTotalDescuento, javax.swing.GroupLayout.DEFAULT_SIZE, 110, Short.MAX_VALUE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(txtSubTotal, javax.swing.GroupLayout.DEFAULT_SIZE, 113, Short.MAX_VALUE)
                            .addComponent(txtTotalIva, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(txtTotalDescuentos, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(txtTotalImpoconsumo, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(txtRiva, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addComponent(cmbRtf, javax.swing.GroupLayout.PREFERRED_SIZE, 87, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(30, 30, 30)
                        .addComponent(txtRtf, javax.swing.GroupLayout.PREFERRED_SIZE, 115, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
            .addComponent(txtTotalInformacion, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(5, 5, 5)
                .addComponent(txtTotalInformacion, javax.swing.GroupLayout.PREFERRED_SIZE, 35, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(txtSubTotal, javax.swing.GroupLayout.DEFAULT_SIZE, 22, Short.MAX_VALUE)
                    .addComponent(lbSubtotal, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(1, 1, 1)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(txtTotalIva, javax.swing.GroupLayout.DEFAULT_SIZE, 24, Short.MAX_VALUE)
                    .addComponent(txtIva, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(1, 1, 1)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lbTotalDescuento, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtTotalDescuentos, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(2, 2, 2)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lbImpoconsumo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtTotalImpoconsumo, javax.swing.GroupLayout.PREFERRED_SIZE, 19, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(0, 0, 0)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(chkReteIva, javax.swing.GroupLayout.DEFAULT_SIZE, 26, Short.MAX_VALUE)
                    .addComponent(txtRiva, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(1, 1, 1)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(cmbRtf, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtRtf, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(5, 5, 5))
        );

        lbOtroConsecutivo.setText("Consecutivo adicional:");
        lbOtroConsecutivo.setFont(new java.awt.Font("Arial", 0, 16)); // NOI18N
        lbOtroConsecutivo.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                lbOtroConsecutivoMouseClicked(evt);
            }
        });
        lbOtroConsecutivo.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                lbOtroConsecutivoKeyReleased(evt);
            }
        });

        txtTurno.setForeground(new java.awt.Color(255, 0, 0));
        txtTurno.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        txtTurno.setDisabledTextColor(new java.awt.Color(255, 0, 0));
        txtTurno.setFont(new java.awt.Font("Arial", 1, 20)); // NOI18N
        txtTurno.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyTyped(java.awt.event.KeyEvent evt) {
                txtTurnoKeyTyped(evt);
            }
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtTurnoKeyReleased(evt);
            }
        });

        txtPlaca.setDisabledTextColor(new java.awt.Color(0, 0, 0));
        txtPlaca.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        txtPlaca.setName("Nombre"); // NOI18N
        txtPlaca.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtPlacaKeyReleased(evt);
            }
        });

        lbPlaca.setText("Placa:");
        lbPlaca.setFont(new java.awt.Font("Arial", 0, 16)); // NOI18N

        btnBuscarPlaca.setIcon(new javax.swing.ImageIcon(getClass().getResource("/imagenes/comun/buscar1.png"))); // NOI18N
        btnBuscarPlaca.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnBuscarPlacaActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout pnlDatosAdicionalesLayout = new javax.swing.GroupLayout(pnlDatosAdicionales);
        pnlDatosAdicionales.setLayout(pnlDatosAdicionalesLayout);
        pnlDatosAdicionalesLayout.setHorizontalGroup(
            pnlDatosAdicionalesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlDatosAdicionalesLayout.createSequentialGroup()
                .addGap(15, 15, 15)
                .addGroup(pnlDatosAdicionalesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jScrollPane1)
                    .addComponent(jtblComprobantes, javax.swing.GroupLayout.PREFERRED_SIZE, 0, Short.MAX_VALUE)
                    .addGroup(pnlDatosAdicionalesLayout.createSequentialGroup()
                        .addComponent(lbObservaciones, javax.swing.GroupLayout.PREFERRED_SIZE, 131, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(lbCar, javax.swing.GroupLayout.PREFERRED_SIZE, 52, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(pnlDatosAdicionalesLayout.createSequentialGroup()
                        .addGroup(pnlDatosAdicionalesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addGroup(pnlDatosAdicionalesLayout.createSequentialGroup()
                                .addComponent(lbOtroConsecutivo, javax.swing.GroupLayout.PREFERRED_SIZE, 169, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(txtTurno, javax.swing.GroupLayout.PREFERRED_SIZE, 185, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addComponent(lbCupo, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addGroup(pnlDatosAdicionalesLayout.createSequentialGroup()
                                .addGroup(pnlDatosAdicionalesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                                    .addComponent(lbNit, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                    .addComponent(lbRazonSocial, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                    .addComponent(lbPlaca, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addGroup(pnlDatosAdicionalesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, pnlDatosAdicionalesLayout.createSequentialGroup()
                                        .addComponent(txtPlaca, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                        .addGap(0, 0, 0)
                                        .addComponent(btnBuscarPlaca, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE))
                                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, pnlDatosAdicionalesLayout.createSequentialGroup()
                                        .addComponent(txtNit, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                        .addGap(0, 0, 0)
                                        .addComponent(btnBuscTerceros, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE))
                                    .addComponent(txtNombre, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, 261, javax.swing.GroupLayout.PREFERRED_SIZE))))
                        .addGap(0, 0, Short.MAX_VALUE))
                    .addComponent(jSeparator2))
                .addGap(18, 18, 18)
                .addComponent(jSeparator3, javax.swing.GroupLayout.PREFERRED_SIZE, 2, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(15, 15, 15)
                .addGroup(pnlDatosAdicionalesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(pnlDatosAdicionalesLayout.createSequentialGroup()
                        .addGroup(pnlDatosAdicionalesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(lbFechaVencimiento, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(lbDiasPlazo, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(pnlDatosAdicionalesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(txtVencimiento, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addGroup(pnlDatosAdicionalesLayout.createSequentialGroup()
                                .addComponent(txtDiasPlazo, javax.swing.GroupLayout.PREFERRED_SIZE, 56, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(chkSisteCredito)
                                .addGap(0, 0, Short.MAX_VALUE))))
                    .addComponent(cmbVendedor, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jPanel6, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(15, 15, 15))
        );
        pnlDatosAdicionalesLayout.setVerticalGroup(
            pnlDatosAdicionalesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlDatosAdicionalesLayout.createSequentialGroup()
                .addGap(2, 2, 2)
                .addGroup(pnlDatosAdicionalesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jSeparator3)
                    .addGroup(pnlDatosAdicionalesLayout.createSequentialGroup()
                        .addGroup(pnlDatosAdicionalesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(txtNit, javax.swing.GroupLayout.DEFAULT_SIZE, 30, Short.MAX_VALUE)
                            .addComponent(lbNit, javax.swing.GroupLayout.DEFAULT_SIZE, 30, Short.MAX_VALUE)
                            .addComponent(btnBuscTerceros, javax.swing.GroupLayout.DEFAULT_SIZE, 30, Short.MAX_VALUE))
                        .addGap(3, 3, 3)
                        .addGroup(pnlDatosAdicionalesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(lbRazonSocial, javax.swing.GroupLayout.DEFAULT_SIZE, 30, Short.MAX_VALUE)
                            .addComponent(txtNombre, javax.swing.GroupLayout.DEFAULT_SIZE, 30, Short.MAX_VALUE))
                        .addGap(3, 3, 3)
                        .addGroup(pnlDatosAdicionalesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(txtPlaca, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(lbPlaca, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(btnBuscarPlaca, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, 30, Short.MAX_VALUE))
                        .addGap(5, 5, 5)
                        .addComponent(lbCupo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(5, 5, 5)
                        .addComponent(jSeparator2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(10, 10, 10)
                        .addGroup(pnlDatosAdicionalesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(txtTurno, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(lbOtroConsecutivo, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                        .addGap(5, 5, 5)
                        .addComponent(jtblComprobantes, javax.swing.GroupLayout.DEFAULT_SIZE, 113, Short.MAX_VALUE)
                        .addGap(15, 15, 15)
                        .addGroup(pnlDatosAdicionalesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(lbObservaciones, javax.swing.GroupLayout.DEFAULT_SIZE, 33, Short.MAX_VALUE)
                            .addComponent(lbCar, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                        .addGap(0, 0, 0)
                        .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 50, Short.MAX_VALUE))
                    .addGroup(pnlDatosAdicionalesLayout.createSequentialGroup()
                        .addGroup(pnlDatosAdicionalesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                            .addComponent(txtDiasPlazo, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(lbDiasPlazo, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(chkSisteCredito, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                        .addGap(5, 5, 5)
                        .addGroup(pnlDatosAdicionalesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(lbFechaVencimiento, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(txtVencimiento, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(cmbVendedor, javax.swing.GroupLayout.PREFERRED_SIZE, 35, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(10, 10, 10)
                        .addComponent(jPanel6, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(8, 8, 8)
                        .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(0, 21, Short.MAX_VALUE)))
                .addContainerGap())
        );

        cmbVendedor.getAccessibleContext().setAccessibleName("");
        cmbVendedor.getAccessibleContext().setAccessibleDescription("");

        cmbListas.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "L1", "L2", "L3", "L4", "L5", "L6", "L7", "L8" }));
        cmbListas.addItemListener(new java.awt.event.ItemListener() {
            public void itemStateChanged(java.awt.event.ItemEvent evt) {
                cmbListasItemStateChanged(evt);
            }
        });
        cmbListas.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cmbListasActionPerformed(evt);
            }
        });

        txtPlaca1.setForeground(new java.awt.Color(255, 255, 255));
        txtPlaca1.setFont(new java.awt.Font("Arial", 0, 1)); // NOI18N

        txtCopago.setEditable(false);
        txtCopago.setText("0");
        txtCopago.setFont(new java.awt.Font("Arial", 0, 12)); // NOI18N

        lbTitulo.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lbTitulo.setText("FACTURACIÓN");
        lbTitulo.setFont(new java.awt.Font("Arial", 1, 10)); // NOI18N

        txtFechaFactura.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        txtFechaFactura.setDisabledTextColor(new java.awt.Color(0, 0, 0));
        txtFechaFactura.setEnabled(false);
        txtFechaFactura.setFont(new java.awt.Font("Arial", 1, 14)); // NOI18N
        txtFechaFactura.setName("Plazo"); // NOI18N
        txtFechaFactura.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtFechaFacturaActionPerformed(evt);
            }
        });
        txtFechaFactura.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtFechaFacturaKeyReleased(evt);
            }
            public void keyTyped(java.awt.event.KeyEvent evt) {
                txtFechaFacturaKeyTyped(evt);
            }
        });

        pnlCuentaCobro.setBackground(new java.awt.Color(251, 252, 253));

        cmbMes.setModel(new javax.swing.DefaultComboBoxModel(new String[] { " ", "Enero", "Febrero", "Marzo", "Abril", "Mayo", "Junio", "Julio", "Agosto", "Septiembre", "Octubre", "Noviembre", "Diciembre" }));
        cmbMes.setFont(new java.awt.Font("Arial", 1, 18)); // NOI18N

        javax.swing.GroupLayout pnlCuentaCobroLayout = new javax.swing.GroupLayout(pnlCuentaCobro);
        pnlCuentaCobro.setLayout(pnlCuentaCobroLayout);
        pnlCuentaCobroLayout.setHorizontalGroup(
            pnlCuentaCobroLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlCuentaCobroLayout.createSequentialGroup()
                .addContainerGap(123, Short.MAX_VALUE)
                .addComponent(cmbMes, javax.swing.GroupLayout.PREFERRED_SIZE, 105, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(24, 24, 24))
        );
        pnlCuentaCobroLayout.setVerticalGroup(
            pnlCuentaCobroLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, pnlCuentaCobroLayout.createSequentialGroup()
                .addComponent(cmbMes, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(0, 0, 0))
        );

        txtCupo.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        txtCupo.setDisabledTextColor(new java.awt.Color(0, 0, 0));
        txtCupo.setEnabled(false);
        txtCupo.setFont(new java.awt.Font("Arial", 1, 14)); // NOI18N
        txtCupo.setName("Plazo"); // NOI18N
        txtCupo.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtCupoActionPerformed(evt);
            }
        });
        txtCupo.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtCupoKeyReleased(evt);
            }
            public void keyTyped(java.awt.event.KeyEvent evt) {
                txtCupoKeyTyped(evt);
            }
        });

        txtCartera.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        txtCartera.setDisabledTextColor(new java.awt.Color(0, 0, 0));
        txtCartera.setEnabled(false);
        txtCartera.setFont(new java.awt.Font("Arial", 1, 14)); // NOI18N
        txtCartera.setName("Plazo"); // NOI18N
        txtCartera.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtCarteraActionPerformed(evt);
            }
        });
        txtCartera.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtCarteraKeyReleased(evt);
            }
            public void keyTyped(java.awt.event.KeyEvent evt) {
                txtCarteraKeyTyped(evt);
            }
        });

        cmbListaPrecio.setModel(new javax.swing.DefaultComboBoxModel(new String[] { " ", "L1", "L2", "L3", "L4", "L5", "L6", "L7", "L8" }));

        rdTipoNormal.setBackground(new java.awt.Color(255, 255, 255));
        grpCopago.add(rdTipoNormal);
        rdTipoNormal.setFont(new java.awt.Font("Arial", 0, 11)); // NOI18N
        rdTipoNormal.setSelected(true);
        rdTipoNormal.setText("Normal");

        rdTipoCopago.setBackground(new java.awt.Color(255, 255, 255));
        grpCopago.add(rdTipoCopago);
        rdTipoCopago.setFont(new java.awt.Font("Arial", 0, 11)); // NOI18N
        rdTipoCopago.setText("Copago");

        txtDescGeneral.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        txtDescGeneral.setText("0");
        txtDescGeneral.setFont(new java.awt.Font("Arial", 0, 18)); // NOI18N
        txtDescGeneral.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtDescGeneralActionPerformed(evt);
            }
        });
        txtDescGeneral.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtDescGeneralKeyReleased(evt);
            }
            public void keyTyped(java.awt.event.KeyEvent evt) {
                txtDescGeneralKeyTyped(evt);
            }
        });

        pnlInformacionNotaDebito.setBackground(new java.awt.Color(251, 252, 253));

        lbFacturaRelacionada.setText("Factura relacionada:");
        lbFacturaRelacionada.setFont(new java.awt.Font("Arial", 0, 16)); // NOI18N

        txtRelacion.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        txtRelacion.setFont(new java.awt.Font("Arial", 1, 14)); // NOI18N
        txtRelacion.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtRelacionKeyReleased(evt);
            }
        });

        lbConceptoNotaDebito.setText("Concepto:");
        lbConceptoNotaDebito.setFont(new java.awt.Font("Arial", 0, 16)); // NOI18N

        cmbConcepto.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "SELECCIONAR...", "Intereses", "Gastos por cobrar", "Cambio del valor", "Otros" }));
        cmbConcepto.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N

        rdNotaDebitoPos.setBackground(new java.awt.Color(255, 255, 255));
        rdNotaDebitoPos.setFont(new java.awt.Font("Arial", 0, 16)); // NOI18N
        rdNotaDebitoPos.setText("NOTA DÉBITO POS");

        javax.swing.GroupLayout pnlInformacionNotaDebitoLayout = new javax.swing.GroupLayout(pnlInformacionNotaDebito);
        pnlInformacionNotaDebito.setLayout(pnlInformacionNotaDebitoLayout);
        pnlInformacionNotaDebitoLayout.setHorizontalGroup(
            pnlInformacionNotaDebitoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlInformacionNotaDebitoLayout.createSequentialGroup()
                .addGap(15, 15, 15)
                .addComponent(lbFacturaRelacionada, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(txtRelacion, 80, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(10, 10, 10)
                .addComponent(lbConceptoNotaDebito, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(cmbConcepto, 120, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(10, 10, 10)
                .addComponent(rdNotaDebitoPos)
                .addGap(15, 15, 15))
        );
        pnlInformacionNotaDebitoLayout.setVerticalGroup(
            pnlInformacionNotaDebitoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlInformacionNotaDebitoLayout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addGroup(pnlInformacionNotaDebitoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lbFacturaRelacionada, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtRelacion, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lbConceptoNotaDebito, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(cmbConcepto, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(rdNotaDebitoPos))
                .addGap(5, 5, 5))
        );

        javax.swing.GroupLayout pnlOcultarLayout = new javax.swing.GroupLayout(pnlOcultar);
        pnlOcultar.setLayout(pnlOcultarLayout);
        pnlOcultarLayout.setHorizontalGroup(
            pnlOcultarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlOcultarLayout.createSequentialGroup()
                .addGroup(pnlOcultarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(pnlOcultarLayout.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(rdTipoNormal, javax.swing.GroupLayout.PREFERRED_SIZE, 71, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(rdTipoCopago)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtCopago, javax.swing.GroupLayout.PREFERRED_SIZE, 66, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtPlaca1, javax.swing.GroupLayout.PREFERRED_SIZE, 72, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtDescGeneral, javax.swing.GroupLayout.PREFERRED_SIZE, 113, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(lbTitulo, javax.swing.GroupLayout.PREFERRED_SIZE, 98, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(76, 76, 76)
                        .addComponent(cmbListas, javax.swing.GroupLayout.PREFERRED_SIZE, 50, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(pnlCuentaCobro, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(pnlOcultarLayout.createSequentialGroup()
                        .addGroup(pnlOcultarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(pnlOcultarLayout.createSequentialGroup()
                                .addComponent(txtCupo, javax.swing.GroupLayout.PREFERRED_SIZE, 108, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(txtCartera, javax.swing.GroupLayout.PREFERRED_SIZE, 108, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(217, 217, 217)
                                .addComponent(txtFechaFactura, javax.swing.GroupLayout.PREFERRED_SIZE, 108, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                            .addGroup(pnlOcultarLayout.createSequentialGroup()
                                .addComponent(pnlInformacionNotaDebito, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addGap(58, 58, 58)))
                        .addComponent(cmbListaPrecio, javax.swing.GroupLayout.PREFERRED_SIZE, 111, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(216, 216, 216))
            .addGroup(pnlOcultarLayout.createSequentialGroup()
                .addGroup(pnlOcultarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(pnlDatosAdicionales, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(pnlOcultarLayout.createSequentialGroup()
                        .addComponent(lbNumeroDocumento, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(lbNoFactura, javax.swing.GroupLayout.PREFERRED_SIZE, 120, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(0, 0, Short.MAX_VALUE))
        );
        pnlOcultarLayout.setVerticalGroup(
            pnlOcultarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlOcultarLayout.createSequentialGroup()
                .addGap(0, 0, 0)
                .addGroup(pnlOcultarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(pnlOcultarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(rdTipoNormal)
                        .addComponent(rdTipoCopago)
                        .addComponent(txtCopago, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(txtPlaca1, javax.swing.GroupLayout.PREFERRED_SIZE, 31, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(pnlOcultarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                        .addGroup(javax.swing.GroupLayout.Alignment.LEADING, pnlOcultarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(lbTitulo, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(cmbListas, javax.swing.GroupLayout.PREFERRED_SIZE, 31, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addComponent(txtDescGeneral, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addComponent(pnlCuentaCobro, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(pnlOcultarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(cmbListaPrecio, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(pnlOcultarLayout.createSequentialGroup()
                        .addGroup(pnlOcultarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(txtFechaFactura, javax.swing.GroupLayout.PREFERRED_SIZE, 21, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGroup(pnlOcultarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                .addComponent(txtCupo, javax.swing.GroupLayout.PREFERRED_SIZE, 21, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addComponent(txtCartera, javax.swing.GroupLayout.PREFERRED_SIZE, 21, javax.swing.GroupLayout.PREFERRED_SIZE)))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(pnlInformacionNotaDebito, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(7, 7, 7)
                .addComponent(pnlDatosAdicionales, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(pnlOcultarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lbNumeroDocumento, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lbNoFactura, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(0, 0, 0))
        );

        jPanel3.setBackground(new java.awt.Color(251, 252, 253));

        btnInformacionAdicional.setText("INFORMACIÓN ADICIONAL");
        btnInformacionAdicional.setToolTipText("Comprador, comprobante, vendedor, plazo, observaciones e impuestos");
        btnInformacionAdicional.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnInformacionAdicionalActionPerformed(evt);
            }
        });

        txtTotal.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        txtTotal.setText("Total: $ 0");
        txtTotal.setFont(new java.awt.Font("Arial", 1, 22)); // NOI18N

        pnlBotones.setBackground(new java.awt.Color(251, 252, 253));

        btnLimpiar.setText("LIMPIAR");
        btnLimpiar.setToolTipText("Ctrl+L");
        btnLimpiar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnLimpiarActionPerformed(evt);
            }
        });

        btnGuardar.setText("FACTURAR");
        btnGuardar.setToolTipText("Ctrl+G");
        btnGuardar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnGuardarActionPerformed(evt);
            }
        });
        btnGuardar.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                btnGuardarKeyReleased(evt);
            }
        });

        btnReImprimir.setText("REIMPRIMIR");
        btnReImprimir.setEnabled(false);
        btnReImprimir.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnReImprimirActionPerformed(evt);
            }
        });

        btnModificar.setText("MODIFICAR");
        btnModificar.setEnabled(false);
        btnModificar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnModificarActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout pnlBotonesLayout = new javax.swing.GroupLayout(pnlBotones);
        pnlBotones.setLayout(pnlBotonesLayout);
        pnlBotonesLayout.setHorizontalGroup(
            pnlBotonesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlBotonesLayout.createSequentialGroup()
                .addGap(0, 0, 0)
                .addComponent(btnGuardar, javax.swing.GroupLayout.PREFERRED_SIZE, 140, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(1, 1, 1)
                .addComponent(btnReImprimir, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(1, 1, 1)
                .addComponent(btnModificar, javax.swing.GroupLayout.PREFERRED_SIZE, 140, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(1, 1, 1)
                .addComponent(btnLimpiar, javax.swing.GroupLayout.PREFERRED_SIZE, 140, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, 0))
        );
        pnlBotonesLayout.setVerticalGroup(
            pnlBotonesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlBotonesLayout.createSequentialGroup()
                .addGap(0, 0, 0)
                .addGroup(pnlBotonesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnGuardar, javax.swing.GroupLayout.PREFERRED_SIZE, 46, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnReImprimir, javax.swing.GroupLayout.PREFERRED_SIZE, 46, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnModificar, javax.swing.GroupLayout.PREFERRED_SIZE, 46, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnLimpiar, javax.swing.GroupLayout.PREFERRED_SIZE, 46, javax.swing.GroupLayout.PREFERRED_SIZE)))
        );

        jSeparator4.setForeground(new java.awt.Color(221, 226, 232));
        jSeparator4.setOrientation(javax.swing.SwingConstants.VERTICAL);

        jPanel8.setBackground(new java.awt.Color(251, 252, 253));

        lbTotalDescuento1.setText("N° Unidades:");
        lbTotalDescuento1.setFont(new java.awt.Font("Arial", 0, 16)); // NOI18N
        lbTotalDescuento1.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                lbTotalDescuento1MouseClicked(evt);
            }
        });

        txtCantUnidades.setText("0");
        txtCantUnidades.setFont(new java.awt.Font("Arial", 0, 16)); // NOI18N
        txtCantUnidades.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                txtCantUnidadesMouseClicked(evt);
            }
        });

        lbTotalDescuento2.setText("N° Productos:");
        lbTotalDescuento2.setFont(new java.awt.Font("Arial", 0, 16)); // NOI18N
        lbTotalDescuento2.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                lbTotalDescuento2MouseClicked(evt);
            }
        });

        txtCantProductos.setText("0");
        txtCantProductos.setFont(new java.awt.Font("Arial", 0, 16)); // NOI18N
        txtCantProductos.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                txtCantProductosMouseClicked(evt);
            }
        });

        javax.swing.GroupLayout jPanel8Layout = new javax.swing.GroupLayout(jPanel8);
        jPanel8.setLayout(jPanel8Layout);
        jPanel8Layout.setHorizontalGroup(
            jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel8Layout.createSequentialGroup()
                .addGap(0, 31, Short.MAX_VALUE)
                .addGroup(jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(lbTotalDescuento2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(lbTotalDescuento1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(txtCantUnidades, javax.swing.GroupLayout.DEFAULT_SIZE, 72, Short.MAX_VALUE)
                    .addComponent(txtCantProductos, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
        );
        jPanel8Layout.setVerticalGroup(
            jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel8Layout.createSequentialGroup()
                .addGroup(jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lbTotalDescuento1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtCantUnidades, javax.swing.GroupLayout.PREFERRED_SIZE, 19, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(3, 3, 3)
                .addGroup(jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lbTotalDescuento2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtCantProductos, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(0, 0, 0))
        );

        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addGap(3, 3, 3)
                .addComponent(pnlBotones, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(1, 1, 1)
                .addComponent(btnInformacionAdicional, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(jPanel8, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jSeparator4, javax.swing.GroupLayout.PREFERRED_SIZE, 12, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(txtTotal, javax.swing.GroupLayout.PREFERRED_SIZE, 199, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(34, 34, 34))
        );
        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addGroup(jPanel3Layout.createSequentialGroup()
                        .addGap(3, 3, 3)
                        .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(btnInformacionAdicional, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(pnlBotones, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
                    .addGroup(javax.swing.GroupLayout.Alignment.LEADING, jPanel3Layout.createSequentialGroup()
                        .addGap(5, 5, 5)
                        .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel3Layout.createSequentialGroup()
                                .addGap(3, 3, 3)
                                .addComponent(txtTotal, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                            .addComponent(jSeparator4)
                            .addComponent(jPanel8, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))))
                .addGap(5, 5, 5))
        );

        javax.swing.GroupLayout pnlFormularioLayout = new javax.swing.GroupLayout(pnlFormulario);
        pnlFormulario.setLayout(pnlFormularioLayout);
        pnlFormularioLayout.setHorizontalGroup(
            pnlFormularioLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlFormularioLayout.createSequentialGroup()
                .addGap(5, 5, 5)
                .addGroup(pnlFormularioLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(pnlOcultar, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(tapControl)
                    .addComponent(jPanel3, javax.swing.GroupLayout.PREFERRED_SIZE, 0, Short.MAX_VALUE))
                .addGap(5, 5, 5))
        );
        pnlFormularioLayout.setVerticalGroup(
            pnlFormularioLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlFormularioLayout.createSequentialGroup()
                .addGap(3, 3, 3)
                .addComponent(tapControl)
                .addGap(5, 5, 5)
                .addComponent(jPanel3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(pnlOcultar, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, 0))
        );

        jScrollPane2.setViewportView(pnlFormulario);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jScrollPane2, javax.swing.GroupLayout.DEFAULT_SIZE, 1248, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(jScrollPane2, javax.swing.GroupLayout.DEFAULT_SIZE, 890, Short.MAX_VALUE)
                .addGap(3, 3, 3))
        );
    }// </editor-fold>//GEN-END:initComponents

    private Object[] calcularDescuento(int fila, BigDecimal subtotal, boolean mostrarAlerta) {
        BigDecimal descuento = big.getBigDecimal("0");
        BigDecimal porcentaje = big.getBigDecimal("0");
        BigDecimal porcentaje2 = big.getBigDecimal("0");

        switch (DatosMaestra.normalizarTipoDescuento(DatosMaestra.getTipoDescuento())) {
            case DatosMaestra.DESCUENTO_PORCENTAJE:
                if (!tblProductos.getValueAt(fila, 5).toString().equals("0.0") && !tblProductos.getValueAt(fila, 5).toString().equals("0")) {
                    if ((boolean) tblProductos.getValueAt(fila, 18)) {

                        if (tblProductos.getValueAt(fila, 5).toString().equals("")) {
                            porcentaje2 = big.getBigDecimal("0");
                        } else {
                            porcentaje2 = big.getBigDecimal(tblProductos.getValueAt(fila, 5).toString().replace(",", ".")).divide(big.getBigDecimal("100"));
                        }
                        porcentaje = big.getBigDecimal(porcentaje2);
                        descuento = big.getMoneda(big.setNumero(subtotal.multiply(porcentaje)));
                        porcentaje2 = porcentaje2.multiply(big.getBigDecimal("100"));
                    } else {
                        if (mostrarAlerta) {
                            ControladorAlertas.alert("Este producto no puede generar descuento.");
                        }
                        porcentaje2 = big.getBigDecimal("0");
                        descuento = big.getMoneda("0");
                    }
                } else {
                    porcentaje2 = big.getBigDecimal("0");
                    descuento = big.getMoneda("0");
                }
                break;
            case DatosMaestra.DESCUENTO_VALOR:
                if (!tblProductos.getValueAt(fila, 6).toString().equals(this.simbolo + " 0")) {
                    if ((boolean) tblProductos.getValueAt(fila, 18)) {
                        descuento = big.getMoneda(tblProductos.getValueAt(fila, 6).toString());
                        porcentaje2 = big.getBigDecimal(descuento.multiply(big.getBigDecimal("100")).divide(subtotal, 2, RoundingMode.HALF_DOWN));
                    } else {
                        if (mostrarAlerta) {
                            ControladorAlertas.alert("Este producto no puede generar descuento.");
                        }
                        porcentaje2 = big.getBigDecimal("0");
                        descuento = big.getMoneda("0");
                    }
                } else {
                    porcentaje2 = big.getBigDecimal("0");
                    descuento = big.getMoneda("0");
                }
                break;
        }

        return new Object[]{descuento, porcentaje2};
    }

    private String obtenerTipoComprobante() {
        String tipoComprobante = "";
        for (int i = 0; i < tblComprobantes.getRowCount(); i++) {
            if ((Boolean) tblComprobantes.getValueAt(i, 2)) {
                if (null != tblComprobantes.getValueAt(i, 7)) {
                    tipoComprobante = tblComprobantes.getValueAt(i, 7).toString();
                }
            }
        }

        if (tipoComprobante.isEmpty()) {
            return Constantes.FACTURACION_NORMAL;
        }

        if (esNotaDebito() && Constantes.FACTURACION_ELECTRONICA.equals(tipoComprobante) && rdNotaDebitoPos.isSelected()) {
            return Constantes.FACTURACION_ELECTRONICA_POS;
        }

        return tipoComprobante;
    }

    private boolean validarDocumentoElectronico(ModeloContacto datosCliente, String vendedor) {
        if (esNotaDebito()) {
            return squemaFacturacionElectronica.validaciones_facturacionElectronica(datosCliente, vendedor,
                    obtenerDatosValidacionNotaDebito(), true, false);
        }

        return squemaFacturacionElectronica.validaciones_facturacionElectronica(datosCliente, vendedor, null, false, false);
    }

    private boolean validacionesGeneralesDeFacturacion(ModeloContacto datosCliente) {
        String tipoComprobante = obtenerTipoComprobante();
        String vendedor = vendedorSeleccionado();

        if (!squemaFacturacion.validaciones_facturacion(new ModeloValidacionFactura(datosCliente))) {
            return false;
        }

        if (Constantes.esFacturacionElectronica(tipoComprobante)
                && (tipoProceso.equals(TipoDocumento.FACTURACION.getValor())
                || tipoProceso.equals(TipoDocumento.MESA.getValor())
                || esNotaDebito())) {
            if (!validarDocumentoElectronico(datosCliente, vendedor)) {
                return false;
            }
        }

        if (!validarDetallesSeleccionados()) {
            return false;
        }

        if (!squemaFacturacion.validaciones_detalle_facturacion(tblProductos, tipoComprobante, tipoProceso, null, false, this.saltarPasosFactura)) {
            return false;
        }

        return true;
    }

    private ModeloContacto obtenerDatosClienteCargado() {
        if (null == ID_CLIENTE_CARGADO || ID_CLIENTE_CARGADO.isEmpty()) {
            return new ModeloContacto();
        }
        return instancias.getSql().getDatosTercero(ID_CLIENTE_CARGADO);
    }

    private boolean validacionesGeneralesDeFacturacion(ModeloContacto datosCliente,
            ResultadoValidacionInventario inventario, boolean facturarSinInventario) {
        String tipoComprobante = obtenerTipoComprobante();

        if (facturacionDesdeDocumentos) {
            return true;
        }

        int diasPlazoInt = 0;
        try {
            diasPlazoInt = Integer.parseInt(txtDiasPlazo.getText());
        } catch (Exception e) {
        }

        ModeloValidacionFactura datosValidacion = new ModeloValidacionFactura(datosCliente);
        datosValidacion.setTipoProceso(tipoProceso);
        datosValidacion.setTitulo(lbTitulo.getText());
        datosValidacion.setNit(txtNit.getText());
        datosValidacion.setCantIncremento(txtCantIncremento.getText());
        datosValidacion.setSaltarPasos(this.saltarPasosFactura);
        datosValidacion.setCheckCupo(DatosMaestra.isValidarCupoCredito());
        datosValidacion.setDiasPlazo(txtDiasPlazo.getText());
        datosValidacion.setCupo(txtCupo.getText());
        datosValidacion.setFacturaCredito(esFacturaCredito);
        datosValidacion.setInteres(txtInteres.getText());
        datosValidacion.setSisteCredito(chkSisteCredito.isSelected());
        datosValidacion.setDiasPlazoInt(diasPlazoInt);
        datosValidacion.setCuotas(txtCuotas.getText());
        datosValidacion.setTipoPlazoIndex(cmbTipoPlazo.getSelectedIndex());
        datosValidacion.setFechaDesenvolso(metodos.fecha(metodos.desdeDate(dtFechaDesenvolso.getCurrent())));
        datosValidacion.setFilasTablaCuotas(tblCuotas.getRowCount());
        datosValidacion.setValidarCliente(!seMostraraPanelDePago());
        datosValidacion.setVendedor(vendedorSeleccionado());

        if (!squemaFacturacion.validacionesCompletas(datosValidacion, tblProductos, tipoComprobante, inventario, facturarSinInventario)) {
            return false;
        }

        return validarDetallesSeleccionados();
    }

    private String validacionInicialFactura() {

        String idBodega = Bodegas.predeterminada();
        if (instancias.getConfiguraciones().isRestaurante()) {
            agregarAdicionesATabla(idBodega);
        }

        for (int i = 0; i < tblProductos.getRowCount(); i++) {
            calcularTabla(i, true);
        }

        tblProductos.removeEditor();

        ResultadoValidacionInventario resultadoValidacion = this.saltarPasosFactura ? null : validarInventarioProductos(idBodega);

        ModeloContacto datosCliente = obtenerDatosClienteCargado();

        tipoComprobanteValidado = obtenerTipoComprobante();
        boolean validado = abrirInformacionAntesDeGuardar()
                ? solicitarDatosYValidar(resultadoValidacion)
                : validacionesGeneralesDeFacturacion(datosCliente, resultadoValidacion, DatosMaestra.isFacturarSinInventario());
        if (!validado) {
            borrarAdiciones();
            return "";
        }
        datosCliente = obtenerDatosClienteCargado();

        if (tipoProceso.equals(TipoDocumento.MESA.getValor()) && lbTitulo.getText().equals("DOMICILIO")) {
            txtDiasPlazo.setText("1");
            calcularDiasPlazo(null);
        }

        tblProductos.removeEditor();

        if (!saltarPasosFactura) {
        }

        DATOS_CLIENTE_CARGADO = datosCliente;
        return facturar(null, "");
    }

    public final void actualizarListasPrecio() {
        List<String> nombres = new ArrayList<>();
        for (Integer numero : daoListaPrecio.obtenerNumerosLista()) {
            nombres.add("L" + numero);
        }

        cmbListas.setModel(new DefaultComboBoxModel(nombres.toArray()));

        nombres.add(0, " ");
        cmbListaPrecio.setModel(new DefaultComboBoxModel(nombres.toArray()));
    }

    /**
     * Al editar la lista de una línea solo se ofrecen las listas que tiene ese
     * producto (la L1 y sus listas con precio), más la que la línea ya tenga
     * seleccionada.
     */
    private void cargarListasDelProducto(int fila, Object listaActual) {
        List<String> nombres = new ArrayList<>();
        nombres.add("L" + ModeloListaPrecio.LISTA_PRINCIPAL);

        Object idSistema = tblProductos.getValueAt(fila, 32);
        if (idSistema != null) {
            for (ModeloListaPrecio lista : daoListaPrecio.obtenerListas(idSistema.toString())) {
                if (lista.getPrecio().signum() > 0) {
                    nombres.add(lista.getNombre());
                }
            }
        }

        if (listaActual != null && !nombres.contains(listaActual.toString())) {
            nombres.add(listaActual.toString());
        }

        cmbListas.setModel(new DefaultComboBoxModel(nombres.toArray()));
    }

    /**
     * Selecciona la lista del cliente; si ningún producto la tiene aún se
     * agrega al combo para no perderla.
     */
    private void seleccionarListaPrecio(String lista) {
        if (lista != null && !lista.trim().isEmpty()) {
            DefaultComboBoxModel modelo = (DefaultComboBoxModel) cmbListaPrecio.getModel();
            if (modelo.getIndexOf(lista) < 0) {
                modelo.addElement(lista);
            }
        }

        cmbListaPrecio.setSelectedItem(lista);
    }

    public void limpiar(boolean actualizar) {

        instancias.setCancelarFactura(false);
        reiniciarEstadoInterno();

        btnLimpiar.setVisible(true);
        btnPasarACongelada.setVisible(false);
        chkSinEstablecer.setSelected(false);
        txtCantIncremento.setText("");
        txtCantFacturados.setText("");
        dtDesde.setSelectedDate(metodos.haciaDate(metodos.fecha3(metodosGenerales.fecha())));
        dtHasta.setSelectedDate(metodos.haciaDate(metodos.fecha3(metodosGenerales.fecha())));
        chkSisteCredito.setEnabled(false);
        chkSisteCredito.setSelected(false);

        lbCupo.setVisible(false);
        txtCantidad.setText(DatosMaestra.getCantidadEstablecidaAlCargar());
        tblProductos.setEnabled(true);
        setTipo();
        txtNombre.setEnabled(false);
        txtNombre.setEditable(false);

        if (this.tipoProceso.equals("mesa")) {
            instancias.getSql().cambiarEstadoMesa(instancias.getTitulo(), "DISPONIBLE");
        }

        btnGuardar.setEnabled(true);
        btnGuardar.setVisible(true);

        sincronizarTurno();
        txtPlaca.setEnabled(true);
        txtPlaca.setText("");

        txtRtf.setText(this.simbolo + " 0");
        txtDescGeneral.setText(this.simbolo + " 0");
        txtRiva.setText(this.simbolo + " 0");
        cmbRtf.setSelectedIndex(0);
        chkReteIva.setSelected(false);
        txtObservaciones.setText("");
        txtPorcentaje.setText("");

        txtCargar.setText("");
        txtCargar.setEnabled(true);

        txtCantProductos.setText("0");
        txtCantUnidades.setText("0");

        if (esFacturaCredito) {
            limpiarPanelCredito();
        }

        limpiarTabla(modeloPro);
        productosDisenados.clear();
        limpiarTotalesDocumento();

        if (actualizar) {
            actualizarClienteYConsecutivo();
        }

        activarCampos(true);
        reiniciarInstanciasPagos();

        if (this.tipoProceso.equals(TipoDocumento.FACTURACION.getValor()) || (tipoProceso.equals("mesa") && lbTitulo.getText().equals("DOMICILIO"))) {
            instancias.setTitulo("");
        }

        if (this.tipoProceso.equals(TipoDocumento.FACTURACION.getValor())) {
            btnReImprimir.setVisible(false);
        }

        if (esNotaDebito()) {
            limpiarCamposNotaDebito();
        }

        btnModificar.setVisible(false);
        tblProductos.removeEditor();
        actualizarBotonesMesa();
    }

    private void reiniciarEstadoInterno() {
        this.fotoInicialMesa = null;
        this.lineasOriginales = new ArrayList<>();
        this.documentoCargado = null;
        this.saltarPasosFactura = false;
        this.fechaFacturaAutomatica = "";
        this.loteCuentasCobro = "";
        this.focusDiasPlazo = false;
        this.ndPeluqueria = "";
        this.ndGuarderia = "";
        this.ndHospitalizacion = "";
        this.diasHospitalizacion = "";
        this.horasHospitalizacion = "";
    }

    private void sincronizarTurno() {
        String turno = "";
        if (txtTurno.isVisible() && instancias.getConfiguraciones().isRestaurante()) {
            turno = String.valueOf(new Dao.Configuraciones.DaoMaestra().obtenerTurnoConsecutivo());
            txtTurno.setText(turno);
        } else {
            txtTurno.setText("");
        }
        instancias.getMaestra().setTurno(turno);
        instancias.getMaestra().actualizarTurno();
    }

    private void limpiarTabla(DefaultTableModel modelo) {
        while (modelo.getRowCount() > 0) {
            modelo.removeRow(0);
        }
    }

    private void limpiarPanelCredito() {
        txtCuotas.setText("");
        txtInteres.setText("");
        txtCuotaInicial.setText(this.simbolo + " 0");
        txtValorVenta.setText(this.simbolo + " 0");
        txtTotalCredito.setText(this.simbolo + " 0");
        txtValorCredito.setText(this.simbolo + " 0");
        txtTotalIntereses.setText(this.simbolo + " 0");
        cmbTipoPlazo.setSelectedIndex(0);
        dtFechaDesenvolso.setSelectedDate(metodos.haciaDate2(metodosGenerales.fecha()));
        limpiarTabla((DefaultTableModel) tblCuotas.getModel());
    }

    private void limpiarTotalesDocumento() {
        txtSubTotal.setText(this.simbolo + " 0");
        txtTotal.setText("Total: " + this.simbolo + " 0");
        txtTotalIva.setText(this.simbolo + " 0");
        txtTotalImpoconsumo.setText(this.simbolo + " 0");
        txtTotalDescuentos.setText(this.simbolo + " 0");
    }

    private void reiniciarClienteCargado() {
        ID_CLIENTE_CARGADO = "";
        DATOS_CLIENTE_CARGADO = null;
        actualizarBotonesMesa();
    }

    private void actualizarClienteYConsecutivo() {
        reiniciarClienteCargado();
        txtNit.setText("");
        txtNombre.setText("");
        txtDiasPlazo.setText("0");
        txtVencimiento.setText(txtFechaFactura.getText());

        int fila = 0;
        for (int i = 0; i < tblComprobantes.getRowCount(); i++) {
            if ((Boolean) tblComprobantes.getValueAt(i, 2)) {
                fila = i;
            }
        }
        actualizarConsecutivo(fila);

        if (DatosMaestra.isVentasContadoPredeterminado()
                && !(this.tipoProceso.equals(TipoDocumento.PEDIDO.getValor()) && this.tipoProceso.equals(TipoDocumento.PLAN_SEPARE.getValor()))) {
            cargar1010();
        }
    }

    private void reiniciarInstanciasPagos() {
        instancias.setDevuelta(BigDecimal.ZERO);
        instancias.setEfectivoDevuelta(big.getBigDecimal("0"));
        instancias.setNcDevuelta(big.getBigDecimal("0"));
        instancias.setTarjetaDevuelta(big.getBigDecimal("0"));
        instancias.setChequeDevuelta(big.getBigDecimal("0"));
        instancias.setTarjetaCredito(big.getBigDecimal("0"));
        instancias.setTransferencia(big.getBigDecimal("0"));
        instancias.setPropina(big.getBigDecimal("0"));
        instancias.setPorcPropina("0");
    }

    private void redireccionarRestauranteAlLimpiar() {
        if (this.tipoProceso.equals(TipoDocumento.MESA.getValor())) {
            if (instancias.getConfiguraciones().isRestaurante()) {
                instancias.getMesas().cargarRegistrosMesas();
                instancias.getMesas().cargarRegistros();
                instancias.getMesas().setSelected(true);
                instancias.getMenu().cambiarTitulo("MESAS");
            } else {
                instancias.getMesas().setSelected(true);
            }

            if (!instancias.getMenu().getSeVeElMenu()) {
                instancias.getMenu().expandirMenu();
            }
        }
    }

    public void aplicarClienteContadoPredeterminado() {
        if (modeloPro.getRowCount() > 0 || documentoCargado != null) {
            return;
        }
        String nit = txtNit.getText().trim();
        if (DatosMaestra.isVentasContadoPredeterminado()) {
            if (nit.isEmpty()) {
                cargar1010();
            }
        } else if (Constantes.CLIENTE_POR_DEFECTO.equals(nit)) {
            limpiarPlacaAlCambiarCliente();
            reiniciarClienteCargado();
            txtNit.setText("");
            txtNombre.setText("");
            txtDiasPlazo.setText("0");
            chkSisteCredito.setEnabled(false);
            chkSisteCredito.setSelected(false);
            txtObservaciones.setText("");
            lbCupo.setVisible(false);
            NC = null;
        }
    }

    public void cargar1010() {
        if (esPlanSepare() || esFacturaCredito) {
            return;
        }
        txtNit.setText(Constantes.CLIENTE_POR_DEFECTO);
        cargarCliente(Constantes.CLIENTE_POR_DEFECTO);
    }

    private boolean llevaResolucion() {
        return !(TipoDocumento.COTIZACION.getValor().equals(this.tipoProceso)
                || TipoDocumento.PEDIDO.getValor().equals(this.tipoProceso)
                || TipoDocumento.PLAN_SEPARE.getValor().equals(this.tipoProceso)
                || TipoDocumento.ORDER_SERVICIO.getValor().equals(this.tipoProceso));
    }

    private boolean esPlanSepare() {
        return TipoDocumento.PLAN_SEPARE.getValor().equals(this.tipoProceso);
    }

    private boolean abrirInformacionAntesDeGuardar() {
        return !saltarPasosFactura && !facturacionDesdeDocumentos && !seMostraraPanelDePago();
    }

    private boolean solicitarDatosYValidar(ResultadoValidacionInventario inventario) {
        VistaInformacionAdicional modal = new VistaInformacionAdicional(instancias.getMenu(), obtenerPanelInformacionAdicional(),
                lbTitulo.getText(), lbNumeroDocumento, lbNoFactura);
        modal.setValidacionAntesDePagar(() -> validacionesGeneralesDeFacturacion(obtenerDatosClienteCargado(), inventario,
                DatosMaestra.isFacturarSinInventario()));
        modal.setVisible(true);
        return modal.isAceptado();
    }

    public void cambiarListaCliente() {
        if (tblProductos.getSelectedRow() != -1) {
            ModeloProducto codigo = daoProducto.obtenerDatosProducto(tblProductos.getValueAt(tblProductos.getSelectedRow(), 32).toString(), Bodegas.predeterminada());
            String valor = "";

            valor = big.setMonedaExacta(funcionalidadVentas.obtenerPrecioLista((String) tblProductos.getValueAt(tblProductos.getSelectedRow(), 37), codigo));

            tblProductos.setColumnSelectionInterval(3, 3);
            tblProductos.setRowSelectionInterval(tblProductos.getSelectedRow(), tblProductos.getSelectedRow());
            tblProductos.setValueAt(valor, tblProductos.getSelectedRow(), 2);
            tblProductos.transferFocus();

            //simulando enter sobre el producto
            KeyEvent evento = new KeyEvent(tblProductos, 0, 0, 0, 0);
            evento.setKeyCode(KeyEvent.VK_ENTER);
            tblProductosKeyReleased(evento);
        }
    }

    private void calcularDiasPlazo(java.awt.event.KeyEvent evt) {

        if (txtNombre.getText().equals("")) {
            ControladorAlertas.alert("Debe ingresar un cliente");
            txtDiasPlazo.setText("0");
            chkSisteCredito.setEnabled(false);
            chkSisteCredito.setSelected(false);
            txtNit.requestFocus();
        }

        if (txtNit.getText().equals(Constantes.CLIENTE_POR_DEFECTO)) {
            txtNit.requestFocus();
            focusDiasPlazo = true;
            txtDiasPlazo.setText("0");
            return;
        }

//        ndTercero nodo = sql.getDatosTercero(txtNit.getText());
        try {
            txtVencimiento.setText(metodos.sumarFecha(txtFechaFactura.getText(), Integer.parseInt(txtDiasPlazo.getText())));
        } catch (NumberFormatException exep) {
            txtVencimiento.setText(metodos.sumarFecha(txtFechaFactura.getText(), 0));
        }

        chkSisteCredito.setEnabled(true);

        if (!txtDiasPlazo.getText().equals("") && !txtDiasPlazo.getText().equals("0")) {

        } else {
            calcularEfectivo();
        }

        if (evt != null) {
            if (evt.getKeyCode() == KeyEvent.VK_ENTER) {
                txtCodigoProducto.requestFocus();
            }
        }
    }

    private void popBorrarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_popBorrarActionPerformed
        if (tblProductos.getSelectedRow() > -1) {

            int fila = tblProductos.getSelectedRow();
            if (tblProductos.getValueAt(fila, 16).equals("REALIZADO")) {
                ControladorAlertas.alert("No puede Borrar este producto");
                return;
            }

            if (!DatosMaestra.isBorrarProductos()
                    && (this.tipoProceso.equals(TipoDocumento.MESA.getValor()) || this.tipoProceso.equals(TipoDocumento.FACTURACION.getValor()))
                    && !instancias.getUsuario().equals("ADMIN")) {
                if (ControladorAlertas.option("No se puede borrar, ¿Solicitar permiso?")) {
                    String descripcionProducto = tblProductos.getValueAt(fila, 1).toString();
                    AccionesPermisos accion = new AccionesPermisos(false, false, true);
                    String tipoProcesoBorrar = this.tipoProceso.equals(TipoDocumento.FACTURACION.getValor()) ? "borrarProductoFactura" : "borrarProductoMesa";
                    VistaSolicitarPermisos permisos = new VistaSolicitarPermisos(null, tipoProcesoBorrar, accion, descripcionProducto, BigDecimal.ZERO);
                    permisos.setLocationRelativeTo(null);
                    permisos.setVistaOrigen(this);

                    // Con el modal abierto la tabla pierde la selección: se recuerda la
                    // fila para que eliminarFila() borre la correcta si se autoriza.
                    filaProductoPorBorrar = fila;
                    try {
                        permisos.setVisible(true);
                    } finally {
                        filaProductoPorBorrar = -1;
                    }
                    return;
                } else {
                    return;
                }
            }

            eliminarFila();
        } else {
            ControladorAlertas.alert("Seleccione un producto");
        }
    }//GEN-LAST:event_popBorrarActionPerformed

    private void cmbListasItemStateChanged(java.awt.event.ItemEvent evt) {//GEN-FIRST:event_cmbListasItemStateChanged
        // TODO add your handling code here:
    }//GEN-LAST:event_cmbListasItemStateChanged

    private void cmbListasActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbListasActionPerformed
        if (tblProductos.getSelectedRow() != -1) {

            String idBodega = Bodegas.predeterminada();

            ModeloProducto codigo = daoProducto.obtenerDatosProducto(tblProductos.getValueAt(tblProductos.getSelectedRow(), 32).toString(), idBodega);
            String valor = "";

            valor = big.setMonedaExacta(funcionalidadVentas.obtenerPrecioLista((String) tblProductos.getValueAt(tblProductos.getSelectedRow(), 37), codigo));

            tblProductos.setColumnSelectionInterval(3, 3);
            tblProductos.setColumnSelectionInterval(6, 6);
            tblProductos.setRowSelectionInterval(tblProductos.getSelectedRow(), tblProductos.getSelectedRow());
            tblProductos.setValueAt(valor, tblProductos.getSelectedRow(), 2);
            tblProductos.transferFocus();

            //simulando enter sobre el producto
            KeyEvent evento = new KeyEvent(tblProductos, 0, 0, 0, 0);
            evento.setKeyCode(KeyEvent.VK_ENTER);
            tblProductosKeyReleased(evento);
        }
    }//GEN-LAST:event_cmbListasActionPerformed

    private void txtPorcentajeKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtPorcentajeKeyReleased
        if (evt.getKeyCode() == KeyEvent.VK_ENTER) {

            if (topeDescuento) {
                if (Integer.parseInt(txtPorcentaje.getText()) > 20) {
                    txtPorcentaje.setText("20");
                }
            }

            tblProductos.removeEditor();

            int xyz = tblProductos.getRowCount();

            if (xyz > 0) {
                for (int y = 0; y < xyz; y++) {
                    tblProductos.setValueAt("0", y, 5);
                    tblProductos.setValueAt(this.simbolo + " 0", y, 6);
                    calcularTabla(y, false);
                }
            }

            if (xyz > 0) {
                BigDecimal porcentaje = big.getBigDecimal(txtPorcentaje.getText());
                for (int y = 0; y < xyz; y++) {
                    tblProductos.setValueAt(porcentaje, y, 5);
                    tblProductos.setValueAt(big.setMoneda(porcentaje.multiply(big.getMoneda(tblProductos.getValueAt(y, 2).toString()).divide(big.getBigDecimal("100")))), y, 6);
                    calcularTabla(y, false);
                }
            }

            txtPorcentaje.setBackground(Color.WHITE);
            txtPorcentaje.setForeground(Color.BLACK);

            cargarTotales();
            txtPorcentaje.requestFocus();
        } else {
            txtPorcentaje.setBackground(new Color(251, 238, 152));
            txtPorcentaje.setForeground(new Color(146, 137, 77));
        }

    }//GEN-LAST:event_txtPorcentajeKeyReleased

    private void txtPorcentajeKeyTyped(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtPorcentajeKeyTyped
        metodos.soloNum(evt);
    }//GEN-LAST:event_txtPorcentajeKeyTyped

    private void txtCargarKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtCargarKeyReleased
        if (evt.getKeyCode() == KeyEvent.VK_ENTER) {
            cargarMovimiento();
        }
    }//GEN-LAST:event_txtCargarKeyReleased

    private void txtFechaFacturaKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtFechaFacturaKeyReleased
        // TODO add your handling code here:
    }//GEN-LAST:event_txtFechaFacturaKeyReleased

    private void txtFechaFacturaKeyTyped(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtFechaFacturaKeyTyped
        // TODO add your handling code here:
    }//GEN-LAST:event_txtFechaFacturaKeyTyped

    private void txtVencimientoKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtVencimientoKeyReleased
        // TODO add your handling code here:
    }//GEN-LAST:event_txtVencimientoKeyReleased

    private void txtVencimientoKeyTyped(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtVencimientoKeyTyped
        // TODO add your handling code here:
    }//GEN-LAST:event_txtVencimientoKeyTyped

    private void txtDiasPlazoKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtDiasPlazoKeyReleased
        calcularDiasPlazo(evt);
    }//GEN-LAST:event_txtDiasPlazoKeyReleased

    private void txtDiasPlazoKeyTyped(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtDiasPlazoKeyTyped
        metodos.soloNum(evt);
    }//GEN-LAST:event_txtDiasPlazoKeyTyped

    private void cmbRtfItemStateChanged(java.awt.event.ItemEvent evt) {//GEN-FIRST:event_cmbRtfItemStateChanged
        cargarTotales();
    }//GEN-LAST:event_cmbRtfItemStateChanged

    private void cmbRtfActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbRtfActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_cmbRtfActionPerformed

    private void chkReteIvaItemStateChanged(java.awt.event.ItemEvent evt) {//GEN-FIRST:event_chkReteIvaItemStateChanged
        cargarTotales();
    }//GEN-LAST:event_chkReteIvaItemStateChanged

    private void chkReteIvaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_chkReteIvaActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_chkReteIvaActionPerformed

    private void txtNitActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtNitActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtNitActionPerformed

    private void txtNitKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtNitKeyReleased
        if (evt.getKeyCode() == KeyEvent.VK_ENTER) {
            cargarCliente(txtNit.getText());
        } else if (!txtNombre.getText().equals("")) {
            limpiarPlacaAlCambiarCliente();
            reiniciarClienteCargado();
            if (esFacturaCredito) {
                calcularCuotasCredito();
            } else {
                txtDiasPlazo.setText("0");
            }
            chkSisteCredito.setEnabled(false);
            chkSisteCredito.setSelected(false);
            txtNombre.setText("");
            txtObservaciones.setText("");
            txtCargar.setText("");
            lbCupo.setVisible(false);
            NC = null;
        }
    }//GEN-LAST:event_txtNitKeyReleased

    private void txtNitKeyTyped(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtNitKeyTyped
        // TODO add your handling code here:
    }//GEN-LAST:event_txtNitKeyTyped

    private void lbNitKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_lbNitKeyReleased
        // TODO add your handling code here:
    }//GEN-LAST:event_lbNitKeyReleased

    private void txtCodigoProductoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtCodigoProductoActionPerformed

    }//GEN-LAST:event_txtCodigoProductoActionPerformed

    private void txtCodigoProductoFocusGained(java.awt.event.FocusEvent evt) {//GEN-FIRST:event_txtCodigoProductoFocusGained
        cargarTotales();
    }//GEN-LAST:event_txtCodigoProductoFocusGained

    private void txtCodigoProductoKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtCodigoProductoKeyReleased
        if (evt.getKeyCode() == KeyEvent.VK_ENTER) {
            String codigo = txtCodigoProducto.getText().replace("'", "//");
            plu = true;

            String cantidad = txtCantidad.getText();
            cargarProducto(codigo, Utilidades.convertirBigDecimal(cantidad), 1, "", "", "", true, "", "", "", "", "");

            if (pnlCredito.isVisible()) {
                calcularCuotasCredito();
            }
        } else if (evt.getKeyCode() == KeyEvent.VK_TAB) {
            btnGuardar.requestFocus();
        } else if (Utilidades.esTeclaMultiplicar(evt, txtCodigoProducto.getText())) {
            BigDecimal cantidad = Utilidades.obtenerCantidadMultiplicar(txtCodigoProducto.getText());
            txtCantidad.setText(Utilidades.formatearCantidadVista(cantidad));
            txtCodigoProducto.setText("");
        }
    }//GEN-LAST:event_txtCodigoProductoKeyReleased

    private void lbProductoKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_lbProductoKeyReleased
        if (evt.getKeyCode() == KeyEvent.VK_ENTER) {
            txtCodigoProducto.requestFocus();
        }
    }//GEN-LAST:event_lbProductoKeyReleased

    private void txtPlacaKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtPlacaKeyReleased
        if (evt.getKeyCode() == KeyEvent.VK_ENTER) {
            Object[][] name = instancias.getSql().getUsuarioPlaca(txtPlaca.getText());

            if (name.length > 0) {
                txtNit.setText(name[0][0].toString());
                cargarCliente(name[0][0].toString());
                btnBuscTerceros.requestFocus();
            } else {
                ventanaPlacas1(txtPlaca.getText(), ID_CLIENTE_CARGADO);
            }
        }
    }//GEN-LAST:event_txtPlacaKeyReleased

    private void cmbTipoPlazoItemStateChanged(java.awt.event.ItemEvent evt) {//GEN-FIRST:event_cmbTipoPlazoItemStateChanged
        if (evt.getStateChange() == java.awt.event.ItemEvent.SELECTED) {
            calcularCuotasCredito();
        }
    }//GEN-LAST:event_cmbTipoPlazoItemStateChanged

    private void cmbTipoPlazoKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_cmbTipoPlazoKeyReleased
    }//GEN-LAST:event_cmbTipoPlazoKeyReleased

    private void txtCuotasKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtCuotasKeyReleased
        calcularCuotasCredito();
    }//GEN-LAST:event_txtCuotasKeyReleased

    private void txtCuotasKeyTyped(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtCuotasKeyTyped
        metodos.soloNum(evt);
    }//GEN-LAST:event_txtCuotasKeyTyped

    private void txtInteresKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtInteresKeyReleased
        if (txtInteres.getText().contains(".")) {
            txtInteres.setText(txtInteres.getText().replace(".", ","));
        }
        calcularCuotasCredito();
    }//GEN-LAST:event_txtInteresKeyReleased

    private void txtInteresKeyTyped(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtInteresKeyTyped
        metodos.soloNum(evt);
    }//GEN-LAST:event_txtInteresKeyTyped

    private void txtTotalInteresesKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtTotalInteresesKeyReleased
        // TODO add your handling code here:
    }//GEN-LAST:event_txtTotalInteresesKeyReleased

    private void txtValorCreditoKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtValorCreditoKeyReleased
        // TODO add your handling code here:
    }//GEN-LAST:event_txtValorCreditoKeyReleased

    private void dtFechaDesenvolsoOnCommit(datechooser.events.CommitEvent evt) {//GEN-FIRST:event_dtFechaDesenvolsoOnCommit
        calcularCuotasCredito();
    }//GEN-LAST:event_dtFechaDesenvolsoOnCommit

    private void txtCuotaInicialKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtCuotaInicialKeyReleased
        txtCuotaInicial.setText(big.setMonedaExacta(big.getMoneda(textoMoneda(txtCuotaInicial.getText()))));
        calcularCuotasCredito();
    }//GEN-LAST:event_txtCuotaInicialKeyReleased

    private void txtCuotaInicialKeyTyped(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtCuotaInicialKeyTyped
        metodos.soloNum(evt);
    }//GEN-LAST:event_txtCuotaInicialKeyTyped

    private void txtTotalCreditoKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtTotalCreditoKeyReleased
        // TODO add your handling code here:
    }//GEN-LAST:event_txtTotalCreditoKeyReleased

    private void txtValorVentaKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtValorVentaKeyReleased
        // TODO add your handling code here:
    }//GEN-LAST:event_txtValorVentaKeyReleased

    private void lbNoFacturaKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_lbNoFacturaKeyReleased

    }//GEN-LAST:event_lbNoFacturaKeyReleased

    private void lbNoFacturaKeyTyped(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_lbNoFacturaKeyTyped

    }//GEN-LAST:event_lbNoFacturaKeyTyped

    private void btnReImprimirActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnReImprimirActionPerformed
        if (!TipoDocumento.MESA.getValor().equals(tipoProceso)) {
            return;
        }

        boolean imprimirComanda = instancias.getConfiguraciones().isRestaurante()
                && ControladorAlertas.option("¿Quiere imprimir la comanda?");
        boolean imprimirPrefactura = ControladorAlertas.option("¿Quiere imprimir la pre-factura?");

        if (imprimirComanda) {
            reimprimirComandaMesa();
        }

        if (imprimirPrefactura) {
            reimprimirPrefacturaMesa();
        }
    }//GEN-LAST:event_btnReImprimirActionPerformed

    private void reimprimirComandaMesa() {
        VistaImpresionComanda comanda = new VistaImpresionComanda(null, true, txtObservaciones.getText(), vendedorSeleccionado());
        comanda.setInstancias(instancias, lbNoFactura.getText(), true, null);
        comanda.setLocationRelativeTo(null);
        comanda.setVisible(true);
    }

    private void reimprimirPrefacturaMesa() {
        BigDecimal porcentaje = porcentajePropinaPrefactura();
        BigDecimal propina = ControladorAlertas.option("¿Desea incluir propina?")
                ? big.getMoneda(txtSubTotal.getText()).multiply(porcentaje).divide(CIEN)
                : BigDecimal.ZERO;

        String numero = lbNoFactura.getText();
        String observaciones = txtObservaciones.getText();
        String informacionEmpresa = instancias.getInformacionEmpresa();
        String impresora = DatosMaestra.getImpresoraPrefactura();
        String porcentajeTexto = porcentaje.stripTrailingZeros().toPlainString();
        GeneradorReporteFactura generador = new GeneradorReporteFactura(instancias);

        new ServicioImpresionDocumentos().imprimir(TipoDocumentoImpresion.PREFACTURA,
                (copia, imprimirDirecto) -> generador.ver_PrefacturaVenta(TipoDocumento.MESA.getPrefijoGeneral() + "-" + numero, numero,
                        observaciones, numero, "", informacionEmpresa, propina, !imprimirDirecto, impresora, porcentajeTexto));
    }

    private BigDecimal porcentajePropinaPrefactura() {
        BigDecimal porcentaje = Utilidades.convertirBigDecimal(DatosMaestra.getPorcentajePropina());
        return porcentaje.signum() > 0 ? porcentaje : PORCENTAJE_PROPINA_SUGERIDA;
    }

    private void btnLimpiarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLimpiarActionPerformed
        switch (this.tipoProceso) {
            case "facturacion":
                if (tblProductos.getRowCount() > 0 && !DatosMaestra.isBorrarMesas() && !instancias.getUsuario().equals("ADMIN")) {
                    solicitarPermisoParaLimpiar();
                    return;
                }

                if (tblProductos.getRowCount() == 0 || ControladorAlertas.option("¿Desea limpiar la factura?")) {
                    limpiar(true);
                }
                break;
            case "mesa":
                if (tblProductos.getRowCount() > 0 && !DatosMaestra.isBorrarMesas() && !instancias.getUsuario().equals("ADMIN")) {
                    solicitarPermisoParaLimpiar();
                    return;
                }

                boolean esRestaurante = instancias.getConfiguraciones().isRestaurante();
                String mensaje = esRestaurante ? "¿Desea limpiar la mesa?" : "¿Desea limpiar la congelada?";
                if (tblProductos.getRowCount() == 0 || ControladorAlertas.option(mensaje)) {
                    limpiarMesa();
                }
                break;
            default:
                limpiar(true);
                break;
        }
    }//GEN-LAST:event_btnLimpiarActionPerformed

    private void btnGuardarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnGuardarActionPerformed
        instancias.setCancelarFactura(false);
        if (this.tipoProceso.equals(TipoDocumento.MESA.getValor()) && "DOMICILIO".equals(lbTitulo.getText())
                && !PermisosMesero.puedeRealizarDomicilios()) {
            ControladorAlertas.alertFail("No tiene permiso para realizar domicilios");
            return;
        }
        if (btnGuardar.getText().equals("FACTURAR") && this.tipoProceso.equals(TipoDocumento.MESA.getValor())) {
            if (!PermisosMesero.puedeFacturarMesas()) {
                ControladorAlertas.alertFail("Los meseros no tienen permitido facturar mesas");
                return;
            }
            convertirDocumentoAFactura("", this.tipoProceso);
            this.tipoProceso = TipoDocumento.MESA.getValor();
        } else {
            validacionInicialFactura();
        }
    }//GEN-LAST:event_btnGuardarActionPerformed

    private void btnGuardarKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_btnGuardarKeyReleased
        if (evt.getKeyCode() == KeyEvent.VK_ENTER) {
            btnGuardarActionPerformed(null);
        }
    }//GEN-LAST:event_btnGuardarKeyReleased

    private void btnModificarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnModificarActionPerformed
        instancias.setCancelarFactura(false);
        if (esMesaSinCambios()) {
            limpiarMesa();
            return;
        }

        String idBodega = Bodegas.predeterminada();
        if (instancias.getConfiguraciones().isRestaurante()) {
            agregarAdicionesATabla(idBodega);
        }

        for (int i = 0; i < tblProductos.getRowCount(); i++) {
            calcularTabla(i, true);
        }

        tblProductos.removeEditor();

        ResultadoValidacionInventario resultadoValidacion = saltarPasosFactura ? null : validarInventarioProductos(idBodega, lineasOriginales);

        ModeloContacto datosCliente = !ID_CLIENTE_CARGADO.equals("")
                ? instancias.getSql().getDatosTercero(ID_CLIENTE_CARGADO)
                : new ModeloContacto();

        if (!validacionesGeneralesDeFacturacion(datosCliente, resultadoValidacion, DatosMaestra.isFacturarSinInventario())) {
            borrarAdiciones();
            return;
        }

        if (!saltarPasosFactura && !ControladorAlertas.option("¿Desea continuar?")) {
            borrarAdiciones();
            return;
        }

        String prefijoGeneral = TipoDocumento.obtenerPrefijoGeneralPorValor(this.tipoProceso);
        boolean documentoConModificacion = this.tipoProceso.equals(TipoDocumento.COTIZACION.getValor())
                || this.tipoProceso.equals(TipoDocumento.PEDIDO.getValor())
                || this.tipoProceso.equals(TipoDocumento.ORDER_SERVICIO.getValor());
        if (documentoConModificacion && documentoCargado == null) {
            ControladorAlertas.alertFail("Cargue nuevamente el documento que desea modificar");
            return;
        }
        if (documentoCargado != null) {
            lbNoFactura.setText(documentoCargado.getFactura().substring(prefijoGeneral.length() + 1));
        }
        String factura = prefijoGeneral + "-" + lbNoFactura.getText();
        String por = cmbRtf.getSelectedIndex() == 0 ? "0" : cmbRtf.getSelectedItem().toString();
        String vendedor = vendedorSeleccionado();

        String tipoComprobante = obtenerTipoComprobante();
        String congelada = funcionalidadVentas.obtenerNumeroCongelada(instancias, this.tipoProceso, instancias);
        String turno = obtenerTurno();
        String fechaFactura = metodos.fechaConsulta(metodosGenerales.fechaHora());
        BigDecimal copago = BigDecimal.ZERO;
        try {
            copago = big.getMoneda(txtCopago.getText());
        } catch (Exception e) {
        }

        MovimientoDocumento movimiento = new MovimientoDocumento(
                tipoComprobante, factura, factura, prefijoGeneral, vendedor,
                congelada, turno, fechaFactura, copago, por);

        if (this.tipoProceso.equals(TipoDocumento.COTIZACION.getValor())) {
            if (!agregarMovimientoCotizacion(movimiento, true)) {
                return;
            }

            ControladorAlertas.alertSuccess("Cotización modificada con éxito");
            limpiar(true);

        } else if (this.tipoProceso.equals(TipoDocumento.PEDIDO.getValor())) {
            instancias.getSql().eliminarComanda(factura, "factura");

            if (!agregarMovimientoPedido(movimiento, true)) {
                return;
            }

            if (!reemplazarInventarioDocumento(TipoDocumento.PEDIDO, "del pedido")) {
                return;
            }

            if (!saltarPasosFactura) {
                ControladorAlertas.alertSuccess("Pedido modificado con éxito");
            }

            limpiar(true);

        } else if (this.tipoProceso.equals(TipoDocumento.ORDER_SERVICIO.getValor())) {
            if (!agregarMovimientoOrdenServicio(movimiento, true)) {
                return;
            }

            if (!reemplazarInventarioDocumento(TipoDocumento.ORDER_SERVICIO, "de la orden")) {
                return;
            }

            ControladorAlertas.alertSuccess("Orden modificada con éxito");
            limpiar(true);

        } else if (this.tipoProceso.equals(TipoDocumento.CUENTA_COBRO.getValor())) {
            if (!agregarMovimientoCuentaCobro(movimiento, true)) {
                return;
            }

            String fechaUltimoPago = txtUltimaFacturaFecha.getText().equals("") ? null : txtUltimaFacturaFecha.getText();
            if (!daoDocumentos.actualizarFacturacionCuentaCobro(factura, fechaUltimoPago, valorEntero(txtCantFacturados.getText()))) {
                ControladorAlertas.alertFail("Error al agregar la fecha de pago");
                return;
            }

            ControladorAlertas.alertSuccess("Plantilla modificada con éxito");
            limpiar(true);

        } else if (this.tipoProceso.equals(TipoDocumento.MESA.getValor())) {
            try {
                revertirInventarioOriginal();
            } catch (SQLException ex) {
                Logger.getLogger(VistaFactura.class.getName()).log(Level.SEVERE, null, ex);
                ControladorAlertas.alertFail("Error al revertir el inventario original de la mesa");
                return;
            }

            instancias.getSql().eliminarComanda(factura, "factura");

            if (!agregarMovimientoMesa(movimiento, true)) {
                return;
            }

            actualizarInventarioDocumento(TipoDocumento.MESA);

            if (!saltarPasosFactura) {
                if (instancias.getConfiguraciones().isRestaurante()) {

                    Boolean existeProductoNuevo = false;
                    List<Object> productosIniciales = new ArrayList<>();
                    for (int i = 0; i < tblProductos.getRowCount(); i++) {
                        Object valor = tblProductos.getValueAt(i, 30);
                        Object esProductoAgregado = tblProductos.getValueAt(i, 31);

                        if (!"Nuevo".equals(valor)) {
                            if ("PRODUCTO-AGREGADO".equals(esProductoAgregado)) {
                                productosIniciales.add("ADICION");
                            } else {
                                productosIniciales.add(valor);
                            }
                        } else {
                            existeProductoNuevo = true;
                        }
                    }

                    if (existeProductoNuevo) {
                        VistaImpresionComanda comanda = new VistaImpresionComanda(null, true, txtObservaciones.getText(), vendedorSeleccionado());
                        comanda.setInstancias(instancias, lbNoFactura.getText(), false, productosIniciales);
                        comanda.setLocationRelativeTo(null);
                        comanda.setVisible(true);
                    }

                    //ControladorAlertas.alertSuccess("Mesa modificada con éxito");
                } else {
                    ControladorAlertas.alertSuccess("Congelada modificada con éxito");
                }
            }

            if (instancias.getConfiguraciones().isRestaurante()) {
                instancias.getMenu().cambiarTitulo("MESAS");
                instancias.getSql().cambiarEstadoMesa(instancias.getTitulo(), "DISPONIBLE");
                instancias.getMesas().cargarRegistrosMesas();
                instancias.getMesas().cargarRegistros();
                instancias.getMesas().setSelected(true);
            } else {
                instancias.getMesas().setSelected(true);
            }

            if (!instancias.getMenu().getSeVeElMenu()) {
                instancias.getMenu().expandirMenu();
            }
        }

        saltarPasosFactura = false;
    }//GEN-LAST:event_btnModificarActionPerformed

    private void tblProductosMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tblProductosMouseClicked
        int fila = tblProductos.getSelectedRow();
        int columna = tblProductos.getSelectedColumn();

        if (fila < 0) {
            return;
        }

        if (columna == 5 || columna == 6) {
            if (instancias.getConfiguraciones().isFacturaElectronica()) {
                abrirModalDescuentosProducto(fila);
            }
            return;
        }

        boolean esCotizacion = this.tipoProceso.equals(TipoDocumento.COTIZACION.getValor());

        if (!esCotizacion && (columna == 1 || columna == 3)) {
            ModeloProducto nodo = daoProducto.obtenerDatosProducto(obtenerValorTabla(fila, 32), Bodegas.predeterminada());

            if (columna == 1 && TipoProducto.PRODUCTO_DISENADO.getValue().equalsIgnoreCase(nodo.getUsuario())) {
                abrirPreparacionProducto(fila);
                return;
            }

            if (columna == 3 && esProductoDetallado(nodo) && esFilaSerialOImei(fila)) {
                ControladorAlertas.alert("La cantidad de un producto con IMEI o serial siempre es 1");
                return;
            }
        }

        if (columna == 1 && !DatosMaestra.isModificarNombre()) {
            ControladorAlertas.alert("El nombre no se puede modificar");
        } else if (columna == 2 && !DatosMaestra.isModificarPrecio()) {
            ControladorAlertas.alert("El precio no se puede modificar");
        }
    }//GEN-LAST:event_tblProductosMouseClicked

    private void abrirPreparacionProducto(int fila) {
        instancias.getPreparacion().cargarDatos(obtenerValorTabla(fila, 32), obtenerValorTabla(fila, 21), mesaCongelada,
                String.valueOf(fila), this.tipoProceso);
        instancias.getPreparacion().mostrar();
    }

    private boolean esFilaSerialOImei(int fila) {
        if (obtenerValorTabla(fila, 29).isEmpty()) {
            return false;
        }
        ModeloProducto nodo = daoProducto.obtenerDatosProducto(obtenerValorTabla(fila, 32), Bodegas.predeterminada());
        return nodo.getTipoProducto() != null && DetalleTipoProducto.esSerialOImei(nodo.getTipoProducto());
    }

    public BigDecimal cantidadCargadaDetalle(String idDetalle) {
        BigDecimal total = BigDecimal.ZERO;
        for (int i = 0; i < tblProductos.getRowCount(); i++) {
            if (idDetalle.equals(obtenerValorTabla(i, 29))) {
                total = total.add(Utilidades.convertirBigDecimal(obtenerValorTabla(i, 3)));
            }
        }
        return total.subtract(cantidadReservadaDocumento(idDetalle)).max(BigDecimal.ZERO);
    }

    private BigDecimal cantidadReservadaDocumento(String idDetalle) {
        BigDecimal reservada = BigDecimal.ZERO;
        for (LineaProducto linea : lineasOriginales) {
            if (idDetalle.equals(linea.getIdProd())) {
                reservada = reservada.add(Utilidades.convertirBigDecimal(linea.getUnidades()));
            }
        }
        return reservada;
    }

    private BigDecimal disponibleDetalle(String idDetalle) {
        return daoDetalleProducto.cantidadDisponible(idDetalle).add(cantidadReservadaDocumento(idDetalle));
    }

    private boolean combinarDetalleExistente(String idDetalle, BigDecimal cantidad) {
        for (int i = 0; i < tblProductos.getRowCount(); i++) {
            if (!idDetalle.equals(obtenerValorTabla(i, 29))) {
                continue;
            }

            BigDecimal cantidadActual = Utilidades.convertirBigDecimal(obtenerValorTabla(i, 3));
            BigDecimal cantidadFinal = cantidadActual.add(cantidad);
            BigDecimal disponible = disponibleDetalle(idDetalle);
            if (cantidadFinal.compareTo(disponible) > 0) {
                ControladorAlertas.alert("No hay existencias suficientes de este detalle. Disponible: "
                        + Utilidades.formatearCantidadVista(disponible) + ", ya cargado: " + Utilidades.formatearCantidadVista(cantidadActual));
                return true;
            }

            validandoCantidadDetalle = true;
            try {
                tblProductos.setValueAt(Utilidades.formatearCantidadVista(cantidadFinal), i, 3);
            } finally {
                validandoCantidadDetalle = false;
            }
            calcularTabla(i, false);
            txtCodigoProducto.setText("");
            tblProductos.setColumnSelectionInterval(0, 0);
            tblProductos.setRowSelectionInterval(i, i);
            txtCodigoProducto.requestFocus();
            return true;
        }
        return false;
    }

    private void validarCantidadDetalleEditada(javax.swing.event.TableModelEvent evento) {
        if (validandoCantidadDetalle || evento.getType() != javax.swing.event.TableModelEvent.UPDATE || evento.getColumn() != 3
                || !tblProductos.isEditing() || tblProductos.getEditingColumn() != 3) {
            return;
        }

        int fila = evento.getFirstRow();
        String idDetalle = obtenerValorTabla(fila, 29);
        if (fila < 0 || idDetalle.isEmpty()) {
            return;
        }

        BigDecimal cantidad = Utilidades.convertirBigDecimal(obtenerValorTabla(fila, 3));
        String correccion = null;
        String mensaje = null;
        if (esFilaSerialOImei(fila)) {
            if (cantidad.compareTo(BigDecimal.ONE) != 0) {
                correccion = "1";
                mensaje = "La cantidad de un producto con IMEI o serial siempre es 1";
            }
        } else {
            BigDecimal disponible = disponibleDetalle(idDetalle);
            if (cantidad.compareTo(disponible) > 0) {
                correccion = Utilidades.formatearCantidadVista(disponible);
                mensaje = "No hay existencias suficientes de este detalle. Disponible: " + correccion;
            }
        }

        if (correccion == null) {
            return;
        }

        validandoCantidadDetalle = true;
        try {
            modeloPro.setValueAt(correccion, fila, 3);
        } finally {
            validandoCantidadDetalle = false;
        }
        final String aviso = mensaje;
        SwingUtilities.invokeLater(() -> ControladorAlertas.alert(aviso));
    }

    private boolean esProductoDetallado(ModeloProducto nodo) {
        return instancias.getConfiguraciones().isProductosDetallados()
                && nodo.getTipoProducto() != null
                && !DetalleTipoProducto.obtenerTipoProducto(nodo.getTipoProducto()).isEmpty();
    }

    private void tblProductosKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_tblProductosKeyReleased
        int filaSeleccionada = tblProductos.getSelectedRow();

        if (filaSeleccionada > -1) {

            if (evt.getKeyCode() == KeyEvent.VK_ENTER) {
                switch (tblProductos.getSelectedColumn()) {
                    case 1:
                        tblProductos.editCellAt(filaSeleccionada, 2);
                        tblProductos.setColumnSelectionInterval(2, 2);
                        tblProductos.transferFocus();
                        break;
                    case 2:
                        if (!esFilaSerialOImei(filaSeleccionada)) {
                            tblProductos.editCellAt(filaSeleccionada, 3);
                            tblProductos.setColumnSelectionInterval(3, 3);
                            tblProductos.transferFocus();
                        } else {
                            tblProductos.removeEditor();
                            tblProductos.clearSelection();
                            txtCodigoProducto.requestFocus();
                        }
                        break;
                    case 3:
                    case 5:
                    case 6:
                        tblProductos.removeEditor();
                        tblProductos.clearSelection();
                        txtCodigoProducto.requestFocus();
                        break;
                    default:
                        break;
                }

                int columnaSeleccionada = tblProductos.getSelectedColumn();
                if (columnaSeleccionada == Constantes.COLUMNA_COPAGO) {
                    actualizarCopago(filaSeleccionada);
                }

                validarPorcentajeDescuento(filaSeleccionada);
                avanzarEntreOrdenAvisoYEntrega(filaSeleccionada, columnaSeleccionada);
                calcularTabla(filaSeleccionada, true);
            } else if (esTeclaDeNavegacionTablaProductos(evt.getKeyCode())) {
                calcularTabla(ajustarFilaSegunNavegacion(filaSeleccionada, evt.getKeyCode()), true);
            } else if (evt.getKeyCode() == KeyEvent.VK_DELETE) {
                popBorrarActionPerformed(null);
            }
        }
    }//GEN-LAST:event_tblProductosKeyReleased

    private boolean esTeclaDeNavegacionTablaProductos(int keyCode) {
        return keyCode == KeyEvent.VK_TAB || keyCode == KeyEvent.VK_UP || keyCode == KeyEvent.VK_DOWN
                || keyCode == KeyEvent.VK_LEFT || keyCode == KeyEvent.VK_RIGHT;
    }

    private int ajustarFilaSegunNavegacion(int fila, int keyCode) {
        if (keyCode == KeyEvent.VK_DOWN) {
            fila--;
        } else if (keyCode == KeyEvent.VK_UP) {
            fila++;
        }

        if (fila < 0) {
            fila = 0;
        }

        if (fila == tblProductos.getRowCount()) {
            fila--;
        }

        return fila;
    }

    private void actualizarCopago(int fila) {
        tblProductos.editCellAt(fila, Constantes.COLUMNA_COPAGO);
        tblProductos.setColumnSelectionInterval(Constantes.COLUMNA_COPAGO, Constantes.COLUMNA_COPAGO);
        try {
            tblProductos.setValueAt(big.setMoneda(big.getMoneda(tblProductos.getValueAt(fila, Constantes.COLUMNA_COPAGO).toString())), fila, Constantes.COLUMNA_COPAGO);
        } catch (Exception e) {
            tblProductos.setValueAt(big.setMoneda(big.getBigDecimal("0")), fila, Constantes.COLUMNA_COPAGO);
        }
        tblProductos.transferFocus();
    }

    private void validarPorcentajeDescuento(int fila) {
        BigDecimal porcentajeDescuento = big.getBigDecimal(tblProductos.getValueAt(fila, Constantes.COLUMNA_DESCUENTO_PORCENTAJE).toString().replace(",", "."));
        boolean descuentoNegativo = porcentajeDescuento.compareTo(BigDecimal.ZERO) < 0;

        if (descuentoNegativo) {
            tblProductos.setValueAt(0, fila, Constantes.COLUMNA_DESCUENTO_PORCENTAJE);
        }
    }

    private void avanzarEntreOrdenAvisoYEntrega(int fila, int columnaSeleccionada) {
        if (columnaSeleccionada == Constantes.COLUMNA_ORDEN) {
            tblProductos.editCellAt(fila, Constantes.COLUMNA_AVISO);
            tblProductos.setColumnSelectionInterval(Constantes.COLUMNA_AVISO, Constantes.COLUMNA_AVISO);
            tblProductos.transferFocus();
        } else if (columnaSeleccionada == Constantes.COLUMNA_AVISO) {
            tblProductos.editCellAt(fila, Constantes.COLUMNA_FECHA_ENTREGA);
            tblProductos.setColumnSelectionInterval(Constantes.COLUMNA_FECHA_ENTREGA, Constantes.COLUMNA_FECHA_ENTREGA);
            tblProductos.transferFocus();
        } else if (columnaSeleccionada == Constantes.COLUMNA_FECHA_ENTREGA) {
            txtCodigoProducto.transferFocus();
        }
    }

    private void lbRazonSocialKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_lbRazonSocialKeyReleased
        // TODO add your handling code here:
    }//GEN-LAST:event_lbRazonSocialKeyReleased

    private void lbDireccion8MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_lbDireccion8MouseClicked

    }//GEN-LAST:event_lbDireccion8MouseClicked

    private void tblInventarioMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tblInventarioMouseClicked

    }//GEN-LAST:event_tblInventarioMouseClicked

    private void txtFechaFacturaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtFechaFacturaActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtFechaFacturaActionPerformed

    private void btnCambiarMesaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCambiarMesaActionPerformed
        String prefijoGeneral = TipoDocumento.obtenerPrefijoGeneralPorValor(this.tipoProceso);
        String factura = prefijoGeneral + "-" + lbNoFactura.getText();
        VistaCambiarMesa mesa = new VistaCambiarMesa(null, true, factura);
        mesa.setVisible(true);

        if (cambioMesa) {
            instancias.getMesas().cargarRegistrosMesas();
            instancias.getMesas().cargarRegistros();
            instancias.getMesas().setSelected(true);

            if (!instancias.getMenu().getSeVeElMenu()) {
                instancias.getMenu().expandirMenu();
            }
        }
    }//GEN-LAST:event_btnCambiarMesaActionPerformed

    private void lbTotalDescuentoMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_lbTotalDescuentoMouseClicked

    }//GEN-LAST:event_lbTotalDescuentoMouseClicked

    private void lbNitMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_lbNitMouseClicked

    }//GEN-LAST:event_lbNitMouseClicked

    private void rdPosItemStateChanged(java.awt.event.ItemEvent evt) {//GEN-FIRST:event_rdPosItemStateChanged

    }//GEN-LAST:event_rdPosItemStateChanged

    private void rdCartaItemStateChanged(java.awt.event.ItemEvent evt) {//GEN-FIRST:event_rdCartaItemStateChanged

    }//GEN-LAST:event_rdCartaItemStateChanged

    private void rdMediaCartaItemStateChanged(java.awt.event.ItemEvent evt) {//GEN-FIRST:event_rdMediaCartaItemStateChanged

    }//GEN-LAST:event_rdMediaCartaItemStateChanged

    private void btnBuscTercerosActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBuscTercerosActionPerformed
        ventanaTerceros("");
    }//GEN-LAST:event_btnBuscTercerosActionPerformed

    private void txtTurnoKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtTurnoKeyReleased
        // TODO add your handling code here:
    }//GEN-LAST:event_txtTurnoKeyReleased

    private void txtTurnoKeyTyped(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtTurnoKeyTyped
        // TODO add your handling code here:
    }//GEN-LAST:event_txtTurnoKeyTyped

    private void rdMediaCartaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_rdMediaCartaActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_rdMediaCartaActionPerformed

    private void btnBusProdActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBusProdActionPerformed
        try {
            int num = Integer.parseInt(DatosMaestra.getLimiteProductosPorFactura());
            if (!rdPos.isSelected()) {
                if (num > 0) {
                    if (tblProductos.getRowCount() >= num) {
                        if (!ControladorAlertas.option("Limite de productos, ¿Desea continuar?")) {
                            return;
                        }
                    }
                }
            }
        } catch (NumberFormatException e) {
        }

        ventanaProductos("");
    }//GEN-LAST:event_btnBusProdActionPerformed

    private void txtDiasPlazoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtDiasPlazoActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtDiasPlazoActionPerformed

    private void txtPorcentajeActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtPorcentajeActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtPorcentajeActionPerformed

    private void lbProducto1KeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_lbProducto1KeyReleased
        // TODO add your handling code here:
    }//GEN-LAST:event_lbProducto1KeyReleased

    private void txtCantidadActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtCantidadActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtCantidadActionPerformed

    private void txtCantidadFocusGained(java.awt.event.FocusEvent evt) {//GEN-FIRST:event_txtCantidadFocusGained
        // TODO add your handling code here:
    }//GEN-LAST:event_txtCantidadFocusGained

    private void txtCantidadKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtCantidadKeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtCantidadKeyPressed

    private void txtCantidadKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtCantidadKeyReleased
        // TODO add your handling code here:
    }//GEN-LAST:event_txtCantidadKeyReleased

    private void txtNombreMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_txtNombreMouseClicked

    }//GEN-LAST:event_txtNombreMouseClicked

    private void txtObservacionesKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtObservacionesKeyReleased
        int cantidad = txtObservaciones.getText().length();
        cantidad = 300 - cantidad;

        lbCar.setText(String.valueOf(cantidad));

        if (cantidad <= 0) {
            txtObservaciones.setText(txtObservaciones.getText().substring(0, 300));
            lbCar.setText("0");
        }
    }//GEN-LAST:event_txtObservacionesKeyReleased

    private void cmbVendedorMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_cmbVendedorMouseClicked

    }//GEN-LAST:event_cmbVendedorMouseClicked

    private void txtCupoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtCupoActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtCupoActionPerformed

    private void txtCupoKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtCupoKeyReleased
        // TODO add your handling code here:
    }//GEN-LAST:event_txtCupoKeyReleased

    private void txtCupoKeyTyped(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtCupoKeyTyped
        // TODO add your handling code here:
    }//GEN-LAST:event_txtCupoKeyTyped

    private void txtCarteraActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtCarteraActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtCarteraActionPerformed

    private void txtCarteraKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtCarteraKeyReleased
        // TODO add your handling code here:
    }//GEN-LAST:event_txtCarteraKeyReleased

    private void txtCarteraKeyTyped(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtCarteraKeyTyped
        // TODO add your handling code here:
    }//GEN-LAST:event_txtCarteraKeyTyped

    private void lbTotalDescuento1MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_lbTotalDescuento1MouseClicked
        // TODO add your handling code here:
    }//GEN-LAST:event_lbTotalDescuento1MouseClicked

    private void txtCantUnidadesMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_txtCantUnidadesMouseClicked
        // TODO add your handling code here:
    }//GEN-LAST:event_txtCantUnidadesMouseClicked

    private void lbTotalDescuento2MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_lbTotalDescuento2MouseClicked
        // TODO add your handling code here:
    }//GEN-LAST:event_lbTotalDescuento2MouseClicked

    private void txtCantProductosMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_txtCantProductosMouseClicked
        // TODO add your handling code here:
    }//GEN-LAST:event_txtCantProductosMouseClicked

    private void lbDiasPlazoMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_lbDiasPlazoMouseClicked

    }//GEN-LAST:event_lbDiasPlazoMouseClicked

    private void lbProductoMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_lbProductoMouseClicked

    }//GEN-LAST:event_lbProductoMouseClicked

    private void txtDescGeneralActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtDescGeneralActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtDescGeneralActionPerformed

    private void txtDescGeneralKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtDescGeneralKeyReleased
        if (txtDescGeneral.getText().equals("") || txtDescGeneral.getText().equals(this.simbolo) || txtDescGeneral.getText().equals(this.simbolo + " ")) {
            txtDescGeneral.setText("0");
        }

        if (evt.getKeyCode() == KeyEvent.VK_ENTER) {
            cargarTotales();
        } else {
            txtDescGeneral.setText(big.setMoneda(big.getMoneda(txtDescGeneral.getText())));
            cargarTotales();
        }
    }//GEN-LAST:event_txtDescGeneralKeyReleased

    private void txtDescGeneralKeyTyped(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtDescGeneralKeyTyped
        metodos.soloNum(evt);
    }//GEN-LAST:event_txtDescGeneralKeyTyped

    private void tblComprobantesMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tblComprobantesMouseClicked
        for (int i = 0; i < tblComprobantes.getRowCount(); i++) {
            tblComprobantes.setValueAt(false, i, 2);
        }

        if (tblComprobantes.getSelectedRow() == -1) {
            tblComprobantes.setValueAt(true, 0, 2);
            actualizarResolucion(0);
        } else {
            tblComprobantes.setValueAt(true, tblComprobantes.getSelectedRow(), 2);
            actualizarResolucion(tblComprobantes.getSelectedRow());
        }

        actualizarCamposNotaDebito();
    }//GEN-LAST:event_tblComprobantesMouseClicked

    private void tblComprobantesMouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tblComprobantesMouseEntered

    }//GEN-LAST:event_tblComprobantesMouseEntered

    private void tblComprobantesMouseExited(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tblComprobantesMouseExited
        for (int i = 0; i < tblComprobantes.getRowCount(); i++) {
            tblComprobantes.setValueAt(false, i, 2);
        }

        if (tblComprobantes.getSelectedRow() == -1) {
            tblComprobantes.setValueAt(true, 0, 2);

            actualizarResolucion(0);
        } else {
            tblComprobantes.setValueAt(true, tblComprobantes.getSelectedRow(), 2);

            actualizarResolucion(tblComprobantes.getSelectedRow());
        }

        actualizarCamposNotaDebito();
    }//GEN-LAST:event_tblComprobantesMouseExited

    private void dtDesdeOnCommit(datechooser.events.CommitEvent evt) {//GEN-FIRST:event_dtDesdeOnCommit
        try {
            txtVencimiento.setText(metodos.sumarFecha(txtFechaFactura.getText(), Integer.parseInt(txtDiasPlazo.getText())));
        } catch (NumberFormatException exep) {
            txtVencimiento.setText(metodos.sumarFecha(txtFechaFactura.getText(), 0));
        }
    }//GEN-LAST:event_dtDesdeOnCommit

    private void dtHastaOnCommit(datechooser.events.CommitEvent evt) {//GEN-FIRST:event_dtHastaOnCommit
        // TODO add your handling code here:
    }//GEN-LAST:event_dtHastaOnCommit

    private void txtCantFacturadosActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtCantFacturadosActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtCantFacturadosActionPerformed

    private void txtCantIncrementoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtCantIncrementoActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtCantIncrementoActionPerformed

    private void txtUltimaFacturaFechaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtUltimaFacturaFechaActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtUltimaFacturaFechaActionPerformed

    private void txtPorcentajeMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_txtPorcentajeMouseClicked
        if (instancias.getConfiguraciones().isFacturaElectronica() && tblProductos.getRowCount() > 0) {
            if (DatosMaestra.isDescuentoValor()) {
                ControladorAlertas.alert("Cuando el tipo de descuento es en pesos ($), esta opción general no está disponible. "
                        + "Debes asignar el descuento directamente al producto específico.");
                txtCodigoProducto.requestFocus();
                return;
            }

            txtCodigoProducto.requestFocus();
            String tipoOpcion = "Opcion-General";
            if (DESCUENTO_GENERAL_CARGADO) {
                tipoOpcion = tblProductos.getValueAt(0, 31).toString();
            }

            dlgTipoDescuento descuentoProd = new dlgTipoDescuento(null, null, null, null, tipoOpcion, BigDecimal.ZERO, this.tipoProceso);
            descuentoProd.setVisible(true);
        }
    }//GEN-LAST:event_txtPorcentajeMouseClicked

    private void cmbVendedorActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbVendedorActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_cmbVendedorActionPerformed

    public void inicializarPanelGruposEmbebido() {
        Object[][] grupos = instancias.getSql().getGruposVisualizarFactura();

        if (!instancias.getConfiguraciones().isRestaurante() || grupos.length == 0) {
            pnlGrupos.setVisible(false);
            return;
        }

        panelGruposEmbebido = new PanelGruposCompacto();
        panelGruposEmbebido.setListener(new PanelGruposCompacto.ListenerGrupo() {
            @Override
            public void grupoSeleccionado(String codigo, String nombre) {
                String tipoProcesoMovimiento = esFacturaCredito ? TipoDocumento.CREDITO.getValor() : tipoProceso;
                VistaGruposProductos dlg = new VistaGruposProductos(null, true, tipoProcesoMovimiento);
                dlg.seleccionarGrupo(codigo, nombre);
                dlg.setVisible(true);
            }
        });

        panelGruposEmbebido.setGrupos(grupos);

        int n = grupos != null ? grupos.length : 0;
        int alturaVisible = Math.min(n * PanelGruposCompacto.CARD_H + 10, 196);

        JScrollPane scroll = new JScrollPane(panelGruposEmbebido);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(PanelGruposCompacto.CARD_H);
        scroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.setPreferredSize(new java.awt.Dimension(200, alturaVisible));

        pnlGrupos.setLayout(new BorderLayout());
        pnlGrupos.removeAll();
        pnlGrupos.add(scroll, BorderLayout.CENTER);
        pnlGrupos.setVisible(true);
        pnlGrupos.revalidate();
        pnlGrupos.repaint();
    }

    private void btnPasarACongeladaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnPasarACongeladaActionPerformed
        String slotDisponible = funcionalidadVentas.buscarCongeladaDisponible(instancias);
        if (slotDisponible == null) {
            ControladorAlertas.alert("No existen congeladas disponibles");
            return;
        }

        instancias.setCancelarFactura(false);
        String tituloOriginal = instancias.getTitulo();

        this.tipoProceso = TipoDocumento.MESA.getValor();
        instancias.setTitulo(slotDisponible);
        pasandoACongelada = true;

        String resultado = validacionInicialFactura();
        pasandoACongelada = false;

        if (resultado != null && !resultado.isEmpty()) {
            String numeroCongelada = slotDisponible.replace("CONGELADA-", "");
            this.tipoProceso = TipoDocumento.FACTURACION.getValor();
            this.saltarPasosFactura = false;
            instancias.setTitulo(tituloOriginal);
            limpiar(true);
            ControladorAlertas.alert("Congelada #" + numeroCongelada + " guardada con éxito");
        }
    }//GEN-LAST:event_btnPasarACongeladaActionPerformed

    private void tblProductosMouseExited(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tblProductosMouseExited
        // Con el menú de clic derecho abierto el mouse sale de la tabla para ir a
        // "Eliminar": no se quita la selección o el menú no sabría qué fila borrar.
        if (!jPopupMenu1.isVisible()) {
            limpiarSeleccionProductosFueraDeTabla();
        }
    }//GEN-LAST:event_tblProductosMouseExited

    private void limpiarSeleccionProductosFueraDeTabla() {
        if (tblProductos.isEditing()) {
            return;
        }
        java.awt.Point mouse = tblProductos.getMousePosition();
        if (mouse == null) {
            tblProductos.clearSelection();
        }
    }

    private void instalarLimpiezaSeleccionAlCerrarMenu() {
        jPopupMenu1.addPopupMenuListener(new javax.swing.event.PopupMenuListener() {
            @Override
            public void popupMenuWillBecomeVisible(javax.swing.event.PopupMenuEvent e) {
            }

            @Override
            public void popupMenuWillBecomeInvisible(javax.swing.event.PopupMenuEvent e) {
                javax.swing.SwingUtilities.invokeLater(() -> limpiarSeleccionProductosFueraDeTabla());
            }

            @Override
            public void popupMenuCanceled(javax.swing.event.PopupMenuEvent e) {
            }
        });
    }

    public void actualizarResolucion(int fila) {
        if (tblComprobantes.getRowCount() == 0 || esNotaDebito()) {
            aplicarBloqueoImpresion(-1);
            return;
        }

        aplicarBloqueoImpresion(fila);

        String resolucion = "", numeracion = "";

        if (instancias.getRegimen().equals("")) {
            String resol = "", desde = "", hasta = "", fecha = "";

            try {
                resol = tblComprobantes.getValueAt(fila, 3).toString();
            } catch (Exception e) {
            }

            try {
                fecha = tblComprobantes.getValueAt(fila, 4).toString();
            } catch (Exception e) {
            }

            try {
                desde = tblComprobantes.getValueAt(fila, 5).toString();
            } catch (Exception e) {
            }

            try {
                hasta = tblComprobantes.getValueAt(fila, 6).toString();
            } catch (Exception e) {
            }

            if (!resol.equals("")) {
                resolucion = "RESOLUCIÓN DIAN " + resol + " " + fecha;
                numeracion = "NUMERACION DESDE " + desde + " HASTA " + hasta;
            }

            instancias.setInformacionResolucionEmpresa("\n" + resolucion + "\n" + numeracion);
        } else {
            instancias.setInformacionResolucionEmpresa("");
        }
        actualizarConsecutivo(fila);
        instancias.setResolucion(resolucion + "\n" + numeracion);

        //        if (null != instancias.getDiasAlertaResolucion()) {
        //            long aux = metodos.restarFecha(metodosGenerales.fecha(), metodos.sumarFecha(metodos.fecha(informacion[1].toString()),
        //                    Integer.parseInt(instancias.getDiasAlertaResolucion())));
        //            instancias.setDiasRestantesResolucion(aux + "");
        //        }
    }

    public void limpiarMesa() {
        limpiar(true);
        redireccionarRestauranteAlLimpiar();
    }

    private void cargarMovimiento() {
        if (this.tipoProceso.equals(TipoDocumento.COTIZACION.getValor())) {
            cargarMovimientoCotizacion();
        } else if (this.tipoProceso.equals(TipoDocumento.ORDER_SERVICIO.getValor())) {
            cargarMovimientoOrdenServicio();
        } else if (this.tipoProceso.equals(TipoDocumento.FACTURACION.getValor())) {
            cargarMovimientoFactura();
        } else if (this.tipoProceso.equals(TipoDocumento.PLAN_SEPARE.getValor())) {
            cargarMovimientoPlanSepare();
        } else if (this.tipoProceso.equals(TipoDocumento.PEDIDO.getValor())) {
            cargarMovimientoPedido();
        } else if (this.tipoProceso.equals(TipoDocumento.MESA.getValor())) {
            cargarMovimientoMesa();
        }

        tblProductos.removeEditor();
    }

    private void cargarMovimientoPedido() {
        String idPedido = "PEDIDO-" + txtCargar.getText();
        DocumentoMovimiento doc = daoFactura.cargarPedido(idPedido);
        if (doc.isEmpty()) {
            ControladorAlertas.alert("El pedido no existe");
            return;
        }

        limpiar(false);
        cargarLineasDocumento(doc.getLineas());
        mostrarResumenDocumento(doc.getCabecera(), false);
        this.lineasOriginales = doc.getLineas();
        recalcularInventarioTabla();

        prepararModificacion(TipoDocumento.PEDIDO, idPedido, "PEDIDO-", doc.getCabecera().getEstadoGeneral());
    }

    private boolean prepararModificacion(TipoDocumento tipo, String idDocumento, String prefijo, String estadoCabecera) {
        String numero = idDocumento.substring(prefijo.length());
        documentoCargado = daoDocumentos.obtenerPorFactura(tipo, idDocumento);
        lbNoFactura.setText(numero);
        txtCargar.setText(numero);
        txtCargar.setEnabled(false);
        btnGuardar.setVisible(false);
        btnReImprimir.setEnabled(true);

        String motivo = motivoNoModificable(estadoCabecera);
        if (motivo != null) {
            ControladorAlertas.alert(motivo);
            activarCampos(false);
            btnModificar.setEnabled(false);
            btnModificar.setVisible(false);
            return false;
        }

        activarCampos(true);
        btnModificar.setEnabled(true);
        btnModificar.setVisible(true);
        return true;
    }

    private String motivoNoModificable(String estadoCabecera) {
        String estado = estadoCabecera;
        if (documentoCargado != null) {
            if (documentoCargado.isAnulada()) {
                return "El documento está anulado y no se puede modificar.";
            }
            if (documentoCargado.getEstadoGeneral() != null) {
                estado = documentoCargado.getEstadoGeneral();
            }
        }
        if (estado == null || estado.trim().isEmpty() || EstadosTipoDocumento.PENDIENTE.getNombre().equalsIgnoreCase(estado.trim())) {
            return null;
        }
        if (EstadosTipoDocumento.ANULADA.getNombre().equalsIgnoreCase(estado.trim())) {
            return "El documento está anulado y no se puede modificar.";
        }
        if (EstadosTipoDocumento.FACTURADA.getNombre().equalsIgnoreCase(estado.trim()) || "REALIZADO".equalsIgnoreCase(estado.trim())) {
            return "El documento ya fue facturado y no se puede modificar.";
        }
        return "Solo se pueden modificar documentos pendientes (estado actual: " + estado + ").";
    }

    private void conservarFechaOriginal(ModeloDocumento documento, boolean reemplazar) {
        if (!reemplazar || documentoCargado == null || !documento.getFactura().equals(documentoCargado.getFactura())) {
            return;
        }
        if (documentoCargado.getFechaFactura() != null) {
            documento.setFechaFactura(documentoCargado.getFechaFactura());
        }
        if (documentoCargado.getHoraFactura() != null) {
            documento.setHoraFactura(documentoCargado.getHoraFactura());
        }
    }

    private void cargarMovimientoCotizacion() {
        String idCotizacion = "COTI-" + txtCargar.getText();
        DocumentoMovimiento doc = daoFactura.cargarCotizacion(idCotizacion);
        if (doc.isEmpty()) {
            ControladorAlertas.alert("La cotización no existe");
            return;
        }

        limpiar(true);
        cargarLineasCotizacion(doc.getLineas());
        mostrarResumenDocumento(doc.getCabecera(), true);

        prepararModificacion(TipoDocumento.COTIZACION, idCotizacion, "COTI-", doc.getCabecera().getEstadoGeneral());
    }

    private void cargarMovimientoOrdenServicio() {
        String orden = "OSERV-" + txtCargar.getText();
        DocumentoMovimiento doc = daoFactura.cargarOrdenServicio(orden);

        if (doc.isEmpty()) {
            ControladorAlertas.alert("La orden de servicio no existe");
            return;
        }

        limpiar(false);
        cargarLineasDocumento(doc.getLineas());
        mostrarResumenDocumento(doc.getCabecera(), false);
        this.lineasOriginales = doc.getLineas();
        recalcularInventarioTabla();

        cargarPlacaOrden(doc.getCabecera().getPlacaReal());

        txtNombre.requestFocus();

        String placaReal = doc.getCabecera().getPlacaReal();
        if (placaReal != null) {
            txtPlaca1.setText(placaReal);
        }

        prepararModificacion(TipoDocumento.ORDER_SERVICIO, orden, "OSERV-", doc.getCabecera().getEstadoGeneral());
    }

    private void cargarMovimientoFactura() {
        String facturaCargada = "FACT-" + txtCargar.getText();
        limpiar(false);

        DocumentoMovimiento doc = daoFactura.cargarMovimientoPrefactura(facturaCargada);
        if (doc.isEmpty()) {
            ControladorAlertas.alertFail("La factura no existe");
            return;
        }

        cargarLineasDocumento(doc.getLineas());
        mostrarResumenDocumento(doc.getCabecera(), false);

        try {
            ndCxc nodoCxc = daoFactura.getDatosCxc(facturaCargada);
            txtDiasPlazo.setText(Integer.toString(nodoCxc.getPlazo()));
        } catch (Exception e) {
            txtDiasPlazo.setText("0");
        }

        calcularDiasPlazo(null);
    }

    private void cargarMovimientoPlanSepare() {
        String idSepare = "SEPARE-" + txtCargar.getText();
        DocumentoMovimiento doc = daoFactura.cargarPlanSepare(idSepare);

        if (doc.isEmpty()) {
            ControladorAlertas.alertFail("El plan separe no existe");
            return;
        }

        limpiar(false);
        cargarLineasDocumento(doc.getLineas());
        mostrarResumenDocumento(doc.getCabecera(), false);

        lbNoFactura.setText(txtCargar.getText());
        btnReImprimir.setEnabled(true);
        btnGuardar.setEnabled(false);
    }

    private void configurarContextoCongelada(String tipo, String titulo) {
        tapControl.setSelectedIndex(0);
        btnReImprimir.setVisible(false);
        btnCambiarMesa.setVisible(false);
        switch (tipo) {
            case "MESA":
                lbNumeroDocumento.setText("MESA No.");
                txtDiasPlazo.setEnabled(true);
                lbTitulo.setText(titulo);
                instancias.setTitulo(titulo);
                break;
            case "CONG":
                lbNumeroDocumento.setText("CONGELADA No.");
                txtDiasPlazo.setEnabled(true);
                lbTitulo.setText(titulo);
                instancias.setTitulo(titulo);
                break;
            default:
                lbNumeroDocumento.setText("DOMICILIO No.");
                txtDiasPlazo.setText("1");
                txtDiasPlazo.setEnabled(false);
                lbTitulo.setText("DOMICILIO");
                instancias.setTitulo("DOMICILIO");
                break;
        }
        if (DatosMaestra.getSufijoReporteImpresion().equals("Pos")) {
            rdPos.setSelected(true);
        }
        aplicarBloqueoImpresion(filaResolucionSeleccionada());
        llenarComboVendedor(esDomicilio() ? domiciliariosDisponibles : vendedoresDisponibles);
        actualizarBotonesMesa();
        mesaCongelada = true;
        instancias.getSql().cambiarEstadoMesa(instancias.getTitulo(), "OCUPADO");
    }

    public void abrirNuevaCongelada(String tipo, String titulo) {
        configurarContextoCongelada(tipo, titulo);
        limpiar(true);

        instancias.setTitulo(titulo);
        lbNoFactura.setText((String) instancias.getSql().getNumConsecutivo("CONGELADA")[0]);
        btnGuardar.setEnabled(true);
        btnGuardar.setVisible(true);
        btnReImprimir.setVisible(false);
        btnModificar.setVisible(false);
        btnGuardar.setText("GUARDAR");
    }

    private void cargarMovimientoMesa() {
        String idMesa = "CONGELADA-" + txtCargar.getText();
        DocumentoMovimiento doc = daoFactura.cargarMesa(idMesa);
        if (doc.isEmpty()) {
            ControladorAlertas.alertFail("La mesa no existe");
            return;
        }
        limpiar(false);
        cargarLineasDocumento(doc.getLineas());
        mostrarResumenDocumento(doc.getCabecera(), false);
        lbNoFactura.setText(txtCargar.getText());
        btnReImprimir.setEnabled(true);
        btnGuardar.setEnabled(false);
    }

    public void cargarMovimientoMesa(String nombreMesa) {
        String tipo = instancias.getConfiguraciones().isRestaurante() ? "MESA" : "CONG";
        configurarContextoCongelada(tipo, nombreMesa);
        ModeloDocumento congelada = daoDocumentos.obtenerMesa(nombreMesa);
        if (congelada == null) {
            ControladorAlertas.alertFail("La mesa no existe");
            return;
        }
        if (!congelada.getTurno().isEmpty()) {
            txtTurno.setText(congelada.getTurno());
        }
        ejecutarCargaMesa(congelada.getFactura(), nombreMesa);
    }

    private void ejecutarCargaMesa(String idCongelada, String titulo) {
        DocumentoMovimiento doc = daoFactura.cargarMesa(idCongelada);
        if (doc.isEmpty()) {
            ControladorAlertas.alertFail("La mesa no existe");
            return;
        }

        limpiar(false);
        cargarLineasDocumento(doc.getLineas());
        mostrarResumenDocumento(doc.getCabecera(), false);

        this.lineasOriginales = doc.getLineas();
        recalcularInventarioTabla();
        for (int j = 0; j < tblProductos.getRowCount(); j++) {
            tblProductos.setValueAt("PLATO-" + j, j, 30);
        }

        borrarAdiciones();
        lbNoFactura.setText(idCongelada.replace("CONGELADA-", ""));
        if (titulo != null && titulo.contains("Mesa.")) {
            btnCambiarMesa.setVisible(true);
        }

        btnGuardar.setText("FACTURAR");
        btnGuardar.setEnabled(true);
        btnGuardar.setVisible(true);
        btnModificar.setVisible(true);
        btnModificar.setEnabled(true);
        btnReImprimir.setEnabled(true);
        btnReImprimir.setVisible(true);
        btnLimpiar.setVisible(false);
        btnGuardar.setVisible(PermisosMesero.puedeFacturarMesas());
        registrarFotoInicialMesa();
    }

    private void cargarLineasCotizacion(List<LineaProducto> lineas) {
        boolean seleccionarDetalle = instancias.getConfiguraciones().isProductosDetallados()
                && !TipoDocumento.COTIZACION.getValor().equals(this.tipoProceso);
        List<String> diferencias = new ArrayList<>();

        for (LineaProducto linea : lineas) {
            BigDecimal cantidadCotizada = Utilidades.convertirBigDecimal(linea.getCantidad());
            boolean detallado = seleccionarDetalle && esProductoDetallado(daoProducto.buscarPorCodigo(linea.getCodigo()));
            if (detallado) {
                ControladorAlertas.alert("Seleccione el detalle de '" + linea.getDescripcion() + "'. Cantidad cotizada: "
                        + Utilidades.formatearCantidadVista(cantidadCotizada));
            }

            int filaInicial = tblProductos.getRowCount();
            cargarProducto(linea.getCodigo(), cantidadCotizada, linea.getPlu(), "", "", "", false, "", "", "", "", "");

            BigDecimal cantidadCargada = BigDecimal.ZERO;
            for (int fila = filaInicial; fila < tblProductos.getRowCount(); fila++) {
                aplicarDatosCotizacion(fila, linea);
                cantidadCargada = cantidadCargada.add(Utilidades.convertirBigDecimal(obtenerValorTabla(fila, 3)));
            }

            if (detallado && cantidadCargada.compareTo(cantidadCotizada) != 0) {
                diferencias.add(linea.getDescripcion() + ": cotizadas " + Utilidades.formatearCantidadVista(cantidadCotizada)
                        + ", cargadas " + Utilidades.formatearCantidadVista(cantidadCargada));
            }
        }

        if (!diferencias.isEmpty()) {
            ControladorAlertas.alert("Las cantidades de estos productos detallados no coinciden con la cotización: "
                    + String.join("; ", diferencias));
        }
    }

    private void aplicarDatosCotizacion(int fila, LineaProducto linea) {
        tblProductos.setValueAt(linea.getRango(), fila, 31);
        tblProductos.setValueAt(linea.getDescripcion(), fila, 1);
        tblProductos.setValueAt(big.setMonedaExacta(big.getBigDecimal(linea.getPrecio())), fila, 2);
        tblProductos.setValueAt(big.getBigDecimal(linea.getPorcDescuento()), fila, 5);
        tblProductos.setColumnSelectionInterval(0, 0);
        tblProductos.setRowSelectionInterval(fila, fila);
        tblProductosKeyReleased(new KeyEvent(this, WIDTH, WIDTH, WIDTH, KeyEvent.VK_ENTER));
    }

    public boolean seleccionarDetallesPendientes() {
        if (!instancias.getConfiguraciones().isProductosDetallados()) {
            return true;
        }

        java.util.Map<String, Object[]> pendientesAgrupados = new java.util.LinkedHashMap<>();
        for (int i = tblProductos.getRowCount() - 1; i >= 0; i--) {
            if (!obtenerValorTabla(i, 29).isEmpty()) {
                continue;
            }
            ModeloProducto producto = daoProducto.obtenerDatosProducto(obtenerValorTabla(i, 32), Bodegas.predeterminada());
            if (!esProductoDetallado(producto)) {
                continue;
            }
            String clave = String.join("|", obtenerValorTabla(i, 32), obtenerValorTabla(i, 1),
                    Utilidades.convertirBigDecimal(obtenerValorTabla(i, 2)).stripTrailingZeros().toPlainString(),
                    Utilidades.convertirBigDecimal(obtenerValorTabla(i, 5)).stripTrailingZeros().toPlainString(),
                    obtenerValorTabla(i, 21), obtenerValorTabla(i, 31));
            BigDecimal cantidad = Utilidades.convertirBigDecimal(obtenerValorTabla(i, 3));
            Object[] existente = pendientesAgrupados.get(clave);
            if (existente == null) {
                pendientesAgrupados.put(clave, new Object[]{producto, obtenerValorTabla(i, 1), obtenerValorTabla(i, 2), cantidad,
                    obtenerValorTabla(i, 5), obtenerValorTabla(i, 21), obtenerValorTabla(i, 31)});
            } else {
                existente[3] = ((BigDecimal) existente[3]).add(cantidad);
            }
            modeloPro.removeRow(i);
        }
        List<Object[]> pendientes = new ArrayList<>(pendientesAgrupados.values());
        java.util.Collections.reverse(pendientes);

        List<String> sinDetalle = new ArrayList<>();
        List<String> diferencias = new ArrayList<>();
        for (Object[] pendiente : pendientes) {
            ModeloProducto producto = (ModeloProducto) pendiente[0];
            String descripcion = (String) pendiente[1];
            BigDecimal cantidadCotizada = (BigDecimal) pendiente[3];

            ControladorAlertas.alert("Seleccione el detalle de '" + descripcion + "'. Cantidad cotizada: "
                    + Utilidades.formatearCantidadVista(cantidadCotizada));

            int filaInicial = tblProductos.getRowCount();
            BigDecimal cantidadAntes = cantidadEnFactura(producto.getIdSistema());
            VistaMovimientoDetalleProducto seleccion = new VistaMovimientoDetalleProducto(null, true, producto, null, "Salida",
                    this.tipoProceso, BigDecimal.ZERO);
            seleccion.setLocationRelativeTo(null);
            seleccion.setVisible(true);

            for (int fila = filaInicial; fila < tblProductos.getRowCount(); fila++) {
                tblProductos.setValueAt(descripcion, fila, 1);
                tblProductos.setValueAt(pendiente[2], fila, 2);
                tblProductos.setValueAt(pendiente[4], fila, 5);
                tblProductos.setValueAt(pendiente[5], fila, 21);
                tblProductos.setValueAt(pendiente[6], fila, 31);
                calcularTabla(fila, false);
            }
            BigDecimal cantidadCargada = cantidadEnFactura(producto.getIdSistema()).subtract(cantidadAntes);

            if (cantidadCargada.signum() == 0) {
                sinDetalle.add(descripcion);
            } else if (cantidadCargada.compareTo(cantidadCotizada) != 0) {
                diferencias.add(descripcion + ": cotizadas " + Utilidades.formatearCantidadVista(cantidadCotizada)
                        + ", seleccionadas " + Utilidades.formatearCantidadVista(cantidadCargada));
            }
        }

        if (!sinDetalle.isEmpty()) {
            ControladorAlertas.alertFail("No se facturó: no se seleccionó el detalle de " + String.join(", ", sinDetalle));
            return false;
        }

        if (!diferencias.isEmpty()) {
            return ControladorAlertas.option("Las cantidades no coinciden con la cotización (" + String.join("; ", diferencias)
                    + "). ¿Desea facturar con las cantidades seleccionadas?");
        }

        return true;
    }

    private BigDecimal cantidadEnFactura(String idSistema) {
        BigDecimal total = BigDecimal.ZERO;
        for (int i = 0; i < tblProductos.getRowCount(); i++) {
            if (idSistema.equals(obtenerValorTabla(i, 32))) {
                total = total.add(Utilidades.convertirBigDecimal(obtenerValorTabla(i, 3)));
            }
        }
        return total;
    }

    public void combinarLineasIguales() {
        for (int i = 0; i < tblProductos.getRowCount(); i++) {
            String clave = claveCombinacion(i);
            BigDecimal cantidad = Utilidades.convertirBigDecimal(obtenerValorTabla(i, Constantes.COLUMNA_CANTIDAD));
            boolean combino = false;

            for (int j = tblProductos.getRowCount() - 1; j > i; j--) {
                if (!clave.equals(claveCombinacion(j))) {
                    continue;
                }
                cantidad = cantidad.add(Utilidades.convertirBigDecimal(obtenerValorTabla(j, Constantes.COLUMNA_CANTIDAD)));
                modeloPro.removeRow(j);
                combino = true;
            }

            if (combino) {
                validandoCantidadDetalle = true;
                try {
                    tblProductos.setValueAt(Utilidades.formatearCantidadVista(cantidad), i, Constantes.COLUMNA_CANTIDAD);
                } finally {
                    validandoCantidadDetalle = false;
                }
                calcularTabla(i, false);
            }
        }
    }

    private String claveCombinacion(int fila) {
        return String.join("|",
                obtenerValorTabla(fila, Constantes.COLUMNA_ID_SISTEMA),
                obtenerValorTabla(fila, 12),
                obtenerValorTabla(fila, Constantes.COLUMNA_DESCRIPCION_PRODUCTO),
                obtenerValorTabla(fila, 29),
                obtenerValorTabla(fila, 27),
                Utilidades.convertirBigDecimal(obtenerValorTabla(fila, Constantes.COLUMNA_VALOR_PRODUCTO)).stripTrailingZeros().toPlainString(),
                Utilidades.convertirBigDecimal(obtenerValorTabla(fila, Constantes.COLUMNA_DESCUENTO_PORCENTAJE)).stripTrailingZeros().toPlainString(),
                obtenerValorTabla(fila, Constantes.COLUMNA_PORCENTAJE_IVA),
                obtenerValorTabla(fila, Constantes.COLUMNA_PORCENTAJE_IMPOCONSUMO),
                obtenerValorTabla(fila, 21));
    }

    private boolean validarDetallesSeleccionados() {
        if (!instancias.getConfiguraciones().isProductosDetallados()
                || TipoDocumento.COTIZACION.getValor().equals(this.tipoProceso)
                || TipoDocumento.NOTA_CREDITO.getValor().equals(this.tipoProceso)) {
            return true;
        }

        List<String> sinDetalle = new ArrayList<>();
        for (int i = 0; i < tblProductos.getRowCount(); i++) {
            if (!obtenerValorTabla(i, 29).isEmpty()) {
                continue;
            }
            ModeloProducto producto = daoProducto.obtenerDatosProducto(obtenerValorTabla(i, 32), Bodegas.predeterminada());
            String descripcion = obtenerValorTabla(i, 1);
            if (esProductoDetallado(producto) && !sinDetalle.contains(descripcion)) {
                sinDetalle.add(descripcion);
            }
        }

        if (sinDetalle.isEmpty()) {
            return true;
        }

        ControladorAlertas.alertFail("Debe seleccionar el detalle (talla, color, serial o lote) de: " + String.join(", ", sinDetalle)
                + ". Elimine la línea y cárguela de nuevo para elegir el detalle");
        return false;
    }

    private void cargarLineasDocumento(List<LineaProducto> lineas) {
        for (int i = 0; i < lineas.size(); i++) {
            LineaProducto linea = lineas.get(i);
            String detalleLinea = linea.getDetalle() != null ? linea.getDetalle() : "";
            String idProductoDetallado = linea.getIdProd() != null ? linea.getIdProd() : "";

            cargarProducto(linea.getCodigo(), Utilidades.convertirBigDecimal(linea.getCantidad()), linea.getPlu(),
                    detalleLinea, "", idProductoDetallado, false, "", "", "", "", "");

            String rango = linea.getRango();
            System.out.println("que tipo tiene: " + rango);
            if (rango != null && !rango.isEmpty()) {
                tblProductos.setValueAt(rango, i, 31);
            }
            tblProductos.setValueAt(linea.getDescripcion(), i, 1);
            tblProductos.setValueAt(big.setMoneda(big.getBigDecimal(linea.getPrecio())), i, 2);
            tblProductos.setValueAt(linea.getPorcDescuento().replace(",", "."), i, 5);
            tblProductos.setValueAt(linea.getDescuento().replace(".", ","), i, 6);
            tblProductos.setValueAt(linea.getPreparacion(), i, 21);
            calcularTabla(i, false);
        }
    }

    private void mostrarResumenDocumento(CabeceraDocumento cabecera, boolean monedaExacta) {
        if (cabecera.getClienteId() != null) {
            txtNit.setText(cabecera.getClienteId());
            cargarCliente(cabecera.getClienteId());
        }
        if (cabecera.getVendedor() != null) {
            cmbVendedor.setSelectedItem(cabecera.getVendedor());
        }
        txtSubTotal.setText(formatearMonto(cabecera.getSubtotal(), monedaExacta));
        txtTotalDescuentos.setText(formatearMonto(cabecera.getTotalDescuentos(), monedaExacta));
        txtTotalIva.setText(formatearMonto(cabecera.getTotalIva(), monedaExacta));
        txtTotal.setText("Total: " + big.setMoneda(big.getBigDecimal(cabecera.getTotal())));
        if (cabecera.getObservacion() != null) {
            txtObservaciones.setText(cabecera.getObservacion());
        }
    }

    private String formatearMonto(String valor, boolean monedaExacta) {
        BigDecimal monto = big.getBigDecimal(valor);
        return monedaExacta ? big.setMonedaExacta(monto) : big.setMoneda(monto);
    }

    private void cargarPlacaOrden(String placa) {
        txtPlaca.setText(placa == null ? "" : placa);
        txtPlaca.setEnabled(false);
        btnModificar.setEnabled(true);
        btnReImprimir.setEnabled(true);
        if (!TipoDocumento.FACTURACION.getValor().equals(this.tipoProceso)) {
            btnGuardar.setVisible(false);
        }
    }

    private void activarCampos(boolean x) {
        txtNit.setEditable(x);
        txtCodigoProducto.setEditable(x);
        btnBuscTerceros.setEnabled(x);
        btnBusProd.setEnabled(x);
    }

    public void calcularCuotasCredito() {
        if (!esFacturaCredito) {
            return;
        }

        DefaultTableModel modeloCuotas = (DefaultTableModel) tblCuotas.getModel();
        modeloCuotas.setRowCount(0);

        BigDecimal valorVenta = big.getMoneda(textoMoneda(txtValorVenta.getText()));
        BigDecimal cuotaInicial = big.getMoneda(textoMoneda(txtCuotaInicial.getText()));
        BigDecimal financiado = valorVenta.subtract(cuotaInicial).max(BigDecimal.ZERO).setScale(0, RoundingMode.HALF_UP);
        txtValorCredito.setText(big.setMonedaExacta(financiado));

        int numeroCuotas = enteroCampo(txtCuotas.getText());
        String tipoPlazo = cmbTipoPlazo.getSelectedItem() != null ? cmbTipoPlazo.getSelectedItem().toString().trim() : "";

        if (financiado.signum() <= 0 || numeroCuotas <= 0 || tipoPlazo.isEmpty()) {
            txtTotalIntereses.setText(big.setMonedaExacta(BigDecimal.ZERO));
            txtTotalCredito.setText(big.setMonedaExacta(financiado));
            txtTotal.setText("Total: " + big.setMonedaExacta(financiado));
            txtDiasPlazo.setText("0");
            return;
        }

        BigDecimal tasa = big.getMoneda(textoPorcentaje(txtInteres.getText())).divide(CIEN, 10, RoundingMode.HALF_UP);
        BigDecimal valorCuota = redondearCuota(calcularValorCuota(financiado, tasa, numeroCuotas));
        String fechaPrimerPago = metodos.fecha(metodos.desdeDate(dtFechaDesenvolso.getCurrent()));

        BigDecimal saldoCapital = financiado;
        BigDecimal totalIntereses = BigDecimal.ZERO;
        List<BigDecimal[]> cuotas = new ArrayList<>();
        for (int i = 1; i <= numeroCuotas; i++) {
            BigDecimal interes = saldoCapital.multiply(tasa).setScale(0, RoundingMode.HALF_UP);
            BigDecimal capital = i == numeroCuotas ? saldoCapital : valorCuota.subtract(interes).min(saldoCapital);
            saldoCapital = saldoCapital.subtract(capital);
            totalIntereses = totalIntereses.add(interes);
            cuotas.add(new BigDecimal[]{capital, interes, capital.add(interes), saldoCapital});
        }

        BigDecimal totalPagar = financiado.add(totalIntereses);
        BigDecimal pendiente = totalPagar;
        String ultimaFecha = fechaPrimerPago;
        for (int i = 0; i < cuotas.size(); i++) {
            BigDecimal[] cuota = cuotas.get(i);
            pendiente = pendiente.subtract(cuota[2]);
            ultimaFecha = fechaCuota(fechaPrimerPago, tipoPlazo, i);
            modeloCuotas.addRow(new Object[]{i + 1, ultimaFecha, big.setMonedaExacta(cuota[0]), big.setMonedaExacta(cuota[1]),
                big.setMonedaExacta(cuota[2]), big.setMonedaExacta(cuota[3]), big.setMonedaExacta(pendiente)});
        }

        long dias = Math.max(0, metodos.restarFecha(metodosGenerales.fecha(), ultimaFecha));
        txtDiasPlazo.setText(String.valueOf(dias));
        txtVencimiento.setText(metodos.sumarFecha(txtFechaFactura.getText(), (int) dias));

        txtTotalIntereses.setText(big.setMonedaExacta(totalIntereses));
        txtTotalCredito.setText(big.setMonedaExacta(totalPagar));
        txtTotal.setText("Total: " + big.setMonedaExacta(totalPagar));
    }

    private BigDecimal calcularValorCuota(BigDecimal financiado, BigDecimal tasa, int numeroCuotas) {
        if (tasa.signum() == 0) {
            return financiado.divide(BigDecimal.valueOf(numeroCuotas), 0, RoundingMode.HALF_UP);
        }
        BigDecimal factor = BigDecimal.ONE.add(tasa).pow(numeroCuotas);
        return financiado.multiply(tasa).multiply(factor)
                .divide(factor.subtract(BigDecimal.ONE), 0, RoundingMode.HALF_UP);
    }

    private BigDecimal redondearCuota(BigDecimal valor) {
        return valor.divide(MULTIPLO_CUOTA, 0, RoundingMode.CEILING).multiply(MULTIPLO_CUOTA);
    }

    private String fechaCuota(String fechaPrimerPago, String tipoPlazo, int indice) {
        switch (tipoPlazo) {
            case "Mensual":
                return metodos.sumarMeses(fechaPrimerPago, indice);
            case "Quincenal":
                return metodos.sumarFecha(fechaPrimerPago, indice * 15);
            case "Semanal":
                return metodos.sumarFecha(fechaPrimerPago, indice * 7);
            default:
                return metodos.sumarFecha(fechaPrimerPago, indice);
        }
    }

    private int enteroCampo(String texto) {
        try {
            return Integer.parseInt(texto.trim());
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private String textoMoneda(String texto) {
        String valor = texto == null ? "" : texto.trim();
        return valor.isEmpty() || valor.equals(this.simbolo) ? "0" : valor;
    }

    private String textoPorcentaje(String texto) {
        String valor = texto == null ? "" : texto.trim();
        return valor.isEmpty() ? "0" : valor;
    }


    public Object[] getOcultarIvaPanama() {
        return new Object[]{tblProductos, chkReteIva, txtRiva, cmbRtf, txtRtf, txtTotalImpoconsumo,
            lbImpoconsumo};
    }

    public Object[] getOcultarIva() {
        return new Object[]{tblProductos, chkReteIva, txtRiva, txtIva, txtTotalIva, cmbRtf, txtRtf, txtTotalImpoconsumo,
            lbImpoconsumo};
    }

    public void eliminarFila() {
        int fila = filaProductoPorBorrar >= 0 ? filaProductoPorBorrar : tblProductos.getSelectedRow();
        if (fila < 0 || fila >= tblProductos.getRowCount()) {
            ControladorAlertas.alert("Seleccione un producto");
            return;
        }

        if (tblProductos.getValueAt(fila, 16).equals("REALIZADO")) {
            ControladorAlertas.alert("No puede Borrar este producto");
            return;
        }

        DefaultTableModel modelo = (DefaultTableModel) tblProductos.getModel();
        modelo.removeRow(fila);

        tblProductos.removeEditor();
        btnPasarACongelada.setVisible(esValidoParaPasarACongeladas());
        cargarTotales();
    }

    private boolean esValidoParaPasarACongeladas() {
        return !instancias.getConfiguraciones().isRestaurante() && modeloPro.getRowCount() > 0 && this.tipoProceso.equals(TipoDocumento.FACTURACION.getValor());
    }

    private boolean esDocumentoFacturable() {
        return this.tipoProceso.equals(TipoDocumento.FACTURACION.getValor())
                || (this.tipoProceso.equals(TipoDocumento.MESA.getValor()) && lbTitulo.getText().equals("DOMICILIO"));
    }

    private TipoDocumento obtenerTipoDocumentoGuardado() {
        return esDocumentoFacturable() ? TipoDocumento.FACTURACION : TipoDocumento.fromValue(this.tipoProceso);
    }

    public boolean validarVigenciaComprobante() {
        Object idResolucion = tblComprobantes.getRowCount() == 0 ? null : tblComprobantes.getValueAt(obtenerDocumento(), 0);
        return Validaciones.Configuraciones.VigenciaResolucion.validar(idResolucion);
    }

    private ReservaConsecutivo reservarConsecutivoDocumento() throws SQLException {
        if (esDocumentoFacturable()) {
            int idResolucion = Integer.parseInt(tblComprobantes.getValueAt(obtenerDocumento(), 0).toString());
            return daoConsecutivoDocumento.reservarResolucion(idResolucion);
        }

        return daoConsecutivoDocumento.reservarConsecutivo(TipoDocumento.obtenerPrefijoGeneralPorValor(this.tipoProceso));
    }

    private String[] obtenerConsecutivoDocumento(ReservaConsecutivo reserva) {
        String[] consecutivos = construirConsecutivoDocumento(reserva);
        TipoDocumento tipoGuardado = obtenerTipoDocumentoGuardado();

        while (daoDocumentos.existe(tipoGuardado, consecutivos[0])) {
            reserva.avanzar();
            consecutivos = construirConsecutivoDocumento(reserva);
        }

        return consecutivos;
    }

    private String[] construirConsecutivoDocumento(ReservaConsecutivo reserva) {
        String numero = String.valueOf(reserva.getNumero());

        if (esDocumentoFacturable()) {
            return new String[]{"FACT-" + reserva.getPrefijo() + numero, numero};
        }

        String factura = esNotaDebito()
                ? "ND-" + obtenerPrefijoNotaDebito() + numero
                : TipoDocumento.obtenerPrefijoGeneralPorValor(this.tipoProceso) + "-" + numero;
        return new String[]{factura, numero};
    }

    private MovimientoDocumento construirMovimiento(String factura, String consecutivo, String prefijoGeneral) {
        String vendedor = vendedorSeleccionado();
        String congelada = esNotaDebito() ? "" : funcionalidadVentas.obtenerNumeroCongelada(instancias, this.tipoProceso, instancias);
        String turno = esNotaDebito() ? "" : obtenerTurno();
        String fechaFactura = this.fechaFacturaAutomatica.isEmpty() ? metodos.fechaConsulta(metodosGenerales.fechaHora()) : this.fechaFacturaAutomatica;
        String porcentajeReteFuente = cmbRtf.getSelectedIndex() == 0 ? "0" : cmbRtf.getSelectedItem().toString();

        BigDecimal copago = BigDecimal.ZERO;
        try {
            copago = big.getMoneda(txtCopago.getText());
        } catch (Exception e) {
        }

        return new MovimientoDocumento(obtenerTipoComprobante(), factura, consecutivo, prefijoGeneral,
                vendedor, congelada, turno, fechaFactura, copago, porcentajeReteFuente);
    }

    private boolean guardarMovimiento(MovimientoDocumento movimiento) {
        if (esDocumentoFacturable()) {
            if (!agregarMovimientoFactura(movimiento)) {
                return false;
            }

            actualizarInventarioDocumento(TipoDocumento.FACTURACION);
            if (DatosMaestra.isTurnoActivo() && instancias.getConfiguraciones().isRestaurante()) {
                aumentarTurno();
            }
            return true;
        }

        switch (this.tipoProceso) {
            case "notaDebito":
                if (!agregarMovimientoFactura(movimiento)) {
                    return false;
                }
                actualizarInventarioDocumento(TipoDocumento.NOTA_DEBITO);
                return true;
            case "cotizacion":
                return agregarMovimientoCotizacion(movimiento, false);
            case "orden":
                if (!agregarMovimientoOrdenServicio(movimiento, false)) {
                    return false;
                }
                actualizarInventarioDocumento(TipoDocumento.ORDER_SERVICIO);
                return true;
            case "pedido":
                if (!agregarMovimientoPedido(movimiento, false)) {
                    return false;
                }
                actualizarInventarioDocumento(TipoDocumento.PEDIDO);
                if (DatosMaestra.isTurnoActivo() && instancias.getConfiguraciones().isRestaurante()) {
                    aumentarTurno();
                }
                return true;
            case "separe":
                if (!agregarMovimientoPlanSepare(movimiento)) {
                    return false;
                }
                actualizarInventarioDocumento(TipoDocumento.PLAN_SEPARE);
                return true;
            case "mesa":
                if (!agregarMovimientoMesa(movimiento, false)) {
                    return false;
                }
                actualizarInventarioDocumento(TipoDocumento.MESA);
                if (DatosMaestra.isTurnoActivo() && instancias.getConfiguraciones().isRestaurante()) {
                    aumentarTurno();
                }
                return true;
            case "cuentaCobro":
                return agregarMovimientoCuentaCobro(movimiento, false);
            default:
                return false;
        }
    }

    private String facturar(VistaInformacionAdicional devuelta, String desde) {

        registrarMetodosDePago(devuelta);

        if (validarCancelacionFactura()) {
            return "";
        }

        String comprobanteValidado = tipoComprobanteValidado;
        tipoComprobanteValidado = "";
        if ((esDocumentoFacturable() && !validarVigenciaComprobante()) || !validarComprobanteElectronico(comprobanteValidado)) {
            funcionalidadVentas.reiniciarPagos(instancias);
            borrarAdiciones();
            return "";
        }

        ReservaConsecutivo reserva;
        try {
            reserva = reservarConsecutivoDocumento();
        } catch (SQLException ex) {
            Logger.getLogger(VistaFactura.class.getName()).log(Level.SEVERE, "No se pudo reservar el consecutivo del documento", ex);
            ControladorAlertas.alertFail("No se pudo obtener el consecutivo del documento. Si otra terminal está guardando, intente nuevamente.");
            funcionalidadVentas.reiniciarPagos(instancias);
            borrarAdiciones();
            return "";
        }

        String prefijoGeneral = TipoDocumento.obtenerPrefijoGeneralPorValor(this.tipoProceso);
        String factura;

        try (ReservaConsecutivo reservaDocumento = reserva) {
            String[] consecutivos = obtenerConsecutivoDocumento(reservaDocumento);
            factura = consecutivos[0];

            if (!guardarMovimiento(construirMovimiento(factura, consecutivos[1], prefijoGeneral))) {
                return "";
            }

            try {
                reservaDocumento.confirmar();
            } catch (SQLException ex) {
                Logger.getLogger(VistaFactura.class.getName()).log(Level.SEVERE, "No se pudo confirmar el consecutivo del documento " + factura, ex);
            }
        }

        int fila = obtenerDocumento();

        if (!ndGuarderia.isEmpty()) {
            actualizarEstadoGuarderia(factura);
        }

        if (!ndHospitalizacion.isEmpty()) {
            actualizarEstadoHospitalizacion(factura);
        }

        if (!ndPeluqueria.isEmpty()) {
            actualizarEstadoPeluqueria(factura);
        }

        if (instancias.getConfiguraciones().isAgenda()) {
            actualizarEstadoAgenda();
        }

        actualizarConsecutivo(fila);
        mostrarMensajeFinalizacionDocumento(desde);

        if (this.tipoProceso.equals(TipoDocumento.FACTURACION.getValor()) || esNotaDebito()) {
            mostrarDevueltaFactura();
        }

        if (debeSolicitarComanda() && ControladorAlertas.option("¿Desea generar comanda?")) {
            String impresoraComanda = "";
            try {
                impresoraComanda = DatosMaestra.getImpresoraComanda();
            } catch (Exception e) {
            }

            String condicion = "where factura = '" + factura + "'";
            String titulo = lbTitulo.getText();

            if (TipoDocumento.MESA.getValor().equals(tipoProceso) && "DOMICILIO".equals(lbTitulo.getText())) {
                titulo = "";
            }

            imprimirComanda(condicion, factura, titulo, impresoraComanda);
        }

        if (this.tipoProceso.equals(TipoDocumento.MESA.getValor()) && !lbTitulo.getText().equals("DOMICILIO")) {
            instancias.getSql().cambiarEstadoMesa(instancias.getTitulo(), "DISPONIBLE");
        }

        generarImpresionDocumento(desde, factura);

        if (esFacturaCredito) {
            GeneradorReporteCredito reportes = new GeneradorReporteCredito(instancias);
            reportes.verCredito(idCreditoGenerado, rdCarta.isSelected());
        }

        if (this.tipoProceso.equals(TipoDocumento.MESA.getValor())) {
            if (instancias.getConfiguraciones().isRestaurante()) {
                instancias.getMesas().cargarRegistrosMesas();
                instancias.getMesas().cargarRegistros();
                instancias.getMesas().setSelected(true);
            } else {
                if (!pasandoACongelada) {
                    instancias.getMesas().setSelected(true);
                }
            }

            if (!pasandoACongelada && !instancias.getMenu().getSeVeElMenu()) {
                instancias.getMenu().expandirMenu();
            }
        } else {
            limpiar(true);
        }

        lbNit.requestFocus();
        tblProductos.removeEditor();

        actualizarTablaResoluciones();

        return factura;
    }

    private void guardarCuentaPorCobrar(String factura, String tipoCxc) {
        if (txtDiasPlazo.getText().equals("")) {
            txtDiasPlazo.setText("0");
        }

        Object[] vectCxc = {factura, tipoCxc, "PEND", "", big.getMoneda(txtTotal.getText().replace("Total: ", "")),
            txtDiasPlazo.getText(), metodos.fechaConsulta(txtVencimiento.getText()),
            instancias.getUsuario(), instancias.getTerminal(), esFacturaCredito, factura};

        ndCxc nodoCxc = metodos.llenarCxc(vectCxc);
        if (!instancias.getSql().agregarCxc(nodoCxc)) {
            ControladorAlertas.alertFail("Hubo un problema al guardar la factura en cartera");
        }
    }

    private boolean debeSolicitarComanda() {
        if (!instancias.getConfiguraciones().isRestaurante() || this.saltarPasosFactura) {
            return false;
        }

        return this.tipoProceso.equals(TipoDocumento.FACTURACION.getValor())
                || this.tipoProceso.equals(TipoDocumento.PEDIDO.getValor())
                || this.tipoProceso.equals(TipoDocumento.MESA.getValor());
    }

    private void imprimirComanda(String condicion, String factura, String titulo, String impresoraComanda) {
        GeneradorReporteRestaurante reporteRestaurante = new GeneradorReporteRestaurante(instancias);
        String observaciones = txtObservaciones.getText();
        String vendedor = vendedorSeleccionado();
        new ServicioImpresionDocumentos().imprimir(TipoDocumentoImpresion.COMANDA,
                (copia, imprimirDirecto) -> reporteRestaurante.verComanda(condicion, factura, observaciones,
                        factura, titulo, !imprimirDirecto, impresoraComanda, vendedor));
    }

    private boolean esNotaDebito() {
        return TipoDocumento.NOTA_DEBITO.getValor().equals(this.tipoProceso);
    }

    private String obtenerPrefijoNotaDebito() {
        return instancias.getIdND() == null ? "" : instancias.getIdND();
    }

    private void cargarComprobantesNotaDebito() {
        limpiarTabla(modeloComprobantes);

        modeloComprobantes.addRow(new Object[]{null, "NOTA DÉBITO NORMAL", false, null, null, null, null,
            Constantes.FACTURACION_NORMAL, null, null, null});

        if (instancias.getConfiguraciones().isFacturaElectronica()) {
            modeloComprobantes.addRow(new Object[]{null, "NOTA DÉBITO ELECTRÓNICA", false, null, null, null, null,
                Constantes.FACTURACION_ELECTRONICA, null, null, null});
        }

        tblComprobantes.setValueAt(true, 0, 2);
        tblComprobantes.setRowSelectionInterval(0, 0);
        actualizarCamposNotaDebito();
    }

    private void actualizarCamposNotaDebito() {
        boolean notaDebitoElectronica = esNotaDebito() && Constantes.esFacturacionElectronica(obtenerTipoComprobante());
        boolean cambio = pnlInformacionNotaDebito.isVisible() != notaDebitoElectronica;
        pnlInformacionNotaDebito.setVisible(notaDebitoElectronica);

        if (!notaDebitoElectronica) {
            rdNotaDebitoPos.setSelected(false);
        }

        java.awt.Window ventana = javax.swing.SwingUtilities.getWindowAncestor(pnlInformacionNotaDebito);
        if (cambio && ventana instanceof VistaInformacionAdicional && ventana.isVisible()) {
            ventana.pack();
        }
    }

    private void limpiarCamposNotaDebito() {
        txtRelacion.setText("");
        txtRelacion.setForeground(Color.BLACK);
        cmbConcepto.setSelectedIndex(0);
        rdNotaDebitoPos.setSelected(false);
    }

    private JPanel obtenerPanelInformacionAdicional() {
        if (!esNotaDebito()) {
            return pnlDatosAdicionales;
        }

        JPanel contenedor = new JPanel(new BorderLayout());
        contenedor.setBackground(Color.WHITE);
        contenedor.add(pnlDatosAdicionales, BorderLayout.CENTER);
        contenedor.add(pnlInformacionNotaDebito, BorderLayout.SOUTH);
        return contenedor;
    }

    private boolean existeFacturaRelacionada() {
        String referencia = txtRelacion.getText().trim();
        return !referencia.isEmpty() && daoDocumentos.obtenerPorFactura(DaoDocumentos.TIPOS_FACTURA, "FACT-" + referencia) != null;
    }

    private Object[] obtenerDatosValidacionNotaDebito() {
        String facturaRelacionada = existeFacturaRelacionada() ? txtRelacion.getText().trim() : "";
        return new Object[]{facturaRelacionada, txtObservaciones.getText(), cmbConcepto.getSelectedIndex() == 0};
    }

    private String[] obtenerDatosFacturaRelacionada() {
        String referencia = txtRelacion.getText().trim();
        for (int i = 0; i < referencia.length(); i++) {
            char caracter = referencia.charAt(i);
            if (caracter >= '1' && caracter <= '9') {
                return new String[]{referencia.substring(0, i), referencia.substring(i)};
            }
        }

        return new String[]{"", ""};
    }

    private void configurarNotaDebitoElectronica(ModeloFacturacionElectronica modeloFacturacionElectronica) {
        boolean notaDebitoPos = rdNotaDebitoPos.isSelected();
        modeloFacturacionElectronica.setTipoOperacion(notaDebitoPos ? "NOTA_DEBITO_POS" : "NOTA_DEBITO_REFERENCIA");
        modeloFacturacionElectronica.setCdTipoPlantilla(notaDebitoPos ? 2 : 1);

        String[] facturaRelacionada = obtenerDatosFacturaRelacionada();
        modeloFacturacionElectronica.setPrefijoFacturaReferencia(facturaRelacionada[0]);
        modeloFacturacionElectronica.setNumeroFacturaReferencia(facturaRelacionada[1]);
        modeloFacturacionElectronica.setConceptoNotaDebito(notaDebitoPos
                ? String.valueOf(cmbConcepto.getSelectedIndex())
                : Enums.ConceptoNotaDebito.codigoDeDescripcion(cmbConcepto.getSelectedItem()));
        modeloFacturacionElectronica.setDescripcionNotaDebito(txtObservaciones.getText());
    }

    private void txtRelacionKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtRelacionKeyReleased
        if (evt.getKeyCode() != KeyEvent.VK_ENTER) {
            txtRelacion.setForeground(Color.BLACK);
            return;
        }

        if (existeFacturaRelacionada()) {
            txtRelacion.setForeground(new Color(0, 128, 0));
        } else {
            txtRelacion.setForeground(Color.RED);
            ControladorAlertas.alert("La factura no existe");
        }
    }//GEN-LAST:event_txtRelacionKeyReleased

    public void actualizarTablaResoluciones() {
        if (esNotaDebito()) {
            cargarComprobantesNotaDebito();
            return;
        }

        cargarResoluciones(null);
    }

    public void refrescarResoluciones() {
        if (esNotaDebito() || tblComprobantes.getRowCount() == 0) {
            return;
        }
        Object idSeleccionado = null;
        for (int i = 0; i < tblComprobantes.getRowCount(); i++) {
            if (Boolean.TRUE.equals(tblComprobantes.getValueAt(i, 2))) {
                idSeleccionado = tblComprobantes.getValueAt(i, 0);
                break;
            }
        }
        cargarResoluciones(idSeleccionado);
    }

    private void cargarResoluciones(Object idSeleccionado) {
        while (tblComprobantes.getRowCount() > 0) {
            modeloComprobantes.removeRow(0);
        }

        List<ModeloResolucion> resoluciones = daoResoluciones.obtenerResoluciones(TipoDocumento.FACTURACION.getValor());
        for (ModeloResolucion resolucion : resoluciones) {
            modeloComprobantes.addRow(new Object[]{resolucion.getIdResolucion(), resolucion.getDescripcionResolucion(), false, resolucion.getNumeroResolucion(), resolucion.getFechaInicio(),
                resolucion.getNumeracionDel(), resolucion.getNumeracionHasta(), resolucion.getTipoResolucion(), resolucion.getPrefijo(), resolucion.getConsecutivo(), resolucion.getDisenho()});
        }

        if (tblComprobantes.getRowCount() == 0) {
            return;
        }
        int fila = 0;
        for (int i = 0; idSeleccionado != null && i < tblComprobantes.getRowCount(); i++) {
            if (String.valueOf(idSeleccionado).equals(String.valueOf(tblComprobantes.getValueAt(i, 0)))) {
                fila = i;
                break;
            }
        }
        tblComprobantes.setValueAt(true, fila, 2);
        actualizarResolucion(fila);
    }

    public String getTipoProceso() {
        return this.tipoProceso;
    }

    public void setSaltarPasosFactura(boolean saltar) {
        this.saltarPasosFactura = saltar;
    }

    public boolean cargarDocumentoParaConversionAFactura(String tipoDocumento, String idDocumento) {
        if (tblComprobantes.getRowCount() == 0) {
            actualizarTablaResoluciones();
        }

        boolean esCotizacion = TipoDocumento.COTIZACION.getValor().equals(tipoDocumento);
        DocumentoMovimiento doc = daoFactura.cargarDocumentoConvertible(tipoDocumento, idDocumento);

        if (doc == null || doc.isEmpty()) {
            return false;
        }

        limpiar(false);

        if (esCotizacion) {
            cargarLineasCotizacion(doc.getLineas());
        } else {
            cargarLineasDocumento(doc.getLineas());
            this.lineasOriginales = doc.getLineas();
            recalcularInventarioTabla();
        }

        mostrarResumenDocumento(doc.getCabecera(), false);

        String numDocumento = idDocumento.contains("-")
                ? idDocumento.substring(idDocumento.lastIndexOf("-") + 1)
                : idDocumento;
        lbNoFactura.setText(numDocumento);

        return true;
    }

    public boolean agregarDocumentoParaUnificacion(String tipoDocumento, String idDocumento) {
        boolean esCotizacion = TipoDocumento.COTIZACION.getValor().equals(tipoDocumento);
        DocumentoMovimiento doc = daoFactura.cargarDocumentoConvertible(tipoDocumento, idDocumento);

        if (doc == null || doc.isEmpty()) {
            return false;
        }

        List<LineaProducto> lineas = doc.getLineas();
        int offset = tblProductos.getRowCount();

        for (int i = 0; i < lineas.size(); i++) {
            LineaProducto linea = lineas.get(i);
            String detalleLinea = linea.getDetalle() != null ? linea.getDetalle() : "";
            String idProductoDetallado = linea.getIdProd() != null ? linea.getIdProd() : "";

            cargarProducto(linea.getCodigo(), Utilidades.convertirBigDecimal(linea.getCantidad()),
                    linea.getPlu(), detalleLinea, "", idProductoDetallado, false, "", "", "", "", "");
            int rowIndex = offset + i;
            String permisoDescuento = linea.getRango();
            if (permisoDescuento != null && !permisoDescuento.isEmpty()) {
                tblProductos.setValueAt(permisoDescuento, rowIndex, 31);
            }
            tblProductos.setValueAt(linea.getDescripcion(), rowIndex, 1);
            tblProductos.setValueAt(big.setMoneda(big.getBigDecimal(linea.getPrecio())), rowIndex, 2);
            String porcDesc = linea.getPorcDescuento();
            if (porcDesc != null) {
                tblProductos.setValueAt(porcDesc.replace(",", "."), rowIndex, 5);
            }
            String desc = linea.getDescuento();
            if (desc != null) {
                tblProductos.setValueAt(desc.replace(".", ","), rowIndex, 6);
            }
            tblProductos.setValueAt(linea.getPreparacion(), rowIndex, 21);
            calcularTabla(rowIndex, false);
        }

        if (!esCotizacion) {
            this.lineasOriginales.addAll(lineas);
        }

        return true;
    }

    public void seleccionarComprobanteParaConversion(int filaIndex) {
        for (int i = 0; i < tblComprobantes.getRowCount(); i++) {
            tblComprobantes.setValueAt(false, i, 2);
        }
        if (filaIndex >= 0 && filaIndex < tblComprobantes.getRowCount()) {
            tblComprobantes.setValueAt(true, filaIndex, 2);
            actualizarResolucion(filaIndex);
        }
    }

    public boolean ejecutarConversionAFactura(boolean imprimir, String idDocumentoOrigen, String tipoDocumento) {
        this.facturacionDesdeDocumentos = true;
        this.omitirImpresion = !imprimir;
        try {
            return convertirDocumentoAFactura(idDocumentoOrigen, tipoDocumento);
        } finally {
            this.omitirImpresion = false;
            // La conversión fuerza tipoProceso a FACTURACION para poder guardar la factura.
            // Al terminar (éxito, cancelación o validación fallida) se restaura el tipo de
            // proceso del documento origen para no dejar el panel compartido marcado como
            // FACTURACION y que el módulo (pedido/cotización/orden) siga comportándose bien.
            this.facturacionDesdeDocumentos = false;
            if (tipoDocumento != null && !tipoDocumento.isEmpty()) {
                this.tipoProceso = tipoDocumento;
            }
        }
    }

    public void marcarDocumentoOrigenComoConvertido(String tipoProcesoOriginal, String idDocumento) {
        if (conversorDocumentoAFactura != null) {
            conversorDocumentoAFactura.actualizarDocumentoOrigen(tipoProcesoOriginal, idDocumento, instancias.getTitulo());
        }
    }

    private boolean convertirDocumentoAFactura(String idDocumentoOrigen, String tipoDocumentoOrigen) {
        if (TipoDocumento.MESA.getValor().equals(this.tipoProceso) && lbTitulo.getText().equals("DOMICILIO")) {
            String facturaDomicilio = validacionInicialFactura();
            return facturaDomicilio != null && !facturaDomicilio.isEmpty();
        }

        String tituloOrigen = instancias.getTitulo() != null ? instancias.getTitulo() : "";

        if (TipoDocumento.MESA.getValor().equals(this.tipoProceso)) {
            String prefijoGeneral = TipoDocumento.obtenerPrefijoGeneralPorValor(tipoDocumentoOrigen);
            idDocumentoOrigen = prefijoGeneral + "-" + lbNoFactura.getText();
        }

        try {
            revertirInventarioOriginal();
        } catch (SQLException ex) {
            Logger.getLogger(VistaFactura.class.getName()).log(Level.SEVERE, null, ex);
            ControladorAlertas.alertFail("Error al revertir el inventario del documento origen");
            return false;
        }

        this.tipoProceso = TipoDocumento.FACTURACION.getValor();
        String facturaGenerada = validacionInicialFactura();
        boolean facturaCreada = facturaGenerada != null && !facturaGenerada.isEmpty();

        if (!facturaCreada) {
            restaurarInventarioOriginal(tipoDocumentoOrigen);
            return false;
        }

        tituloOrigen = TipoDocumento.MESA.getValor().equals(this.tipoProceso) ? tituloOrigen : facturaGenerada;

        if (conversorDocumentoAFactura != null) {
            conversorDocumentoAFactura.actualizarDocumentoOrigen(tipoDocumentoOrigen, idDocumentoOrigen, tituloOrigen);
        }

        if (TipoDocumento.MESA.getValor().equals(tipoDocumentoOrigen) && tblProductos.getRowCount() == 0) {
            if (instancias.getConfiguraciones().isRestaurante()) {
                instancias.getMesas().cargarRegistrosMesas();
                instancias.getMesas().cargarRegistros();
            }
            if (!instancias.getMenu().getSeVeElMenu()) {
                instancias.getMenu().expandirMenu();
            }
            instancias.getMesas().setSelected(true);
        }

        return true;
    }

    private void guardarCredito(String factura) {
        String credito = "CREDITO-" + factura.replace("FACT-", "");
        Object[] vector = {credito, factura, instancias.getUsuario(),
            metodos.fechaConsulta(metodosGenerales.fecha()), ID_CLIENTE_CARGADO, "", "",
            metodos.fechaConsulta(metodosGenerales.fecha()), metodos.desdeDate(dtFechaDesenvolso.getCurrent()),
            txtObservaciones.getText(), big.getMoneda(txtValorVenta.getText()),
            big.getMoneda(txtValorCredito.getText()), big.getMoneda(txtCuotas.getText()),
            big.getMoneda(txtInteres.getText()), big.getMoneda(txtTotalIntereses.getText()),
            big.getMoneda(txtTotal.getText().replace("Total: ", "")), big.getMoneda(txtCuotaInicial.getText()), factura};

        ndPrestamo nodo = metodos.llenarPrestamo(vector);
        if (!instancias.getSql().agregarPrestamo(nodo)) {
            ControladorAlertas.alertFail("Hubo un "
                    + "problema al guardar el Credito");
            return;
        }

        for (int i = 0; i < tblCuotas.getRowCount(); i++) {
            Object[] vectorDos = {credito + "-" + modeloCredito.getValueAt(i, 0).toString(), credito, modeloCredito.getValueAt(i, 0).toString(),
                metodos.fechaConsulta(modeloCredito.getValueAt(i, 1).toString()), instancias.getUsuario(), metodos.fechaConsulta(metodosGenerales.fecha()),
                "", "", big.getMoneda(modeloCredito.getValueAt(i, 2).toString()), big.getMoneda(modeloCredito.getValueAt(i, 3).toString()),
                big.getMoneda(modeloCredito.getValueAt(i, 4).toString()), big.getMoneda("0"), big.getMoneda("0"), big.getMoneda("0"),
                big.getMoneda("0"), ""};

            ndCuota nodoDos = metodos.llenarCuota(vectorDos);
            if (!instancias.getSql().agregarCuota(nodoDos)) {
                ControladorAlertas.alertFail("Error al guardar la Cuota: " + i);
                return;
            }
        }

        idCreditoGenerado = credito;
    }

    public void ventanaProductos(String codigo) {
        String tipoBusqueda = this.tipoProceso.equals(TipoDocumento.ORDER_SERVICIO.getValor()) ? "sinSerial" : "";
        VistaBuscadorProductos buscar = new VistaBuscadorProductos(null, true, false, tipoBusqueda);
        buscar.setOpc("factura");
        buscar.setFactura(this);
        buscar.setLocationRelativeTo(null);
        instancias.setBusProductos(buscar);
        instancias.setCampoActual(txtCodigoProducto);
        txtCodigoProducto.requestFocus();
        buscar.noEncontrado(codigo.replace("'", "//"));
        buscar.show();
    }

    public void cargarPreparacion(String fila, String cadena, String prod) {
        if (fila.equals("")) {
            cargarProducto(prod, BigDecimal.ONE, 1, "", "", cadena, false, "", "", "", "", "");
            tblProductos.setValueAt(cadena, tblProductos.getRowCount() - 1, 21);
        } else {
            tblProductos.setValueAt(cadena, Integer.parseInt(fila), 21);
        }
    }

    private void limpiarPlacaAlCambiarCliente() {
        if (txtPlaca.isEnabled()) {
            txtPlaca.setText("");
        }
    }

    private boolean placaPerteneceA(String idSistema) {
        String placa = txtPlaca.getText().trim();
        if (placa.isEmpty()) {
            return false;
        }

        Object[][] propietario = instancias.getSql().getUsuarioPlaca(placa);
        return propietario.length > 0 && propietario[0][0] != null && idSistema.equals(propietario[0][0].toString());
    }

    public void cargarCliente(String nit) {
        ModeloContacto nodo = instancias.getSql().getDatosTercero(nit);

        if (nodo.getId() != null) {

            if (nodo.isActivo()) {
                ControladorAlertas.alertFail("Este cliente esta inactivado");
                lbNit.requestFocus();
                return;
            }

            if (tipoProceso.equals("pedido") && nit.equals(Constantes.CLIENTE_POR_DEFECTO)) {
                txtNombre.setEnabled(true);
                txtNombre.setEditable(true);
            } else {
                txtNombre.setEnabled(false);
                txtNombre.setEditable(false);
            }

            if (!nodo.getIdSistema().equals(ID_CLIENTE_CARGADO) && !placaPerteneceA(nodo.getIdSistema())) {
                limpiarPlacaAlCambiarCliente();
            }

            ID_CLIENTE_CARGADO = nodo.getIdSistema();
            actualizarBotonesMesa();
            txtNit.setText(nodo.getId());
            txtNombre.setText(nodo.getNombre());
            txtObservaciones.setText(nodo.getPlacas());

            try {
                String nombreVendedor = "";
                if (!nodo.getVendedor().equals("")) {
                    nombreVendedor = instancias.getSql().getNombreEmpleado(nodo.getVendedor());
                    cmbVendedor.setSelectedItem(nombreVendedor);
                }
            } catch (Exception e) {
            }

            try {
                seleccionarListaPrecio(nodo.getLista());
            } catch (Exception e) {
                cmbListaPrecio.setSelectedIndex(0);
            }

            if (focusDiasPlazo) {
                txtDiasPlazo.requestFocus();
                focusDiasPlazo = false;
            } else {
                txtCodigoProducto.requestFocus();
            }

            if (tipoProceso.equals("separe")) {
                txtDiasPlazo.requestFocus();
            }

            if (DatosMaestra.isCargarDiasPlazoAutomaticamente() && !esFacturaCredito) {
                txtDiasPlazo.setText(nodo.getPlazo());
                calcularDiasPlazo(null);
            }

            if (DatosMaestra.isValidarCupoCredito()) {
                String cupo = nodo.getCupo(), plazo = nodo.getPlazo();

                if (!nodo.getId().equals(Constantes.CLIENTE_POR_DEFECTO)) {
                    Object[] resul = instancias.getSql().getCarteraPendiente1(nodo.getIdSistema());
                    BigDecimal cartera = big.getBigDecimal(resul[0]);
                    if (cartera == null) {
                        cartera = big.getBigDecimal("0");
                    } else {
                        BigDecimal valorTotal = big.getBigDecimal(resul[1]);
                        cartera = cartera.subtract(valorTotal);
                    }

                    if (cupo.equals("") || cupo == null) {
                        cupo = "0";
                    }

                    try {
                        if (big.getBigDecimal(cupo).subtract(cartera).compareTo(BigDecimal.ZERO) != 1) {
                            mostrarCarteraYCupo(nodo.getIdSistema(), cartera, BigDecimal.ZERO);
                            txtCupo.setText(this.simbolo + " 0");
                            txtCartera.setText(big.setMoneda(cartera));
                        } else {
                            mostrarCarteraYCupo(nodo.getIdSistema(), cartera, big.getBigDecimal(cupo).subtract(cartera));
                            txtCupo.setText(big.setMoneda(big.getBigDecimal(cupo).subtract(cartera)));
                            txtCartera.setText(big.setMoneda(cartera));
                        }
                    } catch (Exception e) {
                        mostrarCarteraYCupo(nodo.getIdSistema(), cartera, BigDecimal.ZERO);
                        txtCupo.setText(this.simbolo + " 0");
                        txtCartera.setText(big.setMoneda(cartera));
                    }
                }
            }

            return;
        }
        NC = null;
        ventanaTerceros(nit);
    }

    public void ventanaTerceros(String nit) {
        VistaBuscadorContactos buscar = new VistaBuscadorContactos(instancias.getMenu(), true, false, null, "");
        buscar.setOpc("factura");
        buscar.setFactura(this);
        buscar.setLocationRelativeTo(null);
        instancias.setBusClientes(buscar);
        instancias.setCampoActual(txtNit);
        txtNit.requestFocus();
        buscar.noEncontrado(nit);
        buscar.show();
    }

    public void ventanaTerceros1(String nit) {
        VistaBuscadorContactos buscar = new VistaBuscadorContactos(instancias.getMenu(), true, false, null, "");
        buscar.setOpc("factura");
        buscar.setFactura(this);
        buscar.setLocationRelativeTo(null);
        instancias.setBusClientes(buscar);
        buscar.noEncontrado(nit);
        buscar.show();
    }

    private static final BigDecimal CIEN = new BigDecimal("100");
    private static final BigDecimal MULTIPLO_CUOTA = new BigDecimal("100");
    private static final BigDecimal PORCENTAJE_PROPINA_SUGERIDA = BigDecimal.TEN;
    private static final BigDecimal PORCENTAJE_RETEIVA = new BigDecimal("15");

    public void cargarTotales() {
        BigDecimal subtotal = BigDecimal.ZERO, iva = BigDecimal.ZERO, impoconsumo = BigDecimal.ZERO, total = BigDecimal.ZERO,
                descuentos = BigDecimal.ZERO, copago = BigDecimal.ZERO, cantidadUnidades = BigDecimal.ZERO;

        boolean esOrden = "orden".equalsIgnoreCase(this.tipoProceso);
        int filas = tblProductos.getRowCount();

        for (int i = 0; i < filas; i++) {
            if (esOrden || !"REALIZADO".equals(tblProductos.getValueAt(i, 16))) {
                subtotal = subtotal.add(moneda(i, 4));
                descuentos = descuentos.add(moneda(i, 6));
                impoconsumo = impoconsumo.add(moneda(i, 8));
                iva = iva.add(moneda(i, 33));
                total = total.add(moneda(i, 9));
                copago = copago.add(moneda(i, 17));
            }

            cantidadUnidades = cantidadUnidades.add(Utilidades.convertirBigDecimal(tblProductos.getValueAt(i, 3).toString()));
        }

        BigDecimal descuentoGeneral = obtenerDescuentoGeneral();
        descuentos = descuentos.add(descuentoGeneral);

        BigDecimal retencionFuente = BigDecimal.ZERO;
        if (cmbRtf.getSelectedIndex() > 0) {
            retencionFuente = subtotal.multiply(big.getBigDecimal(cmbRtf.getSelectedItem())).divide(CIEN, 2, RoundingMode.HALF_UP);
        }

        // El descuento general reduce la base de todas las líneas proporcionalmente,
        // por lo que el IVA de cada línea (con su propia tarifa) baja en la misma proporción.
        BigDecimal reduccionIva = BigDecimal.ZERO;
        if (descuentoGeneral.signum() > 0 && subtotal.signum() > 0) {
            BigDecimal baseNeta = subtotal.subtract(descuentoGeneral).max(BigDecimal.ZERO);
            BigDecimal ivaNeto = iva.multiply(baseNeta).divide(subtotal, 2, RoundingMode.HALF_UP);
            reduccionIva = iva.subtract(ivaNeto);
            iva = ivaNeto;
            subtotal = baseNeta;
        }

        BigDecimal retencionIva = BigDecimal.ZERO;
        if (chkReteIva.isSelected()) {
            retencionIva = iva.multiply(PORCENTAJE_RETEIVA).divide(CIEN, 2, RoundingMode.HALF_DOWN);
        }

        txtSubTotal.setText(big.setMoneda(subtotal));
        txtTotalDescuentos.setText(big.setMoneda(descuentos));
        txtTotalIva.setText(big.setMoneda(iva));
        txtTotalImpoconsumo.setText(big.setMoneda(impoconsumo));
        txtCopago.setText(big.setMoneda(copago));

        BigDecimal totalNeto = total.subtract(descuentoGeneral).subtract(reduccionIva);
        if (esFacturaCredito) {
            txtValorVenta.setText(big.setMonedaExacta(totalNeto));
            calcularCuotasCredito();
        } else {
            txtTotal.setText("Total: " + big.setMoneda(totalNeto));
        }

        txtRtf.setText(big.setMonedaExacta(retencionFuente));
        txtRiva.setText(big.setMonedaExacta(retencionIva));
        txtCantProductos.setText(Integer.toString(filas));
        txtCantUnidades.setText(Utilidades.formatearCantidadVista(cantidadUnidades));

        calcularEfectivo();
    }

    private BigDecimal moneda(int fila, int columna) {
        return big.getMoneda(String.valueOf(tblProductos.getValueAt(fila, columna)));
    }

    private BigDecimal obtenerDescuentoGeneral() {
        try {
            return big.getMoneda(txtDescGeneral.getText());
        } catch (Exception e) {
            return BigDecimal.ZERO;
        }
    }

    public void calcularEfectivo() {
        BigDecimal total = big.getMoneda(txtTotal.getText().replace("Total: ", ""));
    }

    public void desdeHospitalizacion(String cliente, String consecutivo, String horas, String dias) {

        limpiar(true);
        txtNit.setText(cliente);
        cargarCliente(cliente);

        if (!horas.equals("0")) {
            cargarProducto("HSP1", Utilidades.convertirBigDecimal(horas), 1, "", "", "", true, "", "", "", "", "");
        }

        if (!dias.equals("0")) {
            cargarProducto("HSP2", Utilidades.convertirBigDecimal(dias), 1, "", "", "", true, "", "", "", "", "");
        }

        Object[][] productosAdicionales = instancias.getSql().getProductosHospitalizaciones(consecutivo);

        if (productosAdicionales != null) {
            for (int i = 0; i < productosAdicionales.length; i++) {
                cargarProducto(productosAdicionales[i][0].toString(), Utilidades.convertirBigDecimal(productosAdicionales[i][2].toString()), 1, "", "", "", false, "", "", "", "", "");
                tblProductos.setValueAt(productosAdicionales[i][3].toString(), tblProductos.getRowCount() - 1, 2);
                KeyEvent evento = new KeyEvent(tblProductos, 0, 0, 0, 0);
                evento.setKeyCode(KeyEvent.VK_ENTER);
                tblProductosKeyReleased(evento);
            }
        }

        cargarTotales();
        txtObservaciones.setText(consecutivo);
        saltarPasosFactura = false;
        ndHospitalizacion = consecutivo;
        diasHospitalizacion = dias;
        horasHospitalizacion = horas;

//        btnGuardar1ActionPerformed(null);
    }

    public void desdeGuarderia(String cliente, String consecutivo, String horas, String dias) {

        limpiar(true);
        txtNit.setText(cliente);
        cargarCliente(cliente);

        if (!horas.equals("0")) {
            cargarProducto("GD1", Utilidades.convertirBigDecimal(horas), 1, "", "", "", true, "", "", "", "", "");
        }

        if (!dias.equals("0")) {
            cargarProducto("GD2", Utilidades.convertirBigDecimal(dias), 1, "", "", "", true, "", "", "", "", "");
        }

        /*Object[][] productosAdicionales = instancias.getSql().getProductosProductosServiciosAdicionales(consecutivo);
        if (productosAdicionales != null) {
            for (int i = 0; i < productosAdicionales.length; i++) {
                cargarProducto(productosAdicionales[i][0].toString(), Utilidades.convertirBigDecimal(productosAdicionales[i][1].toString()), 1, productosAdicionales[i][3].toString(),
                        productosAdicionales[i][6].toString(), productosAdicionales[i][7].toString(), false, "", "", "", "", "");
                tblProductos.setValueAt(big.setMoneda(big.getBigDecimal(productosAdicionales[i][2].toString())), tblProductos.getRowCount() - 1, 2);
                KeyEvent evento = new KeyEvent(tblProductos, 0, 0, 0, 0);
                evento.setKeyCode(KeyEvent.VK_ENTER);
                tblProductosKeyReleased(evento);
            }
        }*/
        cargarTotales();
        txtObservaciones.setText(consecutivo);
        saltarPasosFactura = false;
        ndGuarderia = consecutivo;
        btnGuardarActionPerformed(null);
    }

    public void desdePeluqueria(String cliente, String productos, String consecutivo) {

        this.setVisible(true);

        limpiar(true);
        txtNit.setText(cliente);
        cargarCliente(cliente);

        cargarProducto(productos, BigDecimal.ONE, 1, "", "", "", true, "", "", "", "", "");

        /*Object[][] productosAdicionales = instancias.getSql().getProductosProductosServiciosAdicionales(consecutivo);
        if (productosAdicionales != null) {
            for (int i = 0; i < productosAdicionales.length; i++) {
                cargarProducto(productosAdicionales[i][0].toString(), Utilidades.convertirBigDecimal(productosAdicionales[i][1].toString()), 1, productosAdicionales[i][3].toString(),
                        productosAdicionales[i][6].toString(), productosAdicionales[i][7].toString(), true, "", "", "", "", "");

                tblProductos.setValueAt(big.setMoneda(big.getMoneda(productosAdicionales[i][2].toString())), tblProductos.getRowCount() - 1, 2);
                KeyEvent evento = new KeyEvent(tblProductos, 0, 0, 0, 0);
                evento.setKeyCode(KeyEvent.VK_ENTER);
                tblProductosKeyReleased(evento);
            }
        }*/
        cargarTotales();
        txtObservaciones.setText(consecutivo);
        saltarPasosFactura = false;
        ndPeluqueria = consecutivo;
//        btnGuardar1ActionPerformed(null);
    }

    public String desdeOrdenMedica(String cliente, String[][] productos, boolean opc) {
        limpiar(true);
        rdTipoNormal.setSelected(!opc);
        rdTipoCopago.setSelected(opc);

        txtNit.setText(cliente);
        cargarCliente(cliente);

        for (int i = 0; i < productos.length; i++) {
            try {
                if (!productos[i][0].equals("") || productos[i][0] != null) {
                    cargarProducto(productos[i][0], Utilidades.convertirBigDecimal(productos[i][1]), 1, "", "", "", false, "", "", "", "", "");
                    tblProductos.setValueAt(productos[i][2], tblProductos.getRowCount() - 1, 6);
                    tblProductos.setValueAt(big.getMoneda(productos[i][3]), tblProductos.getRowCount() - 1, 2);
                    tblProductos.setValueAt(productos[i][4], tblProductos.getRowCount() - 1, 17);
                    calcularTabla(tblProductos.getRowCount() - 1, false);
                }
            } catch (Exception e) {
            }
        }

//        intDevuelta devuelta = new intDevuelta(null, false, big.getBigDecimal("0"), null, null, cliente);<
        return facturar(null, "ordenMedica");
    }

    public String desdeOrdenMedica(String cliente, String[] productos, boolean opc) {

        limpiar(true);

        rdTipoNormal.setSelected(!opc);
        rdTipoCopago.setSelected(opc);

        txtNit.setText(cliente);
        cargarCliente(cliente);

        cargarProducto(productos[0], Utilidades.convertirBigDecimal(productos[1]), 1, "", "", "", false, "", "", "", "", "");

        tblProductos.setValueAt(productos[2], 0, 6);
        tblProductos.setValueAt(productos[3], 0, 2);
        tblProductos.setValueAt(productos[4], 0, 17);

        calcularTabla(0, false);

        saltarPasosFactura = true;

        return facturar(null, "ordenMedica");
    }

    public void setVendedores(String[] vendedores) {
        vendedoresDisponibles = vendedores == null ? new String[0] : vendedores;
        if (!esDomicilio()) {
            llenarComboVendedor(vendedoresDisponibles);
        }
    }

    public void setDomiciliarios(String[] domiciliarios) {
        domiciliariosDisponibles = domiciliarios == null ? new String[0] : domiciliarios;
        if (esDomicilio()) {
            llenarComboVendedor(domiciliariosDisponibles);
        }
    }

    public String[] getOpcionesVendedor() {
        String[] opciones = new String[cmbVendedor.getItemCount()];
        for (int i = 0; i < opciones.length; i++) {
            Object item = cmbVendedor.getItemAt(i);
            opciones[i] = item == null ? "" : item.toString();
        }
        return opciones;
    }

    public void asignarVendedorConversion(String vendedor) {
        String nombre = vendedor == null ? "" : vendedor.trim();
        if (!nombre.isEmpty()) {
            for (int i = 0; i < cmbVendedor.getItemCount(); i++) {
                Object item = cmbVendedor.getItemAt(i);
                if (item != null && nombre.equalsIgnoreCase(item.toString().trim())) {
                    cmbVendedor.setSelectedIndex(i);
                    return;
                }
            }
            return;
        }
        if (cmbVendedor.getItemCount() > 0 && SeleccionEmpleado.esMarcador(String.valueOf(cmbVendedor.getItemAt(0)))) {
            cmbVendedor.setSelectedIndex(0);
        }
    }

    private void llenarComboVendedor(String[] nombres) {
        Object seleccionado = cmbVendedor.getSelectedItem();
        cmbVendedor.removeAllItems();
        for (String nombre : nombres) {
            cmbVendedor.addItem(nombre);
        }
        if (seleccionado != null && java.util.Arrays.asList(nombres).contains(seleccionado.toString())) {
            cmbVendedor.setSelectedItem(seleccionado);
        }
    }

    private static final String TEXTO_LIMPIAR = "LIMPIAR";
    private static final String TEXTO_VOLVER = "VOLVER";
    private static final String TEXTO_MODIFICAR = "MODIFICAR";
    private static final int[] COLUMNAS_FOTO_MESA = {
        Constantes.COLUMNA_ID_SISTEMA, Constantes.COLUMNA_DESCRIPCION_PRODUCTO, Constantes.COLUMNA_VALOR_PRODUCTO,
        Constantes.COLUMNA_CANTIDAD, Constantes.COLUMNA_DESCUENTO_PORCENTAJE, 6, 21, 27
    };

    private String fotoInicialMesa;

    private void actualizarBotonesMesa() {
        actualizarTextoBotonLimpiar();
        actualizarTextoBotonModificar();
    }

    private void actualizarTextoBotonLimpiar() {
        boolean mesaSinProductos = TipoDocumento.MESA.getValor().equals(this.tipoProceso) && modeloPro.getRowCount() == 0;
        String texto = mesaSinProductos ? TEXTO_VOLVER : TEXTO_LIMPIAR;
        if (!texto.equals(btnLimpiar.getText())) {
            btnLimpiar.setText(texto);
        }
    }

    private void actualizarTextoBotonModificar() {
        String texto = esMesaSinCambios() ? TEXTO_VOLVER : TEXTO_MODIFICAR;
        if (!texto.equals(btnModificar.getText())) {
            btnModificar.setText(texto);
        }
    }

    private void registrarFotoInicialMesa() {
        fotoInicialMesa = TipoDocumento.MESA.getValor().equals(this.tipoProceso) ? fotoMesa() : null;
        actualizarBotonesMesa();
    }

    private boolean esMesaSinCambios() {
        return fotoInicialMesa != null && TipoDocumento.MESA.getValor().equals(this.tipoProceso)
                && fotoInicialMesa.equals(fotoMesa());
    }

    private String fotoMesa() {
        StringBuilder foto = new StringBuilder();
        foto.append(ID_CLIENTE_CARGADO == null ? "" : ID_CLIENTE_CARGADO).append('|')
                .append(vendedorSeleccionado()).append('|')
                .append(txtObservaciones.getText().trim()).append('|');
        for (int fila = 0; fila < modeloPro.getRowCount(); fila++) {
            for (int columna : COLUMNAS_FOTO_MESA) {
                foto.append(valorFoto(modeloPro.getValueAt(fila, columna))).append(';');
            }
            foto.append('|');
        }
        return foto.toString();
    }

    private static String valorFoto(Object valor) {
        if (valor == null) {
            return "";
        }
        String texto = valor.toString().trim();
        if (texto.isEmpty() || !texto.matches(".*\\d.*") || texto.matches(".*[A-Za-z].*")) {
            return texto;
        }
        try {
            return big.getMoneda(texto).stripTrailingZeros().toPlainString();
        } catch (RuntimeException e) {
            return texto;
        }
    }

    private boolean esDomicilio() {
        return TipoDocumento.MESA.getValor().equals(this.tipoProceso) && "DOMICILIO".equals(lbTitulo.getText());
    }

    private String vendedorSeleccionado() {
        return SeleccionEmpleado.nombre(cmbVendedor.getSelectedItem());
    }

    public void nuevoProducto(String id) {
        cargarProducto(id, BigDecimal.ONE, 1, "", "", "", true, "", "", "", "", "");
    }

    public void desdeMensualidad(Object[][] Productos, String cliente, String diasPlazo, String placa) {

        limpiar(true);
        int i = 0;
        for (Object[] reg : Productos) {
            cargarProducto((String) reg[0], Utilidades.convertirBigDecimal((String) reg[1]), 1, "", "", "", false, "", "", "", "", (String) reg[3] + " hasta " + (String) reg[4]);
            tblProductos.setValueAt(big.setMonedaExacta(big.getBigDecimal(reg[6].toString())), i, 2);
//            tblProductos.setValueAt(big.getBigDecimal(reg[5].toString()), i, 5);
            tblProductos.setColumnSelectionInterval(0, 0);
            tblProductos.setRowSelectionInterval(i, i);
            KeyEvent x = new KeyEvent(this, WIDTH, WIDTH, WIDTH, KeyEvent.VK_ENTER);
            tblProductosKeyReleased(x);
            i++;
        }

        txtNit.setText(cliente);
        cargarCliente(cliente);

        txtDiasPlazo.setText(diasPlazo);
        calcularDiasPlazo(null);

        txtObservaciones.setText("VENTA DE MENSUALIDAD");
        txtPlaca1.setText(placa);

        saltarPasosFactura = true;
        btnGuardarActionPerformed(null);
    }

    private boolean validacionesAlCargarProducto(String idProductoDetallado, String imei, String lote) {
        if (instancias.getConfiguraciones().isProductosDetallados() && !idProductoDetallado.isEmpty()) {
            for (int j = 0; j < tblProductos.getRowCount(); j++) {
                String idProductoTabla = tblProductos.getValueAt(j, 29).toString();
                if (!idProductoTabla.isEmpty() && idProductoTabla.equals(idProductoDetallado)) {
                    if (!imei.isEmpty()) {
                        ControladorAlertas.alert("El imei '" + imei + "' ya esta cargado.");
                        return false;
                    } else if (!lote.isEmpty()) {
                        ControladorAlertas.alert("Este producto con el lote '" + lote + "' ya se cargó.");
                        return false;
                    } else {
                        ControladorAlertas.alert("Uno de los productos dellatados ya se cargó.");
                        return false;
                    }
                }
            }
        }

        int limiteProductos = Integer.parseInt(DatosMaestra.getLimiteProductosPorFactura());
        if (!rdPos.isSelected() && limiteProductos > 0) {
            if (tblProductos.getRowCount() >= limiteProductos) {
                if (!ControladorAlertas.option("Limite de productos, ¿Desea continuar?")) {
                    return false;
                }
            }
        }

        return true;
    }

    private boolean combinarConFilaExistente(ModeloProducto nodo, int plu, BigDecimal cantidad) {
        for (int i = 0; i < tblProductos.getRowCount(); i++) {
            boolean mismoProducto = nodo.getIdSistema().equals(tblProductos.getValueAt(i, 32).toString());
            boolean mismoPlu = plu == Integer.parseInt(tblProductos.getValueAt(i, 12).toString());
            if (!mismoProducto || !mismoPlu) {
                continue;
            }

            BigDecimal cantidadActual = Utilidades.convertirBigDecimal(tblProductos.getValueAt(i, 3).toString());
            BigDecimal cantidadFinal = cantidadActual.add(cantidad);
            tblProductos.setValueAt(Utilidades.formatearCantidadVista(cantidadFinal), i, 3);

            calcularTabla(i, false);
            txtCodigoProducto.setText("");
            tblProductos.setColumnSelectionInterval(0, 0);
            tblProductos.setRowSelectionInterval(i, i);
            txtCodigoProducto.requestFocus();

            txtCantidad.setText(DatosMaestra.getCantidadEstablecidaAlCargar());
            return true;
        }

        return false;
    }

    public void cargarProducto(String codigo, BigDecimal cantidad, int pluProducto, String imei, String lote, String idProductoDetallado, Boolean agrupar, String talla, String color,
            String temp, String fechaVence, String detalleMensualidad) {

        if (instancias.getConfiguraciones().isProductosDetallados() && !idProductoDetallado.isEmpty() && imei.isEmpty()
                && combinarDetalleExistente(idProductoDetallado, cantidad)) {
            return;
        }

        if (!validacionesAlCargarProducto(idProductoDetallado, imei, lote)) {
            return;
        }

        ModeloProducto nodo = daoProducto.buscarPorCodigo(codigo);

        if (this.plu) {
            this.plu = false;
            if (daoProducto.productoConPlu(nodo)) {
                VistaSeleccionarPLU seleccionarPLU = new VistaSeleccionarPLU(null, true, "bdProductos");
                seleccionarPLU.setFactura(this);
                seleccionarPLU.setInstancias(instancias, nodo.getIdSistema());
                seleccionarPLU.setOpc("factura");
                seleccionarPLU.setVisible(true);
                return;
            }
        }

        if (nodo.getCodigo() == null || nodo.getCodigo().isEmpty()) {
            ventanaProductos(codigo);
            return;
        }

        if (instancias.getSql().getProdActivo(nodo.getCodigo())) {
            ControladorAlertas.alertFail("Este producto esta inactivo");
            lbProducto.requestFocus();
            return;
        }

        String tipoProducto = Enums.DetalleTipoProducto.obtenerTipoProducto(nodo.getTipoProducto());

        if (agrupar) {
            boolean productoConsolidable = nodo.getCodigo() != null && nodo.getGrupo() != null
                    && (nodo.getCodigo().equals("IMP01") || nodo.getGrupo().equals("GRP-02"));

            if (productoConsolidable && combinarConFilaExistente(nodo, pluProducto, cantidad)) {
                return;
            }

            if (DatosMaestra.isCombinarProductos() && nodo.getUsuario().equals(TipoProducto.GENERICO.getValue())
                    && tipoProducto.isEmpty() && combinarConFilaExistente(nodo, pluProducto, cantidad)) {
                return;
            }
        }

        if (!tipoProducto.equals("") && idProductoDetallado.equals("") && !this.tipoProceso.equals("cotizacion")) {
            String tipoProcesoMovimiento = this.esFacturaCredito ? TipoDocumento.CREDITO.getValor() : this.tipoProceso;
            VistaMovimientoDetalleProducto compraDetallada = new VistaMovimientoDetalleProducto(null, true, nodo, null, "Salida", tipoProcesoMovimiento, BigDecimal.ZERO);
            compraDetallada.setLocationRelativeTo(null);
            compraDetallada.setVisible(true);
            return;
        } else {
            ResultadoPluProducto resultadoPluProducto = daoProducto.obtenerDatosPluProducto(nodo, pluProducto);
            BigDecimal cantidadPlu = resultadoPluProducto.getCantidadPlu();
            BigDecimal listaPrecio = resultadoPluProducto.getListaPrecio();
            String listaTexto = resultadoPluProducto.getListaPrecioTexto();
            String descripcion = resultadoPluProducto.getDescripcion();
            String codigoProducto = resultadoPluProducto.getCodigoLista();

            BigDecimal aux = new BigDecimal("0.0"), iva, valor;
            valor = big.getBigDecimal(nodo.getL1());
            iva = big.getBigDecimal(nodo.getIva());
            iva = (iva.divide(big.getBigDecimal("100"))).add(big.getBigDecimal("1"));
            aux = valor.divide(iva, 2);
            aux = valor.subtract(aux);
            aux = aux.divide(new BigDecimal("100"));

            String invActual = "N/A";
            String invFinal = "N/A";
            if (nodo.getManejaInventario()) {
                BigDecimal cantidadFisicoInventarioActual = resultadoPluProducto.getCantidadFisicoInventarioActual();
                invActual = Utilidades.formatearCantidadVista(cantidadFisicoInventarioActual);

                BigDecimal restante = cantidadFisicoInventarioActual.subtract(cantidad);
                invFinal = Utilidades.formatearCantidadVista(restante);
            }

            boolean datosGrupo = true;
            try {
                datosGrupo = (boolean) instancias.getSql().getDatosGrupo(nodo.getGrupo())[1];
            } catch (Exception e) {
                datosGrupo = true;
            }

            String grupo = "";
            if (nodo.getGrupo() != null) {
                grupo = nodo.getGrupo();
            }

            String detalle = detalleMensualidad.isEmpty()
                    ? DescripcionDetalle.describir(tipoProducto, imei, lote, talla, color, temp, fechaVence)
                    : detalleMensualidad;
            String preparacion = "";

            if (TipoProducto.PRODUCTO_DISENADO.getValue().equals(nodo.getUsuario())) {
                productosDisenados.add(nodo.getIdSistema());
            }

            modeloPro.addRow(new Object[]{
                codigoProducto,
                descripcion,
                big.setMoneda(listaPrecio),
                Utilidades.formatearCantidadVista(cantidad),
                big.setMoneda(listaPrecio),
                "0",
                "0",
                big.setMoneda(big.getBigDecimal(nodo.getIva())).replace(this.simbolo + " ", ""),
                this.simbolo + " 0",
                big.setMoneda(listaPrecio),
                nodo.getUbicacion1(),
                nodo.getReferencia(),
                pluProducto,
                Utilidades.formatearCantidadVista(big.getBigDecimal(cantidadPlu).multiply(cantidad)),
                this.simbolo + " 0",
                "",
                "PENDIENTE",
                this.simbolo + " 0", datosGrupo, this.simbolo + " 0",
                this.simbolo + " 0", preparacion, "SinIconoBorrar", big.setMonedaExacta(big.getBigDecimal(nodo.getImpoconsumoVenta())).replace(this.simbolo + " ", ""), "", "", "",
                detalle, lote, idProductoDetallado, "Nuevo", "Sin-Permiso", nodo.getIdSistema(), big.setMoneda(big.getBigDecimal(aux)), grupo, nodo.getUnd(),
                nodo.getManejaInventario(), listaTexto, invActual, invFinal});
            txtCodigoProducto.setText("");

            tblProductos.scrollRectToVisible(tblProductos.getCellRect(tblProductos.getRowCount() - 1, 0, true));
            cargarTotales();

            tblProductos.setColumnSelectionInterval(0, 0);
            tblProductos.setRowSelectionInterval(modeloPro.getRowCount() - 1, modeloPro.getRowCount() - 1);

            if (!this.plu) {
                if (cmbListaPrecio.getSelectedIndex() > 0) {
                    cmbListas.setSelectedItem(cmbListaPrecio.getSelectedItem());
                    tblProductos.setValueAt(cmbListaPrecio.getSelectedItem(), tblProductos.getRowCount() - 1, 37);
                    tblProductos.setColumnSelectionInterval(37, 37);
                    tblProductos.setRowSelectionInterval(tblProductos.getRowCount() - 1, tblProductos.getRowCount() - 1);
                    cambiarListaCliente();
                }
            }
        }

        btnPasarACongelada.setVisible(esValidoParaPasarACongeladas());
        calcularTabla(modeloPro.getRowCount() - 1, false);
        txtCantidad.setText(DatosMaestra.getCantidadEstablecidaAlCargar());
        marcarFocoTabla();
    }

    private void marcarFocoTabla() {
        final int ultimaFila = tblProductos.getRowCount() - 1;
        if (ultimaFila < 0) {
            return;
        }

        boolean cantidadEditable = !esFilaSerialOImei(ultimaFila);
        boolean focoEnValor = DatosMaestra.getFocoDespuesDeCargarProducto().equals("Valor");
        if (DatosMaestra.isUsarLector() || (!focoEnValor && !cantidadEditable)) {
            tblProductos.setRowSelectionInterval(ultimaFila, ultimaFila);
            txtCodigoProducto.requestFocus();
        } else {
            int columna = focoEnValor ? 2 : 3;
            tblProductos.setColumnSelectionInterval(columna, columna);
            tblProductos.setRowSelectionInterval(ultimaFila, ultimaFila);
            tblProductos.editCellAt(ultimaFila, columna);
            tblProductos.transferFocus();
        }

        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                tblProductos.scrollRectToVisible(tblProductos.getCellRect(ultimaFila, 0, true));

                JScrollPane scrollPane = (JScrollPane) SwingUtilities.getAncestorOfClass(JScrollPane.class, tblProductos);
                if (scrollPane != null) {
                    JScrollBar barraVertical = scrollPane.getVerticalScrollBar();
                    barraVertical.setValue(barraVertical.getMaximum());
                }
            }
        });
    }

    private void mostrarCarteraYCupo(String idCliente, BigDecimal cartera, BigDecimal cupo) {
        List<String> datos = new ArrayList<>();
        if (cartera != null && cartera.signum() > 0) {
            datos.add("CARTERA: " + big.setMoneda(cartera));
        }
        if (cupo != null && cupo.signum() > 0) {
            datos.add("CUPO: " + big.setMoneda(cupo));
        }
        BigDecimal notaCredito = notaCreditoAFavor(idCliente);
        if (notaCredito.signum() > 0) {
            datos.add("NOTA CRÉDITO: " + big.setMoneda(notaCredito));
        }
        String texto = String.join("  |  ", datos);
        lbCupo.setToolTipText(texto.isEmpty() ? null : texto);
        lbCupo.setVisible(!texto.isEmpty());
        if (texto.isEmpty()) {
            lbCupo.setText("");
            return;
        }

        java.awt.FontMetrics medidas = lbCupo.getFontMetrics(lbCupo.getFont());
        String separador = "  |  ";
        List<String> lineas = new ArrayList<>();
        String linea = "";
        for (String dato : datos) {
            if (!linea.isEmpty() && medidas.stringWidth(linea + separador + dato) > ANCHO_MAXIMO_CUPO) {
                lineas.add(linea);
                linea = dato;
            } else {
                linea = linea.isEmpty() ? dato : linea + separador + dato;
            }
        }
        lineas.add(linea);

        lbCupo.setText(lineas.size() == 1 ? linea : "<html>" + String.join("<br>", lineas).replace("  ", "&nbsp;&nbsp;") + "</html>");
        lbCupo.revalidate();
    }

    private static final int ANCHO_MAXIMO_CUPO = 320;

    private BigDecimal notaCreditoAFavor(String idCliente) {
        BigDecimal total = BigDecimal.ZERO;
        try {
            for (Object[] nota : instancias.getSql().getNcCliente(idCliente)) {
                total = total.add(big.getBigDecimal(nota[0]));
            }
        } catch (Exception e) {
            return BigDecimal.ZERO;
        }
        return total;
    }

    public void actualizarVistaConsecutivo() {
        if (instancias.getConfiguraciones().isRestaurante()
                && (this.tipoProceso.equals(TipoDocumento.PEDIDO.getValor()) || this.tipoProceso.equals(TipoDocumento.FACTURACION.getValor()))) {

            if (DatosMaestra.isTurnoActivo()) {
                lbOtroConsecutivo.setText("Turno");
                lbOtroConsecutivo.setVisible(true);
                txtTurno.setVisible(true);
                txtTurno.setEnabled(false);
                txtTurno.setText(DatosMaestra.getNumeroTurno());
            } else {
                lbOtroConsecutivo.setVisible(false);
                txtTurno.setVisible(false);
            }

        } else if (this.tipoProceso.equals(TipoDocumento.FACTURACION.getValor()) && DatosMaestra.isConsecutivoAdicional()) {
            lbOtroConsecutivo.setText("Otro Consecutivo:");
            txtTurno.setVisible(true);
            lbOtroConsecutivo.setVisible(true);
            txtTurno.setEnabled(true);
        } else {
            txtTurno.setVisible(false);
            lbOtroConsecutivo.setVisible(false);
        }
    }

    public void cargarProductos1(Object[][] productos) {
        String cantEstablecida = txtCantidad.getText();

        for (int i = 0; i < productos.length; i++) {
            ModeloProducto nodo = daoProducto.obtenerDatosProducto(productos[i][0].toString(), Bodegas.predeterminada());

            String codigo = productos[i][0].toString();
            String cantidad = productos[i][1].toString();
            if (cantidad.equals("0")) {
                cantidad = cantEstablecida;
            }

            this.plu = true;
            if (nodo.getUsuario().equals("ADMIN")) {
                cargarProducto(codigo, Utilidades.convertirBigDecimal(cantidad), 1, "", "", "", true, "", "", "", "", "");
            } else {
                for (int j = 0; j < Integer.parseInt(cantidad); j++) {
                    cargarProducto(codigo, BigDecimal.ONE, 1, "", "", "", true, "", "", "", "", "");
                }
            }
        }

        tblProductos.removeEditor();
        marcarFocoTabla();
    }

    public void calcularTablaPreVentaValores() {
        int q = tblProductos.getRowCount();
        for (int i = 0; i < q; i++) {
            calcularTabla(i, false);
        }
    }

    public static void main(String[] args) {
        BigDecimal aux;
        aux = big.getBigDecimal("-154.5");
    }

    public String generarFacturaExterior(String cliente, Object[][] productos, String diasPlazo, boolean devueltaSino, String lote, String mes) {
        limpiar(true);
        txtNit.setText(cliente);
        cargarCliente(cliente);
        txtDiasPlazo.setText(diasPlazo);
        calcularDiasPlazo(null);

        loteGeneral = lote;

        for (Object[] producto : productos) {
            cargarProducto((String) producto[0], BigDecimal.ONE, 1, "", "", "", true, "", "", "", "", "");
        }

        for (int i = 0; i < tblProductos.getRowCount(); i++) {
            System.out.println("fdfdf: " + big.setMonedaExacta(big.getBigDecimal(productos[i][1])));
            tblProductos.setValueAt(big.setMonedaExacta(big.getBigDecimal(productos[i][1])), i, 2);
            KeyEvent x = new KeyEvent(this, WIDTH, WIDTH, WIDTH, KeyEvent.VK_ENTER);
            tblProductosKeyReleased(x);
        }

        cargarTotales();
        VistaInformacionAdicional devuelta = new VistaInformacionAdicional(null, false, big.getBigDecimal("0"), null, cliente, big.getBigDecimal("0"));

        if (devueltaSino) {
            devuelta = null;
        }

        cmbMes.setSelectedItem(mes);
        saltarPasosFactura = true;

        String fact = "CCOBRO-" + (String) instancias.getSql().getNumConsecutivo("CCOBRO")[0];
        btnGuardarActionPerformed(null);
        return fact;
    }

    public void ventanaPlacas1(String placa, String idSistemaCliente) {
        VistaBuscadorCatalogo buscar = BuscadoresCatalogo.placas(instancias.getMenu(), true, idSistemaCliente, true);
        buscar.setLocationRelativeTo(null);
        instancias.setCampoActual(txtPlaca);
        txtPlaca.requestFocus();
        buscar.noEncontrado(placa);
        buscar.setVisible(true);
    }

    public void cargarClienteYProducto(String cliente, String[][] producto) {
//        btnLimpiarActionPerformed(null);

        txtRtf.setText(this.simbolo + " 0");
        txtRiva.setText(this.simbolo + " 0");
        cmbRtf.setSelectedIndex(0);
        chkReteIva.setSelected(false);
        txtObservaciones.setText("");
        txtPorcentaje.setText("");
        txtPlaca.setText("");
        btnModificar.setEnabled(false);
        btnGuardar.setEnabled(true);
        int i, j = tblProductos.getRowCount();

        for (i = 0; i < j; i++) {
            modeloPro.removeRow(0);
        }
        productosDisenados.clear();
        txtSubTotal.setText(this.simbolo + " 0");
        txtTotal.setText("Total: " + this.simbolo + " 0");
        txtTotalIva.setText(this.simbolo + " 0");
        txtTotalDescuentos.setText(this.simbolo + " 0");
        reiniciarClienteCargado();
        txtNit.setText("");
        txtNombre.setText("");
        txtDiasPlazo.setText("");
        txtVencimiento.setText(txtFechaFactura.getText());

        int fila = 0;
        for (int ser = 0; ser < tblComprobantes.getRowCount(); ser++) {
            if ((Boolean) tblComprobantes.getValueAt(ser, 2)) {
                fila = ser;
            }
        }

        actualizarConsecutivo(fila);

        activarCampos(true);
        txtNit.setText(cliente);
        cargarCliente(cliente);
        cargarProducto(producto[0][0], Utilidades.convertirBigDecimal(producto[0][1]), 1, "", "", "", true, "", "", "", "", "");
    }

    public void cargarDescuento(Integer fila, BigDecimal porcentajeDescuento, BigDecimal descuento, String descripcionDescuento) {
        if (null == porcentajeDescuento && null == descuento) {
            for (int i = 0; i < tblProductos.getRowCount(); i++) {
                tblProductos.setValueAt(0, i, 5);
                tblProductos.setValueAt("$ 0", i, 6);
                tblProductos.setValueAt("", i, 31);
                calcularTabla(i, false);
            }

            DESCUENTO_GENERAL_CARGADO = false;
        } else {
            if (null != fila) {
                if (null == porcentajeDescuento) {
                    tblProductos.setValueAt(descuento, fila, 6);
                } else {
                    tblProductos.setValueAt(porcentajeDescuento, fila, 5);
                }

                tblProductos.setValueAt(descripcionDescuento, fila, 31);
                calcularTabla(fila, false);
            } else {
                // Descuento general: el permiso se pide una sola vez para todos los
                // productos (si no, calcularTabla lo pediría en cada fila).
                String permiso = autorizarDescuentoGeneral(porcentajeDescuento);
                if (permiso == null) {
                    cargarDescuento(null, null, null, null);
                    return;
                }

                String descripcionConPermiso = permiso.isEmpty() ? descripcionDescuento : descripcionDescuento + "///" + permiso;
                for (int i = 0; i < tblProductos.getRowCount(); i++) {
                    tblProductos.setValueAt(porcentajeDescuento, i, 5);
                    tblProductos.setValueAt(descripcionConPermiso, i, 31);
                    calcularTabla(i, false);
                }

                DESCUENTO_GENERAL_CARGADO = true;
            }
        }
    }

    /**
     * Pide (una vez) el permiso para un descuento general mayor al máximo
     * permitido.
     *
     * @return "" si no se necesita permiso, el número de permiso si se
     * autorizó, o null si se negó o se canceló.
     */
    private String autorizarDescuentoGeneral(BigDecimal porcentajeDescuento) {
        if (instancias.getUsuario().equals("ADMIN") || porcentajeDescuento == null
                || porcentajeDescuento.compareTo(DatosMaestra.getDescuentoMaximoPermitido()) <= 0) {
            return "";
        }

        solicitudPermiso = false;
        AccionesPermisos accion = new AccionesPermisos(false, true, false);
        VistaSolicitarPermisos permisos = new VistaSolicitarPermisos(null, this.tipoProceso, accion,
                big.setNumero(porcentajeDescuento), DatosMaestra.getDescuentoMaximoPermitido());
        permisos.setLocationRelativeTo(null);
        permisos.setVistaOrigen(this);
        permisos.setVisible(true);

        boolean autorizado = solicitudPermiso;
        solicitudPermiso = false;
        return autorizado ? permisoNumero : null;
    }

    private void agregarAdicionesATabla(String idBodega) {

        for (int i = 0; i < tblProductos.getRowCount(); i++) {
            ModeloProducto nodo = daoProducto.obtenerDatosProducto(tblProductos.getValueAt(i, 32).toString(), idBodega);
            BigDecimal cantidadProducto = Utilidades.convertirBigDecimal(tblProductos.getValueAt(i, 13).toString());

            if (nodo.getUsuario().equals("FACTURA")) {
                String opciones = "";

                try {
                    opciones = tblProductos.getValueAt(i, 21).toString().split("; ")[1];
                } catch (Exception e) {
                }

                if (!opciones.equals("")) {
                    for (OpcionPreparacion opcion : ParserPreparacion.opcionesDeSegmento(opciones)) {
                        if (opcion.esAdicion()) {
                            String codigo = opcion.getCodigo();
                            BigDecimal cantidad = opcion.getCantidad();
                            String estado = opcion.getEstado();
                            BigDecimal cantidadTotal = cantidadProducto.multiply(cantidad);

                            if (estado.equals(" true")) {
                                ModeloProducto nodo1 = daoProducto.obtenerDatosProducto(codigo, idBodega);

                                if (nodo1.getGrupo() != null) {
                                    if (nodo1.getGrupo().equals("GRP-02")) {
                                        cargarProducto(codigo, cantidadTotal, 1, "", "", "", false, "", "", "", "", "");
                                        tblProductos.setValueAt("PRODUCTO-AGREGADO", tblProductos.getRowCount() - 1, 31);
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    private String descripcionPlu(ModeloProducto nodo, int fila) {
        int plu = ModeloListaPrecio.LISTA_PRINCIPAL;
        try {
            plu = Integer.parseInt(String.valueOf(tblProductos.getValueAt(fila, 12)).trim());
        } catch (NumberFormatException e) {
            plu = ModeloListaPrecio.LISTA_PRINCIPAL;
        }
        return daoProducto.obtenerDatosPluProducto(nodo, plu).getDescripcion();
    }

    private BigDecimal porcentajeImpuesto(int fila, int columna) {
        return big.getMoneda(String.valueOf(tblProductos.getValueAt(fila, columna))).divide(BigDecimal.valueOf(100));
    }

    private BigDecimal factorImpuestosIncluidos(int fila) {
        BigDecimal factor = BigDecimal.ONE;
        if (DatosMaestra.isPrecioVentaConIva()) {
            factor = factor.add(porcentajeImpuesto(fila, Constantes.COLUMNA_PORCENTAJE_IVA));
        }
        if (DatosMaestra.isPrecioVentaConImpoconsumo()) {
            factor = factor.add(porcentajeImpuesto(fila, Constantes.COLUMNA_PORCENTAJE_IMPOCONSUMO));
        }
        return factor;
    }

    private BigDecimal descuentoSinImpuestos(int fila) {
        BigDecimal descuento = big.getMoneda(String.valueOf(tblProductos.getValueAt(fila, 6)));
        return descuento.divide(factorImpuestosIncluidos(fila), 2, RoundingMode.HALF_UP);
    }

    private BigDecimal descuentosSinImpuestos() {
        BigDecimal total = BigDecimal.ZERO;
        for (int i = 0; i < tblProductos.getRowCount(); i++) {
            total = total.add(descuentoSinImpuestos(i));
        }
        return total;
    }

    private void calcularTabla(int fila, boolean mostrarAlerta) {

        String idBodega = Bodegas.predeterminada();
        ModeloProducto nodo = daoProducto.obtenerDatosProducto(tblProductos.getValueAt(fila, 32).toString(), idBodega);

        BigDecimal copago = big.getMoneda(String.valueOf(tblProductos.getValueAt(fila, 17)));
        BigDecimal cantidad = Utilidades.convertirBigDecimal(obtenerValorTabla(fila, 3).replace(".", "").replace(",", "."));
        BigDecimal valorDescuento = big.getMoneda(String.valueOf(tblProductos.getValueAt(fila, 6)));
        BigDecimal valorUnitario = big.getMoneda(String.valueOf(tblProductos.getValueAt(fila, 2)));
        BigDecimal subtotal = valorUnitario.multiply(cantidad);

        tblProductos.setValueAt(big.setMonedaExacta(valorDescuento), fila, 6);

        BigDecimal total, compra, utilidadMax, utilidadMin;

        String listaPrecio = tblProductos.getValueAt(fila, 37).toString();
        if (!DatosMaestra.isModificarPrecio()) {
            BigDecimal valorReal = funcionalidadVentas.revisarPrecioProducto(listaPrecio, valorUnitario, nodo);
            tblProductos.setValueAt(big.setMoneda(valorReal), fila, 2);
        }

        if (!DatosMaestra.isModificarNombre()) {
            tblProductos.setValueAt(descripcionPlu(nodo, fila), fila, 1);
        }

        BigDecimal descuento = validarDescuentoTabla(fila, subtotal, mostrarAlerta);

        BigDecimal porcentajeIva = porcentajeImpuesto(fila, Constantes.COLUMNA_PORCENTAJE_IVA);
        BigDecimal porcentajeImpoconsumo = porcentajeImpuesto(fila, Constantes.COLUMNA_PORCENTAJE_IMPOCONSUMO);
        BigDecimal factorIncluido = factorImpuestosIncluidos(fila);

        BigDecimal baseSinDescuento = subtotal.divide(factorIncluido, 2, RoundingMode.HALF_UP);
        BigDecimal descuentoMostrado = big.getMoneda(big.setMonedaExacta(descuento));
        BigDecimal descuentoBase = descuentoMostrado.divide(factorIncluido, 2, RoundingMode.HALF_UP);

        BigDecimal valorConImpuestosIncluidos = subtotal.subtract(descuentoMostrado);
        subtotal = baseSinDescuento.subtract(descuentoBase);
        BigDecimal totalIva = subtotal.multiply(porcentajeIva).setScale(2, RoundingMode.HALF_UP);
        BigDecimal totalImpoconsumo = subtotal.multiply(porcentajeImpoconsumo).setScale(2, RoundingMode.HALF_UP);
        boolean impoconsumoIncluido = DatosMaestra.isPrecioVentaConImpoconsumo() && porcentajeImpoconsumo.signum() > 0;
        boolean ivaIncluido = DatosMaestra.isPrecioVentaConIva() && porcentajeIva.signum() > 0;
        BigDecimal impuestosIncluidos = valorConImpuestosIncluidos.subtract(subtotal);
        if (impoconsumoIncluido) {
            totalImpoconsumo = impuestosIncluidos.subtract(ivaIncluido ? totalIva : BigDecimal.ZERO);
        } else if (ivaIncluido) {
            totalIva = impuestosIncluidos.subtract(DatosMaestra.isPrecioVentaConImpoconsumo() ? totalImpoconsumo : BigDecimal.ZERO);
        }
        total = subtotal.add(totalIva).add(totalImpoconsumo);

        if (rdTipoNormal.isSelected()) {
            if (!copago.equals(big.getBigDecimal("0"))) {
                total = subtotal.subtract(copago);
            }
        } else {
            if (!copago.equals(big.getBigDecimal("0"))) {
                total = copago;
                valorUnitario = big.getBigDecimal("0");
                subtotal = big.getBigDecimal("0");
            }
        }

        tblProductos.setValueAt(big.setMoneda(valorUnitario), fila, 2);
        tblProductos.setValueAt(big.setMoneda(subtotal), fila, 4);
        tblProductos.setValueAt(big.setMoneda(totalIva), fila, 33);
        tblProductos.setValueAt(big.setMoneda(totalImpoconsumo), fila, 8);
        tblProductos.setValueAt(big.setMoneda(total), fila, 9);
        tblProductos.setValueAt(big.setMonedaExacta(descuento), fila, 6);
        tblProductos.setValueAt(big.setMoneda(copago), fila, 17);

        ModeloListaPrecio listaPlu = nodo.getLista(Integer.parseInt(tblProductos.getValueAt(fila, 12).toString()));
        tblProductos.setValueAt(listaPlu == null ? cantidad : Utilidades.formatearCantidad(cantidad.multiply(listaPlu.getCantidad())), fila, 13);

        tblProductos.setValueAt(Utilidades.formatearCantidadVista(cantidad), fila, 3);

        BigDecimal costo = BigDecimal.ZERO;
        try {
            UltimoPonderado ultimoPonderado = servicioActualizacionPonderado.obtenerUltimoPonderado(nodo.getIdSistema());
            costo = ultimoPonderado.getNuevoPonderado();
        } catch (SQLException ex) {
            Logger.getLogger(VistaInventarioInicial.class.getName()).log(Level.SEVERE, null, ex);
            ControladorAlertas.alert("No se pudo consultar el último ponderado del producto");
        }

        BigDecimal utilidad, valorUnidad;
        valorUnidad = big.getMoneda(tblProductos.getValueAt(fila, 4).toString()).divide(big.getBigDecimal(tblProductos.getValueAt(fila, 13)), 2, RoundingMode.HALF_UP);

        utilidad = valorUnidad.subtract(costo);
        utilidad = utilidad.multiply(Utilidades.convertirBigDecimal(tblProductos.getValueAt(fila, 3).toString()));
        tblProductos.setValueAt(big.setMoneda(utilidad), fila, 14);

        compra = costo;

        utilidadMin = (compra.multiply(big.getBigDecimal(nodo.getMinima())).divide(new BigDecimal("100"))).add(compra).setScale(0, BigDecimal.ROUND_HALF_DOWN);
        utilidadMax = (compra.multiply(big.getBigDecimal(nodo.getMaxima())).divide(new BigDecimal("100"))).add(compra).setScale(0, BigDecimal.ROUND_HALF_DOWN);

        if (valorUnitario.compareTo(utilidadMin) == -1) {
            tblProductos.setValueAt("ERROR1", fila, 15);
        } else if (valorUnitario.compareTo(utilidadMax) == 1) {
            tblProductos.setValueAt("ERROR2", fila, 15);
        } else {
            tblProductos.setValueAt("OK", fila, 15);
        }

        actualizarInventarioTabla(fila);
        cargarTotales();
    }

    private ModeloFacturacionElectronica crearModeloFacturacionEletronica(String factura, String consecutivo, ModeloContacto datosCliente) {

        boolean notaDebito = esNotaDebito();
        ModeloFacturacionElectronica modeloFacturacionElectronica = new ModeloFacturacionElectronica();

        if (notaDebito) {
            modeloFacturacionElectronica.setDsPrefijo(obtenerPrefijoNotaDebito());
        } else {
            modeloFacturacionElectronica.setDsPrefijo(obtenerPrefijoFactura());
        }
        modeloFacturacionElectronica.setDsNumeroFactura(consecutivo);

        modeloFacturacionElectronica.setDsVendedor(vendedorSeleccionado());
        modeloFacturacionElectronica.setFechaEmision(metodos.fecha4(metodosGenerales.fecha()) + " " + metodosGenerales.fechaHora().split(" ")[1]);
        modeloFacturacionElectronica.setFechaVencimiento(metodos.fecha4(txtVencimiento.getText()));

        if (!documentosElectronicos.construirDatosCliente(modeloFacturacionElectronica, datosCliente)) {
            return null;
        }

        if (notaDebito) {
            modeloFacturacionElectronica.setIdentificacionAdquiriente(datosCliente.getId());
        }

        modeloFacturacionElectronica.setSnDistribucionFisica("N");

        BigDecimal total = big.getMoneda(txtTotal.getText().replace("Total: ", "")).add(instancias.getTotalPropina());
        modeloFacturacionElectronica.setValorNeto(total);
        modeloFacturacionElectronica.setDsObservacion(txtObservaciones.getText());
        modeloFacturacionElectronica.setTipoDocumentoElectronico(notaDebito ? "NOTA_DEBITO" : "VENTA");

        BigDecimal subtotal = big.getMoneda(txtSubTotal.getText()).add(instancias.getTotalPropina());
        BigDecimal porcentajeIva = big.getMoneda(txtTotalIva.getText()).divide(subtotal, 2, BigDecimal.ROUND_HALF_UP).multiply(big.getBigDecimal(100));
        modeloFacturacionElectronica.setPorcentajeIva(porcentajeIva);

        BigDecimal porcentajeConsumo = big.getMoneda(txtTotalImpoconsumo.getText()).divide(subtotal, 2, BigDecimal.ROUND_HALF_UP).multiply(big.getBigDecimal(100));
        modeloFacturacionElectronica.setPorcentajeConsumo(porcentajeConsumo);

        modeloFacturacionElectronica.setDsPorcentajeReteFuente(obtenerPorcentajeRetencionFuente());
        modeloFacturacionElectronica.setDsRetencionFuente(obtenerRetencionFuente(subtotal));
        modeloFacturacionElectronica.setDsPorcentajeReteIva(chkReteIva.isSelected() ? big.getBigDecimal(15) : BigDecimal.ZERO);
        modeloFacturacionElectronica.setDsRetencionIva(big.getMoneda(txtRiva.getText()));

        BigDecimal descuentosNetos = descuentosSinImpuestos();
        BigDecimal porcentajeDescuento = descuentosNetos.divide(subtotal, 2, BigDecimal.ROUND_HALF_UP).multiply(big.getBigDecimal(100));
        modeloFacturacionElectronica.setDsPorcentajeDescuento(porcentajeDescuento);
        modeloFacturacionElectronica.setDsDescuento(descuentosNetos);

        BigDecimal valorBaseImponible = BigDecimal.ZERO;
        for (int i = 0; i < tblProductos.getRowCount(); i++) {
            if (Integer.parseInt(tblProductos.getValueAt(i, Constantes.COLUMNA_PORCENTAJE_IVA).toString()) > 0
                    || Integer.parseInt(tblProductos.getValueAt(i, Constantes.COLUMNA_PORCENTAJE_IMPOCONSUMO).toString()) > 0) {
                valorBaseImponible = valorBaseImponible.add(big.getMoneda(tblProductos.getValueAt(i, Constantes.COLUMNA_SUBTOTAL).toString()));
            }
        }

        modeloFacturacionElectronica.setValorBaseImponible(valorBaseImponible);
        modeloFacturacionElectronica.setValorBrutoMasTributos(total.add(descuentosNetos));
        modeloFacturacionElectronica.setDescuentoTotal(descuentosNetos);
        modeloFacturacionElectronica.setCargoTotal(BigDecimal.ZERO);
        modeloFacturacionElectronica.setAnticipoTotal(BigDecimal.ZERO);
        modeloFacturacionElectronica.setValorTotalImpuestoConsumo(big.getMoneda(txtTotalImpoconsumo.getText()));
        modeloFacturacionElectronica.setMoneda("COP");
        modeloFacturacionElectronica.setValorBruto(subtotal.add(descuentosNetos));
        modeloFacturacionElectronica.setValorIva(big.getMoneda(txtTotalIva.getText()));

        if (notaDebito) {
            configurarNotaDebitoElectronica(modeloFacturacionElectronica);
        } else {
            String tipoOperacion = rdPos.isSelected() ? "POS" : "ESTANDAR";
            int tipoPlantilla = rdPos.isSelected() ? 2 : 1;
            modeloFacturacionElectronica.setTipoOperacion(tipoOperacion);
            modeloFacturacionElectronica.setCdTipoPlantilla(tipoPlantilla);
            modeloFacturacionElectronica.setDsResolucionDian(documentosElectronicos.obtenerResolucionDocumento(tblComprobantes));
        }

        modeloFacturacionElectronica.setVersionDian("2");
        modeloFacturacionElectronica.setResponsabilidadesFiscales(DatosMaestra.getResponsabilidadesFiscales());

        ModeloDescuentos[] resultadosDescuentos = obtenerDescuentosFactura(modeloFacturacionElectronica.getDescuentoTotal());
        modeloFacturacionElectronica.setDescuentosFactura(resultadosDescuentos);

        Object[] informacionDePagos = obtenerInformacionDePagos(factura);
        modeloFacturacionElectronica.setFormaPago(informacionDePagos[0].toString());
        modeloFacturacionElectronica.setMedioPago(informacionDePagos[1].toString());
        modeloFacturacionElectronica.setFechaVencimientoPago(informacionDePagos[2].toString());
        modeloFacturacionElectronica.setIdPago(informacionDePagos[3].toString());

        if (!notaDebito && rdPos.isSelected()) {
            Terminal datosTerminal = daoInicioSesion.obtenerTerminal(Constantes.obtenerIdTerminal());
            modeloFacturacionElectronica.setPlacaCaja(datosTerminal != null ? datosTerminal.getTerminal() : instancias.getTerminal());
            modeloFacturacionElectronica.setUbicacionCaja(DatosMaestra.getCiudadEmpresa());
            modeloFacturacionElectronica.setCajero(instancias.getUsuarioLog().getNombre());
            modeloFacturacionElectronica.setTipoCaja("Sitio");
        }

        ModeloDetalleImpuestos resultadosImpuestos = obtenerImpuestosFacturas(obtenerPorcentajeRetencionFuente());
        modeloFacturacionElectronica.setImpuestosFactura(resultadosImpuestos);

        ModeloDetalleProductos[] detalleProductos = obtenerDetalleProductos(factura);
        modeloFacturacionElectronica.setDetalleProductos(detalleProductos);

        return modeloFacturacionElectronica;
    }

    private String codigoProductoElectronico(int fila) {
        Object codigo = tblProductos.getValueAt(fila, Constantes.COLUMNA_CODIGO_PRODUCTO);
        if (codigo != null && !codigo.toString().trim().isEmpty()) {
            return codigo.toString().trim();
        }
        return tblProductos.getValueAt(fila, Constantes.COLUMNA_ID_SISTEMA).toString();
    }

    private ModeloDetalleProductos[] obtenerDetalleProductos(String factura) {

        List<ModeloDetalleProductos> lineas = new ArrayList<>();

        for (int i = 0; i < tblProductos.getRowCount(); i++) {
            ModeloDetalleProductos modeloIndividual = new ModeloDetalleProductos();
            modeloIndividual.setNumeroFactura(factura);
            modeloIndividual.setCodigoArticulo(codigoProductoElectronico(i));
            modeloIndividual.setEstandarProducto("UNSPSC");
            modeloIndividual.setDescripcionArticulo(tblProductos.getValueAt(i, Constantes.COLUMNA_DESCRIPCION_PRODUCTO).toString());
            modeloIndividual.setPorcentajeIva(big.getBigDecimal(tblProductos.getValueAt(i, Constantes.COLUMNA_PORCENTAJE_IVA).toString()));
            modeloIndividual.setPorcentajeConsumo(big.getBigDecimal(tblProductos.getValueAt(i, Constantes.COLUMNA_PORCENTAJE_IMPOCONSUMO).toString()));
            modeloIndividual.setCantidad(tblProductos.getValueAt(i, Constantes.COLUMNA_CANTIDAD).toString());
            modeloIndividual.setPrecioUnitario(big.getMoneda(tblProductos.getValueAt(i, Constantes.COLUMNA_VALOR_PRODUCTO).toString()));
            modeloIndividual.setValorTotalArticulo(big.getMoneda(tblProductos.getValueAt(i, 9).toString()));

            BigDecimal totalIva = big.getMoneda(tblProductos.getValueAt(i, Constantes.COLUMNA_VALOR_IVA).toString());
            BigDecimal totalImpoconsumo = big.getMoneda(tblProductos.getValueAt(i, 8).toString());
            modeloIndividual.setValorIva(totalIva);
            modeloIndividual.setValorConsumo(totalImpoconsumo);
            modeloIndividual.setUnidadMedida(tblProductos.getValueAt(i, Constantes.COLUMNA_UNIDAD_MEDIDA).toString());

            BigDecimal valorTotalBruto = big.getMoneda(tblProductos.getValueAt(i, Constantes.COLUMNA_SUBTOTAL).toString()).add(descuentoSinImpuestos(i));
            modeloIndividual.setValorTotalBruto(valorTotalBruto);
            modeloIndividual.setUnidadesEmpaque(big.getBigDecimal(tblProductos.getValueAt(i, 13)).divide(big.getBigDecimal(tblProductos.getValueAt(i, 3)), 2, RoundingMode.HALF_UP));
            modeloIndividual.setValorTotalImpuestosRetenciones(big.getMoneda(tblProductos.getValueAt(i, 8).toString()).add(big.getMoneda(tblProductos.getValueAt(i, 33).toString())));
            modeloIndividual.setCodigoVendedor(instancias.getSql().getIdEmpleado(vendedorSeleccionado()));
            modeloIndividual.setObservacionDetalle(tblProductos.getValueAt(i, 27).toString());

            ModeloDescuentos[] resultadosDescuentos = obtenerDescuentosProducto(modeloIndividual, i);
            modeloIndividual.setDescuentoProducto(resultadosDescuentos);

            Object[][] impuestosProducto = obtenerImpuestosPorProducto(modeloIndividual, i);
            modeloIndividual.setImpuestosProducto(impuestosProducto);

            lineas.add(modeloIndividual);
        }

        if (instancias.getConfiguraciones().isRestaurante() || DatosMaestra.isCombinarProductos()) {
            lineas = CombinadorDetalleElectronico.combinar(lineas);
        }

        if (instancias.getTotalPropina().compareTo(BigDecimal.ZERO) > 0) {
            lineas.add(obtenerProductoPropina(factura));
        }

        return lineas.toArray(new ModeloDetalleProductos[0]);
    }

    private ModeloDetalleProductos obtenerProductoPropina(String factura) {
        ModeloDetalleProductos modeloIndividual = new ModeloDetalleProductos();
        modeloIndividual.setNumeroFactura(factura);
        modeloIndividual.setCodigoArticulo("PROPINA");
        modeloIndividual.setEstandarProducto("UNSPSC");
        modeloIndividual.setDescripcionArticulo("PROPINA");
        modeloIndividual.setPorcentajeIva(BigDecimal.ZERO);
        modeloIndividual.setPorcentajeConsumo(BigDecimal.ZERO);
        modeloIndividual.setCantidad("1");
        modeloIndividual.setPrecioUnitario(instancias.getTotalPropina());
        modeloIndividual.setValorTotalArticulo(instancias.getTotalPropina());
        modeloIndividual.setValorIva(BigDecimal.ZERO);
        modeloIndividual.setValorConsumo(BigDecimal.ZERO);
        modeloIndividual.setUnidadMedida("UNIDAD");
        modeloIndividual.setValorTotalBruto(instancias.getTotalPropina());
        modeloIndividual.setValorTotalImpuestosRetenciones(instancias.getTotalPropina());
        modeloIndividual.setCodigoVendedor(instancias.getSql().getIdEmpleado(vendedorSeleccionado()));
        modeloIndividual.setObservacionDetalle("");

        ModeloDescuentos[] descuentoProducto = new ModeloDescuentos[0];
        modeloIndividual.setDescuentoProducto(descuentoProducto);

        Object[][] impuestosProducto = new Object[0][4];
        modeloIndividual.setImpuestosProducto(impuestosProducto);

        return modeloIndividual;
    }

    private ModeloDescuentos[] obtenerDescuentosProducto(ModeloDetalleProductos informacionProducto, int filaProducto) {

        String codigoDescuento = "", descripcionDescuento = "";
        if (!"".equals(tblProductos.getValueAt(filaProducto, 31).toString())) {
            codigoDescuento = tblProductos.getValueAt(filaProducto, 31).toString().split("///")[0];
            try {
                descripcionDescuento = tblProductos.getValueAt(filaProducto, 31).toString().split("///")[1];
            } catch (Exception e) {
            }
        }

        BigDecimal descuentoProducto = descuentoSinImpuestos(filaProducto);
        BigDecimal valorBase = big.getMoneda(tblProductos.getValueAt(filaProducto, Constantes.COLUMNA_SUBTOTAL).toString()).add(descuentoProducto);
        ModeloDescuentos[] informacionDescuentos = new ModeloDescuentos[1];

        if (descuentoProducto.compareTo(BigDecimal.ZERO) > 0 && valorBase.compareTo(BigDecimal.ZERO) > 0) {
            ModeloDescuentos modeloDescuento = new ModeloDescuentos();
            modeloDescuento.setTipo(false);
            modeloDescuento.setRazonDescuento(descripcionDescuento);
            modeloDescuento.setValorDescuento(formatoDosDecimales.format(descuentoProducto).replace(",", "."));
            modeloDescuento.setValorBase(formatoDosDecimales.format(valorBase).replace(",", "."));

            BigDecimal porcentajeDescuento = descuentoProducto.multiply(big.getBigDecimal(100)).divide(valorBase, 2, RoundingMode.HALF_UP);
            modeloDescuento.setPorcentaje(formatoDosDecimales.format(porcentajeDescuento).replace(",", "."));
            modeloDescuento.setCodigoDescuento(codigoDescuento);
            informacionDescuentos[0] = modeloDescuento;
        }

        return informacionDescuentos;
    }

    private ModeloDescuentos[] obtenerDescuentosFactura(BigDecimal descuentosDocumento) {

        String codigoDescuento = "", descripcionDescuento = "";
        for (int i = 0; i < tblProductos.getRowCount(); i++) {
            if (!"Sin-Permiso".equals(tblProductos.getValueAt(i, 31).toString())) {
                codigoDescuento = tblProductos.getValueAt(i, 31).toString().split("///")[0];
                try {
                    descripcionDescuento = tblProductos.getValueAt(i, 31).toString().split("///")[1];
                } catch (Exception e) {
                }
            }
        }

        BigDecimal subtotal = big.getMoneda(txtSubTotal.getText()).add(instancias.getTotalPropina());
        BigDecimal valorBase = descuentosSinImpuestos().add(subtotal);
        ModeloDescuentos[] informacionDescuentos = new ModeloDescuentos[1];

        if (descuentosDocumento.compareTo(BigDecimal.ZERO) > 0) {
            ModeloDescuentos modeloDescuento = new ModeloDescuentos();
            modeloDescuento.setTipo(false);
            modeloDescuento.setRazonDescuento(descripcionDescuento);
            modeloDescuento.setValorDescuento(formatoDosDecimales.format(descuentosDocumento).replace(",", "."));
            modeloDescuento.setValorBase(formatoDosDecimales.format(valorBase).replace(",", "."));

            BigDecimal porcentajeDescuento = descuentosDocumento.multiply(big.getBigDecimal(100)).divide(valorBase, 0, RoundingMode.HALF_UP);
            modeloDescuento.setPorcentaje(formatoDosDecimales.format(porcentajeDescuento).replace(",", "."));
            modeloDescuento.setCodigoDescuento(codigoDescuento);
            informacionDescuentos[0] = modeloDescuento;
        }

        return informacionDescuentos;
    }

    private Object[][] obtenerImpuestosPorProducto(ModeloDetalleProductos detalleProducto, int filaProducto) {

        int secuencia = 0;
        Object[][] informacionImpuestosFactura = new Object[2][4];
        BigDecimal baseProducto = big.getMoneda(tblProductos.getValueAt(filaProducto, 4).toString());

        if (detalleProducto.getValorIva().compareTo(BigDecimal.ZERO) > 0) {
            informacionImpuestosFactura[secuencia][0] = baseProducto;
            informacionImpuestosFactura[secuencia][1] = detalleProducto.getValorIva();
            informacionImpuestosFactura[secuencia][2] = formatoDosDecimales.format(detalleProducto.getPorcentajeIva()).replace(",", ".");
            informacionImpuestosFactura[secuencia][3] = "IVA";
            secuencia++;
        }

        if (detalleProducto.getValorConsumo().compareTo(BigDecimal.ZERO) > 0) {
            informacionImpuestosFactura[secuencia][0] = baseProducto;
            informacionImpuestosFactura[secuencia][1] = detalleProducto.getValorConsumo();
            informacionImpuestosFactura[secuencia][2] = formatoDosDecimales.format(detalleProducto.getPorcentajeConsumo()).replace(",", ".");
            informacionImpuestosFactura[secuencia][3] = "INC";
            secuencia++;
        }

        return informacionImpuestosFactura;
    }

    private ModeloDetalleImpuestos obtenerImpuestosFacturas(BigDecimal dsPorcentajeReteFuente) {

        List<Integer> ivas = new ArrayList<>();
        List<Integer> impoconsumos = new ArrayList<>();
        for (int i = 0; i < tblProductos.getRowCount(); i++) {
            int porcentajeIva = Integer.parseInt(tblProductos.getValueAt(i, Constantes.COLUMNA_PORCENTAJE_IVA).toString());
            int porcentajeConsumo = Integer.parseInt(tblProductos.getValueAt(i, Constantes.COLUMNA_PORCENTAJE_IMPOCONSUMO).toString());

            if (porcentajeIva != 0 && !ivas.contains(porcentajeIva)) {
                ivas.add(porcentajeIva);
            }

            if (porcentajeConsumo != 0 && !impoconsumos.contains(porcentajeConsumo)) {
                impoconsumos.add(porcentajeConsumo);
            }
        }

        Object[][] informacionImpuestoIva = new Object[ivas.size()][4];
        Object[][] informacionImpuestoImpoconsumo = new Object[impoconsumos.size()][4];
        Object[][] informacionReteIva = new Object[1][4];
        Object[][] informacionReteFuente = new Object[1][4];

        for (int i = 0; i < ivas.size(); i++) {
            BigDecimal subtotal = BigDecimal.ZERO;
            BigDecimal impuesto = BigDecimal.ZERO;
            for (int j = 0; j < tblProductos.getRowCount(); j++) {
                if (Integer.parseInt(tblProductos.getValueAt(j, Constantes.COLUMNA_PORCENTAJE_IVA).toString()) == ivas.get(i)) {
                    subtotal = subtotal.add(big.getMoneda(tblProductos.getValueAt(j, Constantes.COLUMNA_SUBTOTAL).toString()));
                    impuesto = impuesto.add(big.getMoneda(tblProductos.getValueAt(j, Constantes.COLUMNA_VALOR_IVA).toString()));
                }
            }

            informacionImpuestoIva[i][0] = subtotal;
            informacionImpuestoIva[i][1] = impuesto;
            informacionImpuestoIva[i][2] = formatoDosDecimales.format(ivas.get(i)).replace(",", ".");
            informacionImpuestoIva[i][3] = "IVA";
        }

        for (int i = 0; i < impoconsumos.size(); i++) {
            BigDecimal subtotal = BigDecimal.ZERO;
            BigDecimal impuesto = BigDecimal.ZERO;
            for (int j = 0; j < tblProductos.getRowCount(); j++) {
                if (Integer.parseInt(tblProductos.getValueAt(j, Constantes.COLUMNA_PORCENTAJE_IMPOCONSUMO).toString()) == impoconsumos.get(i)) {
                    subtotal = subtotal.add(big.getMoneda(tblProductos.getValueAt(j, Constantes.COLUMNA_SUBTOTAL).toString()));
                    impuesto = impuesto.add(big.getMoneda(tblProductos.getValueAt(j, Constantes.COLUMNA_VALOR_IMPOCONSUMO).toString()));
                }
            }

            informacionImpuestoImpoconsumo[i][0] = subtotal;
            informacionImpuestoImpoconsumo[i][1] = impuesto;
            informacionImpuestoImpoconsumo[i][2] = formatoDosDecimales.format(impoconsumos.get(i)).replace(",", ".");
            informacionImpuestoImpoconsumo[i][3] = "INC";
        }

        if (big.getMoneda(txtRiva.getText()).compareTo(BigDecimal.ZERO) > 0) {
            informacionReteIva[0][0] = big.getMoneda(txtTotalIva.getText());
            informacionReteIva[0][1] = big.getMoneda(txtRiva.getText());
            informacionReteIva[0][2] = "15.00";
            informacionReteIva[0][3] = "RETE_IVA";
        }

        if (big.getMoneda(txtRtf.getText()).compareTo(BigDecimal.ZERO) > 0) {
            BigDecimal subtotal = big.getMoneda(txtSubTotal.getText()).add(instancias.getTotalPropina());
            informacionReteFuente[0][0] = subtotal;
            informacionReteFuente[0][1] = obtenerRetencionFuente(subtotal);

            String porcentajeReteFuente = formatoDosDecimales.format(dsPorcentajeReteFuente).replace(",", ".");
            if (dsPorcentajeReteFuente.toString().startsWith("0")) {
                porcentajeReteFuente = "0" + formatoDosDecimales.format(dsPorcentajeReteFuente).replace(",", ".");
            }
            informacionReteFuente[0][2] = porcentajeReteFuente;
            informacionReteFuente[0][3] = "RETE_FUENTE";
        }

        ModeloDetalleImpuestos detalleImpuestos = new ModeloDetalleImpuestos();
        detalleImpuestos.setImpuestosIvas(informacionImpuestoIva);
        detalleImpuestos.setImpuestosImpoconsumo(informacionImpuestoImpoconsumo);
        detalleImpuestos.setImpuestosReteIva(informacionReteIva);
        detalleImpuestos.setImpuestosReteFuente(informacionReteFuente);
        return detalleImpuestos;
    }

    private Object[] obtenerInformacionDePagos(String numeroFactura) {
        String fechaVencimiento = metodos.fecha4(txtVencimiento.getText());
        String minutosFactura = metodosGenerales.hora().split(":")[0];
        String segundosFactura = metodosGenerales.hora().split(":")[1];

        if (minutosFactura.length() == 1) {
            minutosFactura = "0" + minutosFactura;
        }

        if (segundosFactura.length() == 1) {
            segundosFactura = "0" + segundosFactura;
        }

        Object[] informacionMetodosPagos = new Object[4];
        if (!txtFechaFactura.getText().equals(txtVencimiento.getText())) {
            informacionMetodosPagos[0] = "CREDITO";
            informacionMetodosPagos[1] = "CREDITO_ACH";
            informacionMetodosPagos[2] = fechaVencimiento + " " + minutosFactura + ":" + segundosFactura + ":00";
            informacionMetodosPagos[3] = "";
        } else {
            if (instancias.getEfectivoDevuelta().compareTo(BigDecimal.ZERO) > 0) {
                informacionMetodosPagos[0] = "CONTADO";
                informacionMetodosPagos[1] = "EFECTIVO";
                informacionMetodosPagos[2] = fechaVencimiento + " " + minutosFactura + ":" + segundosFactura + ":00";
                informacionMetodosPagos[3] = instancias.getSql().getIDPago(numeroFactura, "EFECTIVO");
            } else if (instancias.getChequeDevuelta().compareTo(BigDecimal.ZERO) > 0 && instancias.getEfectivoDevuelta().compareTo(BigDecimal.ZERO) == 0) {
                informacionMetodosPagos[0] = "CONTADO";
                informacionMetodosPagos[1] = "CHEQUE";
                informacionMetodosPagos[2] = fechaVencimiento + " " + minutosFactura + ":" + segundosFactura + ":00";
                informacionMetodosPagos[3] = instancias.getSql().getIDPago(numeroFactura, "CHEQUE");
            } else if (instancias.getTarjetaCredito().compareTo(BigDecimal.ZERO) > 0 && instancias.getEfectivoDevuelta().compareTo(BigDecimal.ZERO) == 0) {
                informacionMetodosPagos[0] = "CONTADO";
                informacionMetodosPagos[1] = "TARJETA_CREDITO";
                informacionMetodosPagos[2] = fechaVencimiento + " " + minutosFactura + ":" + segundosFactura + ":00";
                informacionMetodosPagos[3] = instancias.getSql().getIDPago(numeroFactura, "TARJETA_CREDITO");
            } else if (instancias.getTarjetaDevuelta().compareTo(BigDecimal.ZERO) > 0 && instancias.getEfectivoDevuelta().compareTo(BigDecimal.ZERO) == 0) {
                informacionMetodosPagos[0] = "CONTADO";
                informacionMetodosPagos[1] = "TARJETA_DEBITO";
                informacionMetodosPagos[2] = fechaVencimiento + " " + minutosFactura + ":" + segundosFactura + ":00";
                informacionMetodosPagos[3] = instancias.getSql().getIDPago(numeroFactura, "TARJETA_DEBITO");
            } else if (instancias.getTransferencia().compareTo(BigDecimal.ZERO) > 0 && instancias.getEfectivoDevuelta().compareTo(BigDecimal.ZERO) == 0) {
                informacionMetodosPagos[0] = "CONTADO";
                informacionMetodosPagos[1] = "TRANSFERENCIA_DEBITO";
                informacionMetodosPagos[2] = fechaVencimiento + " " + minutosFactura + ":" + segundosFactura + ":00";
                informacionMetodosPagos[3] = instancias.getSql().getIDPago(numeroFactura, "TRANSFERENCIA_DEBITO");
            }
        }

        return informacionMetodosPagos;
    }

    private BigDecimal obtenerPorcentajeRetencionFuente() {
        BigDecimal porcentajeRetencion = BigDecimal.ZERO;
        if (cmbRtf.getSelectedIndex() > 0) {
            porcentajeRetencion = big.getBigDecimal(cmbRtf.getSelectedItem());
        }

        return porcentajeRetencion;
    }

    private BigDecimal obtenerRetencionFuente(BigDecimal subtotal) {
        BigDecimal retencionFuente = BigDecimal.ZERO;
        if (cmbRtf.getSelectedIndex() > 0) {
            retencionFuente = subtotal.multiply(big.getBigDecimal(cmbRtf.getSelectedItem())).divide(big.getBigDecimal("100"), 2, RoundingMode.HALF_UP);
        }

        return retencionFuente;
    }

    private String obtenerPrefijoFactura() {
        int filaSeleccionada = 0;
        String prefijoFactura = "";

        for (int i = 0; i < tblComprobantes.getRowCount(); i++) {
            if ((Boolean) tblComprobantes.getValueAt(i, 2)) {
                filaSeleccionada = i;
                break;
            }
        }

        if (null != tblComprobantes.getValueAt(filaSeleccionada, 8)) {
            prefijoFactura = tblComprobantes.getValueAt(filaSeleccionada, 8).toString();
        }

        return prefijoFactura;
    }

    private void abrirModalDescuentosProducto(int filaSelecciona) {
        txtCodigoProducto.requestFocus();

        String descuento = "";
        String porcentajeDescuento = "";
        String tipoOpcion = tblProductos.getValueAt(filaSelecciona, 31).toString();

        BigDecimal valorProducto = big.getMoneda(String.valueOf(tblProductos.getValueAt(filaSelecciona, 2)));
        BigDecimal cantidad = big.getBigDecimal(tblProductos.getValueAt(filaSelecciona, 3).toString().replace(".", "").replace(",", "."));
        BigDecimal subtotal = valorProducto.multiply(cantidad);

        if (DatosMaestra.isDescuentoValor()) {
            descuento = tblProductos.getValueAt(filaSelecciona, 6).toString();
        } else {
            porcentajeDescuento = tblProductos.getValueAt(filaSelecciona, 5).toString();
        }

        dlgTipoDescuento tipoDescuento = new dlgTipoDescuento(null, porcentajeDescuento, descuento, filaSelecciona, tipoOpcion, subtotal, this.tipoProceso);
        tipoDescuento.setVisible(true);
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
            ModeloProducto producto = daoProducto.obtenerDatosProducto(tblProductos.getValueAt(i, 32).toString(), idBodega);
            BigDecimal cantidad = Utilidades.convertirBigDecimal(tblProductos.getValueAt(i, 13).toString());
            String idDetalleProducto = obtenerValorTabla(i, 29);

            MovimientoInventario inventario = new MovimientoInventario(producto, cantidad, BigDecimal.ZERO, idDetalleProducto);
            movimientos.add(inventario);

            String preparacion = obtenerValorTabla(i, 21);
            movimientos.addAll(servicioDiscosteo.explotarSiEsDiscosteo(producto, preparacion, idBodega, cantidad));
        }

        return movimientos;
    }

    private String obtenerValorTabla(int row, int col) {
        Object value = tblProductos.getValueAt(row, col);
        return value != null ? value.toString() : "";
    }

    private ResultadoValidacionInventario validarInventarioProductos(String idBodega) {
        List<FilaProductoTabla> filas = extraerFilasDeTabla();
        ServicioValidacionFactura servicio = new ServicioValidacionFactura(new CargadorProducto() {
            @Override
            public ModeloProducto cargar(String codigo, String idBodega) {
                return daoProducto.obtenerDatosProducto(codigo, idBodega);
            }
        });
        return servicio.validar(filas, idBodega);
    }

    private ResultadoValidacionInventario validarInventarioProductos(String idBodega, List<LineaProducto> originales) {
        List<FilaProductoTabla> filas = extraerFilasDeTabla();
        List<FilaProductoTabla> filasAValidar = originales.isEmpty()
                ? filas
                : calcularFilasNetasModificacion(filas, originales);
        ServicioValidacionFactura servicio = new ServicioValidacionFactura(new CargadorProducto() {
            @Override
            public ModeloProducto cargar(String codigo, String idBodega) {
                return daoProducto.obtenerDatosProducto(codigo, idBodega);
            }
        });
        return servicio.validar(filasAValidar, idBodega);
    }

    private List<FilaProductoTabla> calcularFilasNetasModificacion(List<FilaProductoTabla> filas, List<LineaProducto> originales) {
        List<FilaProductoTabla> filasNetas = new ArrayList<>();
        for (FilaProductoTabla fila : filas) {
            BigDecimal cantOriginal = BigDecimal.ZERO;
            for (LineaProducto linea : originales) {
                if (fila.getIdProducto().equals(linea.getCodigo())) {
                    cantOriginal = cantOriginal.add(Utilidades.convertirBigDecimal(linea.getUnidades()));
                }
            }
            BigDecimal incremento = fila.getCantidad().subtract(cantOriginal);
            if (incremento.compareTo(BigDecimal.ZERO) > 0) {
                filasNetas.add(new FilaProductoTabla(
                        fila.getIdProducto(),
                        fila.getPreparacion(),
                        incremento,
                        fila.getDescripcion(),
                        fila.getUnidadesPorPresentacion()));
            }
        }
        return filasNetas;
    }

    private BigDecimal getCantidadOriginalProducto(String idProducto) {
        BigDecimal total = BigDecimal.ZERO;
        for (LineaProducto linea : lineasOriginales) {
            if (idProducto.equals(linea.getCodigo())) {
                total = total.add(Utilidades.convertirBigDecimal(linea.getUnidades()));
            }
        }
        return total;
    }

    private void recalcularInventarioTabla() {
        for (int i = 0; i < tblProductos.getRowCount(); i++) {
            Object valorActual = tblProductos.getValueAt(i, 38);
            if (valorActual == null || "N/A".equals(valorActual.toString())) {
                continue;
            }
            String idProducto = obtenerValorTabla(i, 32);
            BigDecimal stockActual = big.getMoneda(valorActual.toString());
            BigDecimal cantNueva = Utilidades.convertirBigDecimal(tblProductos.getValueAt(i, 13).toString().replace(".", "").replace(",", "."));
            BigDecimal cantOriginal = getCantidadOriginalProducto(idProducto);
            BigDecimal netIncrement = cantNueva.subtract(cantOriginal).divide(unidadesPorPresentacionFila(i), 4, RoundingMode.HALF_UP);
            tblProductos.setValueAt(Utilidades.formatearCantidadVista(stockActual.subtract(netIncrement)), i, 39);
        }
    }

    private BigDecimal unidadesPorPresentacionFila(int fila) {
        BigDecimal cantidad = Utilidades.convertirBigDecimal(String.valueOf(tblProductos.getValueAt(fila, 3)));
        BigDecimal unidades = Utilidades.convertirBigDecimal(String.valueOf(tblProductos.getValueAt(fila, 13)));
        if (cantidad.signum() == 0 || unidades.signum() == 0) {
            return BigDecimal.ONE;
        }
        return unidades.divide(cantidad, 6, RoundingMode.HALF_UP);
    }

    private List<FilaProductoTabla> extraerFilasDeTabla() {
        List<FilaProductoTabla> filas = new ArrayList<>();
        for (int i = 0; i < tblProductos.getRowCount(); i++) {
            filas.add(new FilaProductoTabla(
                    obtenerValorTabla(i, 32),
                    obtenerValorTabla(i, 21),
                    Utilidades.convertirBigDecimal(tblProductos.getValueAt(i, 13).toString()),
                    obtenerValorTabla(i, 1),
                    unidadesPorPresentacionFila(i)));
        }
        return filas;
    }

    private boolean seMostraraPanelDePago() {
        boolean documentoConPago = this.tipoProceso.equals(TipoDocumento.FACTURACION.getValor()) || esNotaDebito();
        return documentoConPago && !saltarPasosFactura
                && txtFechaFactura.getText().equals(txtVencimiento.getText());
    }

    private void registrarMetodosDePago(VistaInformacionAdicional devuelta) {

        if (this.tipoProceso.equals(TipoDocumento.MESA.getValor()) || saltarPasosFactura) {
            devuelta = new VistaInformacionAdicional(instancias.getMenu(), true, big.getMoneda(txtTotal.getText().replace("Total: ", "")),
                    instancias, ID_CLIENTE_CARGADO, big.getMoneda(txtSubTotal.getText()), obtenerPanelInformacionAdicional(), txtDiasPlazo);
            devuelta.mostrarConsecutivo(lbNumeroDocumento, lbNoFactura);
        }

        //MODULO DE DEVUELTA
        if (this.tipoProceso.equals(TipoDocumento.FACTURACION.getValor()) || this.tipoProceso.equals(TipoDocumento.MESA.getValor())
                || esNotaDebito()) {
            if (devuelta == null) {
                if (txtFechaFactura.getText().equals(txtVencimiento.getText())) {
                    devuelta = new VistaInformacionAdicional(null, true, big.getMoneda(txtTotal.getText().replace("Total: ", "")),
                            instancias, ID_CLIENTE_CARGADO, big.getMoneda(txtSubTotal.getText()), obtenerPanelInformacionAdicional(), txtDiasPlazo);
                    devuelta.setValidacionAntesDePagar(() -> squemaFacturacion.validarClienteCargado(obtenerDatosClienteCargado())
                            && validarComprobanteElectronico(tipoComprobanteValidado));
                    devuelta.mostrarConsecutivo(lbNumeroDocumento, lbNoFactura);
                    devuelta.show();
                } else {
                    funcionalidadVentas.reiniciarPagos(instancias);
                }
            } else {
                funcionalidadVentas.reiniciarPagos(instancias);
                if (txtFechaFactura.getText().equals(txtVencimiento.getText())) {
                    instancias.setEfectivoDevuelta(big.getMoneda(txtTotal.getText().replace("Total: ", "")));
                }
            }
        }
    }

    private boolean validarComprobanteElectronico(String comprobanteValidado) {
        DATOS_CLIENTE_CARGADO = obtenerDatosClienteCargado();

        String tipoComprobante = obtenerTipoComprobante();
        boolean generaDocumentoElectronico = this.tipoProceso.equals(TipoDocumento.FACTURACION.getValor())
                || (this.tipoProceso.equals(TipoDocumento.MESA.getValor()) && lbTitulo.getText().equals("DOMICILIO"))
                || esNotaDebito();

        if (!generaDocumentoElectronico || !Constantes.esFacturacionElectronica(tipoComprobante)) {
            return true;
        }

        String vendedor = vendedorSeleccionado();
        if (!validarDocumentoElectronico(DATOS_CLIENTE_CARGADO, vendedor)) {
            return false;
        }

        if (tipoComprobante.equals(comprobanteValidado)) {
            return true;
        }

        return squemaFacturacion.validaciones_detalle_facturacion(tblProductos, tipoComprobante, this.tipoProceso, null, false, true);
    }

    private boolean validarCancelacionFactura() {
        if (instancias.getCancelarFactura()) {
            System.out.println("DEVOLVIO LA FACTURA");
            funcionalidadVentas.reiniciarPagos(instancias);
            borrarAdiciones();
            return true;
        }

        return false;
    }

    private String obtenerTurno() {
        if (DatosMaestra.isTurnoActivo() && instancias.getConfiguraciones().isRestaurante()) {
            return String.valueOf(new Dao.Configuraciones.DaoMaestra().obtenerTurnoConsecutivo());
        }

        if (txtTurno.isVisible() && !txtTurno.getText().trim().isEmpty()) {
            return txtTurno.getText().trim();
        }

        return "0";
    }

    private boolean generarFacturacionElectronica(String tipoComprobante, String factura, String consecutivo) {
        boolean facturaElectronicaExitosa = false;
        ModeloFacturacionElectronica modeloFacturacionElectronica = crearModeloFacturacionEletronica(factura, consecutivo, DATOS_CLIENTE_CARGADO);

        try {
            if (esNotaDebito()) {
                boolean notaDebitoPos = rdNotaDebitoPos.isSelected();
                facturaElectronicaExitosa = consumidorFacturacionElectronica.generarFacturacionElectronica(modeloFacturacionElectronica,
                        !notaDebitoPos, notaDebitoPos, false, false, factura);
            } else {
                facturaElectronicaExitosa = consumidorFacturacionElectronica.generarFacturacionElectronica(modeloFacturacionElectronica, false, false,
                        false, rdPos.isSelected(), factura);
            }
        } catch (Exception ex) {
            System.err.println("Hubo un error al enviar el JSON de la factura electronica: " + ex);
        }

        return facturaElectronicaExitosa;
    }

    private void aumentarTurno() {
        int nuevoTurno = funcionalidadVentas.incrementarTurno(instancias);
        txtTurno.setText(String.valueOf(nuevoTurno));
        instancias.getPedido().actualizarVistaConsecutivo();
    }

    private void revertirInventarioOriginal() throws SQLException {
        if (lineasOriginales.isEmpty()) {
            return;
        }

        TipoDocumento tipoAnulacion = obtenerTipoAnulacion();
        if (tipoAnulacion == null) {
            return;
        }

        String prefijoGeneral = TipoDocumento.obtenerPrefijoGeneralPorValor(this.tipoProceso);
        String idBodega = Bodegas.predeterminada();
        funcionalidadVentas.procesarMovimientoInventario(
                tipoAnulacion,
                prefijoGeneral + "-" + lbNoFactura.getText(),
                idBodega,
                instancias.getUsuario(),
                construirMovimientosDesdeLineas(lineasOriginales),
                new ArrayList<DetalleProducto>(),
                new InformacionAdicional(false, false, false));
    }

    private void restaurarInventarioOriginal(String tipoDocumentoOrigen) {
        if (lineasOriginales.isEmpty() || conversorDocumentoAFactura == null
                || conversorDocumentoAFactura.obtenerTipoAnulacion(tipoDocumentoOrigen) == null) {
            return;
        }

        try {
            funcionalidadVentas.procesarMovimientoInventario(
                    TipoDocumento.fromValue(tipoDocumentoOrigen),
                    TipoDocumento.obtenerPrefijoGeneralPorValor(tipoDocumentoOrigen) + "-" + lbNoFactura.getText(),
                    Bodegas.predeterminada(),
                    instancias.getUsuario(),
                    construirMovimientosDesdeLineas(lineasOriginales),
                    new ArrayList<DetalleProducto>(),
                    new InformacionAdicional(false, false, false));
        } catch (SQLException ex) {
            Logger.getLogger(VistaFactura.class.getName()).log(Level.SEVERE, null, ex);
            ControladorAlertas.alertFail("No se pudo restaurar el inventario del documento origen");
        }
    }

    private TipoDocumento obtenerTipoAnulacion() {
        if (conversorDocumentoAFactura != null) {
            return conversorDocumentoAFactura.obtenerTipoAnulacion(this.tipoProceso);
        }

        return null;
    }

    private List<MovimientoInventario> construirMovimientosDesdeLineas(List<LineaProducto> lineas) throws SQLException {
        String idBodega = Bodegas.predeterminada();
        ServicioDiscosteo servicioDiscosteo = new ServicioDiscosteo(new CargadorProducto() {
            @Override
            public ModeloProducto cargar(String codigo, String idBodega) {
                return daoProducto.obtenerDatosProducto(codigo, idBodega);
            }
        });
        List<MovimientoInventario> movimientos = new ArrayList<>();
        for (LineaProducto linea : lineas) {
            ModeloProducto producto = daoProducto.obtenerDatosProducto(linea.getCodigo(), idBodega);
            BigDecimal cantidad = Utilidades.convertirBigDecimal(linea.getUnidades());
            movimientos.add(new MovimientoInventario(producto, cantidad, BigDecimal.ZERO, linea.getIdProd()));
            movimientos.addAll(servicioDiscosteo.explotarSiEsDiscosteo(producto, linea.getPreparacion(), idBodega, cantidad));
        }
        return movimientos;
    }

    private boolean reemplazarInventarioDocumento(TipoDocumento tipoDocumento, String descripcion) {
        try {
            revertirInventarioOriginal();
        } catch (SQLException ex) {
            Logger.getLogger(VistaFactura.class.getName()).log(Level.SEVERE, null, ex);
            ControladorAlertas.alertFail("El documento se guardó, pero hubo un error al revertir el inventario original " + descripcion);
            return false;
        }
        actualizarInventarioDocumento(tipoDocumento);
        return true;
    }

    private void actualizarInventarioDocumento(TipoDocumento tipoDocumento) {
        InformacionAdicional informacionAdicional = new InformacionAdicional(false, false, false);
        String idBodega = Bodegas.predeterminada();
        try {
            funcionalidadVentas.procesarMovimientoInventario(tipoDocumento, "", idBodega,
                    instancias.getUsuario(), generarListadoProductos(idBodega), new ArrayList<DetalleProducto>(), informacionAdicional);
        } catch (SQLException ex) {
            Logger.getLogger(VistaInventarioInicial.class.getName()).log(Level.SEVERE, null, ex);
        }
    }

    private BigDecimal obtenerCostoPreparacion(int linea, String preparacion) {
        ServicioDiscosteo servicioDiscosteo = new ServicioDiscosteo(new CargadorProducto() {
            @Override
            public ModeloProducto cargar(String codigo, String idBodega) {
                return daoProducto.obtenerDatosProducto(codigo, idBodega);
            }
        }, servicioActualizacionPonderado);

        BigDecimal costoPreparacion = BigDecimal.ZERO;

        try {
            String idBodega = Bodegas.predeterminada();
            ModeloProducto producto = daoProducto.obtenerDatosProducto(tblProductos.getValueAt(linea, 32).toString(), idBodega);
            BigDecimal cantidad = Utilidades.convertirBigDecimal(tblProductos.getValueAt(linea, 3).toString());

            if (producto != null) {
                costoPreparacion = servicioDiscosteo.calcularCostoPreparacion(producto, preparacion, idBodega, cantidad);
            }
        } catch (SQLException ex) {
            Logger.getLogger(VistaFactura.class.getName()).log(Level.SEVERE,
                    "Error al calcular costo de preparación", ex);
        }

        return costoPreparacion;
    }

    private BigDecimal obtenerPonderado(int fila, BigDecimal costoPreparacion) {
        BigDecimal ponderado = BigDecimal.ZERO;

        if (costoPreparacion.compareTo(BigDecimal.ZERO) > 0) {
            BigDecimal cantidad = Utilidades.convertirBigDecimal(tblProductos.getValueAt(fila, 3).toString());
            ponderado = costoPreparacion.divide(cantidad, 4, RoundingMode.HALF_UP);
        } else {
            try {
                UltimoPonderado ultimoPonderado = servicioActualizacionPonderado.obtenerUltimoPonderado(tblProductos.getValueAt(fila, 32).toString());
                ponderado = ultimoPonderado.getNuevoPonderado();
            } catch (SQLException ex) {
                Logger.getLogger(VistaInventarioInicial.class.getName()).log(Level.SEVERE, null, ex);
                ControladorAlertas.alert("No se pudo consultar el último ponderado del producto");
            }
        }

        return ponderado;
    }

    private BigDecimal valorMoneda(Object valor) {
        return valor == null ? BigDecimal.ZERO : big.getMoneda(valor.toString());
    }

    private BigDecimal valorNumerico(Object valor) {
        if (valor == null) {
            return BigDecimal.ZERO;
        }
        if (valor instanceof BigDecimal) {
            return (BigDecimal) valor;
        }
        if (valor instanceof Number) {
            return new BigDecimal(valor.toString());
        }
        return Utilidades.convertirBigDecimal(valor.toString());
    }

    private int valorEntero(Object valor) {
        return valorNumerico(valor).intValue();
    }

    private String valorTexto(Object valor) {
        return valor == null ? "" : valor.toString();
    }

    private boolean esLineaPendiente(int fila) {
        return !"REALIZADO".equals(tblProductos.getValueAt(fila, 16));
    }

    private <T extends ModeloDocumento> T construirEncabezado(T documento, MovimientoDocumento movimiento) {
        documento.setFactura(movimiento.getFactura());
        documento.setCliente(ID_CLIENTE_CARGADO);
        documento.setVendedor(movimiento.getVendedor());
        documento.setFechaFactura(metodos.fechaConsulta(metodosGenerales.fecha()));
        documento.setHoraFactura(metodosGenerales.hora());
        documento.setFechaVencimiento(metodos.fechaConsulta(txtVencimiento.getText()));
        documento.setFechaAlerta(metodos.fechaConsulta(metodos.sumarFecha(txtVencimiento.getText(), cantDias)));
        documento.setEfectivo(instancias.getEfectivoDevuelta());
        documento.setNotaCredito(instancias.getNcDevuelta());
        documento.setCheque(instancias.getChequeDevuelta());
        documento.setTarjetaDebito(instancias.getTarjetaDevuelta());
        documento.setTransferencia(instancias.getTransferencia());
        documento.setTotal(big.getMoneda(txtTotal.getText().replace("Total: ", "")));
        documento.setDescuento(big.getMoneda(txtTotalDescuentos.getText()));
        documento.setIva(big.getMoneda(txtTotalIva.getText()));
        documento.setImpoconsumo(big.getMoneda(txtTotalImpoconsumo.getText()));
        documento.setSubtotal(big.getMoneda(txtSubTotal.getText()));
        documento.setConsecutivo(movimiento.getConsecutivo());
        documento.setCredito(!txtFechaFactura.getText().equals(txtVencimiento.getText()));
        documento.setUsuario(instancias.getUsuario());
        documento.setReteIva(big.getMoneda(txtRiva.getText()));
        documento.setReteFuente(big.getMoneda(txtRtf.getText()));
        documento.setPorcentajeReteFuente(big.getMoneda(movimiento.getPorcentajeReteFuente()));
        documento.setObservacion(txtObservaciones.getText());
        documento.setTerminal(terminal);
        documento.setEstadoGeneral(EstadosTipoDocumento.PENDIENTE.getNombre());
        documento.setDevuelta(instancias.getDevuelta());
        documento.setResolucion(llevaResolucion() ? instancias.getResolucion() : "");
        documento.setFechaAnulacion(metodos.fechaConsulta(metodosGenerales.fecha()));
        documento.setCopago(movimiento.getCopago() == null ? 0 : movimiento.getCopago().intValue());
        String placa = txtPlaca.getText().trim();
        documento.setPlaca(placa.isEmpty() ? txtPlaca1.getText() : placa);
        documento.setBodega(Bodegas.predeterminada());
        return documento;
    }

    private ModeloDetalleDocumento construirDetalle(int fila) {
        ModeloDetalleDocumento detalle = new ModeloDetalleDocumento();
        detalle.setProducto(valorTexto(tblProductos.getValueAt(fila, 32)));
        detalle.setCodigoProducto(codigoProductoElectronico(fila));
        detalle.setDescripcion(valorTexto(tblProductos.getValueAt(fila, 1)));
        detalle.setPrecio(valorMoneda(tblProductos.getValueAt(fila, 2)));
        detalle.setCantidad(valorNumerico(tblProductos.getValueAt(fila, 3)));
        detalle.setCantidadUnidades(valorNumerico(tblProductos.getValueAt(fila, 13)));
        detalle.setPlu(valorEntero(tblProductos.getValueAt(fila, 12)));
        detalle.setDescuento(valorMoneda(tblProductos.getValueAt(fila, 6)));
        detalle.setPorcentajeDescuento(valorNumerico(tblProductos.getValueAt(fila, 5)).setScale(2, RoundingMode.HALF_DOWN));
        detalle.setSubtotal(valorMoneda(tblProductos.getValueAt(fila, 4)));
        detalle.setIva(valorMoneda(tblProductos.getValueAt(fila, 33)));
        detalle.setPorcentajeIva(valorEntero(tblProductos.getValueAt(fila, 7)));
        detalle.setImpoconsumo(valorMoneda(tblProductos.getValueAt(fila, 8)));
        detalle.setPorcentajeImpoconsumo(valorEntero(tblProductos.getValueAt(fila, 23)));
        detalle.setTotal(valorMoneda(tblProductos.getValueAt(fila, 9)));
        detalle.setUtilidad(valorMoneda(tblProductos.getValueAt(fila, 14)));
        detalle.setUtilidad1(valorMoneda(tblProductos.getValueAt(fila, 20)).intValue());
        detalle.setEstado(EstadosTipoDocumento.PENDIENTE.getNombre());
        detalle.setTercero(valorTexto(tblProductos.getValueAt(fila, 19)));
        detalle.setPreparacion(valorTexto(tblProductos.getValueAt(fila, 21)));
        detalle.setRango(valorTexto(tblProductos.getValueAt(fila, 31)));
        return detalle;
    }

    private boolean persistirDocumento(ModeloDocumento documento, boolean reemplazar, String mensajeError) {
        boolean guardado = reemplazar ? daoDocumentos.reemplazar(documento) : daoDocumentos.guardar(documento);
        if (!guardado) {
            ControladorAlertas.alertFail(mensajeError);
        }
        return guardado;
    }

    private void registrarComandas(List<ModeloComanda> comandas, String mensajeError) {
        if (comandas.isEmpty()) {
            return;
        }

        if (!new DaoComanda().agregarComandaEnBatch(comandas)) {
            Logger.getLogger(VistaFactura.class.getName()).log(Level.WARNING, mensajeError);
        }
    }

    private void agregarComanda(List<ModeloComanda> comandas, int fila, MovimientoDocumento movimiento, String idBodega) {
        ModeloComanda comanda = construirComanda(fila, movimiento.getCongelada(), movimiento.getFactura(),
                movimiento.getTurnoNumerico(), idBodega);
        if (comanda != null) {
            comandas.add(comanda);
        }
    }

    private boolean agregarMovimientoCotizacion(MovimientoDocumento movimiento, boolean reemplazar) {
        ModeloDocumento cotizacion = construirEncabezado(new ModeloDocumento(TipoDocumento.COTIZACION), movimiento);
        conservarFechaOriginal(cotizacion, reemplazar);

        for (int i = 0; i < tblProductos.getRowCount(); i++) {
            if (esLineaPendiente(i)) {
                cotizacion.agregarDetalle(construirDetalle(i));
            }
        }

        return persistirDocumento(cotizacion, reemplazar, "Error al guardar la cotización");
    }

    private boolean agregarMovimientoOrdenServicio(MovimientoDocumento movimiento, boolean reemplazar) {
        ModeloDocumento orden = construirEncabezado(new ModeloDocumento(TipoDocumento.ORDER_SERVICIO), movimiento);
        conservarFechaOriginal(orden, reemplazar);
        orden.setCopago(0);

        for (int i = 0; i < tblProductos.getRowCount(); i++) {
            if (esLineaPendiente(i)) {
                ModeloDetalleDocumento detalle = construirDetalle(i);
                detalle.setRango("");
                orden.agregarDetalle(detalle);
            }
        }

        return persistirDocumento(orden, reemplazar, "Error al guardar la orden de servicio");
    }

    private boolean agregarMovimientoPedido(MovimientoDocumento movimiento, boolean reemplazar) {
        ModeloDocumento pedido = construirEncabezado(new ModeloDocumento(TipoDocumento.PEDIDO), movimiento);
        conservarFechaOriginal(pedido, reemplazar);
        pedido.setEfectivo(pedido.getTotal());
        pedido.setGarantia(txtNombre.getText());

        List<ModeloComanda> comandas = new ArrayList<>();
        boolean esRestaurante = instancias.getConfiguraciones().isRestaurante();
        String idBodega = Bodegas.predeterminada();

        for (int i = 0; i < tblProductos.getRowCount(); i++) {
            if (esLineaPendiente(i)) {
                ModeloDetalleDocumento detalle = construirDetalle(i);
                detalle.setIdProd(valorTexto(tblProductos.getValueAt(i, 29)));
                detalle.setDetalle(valorTexto(tblProductos.getValueAt(i, 27)));
                pedido.agregarDetalle(detalle);

                if (esRestaurante) {
                    agregarComanda(comandas, i, movimiento, idBodega);
                }
            }
        }

        if (!persistirDocumento(pedido, reemplazar, "Error al guardar el pedido")) {
            return false;
        }

        registrarComandas(comandas, "Se guardó el pedido pero hubo errores al procesar algunas comandas");
        return true;
    }

    private boolean agregarMovimientoPlanSepare(MovimientoDocumento movimiento) {
        ModeloDocumento separe = construirEncabezado(new ModeloDocumento(TipoDocumento.PLAN_SEPARE), movimiento);

        for (int i = 0; i < tblProductos.getRowCount(); i++) {
            if (esLineaPendiente(i)) {
                ModeloDetalleDocumento detalle = construirDetalle(i);
                detalle.setDetalle(valorTexto(tblProductos.getValueAt(i, 27)));
                detalle.setIdProd(valorTexto(tblProductos.getValueAt(i, 29)));
                separe.agregarDetalle(detalle);
            }
        }

        if (!persistirDocumento(separe, false, "Hubo un problema al guardar el plan separe")) {
            return false;
        }

        guardarCuentaPorCobrar(movimiento.getFactura(), "SEPARE");
        return true;
    }

    private boolean agregarMovimientoMesa(MovimientoDocumento movimiento, boolean reemplazar) {
        ModeloDocumento mesa = construirEncabezado(new ModeloDocumento(TipoDocumento.MESA), movimiento);
        mesa.setConseMesa(movimiento.getCongelada());
        mesa.setTurno(movimiento.getTurno());

        List<ModeloComanda> comandas = new ArrayList<>();
        boolean esRestaurante = instancias.getConfiguraciones().isRestaurante();
        String idBodega = Bodegas.predeterminada();

        for (int i = 0; i < tblProductos.getRowCount(); i++) {
            if (esLineaPendiente(i)) {
                ModeloDetalleDocumento detalle = construirDetalle(i);
                detalle.setConsecutivoLinea("PLATO-" + i);
                detalle.setPreparacion(obtenerValorTabla(i, 21));
                detalle.setDetalle(valorTexto(tblProductos.getValueAt(i, 27)));
                detalle.setIdProd(valorTexto(tblProductos.getValueAt(i, 29)));
                mesa.agregarDetalle(detalle);

                if (esRestaurante) {
                    agregarComanda(comandas, i, movimiento, idBodega);
                }
            }
        }

        if (!persistirDocumento(mesa, reemplazar, "Hubo un problema al guardar la factura")) {
            return false;
        }

        registrarComandas(comandas, "Se guardó la mesa pero hubo errores al procesar algunas comandas");
        return true;
    }

    private boolean agregarMovimientoCuentaCobro(MovimientoDocumento movimiento, boolean reemplazar) {
        String desde = metodos.desdeDate(dtDesde.getCurrent());

        ModeloCuentaCobro cuentaCobro = construirEncabezado(new ModeloCuentaCobro(), movimiento);
        cuentaCobro.setCxc("LOTECCOB-" + loteGeneral);
        cuentaCobro.setPeriodicidad(valorTexto(cmbPeriodicidad.getSelectedItem()));
        cuentaCobro.setInicio(desde);
        cuentaCobro.setHasta(chkSinEstablecer.isSelected() ? desde : metodos.desdeDate(dtHasta.getCurrent()));
        cuentaCobro.setCantidadIncremento(txtCantIncremento.getText());

        for (int i = 0; i < tblProductos.getRowCount(); i++) {
            if (esLineaPendiente(i)) {
                cuentaCobro.agregarDetalle(construirDetalle(i));
            }
        }

        return persistirDocumento(cuentaCobro, reemplazar, "Hubo un problema al guardar la factura");
    }

    private boolean agregarMovimientoFactura(MovimientoDocumento movimiento) {
        funcionalidadVentas.agregamosRegistrosMediosDePago(instancias, movimiento.getFactura());

        if (instancias.getConfiguraciones().isFacturaElectronica() && Constantes.esFacturacionElectronica(movimiento.getTipoComprobante())) {
            if (!generarFacturacionElectronica(movimiento.getTipoComprobante(), movimiento.getFactura(), movimiento.getConsecutivo())) {
                borrarAdiciones();
                return false;
            }
        }

        List<ModeloComanda> comandas = new ArrayList<>();
        ModeloFactura factura = construirFactura(movimiento, comandas);

        if (!persistirDocumento(factura, false, "Error al guardar la factura")) {
            return false;
        }

        if (this.esFacturaCredito) {
            calcularCuotasCredito();
            guardarCredito(movimiento.getFactura());
        }

        if (!txtFechaFactura.getText().equals(txtVencimiento.getText())) {
            guardarCuentaPorCobrar(movimiento.getFactura(), esNotaDebito() ? "NOTADEBITO" : "FACT");
        }

        registrarComandas(comandas, "Se guardó la factura pero hubo errores al procesar algunas comandas");
        return true;
    }

    private ModeloFactura construirFactura(MovimientoDocumento movimiento, List<ModeloComanda> comandas) {
        ModeloFactura factura = construirEncabezado(new ModeloFactura(obtenerTipoDocumentoGuardado()), movimiento);
        factura.setFechaFactura(movimiento.getFechaFactura());
        factura.setCxc(loteCuentasCobro);
        factura.setConseMesa(movimiento.getCongelada());
        factura.setTurno(movimiento.getTurno());
        factura.setMesFacturado(valorTexto(cmbMes.getSelectedItem()));
        factura.setTarjetaCredito(instancias.getTarjetaCredito());
        factura.setTotalPropina(instancias.getTotalPropina());
        factura.setPorcentajePropina(instancias.getPorcPropina());
        factura.setSisteCredito(chkSisteCredito.isSelected());
        factura.setTipoComprobante(movimiento.getTipoComprobante());
        factura.setCongelada(esNotaDebito() ? "SIN-CONSECUTIVO" : movimiento.getCongelada());

        boolean generarComandas = instancias.getConfiguraciones().isRestaurante() && !esNotaDebito();
        String idBodega = Bodegas.predeterminada();
        String estadoDetalle = esNotaDebito() ? EstadosTipoDocumento.PENDIENTE.getNombre() : EstadosTipoDocumento.FACTURADA.getNombre();

        for (int i = 0; i < tblProductos.getRowCount(); i++) {
            if (!esLineaPendiente(i)) {
                continue;
            }

            String preparacion = obtenerValorTabla(i, 21);
            BigDecimal totalUtilidad;
            BigDecimal ponderado;

            if (!preparacion.isEmpty()) {
                BigDecimal costoPreparacion = obtenerCostoPreparacion(i, preparacion);
                totalUtilidad = big.getMoneda(tblProductos.getValueAt(i, 9).toString()).subtract(costoPreparacion);
                ponderado = obtenerPonderado(i, costoPreparacion);
            } else {
                totalUtilidad = valorMoneda(tblProductos.getValueAt(i, 14)).max(BigDecimal.ZERO);
                ponderado = obtenerPonderado(i, BigDecimal.ZERO);
            }

            ModeloDetalleDocumento detalle = construirDetalle(i);
            detalle.setPorcentajeDescuento(Utilidades.convertirBigDecimal(obtenerValorTabla(i, 5)));
            detalle.setPreparacion(preparacion);
            detalle.setEstado(estadoDetalle);
            detalle.setUtilidad(totalUtilidad);
            detalle.setCosto(ponderado);

            if (instancias.getConfiguraciones().isProductosDetallados()) {
                detalle.setDetalle(valorTexto(tblProductos.getValueAt(i, 27)));
                detalle.setLote(valorTexto(tblProductos.getValueAt(i, 28)));
                detalle.setIdProd(valorTexto(tblProductos.getValueAt(i, 29)));
            } else if (instancias.getConfiguraciones().isParqueadero()) {
                detalle.setDetalle(valorTexto(tblProductos.getValueAt(i, 27)));
            }

            factura.agregarDetalle(detalle);

            if (generarComandas) {
                agregarComanda(comandas, i, movimiento, idBodega);
            }
        }

        return factura;
    }

    private ModeloComanda construirComanda(int fila, String congelada, String factura, int turno, String idBodega) {
        ServicioProcesadorComandas procesador = new ServicioProcesadorComandas(new CargadorProducto() {
            @Override
            public ModeloProducto cargar(String codigo, String idBodega) {
                return daoProducto.obtenerDatosProducto(codigo, idBodega);
            }
        });

        String preparacion = obtenerValorTabla(fila, 21);
        String codigoProducto = tblProductos.getValueAt(fila, 32).toString();
        String nombreProducto = tblProductos.getValueAt(fila, 1).toString();
        BigDecimal cantidad = Utilidades.convertirBigDecimal(obtenerValorTabla(fila, 3));
        String consecutivo = "PLATO-" + fila;
        String esProductoRegistradoEnAdicion = obtenerValorTabla(fila, 31);

        if (!preparacion.isEmpty()) {
            return procesador.construirComanda(codigoProducto, nombreProducto, preparacion,
                    idBodega, cantidad, congelada, factura, turno, "", consecutivo, instancias);
        } else {
            return procesador.construirComandaSimple(codigoProducto, nombreProducto, cantidad,
                    congelada, factura, turno, consecutivo, esProductoRegistradoEnAdicion);
        }
    }

    private void generarImpresionDocumento(String desde, String factura) {
        if (desde.equals("ordenMedica")) {
            if (DatosMaestra.isImprimirFacturaOrdenMedica()) {
                if (ControladorAlertas.option("¿Desea imprimir la fact Nro." + factura.replace("FACT-", "") + "?")) {
                    imprimirFactura(datosFacturaOrdenMedica(factura));
                }
            } else {
                ControladorAlertas.alertSuccess("Fact Nro." + factura.replace("FACT-", "") + " exitosa");
            }
        } else if (!omitirImpresion && !esMesaSinFacturar()) {
            generarImpresion(factura);
        }

        if (this.tipoProceso.equals(TipoDocumento.FACTURACION.getValor()) || esNotaDebito()) {
            if (DatosMaestra.isImprimirUbicacion()) {
                if (ControladorAlertas.option("¿Desea imprimir ubicación?")) {
                    new GeneradorReporteFactura(instancias).ver_Ubicacion(factura, false);
                }
            }
        }
    }

    private void mostrarMensajeFinalizacionDocumento(String desde) {
        if (this.tipoProceso.equals(TipoDocumento.FACTURACION.getValor())
                || this.tipoProceso.equals(TipoDocumento.MESA.getValor()) && lbTitulo.getText().equals("DOMICILIO")) {

            if (!saltarPasosFactura) {
                if (!desde.equals("ordenMedica") && this.tipoProceso.equals(TipoDocumento.FACTURACION.getValor())) {
                    lbObservaciones.requestFocus();
                    ControladorAlertas.alertSuccess("Factura Exitosa");
                }
            }

            if (this.tipoProceso.equals(TipoDocumento.MESA.getValor()) && lbTitulo.getText().equals("DOMICILIO")) {
                ControladorAlertas.alertSuccess("Domicilio Exitoso");

                if (instancias.getConfiguraciones().isRestaurante()) {
                    instancias.getMenu().cambiarTitulo("MESAS");
                } else {
                    instancias.getMenu().cambiarTitulo("CONGELADAS");
                }
            }
        } else if (this.tipoProceso.equals(TipoDocumento.ORDER_SERVICIO.getValor())) {
            ControladorAlertas.alertSuccess("Orden Exitosa");
        } else if (this.tipoProceso.equals(TipoDocumento.COTIZACION.getValor())) {
            ControladorAlertas.alertSuccess("Cotización Exitosa");
        } else if (this.tipoProceso.equals(TipoDocumento.PEDIDO.getValor())) {
            ControladorAlertas.alertSuccess("Pedido Exitoso");
        } else if (this.tipoProceso.equals(TipoDocumento.PLAN_SEPARE.getValor())) {
            ControladorAlertas.alertSuccess("Separe Exitoso");
        } else if (this.tipoProceso.equals(TipoDocumento.MESA.getValor()) && !lbTitulo.getText().equals("DOMICILIO")) {
            if (!pasandoACongelada) {
                if (instancias.getConfiguraciones().isRestaurante()) {
                    ControladorAlertas.alertSuccess("Mesa Exitosa");
                } else {
                    ControladorAlertas.alertSuccess("Congelada Exitosa");
                }
            }

            btnReImprimir.setVisible(true);
            btnModificar.setVisible(true);
            btnGuardar.setVisible(PermisosMesero.puedeFacturarMesas());
            btnGuardar.setText("FACTURAR");
        } else if (this.tipoProceso.equals(TipoDocumento.CUENTA_COBRO.getValor())) {
            if (!saltarPasosFactura) {
                ControladorAlertas.alertSuccess("Plantilla Exitosa");
            }
        } else if (esNotaDebito()) {
            if (!saltarPasosFactura) {
                lbObservaciones.requestFocus();
                ControladorAlertas.alertSuccess("Nota debito Exitosa");
            }
        }
    }

    private void mostrarDevueltaFactura() {
        if (!saltarPasosFactura && txtDiasPlazo.getText().equals("0") && DatosMaestra.isMostrarDevuelta()) {
            VistaDevuelta devueltaTotal = new VistaDevuelta(instancias.getMenu(), true, instancias, instancias.getDevuelta());
            devueltaTotal.setVisible(true);
        }
    }

    private void actualizarEstadoGuarderia(String factura) {
        if (!instancias.getSql().modificarGuarderia1(ndGuarderia, factura)) {
            ControladorAlertas.alertFail("Error al modificar el estado de la guarderia");
        }

        ControladorAlertas.alertSuccess("Guarderia Finalizada");
        instancias.getGuarderia().actualizarTabla();
    }

    private void actualizarEstadoHospitalizacion(String factura) {
        if (!instancias.getSql().modificarHospitalizacion1(ndHospitalizacion, factura, big.getMoneda(txtTotal.getText().replace("Total: ", "")))) {
            ControladorAlertas.alertFail("Error al modificar estado de la hosp");
        }

        instancias.getSql().eliminar_registro("bdMedicamentosProcesosAlertas", "idHospitalizacion = ?", ndHospitalizacion);
        ControladorAlertas.alertSuccess("Hospitalización Finalizada");
        instancias.getSql().modificarHospitalizacion(ndHospitalizacion, horasHospitalizacion, diasHospitalizacion);
        instancias.getIngresoHospitalizacion().cargarRegistros();
    }

    private void actualizarEstadoPeluqueria(String factura) {
        if (!instancias.getSql().modificarPeluqueria(ndPeluqueria, "Atendido", factura)) {
            ControladorAlertas.alertFail("No fue posible modificar el estado de la Cita");
        }

        ControladorAlertas.alertSuccess("Cita Finalizada");
        instancias.getPeluqueria().cargarAgendas(instancias.getMedico());
        instancias.getPeluqueria().cargarAgendas();
    }

    private void actualizarEstadoAgenda() {
        //Si es diferente de medico va a ingresar, ya que es de otro tipo y puede ingresar y cambiar el estado de la cita.
        String cliente = ID_CLIENTE_CARGADO;
        String cita = "";

        try {
            cita = instancias.getSql().getAgendasDelDia(cliente, metodos.fechaConsulta(metodosGenerales.fecha()));
        } catch (Exception e) {
        }

        if (!cita.equalsIgnoreCase("")) {
            if (!instancias.getSql().modificarCita(cita, "Atendido")) {
                ControladorAlertas.alertFail("No fue posible modificar el estado de la Cita");
            }

            instancias.getAgendaConsulta().cargarAgendas(instancias.getMedico());
            instancias.getAgendaConsulta().cargarAgendas();
            instancias.getAgendaConsulta().show();
            try {
                instancias.getAgendaConsulta().setSelected(true);
            } catch (PropertyVetoException ex) {
            }
        }
    }

    private void solicitarPermisoParaLimpiar() {
        if (ControladorAlertas.option("No se puede limpiar ¿Pedir permiso?")) {
            AccionesPermisos accion = new AccionesPermisos(true, false, false);
            String tipoProcesoBorrar = this.tipoProceso.equals(TipoDocumento.MESA.getValor()) ? "borrarMesa" : "borrarFactura";
            VistaSolicitarPermisos permisos = new VistaSolicitarPermisos(null, tipoProcesoBorrar, accion, instancias.getTitulo(), BigDecimal.ZERO);
            permisos.setLocationRelativeTo(null);
            permisos.setVistaOrigen(this);
            permisos.setVisible(true);
        }
    }

    private void actualizarInventarioTabla(int fila) {
        if ((Boolean) tblProductos.getValueAt(fila, 36) == true) {
            BigDecimal num1 = big.getMoneda(tblProductos.getValueAt(fila, 38).toString());
            BigDecimal num2 = Utilidades.convertirBigDecimal(tblProductos.getValueAt(fila, 13).toString().replace(".", "").replace(",", "."));
            if (!lineasOriginales.isEmpty()) {
                String idProducto = obtenerValorTabla(fila, 32);
                num2 = num2.subtract(getCantidadOriginalProducto(idProducto));
            }
            BigDecimal total = num1.subtract(num2.divide(unidadesPorPresentacionFila(fila), 4, RoundingMode.HALF_UP));
            tblProductos.setValueAt(Utilidades.formatearCantidadVista(total), fila, 39);
        } else {
            tblProductos.setValueAt("N/A", fila, 38);
            tblProductos.setValueAt("N/A", fila, 39);
        }
    }

    private BigDecimal validarDescuentoTabla(int fila, BigDecimal subtotal, boolean mostrarAlerta) {

        BigDecimal descuento, porcentaje2;

        if (tblProductos.getValueAt(fila, 6).toString().equals("") || tblProductos.getValueAt(fila, 5).toString().equals("")) {
            porcentaje2 = big.getBigDecimal("0");
            descuento = big.getMoneda("0");
        } else {
            Object[] datos = calcularDescuento(fila, subtotal, mostrarAlerta);
            descuento = (BigDecimal) datos[0];
            porcentaje2 = (BigDecimal) datos[1];
        }

        if (!instancias.getUsuario().equals("ADMIN")) {
            if (porcentaje2.compareTo(big.getBigDecimal(DatosMaestra.getDescuentoMaximoPermitido())) == 1) {

                // Se pide permiso siempre: con el "Módulo de solicitudes de permisos"
                // apagado el modal solo permite autorizar con la contraseña del administrador.
                String lineaPermisos = tblProductos.getValueAt(fila, 31).toString();

                if (lineaPermisos.contains("PERMISO-")) {
                    int cantidadRegistros = lineaPermisos.split("///").length;
                    String idPermisoAsignado = lineaPermisos.split("///")[cantidadRegistros - 1];
                    Object[] informacion = instancias.getSql().getInformacionPermiso(idPermisoAsignado);

                    if (big.getBigDecimal(informacion[2]).compareTo(porcentaje2) < 0) {
                        AccionesPermisos accion = new AccionesPermisos(false, true, false);
                        VistaSolicitarPermisos permisos = new VistaSolicitarPermisos(null, this.tipoProceso, accion,
                                big.setNumero(porcentaje2), big.getBigDecimal(informacion[2]));
                        permisos.setLocationRelativeTo(null);
                        permisos.setVistaOrigen(this);
                        permisos.setVisible(true);

                        if (solicitudPermiso) {
                            String lineaFinal = "";
                            for (int i = 0; i < cantidadRegistros - 1; i++) {
                                lineaFinal = lineaFinal + lineaPermisos.split("///")[i] + "///";
                            }

                            tblProductos.setValueAt(lineaFinal + permisoNumero, fila, 31);
                        } else {
                            porcentaje2 = big.getBigDecimal("0");
                            descuento = big.getMoneda("0");
                        }
                    }
                } else {
                    AccionesPermisos accion = new AccionesPermisos(false, true, false);
                    VistaSolicitarPermisos permisos = new VistaSolicitarPermisos(null, this.tipoProceso, accion,
                            big.setNumero(porcentaje2), DatosMaestra.getDescuentoMaximoPermitido());
                    permisos.setLocationRelativeTo(null);
                    permisos.setVistaOrigen(this);
                    permisos.setVisible(true);

                    if (solicitudPermiso) {
                        String lineaFinal = tblProductos.getValueAt(fila, 31).toString() + "///" + permisoNumero;
                        tblProductos.setValueAt(lineaFinal, fila, 31);
                    } else {
                        porcentaje2 = big.getBigDecimal("0");
                        descuento = big.getMoneda("0");
                    }
                }

                solicitudPermiso = false;
            }
        }

        tblProductos.setValueAt(big.setNumero(porcentaje2), fila, 5);
        tblProductos.setValueAt(big.setMonedaExacta(descuento), fila, 6);
        return descuento;
    }

    private void btnInformacionAdicionalActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnInformacionAdicionalActionPerformed
        new VistaInformacionAdicional(instancias.getMenu(), obtenerPanelInformacionAdicional(), lbTitulo.getText(),
                lbNumeroDocumento, lbNoFactura).setVisible(true);
    }//GEN-LAST:event_btnInformacionAdicionalActionPerformed

    private void lbNumeroDocumentoMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_lbNumeroDocumentoMouseClicked
        // TODO add your handling code here:
    }//GEN-LAST:event_lbNumeroDocumentoMouseClicked

    private void lbNumeroDocumentoKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_lbNumeroDocumentoKeyReleased
        // TODO add your handling code here:
    }//GEN-LAST:event_lbNumeroDocumentoKeyReleased

    private void lbOtroConsecutivoMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_lbOtroConsecutivoMouseClicked
        // TODO add your handling code here:
    }//GEN-LAST:event_lbOtroConsecutivoMouseClicked

    private void lbOtroConsecutivoKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_lbOtroConsecutivoKeyReleased
        // TODO add your handling code here:
    }//GEN-LAST:event_lbOtroConsecutivoKeyReleased

    private void btnBuscarPlacaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBuscarPlacaActionPerformed
        ventanaPlacas1(txtPlaca.getText(), ID_CLIENTE_CARGADO);
    }//GEN-LAST:event_btnBuscarPlacaActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private Vista.Estilos.Componentes.BotonAccion btnBusProd;
    private Vista.Estilos.Componentes.BotonAccion btnBuscTerceros;
    private Vista.Estilos.Componentes.BotonAccion btnBuscarPlaca;
    private Vista.Estilos.Componentes.BotonAccion btnCambiarMesa;
    private Vista.Estilos.Componentes.BotonAccion btnGuardar;
    private Vista.Estilos.Componentes.BotonAccion btnInformacionAdicional;
    private Vista.Estilos.Componentes.BotonAccion btnLimpiar;
    private Vista.Estilos.Componentes.BotonAccion btnModificar;
    private Vista.Estilos.Componentes.BotonAccion btnPasarACongelada;
    private Vista.Estilos.Componentes.BotonAccion btnReImprimir;
    private javax.swing.ButtonGroup buttonGroup1;
    private javax.swing.JCheckBox chkReteIva;
    private javax.swing.JCheckBox chkSinEstablecer;
    private javax.swing.JCheckBox chkSisteCredito;
    private Vista.Estilos.Componentes.CampoLista cmbConcepto;
    private Vista.Estilos.Componentes.CampoLista cmbListaPrecio;
    private Vista.Estilos.Componentes.CampoLista cmbListas;
    private Vista.Estilos.Componentes.CampoLista cmbMes;
    private Vista.Estilos.Componentes.CampoLista cmbPeriodicidad;
    private Vista.Estilos.Componentes.CampoLista cmbRtf;
    private Vista.Estilos.Componentes.CampoLista cmbTipoPlazo;
    private Vista.Estilos.Componentes.CampoLista cmbVendedor;
    private datechooser.beans.DateChooserCombo dtDesde;
    private datechooser.beans.DateChooserCombo dtFechaDesenvolso;
    private datechooser.beans.DateChooserCombo dtHasta;
    private javax.swing.ButtonGroup grpCopago;
    private javax.swing.ButtonGroup grupoTipoFactura;
    private javax.swing.ButtonGroup grupoTipoImpresion;
    private javax.swing.JPanel jPanel1;
    private Vista.Estilos.Componentes.PanelTarjeta jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPanel jPanel5;
    private javax.swing.JPanel jPanel6;
    private Vista.Estilos.Componentes.PanelTarjeta jPanel7;
    private javax.swing.JPanel jPanel8;
    private javax.swing.JPopupMenu jPopupMenu1;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JScrollPane jScrollPane3;
    private javax.swing.JSeparator jSeparator1;
    private javax.swing.JSeparator jSeparator2;
    private javax.swing.JSeparator jSeparator3;
    private javax.swing.JSeparator jSeparator4;
    private javax.swing.JScrollPane jtblComprobantes;
    private Vista.Estilos.Componentes.Etiqueta lbCar;
    private Vista.Estilos.Componentes.Etiqueta lbCargarDocumento;
    private Vista.Estilos.Componentes.Etiqueta lbCelular1;
    private Vista.Estilos.Componentes.Etiqueta lbConceptoNotaDebito;
    private Vista.Estilos.Componentes.Etiqueta lbCupo;
    private Vista.Estilos.Componentes.Etiqueta lbDiasPlazo;
    private Vista.Estilos.Componentes.Etiqueta lbDireccion3;
    private Vista.Estilos.Componentes.Etiqueta lbDireccion4;
    private Vista.Estilos.Componentes.Etiqueta lbDireccion5;
    private Vista.Estilos.Componentes.Etiqueta lbDireccion6;
    private Vista.Estilos.Componentes.Etiqueta lbDireccion7;
    private Vista.Estilos.Componentes.Etiqueta lbDireccion8;
    private Vista.Estilos.Componentes.Etiqueta lbFacturaRelacionada;
    private Vista.Estilos.Componentes.Etiqueta lbFechaVencimiento;
    private Vista.Estilos.Componentes.Etiqueta lbImpoconsumo;
    private Vista.Estilos.Componentes.Etiqueta lbNit;
    private Vista.Estilos.Componentes.CampoTexto lbNoFactura;
    private Vista.Estilos.Componentes.Etiqueta lbNumeroDocumento;
    private Vista.Estilos.Componentes.Etiqueta lbObservaciones;
    private Vista.Estilos.Componentes.Etiqueta lbOtroConsecutivo;
    private Vista.Estilos.Componentes.Etiqueta lbPlaca;
    private Vista.Estilos.Componentes.Etiqueta lbProducto;
    private Vista.Estilos.Componentes.Etiqueta lbProducto1;
    private Vista.Estilos.Componentes.Etiqueta lbRazonSocial;
    private Vista.Estilos.Componentes.Etiqueta lbSubtotal;
    private Vista.Estilos.Componentes.Etiqueta lbTelefono3;
    private Vista.Estilos.Componentes.Etiqueta lbTitulo;
    private Vista.Estilos.Componentes.Etiqueta lbTotalDescuento;
    private Vista.Estilos.Componentes.Etiqueta lbTotalDescuento1;
    private Vista.Estilos.Componentes.Etiqueta lbTotalDescuento2;
    private Vista.Estilos.Componentes.Etiqueta lbVendedor1;
    private Vista.Estilos.Componentes.Etiqueta lbVendedor10;
    private Vista.Estilos.Componentes.Etiqueta lbVendedor11;
    private Vista.Estilos.Componentes.Etiqueta lbVendedor12;
    private Vista.Estilos.Componentes.Etiqueta lbVendedor13;
    private Vista.Estilos.Componentes.Etiqueta lbVendedor7;
    private Vista.Estilos.Componentes.Etiqueta lbVendedor8;
    private Vista.Estilos.Componentes.Etiqueta lbVendedor9;
    private javax.swing.JPanel pnlBotones;
    private Vista.Estilos.Componentes.PanelTarjeta pnlCredito;
    private javax.swing.JPanel pnlCuentaCobro;
    private javax.swing.JPanel pnlDatosAdicionales;
    private javax.swing.JPanel pnlFacturacionAutomatica;
    private javax.swing.JPanel pnlFormulario;
    private javax.swing.JPanel pnlGrupos;
    private javax.swing.JPanel pnlInformacionNotaDebito;
    private javax.swing.JPanel pnlOcultar;
    private javax.swing.JMenuItem popBorrar;
    private javax.swing.JRadioButton rdCarta;
    private javax.swing.JRadioButton rdMediaCarta;
    private javax.swing.JRadioButton rdNotaDebitoPos;
    private javax.swing.JRadioButton rdPos;
    private javax.swing.JRadioButton rdTipoCopago;
    private javax.swing.JRadioButton rdTipoNormal;
    private javax.swing.JScrollPane scrProductos1;
    private javax.swing.JTabbedPane tapControl;
    private Vista.Estilos.Componentes.TablaEstilo tblComprobantes;
    private Vista.Estilos.Componentes.TablaEstilo tblCuotas;
    private Vista.Estilos.Componentes.TablaEstilo tblProductos;
    private Vista.Estilos.Componentes.CampoTexto txtCantFacturados;
    private Vista.Estilos.Componentes.CampoTexto txtCantIncremento;
    private Vista.Estilos.Componentes.Etiqueta txtCantProductos;
    private Vista.Estilos.Componentes.Etiqueta txtCantUnidades;
    private Vista.Estilos.Componentes.CampoTexto txtCantidad;
    private Vista.Estilos.Componentes.CampoTexto txtCargar;
    private Vista.Estilos.Componentes.CampoTexto txtCartera;
    private Vista.Estilos.Componentes.CampoTexto txtCodigoProducto;
    private Vista.Estilos.Componentes.CampoTexto txtCopago;
    private Vista.Estilos.Componentes.CampoTexto txtCuotaInicial;
    private Vista.Estilos.Componentes.CampoTexto txtCuotas;
    private Vista.Estilos.Componentes.CampoTexto txtCupo;
    private Vista.Estilos.Componentes.CampoTexto txtDescGeneral;
    private Vista.Estilos.Componentes.CampoTexto txtDiasPlazo;
    private Vista.Estilos.Componentes.CampoTexto txtFechaFactura;
    private Vista.Estilos.Componentes.CampoTexto txtInteres;
    private Vista.Estilos.Componentes.Etiqueta txtIva;
    private Vista.Estilos.Componentes.CampoTexto txtNit;
    private Vista.Estilos.Componentes.CampoTexto txtNombre;
    private javax.swing.JTextArea txtObservaciones;
    private Vista.Estilos.Componentes.CampoTexto txtPlaca;
    private Vista.Estilos.Componentes.CampoTexto txtPlaca1;
    private Vista.Estilos.Componentes.CampoTexto txtPorcentaje;
    private Vista.Estilos.Componentes.CampoTexto txtRelacion;
    private Vista.Estilos.Componentes.Etiqueta txtRiva;
    private Vista.Estilos.Componentes.Etiqueta txtRtf;
    private Vista.Estilos.Componentes.Etiqueta txtSubTotal;
    private Vista.Estilos.Componentes.Etiqueta txtTotal;
    private Vista.Estilos.Componentes.CampoTexto txtTotalCredito;
    private Vista.Estilos.Componentes.Etiqueta txtTotalDescuentos;
    private Vista.Estilos.Componentes.Etiqueta txtTotalImpoconsumo;
    private Vista.Estilos.Componentes.Etiqueta txtTotalInformacion;
    private Vista.Estilos.Componentes.CampoTexto txtTotalIntereses;
    private Vista.Estilos.Componentes.Etiqueta txtTotalIva;
    private Vista.Estilos.Componentes.CampoTexto txtTurno;
    private Vista.Estilos.Componentes.CampoTexto txtUltimaFacturaFecha;
    private Vista.Estilos.Componentes.CampoTexto txtValorCredito;
    private Vista.Estilos.Componentes.CampoTexto txtValorVenta;
    private Vista.Estilos.Componentes.CampoTexto txtVencimiento;
    // End of variables declaration//GEN-END:variables

}
