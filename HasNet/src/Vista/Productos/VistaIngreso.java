package Vista.Productos;

import Utilidades.SelectorArchivos;
import Consumidor.DocumentoSoporte.ConsumidorDocumentoSoporte;
import Controlador.Alertas.ControladorAlertas;
import Enums.EstadosDetalleProducto;
import Impresiones.ImpresionesIngresos.GeneradorReporteIngreso;
import Procesos.Compras.Servicio.ServicioAnulacionCompras;
import Dao.Configuraciones.DaoResoluciones;
import Enums.TipoDocumento;
import Enums.TipoProducto;
import Utilidades.Contactos.Bodegas;
import Modelo.DocumentoSoporte.Entrada.ModeloDocumentoSoporte;
import Modelo.DocumentosElectronicos.ModeloDescuentos;
import Modelo.DocumentosElectronicos.ModeloDetalleImpuestos;
import Modelo.DocumentosElectronicos.ModeloDetalleProductos;
import Modelo.Inventario.DetalleProducto;
import Modelo.Inventario.MovimientoInventario;
import Modelo.Inventario.UltimoPonderado;
import Modelo.Maestra.ModeloResolucion;
import Modelo.Productos.ResultadoPluProducto;
import Utilidades.Constantes;
import Validaciones.Compras.squemaCompras;
import Validaciones.DocumentoSoporte.squemaDocumentoSoporte;
import Utilidades.ImportacionesExcel.DescargadorPlantillas;
import Utilidades.ImportacionesExcel.PlantillaCompra;
import Modelo.Inventario.LineaImportacionCompra;
import Modelo.Inventario.ResultadoImportacionCompra;
import Procesos.Inventario.Servicio.ServicioImportacionCompra;
import clases.Cartera.ndCxp;
import clases.IconCellRenderer;
import clases.Instancias;
import clases.big;
import clases.metodosGenerales;
import clases.productos.ndCompra;
import clases.productos.ndIngreso;
import Modelo.Productos.ModeloProducto;
import Modelo.Contactos.ModeloContacto;
import Procesos.Inventario.Dao.DaoDetalleProducto;
import Procesos.Inventario.Servicio.ServicioActualizacionPonderado;
import java.time.LocalDate;
import Procesos.Inventario.Servicio.ServicioInventario;
import Utilidades.DatosMaestra;
import Utilidades.DetalleProducto.UtilidadesDetalleProducto;
import Utilidades.DocumentosElectronicos;
import Utilidades.Numeros;
import Utilidades.Utilidades;
import Dao.Productos.DaoProducto;
import formularios.Ventas.dlgTipoDescuento;
import Procesos.Inventario.Vista.VistaMovimientoDetalleProducto;
import Vista.Contactos.VistaBuscadorContactos;
import java.awt.Color;
import java.awt.Event;
import java.awt.Image;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.SQLException;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.swing.Icon;
import javax.swing.ImageIcon;
import javax.swing.JComponent;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JScrollBar;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableModel;

public class VistaIngreso extends javax.swing.JPanel implements ReceptorDetallado {

    private final ServicioActualizacionPonderado servicioActualizacionPonderado = new ServicioActualizacionPonderado();

    private final DocumentosElectronicos documentosElectronicos = new DocumentosElectronicos();
    private final ConsumidorDocumentoSoporte consumidorDocumentoSoporte = new ConsumidorDocumentoSoporte();
    private final ControladorAlertas alertas = new ControladorAlertas();
    private final squemaCompras squemaCompras = new squemaCompras();
    private final squemaDocumentoSoporte squemaDocumentoSoporte = new squemaDocumentoSoporte();
    private ModeloContacto DATOS_CLIENTE_CARGADO = null;

    private final DaoResoluciones daoResoluciones = new DaoResoluciones();
    private final DaoDetalleProducto daoDetalleProducto = new DaoDetalleProducto();
    private final DaoProducto daoProducto = new DaoProducto();

    DefaultTableModel modeloComprobantes;

    private static final String PREFIJO_ORDEN_COMPRA = "ORDENCOMPRA-";
    private static final String ESTADO_ORDEN_REALIZADA = "REALIZADO";
    private String ordenCompraEnEdicion = null;
    private String ordenCompraOrigen = null;

    private boolean DESCUENTO_GENERAL_CARGADO = false;
    private static final String DESCUENTO_IMPORTADO = "DESCUENTO_NO_CONDICIONADO///DESCUENTO_GENERAL///";
    private final String tipoProceso;

    String simbolo = "";
    DefaultTableModel modeloProductos;
    DefaultTableModel modeloDetalleProductos;
    metodosGenerales metodos = new metodosGenerales();
    Instancias instancias;
    int ultFila;

    private boolean plu = false, saltarPasos = false, cancelarCompra = false, preguntaLimpiar = true;
    private Vista.Tesoreria.VistaMediosPagoGasto mediosPagoGasto;

    DecimalFormat df = new DecimalFormat("#.00");
    Icon icono = null;

    public boolean isCancelarCompra() {
        return cancelarCompra;
    }

    public void setCancelarCompra(boolean cancelarCompra) {
        this.cancelarCompra = cancelarCompra;
    }

    public VistaIngreso(String tipo) {
        initComponents();
        Vista.Estilos.TotalEnLetras.aplicar(txtTotal, txtTotalInformacion);

        instancias = Instancias.getInstancias();
        simbolo = instancias.getSimbolo();

        tblProductos.setDefaultRenderer(Object.class, new IconCellRenderer());
        ImageIcon fot = new ImageIcon(getClass().getResource("/imagenes/productos/eliminar.png"));
        icono = new ImageIcon(fot.getImage().getScaledInstance(30, 25, Image.SCALE_DEFAULT));

        jtblComprobantes.setVisible(false);
        pnlInvisible.setVisible(false);
        pnlDatosAdicionales.setVisible(false);
        txtTotal.addPropertyChangeListener("text", evt -> txtTotalInformacion.setText("Total: " + txtTotal.getText()));
        txtTotalInformacion.setText("Total: " + txtTotal.getText());
        setBorder(null);
        repaint();

        modeloProductos = (DefaultTableModel) tblProductos.getModel();
        modeloDetalleProductos = (DefaultTableModel) tblDetalle.getModel();
        modeloComprobantes = (DefaultTableModel) tblComprobantes.getModel();

        txtFechaFactura.setFormat(2);
        txtFechaFactura.setText(metodosGenerales.fecha());
        txtVencimiento.setText(metodosGenerales.fecha());

        this.tipoProceso = tipo;
        setTipo(tipo);

        //Inventario bodegas
        tblProductos.getColumnModel().getColumn(19).setMinWidth(0);
        tblProductos.getColumnModel().getColumn(19).setPreferredWidth(0);
        tblProductos.getColumnModel().getColumn(19).setMaxWidth(0);

        pnlFormulario.registerKeyboardAction(accion("guardar"), "guardar", KeyStroke.getKeyStroke(KeyEvent.VK_G, Event.CTRL_MASK), JComponent.WHEN_IN_FOCUSED_WINDOW);
        pnlFormulario.registerKeyboardAction(accion("limpiar"), "limpiar", KeyStroke.getKeyStroke(KeyEvent.VK_L, Event.CTRL_MASK), JComponent.WHEN_IN_FOCUSED_WINDOW);
        pnlFormulario.registerKeyboardAction(accion("proveedor"), "proveedor", KeyStroke.getKeyStroke(KeyEvent.VK_T, Event.CTRL_MASK), JComponent.WHEN_IN_FOCUSED_WINDOW);
        pnlFormulario.registerKeyboardAction(accion("productos"), "productos", KeyStroke.getKeyStroke(KeyEvent.VK_P, Event.CTRL_MASK), JComponent.WHEN_IN_FOCUSED_WINDOW);
        pnlFormulario.registerKeyboardAction(accion("valor"), "valor", KeyStroke.getKeyStroke(KeyEvent.VK_V, Event.ALT_MASK), JComponent.WHEN_IN_FOCUSED_WINDOW);
        pnlFormulario.registerKeyboardAction(accion("cantidad"), "cantidad", KeyStroke.getKeyStroke(KeyEvent.VK_C, Event.ALT_MASK), JComponent.WHEN_IN_FOCUSED_WINDOW);

        txtCantidad.setText(DatosMaestra.getCantidadEstablecidaAlCargar());

        configurarBotonesHerramientas();
        aplicarDisenoFormulario();

        if (!instancias.getRegimen().equals("")) {
            txtTotalIva.setVisible(false);
            txtIva.setVisible(false);
            etiqTotal1.setVisible(false);
            txtTotalImpoconsumo.setVisible(false);
            jCheckBox1.setVisible(false);
            txtRiva.setVisible(false);
            cmbRtf.setVisible(false);
            txtRtf.setVisible(false);
            lbSubtotal.setText("Subtotal:");
        }

        if (!DatosMaestra.isImprimirCodigo()) {
            tblProductos.getColumnModel().getColumn(0).setMinWidth(0);
            tblProductos.getColumnModel().getColumn(0).setPreferredWidth(0);
            tblProductos.getColumnModel().getColumn(0).setMaxWidth(0);
        }

        if (DatosMaestra.isDescuentoValor()) {
            tblProductos.getColumnModel().getColumn(5).setMinWidth(0);
            tblProductos.getColumnModel().getColumn(5).setPreferredWidth(0);
            tblProductos.getColumnModel().getColumn(5).setMaxWidth(0);
        } else {
            tblProductos.getColumnModel().getColumn(6).setMinWidth(0);
            tblProductos.getColumnModel().getColumn(6).setPreferredWidth(0);
            tblProductos.getColumnModel().getColumn(6).setMaxWidth(0);
        }
        txtCodigoProducto.requestFocus();
    }

    public final void setTipo(String tipo) {

        switch (tipo) {
            case "ingreso":
                lbFacturaNo.setText("Ingreso No.");
                lbFechaFactura.setText("Fecha Compra");
                jtblComprobantes.setVisible(true);
                cargarPreCompra();
                actualizarTablaResoluciones();
                break;
            case "ordenCompra":
                lbFacturaNo.setText("Orden No.");
                lbNoFactura.setText((String) instancias.getSql().getNumConsecutivo("ORDENCOMPRA")[0]);
                lbFechaFactura.setText("Fecha Orden");

                txtNumero.setVisible(false);
                cmbTipo.setVisible(false);
                lbTipo.setVisible(false);
                lbNumero.setVisible(false);

                lbCargar.setText(textoEtiquetaCargar());
                txtCargarCompra.setToolTipText("Número de la orden de compra pendiente a modificar");

                txtDiasPlazo.setVisible(false);
                lbDiasPlazo.setVisible(false);
                lbTipoEgreso.setVisible(false);
                cmbTipoEgreso.setVisible(false);
                break;
            default:
                break;
        }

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
                    case "guardar":
                        if ((btnGuardar.isEnabled()) && (btnGuardar.isVisible())) {
                            btnGuardarActionPerformed(null);
                        }
                        break;
                    case "proveedor":
                        if ((btnBuscTerceros.isEnabled()) && (btnBuscTerceros.isVisible())) {
                            btnBuscTercerosActionPerformed(null);
                        }
                        break;
                    case "productos":
                        if ((btnBusProd.isEnabled()) && (btnBusProd.isVisible())) {
                            btnBusProdActionPerformed(null);
                        }
                        break;
                    case "valor":
                        if (tblProductos.getSelectedRow() > -1) {
                            tblProductos.editCellAt(tblProductos.getSelectedRow(), 2);
                            tblProductos.setColumnSelectionInterval(2, 2);
                            tblProductos.transferFocus();
                        }
                        break;
                    case "cantidad":
                        if (tblProductos.getSelectedRow() > -1) {
                            tblProductos.editCellAt(tblProductos.getSelectedRow(), 3);
                            tblProductos.setColumnSelectionInterval(3, 3);
                            tblProductos.transferFocus();
                        }
                        break;
                    case "cargarAutomatico":
                        break;
                }
            }
        };
        return a;
    }

    public boolean isPlu() {
        return plu;
    }

    public void setPlu(boolean plu) {
        this.plu = plu;
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPopupMenu1 = new javax.swing.JPopupMenu();
        popBorrar = new javax.swing.JMenuItem();
        grpTipoDescuento = new javax.swing.ButtonGroup();
        buttonGroup1 = new javax.swing.ButtonGroup();
        pnlFormulario = new javax.swing.JPanel();
        pblBotones = new Vista.Estilos.Componentes.PanelTarjeta();
        txtCodigoProducto = new Vista.Estilos.Componentes.CampoTexto();
        lbProducto = new Vista.Estilos.Componentes.Etiqueta();
        btnBusProd = new Vista.Estilos.Componentes.BotonAccion();
        lbProducto2 = new Vista.Estilos.Componentes.Etiqueta();
        txtCantidad = new Vista.Estilos.Componentes.CampoTexto();
        lbCargar = new Vista.Estilos.Componentes.Etiqueta();
        txtCargarCompra = new Vista.Estilos.Componentes.CampoTexto();
        lbVendedor1 = new Vista.Estilos.Componentes.Etiqueta();
        txtPorcentaje = new Vista.Estilos.Componentes.CampoTexto();
        scrollTblProductos = new javax.swing.JScrollPane();
        tblProductos = new Vista.Estilos.Componentes.TablaEstilo();
        jPanel10 = new javax.swing.JPanel();
        btnGuardar = new Vista.Estilos.Componentes.BotonAccion();
        btnLimpiar = new Vista.Estilos.Componentes.BotonAccion();
        sepTotal = new javax.swing.JSeparator();
        etiqTotal = new Vista.Estilos.Componentes.Etiqueta();
        txtTotal = new Vista.Estilos.Componentes.Etiqueta();
        lbNumero1 = new Vista.Estilos.Componentes.Etiqueta();
        lbNumero2 = new Vista.Estilos.Componentes.Etiqueta();
        txtCantProductos = new Vista.Estilos.Componentes.Etiqueta();
        txtCantUnidades = new Vista.Estilos.Componentes.Etiqueta();
        btnInformacionAdicional = new Vista.Estilos.Componentes.BotonAccion();
        btnInformacionProductos = new Vista.Estilos.Componentes.BotonAccion();
        pnlInvisible = new javax.swing.JPanel();
        lbNoFactura = new Vista.Estilos.Componentes.Etiqueta();
        lbFacturaNo = new Vista.Estilos.Componentes.Etiqueta();
        jScrollPane3 = new javax.swing.JScrollPane();
        tblDetalle = new Vista.Estilos.Componentes.TablaEstilo();
        txtVencimiento = new datechooser.beans.DateChooserCombo();
        pnlDatosAdicionales = new javax.swing.JPanel();
        jPanel1 = new javax.swing.JPanel();
        lbNit = new Vista.Estilos.Componentes.Etiqueta();
        txtNit = new Vista.Estilos.Componentes.CampoTexto();
        lbNombre = new Vista.Estilos.Componentes.Etiqueta();
        txtNombre = new Vista.Estilos.Componentes.CampoTexto();
        btnBuscTerceros = new Vista.Estilos.Componentes.BotonAccion();
        lbNombre1 = new Vista.Estilos.Componentes.Etiqueta();
        txtTelefono = new Vista.Estilos.Componentes.CampoTexto();
        lbNumero3 = new Vista.Estilos.Componentes.Etiqueta();
        cmbTipoImpresion = new Vista.Estilos.Componentes.CampoLista();
        jtblComprobantes = new javax.swing.JScrollPane();
        tblComprobantes = new Vista.Estilos.Componentes.TablaEstilo();
        lbFechaFactura = new Vista.Estilos.Componentes.Etiqueta();
        txtFechaFactura = new datechooser.beans.DateChooserCombo();
        lbTipo = new Vista.Estilos.Componentes.Etiqueta();
        cmbTipo = new Vista.Estilos.Componentes.CampoLista();
        lbNumero = new Vista.Estilos.Componentes.Etiqueta();
        lbDiasPlazo = new Vista.Estilos.Componentes.Etiqueta();
        txtDiasPlazo = new Vista.Estilos.Componentes.CampoTexto();
        lbTipoEgreso = new Vista.Estilos.Componentes.Etiqueta();
        cmbTipoEgreso = new Vista.Estilos.Componentes.CampoLista();
        txtNumero = new Vista.Estilos.Componentes.CampoTexto();
        lbProducto1 = new Vista.Estilos.Componentes.Etiqueta();
        jScrollPane2 = new javax.swing.JScrollPane();
        txtObservaciones = new javax.swing.JTextArea();
        jPanel13 = new javax.swing.JPanel();
        txtTotalInformacion = new Vista.Estilos.Componentes.Etiqueta();
        lbSubtotal = new Vista.Estilos.Componentes.Etiqueta();
        txtIva = new Vista.Estilos.Componentes.Etiqueta();
        lbTotalDescuento = new Vista.Estilos.Componentes.Etiqueta();
        txtSubTotal = new Vista.Estilos.Componentes.Etiqueta();
        etiqTotal1 = new Vista.Estilos.Componentes.Etiqueta();
        txtTotalDescuentos = new Vista.Estilos.Componentes.Etiqueta();
        txtTotalIva = new Vista.Estilos.Componentes.Etiqueta();
        txtTotalImpoconsumo = new Vista.Estilos.Componentes.Etiqueta();
        cmbRtf = new Vista.Estilos.Componentes.CampoLista();
        jCheckBox1 = new javax.swing.JCheckBox();
        txtRtf = new Vista.Estilos.Componentes.Etiqueta();
        txtRiva = new Vista.Estilos.Componentes.Etiqueta();
        btnImportarExcel = new Vista.Estilos.Componentes.BotonAccion();
        btnImportarExcel1 = new Vista.Estilos.Componentes.BotonAccion();
        btnImportarExcel2 = new Vista.Estilos.Componentes.BotonAccion();

        popBorrar.setFont(new java.awt.Font("Arial", 1, 14)); // NOI18N
        popBorrar.setIcon(new javax.swing.ImageIcon(getClass().getResource("/imagenes/comun/eliminar-cancelar-icono-4935-16.png"))); // NOI18N
        popBorrar.setText("Borrar");
        popBorrar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                popBorrarActionPerformed(evt);
            }
        });
        jPopupMenu1.add(popBorrar);

        pnlFormulario.setBackground(new java.awt.Color(251, 252, 253));
        pnlFormulario.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                pnlFormularioMouseClicked(evt);
            }
        });

        txtCodigoProducto.setFont(new java.awt.Font("Arial", 0, 11)); // NOI18N
        txtCodigoProducto.setName("combo"); // NOI18N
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

        lbProducto.setText("Producto:");
        lbProducto.setFont(new java.awt.Font("Arial", 1, 16)); // NOI18N
        lbProducto.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                lbProductoKeyReleased(evt);
            }
        });

        btnBusProd.setIcon(new javax.swing.ImageIcon(getClass().getResource("/imagenes/comun/buscar1.png"))); // NOI18N
        btnBusProd.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnBusProdActionPerformed(evt);
            }
        });

        lbProducto2.setText("Cantidad:");
        lbProducto2.setFont(new java.awt.Font("Arial", 1, 16)); // NOI18N
        lbProducto2.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                lbProducto2KeyReleased(evt);
            }
        });

        txtCantidad.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        txtCantidad.setDisabledTextColor(new java.awt.Color(0, 0, 0));
        txtCantidad.setEnabled(false);
        txtCantidad.setFont(new java.awt.Font("Arial", 0, 18)); // NOI18N
        txtCantidad.setName("combo"); // NOI18N
        txtCantidad.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtCantidadActionPerformed(evt);
            }
        });
        txtCantidad.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusGained(java.awt.event.FocusEvent evt) {
                txtCantidadFocusGained(evt);
            }
        });
        txtCantidad.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtCantidadKeyReleased(evt);
            }
        });

        lbCargar.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        lbCargar.setText("Cargar compra:");
        lbCargar.setFont(new java.awt.Font("Arial", 0, 16)); // NOI18N

        txtCargarCompra.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        txtCargarCompra.setDisabledTextColor(new java.awt.Color(0, 0, 0));
        txtCargarCompra.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        txtCargarCompra.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtCargarCompraKeyReleased(evt);
            }
        });

        lbVendedor1.setText("Descuento general:");
        lbVendedor1.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        lbVendedor1.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                lbVendedor1MouseClicked(evt);
            }
        });

        txtPorcentaje.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        txtPorcentaje.setText("0");
        txtPorcentaje.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusGained(java.awt.event.FocusEvent evt) {
                txtPorcentajeFocusGained(evt);
            }
        });
        txtPorcentaje.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                txtPorcentajeMouseClicked(evt);
            }
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                txtPorcentajeMouseEntered(evt);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                txtPorcentajeMouseExited(evt);
            }
        });
        txtPorcentaje.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtPorcentajeKeyReleased(evt);
            }
        });

        javax.swing.GroupLayout pblBotonesLayout = new javax.swing.GroupLayout(pblBotones);
        pblBotones.setLayout(pblBotonesLayout);
        pblBotonesLayout.setHorizontalGroup(
            pblBotonesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pblBotonesLayout.createSequentialGroup()
                .addGap(5, 5, 5)
                .addComponent(lbProducto2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(txtCantidad, javax.swing.GroupLayout.PREFERRED_SIZE, 44, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(10, 10, 10)
                .addComponent(lbProducto, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(txtCodigoProducto, javax.swing.GroupLayout.DEFAULT_SIZE, 375, Short.MAX_VALUE)
                .addGap(0, 0, 0)
                .addComponent(btnBusProd, javax.swing.GroupLayout.PREFERRED_SIZE, 42, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(34, 34, 34)
                .addComponent(lbCargar, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(txtCargarCompra, javax.swing.GroupLayout.PREFERRED_SIZE, 100, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(15, 15, 15)
                .addComponent(lbVendedor1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(txtPorcentaje, javax.swing.GroupLayout.PREFERRED_SIZE, 60, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(10, 10, 10))
        );
        pblBotonesLayout.setVerticalGroup(
            pblBotonesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pblBotonesLayout.createSequentialGroup()
                .addGap(5, 5, 5)
                .addGroup(pblBotonesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(btnBusProd, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(pblBotonesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(txtCantidad, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(lbProducto, javax.swing.GroupLayout.PREFERRED_SIZE, 27, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(lbProducto2, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(txtCodigoProducto, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(txtCargarCompra, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(lbVendedor1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(txtPorcentaje, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(lbCargar, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(5, 5, 5))
        );

        tblProductos.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Codigo", "Descripcion", "Valor/Unit", "Cant", "Subtotal", "Desc %", "Desc", "Iva%", "Impo%", "Impo", "Medida", "Ultimo costo", "Lista 1 (Vacio)", "plu", "cant", "Ponderado", "% Aum (Vacio)", "Utilidad", "% Rent.", "Bodega", "Impoconsumo", "Total", "Iva", "Borrar", "idSistema", "Descuento"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, true, true, false, true, true, false, false, false, false, false, true, false, false, false, true, false, false, true, false, false, true, false, true, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tblProductos.setComponentPopupMenu(jPopupMenu1);
        tblProductos.setFont(new java.awt.Font("Arial", 0, 15)); // NOI18N
        tblProductos.setRowHeight(25);
        tblProductos.getTableHeader().setReorderingAllowed(false);
        tblProductos.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tblProductosMouseClicked(evt);
            }
        });
        tblProductos.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                tblProductosKeyPressed(evt);
            }
            public void keyReleased(java.awt.event.KeyEvent evt) {
                tblProductosKeyReleased(evt);
            }
        });
        scrollTblProductos.setViewportView(tblProductos);
        if (tblProductos.getColumnModel().getColumnCount() > 0) {
            tblProductos.getColumnModel().getColumn(0).setMinWidth(100);
            tblProductos.getColumnModel().getColumn(0).setPreferredWidth(200);
            tblProductos.getColumnModel().getColumn(0).setMaxWidth(300);
            tblProductos.getColumnModel().getColumn(2).setMinWidth(100);
            tblProductos.getColumnModel().getColumn(2).setPreferredWidth(120);
            tblProductos.getColumnModel().getColumn(2).setMaxWidth(150);
            tblProductos.getColumnModel().getColumn(3).setMinWidth(60);
            tblProductos.getColumnModel().getColumn(3).setPreferredWidth(65);
            tblProductos.getColumnModel().getColumn(3).setMaxWidth(80);
            tblProductos.getColumnModel().getColumn(4).setMinWidth(100);
            tblProductos.getColumnModel().getColumn(4).setPreferredWidth(120);
            tblProductos.getColumnModel().getColumn(4).setMaxWidth(150);
            tblProductos.getColumnModel().getColumn(5).setMinWidth(40);
            tblProductos.getColumnModel().getColumn(5).setPreferredWidth(45);
            tblProductos.getColumnModel().getColumn(5).setMaxWidth(50);
            tblProductos.getColumnModel().getColumn(6).setMinWidth(60);
            tblProductos.getColumnModel().getColumn(6).setPreferredWidth(80);
            tblProductos.getColumnModel().getColumn(6).setMaxWidth(120);
            tblProductos.getColumnModel().getColumn(7).setMinWidth(30);
            tblProductos.getColumnModel().getColumn(7).setPreferredWidth(45);
            tblProductos.getColumnModel().getColumn(7).setMaxWidth(55);
            tblProductos.getColumnModel().getColumn(8).setMinWidth(30);
            tblProductos.getColumnModel().getColumn(8).setPreferredWidth(45);
            tblProductos.getColumnModel().getColumn(8).setMaxWidth(55);
            tblProductos.getColumnModel().getColumn(9).setMinWidth(0);
            tblProductos.getColumnModel().getColumn(9).setPreferredWidth(0);
            tblProductos.getColumnModel().getColumn(9).setMaxWidth(0);
            tblProductos.getColumnModel().getColumn(10).setMinWidth(50);
            tblProductos.getColumnModel().getColumn(10).setPreferredWidth(70);
            tblProductos.getColumnModel().getColumn(10).setMaxWidth(80);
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
            tblProductos.getColumnModel().getColumn(17).setMinWidth(0);
            tblProductos.getColumnModel().getColumn(17).setPreferredWidth(0);
            tblProductos.getColumnModel().getColumn(17).setMaxWidth(0);
            tblProductos.getColumnModel().getColumn(18).setMinWidth(0);
            tblProductos.getColumnModel().getColumn(18).setPreferredWidth(0);
            tblProductos.getColumnModel().getColumn(18).setMaxWidth(0);
            tblProductos.getColumnModel().getColumn(19).setMinWidth(0);
            tblProductos.getColumnModel().getColumn(19).setPreferredWidth(0);
            tblProductos.getColumnModel().getColumn(19).setMaxWidth(0);
            tblProductos.getColumnModel().getColumn(20).setMinWidth(0);
            tblProductos.getColumnModel().getColumn(20).setPreferredWidth(0);
            tblProductos.getColumnModel().getColumn(20).setMaxWidth(0);
            tblProductos.getColumnModel().getColumn(21).setMinWidth(100);
            tblProductos.getColumnModel().getColumn(21).setPreferredWidth(120);
            tblProductos.getColumnModel().getColumn(21).setMaxWidth(150);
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
        }

        jPanel10.setBackground(new java.awt.Color(251, 252, 253));

        btnGuardar.setText("GUARDAR");
        btnGuardar.setVariante("PRIMARIO");
        btnGuardar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnGuardarActionPerformed(evt);
            }
        });

        btnLimpiar.setText("LIMPIAR");
        btnLimpiar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnLimpiarActionPerformed(evt);
            }
        });

        sepTotal.setForeground(new java.awt.Color(221, 226, 232));
        sepTotal.setOrientation(javax.swing.SwingConstants.VERTICAL);

        etiqTotal.setText("Total:");
        etiqTotal.setFont(new java.awt.Font("Arial", 1, 22)); // NOI18N

        txtTotal.setText("$ 0");
        txtTotal.setFont(new java.awt.Font("Arial", 0, 20)); // NOI18N

        lbNumero1.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        lbNumero1.setText("Productos:");
        lbNumero1.setFont(new java.awt.Font("Arial", 0, 16)); // NOI18N

        lbNumero2.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        lbNumero2.setText("Unidades:");
        lbNumero2.setFont(new java.awt.Font("Arial", 0, 16)); // NOI18N

        txtCantProductos.setText("0");
        txtCantProductos.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N

        txtCantUnidades.setText("0");
        txtCantUnidades.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N

        btnInformacionAdicional.setText("INFORMACIÓN ADICIONAL");
        btnInformacionAdicional.setToolTipText("Proveedor, comprobante, fechas, plazo, observaciones e impuestos");
        btnInformacionAdicional.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnInformacionAdicionalActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel10Layout = new javax.swing.GroupLayout(jPanel10);
        jPanel10.setLayout(jPanel10Layout);
        jPanel10Layout.setHorizontalGroup(
            jPanel10Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel10Layout.createSequentialGroup()
                .addGap(0, 0, 0)
                .addComponent(btnGuardar, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(8, 8, 8)
                .addComponent(btnLimpiar, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(8, 8, 8)
                .addComponent(btnInformacionAdicional, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGroup(jPanel10Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(lbNumero1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(lbNumero2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel10Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(txtCantUnidades, javax.swing.GroupLayout.DEFAULT_SIZE, 60, Short.MAX_VALUE)
                    .addComponent(txtCantProductos, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(14, 14, 14)
                .addComponent(sepTotal, javax.swing.GroupLayout.PREFERRED_SIZE, 2, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(14, 14, 14)
                .addComponent(etiqTotal, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(6, 6, 6)
                .addComponent(txtTotal, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, 0))
        );
        jPanel10Layout.setVerticalGroup(
            jPanel10Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel10Layout.createSequentialGroup()
                .addGap(3, 3, 3)
                .addGroup(jPanel10Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lbNumero2)
                    .addComponent(txtCantUnidades))
                .addGap(2, 2, 2)
                .addGroup(jPanel10Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lbNumero1)
                    .addComponent(txtCantProductos)))
            .addGroup(jPanel10Layout.createSequentialGroup()
                .addGap(10, 10, 10)
                .addGroup(jPanel10Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(etiqTotal)
                    .addComponent(txtTotal, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)))
            .addGroup(jPanel10Layout.createSequentialGroup()
                .addGroup(jPanel10Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel10Layout.createSequentialGroup()
                        .addGap(3, 3, 3)
                        .addGroup(jPanel10Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(btnGuardar, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(btnLimpiar, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(btnInformacionAdicional, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)))
                    .addGroup(jPanel10Layout.createSequentialGroup()
                        .addGap(5, 5, 5)
                        .addComponent(sepTotal, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(3, 3, 3))
        );

        btnInformacionProductos.setIcon(new Vista.Estilos.IconoAccion(Vista.Estilos.IconoAccion.Tipo.AGREGAR, new java.awt.Color(31, 97, 141)));
        btnInformacionProductos.setToolTipText("Análisis de costos y utilidades");
        btnInformacionProductos.setVariante("INFORMATIVO");
        btnInformacionProductos.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnInformacionProductosActionPerformed(evt);
            }
        });

        pnlInvisible.setBackground(new java.awt.Color(251, 252, 253));

        lbNoFactura.setBorder(javax.swing.BorderFactory.createEtchedBorder());
        lbNoFactura.setForeground(new java.awt.Color(255, 0, 0));
        lbNoFactura.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lbNoFactura.setText("3");
        lbNoFactura.setFont(new java.awt.Font("Arial", 1, 18)); // NOI18N

        lbFacturaNo.setBackground(new java.awt.Color(204, 204, 204));
        lbFacturaNo.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lbFacturaNo.setText("Ingreso No.");
        lbFacturaNo.setFont(new java.awt.Font("Arial", 1, 14)); // NOI18N
        lbFacturaNo.setOpaque(true);

        tblDetalle.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Cod", "Imei", "Lote", "F.Vence", "Temp", "cant", "descripcion", "color", "talla"
            }
        ));
        jScrollPane3.setViewportView(tblDetalle);

        txtVencimiento.setFieldFont(new java.awt.Font("Arial", java.awt.Font.PLAIN, 12));

        javax.swing.GroupLayout pnlInvisibleLayout = new javax.swing.GroupLayout(pnlInvisible);
        pnlInvisible.setLayout(pnlInvisibleLayout);
        pnlInvisibleLayout.setHorizontalGroup(
            pnlInvisibleLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlInvisibleLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(pnlInvisibleLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(pnlInvisibleLayout.createSequentialGroup()
                        .addComponent(jScrollPane3, javax.swing.GroupLayout.PREFERRED_SIZE, 918, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtVencimiento, javax.swing.GroupLayout.DEFAULT_SIZE, 159, Short.MAX_VALUE)
                        .addContainerGap())
                    .addGroup(pnlInvisibleLayout.createSequentialGroup()
                        .addComponent(lbFacturaNo, javax.swing.GroupLayout.PREFERRED_SIZE, 130, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(lbNoFactura, javax.swing.GroupLayout.PREFERRED_SIZE, 100, javax.swing.GroupLayout.PREFERRED_SIZE))))
        );
        pnlInvisibleLayout.setVerticalGroup(
            pnlInvisibleLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlInvisibleLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(pnlInvisibleLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lbFacturaNo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lbNoFactura, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(pnlInvisibleLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jScrollPane3, javax.swing.GroupLayout.PREFERRED_SIZE, 0, Short.MAX_VALUE)
                    .addGroup(pnlInvisibleLayout.createSequentialGroup()
                        .addComponent(txtVencimiento, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(0, 64, Short.MAX_VALUE)))
                .addContainerGap())
        );

        pnlDatosAdicionales.setBackground(new java.awt.Color(251, 252, 253));

        jPanel1.setBackground(new java.awt.Color(251, 252, 253));
        jPanel1.setMaximumSize(new java.awt.Dimension(580, 580));

        lbNit.setText("Nit:");
        lbNit.setFont(new java.awt.Font("Arial", 1, 16)); // NOI18N

        txtNit.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        txtNit.setName("CC/NIT"); // NOI18N
        txtNit.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtNitKeyReleased(evt);
            }
        });

        lbNombre.setText("Proveedor:");
        lbNombre.setFont(new java.awt.Font("Arial", 0, 16)); // NOI18N

        txtNombre.setEditable(false);
        txtNombre.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        txtNombre.setName("Nombre"); // NOI18N

        btnBuscTerceros.setIcon(new javax.swing.ImageIcon(getClass().getResource("/imagenes/comun/buscar1.png"))); // NOI18N
        btnBuscTerceros.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnBuscTercerosActionPerformed(evt);
            }
        });

        lbNombre1.setText("Teléfono:");
        lbNombre1.setFont(new java.awt.Font("Arial", 0, 16)); // NOI18N

        txtTelefono.setEditable(false);
        txtTelefono.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        txtTelefono.setName("Nombre"); // NOI18N

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(0, 0, 0)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(lbNit, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(lbNombre, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(lbNombre1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(5, 5, 5)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addComponent(txtNit, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addGap(0, 0, 0)
                        .addComponent(btnBuscTerceros, javax.swing.GroupLayout.PREFERRED_SIZE, 43, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(txtNombre, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(txtTelefono, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(5, 5, 5))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(5, 5, 5)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                    .addComponent(txtNit, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, 30, Short.MAX_VALUE)
                    .addComponent(btnBuscTerceros, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, 30, Short.MAX_VALUE)
                    .addComponent(lbNit, javax.swing.GroupLayout.DEFAULT_SIZE, 30, Short.MAX_VALUE))
                .addGap(3, 3, 3)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(txtNombre, javax.swing.GroupLayout.DEFAULT_SIZE, 30, Short.MAX_VALUE)
                    .addComponent(lbNombre, javax.swing.GroupLayout.DEFAULT_SIZE, 30, Short.MAX_VALUE))
                .addGap(3, 3, 3)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(lbNombre1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(txtTelefono, javax.swing.GroupLayout.DEFAULT_SIZE, 29, Short.MAX_VALUE))
                .addGap(3, 3, 3))
        );

        lbNumero3.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        lbNumero3.setText("Tipo Impresión");
        lbNumero3.setFont(new java.awt.Font("Arial", 0, 16)); // NOI18N

        cmbTipoImpresion.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "CARTA", "MEDIA CARTA", "POS" }));
        cmbTipoImpresion.setFont(new java.awt.Font("Arial", 0, 12)); // NOI18N
        cmbTipoImpresion.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cmbTipoImpresionActionPerformed(evt);
            }
        });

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
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                tblComprobantesMouseEntered(evt);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                tblComprobantesMouseExited(evt);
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
            tblComprobantes.getColumnModel().getColumn(7).setPreferredWidth(100);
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

        lbFechaFactura.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        lbFechaFactura.setText("Fecha Factura");
        lbFechaFactura.setFont(new java.awt.Font("Arial", 1, 16)); // NOI18N

        txtFechaFactura.setFieldFont(new java.awt.Font("Arial", java.awt.Font.PLAIN, 12));
        txtFechaFactura.addCommitListener(new datechooser.events.CommitListener() {
            public void onCommit(datechooser.events.CommitEvent evt) {
                txtFechaFacturaOnCommit(evt);
            }
        });

        lbTipo.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        lbTipo.setText("Tipo");
        lbTipo.setFont(new java.awt.Font("Arial", 1, 16)); // NOI18N

        cmbTipo.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "FACTURA", "DOC. EQUIVALENTE", "OTRO INGRESO" }));
        cmbTipo.setFont(new java.awt.Font("Arial", 0, 11)); // NOI18N
        cmbTipo.setName("Tipo"); // NOI18N
        cmbTipo.addItemListener(new java.awt.event.ItemListener() {
            public void itemStateChanged(java.awt.event.ItemEvent evt) {
                cmbTipoItemStateChanged(evt);
            }
        });
        cmbTipo.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cmbTipoActionPerformed(evt);
            }
        });

        lbNumero.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        lbNumero.setText("Número");
        lbNumero.setFont(new java.awt.Font("Arial", 1, 16)); // NOI18N

        lbDiasPlazo.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        lbDiasPlazo.setText("Días Plazo");
        lbDiasPlazo.setFont(new java.awt.Font("Arial", 0, 16)); // NOI18N

        txtDiasPlazo.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        txtDiasPlazo.setToolTipText("Días de plazo para pagar esta factura.");
        txtDiasPlazo.setFont(new java.awt.Font("Arial", 1, 11)); // NOI18N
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

        lbTipoEgreso.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        lbTipoEgreso.setIcon(new Vista.Estilos.IconoAccion(Vista.Estilos.IconoAccion.Tipo.AYUDA, new java.awt.Color(52, 152, 219)));
        lbTipoEgreso.setText("Gasto");
        lbTipoEgreso.setToolTipText("<html>Solo aplica para compras de contado (sin días de plazo).<br><b>NO GENERAR:</b> no se registra el gasto.<br><b>LOCAL:</b> gasto visible en el cuadre de caja.<br><b>GENERAL:</b> gasto no visible en el cuadre de caja.</html>");
        lbTipoEgreso.setFont(new java.awt.Font("Arial", 0, 16)); // NOI18N
        lbTipoEgreso.setHorizontalTextPosition(javax.swing.SwingConstants.LEADING);

        cmbTipoEgreso.setModel(new javax.swing.DefaultComboBoxModel(new String[] { " ", "NO GENERAR", "LOCAL", "GENERAL" }));
        cmbTipoEgreso.setToolTipText("<html>Solo aplica para compras de contado (sin días de plazo).<br><b>NO GENERAR:</b> no se registra el egreso.<br><b>LOCAL:</b> egreso visible en el cuadre de caja.<br><b>GENERAL:</b> egreso no visible en el cuadre de caja.</html>");
        cmbTipoEgreso.setFont(new java.awt.Font("Arial", 0, 12)); // NOI18N
        cmbTipoEgreso.setName("Egreso"); // NOI18N

        txtNumero.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        txtNumero.setToolTipText("Número de factura del ingreso.");
        txtNumero.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        txtNumero.setName("Número Factura"); // NOI18N
        txtNumero.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtNumeroKeyReleased(evt);
            }
        });

        lbProducto1.setText("Observaciones");
        lbProducto1.setFont(new java.awt.Font("Arial", 0, 16)); // NOI18N
        lbProducto1.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                lbProducto1KeyReleased(evt);
            }
        });

        txtObservaciones.setColumns(20);
        txtObservaciones.setFont(new java.awt.Font("Arial", 0, 11)); // NOI18N
        txtObservaciones.setLineWrap(true);
        txtObservaciones.setRows(2);
        txtObservaciones.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                txtObservacionesMouseClicked(evt);
            }
        });
        jScrollPane2.setViewportView(txtObservaciones);

        jPanel13.setBackground(new java.awt.Color(251, 252, 253));

        txtTotalInformacion.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        txtTotalInformacion.setText("Total: 0");
        txtTotalInformacion.setFont(new java.awt.Font("Arial", 1, 22)); // NOI18N

        lbSubtotal.setText("Subtotal sin IVA:");
        lbSubtotal.setFont(new java.awt.Font("Arial", 0, 16)); // NOI18N

        txtIva.setText("IVA:");
        txtIva.setFont(new java.awt.Font("Arial", 0, 16)); // NOI18N

        lbTotalDescuento.setText("Descuentos:");
        lbTotalDescuento.setFont(new java.awt.Font("Arial", 0, 16)); // NOI18N

        txtSubTotal.setText("0");
        txtSubTotal.setFont(new java.awt.Font("Arial", 0, 16)); // NOI18N

        etiqTotal1.setText("Impoconsumo:");
        etiqTotal1.setFont(new java.awt.Font("Arial", 0, 16)); // NOI18N

        txtTotalDescuentos.setText("0");
        txtTotalDescuentos.setFont(new java.awt.Font("Arial", 0, 16)); // NOI18N

        txtTotalIva.setText("0");
        txtTotalIva.setFont(new java.awt.Font("Arial", 0, 16)); // NOI18N

        txtTotalImpoconsumo.setText("0");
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

        jCheckBox1.setBackground(new java.awt.Color(255, 255, 255));
        jCheckBox1.setFont(new java.awt.Font("Arial", 0, 16)); // NOI18N
        jCheckBox1.setText("Rete Iva");
        jCheckBox1.setBorder(null);
        jCheckBox1.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jCheckBox1.setHorizontalTextPosition(javax.swing.SwingConstants.LEFT);
        jCheckBox1.addItemListener(new java.awt.event.ItemListener() {
            public void itemStateChanged(java.awt.event.ItemEvent evt) {
                jCheckBox1ItemStateChanged(evt);
            }
        });
        jCheckBox1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jCheckBox1ActionPerformed(evt);
            }
        });

        txtRtf.setText("0");
        txtRtf.setFont(new java.awt.Font("Arial", 0, 16)); // NOI18N

        txtRiva.setText("0");
        txtRiva.setFont(new java.awt.Font("Arial", 0, 16)); // NOI18N

        javax.swing.GroupLayout jPanel13Layout = new javax.swing.GroupLayout(jPanel13);
        jPanel13.setLayout(jPanel13Layout);
        jPanel13Layout.setHorizontalGroup(
            jPanel13Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel13Layout.createSequentialGroup()
                .addGap(2, 2, 2)
                .addGroup(jPanel13Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel13Layout.createSequentialGroup()
                        .addGroup(jPanel13Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(lbSubtotal, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(txtIva, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(lbTotalDescuento, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(etiqTotal1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(jCheckBox1, javax.swing.GroupLayout.PREFERRED_SIZE, 110, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(jPanel13Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(txtSubTotal, javax.swing.GroupLayout.DEFAULT_SIZE, 113, Short.MAX_VALUE)
                            .addComponent(txtTotalIva, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(txtTotalDescuentos, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(txtTotalImpoconsumo, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(txtRiva, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
                    .addGroup(jPanel13Layout.createSequentialGroup()
                        .addComponent(cmbRtf, javax.swing.GroupLayout.PREFERRED_SIZE, 87, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(30, 30, 30)
                        .addComponent(txtRtf, javax.swing.GroupLayout.PREFERRED_SIZE, 115, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
            .addComponent(txtTotalInformacion, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        jPanel13Layout.setVerticalGroup(
            jPanel13Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel13Layout.createSequentialGroup()
                .addGap(5, 5, 5)
                .addComponent(txtTotalInformacion, javax.swing.GroupLayout.PREFERRED_SIZE, 35, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel13Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(txtSubTotal, javax.swing.GroupLayout.DEFAULT_SIZE, 22, Short.MAX_VALUE)
                    .addComponent(lbSubtotal, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(1, 1, 1)
                .addGroup(jPanel13Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(txtTotalIva, javax.swing.GroupLayout.DEFAULT_SIZE, 24, Short.MAX_VALUE)
                    .addComponent(txtIva, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(1, 1, 1)
                .addGroup(jPanel13Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lbTotalDescuento)
                    .addComponent(txtTotalDescuentos))
                .addGap(2, 2, 2)
                .addGroup(jPanel13Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(etiqTotal1)
                    .addComponent(txtTotalImpoconsumo))
                .addGap(0, 0, 0)
                .addGroup(jPanel13Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(jCheckBox1, javax.swing.GroupLayout.DEFAULT_SIZE, 26, Short.MAX_VALUE)
                    .addComponent(txtRiva, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(1, 1, 1)
                .addGroup(jPanel13Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(cmbRtf, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtRtf, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(5, 5, 5))
        );

        javax.swing.GroupLayout pnlDatosAdicionalesLayout = new javax.swing.GroupLayout(pnlDatosAdicionales);
        pnlDatosAdicionales.setLayout(pnlDatosAdicionalesLayout);
        pnlDatosAdicionalesLayout.setHorizontalGroup(
            pnlDatosAdicionalesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlDatosAdicionalesLayout.createSequentialGroup()
                .addGap(15, 15, 15)
                .addGroup(pnlDatosAdicionalesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jtblComprobantes, javax.swing.GroupLayout.PREFERRED_SIZE, 400, Short.MAX_VALUE)
                    .addComponent(lbProducto1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 400, Short.MAX_VALUE))
                .addGap(25, 25, 25)
                .addGroup(pnlDatosAdicionalesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(pnlDatosAdicionalesLayout.createSequentialGroup()
                        .addGroup(pnlDatosAdicionalesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(lbFechaFactura, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(lbTipo, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(lbNumero, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(lbDiasPlazo, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(lbTipoEgreso, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(lbNumero3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(pnlDatosAdicionalesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(txtFechaFactura, javax.swing.GroupLayout.DEFAULT_SIZE, 180, Short.MAX_VALUE)
                            .addComponent(cmbTipo, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(txtNumero, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(txtDiasPlazo, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(cmbTipoEgreso, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(cmbTipoImpresion, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
                    .addComponent(jPanel13, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(15, 15, 15))
        );
        pnlDatosAdicionalesLayout.setVerticalGroup(
            pnlDatosAdicionalesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlDatosAdicionalesLayout.createSequentialGroup()
                .addGap(10, 10, 10)
                .addGroup(pnlDatosAdicionalesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(pnlDatosAdicionalesLayout.createSequentialGroup()
                        .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(5, 5, 5)
                        .addComponent(jtblComprobantes, javax.swing.GroupLayout.PREFERRED_SIZE, 145, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(8, 8, 8)
                        .addComponent(lbProducto1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(0, 0, 0)
                        .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 70, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(pnlDatosAdicionalesLayout.createSequentialGroup()
                        .addGroup(pnlDatosAdicionalesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(lbFechaFactura, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(txtFechaFactura, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(3, 3, 3)
                        .addGroup(pnlDatosAdicionalesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(lbTipo, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(cmbTipo, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(3, 3, 3)
                        .addGroup(pnlDatosAdicionalesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(lbNumero, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(txtNumero, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(3, 3, 3)
                        .addGroup(pnlDatosAdicionalesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(lbDiasPlazo, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(txtDiasPlazo, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(3, 3, 3)
                        .addGroup(pnlDatosAdicionalesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(lbTipoEgreso, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(cmbTipoEgreso, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(3, 3, 3)
                        .addGroup(pnlDatosAdicionalesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(lbNumero3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(cmbTipoImpresion, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(10, 10, 10)
                        .addComponent(jPanel13, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(5, 5, 5))
        );

        btnImportarExcel.setText("IMPORTAR COMPRA");
        btnImportarExcel.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        btnImportarExcel.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnImportarExcelActionPerformed(evt);
            }
        });

        btnImportarExcel1.setText("DESCARGAR PLANTILLA");
        btnImportarExcel1.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        btnImportarExcel1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnImportarExcel1ActionPerformed(evt);
            }
        });

        btnImportarExcel2.setText("SOPORTES MERCANTILES");
        btnImportarExcel2.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        btnImportarExcel2.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnImportarExcel2ActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout pnlFormularioLayout = new javax.swing.GroupLayout(pnlFormulario);
        pnlFormulario.setLayout(pnlFormularioLayout);
        pnlFormularioLayout.setHorizontalGroup(
            pnlFormularioLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlFormularioLayout.createSequentialGroup()
                .addGap(5, 5, 5)
                .addGroup(pnlFormularioLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(pnlFormularioLayout.createSequentialGroup()
                        .addComponent(btnImportarExcel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnImportarExcel, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnImportarExcel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(pnlFormularioLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                        .addComponent(pnlInvisible, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(pnlDatosAdicionales, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGroup(pnlFormularioLayout.createSequentialGroup()
                            .addComponent(scrollTblProductos)
                            .addGap(4, 4, 4)
                            .addComponent(btnInformacionProductos, javax.swing.GroupLayout.PREFERRED_SIZE, 22, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addComponent(jPanel10, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(pblBotones, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
                .addGap(11, 11, 11))
        );
        pnlFormularioLayout.setVerticalGroup(
            pnlFormularioLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlFormularioLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(pnlFormularioLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnImportarExcel, javax.swing.GroupLayout.PREFERRED_SIZE, 28, Short.MAX_VALUE)
                    .addComponent(btnImportarExcel1, javax.swing.GroupLayout.PREFERRED_SIZE, 28, Short.MAX_VALUE)
                    .addComponent(btnImportarExcel2, javax.swing.GroupLayout.PREFERRED_SIZE, 28, Short.MAX_VALUE))
                .addGap(10, 10, 10)
                .addComponent(pblBotones, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(3, 3, 3)
                .addGroup(pnlFormularioLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(scrollTblProductos, javax.swing.GroupLayout.PREFERRED_SIZE, 0, Short.MAX_VALUE)
                    .addComponent(btnInformacionProductos, javax.swing.GroupLayout.DEFAULT_SIZE, 100, Short.MAX_VALUE))
                .addGap(5, 5, 5)
                .addComponent(jPanel10, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(3, 3, 3)
                .addComponent(pnlDatosAdicionales, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, 0)
                .addComponent(pnlInvisible, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(8, 8, 8))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 1119, Short.MAX_VALUE)
            .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(layout.createSequentialGroup()
                    .addComponent(pnlFormulario, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGap(0, 0, 0)))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 749, Short.MAX_VALUE)
            .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addComponent(pnlFormulario, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
    }// </editor-fold>//GEN-END:initComponents

    private void txtCodigoProductoKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtCodigoProductoKeyReleased
        String codigoProducto = txtCodigoProducto.getText();

        if (evt.getKeyCode() == KeyEvent.VK_ENTER) {
            plu = true;
            cargarProducto(codigoProducto.replace("'", "//"), Utilidades.convertirBigDecimal(txtCantidad.getText()), 1, "Directo");
        } else if (Utilidades.esTeclaMultiplicar(evt, codigoProducto)) {
            BigDecimal cantidad = Utilidades.obtenerCantidadMultiplicar(codigoProducto);
            txtCantidad.setText(Utilidades.formatearCantidadVista(cantidad));
            txtCodigoProducto.setText("");
        }
    }//GEN-LAST:event_txtCodigoProductoKeyReleased

    private void btnGuardarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnGuardarActionPerformed
        revalidarTabla();

        if (!saltarPasos) {
            if (!solicitarInformacionAdicional()) {
                return;
            }

            if (!ControladorAlertas.option("¿Desea continuar?")) {
                return;
            }
        }

        String ordenCompraOrigen = ordenCompraCargadaEnCompra();
        if (ordenCompraOrigen != null && obtenerOrdenCompraPendiente(ordenCompraOrigen) == null) {
            return;
        }

        String ordenCompraAModificar = esOrdenCompra() ? ordenCompraEnEdicion : null;
        if (ordenCompraAModificar != null && obtenerOrdenCompraPendiente(ordenCompraAModificar) == null) {
            return;
        }

        if (!validarImeisSinRepetir(ordenCompraAModificar != null ? ordenCompraAModificar : ordenCompraOrigen)) {
            return;
        }

        cancelarCompra = false;

        boolean contado = false;
        if (!(txtDiasPlazo.getText().equals("") || txtDiasPlazo.getText().equals("0"))) {
            contado = false;
        } else {
            contado = true;
        }

        mediosPagoGasto = null;
        if (!saltarPasos && contado && tipoProceso.equals(TipoDocumento.COMPRA.getValor()) && !tipoEgresoSeleccionado().equals("")) {
            Vista.Tesoreria.VistaMediosPagoGasto dialogoMedios = new Vista.Tesoreria.VistaMediosPagoGasto(null, true, big.getMoneda(txtTotal.getText()));
            dialogoMedios.setVisible(true);
            if (!dialogoMedios.isAceptado()) {
                return;
            }
            mediosPagoGasto = dialogoMedios;
        }

        String ingreso = "";
        if (tipoProceso.equals(TipoDocumento.COMPRA.getValor())) {
            String consecutivoResolucion = obtenerConsecutivoResolucion();
            if (null == consecutivoResolucion) {
                return;
            }
            if (!saltarPasos && contado && !instancias.getGastos().validarVigenciaComprobante()) {
                return;
            }

            ingreso = "ING-" + prefijoResolucionSeleccionada() + consecutivoResolucion;
        } else if (ordenCompraAModificar != null) {
            ingreso = ordenCompraAModificar;
        } else {
            ingreso = PREFIJO_ORDEN_COMPRA + instancias.getSql().getNumConsecutivo("ORDENCOMPRA")[0];
        }

        if (ordenCompraAModificar == null && instancias.getSql().existe("bdIngreso", "id", ingreso)) {
            ControladorAlertas.alertFail("Ya existe un documento con el número " + ingreso
                    + ". El consecutivo está atrasado; actualice el número actual antes de guardar");
            return;
        }

        String tipoComprobanteCompra = obtenerTipoComprobanteCompra();
        if (tipoProceso.equals(TipoDocumento.COMPRA.getValor())) {
            if (instancias.getConfiguraciones().isFacturaElectronica() && Constantes.esDocumentoSoporte(tipoComprobanteCompra)) {
                boolean documentoSoporteExitoso = false;
                ModeloDocumentoSoporte modeloDocumentoSoporte = crearModeloDocumentoSoporte(ingreso, DATOS_CLIENTE_CARGADO);

                try {
                    documentoSoporteExitoso = consumidorDocumentoSoporte.generarDocumentoSoporte(modeloDocumentoSoporte, false, ingreso);
                } catch (Exception ex) {
                    System.err.println("Hubo un error al enviar el JSON de la factura electronica: " + ex);
                }

                if (!documentoSoporteExitoso) {
                    return;
                }
            }
        }

        if (!saltarPasos && tipoProceso.equals("ingreso")) {
            if (contado) {
                String tipo = tipoEgresoSeleccionado();
                instancias.getGastos().setSaltarPasos(true);
                if (!tipo.equals("")) {
                    BigDecimal subtotal = big.getMoneda(txtTotal.getText()).subtract(big.getMoneda(txtTotalIva.getText()));
                    BigDecimal tarjetaDebito = mediosPagoGasto == null ? BigDecimal.ZERO : mediosPagoGasto.getTarjetaDebito();
                    BigDecimal tarjetaCredito = mediosPagoGasto == null ? BigDecimal.ZERO : mediosPagoGasto.getTarjetaCredito();
                    BigDecimal transferencia = mediosPagoGasto == null ? BigDecimal.ZERO : mediosPagoGasto.getTransferencia();
                    BigDecimal cheque = mediosPagoGasto == null ? BigDecimal.ZERO : mediosPagoGasto.getCheque();
                    instancias.getGastos().cargarEgreso(txtNit.getText(), big.getMoneda(txtTotal.getText()), txtNumero.getText(),
                            "PAGOS PROVEEDORES", "CANCELACION FACTURA", tipo, ingreso, big.getMoneda(txtTotalIva.getText()), subtotal,
                            BigDecimal.ZERO, tarjetaDebito, tarjetaCredito, transferencia, cheque, BigDecimal.ZERO, BigDecimal.ZERO, "registrandoCompra");
                }
            }
        }

        if (cancelarCompra) {
            return;
        }

        //PROCESO GUARDAR INGRESO
        String por = "";
        if (cmbRtf.getSelectedIndex() == 0) {
            por = "0";
        } else {
            por = cmbRtf.getSelectedItem().toString();
        }

        String fechaFactura = metodos.desdeDate(txtFechaFactura.getCurrent());
        String fechaVencimiento = metodos.desdeDate(txtVencimiento.getCurrent());

        Object[] vector = {ingreso, DATOS_CLIENTE_CARGADO.getIdSistema(), fechaFactura, fechaVencimiento, big.getMoneda(txtTotal.getText()), big.getMoneda(txtTotalDescuentos.getText()),
            big.getMoneda(txtTotalIva.getText()), big.getMoneda(txtSubTotal.getText()), cmbTipo.getSelectedItem(), txtNumero.getText(),
            !fechaFactura.equals(fechaVencimiento), "", instancias.getUsuario(), instancias.getTerminal(),
            big.getMoneda(txtRiva.getText()), big.getMoneda(txtRtf.getText()), por, txtObservaciones.getText(), metodosGenerales.hora(),
            big.getMoneda(txtTotalImpoconsumo.getText()), "PENDIENTE", big.getMoneda("0"), big.getMoneda("0"), big.getMoneda("0"),
            big.getMoneda("0"), big.getMoneda("0"), big.getMoneda("0"), "", tipoComprobanteCompra};

        ndIngreso nodo = metodos.llenarIngreso(vector);

        if (ordenCompraAModificar != null) {
            if (!instancias.getSql().modificarIngreso(nodo)) {
                ControladorAlertas.alertFail("Hubo un problema al modificar la orden de compra");
                return;
            }

            new ServicioAnulacionCompras(instancias).devolverCantidadesDocumento(ingreso, TipoDocumento.ANULAR_ORDEN_COMPRA);
            instancias.getSql().eliminarCompra(ingreso);
            try {
                daoDetalleProducto.eliminarDetallesEnTransito(ingreso);
            } catch (SQLException ex) {
                Logger.getLogger(VistaIngreso.class.getName()).log(Level.SEVERE, null, ex);
                ControladorAlertas.alertFail("No se pudo actualizar el detallado de la orden de compra");
                return;
            }
        } else if (!instancias.getSql().agregarIngreso(nodo)) {
            ControladorAlertas.alertFail("Hubo un problema al guardar la compra");
            return;
        } else if (tipoProceso.equals(TipoDocumento.COMPRA.getValor())) {
            aumentarConsecutivoResolucion();
        } else if (!instancias.getSql().aumentarConsecutivo("ORDENCOMPRA", Integer.parseInt((String) instancias.getSql().getNumConsecutivo("ORDENCOMPRA")[0]) + 1)) {
            ControladorAlertas.alertFail("Hubo un problema al guardar en el consecutivo del la compra");
        }

        //PROCESO GUARDAR COMPRA
        for (int i = 0; i < tblProductos.getRowCount(); i++) {
            ModeloProducto producto = daoProducto.obtenerDatosProducto(tblProductos.getValueAt(i, 24).toString(), Bodegas.predeterminada());
            String cant2 = "1";
            switch (tblProductos.getValueAt(i, 13).toString()) {
                case "2":
                    cant2 = producto.getCantidadLista(2).toPlainString();
                    break;
                case "3":
                    cant2 = producto.getCantidadLista(3).toPlainString();
                    break;
                case "4":
                    cant2 = producto.getCantidadLista(4).toPlainString();
                    break;
                case "5":
                    cant2 = producto.getCantidadLista(5).toPlainString();
                    break;
                case "6":
                    cant2 = producto.getCantidadLista(6).toPlainString();
                    break;
                case "7":
                    cant2 = producto.getCantidadLista(7).toPlainString();
                    break;
                case "8":
                    cant2 = producto.getCantidadLista(8).toPlainString();
                    break;
            }

            String bodega = "BD-Principal";
            if (instancias.getConfiguraciones().isInventarioBodegas()) {
                try {
                    bodega = tblProductos.getValueAt(i, 19).toString();
                } catch (Exception e) {
                }
            }

            BigDecimal iva = BigDecimal.ZERO, impoconsumo = BigDecimal.ZERO;

            impoconsumo = big.getMoneda((String) tblProductos.getValueAt(i, 9));
            iva = big.getMoneda((String) tblProductos.getValueAt(i, 22));

            Object vectCompra[] = {ingreso, tblProductos.getValueAt(i, 24), big.getMoneda((String) tblProductos.getValueAt(i, 2)), tblProductos.getValueAt(i, 14),
                big.getMoneda((String) tblProductos.getValueAt(i, 6)), big.getMoneda((String) tblProductos.getValueAt(i, 21)), big.getMoneda((String) tblProductos.getValueAt(i, 22)),
                big.getMoneda((String) tblProductos.getValueAt(i, 4)), tblProductos.getValueAt(i, 7).toString(), tblProductos.getValueAt(i, 1), tblProductos.getValueAt(i, 13) + "",
                tblProductos.getValueAt(i, 3), big.getMoneda((String) tblProductos.getValueAt(i, 2)).divide(big.getBigDecimal(cant2), 2, RoundingMode.HALF_DOWN),
                bodega, impoconsumo, tblProductos.getValueAt(i, 8).toString(), instancias.getUsuario(), tblProductos.getValueAt(i, 25).toString()};

            ndCompra nodoComp = metodos.llenarCompra(vectCompra);

            if (!instancias.getSql().agregarCompra(nodoComp)) {
                instancias.getSql().eliminarCompra(ingreso);
                instancias.getSql().eliminarIngreso(ingreso);

                if (ordenCompraAModificar != null) {
                    preguntaLimpiar = false;
                    btnLimpiarActionPerformed(null);
                    ControladorAlertas.alertFail("No se pudieron guardar los productos. La orden de compra fue eliminada y su inventario en tránsito revertido");
                } else {
                    ControladorAlertas.alertFail("Error al guardar la compra");
                }
                return;
            }
        }

        if (ordenCompraOrigen != null) {
            instancias.getSql().cambiarEstadoGeneral(ESTADO_ORDEN_REALIZADA, ordenCompraOrigen, "bdIngreso");
            new ServicioAnulacionCompras(instancias).devolverCantidadesDocumento(ordenCompraOrigen, TipoDocumento.ANULAR_ORDEN_COMPRA);
            try {
                daoDetalleProducto.anularDetallesEnTransito(ordenCompraOrigen);
            } catch (SQLException ex) {
                Logger.getLogger(VistaIngreso.class.getName()).log(Level.SEVERE, null, ex);
            }
        }

        if (tipoProceso.equals(TipoDocumento.COMPRA.getValor())) {
            TipoDocumento tipoMovimiento = TipoDocumento.COMPRA;
            String idBodega = Bodegas.predeterminada();
            List<MovimientoInventario> productos = generarListadoProductos(idBodega);
            List<DetalleProducto> detallesProductos = generarDetallesProductos(EstadosDetalleProducto.DISPONIBLE.getNombre());
            ServicioInventario servicioInventario = new ServicioInventario(productos, detallesProductos, tipoMovimiento, ingreso, idBodega, instancias.getUsuario(), null);

            try {
                servicioInventario.procesarMovimiento();
            } catch (SQLException ex) {
                Logger.getLogger(VistaInventarioInicial.class.getName()).log(Level.SEVERE, null, ex);
                return;
            }
        } else {
            TipoDocumento tipoMovimiento = TipoDocumento.ORDEN_COMPRA;
            String idBodega = Bodegas.predeterminada();
            List<MovimientoInventario> productos = generarListadoProductos(idBodega);
            List<DetalleProducto> detallesProductos = generarDetallesProductos(EstadosDetalleProducto.EN_TRANSITO.getNombre());
            ServicioInventario servicioInventario = new ServicioInventario(productos, detallesProductos, tipoMovimiento, ingreso, idBodega, instancias.getUsuario(), null);

            try {
                servicioInventario.procesarMovimiento();
            } catch (SQLException ex) {
                Logger.getLogger(VistaInventarioInicial.class.getName()).log(Level.SEVERE, null, ex);
                return;
            }
        }

        if (tipoProceso.equals("ingreso")) {
            if (!(txtDiasPlazo.getText().equals("") || txtDiasPlazo.getText().equals("0"))) {
                Object[] vectCxp = {ingreso, "FACT-" + txtNumero.getText(), "PEND", "", metodos.desdeDate(txtVencimiento.getCurrent()),
                    instancias.getUsuario(), big.getMoneda(txtTotal.getText()),
                    txtDiasPlazo.getText(), instancias.getTerminal()};

                ndCxp nodoCxp = metodos.llenarCxp(vectCxp);

                if (!instancias.getSql().agregarCxp(nodoCxp)) {
                    ControladorAlertas.alertFail("Hubo un problema al guardar la factura en cartera");
                }
            }
        }

        //CAMBIAR CONSECUTIVO INGRESO
        if (tipoProceso.equals("ingreso")) {
            actualizarTablaResoluciones();
            actualizarConsecutivo(0);
        } else if (ordenCompraAModificar == null) {
            lbNoFactura.setText((String) instancias.getSql().getNumConsecutivo("ORDENCOMPRA")[0]);
        }

        if (!saltarPasos) {
            if (tipoProceso.equals("ingreso")) {
                if (cmbTipo.getSelectedItem().equals("DOC. EQUIVALENTE")) {
                    if (!instancias.getSql().aumentarConsecutivo("DOCEQUIVALENTE", Integer.parseInt((String) instancias.getSql().getNumConsecutivo("DOCEQUIVALENTE")[0]) + 1)) {
                        ControladorAlertas.alertFail("Error al guardar el consecutivo de documento equivalente");
                    }
                }

                ControladorAlertas.alertSuccess("Compra Exitosa");
            } else {
                ControladorAlertas.alertSuccess(ordenCompraAModificar != null ? "Orden de compra modificada" : "Orden de compra exitosa");
            }
        }

        String tipoImp = GeneradorReporteIngreso.FORMATO_CARTA;
        if ("POS".equals(cmbTipoImpresion.getSelectedItem())) {
            tipoImp = GeneradorReporteIngreso.FORMATO_POS;
        } else if ("MEDIA CARTA".equals(cmbTipoImpresion.getSelectedItem())) {
            tipoImp = GeneradorReporteIngreso.FORMATO_MEDIA_CARTA;
        }

        if (!saltarPasos) {
//                if (ControladorAlertas.option("¿Desea imprimir?")) {
            new GeneradorReporteIngreso(instancias).verIngreso(ingreso, tipoProceso, tipoImp);
//                }
        }

        saltarPasos = false;
        preguntaLimpiar = false;
        btnLimpiarActionPerformed(evt);
    }//GEN-LAST:event_btnGuardarActionPerformed

    private void btnLimpiarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLimpiarActionPerformed
        if (preguntaLimpiar) {
            String mensaje = tipoProceso.equals("ingreso") ? "¿Limpiar la compra?" : "¿Limpiar la orden de compra?";
            if (!ControladorAlertas.option(mensaje)) {
                return;
            }
        }

        txtCantidad.setText(DatosMaestra.getCantidadEstablecidaAlCargar());
        txtObservaciones.setText("");
        txtNit.setText("");
        txtPorcentaje.setText("0");
        txtNombre.setText("");
        txtTelefono.setText("");
        txtDiasPlazo.setText("");
        cmbTipoEgreso.setSelectedIndex(0);
        actualizarTipoEgreso();
        txtFechaFactura.setSelectedDate(metodos.haciaDate2(metodosGenerales.fecha()));
        actualizarVencimiento();
        cmbTipo.setSelectedIndex(0);
        txtNumero.setText("");
        txtCargarCompra.setText("");
        txtCargarCompra.setEnabled(true);
        txtCargarCompra.setEditable(true);
        lbCargar.setText(textoEtiquetaCargar());
        btnGuardar.setText("GUARDAR");
        ordenCompraOrigen = null;

        if (esOrdenCompra() && ordenCompraEnEdicion != null) {
            ordenCompraEnEdicion = null;
            lbNoFactura.setText((String) instancias.getSql().getNumConsecutivo("ORDENCOMPRA")[0]);
        }

        txtCantProductos.setText("0");
        txtCantUnidades.setText("0");

        while (tblProductos.getRowCount() > 0) {
            modeloProductos.removeRow(0);
        }

        while (tblDetalle.getRowCount() > 0) {
            modeloDetalleProductos.removeRow(0);
        }

        txtSubTotal.setText(this.simbolo + " 0");
        txtTotal.setText(this.simbolo + " 0");
        txtTotalIva.setText(this.simbolo + " 0");
        txtTotalDescuentos.setText(this.simbolo + " 0");
        txtRiva.setText(this.simbolo + " 0");
        txtTotalImpoconsumo.setText(this.simbolo + " 0");
        txtRtf.setText(this.simbolo + " 0");
        cmbRtf.setSelectedIndex(0);
        jCheckBox1.setSelected(false);
        DESCUENTO_GENERAL_CARGADO = false;

        txtNit.requestFocus();

        if (tipoProceso.equals("ingreso") && txtCargarCompra.getText().isEmpty()) {
            guardarMovimientos();
        }

        preguntaLimpiar = true;
    }//GEN-LAST:event_btnLimpiarActionPerformed

    private void lbProductoKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_lbProductoKeyReleased
        if (evt.getKeyCode() == KeyEvent.VK_ENTER) {
            txtCodigoProducto.requestFocus();
        }
    }//GEN-LAST:event_lbProductoKeyReleased

    private void cmbRtfItemStateChanged(java.awt.event.ItemEvent evt) {//GEN-FIRST:event_cmbRtfItemStateChanged
        cargarTotales();
    }//GEN-LAST:event_cmbRtfItemStateChanged

    private void cmbRtfActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbRtfActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_cmbRtfActionPerformed

    private void jCheckBox1ItemStateChanged(java.awt.event.ItemEvent evt) {//GEN-FIRST:event_jCheckBox1ItemStateChanged
        cargarTotales();
    }//GEN-LAST:event_jCheckBox1ItemStateChanged

    private void jCheckBox1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jCheckBox1ActionPerformed

    }//GEN-LAST:event_jCheckBox1ActionPerformed

    private void cmbTipoItemStateChanged(java.awt.event.ItemEvent evt) {//GEN-FIRST:event_cmbTipoItemStateChanged
        if (cmbTipo.getSelectedItem().equals("OTRO INGRESO")) {
            if (tipoProceso.equals("ingreso")) {
                txtNumero.setEditable(true);
                txtNumero.setText("");
                txtDiasPlazo.setEditable(true);
            }
        } else if (cmbTipo.getSelectedItem().equals("DOC. EQUIVALENTE")) {
            if (tipoProceso.equals("ingreso")) {
                txtNumero.setText((String) instancias.getSql().getNumConsecutivo("DOCEQUIVALENTE")[0]);
                txtNumero.setEditable(false);
                txtDiasPlazo.setEditable(true);
            }
        } else if (cmbTipo.getSelectedItem().equals("FACTURA")) {
            txtNumero.setEditable(true);
            txtNumero.setText("");
            txtDiasPlazo.setEditable(true);
        }
//            txtDiasPlazo.setEditable(true);
//            txtConcepto.setEditable(true);
//        } else {
//            txtDiasPlazo.setEditable(false);
//            txtConcepto.setEditable(false);
//        }
    }//GEN-LAST:event_cmbTipoItemStateChanged

    private void cmbTipoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbTipoActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_cmbTipoActionPerformed

    private void txtNitKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtNitKeyReleased
        if (evt.getKeyCode() == KeyEvent.VK_ENTER) {
            cargarCliente(txtNit.getText());
        } else if (!txtNombre.getText().equals("")) {
            txtNombre.setText("");
            txtTelefono.setText("");
            DATOS_CLIENTE_CARGADO = null;
        }
    }//GEN-LAST:event_txtNitKeyReleased

    private void txtDiasPlazoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtDiasPlazoActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtDiasPlazoActionPerformed

    private void txtDiasPlazoKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtDiasPlazoKeyReleased
        actualizarVencimiento();
        actualizarTipoEgreso();

        if (evt.getKeyCode() == KeyEvent.VK_ENTER) {
            txtCodigoProducto.requestFocus();
        }
    }//GEN-LAST:event_txtDiasPlazoKeyReleased

    private void txtDiasPlazoKeyTyped(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtDiasPlazoKeyTyped
        metodos.soloNum(evt);
    }//GEN-LAST:event_txtDiasPlazoKeyTyped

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
                        String codigoProducto = obtenerValorTabla(filaSeleccionada, 24, tblProductos);
                        if (!existeProductoDetalle(codigoProducto)) {
                            tblProductos.editCellAt(filaSeleccionada, 3);
                            tblProductos.setColumnSelectionInterval(3, 3);
                            tblProductos.transferFocus();
                        } else {
                            txtCodigoProducto.requestFocus();
                        }
                        break;
                    case 3:
                    case 5:
                    case 6:
                        txtCodigoProducto.requestFocus();
                        break;
                    default:
                        break;
                }

                calcularTabla(filaSeleccionada);

                if (tipoProceso != null) {
                    if (tipoProceso.equals("ingreso") && txtCargarCompra.getText().isEmpty()) {
                        guardarMovimientos();
                    }
                }
            } else if (evt.getKeyCode() == KeyEvent.VK_DELETE) {
                popBorrarActionPerformed(null);
            }
        }
    }//GEN-LAST:event_tblProductosKeyReleased

    private void txtPorcentajeKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtPorcentajeKeyReleased
        if (evt.getKeyCode() == KeyEvent.VK_ENTER) {

            int xyz = tblProductos.getRowCount();
            tblProductos.removeEditor();

            if (xyz > 0) {
                for (int y = 0; y < xyz; y++) {
                    tblProductos.setValueAt("0", y, 5);
                    tblProductos.setValueAt(this.simbolo + " 0", y, 6);
                    calcularTabla(y);
                }
            }

            if (xyz > 0) {
                BigDecimal porcentaje = big.getBigDecimal(txtPorcentaje.getText());
                for (int y = 0; y < xyz; y++) {
                    tblProductos.setValueAt(porcentaje, y, 5);
                    calcularTabla(y);
                }
            }

            if (tipoProceso.equals("ingreso") && txtCargarCompra.getText().isEmpty()) {
                guardarMovimientos();
            }

            txtPorcentaje.requestFocus();
            txtPorcentaje.setBackground(Color.WHITE);
            txtPorcentaje.setForeground(Color.BLACK);
        } else {
            txtPorcentaje.setBackground(new Color(251, 238, 152));
            txtPorcentaje.setForeground(new Color(146, 137, 77));
        }
    }//GEN-LAST:event_txtPorcentajeKeyReleased

    private void txtFechaFacturaOnCommit(datechooser.events.CommitEvent evt) {//GEN-FIRST:event_txtFechaFacturaOnCommit
        actualizarVencimiento();
    }//GEN-LAST:event_txtFechaFacturaOnCommit

    private void actualizarVencimiento() {
        java.util.Calendar fechaCompra = txtFechaFactura.getSelectedDate();
        if (fechaCompra == null) {
            fechaCompra = txtFechaFactura.getCurrent();
        }
        if (fechaCompra == null) {
            return;
        }

        int diasPlazo = 0;
        try {
            diasPlazo = Integer.parseInt(txtDiasPlazo.getText().trim());
        } catch (NumberFormatException e) {
            diasPlazo = 0;
        }

        java.util.Calendar vencimiento = (java.util.Calendar) fechaCompra.clone();
        vencimiento.add(java.util.Calendar.DATE, diasPlazo);
        txtVencimiento.setSelectedDate(vencimiento);
    }

    private void txtCargarCompraKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtCargarCompraKeyReleased
        if (evt.getKeyCode() != KeyEvent.VK_ENTER) {
            return;
        }

        String numero = txtCargarCompra.getText().trim();
        if (numero.isEmpty() || !txtCargarCompra.isEditable()) {
            return;
        }

        if (esOrdenCompra()) {
            if (!cargarOrdenCompra(numero)) {
                txtCargarCompra.setText("");
            }
        } else {
            cargarIngresoComoPlantilla(numero);
        }
    }//GEN-LAST:event_txtCargarCompraKeyReleased

    private boolean esOrdenCompra() {
        return TipoDocumento.ORDEN_COMPRA.getValor().equals(tipoProceso);
    }

    private void configurarBotonesHerramientas() {
        btnImportarExcel1.setText("DESCARGAR PLANTILLA");
        btnImportarExcel.setText(esOrdenCompra() ? "IMPORTAR ORDEN DE COMPRA" : "IMPORTAR COMPRA");
        btnImportarExcel1.setToolTipText("Descargar la plantilla de Excel para cargar productos");
        btnImportarExcel.setToolTipText("Cargar los productos desde la plantilla de Excel diligenciada");
        btnImportarExcel2.setToolTipText("Abrir los soportes mercantiles");

        btnImportarExcel2.setVisible(!esOrdenCompra());
    }

    private void anchoColumna(int columna, int minimo, int preferido, int maximo) {
        javax.swing.table.TableColumn col = tblProductos.getColumnModel().getColumn(columna);
        col.setMinWidth(minimo);
        col.setMaxWidth(maximo);
        col.setPreferredWidth(preferido);
    }

    private void aplicarDisenoFormulario() {
        pnlFormulario.setBackground(Vista.Estilos.EstiloFormulario.FONDO_PANTALLA);

        Vista.Estilos.EstiloFormulario.tarjeta(pblBotones, 4, 10);
        for (JLabel etiqueta : new JLabel[]{lbProducto2, lbProducto, lbCargar, lbVendedor1}) {
            Vista.Estilos.EstiloFormulario.etiqueta(etiqueta);
        }
        lbCargar.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);

        Vista.Estilos.EstiloFormulario.campo(txtCantidad, 16);
        Vista.Estilos.EstiloFormulario.campo(txtCodigoProducto, 15);
        Vista.Estilos.EstiloFormulario.campo(txtCargarCompra, 14);
        Vista.Estilos.EstiloFormulario.campo(txtPorcentaje, 14);
        Vista.Estilos.EstiloFormulario.botonIcono(btnBusProd, Vista.Estilos.IconoAccion.Tipo.BUSCAR, "Buscar productos (Ctrl+P)");

        Vista.Estilos.EstiloFormulario.tabla(scrollTblProductos, tblProductos);
        anchoColumna(5, 70, 80, 95);
        anchoColumna(6, 90, 110, 130);
        anchoColumna(7, 0, 0, 0);
        anchoColumna(8, 0, 0, 0);
        anchoColumna(10, 80, 95, 110);

        Vista.Estilos.EstiloFormulario.tarjeta(jPanel10, 8, 12);
        Vista.Estilos.EstiloFormulario.boton(btnGuardar, Vista.Estilos.IconoAccion.Tipo.GUARDAR, Vista.Estilos.EstiloFormulario.Variante.PRIMARIO);
        Vista.Estilos.EstiloFormulario.boton(btnLimpiar, Vista.Estilos.IconoAccion.Tipo.LIMPIAR, Vista.Estilos.EstiloFormulario.Variante.SECUNDARIO);
        Vista.Estilos.EstiloFormulario.boton(btnInformacionAdicional, Vista.Estilos.IconoAccion.Tipo.DOCUMENTO, Vista.Estilos.EstiloFormulario.Variante.CONTORNO);
        btnGuardar.setToolTipText("Ctrl+G");
        btnLimpiar.setToolTipText("Ctrl+L");

        lbNumero2.setText("Unidades:");
        lbNumero1.setText("Productos:");
        Vista.Estilos.EstiloFormulario.etiquetaSecundaria(lbNumero2, 13);
        Vista.Estilos.EstiloFormulario.etiquetaSecundaria(lbNumero1, 13);
        Vista.Estilos.EstiloFormulario.valor(txtCantUnidades, 14);
        Vista.Estilos.EstiloFormulario.valor(txtCantProductos, 14);

        etiqTotal.setText("Total:");
        etiqTotal.setFont(new java.awt.Font("Arial", java.awt.Font.BOLD, 24));
        etiqTotal.setForeground(Vista.Estilos.EstiloModal.ENCABEZADO);
        sepTotal.setForeground(Vista.Estilos.EstiloFormulario.BORDE_TARJETA);
        sepTotal.setBackground(Vista.Estilos.EstiloFormulario.TARJETA);
        txtTotal.setFont(new java.awt.Font("Arial", java.awt.Font.BOLD, 24));
        txtTotal.setForeground(Vista.Estilos.EstiloModal.ENCABEZADO);
        txtTotal.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
    }

    private String textoEtiquetaCargar() {
        return esOrdenCompra() ? "Cargar orden:" : "Cargar compra:";
    }

    private void cargarIngresoComoPlantilla(String numero) {
        String consecutivo = "ING-" + numero;
        Object[][] productos = instancias.getSql().getProductosCargarCompra(consecutivo);
        if (productos.length == 0) {
            ControladorAlertas.alertFail("El ingreso no existe");
            txtCargarCompra.setText("");
            return;
        }

        boolean compraAnulada = new ServicioAnulacionCompras(instancias).estaAnulado(consecutivo);
        java.util.Set<String> productosConSerial = new java.util.HashSet<>();
        List<String> omitidos = new ArrayList<>();
        List<Object[]> permitidos = new ArrayList<>();
        for (Object[] reg : productos) {
            String idProducto = reg[0].toString();
            ModeloProducto producto = daoProducto.buscarPorCodigo(idProducto);
            if (!compraAnulada && producto.getTipoProducto() != null && Enums.DetalleTipoProducto.esSerialOImei(producto.getTipoProducto())) {
                productosConSerial.add(idProducto);
                if (!omitidos.contains(producto.getDescripcion())) {
                    omitidos.add(producto.getDescripcion());
                }
                continue;
            }
            permitidos.add(reg);
        }

        List<DetalleProducto> detallesDocumento = daoDetalleProducto.obtenerDetalleProductosDocumento(consecutivo);
        List<String> imeisExistentes = new ArrayList<>();
        if (compraAnulada) {
            List<String> imeis = new ArrayList<>();
            for (DetalleProducto detalle : detallesDocumento) {
                if (detalle.getImei() != null && !detalle.getImei().trim().isEmpty()) {
                    imeis.add(detalle.getImei().trim());
                }
            }
            try {
                imeisExistentes = daoDetalleProducto.obtenerImeisRegistrados(imeis, null);
            } catch (SQLException ex) {
                Logger.getLogger(VistaIngreso.class.getName()).log(Level.SEVERE, null, ex);
                ControladorAlertas.alertFail("No se pudieron validar los IMEI o seriales de la compra");
                txtCargarCompra.setText("");
                return;
            }
            java.util.Map<String, Integer> quitarPorProducto = new java.util.HashMap<>();
            for (DetalleProducto detalle : detallesDocumento) {
                if (detalle.getImei() != null && imeisExistentes.contains(detalle.getImei().trim())) {
                    quitarPorProducto.merge(detalle.getProducto(), 1, Integer::sum);
                }
            }
            ajustarCantidadesSinImeisExistentes(permitidos, quitarPorProducto, omitidos);
        }

        if (permitidos.isEmpty()) {
            if (compraAnulada) {
                ControladorAlertas.alert("No se puede cargar la compra: los IMEI o seriales ya existen en el inventario: "
                        + String.join(", ", imeisExistentes));
            } else {
                ControladorAlertas.alert("La compra solo tiene productos con IMEI o serial, que no se pueden volver a cargar");
            }
            txtCargarCompra.setText("");
            return;
        }

        List<DetalleProducto> detalles = new ArrayList<>();
        for (DetalleProducto detalle : detallesDocumento) {
            boolean tieneSerial = detalle.getImei() != null && !detalle.getImei().trim().isEmpty();
            boolean imeiExistente = tieneSerial && imeisExistentes.contains(detalle.getImei().trim());
            if ((compraAnulada ? !imeiExistente : !tieneSerial) && !productosConSerial.contains(detalle.getProducto())) {
                detalles.add(detalle);
            }
        }

        ndIngreso nodo = instancias.getSql().getDatosIngreso(consecutivo);

        preguntaLimpiar = false;
        btnLimpiarActionPerformed(null);

        txtNit.setText(nodo.getProveedor());
        cargarCliente(nodo.getProveedor());
        cargarDetallesEnTabla(detalles);
        cargarProductosDocumento(permitidos.toArray(new Object[0][]));
        tblProductos.removeEditor();

        if (compraAnulada && !imeisExistentes.isEmpty()) {
            ControladorAlertas.alert("La compra " + consecutivo + " está anulada y se cargó como una compra nueva, sin relación con la anterior. "
                    + "Se quitaron estos IMEI o seriales porque ya existen en el inventario: " + String.join(", ", imeisExistentes)
                    + ". Se ajustó la cantidad de: " + String.join(", ", omitidos));
        } else if (compraAnulada) {
            ControladorAlertas.alert("La compra " + consecutivo + " está anulada. Se cargó como una compra nueva, sin relación con la anterior, y se puede volver a guardar");
        } else if (!omitidos.isEmpty()) {
            ControladorAlertas.alert("No se cargaron los productos con IMEI o serial, porque esos números ya están registrados: "
                    + String.join(", ", omitidos));
        }
    }

    private void ajustarCantidadesSinImeisExistentes(List<Object[]> filas, java.util.Map<String, Integer> quitarPorProducto, List<String> ajustados) {
        java.util.ListIterator<Object[]> iterador = filas.listIterator(filas.size());
        while (iterador.hasPrevious()) {
            Object[] reg = iterador.previous();
            String producto = reg[0].toString();
            int quitar = quitarPorProducto.getOrDefault(producto, 0);
            if (quitar == 0) {
                continue;
            }

            String descripcion = reg[2] == null ? producto : reg[2].toString();
            if (!ajustados.contains(descripcion)) {
                ajustados.add(descripcion);
            }

            BigDecimal cantidad = Utilidades.convertirBigDecimal(reg[4].toString());
            BigDecimal quitada = cantidad.min(BigDecimal.valueOf(quitar));
            BigDecimal restante = cantidad.subtract(quitada);
            quitarPorProducto.put(producto, quitar - quitada.intValue());

            if (restante.signum() <= 0) {
                iterador.remove();
                continue;
            }

            BigDecimal proporcion = restante.divide(cantidad, 10, RoundingMode.HALF_UP);
            BigDecimal cantidadOriginal = Utilidades.convertirBigDecimal(reg[1].toString());
            reg[1] = cantidadOriginal.multiply(proporcion).setScale(2, RoundingMode.HALF_UP).stripTrailingZeros().toPlainString();
            reg[4] = restante.stripTrailingZeros().toPlainString();
            reg[6] = Utilidades.convertirBigDecimal(reg[6].toString()).multiply(proporcion).setScale(2, RoundingMode.HALF_UP).toPlainString();
            reg[7] = Utilidades.convertirBigDecimal(reg[7].toString()).multiply(proporcion).setScale(2, RoundingMode.HALF_UP).toPlainString();
        }
    }

    private boolean validarImeisSinRepetir(String documentoExcluido) {
        List<String> imeis = new ArrayList<>();
        java.util.Set<String> repetidosEnTabla = new java.util.LinkedHashSet<>();
        for (int i = 0; i < tblDetalle.getRowCount(); i++) {
            Object valor = tblDetalle.getValueAt(i, 1);
            String imei = valor == null ? "" : valor.toString().trim();
            if (imei.isEmpty()) {
                continue;
            }
            if (imeis.contains(imei)) {
                repetidosEnTabla.add(imei);
            } else {
                imeis.add(imei);
            }
        }

        if (!repetidosEnTabla.isEmpty()) {
            ControladorAlertas.alertFail("Estos IMEI o seriales están repetidos en el documento: " + String.join(", ", repetidosEnTabla));
            return false;
        }

        List<String> registrados;
        try {
            registrados = daoDetalleProducto.obtenerImeisRegistrados(imeis, documentoExcluido);
        } catch (SQLException ex) {
            Logger.getLogger(VistaIngreso.class.getName()).log(Level.SEVERE, null, ex);
            ControladorAlertas.alertFail("No se pudieron validar los IMEI o seriales");
            return false;
        }

        if (!registrados.isEmpty()) {
            ControladorAlertas.alertFail("Estos IMEI o seriales ya están registrados en el inventario y no se pueden volver a ingresar: "
                    + String.join(", ", registrados));
            return false;
        }
        return true;
    }

    public boolean cargarOrdenCompraEnCompra(String ordenCompra) {
        if (esOrdenCompra()) {
            return false;
        }

        if (tblProductos.getRowCount() > 0
                && !ControladorAlertas.option("La compra en curso tiene productos y se reemplazarán por los de la orden. ¿Desea continuar?")) {
            return false;
        }

        return cargarOrdenCompra(ordenCompra.replaceFirst("^" + PREFIJO_ORDEN_COMPRA, ""));
    }

    private boolean cargarOrdenCompra(String numero) {
        String consecutivo = PREFIJO_ORDEN_COMPRA + numero;
        ndIngreso nodo = obtenerOrdenCompraPendiente(consecutivo);
        if (nodo == null) {
            return false;
        }

        Object[][] productos = instancias.getSql().getProductosCargarCompra(consecutivo);
        if (productos.length == 0) {
            ControladorAlertas.alertFail("La orden de compra no tiene productos");
            return false;
        }

        preguntaLimpiar = false;
        btnLimpiarActionPerformed(null);

        if (esOrdenCompra()) {
            ordenCompraEnEdicion = consecutivo;
            lbNoFactura.setText(numero);
            btnGuardar.setText("MODIFICAR");
            txtObservaciones.setText(textoONulo(nodo.getObservaciones()));
            java.util.Calendar fecha = metodos.haciaDate(nodo.getFechaFactura());
            if (fecha != null) {
                txtFechaFactura.setSelectedDate(fecha);
                actualizarVencimiento();
            }
        } else {
            ordenCompraOrigen = consecutivo;
            lbCargar.setText("Orden compra:");
        }

        txtCodigoProducto.requestFocusInWindow();
        txtCargarCompra.setText(numero);
        txtCargarCompra.setEditable(false);

        txtNit.setText(nodo.getProveedor());
        cargarCliente(nodo.getProveedor());
        cargarDetallesEnTabla(daoDetalleProducto.obtenerDetalleProductosDocumento(consecutivo));
        cargarProductosDocumento(productos);
        tblProductos.removeEditor();
        return true;
    }

    private ndIngreso obtenerOrdenCompraPendiente(String consecutivo) {
        ndIngreso nodo;
        try {
            nodo = instancias.getSql().getDatosIngreso(consecutivo);
        } catch (RuntimeException e) {
            nodo = null;
        }

        if (nodo == null || nodo.getId() == null || nodo.getId().isEmpty()) {
            ControladorAlertas.alertFail("La orden de compra no existe");
            return null;
        }

        if (new ServicioAnulacionCompras(instancias).estaAnulado(consecutivo)) {
            ControladorAlertas.alert("La orden de compra está anulada");
            return null;
        }

        if (ESTADO_ORDEN_REALIZADA.equals(nodo.getEstado())) {
            ControladorAlertas.alert("La orden de compra ya fue pasada a compra");
            return null;
        }

        return nodo;
    }

    private static String textoONulo(String texto) {
        return texto == null || "null".equalsIgnoreCase(texto.trim()) ? "" : texto;
    }

    private String ordenCompraCargadaEnCompra() {
        return esOrdenCompra() ? null : ordenCompraOrigen;
    }

    private void cargarProductosDocumento(Object[][] productosDocumento) {
        for (Object[] reg : productosDocumento) {
            String tipoDescuento = reg[8] != null ? reg[8].toString() : "";
            cargarProductoPreCompra((String) reg[0], new Double((String) reg[4]) + "", Integer.parseInt((String) reg[3]), big.getBigDecimal(reg[5]) + "", tipoDescuento);
            BigDecimal descuento = Utilidades.convertirBigDecimal(reg[6].toString());
            BigDecimal total = Utilidades.convertirBigDecimal(reg[7].toString()).add(descuento);
            BigDecimal porcentajeDescuento = big.getBigDecimal(descuento.multiply(big.getBigDecimal("100")).divide(total, 2, RoundingMode.HALF_DOWN));
            tblProductos.setValueAt(Utilidades.formatearCantidadVista(porcentajeDescuento), tblProductos.getRowCount() - 1, 5);
            tblProductos.setValueAt(descuento, tblProductos.getRowCount() - 1, 6);

            calcularTabla(tblProductos.getRowCount() - 1);

            KeyEvent x = new KeyEvent(this, WIDTH, WIDTH, WIDTH, KeyEvent.VK_ENTER);
            tblProductosKeyReleased(x);
        }
    }

    private void popBorrarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_popBorrarActionPerformed
        int fila = tblProductos.getSelectedRow();

        int num = tblDetalle.getRowCount();
        for (int i = num - 1; i >= 0; i--) {
            if (tblDetalle.getValueAt(i, 0).equals(tblProductos.getValueAt(fila, 24))) {
                modeloDetalleProductos.removeRow(i);
            }
        }

        modeloProductos.removeRow(fila);

        if (tblProductos.getRowCount() == 0) {
            DESCUENTO_GENERAL_CARGADO = false;
        }

        cargarTotales();

        if (tipoProceso.equals("ingreso") && txtCargarCompra.getText().isEmpty()) {
            guardarMovimientos();
        }
    }//GEN-LAST:event_popBorrarActionPerformed

    private void txtNumeroKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtNumeroKeyReleased
        if (evt.getKeyCode() == KeyEvent.VK_ENTER) {
            txtDiasPlazo.requestFocus();
        }
    }//GEN-LAST:event_txtNumeroKeyReleased

    private void lbProducto1KeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_lbProducto1KeyReleased
        // TODO add your handling code here:
    }//GEN-LAST:event_lbProducto1KeyReleased

    private void txtObservacionesMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_txtObservacionesMouseClicked

    }//GEN-LAST:event_txtObservacionesMouseClicked

    private void cmbTipoImpresionActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbTipoImpresionActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_cmbTipoImpresionActionPerformed

    private void tblProductosMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tblProductosMouseClicked
        if (tblProductos.getSelectedRow() <= -1) {
            return;
        }

        switch (tblProductos.getSelectedColumn()) {
            case 3:
                ModeloProducto nodo = daoProducto.obtenerDatosProducto(tblProductos.getValueAt(tblProductos.getSelectedRow(), 24).toString(), Bodegas.predeterminada());
                String tipo = Enums.DetalleTipoProducto.obtenerTipoProducto(nodo.getTipoProducto());

                String estadoDetalleProducto = tipoProceso.equals(TipoDocumento.COMPRA.getValor())
                        ? EstadosDetalleProducto.DISPONIBLE.getNombre()
                        : EstadosDetalleProducto.EN_TRANSITO.getNombre();
                List<DetalleProducto> detallesProductos = generarDetallesProductos(nodo.getIdSistema(), estadoDetalleProducto);
                BigDecimal valorUnitario = big.getMoneda(obtenerValorTabla(tblProductos.getSelectedRow(), 2, tblProductos));

                if (!tipo.equals("")) {
                    VistaMovimientoDetalleProducto compraDetallada = new VistaMovimientoDetalleProducto(null, true, nodo, detallesProductos, "Entrada", this.tipoProceso, valorUnitario);
                    compraDetallada.setLocationRelativeTo(null);
                    compraDetallada.setVisible(true);
                }

                break;
            case 5:
            case 6:
                abrirModalDescuentosProducto(tblProductos.getSelectedRow());
                break;
            case 23:
                for (int i = 0; i < tblDetalle.getRowCount(); i++) {
                    if (tblDetalle.getValueAt(i, 0).equals(tblProductos.getValueAt(tblProductos.getSelectedRow(), 24))) {
                        modeloDetalleProductos.removeRow(i);
                    }
                }

                modeloProductos.removeRow(tblProductos.getSelectedRow());
                cargarTotales();

                if (tipoProceso.equals("ingreso") && txtCargarCompra.getText().isEmpty()) {
                    guardarMovimientos();
                }

                break;
            default:
                break;
        }
    }//GEN-LAST:event_tblProductosMouseClicked

    private void btnImportarExcelActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnImportarExcelActionPerformed
        importarCompraDesdeExcel();
    }//GEN-LAST:event_btnImportarExcelActionPerformed

    private void importarCompraDesdeExcel() {
        File archivo = SelectorArchivos.abrir(this, (esOrdenCompra() ? "Orden de compra" : "Compra") + " desde Excel", "Excel", "xlsx", "xls");
        if (archivo == null) {
            return;
        }
        ResultadoImportacionCompra resultado;
        try {
            resultado = new ServicioImportacionCompra(instancias.getConfiguraciones().isProductosDetallados())
                    .importar(archivo, idsProductosCargados(), identificadoresDetalleCargados());
        } catch (IOException ex) {
            Logger.getLogger(VistaIngreso.class.getName()).log(Level.SEVERE, null, ex);
            ControladorAlertas.alertFail("No se pudo leer el archivo. Debe ser un Excel (.xls o .xlsx)");
            return;
        }

        for (LineaImportacionCompra linea : resultado.getLineas()) {
            agregarLineaImportada(linea);
        }

        if (!resultado.getLineas().isEmpty()) {
            cargarTotales();
            if (tipoProceso.equals(TipoDocumento.COMPRA.getValor()) && txtCargarCompra.getText().isEmpty()) {
                guardarMovimientos();
            }
        }

        if (resultado.getLineas().isEmpty() && !resultado.tieneErrores()) {
            ControladorAlertas.alert("El archivo no tiene productos para cargar");
            return;
        }

        if (!resultado.getAvisos().isEmpty()) {
            ControladorAlertas.alertaGrandeListado("Se combinaron productos o se encontraron valores distintos. Revise:", new ArrayList<Object>(resultado.getAvisos()), false);
        }

        if (resultado.tieneErrores()) {
            ControladorAlertas.alertaGrandeListado("No se cargaron " + resultado.getErrores().size() + " filas o productos:", new ArrayList<Object>(resultado.getErrores()), false);
        }

        if (!resultado.getLineas().isEmpty()) {
            ControladorAlertas.alertSuccess("Se cargaron " + resultado.getLineas().size() + " productos desde el archivo");
        }
        txtCodigoProducto.requestFocus();
    }

    private void agregarLineaImportada(LineaImportacionCompra linea) {
        ModeloProducto nodo = linea.getProducto();

        BigDecimal ponderado = BigDecimal.ZERO;
        BigDecimal ultimoCosto = BigDecimal.ZERO;
        try {
            UltimoPonderado ultimoPonderado = servicioActualizacionPonderado.obtenerUltimoPonderado(nodo.getIdSistema());
            ponderado = ultimoPonderado.getNuevoPonderado();
            ultimoCosto = ultimoPonderado.getUltimoCosto();
        } catch (SQLException ex) {
            Logger.getLogger(VistaIngreso.class.getName()).log(Level.SEVERE, null, ex);
        }

        BigDecimal costo = linea.getCostoUnidad() != null ? linea.getCostoUnidad() : ponderado;
        BigDecimal iva = linea.getIva() != null ? linea.getIva() : big.getBigDecimal(nodo.getIva());
        BigDecimal impoconsumo = linea.getImpoconsumo() != null ? linea.getImpoconsumo() : big.getBigDecimal(nodo.getImpoconsumoVenta());
        BigDecimal utilidad = big.getBigDecimal(nodo.getL1()).subtract(ponderado);
        String medida = linea.getMedida() != null ? linea.getMedida() : nodo.getUnd();

        modeloProductos.addRow(new Object[]{
            nodo.getCodigo(), nodo.getDescripcion(), big.setMoneda(costo), Utilidades.formatearCantidad(linea.getCantidad()),
            big.setMoneda(BigDecimal.ZERO), "0", big.setMoneda(BigDecimal.ZERO), big.setNumero(iva), big.setNumero(impoconsumo),
            "0", medida, big.setMoneda(ultimoCosto), big.setMoneda(big.getBigDecimal(nodo.getL1())), 1,
            Utilidades.formatearCantidad(linea.getCantidad()), big.setMoneda(ponderado), 0, big.setMoneda(utilidad), "", "BD-Principal",
            false, this.simbolo + " 0", "0", new JLabel(icono), nodo.getIdSistema(), ""});
        int fila = modeloProductos.getRowCount() - 1;
        aplicarDescuentoImportado(fila, costo, linea);
        calcularTabla(fila);

        for (Object[] detalle : linea.getDetalles()) {
            String fechaVence = detalle[3].toString();
            detalle[3] = fechaVence.isEmpty() ? "" : metodos.fecha(fechaVence);
            modeloDetalleProductos.addRow(detalle);
        }
    }

    private void aplicarDescuentoImportado(int fila, BigDecimal costo, LineaImportacionCompra linea) {
        BigDecimal porcentaje = linea.getDescuento();
        if (porcentaje == null || porcentaje.signum() <= 0) {
            return;
        }

        if (DatosMaestra.isDescuentoValor()) {
            BigDecimal valor = costo.multiply(linea.getCantidad()).multiply(porcentaje).divide(new BigDecimal("100"), 2, RoundingMode.HALF_UP);
            tblProductos.setValueAt(big.setMoneda(valor), fila, 6);
        } else {
            tblProductos.setValueAt(porcentaje.stripTrailingZeros().toPlainString().replace(".", ","), fila, 5);
        }
        tblProductos.setValueAt(DESCUENTO_IMPORTADO, fila, 25);
    }

    private java.util.Set<String> idsProductosCargados() {
        java.util.Set<String> ids = new java.util.HashSet<>();
        for (int i = 0; i < tblProductos.getRowCount(); i++) {
            Object id = tblProductos.getValueAt(i, 24);
            if (id != null) {
                ids.add(id.toString());
            }
        }
        return ids;
    }

    private java.util.Set<String> identificadoresDetalleCargados() {
        java.util.Set<String> identificadores = new java.util.HashSet<>();
        for (int i = 0; i < tblDetalle.getRowCount(); i++) {
            Object identificador = tblDetalle.getValueAt(i, 1);
            if (identificador != null && !identificador.toString().isEmpty()) {
                identificadores.add(identificador.toString());
            }
        }
        return identificadores;
    }

    private void lbVendedor1MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_lbVendedor1MouseClicked

    }//GEN-LAST:event_lbVendedor1MouseClicked

    private void pnlFormularioMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_pnlFormularioMouseClicked

    }//GEN-LAST:event_pnlFormularioMouseClicked

    private void btnInformacionAdicionalActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnInformacionAdicionalActionPerformed
        mostrarDatosAdicionales(false);
        txtCodigoProducto.requestFocus();
    }//GEN-LAST:event_btnInformacionAdicionalActionPerformed

    private boolean solicitarInformacionAdicional() {
        if (tblProductos.getRowCount() == 0) {
            ControladorAlertas.alertFail("Debe agregar al menos un producto");
            return false;
        }
        return mostrarDatosAdicionales(true);
    }

    private boolean mostrarDatosAdicionales(boolean solicitarConfirmacion) {
        VistaDatosIngreso modal = new VistaDatosIngreso(instancias.getMenu(), pnlDatosAdicionales, nombreDocumento(), solicitarConfirmacion,
                lbFacturaNo, lbNoFactura);
        if (solicitarConfirmacion) {
            modal.alConfirmar(this::validarDatosCompra);
        }
        return modal.mostrar();
    }

    private boolean esCompraDeContado() {
        String plazo = txtDiasPlazo.getText().trim();
        return plazo.isEmpty() || plazo.equals("0");
    }

    private void actualizarTipoEgreso() {
        boolean contado = esCompraDeContado();
        if (!contado) {
            cmbTipoEgreso.setSelectedIndex(0);
        }
        cmbTipoEgreso.setEnabled(contado);
    }

    private String tipoEgresoSeleccionado() {
        Object seleccion = cmbTipoEgreso.getSelectedItem();
        String tipo = seleccion == null ? "" : seleccion.toString().trim();
        return tipo.equals("LOCAL") || tipo.equals("GENERAL") ? tipo : "";
    }

    private boolean validarDatosCompra() {
        ModeloContacto datosVendedor = DATOS_CLIENTE_CARGADO == null ? new ModeloContacto() : DATOS_CLIENTE_CARGADO;
        actualizarTipoEgreso();
        boolean faltaTipoEgreso = !saltarPasos && tipoProceso.equals(TipoDocumento.COMPRA.getValor()) && esCompraDeContado()
                && cmbTipoEgreso.getSelectedItem().toString().trim().isEmpty();
        if (!squemaCompras.validacionesCompra(datosVendedor, tipoProceso, txtNumero.getText(), cmbTipo.getSelectedItem().toString(),
                txtDiasPlazo.getText(), faltaTipoEgreso)) {
            return false;
        }

        if (Constantes.esDocumentoSoporte(obtenerTipoComprobante()) && tipoProceso.equals(TipoDocumento.COMPRA.getValor())
                && !squemaDocumentoSoporte.validacionesDocumentoSoporte(datosVendedor, false)) {
            return false;
        }

        return squemaCompras.validacionesDetalleCompra(tblProductos, obtenerTipoComprobante(), tipoProceso);
    }

    private String nombreDocumento() {
        return tipoProceso.equals(TipoDocumento.COMPRA.getValor()) ? "Compra" : "Orden de compra";
    }

    private void btnBuscTercerosActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBuscTercerosActionPerformed
        ventanaTerceros("");
    }//GEN-LAST:event_btnBuscTercerosActionPerformed

    private void btnBusProdActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBusProdActionPerformed
        ventanaProductos("");
    }//GEN-LAST:event_btnBusProdActionPerformed

    private void lbProducto2KeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_lbProducto2KeyReleased
        // TODO add your handling code here:
    }//GEN-LAST:event_lbProducto2KeyReleased

    private void txtCantidadFocusGained(java.awt.event.FocusEvent evt) {//GEN-FIRST:event_txtCantidadFocusGained
        // TODO add your handling code here:
    }//GEN-LAST:event_txtCantidadFocusGained

    private void txtCantidadKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtCantidadKeyReleased
        // TODO add your handling code here:
    }//GEN-LAST:event_txtCantidadKeyReleased

    private void txtCodigoProductoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtCodigoProductoActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtCodigoProductoActionPerformed

    private void txtCantidadActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtCantidadActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtCantidadActionPerformed

    private void btnInformacionProductosActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnInformacionProductosActionPerformed
        if (tblProductos.getRowCount() <= 0) {
            ControladorAlertas.alertFail("No ha ingresado ningún producto");
            return;
        }

        List<MovimientoInventario> lineas;
        try {
            lineas = generarListadoProductos(Bodegas.predeterminada());
        } catch (ArithmeticException e) {
            ControladorAlertas.alertFail("Hay productos con cantidad en cero; corrija la cantidad para ver el análisis");
            return;
        }

        VistaAnalisisCostoUtilidad detalle = new VistaAnalisisCostoUtilidad(null, true, lineas);
        detalle.setVisible(true);
    }//GEN-LAST:event_btnInformacionProductosActionPerformed

    private void tblProductosKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_tblProductosKeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_tblProductosKeyPressed

    private void txtPorcentajeMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_txtPorcentajeMouseClicked
        if (instancias.getConfiguraciones().isFacturaElectronica()) {
            if (DatosMaestra.isDescuentoValor()) {
                alertas.alert("Cuando el tipo de descuento es en pesos ($), esta opción general no está disponible. "
                        + "Debes asignar el descuento directamente al producto específico.");
                txtCodigoProducto.requestFocus();
                return;
            }

            txtCodigoProducto.requestFocus();
            abrirModalDescuentos();
        }
    }//GEN-LAST:event_txtPorcentajeMouseClicked

    private void txtPorcentajeMouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_txtPorcentajeMouseEntered
        if (instancias.getConfiguraciones().isFacturaElectronica()) {
            if (DatosMaestra.isDescuentoValor()) {
                txtCodigoProducto.requestFocus();
            }
        }
    }//GEN-LAST:event_txtPorcentajeMouseEntered

    private void txtPorcentajeMouseExited(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_txtPorcentajeMouseExited
        if (instancias.getConfiguraciones().isFacturaElectronica()) {
            if (DatosMaestra.isDescuentoValor()) {
                txtCodigoProducto.requestFocus();
            }
        }
    }//GEN-LAST:event_txtPorcentajeMouseExited

    private void txtPorcentajeFocusGained(java.awt.event.FocusEvent evt) {//GEN-FIRST:event_txtPorcentajeFocusGained
        if (instancias.getConfiguraciones().isFacturaElectronica()) {
            if (DatosMaestra.isDescuentoValor()) {
                txtCodigoProducto.requestFocus();
            } else {
                txtCodigoProducto.requestFocus();
                abrirModalDescuentos();
            }
        }
    }//GEN-LAST:event_txtPorcentajeFocusGained

    private void tblComprobantesMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tblComprobantesMouseClicked
        for (int i = 0; i < tblComprobantes.getRowCount(); i++) {
            tblComprobantes.setValueAt(false, i, 2);
        }

        if (tblComprobantes.getSelectedRow() == -1) {
            tblComprobantes.setValueAt(true, 0, 2);
            actualizarConsecutivo(0);
        } else {
            tblComprobantes.setValueAt(true, tblComprobantes.getSelectedRow(), 2);
            actualizarConsecutivo(tblComprobantes.getSelectedRow());
        }
    }//GEN-LAST:event_tblComprobantesMouseClicked

    private void tblComprobantesMouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tblComprobantesMouseEntered

    }//GEN-LAST:event_tblComprobantesMouseEntered

    private void tblComprobantesMouseExited(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tblComprobantesMouseExited
        for (int i = 0; i < tblComprobantes.getRowCount(); i++) {
            tblComprobantes.setValueAt(false, i, 2);
        }

        if (tblComprobantes.getSelectedRow() == -1) {
            tblComprobantes.setValueAt(true, 0, 2);
            actualizarConsecutivo(0);
        } else {
            tblComprobantes.setValueAt(true, tblComprobantes.getSelectedRow(), 2);
            actualizarConsecutivo(tblComprobantes.getSelectedRow());
        }
    }//GEN-LAST:event_tblComprobantesMouseExited

    private void btnImportarExcel1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnImportarExcel1ActionPerformed
        boolean detallados = instancias.getConfiguraciones().isProductosDetallados();
        String plantilla = detallados ? DescargadorPlantillas.CARGAR_COMPRA_DETALLADA : DescargadorPlantillas.CARGAR_COMPRA;
        DescargadorPlantillas.descargar(this, plantilla, new PlantillaCompra(detallados));
    }//GEN-LAST:event_btnImportarExcel1ActionPerformed

    private void btnImportarExcel2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnImportarExcel2ActionPerformed
        new VistaSoporteMercantil(instancias.getMenu(), true).setVisible(true);
    }//GEN-LAST:event_btnImportarExcel2ActionPerformed

    private boolean existeProductoDetalle(String codigoProducto) {
        for (int i = 0; i < tblDetalle.getRowCount(); i++) {
            String producto = obtenerValorTabla(i, 0, tblDetalle);
            if (producto.equals(codigoProducto)) {
                return true;
            }
        }

        return false;
    }

    private String obtenerValorTabla(int row, int col, JTable tabla) {
        Object value = tabla.getValueAt(row, col);
        return value != null ? value.toString() : "";
    }

    private List<MovimientoInventario> generarListadoProductos(String idBodega) {

        List<MovimientoInventario> movimientos = new ArrayList<>();

        for (int i = 0; i < tblProductos.getRowCount(); i++) {
            ModeloProducto producto = daoProducto.obtenerDatosProducto(tblProductos.getValueAt(i, 24).toString(), idBodega);
            BigDecimal cantidad = Utilidades.convertirBigDecimal(tblProductos.getValueAt(i, 14).toString());

            BigDecimal valorProducto;
            if (instancias.getRegimen().equals("SinIva")) {
                valorProducto = big.getMoneda(tblProductos.getValueAt(i, 21).toString());
            } else {
                valorProducto = big.getMoneda(tblProductos.getValueAt(i, 4).toString());
            }

            valorProducto = valorProducto.divide(cantidad, 4, RoundingMode.HALF_UP);
            MovimientoInventario inventario = new MovimientoInventario(producto, cantidad, valorProducto, "");
            movimientos.add(inventario);
        }

        return movimientos;
    }

    private List<DetalleProducto> generarDetallesProductos(String estadoDetalleProducto) {
        UtilidadesDetalleProducto utilidadesDetalleProducto = new UtilidadesDetalleProducto(tblDetalle);
        return utilidadesDetalleProducto.generarDetallesProductos(estadoDetalleProducto);
    }

    private List<DetalleProducto> generarDetallesProductos(String idProducto, String estadoDetalleProducto) {
        List<DetalleProducto> resultado = new java.util.ArrayList<>();
        for (DetalleProducto detalle : generarDetallesProductos(estadoDetalleProducto)) {
            if (idProducto.equals(detalle.getProducto())) {
                resultado.add(detalle);
            }
        }
        return resultado;
    }

    private String obtenerTipoComprobanteCompra() {
        if (!tipoProceso.equals(TipoDocumento.COMPRA.getValor())) {
            return "";
        }

        String seleccionado = obtenerTipoComprobante();
        boolean seEnviaComoSoporte = instancias.getConfiguraciones().isFacturaElectronica() && !Constantes.COMPRA_NORMAL.equals(seleccionado);

        return seEnviaComoSoporte || Constantes.esDocumentoSoporte(seleccionado) ? Constantes.DOCUMENTO_SOPORTE : Constantes.COMPRA_NORMAL;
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

        return tipoComprobante;
    }

    private void cargarDetallesEnTabla(List<DetalleProducto> detalles) {
        for (DetalleProducto detalle : detalles) {
            String fechaFormateada = detalle.getFechaVencimiento() != null ? metodos.fecha(detalle.getFechaVencimiento().toString()) : "";
            modeloDetalleProductos.addRow(new Object[]{
                detalle.getProducto(),
                detalle.getImei(),
                detalle.getLote(),
                fechaFormateada,
                detalle.getTemperatura(),
                detalle.getCantidad(),
                detalle.getDescripcion(),
                detalle.getColor(),
                detalle.getTalla()
            });
        }
    }

    private void cargarPreCompra() {
        cargarDetallesEnTabla(daoDetalleProducto.obtenerDetalleProductosPrecargados(TipoDocumento.COMPRA.getValor()));

        Object[][] mat = instancias.getSql().getProductosPrecompra(TipoDocumento.COMPRA.getValor(), instancias.getUsuario());

        for (Object[] reg : mat) {
            cargarProductoPreCompra((String) reg[0], new Double((String) reg[4]) + "", Integer.parseInt((String) reg[3]), big.getBigDecimal(reg[5]) + "", (String) reg[9]);

            BigDecimal porcentajeDescuento = BigDecimal.ZERO;
            BigDecimal descuentoAplicado = big.getBigDecimal(reg[6]);
            BigDecimal subtotalGeneral = big.getBigDecimal(reg[7]);

            if (descuentoAplicado.compareTo(BigDecimal.ZERO) > 0) {
                if (DatosMaestra.isCostoConIva()) {
                    BigDecimal totalGeneral = big.getBigDecimal(reg[10]).add(descuentoAplicado);
                    porcentajeDescuento = descuentoAplicado.multiply(big.getBigDecimal("100")).divide(totalGeneral, 2, RoundingMode.HALF_DOWN);
                } else {
                    BigDecimal totalGeneral = subtotalGeneral.add(descuentoAplicado);
                    porcentajeDescuento = descuentoAplicado.divide(totalGeneral, 2, RoundingMode.HALF_DOWN).multiply(big.getBigDecimal("100"));
                }
            }

            tblProductos.setValueAt(big.setNumero(porcentajeDescuento), tblProductos.getRowCount() - 1, 5);
            tblProductos.setValueAt(big.setMoneda(descuentoAplicado), tblProductos.getRowCount() - 1, 6);
            tblProductos.setValueAt(reg[9], tblProductos.getRowCount() - 1, 25);

            KeyEvent x = new KeyEvent(this, WIDTH, WIDTH, WIDTH, KeyEvent.VK_ENTER);
            tblProductosKeyReleased(x);
        }
    }

    public void actualizarTablaResoluciones() {
        while (tblComprobantes.getRowCount() > 0) {
            modeloComprobantes.removeRow(0);
        }

        List<ModeloResolucion> resoluciones = daoResoluciones.obtenerResoluciones(TipoDocumento.COMPRA.getValor());
        for (ModeloResolucion resolucion : resoluciones) {
            modeloComprobantes.addRow(new Object[]{resolucion.getIdResolucion(), resolucion.getDescripcionResolucion(), false, resolucion.getNumeroResolucion(), resolucion.getFechaInicio(),
                resolucion.getNumeracionDel(), resolucion.getNumeracionHasta(), resolucion.getTipoResolucion(), resolucion.getPrefijo(), resolucion.getConsecutivo(), resolucion.getDisenho()});
        }

        if (tblComprobantes.getRowCount() == 0) {
            return;
        }
        tblComprobantes.setValueAt(true, 0, 2);
        actualizarConsecutivo(0);
    }

    private void actualizarConsecutivo(int fila) {
        String prefijo = null == tblComprobantes.getValueAt(fila, 8) ? "" : tblComprobantes.getValueAt(fila, 8).toString();
        int consecutivo = null == tblComprobantes.getValueAt(fila, 9) ? 0 : Integer.parseInt(tblComprobantes.getValueAt(fila, 9).toString());

        if (consecutivo == 0) {
            ControladorAlertas.alert("Resolución sin consecutivo, verifique para que pueda continuar");
            return;
        }

        lbNoFactura.setText(prefijo + consecutivo);
    }

    private String obtenerConsecutivoResolucion() {
        for (int i = 0; i < tblComprobantes.getRowCount(); i++) {
            if (Boolean.TRUE.equals(tblComprobantes.getValueAt(i, 2))) {

                String idResolucion = tblComprobantes.getValueAt(i, 0).toString();
                if (idResolucion == null || idResolucion.trim().isEmpty()) {
                    ControladorAlertas.alert("Resolución sin id, verifique para continuar");
                    return null;
                }

                if (!Validaciones.Configuraciones.VigenciaResolucion.validar(idResolucion)) {
                    return null;
                }

                Integer consecutivoResolucion = daoResoluciones.obtenerConsecutivoResolucion(Integer.parseInt(idResolucion));
                if (consecutivoResolucion == 0) {
                    ControladorAlertas.alertFail("Error al obtener el consecutivo");
                    return null;
                }

                return consecutivoResolucion.toString();
            }
        }

        ControladorAlertas.alert("Seleccione una resolución para continuar");
        return null;
    }

    private String prefijoResolucionSeleccionada() {
        for (int i = 0; i < tblComprobantes.getRowCount(); i++) {
            if (Boolean.TRUE.equals(tblComprobantes.getValueAt(i, 2))) {
                Object prefijo = tblComprobantes.getValueAt(i, 8);
                return prefijo == null ? "" : prefijo.toString().trim();
            }
        }
        return "";
    }

    private void aumentarConsecutivoResolucion() {
        for (int i = 0; i < tblComprobantes.getRowCount(); i++) {
            if (Boolean.TRUE.equals(tblComprobantes.getValueAt(i, 2))) {
                String idResolucion = tblComprobantes.getValueAt(i, 0).toString();
                if (idResolucion == null || idResolucion.trim().isEmpty()) {
                    ControladorAlertas.alert("Resolución sin id, verifique para continuar");
                    return;
                }

                if (!daoResoluciones.aumentarConsecutivoResolucion(Integer.parseInt(idResolucion))) {
                    ControladorAlertas.alertFail("Error al aumentar consecutivo");
                }
            }
        }
    }

    public void eliminarRegistros(String codigo) {
        for (int i = tblDetalle.getRowCount() - 1; i >= 0; i--) {
            if (tblDetalle.getValueAt(i, 0).equals(codigo)) {
                modeloDetalleProductos.removeRow(i);
            }
        }

        for (int i = 0; i < tblProductos.getRowCount(); i++) {
            if (tblProductos.getValueAt(i, 24).equals(codigo)) {
                modeloProductos.removeRow(i);
            }
        }
    }

    public void cargarProductoDesdeDetalleProducto(String codigo, BigDecimal cantidad, BigDecimal valorPonderadoDigitado) {
        cargarProducto(codigo, cantidad, 1, "DetalleProducto");

        int ultimaFila = tblProductos.getRowCount() - 1;
        if (ultimaFila < 0 || !codigo.equals(obtenerValorTabla(ultimaFila, 24, tblProductos))) {
            return;
        }

        if (valorPonderadoDigitado != null && valorPonderadoDigitado.compareTo(BigDecimal.ZERO) > 0) {
            ModeloProducto producto = daoProducto.buscarPorCodigo(codigo);
            BigDecimal utilidad = big.getBigDecimal(producto.getL1()).subtract(valorPonderadoDigitado);

            tblProductos.setValueAt(big.setMoneda(utilidad), ultimaFila, 17);
            tblProductos.setValueAt(big.setMoneda(valorPonderadoDigitado), ultimaFila, 2);
            tblProductos.setValueAt(big.setMoneda(valorPonderadoDigitado), ultimaFila, 15);
        }

        calcularTabla(ultimaFila);
        marcarFocoTabla(false);
    }

    public void compraExterna(String codigo, String cantidad, BigDecimal costo) {
        btnLimpiarActionPerformed(null);

        cargarProductoDetal(codigo, cantidad, costo);

        tblProductos.setValueAt(costo, tblProductos.getRowCount() - 1, 2);
        KeyEvent evento = new KeyEvent(tblProductos, 0, 0, 0, 0);
        evento.setKeyCode(KeyEvent.VK_ENTER);

        tblProductosKeyReleased(evento);
        cmbTipo.setSelectedIndex(2);
        saltarPasos = true;
        btnGuardarActionPerformed(null);
    }

    public void actualizarVariables() {
        if (DatosMaestra.isCostoConImpoconsumo()) {
            tblProductos.getColumnModel().getColumn(9).setMinWidth(0);
            tblProductos.getColumnModel().getColumn(9).setPreferredWidth(0);
            tblProductos.getColumnModel().getColumn(9).setMaxWidth(0);
        } else {
            tblProductos.getColumnModel().getColumn(9).setMinWidth(100);
            tblProductos.getColumnModel().getColumn(9).setPreferredWidth(115);
            tblProductos.getColumnModel().getColumn(9).setMaxWidth(140);
        }

    }

    public void cargarProductoDetal(String codigo, String cantidad, BigDecimal precio) {

        ModeloProducto nodo = daoProducto.obtenerDatosProducto(codigo, Bodegas.predeterminada());

        if (nodo.getCodigo() != null) {

            if (cantidad.contains(".")) {
                cantidad = cantidad.replace(".", ",");
            }

            BigDecimal ponderado = BigDecimal.ZERO;
            BigDecimal ultimoCosto = BigDecimal.ZERO;
            try {
                UltimoPonderado ultimoPonderado = servicioActualizacionPonderado.obtenerUltimoPonderado(nodo.getIdSistema());
                ponderado = ultimoPonderado.getNuevoPonderado();
                ultimoCosto = ultimoPonderado.getUltimoCosto();
            } catch (SQLException ex) {
                Logger.getLogger(VistaInventarioInicial.class.getName()).log(Level.SEVERE, null, ex);
                alertas.alert("No se pudo consultar el último ponderado del producto");
            }

            BigDecimal utilidad;
            utilidad = big.getBigDecimal(nodo.getL1()).subtract(ponderado);

            modeloProductos.addRow(new Object[]{nodo.getCodigo(), nodo.getDescripcion(), big.setMoneda(precio),
                cantidad, big.setMoneda(big.getBigDecimal("0")), "0", big.setMoneda(big.getBigDecimal("0")), big.setNumero(big.getBigDecimal(nodo.getIva())),
                big.setNumero(big.getBigDecimal(nodo.getImpoconsumoVenta())), "0", nodo.getUnd(), big.setMoneda(ultimoCosto),
                big.setMoneda(big.getBigDecimal(nodo.getL1())), plu, (big.getBigDecimal("1").multiply(big.getMoneda(cantidad))), big.setMoneda(ponderado), 0,
                big.setMoneda(utilidad), "", "BD-Principal", false, this.simbolo + " 0", "0", new JLabel(icono), nodo.getIdSistema()});

            tblProductos.setColumnSelectionInterval(1, 1);
            tblProductos.setRowSelectionInterval(tblProductos.getRowCount() - 1, tblProductos.getRowCount() - 1);
            tblProductos.editCellAt(tblProductos.getRowCount() - 1, 1);
            tblProductos.transferFocus();
            txtCodigoProducto.setText("");

            KeyEvent x = new KeyEvent(this, WIDTH, WIDTH, WIDTH, KeyEvent.VK_ENTER);
            tblProductosKeyReleased(x);
            return;

        }
        ventanaProductos(codigo);
    }

    public void cargarProducto(String codigo, BigDecimal cantidad, int pluProducto, String formaCargo) {

        ModeloProducto nodo = daoProducto.buscarPorCodigo(codigo);

        if (nodo.getCodigo() == null || nodo.getCodigo().isEmpty()) {
            ventanaProductos(codigo);
            return;
        }

        if (instancias.getSql().getProdActivo(nodo.getCodigo())) {
            ControladorAlertas.alertFail("Este producto esta inactivo");
            lbProducto.requestFocus();
            return;
        }

        if (DatosMaestra.isCombinarProductos() && nodo.getUsuario().equals(TipoProducto.GENERICO.getValue())
                && combinarConFilaExistente(nodo, pluProducto, cantidad)) {
            return;
        }

        String tipo = Enums.DetalleTipoProducto.obtenerTipoProducto(nodo.getTipoProducto());

        if (!tipo.equals("") && !formaCargo.equals("DetalleProducto")) {
            VistaMovimientoDetalleProducto compraDetallada = new VistaMovimientoDetalleProducto(null, true, nodo, null, "Entrada", this.tipoProceso, BigDecimal.ZERO);
            compraDetallada.setLocationRelativeTo(null);
            compraDetallada.setVisible(true);
        } else {
            if (!formaCargo.equals("Directo") && this.plu) {
                this.plu = false;
                if (daoProducto.productoConPlu(nodo)) {
                    VistaSeleccionarPLU pluu = new VistaSeleccionarPLU(null, true, "bdProductos");
                    pluu.setInstancias(instancias, nodo.getIdSistema());
                    pluu.setOpc(this.tipoProceso);
                    pluu.setVisible(true);
                    return;
                }
            }

            ResultadoPluProducto resultadoPluProducto = daoProducto.obtenerDatosPluProducto(nodo, pluProducto);
            BigDecimal cantidadPlu = resultadoPluProducto.getCantidadPlu();
            BigDecimal listaPrecio = resultadoPluProducto.getListaPrecio();
            String codigoLista = resultadoPluProducto.getCodigoLista();
            String descripcion = resultadoPluProducto.getDescripcion();

            BigDecimal ponderado = BigDecimal.ZERO;
            BigDecimal ultimoCosto = BigDecimal.ZERO;
            try {
                UltimoPonderado ultimoPonderado = servicioActualizacionPonderado.obtenerUltimoPonderado(codigo);
                ponderado = ultimoPonderado.getNuevoPonderado();
                ultimoCosto = ultimoPonderado.getUltimoCosto();
            } catch (SQLException ex) {
                Logger.getLogger(VistaInventarioInicial.class.getName()).log(Level.SEVERE, null, ex);
                ControladorAlertas.alert("No se pudo consultar el último ponderado del producto");
            }

            BigDecimal utilidad;
            utilidad = big.getBigDecimal(nodo.getL1()).subtract(ponderado);

            modeloProductos.addRow(new Object[]{
                codigoLista,
                descripcion,
                big.setMoneda(ponderado.multiply(cantidadPlu)),
                Utilidades.formatearCantidad(cantidad), big.setMoneda(big.getBigDecimal("0")), "0", big.setMoneda(big.getBigDecimal("0")), big.setNumero(big.getBigDecimal(nodo.getIva())),
                big.setNumero(big.getBigDecimal(nodo.getImpoconsumoVenta())), "0", nodo.getUnd(), big.setMoneda(ultimoCosto),
                big.setMoneda(listaPrecio),
                pluProducto,
                Utilidades.formatearCantidad(cantidadPlu.multiply(cantidad)),
                big.setMoneda(ponderado), 0,
                big.setMoneda(utilidad), "", "BD-Principal", false, this.simbolo + " 0", "0", new JLabel(icono), nodo.getIdSistema(), ""});

            txtCodigoProducto.setText("");

            KeyEvent x = new KeyEvent(this, WIDTH, WIDTH, WIDTH, KeyEvent.VK_ENTER);
            tblProductosKeyReleased(x);

            txtCantidad.setText(DatosMaestra.getCantidadEstablecidaAlCargar());
            if (!formaCargo.equals("DetalleProducto")) {
                marcarFocoTabla(true);
            }
        }
    }

    private boolean combinarConFilaExistente(ModeloProducto nodo, int pluProducto, BigDecimal cantidad) {
        for (int i = 0; i < tblProductos.getRowCount(); i++) {
            String idProductoTabla = tblProductos.getValueAt(i, 24).toString();
            boolean mismoProducto = nodo.getIdSistema().equals(idProductoTabla);

            int pluTabla = Integer.parseInt(tblProductos.getValueAt(i, 13).toString());
            boolean mismoPlu = pluProducto == pluTabla;
            if (!mismoProducto || !mismoPlu) {
                continue;
            }

            BigDecimal cantidadActual = Utilidades.convertirBigDecimal(tblProductos.getValueAt(i, 3).toString());
            BigDecimal cantidadFinal = cantidadActual.add(cantidad);
            tblProductos.setValueAt(Utilidades.formatearCantidadVista(cantidadFinal), i, 3);

            calcularTabla(i);
            txtCodigoProducto.setText("");
            tblProductos.setColumnSelectionInterval(0, 0);
            tblProductos.setRowSelectionInterval(i, i);
            txtCodigoProducto.requestFocus();

            txtCantidad.setText(DatosMaestra.getCantidadEstablecidaAlCargar());
            return true;
        }

        return false;
    }

    private void marcarFocoTabla(boolean cantidadEditable) {
        final int ultimaFila = tblProductos.getRowCount() - 1;
        if (ultimaFila < 0) {
            return;
        }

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

    public void cargarProductoPreCompra(String codigo, String cantidad, int plu, String valor, String tipoDescuento) {

        ModeloProducto nodo = daoProducto.obtenerDatosProducto(codigo, Bodegas.predeterminada());

        if (nodo.getIdSistema() != null) {
            String cant2 = "1";
            String desc = nodo.getDescripcion();
            String lista = nodo.getL1();
            switch (plu) {
                case 2:
                    cant2 = nodo.getCantidadLista(2).toPlainString();
                    desc = nodo.getDescripcionLista(2);
                    lista = nodo.getPrecioLista(2).toPlainString();
                    break;
                case 3:
                    cant2 = nodo.getCantidadLista(3).toPlainString();
                    desc = nodo.getDescripcionLista(3);
                    lista = nodo.getPrecioLista(3).toPlainString();
                    break;
                case 4:
                    cant2 = nodo.getCantidadLista(4).toPlainString();
                    desc = nodo.getDescripcionLista(4);
                    lista = nodo.getPrecioLista(4).toPlainString();
                    break;
                case 5:
                    cant2 = nodo.getCantidadLista(5).toPlainString();
                    desc = nodo.getDescripcionLista(5);
                    lista = nodo.getPrecioLista(5).toPlainString();
                    break;
                case 6:
                    cant2 = nodo.getCantidadLista(6).toPlainString();
                    desc = nodo.getDescripcionLista(6);
                    lista = nodo.getPrecioLista(6).toPlainString();
                    break;
                case 7:
                    cant2 = nodo.getCantidadLista(7).toPlainString();
                    desc = nodo.getDescripcionLista(7);
                    lista = nodo.getPrecioLista(7).toPlainString();
                    break;
                case 8:
                    cant2 = nodo.getCantidadLista(8).toPlainString();
                    desc = nodo.getDescripcionLista(8);
                    lista = nodo.getPrecioLista(8).toPlainString();
                    break;
            }
            if (cantidad.contains(".")) {
                cantidad = cantidad.replace(".", ",");
            }

            BigDecimal ultimoCosto = BigDecimal.ZERO;
            try {
                UltimoPonderado ultimoPonderado = servicioActualizacionPonderado.obtenerUltimoPonderado(nodo.getIdSistema());
                ultimoCosto = ultimoPonderado.getUltimoCosto();
            } catch (SQLException ex) {
                Logger.getLogger(VistaInventarioInicial.class.getName()).log(Level.SEVERE, null, ex);
                alertas.alert("No se pudo consultar el último ponderado del producto");
            }

            BigDecimal ponderado = big.getBigDecimal(valor + "");
            BigDecimal utilidad;
            utilidad = big.getBigDecimal(nodo.getL1()).subtract(ponderado);

            modeloProductos.addRow(new Object[]{nodo.getCodigo(), desc, big.setMoneda(ponderado),
                cantidad, big.setMoneda(big.getBigDecimal("0")), "0", big.setMoneda(big.getBigDecimal("0")), big.setNumero(big.getBigDecimal(nodo.getIva())),
                big.setNumero(big.getBigDecimal(nodo.getImpoconsumoVenta())), "0", nodo.getUnd(), big.setMoneda(ultimoCosto),
                big.setMoneda(big.getBigDecimal(lista)), plu, (big.getBigDecimal(cant2).multiply(big.getMoneda(cantidad))), big.setMoneda(ponderado), 0, big.setMoneda(utilidad),
                "", "BD-Principal", false, this.simbolo + " 0", "0", new JLabel(icono), nodo.getIdSistema(), tipoDescuento});

            tblProductos.setColumnSelectionInterval(1, 1);
            tblProductos.setRowSelectionInterval(tblProductos.getRowCount() - 1, tblProductos.getRowCount() - 1);
            tblProductos.editCellAt(tblProductos.getRowCount() - 1, 1);
            tblProductos.transferFocus();
            txtCodigoProducto.setText("");

            KeyEvent x = new KeyEvent(this, WIDTH, WIDTH, WIDTH, KeyEvent.VK_ENTER);
            tblProductosKeyReleased(x);
        }

    }

    public void ventanaProductos(String codigo) {
        String lugar = "sinArmados";
        VistaBuscadorProductos buscar = new VistaBuscadorProductos(null, true, false, lugar);
        buscar.setOpc(tipoProceso);
        buscar.setIngreso(this);
        buscar.setLocationRelativeTo(null);
        instancias.setBusProductos(buscar);
        instancias.setCampoActual(txtCodigoProducto);
        buscar.noEncontrado(codigo.replace("'", "//"));
        buscar.show();
    }

    public void cargarCliente(String nit) {
        ModeloContacto nodo = instancias.getSql().getDatosTercero(nit);
        if (nodo.getId() != null) {
            txtNit.setText(nodo.getId());
            txtNombre.setText(nodo.getNombre());
            txtTelefono.setText(nodo.getTelefono());
            txtNumero.requestFocus();
            DATOS_CLIENTE_CARGADO = nodo;
            return;
        }
        ventanaTerceros(nit);
    }

    public void ventanaTerceros(String nit) {
        VistaBuscadorContactos buscar = new VistaBuscadorContactos(instancias.getMenu(), true, false, null, "");
        buscar.setOpc("ingreso");
        buscar.setLocationRelativeTo(null);
        instancias.setBusClientes(buscar);
        instancias.setCampoActual(txtNit);
        txtNit.requestFocus();
        buscar.noEncontrado(nit);
        buscar.show();
    }

    public void nuevoProveedor(String id) {
        txtNit.setText(id);
        cargarCliente(id);
        txtCodigoProducto.requestFocus();
    }

    private void guardarMovimientos() {
        guardarPrecompra();
        guardarDetalleProductos();
    }

    private void guardarPrecompra() {
        boolean noPuedaGuardar = false;

        while (!noPuedaGuardar) {
            noPuedaGuardar = instancias.getSql().eliminarPrecompra(TipoDocumento.COMPRA.getValor(), instancias.getUsuario());
        }

        for (int i = 0; i < tblProductos.getRowCount(); i++) {
            Object vectCompra[] = {TipoDocumento.COMPRA.getValor(), tblProductos.getValueAt(i, 24), big.getMoneda((String) tblProductos.getValueAt(i, 2)),
                tblProductos.getValueAt(i, 14), big.getMoneda((String) tblProductos.getValueAt(i, 6)), big.getMoneda((String) tblProductos.getValueAt(i, 21)),
                big.getMoneda((String) tblProductos.getValueAt(i, 22)), big.getMoneda((String) tblProductos.getValueAt(i, 4)),
                tblProductos.getValueAt(i, 7).toString(), tblProductos.getValueAt(i, 1), tblProductos.getValueAt(i, 13) + "",
                tblProductos.getValueAt(i, 3), big.getMoneda((String) tblProductos.getValueAt(i, 2)), "",
                big.getMoneda((String) tblProductos.getValueAt(i, 9)), tblProductos.getValueAt(i, 8).toString(), instancias.getUsuario(),
                tblProductos.getValueAt(i, 25).toString()};

            ndCompra nodoComp = metodos.llenarCompra(vectCompra);

            if (!instancias.getSql().agregarPrecompra(nodoComp)) {
                ControladorAlertas.alertFail("Hubo un problema al guardar la precompra");
            }
        }
    }

    public void guardarDetalleProductos() {
        while (!instancias.getSql().eliminarPrecompraDetalle(TipoDocumento.COMPRA.getValor())) {
        }

        List<DetalleProducto> detalles = new ArrayList<>();
        for (int i = 0; i < tblDetalle.getRowCount(); i++) {
            detalles.add(construirDetalleDesdeFilaTabla(i));
        }

        if (!daoDetalleProducto.guardarListaDetallesPrecargados(TipoDocumento.COMPRA.getValor(), detalles)) {
            ControladorAlertas.alertFail("Hubo un problema al guardar la precompra detallada");
        }
    }

    private DetalleProducto construirDetalleDesdeFilaTabla(int fila) {
        String producto = tblDetalle.getValueAt(fila, 0).toString();
        String imei = tblDetalle.getValueAt(fila, 1).toString();
        String lote = tblDetalle.getValueAt(fila, 2).toString();
        String temperatura = tblDetalle.getValueAt(fila, 4).toString();
        String descripcion = tblDetalle.getValueAt(fila, 6).toString();
        String color = tblDetalle.getValueAt(fila, 7).toString();
        String talla = tblDetalle.getValueAt(fila, 8).toString();

        BigDecimal cantidad = Utilidades.convertirBigDecimal(tblDetalle.getValueAt(fila, 5).toString());
        if (cantidad.compareTo(BigDecimal.ZERO) <= 0) {
            cantidad = BigDecimal.ONE;
        }

        String fecha = tblDetalle.getValueAt(fila, 3).toString();
        if (fecha.isEmpty()) {
            fecha = metodosGenerales.fecha();
        }

        return new DetalleProducto(
                null, producto, descripcion, imei, lote, color, talla,
                LocalDate.parse(metodos.fechaConsulta(fecha)), temperatura, null, null, cantidad, null
        );
    }

    public void cargarDetallado(String prod, String imei, String lote, String fechaVence, String temp, BigDecimal cantidad, String nombre, String color, String talla) {
        modeloDetalleProductos.addRow(new Object[]{prod, imei, lote, fechaVence, temp, cantidad, nombre, color, talla});

        if (tipoProceso.equals(TipoDocumento.COMPRA.getValor()) && txtCargarCompra.getText().isEmpty()) {
            guardarDetalleProductos();
        }
    }

    public void cargarTotales() {

        int i;

        BigDecimal subtotal, iva, impoconsumo, total, descuentos, rtf, rti;
        subtotal = big.getBigDecimal("0");
        iva = big.getBigDecimal("0");
        impoconsumo = big.getBigDecimal("0");
        descuentos = big.getBigDecimal("0");
        total = big.getBigDecimal("0");
        rtf = big.getBigDecimal("0");
        rti = big.getBigDecimal("0");
        BigDecimal cantidadUnidades = BigDecimal.ZERO;

        for (i = 0; i < tblProductos.getRowCount(); i++) {
            subtotal = subtotal.add(big.getMoneda(String.valueOf(tblProductos.getValueAt(i, 4))));
            descuentos = descuentos.add(big.getMoneda(String.valueOf(tblProductos.getValueAt(i, 6))));
            impoconsumo = impoconsumo.add(big.getMoneda(String.valueOf(tblProductos.getValueAt(i, 9))));
            iva = iva.add(big.getMoneda(String.valueOf(tblProductos.getValueAt(i, 22))));
            total = total.add(big.getMoneda(String.valueOf(tblProductos.getValueAt(i, 21))));
            cantidadUnidades = cantidadUnidades.add(Utilidades.convertirBigDecimal(tblProductos.getValueAt(i, 3).toString()));
        }

        if (cmbRtf.getSelectedIndex() > 0) {
            rtf = ((subtotal.subtract(descuentos))).multiply(big.getBigDecimal(cmbRtf.getSelectedItem())).divide(big.getBigDecimal("100"), 2, RoundingMode.HALF_DOWN);
        }

        if (jCheckBox1.isSelected()) {
            rti = iva.multiply(big.getBigDecimal("15")).divide(big.getBigDecimal("100"), 2, RoundingMode.HALF_DOWN);
        }

        txtSubTotal.setText(big.setMoneda(subtotal));
        txtTotalDescuentos.setText(big.setMoneda(descuentos));
        txtTotalIva.setText(big.setMoneda(iva));
        txtTotalImpoconsumo.setText(big.setMoneda(impoconsumo));
        txtTotal.setText(big.setMoneda(total.subtract(rtf).subtract(rti)));

        txtRtf.setText(big.setMonedaExacta(rtf));
        txtRiva.setText(big.setMonedaExacta(rti));
        txtCantProductos.setText(Integer.toString(tblProductos.getRowCount()));
        txtCantUnidades.setText(Utilidades.formatearCantidadVista(cantidadUnidades));

    }

    public void desdeTraslado(String cliente, String[][] productos) {
        btnLimpiarActionPerformed(null);

        txtNit.setText(cliente);
        cargarCliente(cliente);

        for (String[] producto : productos) {
            cargarProducto(producto[0], BigDecimal.ONE, 1, "");
        }

        tblProductos.editCellAt(tblProductos.getSelectedRow(), 6);
        tblProductos.setColumnSelectionInterval(6, 6);
        tblProductos.transferFocus();

        for (int i = 0; i < tblProductos.getRowCount(); i++) {
            tblProductos.setValueAt(productos[i][1], i, 3);

            BigDecimal valor, cantidad, descuento, iva, subtotal, total;

            valor = big.getMoneda(String.valueOf(tblProductos.getValueAt(i, 2)));
            cantidad = big.getMoneda(String.valueOf(tblProductos.getValueAt(i, 3)));
            descuento = big.getMoneda(String.valueOf(tblProductos.getValueAt(i, 6)));
            iva = big.getMoneda(String.valueOf(tblProductos.getValueAt(i, 7)));
            subtotal = (valor.multiply(cantidad)).subtract(descuento);
            iva = (big.getBigDecimal(subtotal).multiply(iva)).divide(new BigDecimal("100"));
            total = subtotal.add(iva);

            tblProductos.setValueAt(big.setMoneda(subtotal), i, 4);
            tblProductos.setValueAt(big.setMoneda(iva), i, 22);
            tblProductos.setValueAt(big.setMoneda(total), i, 21);

        }

        cargarTotales();
    }

    public void nuevoProducto(String id) {
        System.out.println("id producto nuevo " + id);
        cargarProducto(id, BigDecimal.ONE, 1, "");
    }

    public void cargarProductos(Object[][] productos) {
        String cantEstablecida = txtCantidad.getText();
        for (int i = 0; i < productos.length; i++) {
            this.plu = true;

            String codigo = productos[i][0].toString();
            String cantidad = productos[i][1].toString();
            if (cantidad.equals("0")) {
                cantidad = cantEstablecida;
            }
            cargarProducto(codigo, Utilidades.convertirBigDecimal(cantidad), 1, "");
        }
    }

    public void calcularTablaPreCompraValores() {
        int q = tblProductos.getRowCount();
        for (int i = 0; i < q; i++) {
            calcularTabla(i);
        }
    }

    private void calcularTabla(int fila) {

        BigDecimal valorProducto = big.getMoneda(tblProductos.getValueAt(fila, 2).toString());
        BigDecimal cantidad = Utilidades.convertirBigDecimal(tblProductos.getValueAt(fila, 3).toString().replace(".", "").replace(",", "."));
        if (cantidad.compareTo(BigDecimal.ZERO) <= 0) {
            cantidad = BigDecimal.ONE;
        }

        BigDecimal subtotal = valorProducto.multiply(cantidad);
        BigDecimal descuento = big.getMoneda(tblProductos.getValueAt(fila, 6).toString());
        tblProductos.setValueAt(big.setMoneda(descuento), fila, 6);

        BigDecimal porcentajeIva = Utilidades.convertirBigDecimal(tblProductos.getValueAt(fila, 7).toString()).divide(big.getBigDecimal("100"));
        BigDecimal porcentajeImpoconsumo = Utilidades.convertirBigDecimal(tblProductos.getValueAt(fila, 8).toString()).divide(big.getBigDecimal("100"));
        BigDecimal porcentajeDescuento = BigDecimal.ZERO;

        if (subtotal.compareTo(BigDecimal.ZERO) > 0) {
            if (DatosMaestra.isDescuentoValor()) {
                porcentajeDescuento = big.getBigDecimal(descuento.multiply(big.getBigDecimal("100")).divide(subtotal, 2, RoundingMode.HALF_DOWN));
            } else {
                porcentajeDescuento = big.getBigDecimal(tblProductos.getValueAt(fila, 5).toString().replace(".", "").replace(",", "."));
                descuento = subtotal.multiply(porcentajeDescuento.divide(big.getBigDecimal("100"), 2, RoundingMode.HALF_DOWN));
            }
        }

        BigDecimal valorIva;
        BigDecimal valorImpoconsumo;
        BigDecimal totalProducto;

        if (DatosMaestra.isCostoConIva()) {
            BigDecimal totalImpuestos = porcentajeIva.add(BigDecimal.ONE).multiply(porcentajeImpoconsumo.add(BigDecimal.ONE)).setScale(2, RoundingMode.DOWN);
            BigDecimal precioBase = subtotal.divide(totalImpuestos, 2, RoundingMode.HALF_DOWN);
            valorIva = precioBase.multiply(porcentajeIva);
            valorImpoconsumo = precioBase.multiply(porcentajeImpoconsumo);
            totalProducto = subtotal;
            subtotal = precioBase;
        } else {
            valorIva = subtotal.multiply(porcentajeIva);
            valorImpoconsumo = subtotal.multiply(porcentajeImpoconsumo);
            totalProducto = subtotal.add(valorIva).add(valorImpoconsumo);
        }

        subtotal = subtotal.subtract(descuento);
        totalProducto = totalProducto.subtract(descuento);

        tblProductos.setValueAt(big.setMoneda(valorProducto), fila, 2);
        tblProductos.setValueAt(Utilidades.formatearCantidadVista(cantidad), fila, 3);
        tblProductos.setValueAt(big.setMoneda(subtotal), fila, 4);
        tblProductos.setValueAt(Utilidades.formatearCantidadVista(porcentajeDescuento), fila, 5);
        tblProductos.setValueAt(big.setMoneda(descuento), fila, 6);
        tblProductos.setValueAt(big.setMoneda(valorImpoconsumo), fila, 9);
        tblProductos.setValueAt(big.setMoneda(valorIva), fila, 22);
        tblProductos.setValueAt(big.setMoneda(totalProducto), fila, 21);

        /*tblProductos.setValueAt(big.setMoneda(big.getMoneda(tblProductos.getValueAt(fila, 15).toString())), fila, 15);
         tblProductos.setValueAt(big.setMoneda(big.getMoneda(tblProductos.getValueAt(fila, 17).toString())), fila, 17);*/
        actualizarCantidadPLU(fila, cantidad);
        cargarTotales();
    }

    private String obtenerResolucionDocumentoSoporte() {
        for (int i = 0; i < tblComprobantes.getRowCount(); i++) {
            if (Boolean.TRUE.equals(tblComprobantes.getValueAt(i, 2))) {
                Object resolucion = tblComprobantes.getValueAt(i, 3);
                return resolucion != null ? resolucion.toString() : "";
            }
        }

        return "";
    }

    private ModeloDocumentoSoporte crearModeloDocumentoSoporte(String factura, ModeloContacto datosCliente) {

        ModeloDocumentoSoporte modeloDocumentoSoporte = new ModeloDocumentoSoporte();

        String prefijo = prefijoResolucionSeleccionada();
        String numero = factura.replace("ING-", "");
        if (!prefijo.isEmpty() && numero.startsWith(prefijo)) {
            numero = numero.substring(prefijo.length());
        }
        modeloDocumentoSoporte.setDsPrefijo(prefijo);
        modeloDocumentoSoporte.setDsNumeroFactura(numero);

        String tipoOperacion = cmbTipoImpresion.getSelectedItem().equals("POS") ? "POS" : "ESTANDAR";
        modeloDocumentoSoporte.setTipoOperacion(tipoOperacion);
        modeloDocumentoSoporte.setFechaEmision(metodos.fecha4(metodosGenerales.fecha()) + " " + metodosGenerales.fechaHora().split(" ")[1]);
        modeloDocumentoSoporte.setFechaVencimiento(metodos.fecha4(txtVencimiento.getText()));
        modeloDocumentoSoporte.setTipoDocumentoElectronico("SOPORTE_ADQUISICION");
        modeloDocumentoSoporte.setDsResolucionDian(documentosElectronicos.obtenerResolucionDocumento(tblComprobantes));

        if (!documentosElectronicos.construirDatosCliente(modeloDocumentoSoporte, datosCliente)) {
            return null;
        }

        if ((txtDiasPlazo.getText().equals("") || txtDiasPlazo.getText().equals("0"))) {
            modeloDocumentoSoporte.setFormaPago("CONTADO");
            modeloDocumentoSoporte.setMedioPago(mediosPagoGasto == null ? "EFECTIVO" : mediosPagoGasto.getMedioPrincipal());
        } else {
            modeloDocumentoSoporte.setFormaPago("CREDITO");
            modeloDocumentoSoporte.setMedioPago("EFECTIVO");
        }

        modeloDocumentoSoporte.setValorBruto(big.getMoneda(txtSubTotal.getText()).add(big.getMoneda(txtTotalDescuentos.getText())));

        BigDecimal total = big.getMoneda(txtTotal.getText().replace("Total: ", ""));
        modeloDocumentoSoporte.setValorBrutoMasTributos(total.add(big.getMoneda(txtTotalDescuentos.getText())));

        BigDecimal valorBaseImponible = BigDecimal.ZERO;
        for (int i = 0; i < tblProductos.getRowCount(); i++) {
            if (Integer.parseInt(tblProductos.getValueAt(i, 7).toString()) > 0 || Integer.parseInt(tblProductos.getValueAt(i, 8).toString()) > 0) {
                valorBaseImponible = valorBaseImponible.add(big.getMoneda(tblProductos.getValueAt(i, 4).toString()));
            }
        }

        modeloDocumentoSoporte.setValorBaseImponible(valorBaseImponible);
        modeloDocumentoSoporte.setDescuentoTotal(big.getMoneda(txtTotalDescuentos.getText()));
        modeloDocumentoSoporte.setCargoTotal(BigDecimal.ZERO);
        modeloDocumentoSoporte.setValorNeto(total);

        ModeloDetalleImpuestos resultadosImpuestos = obtenerImpuestosCompra(obtenerPorcentajeRetencionFuente());
        modeloDocumentoSoporte.setImpuestosCompra(resultadosImpuestos);

        ModeloDetalleProductos[] detalleProductos = obtenerDetalleProductos(factura);
        modeloDocumentoSoporte.setDetalleProductos(detalleProductos);

        ModeloDescuentos[] resultadosDescuentos = obtenerDescuentosFactura(big.getMoneda(txtTotalDescuentos.getText()));
        modeloDocumentoSoporte.setDescuentosFactura(resultadosDescuentos);
        return modeloDocumentoSoporte;
    }

    private ModeloDescuentos[] obtenerDescuentosFactura(BigDecimal descuentosDocumento) {

        String codigoDescuento = "", descripcionDescuento = "";
        for (int i = 0; i < tblProductos.getRowCount(); i++) {
            if (!("Sin-Permiso".equals(tblProductos.getValueAt(i, 25).toString()) || "".equals(tblProductos.getValueAt(i, 25).toString()))) {
                codigoDescuento = tblProductos.getValueAt(i, 25).toString().split("///")[0];
                descripcionDescuento = tblProductos.getValueAt(i, 25).toString().split("///")[1];
            }
        }

        BigDecimal valorBase;
        if (DatosMaestra.isCostoConIva()) {
            valorBase = big.getMoneda(txtTotal.getText().replace("Total: ", "")).add(big.getMoneda(txtTotalDescuentos.getText()));
        } else {
            valorBase = big.getMoneda(txtSubTotal.getText()).add(big.getMoneda(txtTotalDescuentos.getText()));
        }

        ModeloDescuentos[] informacionDescuentos = new ModeloDescuentos[1];

        if (descuentosDocumento.compareTo(BigDecimal.ZERO) > 0) {
            ModeloDescuentos modeloDescuento = new ModeloDescuentos();
            modeloDescuento.setTipo(false);
            modeloDescuento.setRazonDescuento(descripcionDescuento);
            modeloDescuento.setValorDescuento(Numeros.formatoDosDecimales.format(descuentosDocumento).replace(",", "."));
            modeloDescuento.setValorBase(Numeros.formatoDosDecimales.format(valorBase).replace(",", "."));
            System.out.println("valor base: " + Numeros.formatoDosDecimales.format(valorBase).replace(",", "."));

            BigDecimal porcentajeDescuento = descuentosDocumento.multiply(big.getBigDecimal(100)).divide(valorBase, 0, RoundingMode.HALF_UP);
            modeloDescuento.setPorcentaje(Numeros.formatoDosDecimales.format(porcentajeDescuento).replace(",", "."));
            System.out.println("porcentaje descuento: " + Numeros.formatoDosDecimales.format(porcentajeDescuento).replace(",", "."));
            modeloDescuento.setCodigoDescuento(codigoDescuento);
            informacionDescuentos[0] = modeloDescuento;
        }

        return informacionDescuentos;
    }

    private ModeloDetalleImpuestos obtenerImpuestosCompra(BigDecimal dsPorcentajeReteFuente) {

        List<Integer> ivas = new ArrayList<>();
        List<Integer> impoconsumos = new ArrayList<>();
        for (int i = 0; i < tblProductos.getRowCount(); i++) {
            int porcentajeIva = Integer.parseInt(tblProductos.getValueAt(i, 7).toString());
            int porcentajeConsumo = Integer.parseInt(tblProductos.getValueAt(i, 8).toString());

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
                if (Integer.parseInt(tblProductos.getValueAt(j, 7).toString()) == ivas.get(i)) {
                    subtotal = subtotal.add(big.getMoneda(tblProductos.getValueAt(j, 4).toString())).add(big.getMoneda(tblProductos.getValueAt(j, 6).toString()));
                    impuesto = impuesto.add(big.getMoneda(tblProductos.getValueAt(j, 22).toString()));
                }
            }

            informacionImpuestoIva[i][0] = subtotal;
            informacionImpuestoIva[i][1] = impuesto;
            informacionImpuestoIva[i][2] = Numeros.formatoDosDecimales.format(ivas.get(i)).replace(",", ".");
            informacionImpuestoIva[i][3] = "IVA";
        }

        for (int i = 0; i < impoconsumos.size(); i++) {
            BigDecimal subtotal = BigDecimal.ZERO;
            BigDecimal impuesto = BigDecimal.ZERO;
            for (int j = 0; j < tblProductos.getRowCount(); j++) {
                if (Integer.parseInt(tblProductos.getValueAt(j, 8).toString()) == impoconsumos.get(i)) {
                    subtotal = subtotal.add(big.getMoneda(tblProductos.getValueAt(j, 4).toString())).add(big.getMoneda(tblProductos.getValueAt(j, 6).toString()));;
                    impuesto = impuesto.add(big.getMoneda(tblProductos.getValueAt(j, 9).toString()));
                }
            }

            informacionImpuestoImpoconsumo[i][0] = subtotal;
            informacionImpuestoImpoconsumo[i][1] = impuesto;
            informacionImpuestoImpoconsumo[i][2] = Numeros.formatoDosDecimales.format(impoconsumos.get(i)).replace(",", ".");
            informacionImpuestoImpoconsumo[i][3] = "INC";
        }

        if (big.getMoneda(txtRiva.getText()).compareTo(BigDecimal.ZERO) > 0) {
            informacionReteIva[0][0] = big.getMoneda(txtTotalIva.getText());
            informacionReteIva[0][1] = big.getMoneda(txtRiva.getText());
            informacionReteIva[0][2] = "15.00";
            informacionReteIva[0][3] = "RETE_IVA";
        }

        if (big.getMoneda(txtRtf.getText()).compareTo(BigDecimal.ZERO) > 0) {
            BigDecimal subtotal = big.getMoneda(txtSubTotal.getText());
            informacionReteFuente[0][0] = subtotal;
            informacionReteFuente[0][1] = obtenerRetencionFuente(subtotal);

            String porcentajeReteFuente = Numeros.formatoDosDecimales.format(dsPorcentajeReteFuente).replace(",", ".");
            if (dsPorcentajeReteFuente.toString().startsWith("0")) {
                porcentajeReteFuente = "0" + Numeros.formatoDosDecimales.format(dsPorcentajeReteFuente).replace(",", ".");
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

    public void cargarDescuento(Integer fila, BigDecimal porcentajeDescuento, BigDecimal descuento, String descripcionDescuento) {
        if (null == porcentajeDescuento && null == descuento) {
            for (int i = 0; i < tblProductos.getRowCount(); i++) {
                tblProductos.setValueAt(0, i, 5);
                tblProductos.setValueAt("$ 0", i, 6);
                tblProductos.setValueAt("", i, 25);
                calcularTabla(i);
            }

            DESCUENTO_GENERAL_CARGADO = false;
        } else {
            if (null != fila) {
                if (null == porcentajeDescuento) {
                    tblProductos.setValueAt(descuento, fila, 6);
                } else {
                    tblProductos.setValueAt(porcentajeDescuento, fila, 5);
                }

                tblProductos.setValueAt(descripcionDescuento, fila, 25);
                calcularTabla(fila);
            } else {
                for (int i = 0; i < tblProductos.getRowCount(); i++) {
                    tblProductos.setValueAt(porcentajeDescuento, i, 5);
                    tblProductos.setValueAt(descripcionDescuento, i, 25);
                    calcularTabla(i);
                }

                DESCUENTO_GENERAL_CARGADO = true;
            }
        }

        if (tipoProceso.equals("ingreso") && txtCargarCompra.getText().isEmpty()) {
            guardarPrecompra();
        }
    }

    private void abrirModalDescuentos() {
        if (!tblProductos.isEditing()) {
            String tipoOpcion = "Opcion-General";
            if (DESCUENTO_GENERAL_CARGADO) {
                tipoOpcion = tblProductos.getValueAt(0, 25).toString();
            }

            JFrame framePrincipal = (JFrame) SwingUtilities.getWindowAncestor(this);
            dlgTipoDescuento descuentoProd = new dlgTipoDescuento(framePrincipal, null, null, null, tipoOpcion, BigDecimal.ZERO, this.tipoProceso);
            descuentoProd.setVisible(true);
        }
    }

    private void abrirModalDescuentosProducto(int filaSelecciona) {
        txtCodigoProducto.requestFocus();
        String descuento = "";
        String porcentajeDescuento = "";
        String tipoOpcion = tblProductos.getValueAt(filaSelecciona, 25).toString();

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

    private void actualizarCantidadPLU(int fila, BigDecimal cantidad) {
        String codigoProducto = tblProductos.getValueAt(fila, 24).toString();

        ModeloProducto producto = daoProducto.obtenerDatosProducto(codigoProducto, Bodegas.predeterminada());
        int numeroPLU = Integer.parseInt(Utilidades.formatearCantidad(tblProductos.getValueAt(fila, 13).toString()));

        ResultadoPluProducto resultadoPluProducto = daoProducto.obtenerDatosPluProducto(producto, numeroPLU);
        BigDecimal cantidadPLU = resultadoPluProducto.getCantidadPlu();

        tblProductos.setValueAt(big.setNumero(cantidad.multiply(cantidadPLU)), fila, 14);
        tblProductos.setValueAt(resultadoPluProducto.getDescripcion(), fila, 1);
    }

    private ModeloDetalleProductos[] obtenerDetalleProductos(String factura) {

        int cantidadTotal = tblProductos.getRowCount();
        ModeloDetalleProductos[] detalladoProductos = new ModeloDetalleProductos[cantidadTotal];

        for (int i = 0; i < tblProductos.getRowCount(); i++) {
            ModeloDetalleProductos modeloIndividual = new ModeloDetalleProductos();
            modeloIndividual.setNumeroFactura(factura);
            modeloIndividual.setEstandarProducto("UNSPSC");
            modeloIndividual.setUnidadMedida(tblProductos.getValueAt(i, 10).toString());

            BigDecimal totalIva = big.getMoneda(tblProductos.getValueAt(i, 22).toString());
            BigDecimal totalImpoconsumo = big.getMoneda(tblProductos.getValueAt(i, 9).toString());
            BigDecimal valorTotalBruto = big.getMoneda(tblProductos.getValueAt(i, 2).toString()).multiply(big.getBigDecimal(tblProductos.getValueAt(i, 3).toString()));
            if (DatosMaestra.isPrecioVentaConIva()) {
                valorTotalBruto = valorTotalBruto.subtract(totalIva).subtract(totalImpoconsumo);
            }

            modeloIndividual.setValorTotalBruto(valorTotalBruto);
            modeloIndividual.setValorIva(totalIva);
            modeloIndividual.setPorcentajeIva(big.getBigDecimal(tblProductos.getValueAt(i, 7).toString()));
            modeloIndividual.setValorConsumo(totalImpoconsumo);
            modeloIndividual.setPorcentajeConsumo(big.getBigDecimal(tblProductos.getValueAt(i, 8).toString()));

            modeloIndividual.setDescripcionArticulo(tblProductos.getValueAt(i, 1).toString());
            modeloIndividual.setUnidadesEmpaque(big.getBigDecimal(tblProductos.getValueAt(i, 14)).divide(big.getBigDecimal(tblProductos.getValueAt(i, 3)), 2, RoundingMode.HALF_UP));

            modeloIndividual.setCodigoArticulo(tblProductos.getValueAt(i, 0).toString());
            modeloIndividual.setCodigoVendedor(DATOS_CLIENTE_CARGADO.getId());
            modeloIndividual.setPrecioUnitario(big.getMoneda(tblProductos.getValueAt(i, 2).toString()));
            modeloIndividual.setCantidad(tblProductos.getValueAt(i, 3).toString());

            modeloIndividual.setFechaInicio(metodos.fecha4(metodosGenerales.fecha()));
            modeloIndividual.setCodigoGeneracion("POR_OPERACION");

            ModeloDescuentos[] resultadosDescuentos = obtenerDescuentosProducto(i);
            modeloIndividual.setDescuentoProducto(resultadosDescuentos);

            Object[][] impuestosProducto = obtenerImpuestosPorProducto(modeloIndividual, i);
            modeloIndividual.setImpuestosProducto(impuestosProducto);
            detalladoProductos[i] = modeloIndividual;
        }

        return detalladoProductos;
    }

    private ModeloDescuentos[] obtenerDescuentosProducto(int filaProducto) {

        String codigoDescuento = "", descripcionDescuento = "";
        if (!"".equals(tblProductos.getValueAt(filaProducto, 25).toString())) {
            codigoDescuento = tblProductos.getValueAt(filaProducto, 25).toString().split("///")[0];
            descripcionDescuento = tblProductos.getValueAt(filaProducto, 25).toString().split("///")[1];
        }

        BigDecimal valorProducto = big.getMoneda(String.valueOf(tblProductos.getValueAt(filaProducto, 2)));
        BigDecimal cantidad = big.getBigDecimal(tblProductos.getValueAt(filaProducto, 3).toString().replace(".", "").replace(",", "."));
        BigDecimal valorBase = valorProducto.multiply(cantidad);

        BigDecimal descuentoProducto = big.getMoneda(tblProductos.getValueAt(filaProducto, 6).toString());
        ModeloDescuentos[] informacionDescuentos = new ModeloDescuentos[1];

        if (big.getBigDecimal(tblProductos.getValueAt(filaProducto, 5)).compareTo(BigDecimal.ZERO) > 0) {
            ModeloDescuentos modeloDescuento = new ModeloDescuentos();
            modeloDescuento.setTipo(false);
            modeloDescuento.setRazonDescuento(descripcionDescuento);
            modeloDescuento.setValorDescuento(Numeros.formatoDosDecimales.format(descuentoProducto).replace(",", "."));
            modeloDescuento.setValorBase(Numeros.formatoDosDecimales.format(valorBase).replace(",", "."));

            int porcentajeDescuento = Integer.parseInt(tblProductos.getValueAt(filaProducto, 5).toString());
            modeloDescuento.setPorcentaje(Numeros.formatoDosDecimales.format(porcentajeDescuento).replace(",", "."));
            modeloDescuento.setCodigoDescuento(codigoDescuento);
            informacionDescuentos[0] = modeloDescuento;
        }

        return informacionDescuentos;
    }

    private Object[][] obtenerImpuestosPorProducto(ModeloDetalleProductos detalleProducto, int filaProducto) {

        int secuencia = 0;
        Object[][] informacionImpuestosFactura = new Object[2][4];

        BigDecimal baseProducto = BigDecimal.ZERO;

        if (DatosMaestra.isCostoConIva()) {
            BigDecimal cantidad = big.getBigDecimal(tblProductos.getValueAt(filaProducto, 3).toString().replace(".", "").replace(",", "."));
            BigDecimal subtotal = detalleProducto.getPrecioUnitario().multiply(cantidad);
            BigDecimal porcentajeIva = detalleProducto.getPorcentajeIva().divide(big.getBigDecimal("100"));
            BigDecimal porcentajeImpoconsumo = detalleProducto.getPorcentajeConsumo().divide(big.getBigDecimal("100"));
            BigDecimal totalImpuestos = porcentajeIva.add(BigDecimal.ONE).multiply(porcentajeImpoconsumo.add(BigDecimal.ONE)).setScale(2, RoundingMode.DOWN);
            baseProducto = subtotal.divide(totalImpuestos, 2, RoundingMode.HALF_DOWN);
        } else {
            baseProducto = big.getMoneda(tblProductos.getValueAt(filaProducto, 4).toString())
                    .add(big.getMoneda(tblProductos.getValueAt(filaProducto, 6).toString()));
        }

        if (detalleProducto.getValorIva().compareTo(BigDecimal.ZERO) > 0) {
            informacionImpuestosFactura[secuencia][0] = baseProducto;
            informacionImpuestosFactura[secuencia][1] = detalleProducto.getValorIva();
            informacionImpuestosFactura[secuencia][2] = Numeros.formatoDosDecimales.format(detalleProducto.getPorcentajeIva()).replace(",", ".");
            informacionImpuestosFactura[secuencia][3] = "IVA";
            secuencia++;
        }

        if (detalleProducto.getValorConsumo().compareTo(BigDecimal.ZERO) > 0) {
            informacionImpuestosFactura[secuencia][0] = baseProducto;
            informacionImpuestosFactura[secuencia][1] = detalleProducto.getValorConsumo();
            informacionImpuestosFactura[secuencia][2] = Numeros.formatoDosDecimales.format(detalleProducto.getPorcentajeConsumo()).replace(",", ".");
            informacionImpuestosFactura[secuencia][3] = "INC";
            secuencia++;
        }

        return informacionImpuestosFactura;
    }

    private void revalidarTabla() {
        tblProductos.removeEditor();
        int totalLineas = tblProductos.getRowCount();
        if (totalLineas > 0) {
            for (int i = 0; i < totalLineas; i++) {
                calcularTabla(i);
            }
        }
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private Vista.Estilos.Componentes.BotonAccion btnBusProd;
    private Vista.Estilos.Componentes.BotonAccion btnBuscTerceros;
    private Vista.Estilos.Componentes.BotonAccion btnGuardar;
    private Vista.Estilos.Componentes.BotonAccion btnImportarExcel;
    private Vista.Estilos.Componentes.BotonAccion btnImportarExcel1;
    private Vista.Estilos.Componentes.BotonAccion btnImportarExcel2;
    private Vista.Estilos.Componentes.BotonAccion btnInformacionAdicional;
    private Vista.Estilos.Componentes.BotonAccion btnInformacionProductos;
    private Vista.Estilos.Componentes.BotonAccion btnLimpiar;
    private javax.swing.ButtonGroup buttonGroup1;
    private Vista.Estilos.Componentes.CampoLista cmbRtf;
    private Vista.Estilos.Componentes.CampoLista cmbTipo;
    private Vista.Estilos.Componentes.CampoLista cmbTipoEgreso;
    private Vista.Estilos.Componentes.CampoLista cmbTipoImpresion;
    private Vista.Estilos.Componentes.Etiqueta etiqTotal;
    private Vista.Estilos.Componentes.Etiqueta etiqTotal1;
    private javax.swing.ButtonGroup grpTipoDescuento;
    private javax.swing.JCheckBox jCheckBox1;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel10;
    private javax.swing.JPanel jPanel13;
    private javax.swing.JPopupMenu jPopupMenu1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JScrollPane jScrollPane3;
    private javax.swing.JScrollPane jtblComprobantes;
    private Vista.Estilos.Componentes.Etiqueta lbCargar;
    private Vista.Estilos.Componentes.Etiqueta lbDiasPlazo;
    private Vista.Estilos.Componentes.Etiqueta lbFacturaNo;
    private Vista.Estilos.Componentes.Etiqueta lbFechaFactura;
    private Vista.Estilos.Componentes.Etiqueta lbNit;
    private Vista.Estilos.Componentes.Etiqueta lbNoFactura;
    private Vista.Estilos.Componentes.Etiqueta lbNombre;
    private Vista.Estilos.Componentes.Etiqueta lbNombre1;
    private Vista.Estilos.Componentes.Etiqueta lbNumero;
    private Vista.Estilos.Componentes.Etiqueta lbNumero1;
    private Vista.Estilos.Componentes.Etiqueta lbNumero2;
    private Vista.Estilos.Componentes.Etiqueta lbNumero3;
    private Vista.Estilos.Componentes.Etiqueta lbProducto;
    private Vista.Estilos.Componentes.Etiqueta lbProducto1;
    private Vista.Estilos.Componentes.Etiqueta lbProducto2;
    private Vista.Estilos.Componentes.Etiqueta lbSubtotal;
    private Vista.Estilos.Componentes.Etiqueta lbTipo;
    private Vista.Estilos.Componentes.Etiqueta lbTipoEgreso;
    private Vista.Estilos.Componentes.Etiqueta lbTotalDescuento;
    private Vista.Estilos.Componentes.Etiqueta lbVendedor1;
    private Vista.Estilos.Componentes.PanelTarjeta pblBotones;
    private javax.swing.JPanel pnlDatosAdicionales;
    private javax.swing.JPanel pnlFormulario;
    private javax.swing.JPanel pnlInvisible;
    private javax.swing.JMenuItem popBorrar;
    private javax.swing.JScrollPane scrollTblProductos;
    private javax.swing.JSeparator sepTotal;
    private Vista.Estilos.Componentes.TablaEstilo tblComprobantes;
    private Vista.Estilos.Componentes.TablaEstilo tblDetalle;
    private Vista.Estilos.Componentes.TablaEstilo tblProductos;
    private Vista.Estilos.Componentes.Etiqueta txtCantProductos;
    private Vista.Estilos.Componentes.Etiqueta txtCantUnidades;
    private Vista.Estilos.Componentes.CampoTexto txtCantidad;
    private Vista.Estilos.Componentes.CampoTexto txtCargarCompra;
    private Vista.Estilos.Componentes.CampoTexto txtCodigoProducto;
    private Vista.Estilos.Componentes.CampoTexto txtDiasPlazo;
    private datechooser.beans.DateChooserCombo txtFechaFactura;
    private Vista.Estilos.Componentes.Etiqueta txtIva;
    private Vista.Estilos.Componentes.CampoTexto txtNit;
    private Vista.Estilos.Componentes.CampoTexto txtNombre;
    private Vista.Estilos.Componentes.CampoTexto txtNumero;
    private javax.swing.JTextArea txtObservaciones;
    private Vista.Estilos.Componentes.CampoTexto txtPorcentaje;
    private Vista.Estilos.Componentes.Etiqueta txtRiva;
    private Vista.Estilos.Componentes.Etiqueta txtRtf;
    private Vista.Estilos.Componentes.Etiqueta txtSubTotal;
    private Vista.Estilos.Componentes.CampoTexto txtTelefono;
    private Vista.Estilos.Componentes.Etiqueta txtTotal;
    private Vista.Estilos.Componentes.Etiqueta txtTotalDescuentos;
    private Vista.Estilos.Componentes.Etiqueta txtTotalImpoconsumo;
    private Vista.Estilos.Componentes.Etiqueta txtTotalInformacion;
    private Vista.Estilos.Componentes.Etiqueta txtTotalIva;
    private datechooser.beans.DateChooserCombo txtVencimiento;
    // End of variables declaration//GEN-END:variables
}
