package Vista.Cartera;

import Utilidades.Contactos.SeleccionEmpleado;

import Utilidades.Impuestos;

import Dao.Productos.DaoProducto;
import Dao.Productos.DaoListaPrecio;
import Modelo.Productos.ModeloListaPrecio;

import Consumidor.FacturacionElectronica.ConsumidorFacturacionElectronica;
import Controlador.Alertas.ControladorAlertas;
import Enums.TipoDocumento;
import Utilidades.Contactos.Bodegas;
import Enums.enumTipoIdentificacion;
import Enums.enumTipoPersona;
import Impresiones.ImpresionesNotasCredito.GeneradorReporteNotaCredito;
import Modelo.DocumentosElectronicos.ModeloDescuentos;
import Modelo.DocumentosElectronicos.ModeloDetalleProductos;
import Modelo.DocumentosElectronicos.ModeloDetalleImpuestos;
import Modelo.FacturacionElectronica.Entrada.ModeloFacturacionElectronica;
import Modelo.FacturacionElectronica.Salida.ConsultaFacturaElectronicaDTO;
import Modelo.Inventario.DetalleProducto;
import Modelo.Inventario.MovimientoInventario;
import Modelo.Solicitudes.AccionesPermisos;
import Utilidades.Constantes;
import java.util.Collections;
import Validaciones.Facturacion.squemaFacturacion;
import Validaciones.FacturacionElectronica.squemaFacturacionElectronica;
import clases.Cartera.ndNc;
import clases.Instancias;
import Modelo.Contactos.ModeloContacto;
import Procesos.Inventario.Servicio.ServicioInventario;
import Utilidades.DatosMaestra;
import Utilidades.Utilidades;
import Utilidades.BaseDatos.SQL;
import Vista.Productos.VistaInventarioInicial;
import Dao.Documentos.DaoDocumentos;
import Dao.Documentos.DaoDocumentosElectronicos;
import Modelo.FacturacionElectronica.Salida.ModeloDocumentoElectronico;
import Modelo.Documentos.ModeloFactura;
import clases.Ventas.ndNotasCredito;
import clases.big;
import clases.metodosGenerales;
import Modelo.Productos.ModeloProducto;
import Vista.Solicitudes.VistaSolicitarPermisos;
import java.awt.Dimension;
import java.awt.Event;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.SQLException;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.swing.JComponent;
import javax.swing.KeyStroke;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;

public class VistaNotaCredito extends javax.swing.JInternalFrame {
    private final DaoProducto daoProducto = new DaoProducto();

    private ControladorAlertas alertas = new ControladorAlertas();
    private squemaFacturacion squemaFacturacion = new squemaFacturacion();
    private squemaFacturacionElectronica squemaFacturacionElectronica = new squemaFacturacionElectronica();
    private ConsumidorFacturacionElectronica consumidorFacturacionElectronica = new ConsumidorFacturacionElectronica();

    private DecimalFormat formatoDosDecimales = new DecimalFormat("0.00");
    private BigDecimal porcentajeReteFuente = BigDecimal.ZERO;
    private boolean contieneReteIva = false;

    private String CUFE_FACTURA_ELECTRONICA;

    DefaultTableModel modeloPro;
    DefaultTableModel modelo;
    metodosGenerales metodos = new metodosGenerales();
    Instancias instancias;
    TableRowSorter modeloOrdenado;
    ModeloFactura nodo;
    DecimalFormat df = new DecimalFormat("#.00");
    String simbolo = "";

    //Barra de titulo
    private JComponent Barra = ((javax.swing.plaf.basic.BasicInternalFrameUI) getUI()).getNorthPane();
    private Dimension dimBarra = null;
    private String terminal;

    private static final int[] COLUMNAS_VISIBLES_PRODUCTOS = {2, 3, 4, 5, 10};
    private static final int COLUMNA_CODIGO_PRODUCTO = 17;
    private static final int COLUMNA_PLU = 11;
    private static final int COLUMNA_CODIGO_FACTURADO = 23;

    private void configurarColumnasProductos() {
        javax.swing.table.TableColumnModel columnas = tblProductos.getColumnModel();
        for (int i = 0; i < columnas.getColumnCount(); i++) {
            if (i == 1) {
                continue;
            }
            int indice = i;
            boolean visible = java.util.Arrays.stream(COLUMNAS_VISIBLES_PRODUCTOS).anyMatch(c -> c == indice);
            int minimo = i == 3 ? 80 : 100;
            int preferido = i == 3 ? 90 : 120;
            int maximo = i == 3 ? 110 : 150;
            javax.swing.table.TableColumn columna = columnas.getColumn(i);
            columna.setMinWidth(visible ? minimo : 0);
            columna.setMaxWidth(visible ? maximo : 0);
            columna.setPreferredWidth(visible ? preferido : 0);
        }
        columnas.getColumn(3).setCellRenderer(new Vista.Estilos.EstiloFormulario.RenderizadorCeldas() {
            @Override
            protected void setValue(Object valor) {
                String texto = valor == null ? "" : String.valueOf(valor).trim();
                try {
                    texto = Utilidades.formatearCantidadVista(new BigDecimal(texto.replace(",", ".")));
                } catch (NumberFormatException e) {
                }
                super.setValue(texto);
            }
        });
    }

    private static final String IMPUESTO_IVA = "IVA";
    private static final String IMPUESTO_IMPOCONSUMO = "IMPOCONSUMO";

    private void cargarTiposImpuesto() {
        cmbTipoImpuesto.setModel(new javax.swing.DefaultComboBoxModel<>(new String[]{IMPUESTO_IVA, IMPUESTO_IMPOCONSUMO}));
        cmbTipoImpuesto.setSelectedIndex(0);
        cargarTarifasEfectivo();
        mostrarImpuestosEfectivo(esRegimenConIva());
    }

    private boolean esRegimenConIva() {
        return instancias.getRegimen().isEmpty();
    }

    private void mostrarImpuestosEfectivo(boolean mostrar) {
        for (java.awt.Component componente : new java.awt.Component[]{lbTipoImpuesto, cmbTipoImpuesto, lbIva, cmbPorcentajeIva, lbCodigo2, txtIvaEfectivo}) {
            componente.setVisible(mostrar);
        }
    }

    private void cargarTarifasEfectivo() {
        List<Integer> permitidas = esImpoconsumoEfectivo() ? Constantes.TARIFAS_IMPOCONSUMO_PERMITIDOS : Constantes.TARIFAS_IVAS_PERMITIDOS;
        javax.swing.DefaultComboBoxModel<String> tarifas = new javax.swing.DefaultComboBoxModel<>();
        for (Integer tarifa : permitidas) {
            tarifas.addElement(String.valueOf(tarifa));
        }
        cmbPorcentajeIva.setModel(tarifas);
        int tarifaInicial = esImpoconsumoEfectivo() ? 0 : Collections.max(permitidas);
        cmbPorcentajeIva.setSelectedItem(String.valueOf(tarifaInicial));
        if (cmbPorcentajeIva.getSelectedIndex() < 0 && cmbPorcentajeIva.getItemCount() > 0) {
            cmbPorcentajeIva.setSelectedIndex(0);
        }
    }

    private boolean esImpoconsumoEfectivo() {
        return esRegimenConIva() && IMPUESTO_IMPOCONSUMO.equals(cmbTipoImpuesto.getSelectedItem());
    }

    private int porcentajeEfectivo() {
        if (!esRegimenConIva()) {
            return 0;
        }
        Object seleccion = cmbPorcentajeIva.getSelectedItem();
        return seleccion == null ? 0 : Integer.parseInt(seleccion.toString());
    }

    public VistaNotaCredito() {
        initComponents();
        tblProductos.setModel(SQL.modeloRegistrosVentasPlu(new Object[0][]));
        configurarColumnasProductos();
        Vista.Estilos.TotalEnLetras.aplicar(txtTotal, txtTotalNc, lbTotalPie);
        txtTotal.addPropertyChangeListener("text", e -> lbTotalPie.setText(txtTotal.getText().replace("Total: ", "TOTAL ")));

        Barra = ((javax.swing.plaf.basic.BasicInternalFrameUI) getUI()).getNorthPane();
        dimBarra = Barra.getPreferredSize();
        Barra.setSize(0, 0);
        Barra.setPreferredSize(new Dimension(0, 0));
        setBorder(null);
        repaint();

        instancias = Instancias.getInstancias();

        this.simbolo = instancias.getSimbolo();

        String dsPrefijo = "";
        if (instancias.getIdNC() != null) {
            dsPrefijo = instancias.getIdNC();
        }

        lbNoNC.setText(dsPrefijo + (String) instancias.getSql().getNumConsecutivo("NC")[0]);
        txtVendedor.setText(this.instancias.getUsuario());

        cargarTiposImpuesto();

        txtBodega.setVisible(false);
        pnlFormulario.registerKeyboardAction(accion("guardar"), "guardar", KeyStroke.getKeyStroke(KeyEvent.VK_G, Event.CTRL_MASK), JComponent.WHEN_IN_FOCUSED_WINDOW);
        pnlFormulario.registerKeyboardAction(accion("limpiar"), "limpiar", KeyStroke.getKeyStroke(KeyEvent.VK_L, Event.CTRL_MASK), JComponent.WHEN_IN_FOCUSED_WINDOW);

        if (!instancias.getConfiguraciones().isFacturaElectronica()) {
            rdPos.setVisible(false);
        }

        pnlInvisible.setVisible(false);
        pnlDatosAdicionales.setVisible(false);
        lbFacturaNo.setVisible(false);
        lbNoNC.setVisible(false);
        lbTotalPie.setText(txtTotal.getText().replace("Total: ", "TOTAL "));
        consultarMaestros();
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
                }
            }
        };
        return a;
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPopupMenu1 = new javax.swing.JPopupMenu();
        popBorrar = new javax.swing.JMenuItem();
        buttonGroup1 = new javax.swing.ButtonGroup();
        scrFormulario = new javax.swing.JScrollPane();
        pnlFormulario = new javax.swing.JPanel();
        cmbListas = new Vista.Estilos.Componentes.CampoLista();
        jPanel1 = new javax.swing.JPanel();
        jPanel4 = new javax.swing.JPanel();
        jPanel2 = new javax.swing.JPanel();
        lbCargar = new Vista.Estilos.Componentes.Etiqueta();
        txtFactura = new Vista.Estilos.Componentes.CampoTexto();
        lbFacturaNo = new Vista.Estilos.Componentes.Etiqueta();
        lbNoNC = new Vista.Estilos.Componentes.Etiqueta();
        lbCodigo1 = new Vista.Estilos.Componentes.Etiqueta();
        txtTotalNc = new Vista.Estilos.Componentes.CampoTexto();
        jPanel6 = new Vista.Estilos.Componentes.PanelTarjeta();
        lbCodigo = new Vista.Estilos.Componentes.Etiqueta();
        txtValorEfectivo = new Vista.Estilos.Componentes.CampoTexto();
        lbCreditos = new Vista.Estilos.Componentes.Etiqueta();
        txtValorTotal = new Vista.Estilos.Componentes.CampoTexto();
        lbIva = new Vista.Estilos.Componentes.Etiqueta();
        cmbPorcentajeIva = new Vista.Estilos.Componentes.CampoLista();
        lbCodigo2 = new Vista.Estilos.Componentes.Etiqueta();
        txtIvaEfectivo = new Vista.Estilos.Componentes.CampoTexto();
        lbTipoImpuesto = new Vista.Estilos.Componentes.Etiqueta();
        cmbTipoImpuesto = new Vista.Estilos.Componentes.CampoLista();
        lbAlerta = new javax.swing.JLabel();
        pnlDatosAdicionales = new javax.swing.JPanel();
        lbNit = new Vista.Estilos.Componentes.Etiqueta();
        txtNit = new Vista.Estilos.Componentes.CampoTexto();
        txtNombre = new Vista.Estilos.Componentes.CampoTexto();
        txtVendedor = new Vista.Estilos.Componentes.CampoTexto();
        lbVendedor = new Vista.Estilos.Componentes.Etiqueta();
        lbDireccion1 = new Vista.Estilos.Componentes.Etiqueta();
        cmbVendedor = new Vista.Estilos.Componentes.CampoLista();
        lbVendedor1 = new Vista.Estilos.Componentes.Etiqueta();
        jScrollPane12 = new javax.swing.JScrollPane();
        tblComprobantes = new Vista.Estilos.Componentes.TablaEstilo();
        lbVendedor3 = new Vista.Estilos.Componentes.Etiqueta();
        cmbConcepto = new Vista.Estilos.Componentes.CampoLista();
        rdReembolsarSi = new javax.swing.JRadioButton();
        rdReembolsarNo = new javax.swing.JRadioButton();
        jLabel3 = new Vista.Estilos.Componentes.Etiqueta();
        rdPos = new javax.swing.JRadioButton();
        lbObservaciones = new Vista.Estilos.Componentes.Etiqueta();
        sepCliente = new javax.swing.JSeparator();
        sepColumnas = new javax.swing.JSeparator();
        jScrollPane1 = new javax.swing.JScrollPane();
        txtObservaciones = new javax.swing.JTextArea();
        jPanel5 = new javax.swing.JPanel();
        txtTotal = new Vista.Estilos.Componentes.Etiqueta();
        lbSubtotal1 = new Vista.Estilos.Componentes.Etiqueta();
        txtSubTotal = new Vista.Estilos.Componentes.Etiqueta();
        txtIva3 = new Vista.Estilos.Componentes.Etiqueta();
        txtTotalIva = new Vista.Estilos.Componentes.Etiqueta();
        lbTotalDescuento = new Vista.Estilos.Componentes.Etiqueta();
        txtTotalDescuentos = new Vista.Estilos.Componentes.Etiqueta();
        lbImpoconsumo = new Vista.Estilos.Componentes.Etiqueta();
        txtTotalImpoconsumo = new Vista.Estilos.Componentes.Etiqueta();
        txtRtf = new Vista.Estilos.Componentes.Etiqueta();
        txtRiva = new Vista.Estilos.Componentes.Etiqueta();
        lbReteIva = new Vista.Estilos.Componentes.Etiqueta();
        lbRtf = new Vista.Estilos.Componentes.Etiqueta();
        scrProductos = new javax.swing.JScrollPane();
        tblProductos = new Vista.Estilos.Componentes.TablaEstilo();
        jPanel7 = new Vista.Estilos.Componentes.PanelTarjeta();
        btnGuardar = new Vista.Estilos.Componentes.BotonAccion();
        btnLimpiar = new Vista.Estilos.Componentes.BotonAccion();
        btnInformacionAdicional = new Vista.Estilos.Componentes.BotonAccion();
        pnlCantidades = new javax.swing.JPanel();
        lbTotalDescuento1 = new Vista.Estilos.Componentes.Etiqueta();
        txtCantUnidades = new Vista.Estilos.Componentes.Etiqueta();
        lbTotalDescuento2 = new Vista.Estilos.Componentes.Etiqueta();
        txtCantProductos = new Vista.Estilos.Componentes.Etiqueta();
        sepTotalPie = new javax.swing.JSeparator();
        lbTotalPie = new Vista.Estilos.Componentes.Etiqueta();
        pnlInvisible = new javax.swing.JPanel();
        txtBodega = new Vista.Estilos.Componentes.CampoTexto();
        txtIdSistema = new Vista.Estilos.Componentes.CampoTexto();
        txtBodega2 = new Vista.Estilos.Componentes.CampoTexto();
        txtRtfPorc = new Vista.Estilos.Componentes.CampoTexto();

        popBorrar.setFont(new java.awt.Font("Arial", 1, 14)); // NOI18N
        popBorrar.setIcon(new javax.swing.ImageIcon(getClass().getResource("/imagenes/comun/eliminar-cancelar-icono-4935-16.png"))); // NOI18N
        popBorrar.setText("Borrar");
        popBorrar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                popBorrarActionPerformed(evt);
            }
        });
        jPopupMenu1.add(popBorrar);

        setTitle("Factura");

        pnlFormulario.setBackground(new java.awt.Color(251, 252, 253));

        cmbListas.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "L1", "L2", "L3", "L4" }));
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

        jPanel1.setBackground(new java.awt.Color(251, 252, 253));
        jPanel1.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                jPanel1MouseEntered(evt);
            }
        });
        jPanel1.addMouseMotionListener(new java.awt.event.MouseMotionAdapter() {
            public void mouseMoved(java.awt.event.MouseEvent evt) {
                jPanel1MouseMoved(evt);
            }
        });
        jPanel1.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusGained(java.awt.event.FocusEvent evt) {
                jPanel1FocusGained(evt);
            }
        });
        jPanel1.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jPanel4.setBackground(new java.awt.Color(251, 252, 253));

        jPanel2.setBackground(new java.awt.Color(251, 252, 253));

        lbCargar.setBackground(new java.awt.Color(204, 204, 204));
        lbCargar.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));
        lbCargar.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lbCargar.setText("NÚMERO DE FACTURA *");
        lbCargar.setFont(new java.awt.Font("Arial", 1, 14)); // NOI18N
        lbCargar.setOpaque(true);

        txtFactura.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        txtFactura.setFont(new java.awt.Font("Arial", 1, 14)); // NOI18N
        txtFactura.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtFacturaKeyReleased(evt);
            }
        });

        lbFacturaNo.setBackground(new java.awt.Color(204, 204, 204));
        lbFacturaNo.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));
        lbFacturaNo.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lbFacturaNo.setText("Nota credito");
        lbFacturaNo.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        lbFacturaNo.setOpaque(true);

        lbNoNC.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));
        lbNoNC.setForeground(new java.awt.Color(255, 0, 0));
        lbNoNC.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lbNoNC.setText("3");
        lbNoNC.setFont(new java.awt.Font("Arial", 1, 18)); // NOI18N

        lbCodigo1.setBackground(new java.awt.Color(204, 204, 204));
        lbCodigo1.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));
        lbCodigo1.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lbCodigo1.setText("VALOR NOTA CRÉDITO RESTANTE");
        lbCodigo1.setFont(new java.awt.Font("Arial", 1, 12)); // NOI18N
        lbCodigo1.setOpaque(true);

        txtTotalNc.setEditable(false);
        txtTotalNc.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        txtTotalNc.setText("0");
        txtTotalNc.setFont(new java.awt.Font("Arial", 1, 14)); // NOI18N
        txtTotalNc.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtTotalNcKeyReleased(evt);
            }
            public void keyTyped(java.awt.event.KeyEvent evt) {
                txtTotalNcKeyTyped(evt);
            }
        });

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(lbCargar, javax.swing.GroupLayout.DEFAULT_SIZE, 183, Short.MAX_VALUE)
                    .addComponent(txtFactura, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(lbCodigo1, javax.swing.GroupLayout.DEFAULT_SIZE, 211, Short.MAX_VALUE)
                    .addComponent(txtTotalNc, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(lbFacturaNo, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(lbNoNC, javax.swing.GroupLayout.PREFERRED_SIZE, 133, javax.swing.GroupLayout.PREFERRED_SIZE)))
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(lbFacturaNo, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(lbCargar, javax.swing.GroupLayout.PREFERRED_SIZE, 29, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lbCodigo1, javax.swing.GroupLayout.PREFERRED_SIZE, 29, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(0, 0, 0)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(txtFactura, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(txtTotalNc, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lbNoNC, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE)))
        );

        jPanel6.setTitulo("Nota crédito por valor");

        lbCodigo.setBackground(new java.awt.Color(204, 204, 204));
        lbCodigo.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));
        lbCodigo.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lbCodigo.setText("EFECTIVO");
        lbCodigo.setFont(new java.awt.Font("Arial", 1, 12)); // NOI18N
        lbCodigo.setOpaque(true);

        txtValorEfectivo.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        txtValorEfectivo.setText("0");
        txtValorEfectivo.setFont(new java.awt.Font("Arial", 1, 14)); // NOI18N
        txtValorEfectivo.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtValorEfectivoKeyReleased(evt);
            }
            public void keyTyped(java.awt.event.KeyEvent evt) {
                txtValorEfectivoKeyTyped(evt);
            }
        });

        lbCreditos.setBackground(new java.awt.Color(204, 204, 204));
        lbCreditos.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));
        lbCreditos.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lbCreditos.setText("TOTAL");
        lbCreditos.setFont(new java.awt.Font("Arial", 1, 12)); // NOI18N
        lbCreditos.setOpaque(true);

        txtValorTotal.setEditable(false);
        txtValorTotal.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        txtValorTotal.setText("0");
        txtValorTotal.setFont(new java.awt.Font("Arial", 1, 14)); // NOI18N

        lbIva.setBackground(new java.awt.Color(204, 204, 204));
        lbIva.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));
        lbIva.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lbIva.setText("%");
        lbIva.setFont(new java.awt.Font("Arial", 1, 12)); // NOI18N
        lbIva.setOpaque(true);

        cmbPorcentajeIva.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "0", "5", "16", "19" }));
        cmbPorcentajeIva.addItemListener(new java.awt.event.ItemListener() {
            public void itemStateChanged(java.awt.event.ItemEvent evt) {
                cmbPorcentajeIvaItemStateChanged(evt);
            }
        });

        lbCodigo2.setBackground(new java.awt.Color(204, 204, 204));
        lbCodigo2.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));
        lbCodigo2.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lbCodigo2.setText("VALOR IMPUESTO");
        lbCodigo2.setFont(new java.awt.Font("Arial", 1, 12)); // NOI18N
        lbCodigo2.setOpaque(true);

        txtIvaEfectivo.setEditable(false);
        txtIvaEfectivo.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        txtIvaEfectivo.setText("0");
        txtIvaEfectivo.setDisabledTextColor(new java.awt.Color(0, 0, 0));
        txtIvaEfectivo.setEnabled(false);
        txtIvaEfectivo.setFont(new java.awt.Font("Arial", 1, 14)); // NOI18N

        lbTipoImpuesto.setBackground(new java.awt.Color(204, 204, 204));
        lbTipoImpuesto.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));
        lbTipoImpuesto.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lbTipoImpuesto.setText("IMPUESTO");
        lbTipoImpuesto.setFont(new java.awt.Font("Arial", 1, 12)); // NOI18N
        lbTipoImpuesto.setOpaque(true);

        cmbTipoImpuesto.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "IVA", "IMPOCONSUMO" }));
        cmbTipoImpuesto.addItemListener(new java.awt.event.ItemListener() {
            public void itemStateChanged(java.awt.event.ItemEvent evt) {
                cmbTipoImpuestoItemStateChanged(evt);
            }
        });

        lbAlerta.setFont(new java.awt.Font("Arial", 1, 16)); // NOI18N
        lbAlerta.setForeground(new java.awt.Color(192, 57, 43));
        lbAlerta.setText(" ");

        javax.swing.GroupLayout jPanel6Layout = new javax.swing.GroupLayout(jPanel6);
        jPanel6.setLayout(jPanel6Layout);
        jPanel6Layout.setHorizontalGroup(
            jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel6Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(lbTipoImpuesto, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(cmbTipoImpuesto, javax.swing.GroupLayout.PREFERRED_SIZE, 130, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(lbIva, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(cmbPorcentajeIva, javax.swing.GroupLayout.PREFERRED_SIZE, 65, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(lbCodigo, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(txtValorEfectivo, javax.swing.GroupLayout.PREFERRED_SIZE, 124, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(lbCodigo2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(txtIvaEfectivo, javax.swing.GroupLayout.PREFERRED_SIZE, 137, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(lbCreditos, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(txtValorTotal, javax.swing.GroupLayout.PREFERRED_SIZE, 129, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addComponent(lbAlerta, javax.swing.GroupLayout.DEFAULT_SIZE, 420, Short.MAX_VALUE)
                .addContainerGap())
        );
        jPanel6Layout.setVerticalGroup(
            jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel6Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel6Layout.createSequentialGroup()
                        .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(lbTipoImpuesto, javax.swing.GroupLayout.PREFERRED_SIZE, 23, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(lbIva, javax.swing.GroupLayout.PREFERRED_SIZE, 23, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(lbCodigo, javax.swing.GroupLayout.PREFERRED_SIZE, 23, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(lbCodigo2, javax.swing.GroupLayout.PREFERRED_SIZE, 23, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(lbCreditos, javax.swing.GroupLayout.PREFERRED_SIZE, 23, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(cmbTipoImpuesto, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(cmbPorcentajeIva, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(txtValorEfectivo, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(txtIvaEfectivo, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(txtValorTotal, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(0, 0, Short.MAX_VALUE))
                    .addComponent(lbAlerta, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap())
        );

        pnlDatosAdicionales.setBackground(new java.awt.Color(255, 255, 255));

        lbNit.setText("CC/Nit:");
        lbNit.setFont(new java.awt.Font("Arial", 0, 16)); // NOI18N

        txtNit.setEditable(false);
        txtNit.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        txtNit.setName("CC/NIT"); // NOI18N
        txtNit.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtNitKeyReleased(evt);
            }
        });

        txtNombre.setEditable(false);
        txtNombre.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        txtNombre.setName("Nombre"); // NOI18N
        txtNombre.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtNombreActionPerformed(evt);
            }
        });

        txtVendedor.setEditable(false);
        txtVendedor.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        txtVendedor.setName("Vendedor"); // NOI18N

        lbVendedor.setText("Vendedor:");
        lbVendedor.setFont(new java.awt.Font("Arial", 0, 16)); // NOI18N

        lbDireccion1.setText("Nombre:");
        lbDireccion1.setFont(new java.awt.Font("Arial", 0, 16)); // NOI18N

        cmbVendedor.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                cmbVendedorMouseClicked(evt);
            }
        });

        lbVendedor1.setText("Vendedor NC:");
        lbVendedor1.setFont(new java.awt.Font("Arial", 0, 16)); // NOI18N

        tblComprobantes.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, "NOTA CRÉDITO ELECTRÓNICA",  new Boolean(true)},
                {null, "NOTA CRÉDITO ADMINISTRATIVA", null}
            },
            new String [] {
                "Id", "Comprobante", ""
            }
        ) {
            Class[] types = new Class [] {
                java.lang.Object.class, java.lang.Object.class, java.lang.Boolean.class
            };
            boolean[] canEdit = new boolean [] {
                false, false, true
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
        });
        jScrollPane12.setViewportView(tblComprobantes);
        if (tblComprobantes.getColumnModel().getColumnCount() > 0) {
            tblComprobantes.getColumnModel().getColumn(0).setMinWidth(0);
            tblComprobantes.getColumnModel().getColumn(0).setPreferredWidth(0);
            tblComprobantes.getColumnModel().getColumn(0).setMaxWidth(0);
            tblComprobantes.getColumnModel().getColumn(2).setMinWidth(20);
            tblComprobantes.getColumnModel().getColumn(2).setPreferredWidth(20);
            tblComprobantes.getColumnModel().getColumn(2).setMaxWidth(20);
        }

        lbVendedor3.setText("Concepto:");
        lbVendedor3.setFont(new java.awt.Font("Arial", 0, 16)); // NOI18N

        cmbConcepto.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "SELECCIONAR CONCEPTO...", "DEVOLUCION_BIENES", "ANULACION_FACTURA", "REBAJA_APLICADA", "AJUSTE_PRECIO", "OTROS" }));
        cmbConcepto.setFont(new java.awt.Font("Arial", 0, 12)); // NOI18N

        rdReembolsarSi.setBackground(new java.awt.Color(255, 255, 255));
        buttonGroup1.add(rdReembolsarSi);
        rdReembolsarSi.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        rdReembolsarSi.setText("SI");

        rdReembolsarNo.setBackground(new java.awt.Color(255, 255, 255));
        buttonGroup1.add(rdReembolsarNo);
        rdReembolsarNo.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        rdReembolsarNo.setSelected(true);
        rdReembolsarNo.setText("NO");

        jLabel3.setText("¿Reembolso Dinero?");
        jLabel3.setFont(new java.awt.Font("Arial", 0, 16)); // NOI18N

        rdPos.setText("NOTA CRÉDITO POS");

        lbObservaciones.setText("Observaciones");
        lbObservaciones.setFont(new java.awt.Font("Arial", 0, 16)); // NOI18N

        sepCliente.setForeground(new java.awt.Color(221, 226, 232));

        sepColumnas.setForeground(new java.awt.Color(221, 226, 232));
        sepColumnas.setOrientation(javax.swing.SwingConstants.VERTICAL);

        txtObservaciones.setColumns(20);
        txtObservaciones.setFont(new java.awt.Font("Arial", 0, 18)); // NOI18N
        txtObservaciones.setLineWrap(true);
        txtObservaciones.setRows(2);
        txtObservaciones.setDisabledTextColor(new java.awt.Color(0, 0, 0));
        txtObservaciones.setEnabled(false);
        jScrollPane1.setViewportView(txtObservaciones);

        jPanel5.setBackground(new java.awt.Color(255, 255, 255));

        txtTotal.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        txtTotal.setText("Total: 0");
        txtTotal.setFont(new java.awt.Font("Arial", 1, 30)); // NOI18N

        lbSubtotal1.setText("Subtotal:");
        lbSubtotal1.setFont(new java.awt.Font("Arial", 0, 16)); // NOI18N

        txtSubTotal.setText("0");
        txtSubTotal.setFont(new java.awt.Font("Arial", 0, 16)); // NOI18N

        txtIva3.setText("IVA:");
        txtIva3.setFont(new java.awt.Font("Arial", 0, 16)); // NOI18N

        txtTotalIva.setText("0");
        txtTotalIva.setFont(new java.awt.Font("Arial", 0, 16)); // NOI18N

        lbTotalDescuento.setText("Descuentos:");
        lbTotalDescuento.setFont(new java.awt.Font("Arial", 0, 16)); // NOI18N
        lbTotalDescuento.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                lbTotalDescuentoMouseClicked(evt);
            }
        });

        txtTotalDescuentos.setText("0");
        txtTotalDescuentos.setFont(new java.awt.Font("Arial", 0, 16)); // NOI18N

        lbImpoconsumo.setText("Impoconsumo:");
        lbImpoconsumo.setFont(new java.awt.Font("Arial", 0, 16)); // NOI18N

        txtTotalImpoconsumo.setText("0");
        txtTotalImpoconsumo.setFont(new java.awt.Font("Arial", 0, 16)); // NOI18N

        txtRtf.setText("0");
        txtRtf.setFont(new java.awt.Font("Arial", 0, 16)); // NOI18N

        txtRiva.setText("0");
        txtRiva.setFont(new java.awt.Font("Arial", 0, 16)); // NOI18N

        lbReteIva.setText("Rete Iva:");
        lbReteIva.setFont(new java.awt.Font("Arial", 0, 16)); // NOI18N

        lbRtf.setText("RtF:");
        lbRtf.setFont(new java.awt.Font("Arial", 0, 16)); // NOI18N

        javax.swing.GroupLayout jPanel5Layout = new javax.swing.GroupLayout(jPanel5);
        jPanel5.setLayout(jPanel5Layout);
        jPanel5Layout.setHorizontalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel5Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(txtTotal, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(jPanel5Layout.createSequentialGroup()
                        .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(lbSubtotal1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(txtIva3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(lbImpoconsumo, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(lbTotalDescuento, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(lbReteIva, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(lbRtf, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(txtSubTotal, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(txtTotalIva, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(txtTotalImpoconsumo, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(txtTotalDescuentos, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(txtRiva, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(txtRtf, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))))
                .addContainerGap())
        );
        jPanel5Layout.setVerticalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel5Layout.createSequentialGroup()
                .addComponent(txtTotal, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(3, 3, 3)
                .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lbSubtotal1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtSubTotal, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(3, 3, 3)
                .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txtIva3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtTotalIva, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(3, 3, 3)
                .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lbImpoconsumo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtTotalImpoconsumo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(3, 3, 3)
                .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lbTotalDescuento, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtTotalDescuentos, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(3, 3, 3)
                .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lbReteIva, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtRiva, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(3, 3, 3)
                .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lbRtf, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtRtf, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(5, 5, 5))
        );

        javax.swing.GroupLayout pnlDatosAdicionalesLayout = new javax.swing.GroupLayout(pnlDatosAdicionales);
        pnlDatosAdicionales.setLayout(pnlDatosAdicionalesLayout);
        pnlDatosAdicionalesLayout.setHorizontalGroup(
            pnlDatosAdicionalesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlDatosAdicionalesLayout.createSequentialGroup()
                .addGap(15, 15, 15)
                .addGroup(pnlDatosAdicionalesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(pnlDatosAdicionalesLayout.createSequentialGroup()
                        .addGroup(pnlDatosAdicionalesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(lbDireccion1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(lbNit, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(lbVendedor, javax.swing.GroupLayout.DEFAULT_SIZE, 90, Short.MAX_VALUE))
                        .addGap(9, 9, 9)
                        .addGroup(pnlDatosAdicionalesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(txtNit, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(txtNombre, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(txtVendedor, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
                    .addComponent(sepCliente)
                    .addComponent(jScrollPane12, javax.swing.GroupLayout.PREFERRED_SIZE, 0, Short.MAX_VALUE)
                    .addComponent(lbObservaciones, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 351, Short.MAX_VALUE))
                .addGap(18, 18, 18)
                .addComponent(sepColumnas, javax.swing.GroupLayout.PREFERRED_SIZE, 2, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(15, 15, 15)
                .addGroup(pnlDatosAdicionalesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(pnlDatosAdicionalesLayout.createSequentialGroup()
                        .addGroup(pnlDatosAdicionalesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(lbVendedor1, javax.swing.GroupLayout.PREFERRED_SIZE, 110, Short.MAX_VALUE)
                            .addComponent(lbVendedor3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(pnlDatosAdicionalesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(cmbVendedor, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(cmbConcepto, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
                    .addGroup(pnlDatosAdicionalesLayout.createSequentialGroup()
                        .addComponent(jLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(rdReembolsarSi, javax.swing.GroupLayout.PREFERRED_SIZE, 45, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(rdReembolsarNo))
                    .addComponent(rdPos)
                    .addComponent(jPanel5, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(15, 15, 15))
        );
        pnlDatosAdicionalesLayout.setVerticalGroup(
            pnlDatosAdicionalesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlDatosAdicionalesLayout.createSequentialGroup()
                .addGap(10, 10, 10)
                .addGroup(pnlDatosAdicionalesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(sepColumnas)
                    .addGroup(pnlDatosAdicionalesLayout.createSequentialGroup()
                        .addGroup(pnlDatosAdicionalesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(lbNit, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(txtNit, javax.swing.GroupLayout.DEFAULT_SIZE, 31, Short.MAX_VALUE))
                        .addGap(3, 3, 3)
                        .addGroup(pnlDatosAdicionalesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(lbDireccion1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(txtNombre, javax.swing.GroupLayout.DEFAULT_SIZE, 30, Short.MAX_VALUE))
                        .addGap(3, 3, 3)
                        .addGroup(pnlDatosAdicionalesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(txtVendedor, javax.swing.GroupLayout.DEFAULT_SIZE, 30, Short.MAX_VALUE)
                            .addComponent(lbVendedor, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                        .addGap(5, 5, 5)
                        .addComponent(sepCliente, javax.swing.GroupLayout.PREFERRED_SIZE, 2, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(10, 10, 10)
                        .addComponent(jScrollPane12, javax.swing.GroupLayout.PREFERRED_SIZE, 94, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(lbObservaciones, javax.swing.GroupLayout.PREFERRED_SIZE, 25, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(3, 3, 3)
                        .addComponent(jScrollPane1))
                    .addGroup(pnlDatosAdicionalesLayout.createSequentialGroup()
                        .addGroup(pnlDatosAdicionalesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(lbVendedor1, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(cmbVendedor, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(3, 3, 3)
                        .addGroup(pnlDatosAdicionalesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(lbVendedor3, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(cmbConcepto, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(10, 10, 10)
                        .addGroup(pnlDatosAdicionalesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(rdReembolsarSi, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(rdReembolsarNo, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(5, 5, 5)
                        .addComponent(rdPos, javax.swing.GroupLayout.PREFERRED_SIZE, 22, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(jPanel5, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(0, 10, Short.MAX_VALUE)))
                .addGap(10, 10, 10))
        );

        tblProductos.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Codigo", "Descripción", "Valor/Unit", "Cantidad", "Subtotal", "Descuento", "%", "Iva", "Total", "Plu", "Cant", "CantInicial", "DescInicial", "Imei", "idProd"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, true, false, false, false, false, false, true, false, false, false, true, true
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tblProductos.setComponentPopupMenu(jPopupMenu1);
        tblProductos.setFont(new java.awt.Font("Arial", 0, 18)); // NOI18N
        tblProductos.setRowHeight(24);
        tblProductos.setSelectionMode(javax.swing.ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
        tblProductos.getTableHeader().setReorderingAllowed(false);
        tblProductos.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tblProductosMouseClicked(evt);
            }
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                tblProductosMouseEntered(evt);
            }
            public void mouseReleased(java.awt.event.MouseEvent evt) {
                tblProductosMouseReleased(evt);
            }
        });
        tblProductos.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                tblProductosKeyReleased(evt);
            }
        });
        scrProductos.setViewportView(tblProductos);
        if (tblProductos.getColumnModel().getColumnCount() > 0) {
            tblProductos.getColumnModel().getColumn(0).setMinWidth(100);
            tblProductos.getColumnModel().getColumn(0).setPreferredWidth(100);
            tblProductos.getColumnModel().getColumn(0).setMaxWidth(100);
            tblProductos.getColumnModel().getColumn(3).setMinWidth(80);
            tblProductos.getColumnModel().getColumn(3).setPreferredWidth(80);
            tblProductos.getColumnModel().getColumn(3).setMaxWidth(80);
            tblProductos.getColumnModel().getColumn(9).setMinWidth(0);
            tblProductos.getColumnModel().getColumn(9).setPreferredWidth(0);
            tblProductos.getColumnModel().getColumn(9).setMaxWidth(0);
            tblProductos.getColumnModel().getColumn(10).setMinWidth(0);
            tblProductos.getColumnModel().getColumn(10).setPreferredWidth(0);
            tblProductos.getColumnModel().getColumn(10).setMaxWidth(0);
            tblProductos.getColumnModel().getColumn(11).setMinWidth(0);
            tblProductos.getColumnModel().getColumn(11).setPreferredWidth(0);
            tblProductos.getColumnModel().getColumn(11).setMaxWidth(0);
            tblProductos.getColumnModel().getColumn(12).setMinWidth(0);
            tblProductos.getColumnModel().getColumn(12).setPreferredWidth(0);
            tblProductos.getColumnModel().getColumn(12).setMaxWidth(0);
        }

        btnGuardar.setText("GUARDAR");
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

        btnInformacionAdicional.setText("INFORMACIÓN ADICIONAL");
        btnInformacionAdicional.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnInformacionAdicionalActionPerformed(evt);
            }
        });

        pnlCantidades.setOpaque(false);

        lbTotalDescuento1.setText("Unidades:");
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

        lbTotalDescuento2.setText("Productos:");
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

        javax.swing.GroupLayout pnlCantidadesLayout = new javax.swing.GroupLayout(pnlCantidades);
        pnlCantidades.setLayout(pnlCantidadesLayout);
        pnlCantidadesLayout.setHorizontalGroup(
            pnlCantidadesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlCantidadesLayout.createSequentialGroup()
                .addGroup(pnlCantidadesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(lbTotalDescuento2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(lbTotalDescuento1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGroup(pnlCantidadesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(txtCantUnidades, javax.swing.GroupLayout.DEFAULT_SIZE, 47, Short.MAX_VALUE)
                    .addComponent(txtCantProductos, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(0, 0, 0))
        );
        pnlCantidadesLayout.setVerticalGroup(
            pnlCantidadesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlCantidadesLayout.createSequentialGroup()
                .addGroup(pnlCantidadesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lbTotalDescuento1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtCantUnidades, javax.swing.GroupLayout.PREFERRED_SIZE, 19, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(3, 3, 3)
                .addGroup(pnlCantidadesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lbTotalDescuento2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtCantProductos, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
        );

        sepTotalPie.setForeground(new java.awt.Color(221, 226, 232));
        sepTotalPie.setOrientation(javax.swing.SwingConstants.VERTICAL);

        lbTotalPie.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        lbTotalPie.setText("TOTAL $ 0");
        lbTotalPie.setFont(new java.awt.Font("Arial", 1, 22)); // NOI18N

        javax.swing.GroupLayout jPanel7Layout = new javax.swing.GroupLayout(jPanel7);
        jPanel7.setLayout(jPanel7Layout);
        jPanel7Layout.setHorizontalGroup(
            jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel7Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(btnGuardar, javax.swing.GroupLayout.PREFERRED_SIZE, 140, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(btnLimpiar, javax.swing.GroupLayout.PREFERRED_SIZE, 140, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(btnInformacionAdicional, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 289, Short.MAX_VALUE)
                .addComponent(pnlCantidades, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(sepTotalPie, javax.swing.GroupLayout.PREFERRED_SIZE, 12, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, 0)
                .addComponent(lbTotalPie, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
        );
        jPanel7Layout.setVerticalGroup(
            jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel7Layout.createSequentialGroup()
                .addGap(5, 5, 5)
                .addGroup(jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel7Layout.createSequentialGroup()
                        .addGap(3, 3, 3)
                        .addComponent(lbTotalPie, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addComponent(sepTotalPie)
                    .addComponent(pnlCantidades, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(jPanel7Layout.createSequentialGroup()
                        .addGroup(jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(btnGuardar, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(btnLimpiar, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(btnInformacionAdicional, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(0, 0, Short.MAX_VALUE)))
                .addContainerGap())
        );

        pnlInvisible.setBackground(new java.awt.Color(251, 252, 253));

        txtBodega.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        txtBodega.setFont(new java.awt.Font("Arial", 1, 14)); // NOI18N
        txtBodega.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtBodegaKeyReleased(evt);
            }
        });

        txtIdSistema.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        txtIdSistema.setFont(new java.awt.Font("Arial", 1, 14)); // NOI18N
        txtIdSistema.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtIdSistemaKeyReleased(evt);
            }
        });

        txtBodega2.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        txtBodega2.setFont(new java.awt.Font("Arial", 1, 14)); // NOI18N
        txtBodega2.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtBodega2KeyReleased(evt);
            }
        });

        javax.swing.GroupLayout pnlInvisibleLayout = new javax.swing.GroupLayout(pnlInvisible);
        pnlInvisible.setLayout(pnlInvisibleLayout);
        pnlInvisibleLayout.setHorizontalGroup(
            pnlInvisibleLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlInvisibleLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(txtBodega, javax.swing.GroupLayout.PREFERRED_SIZE, 120, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(txtIdSistema, javax.swing.GroupLayout.PREFERRED_SIZE, 157, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(txtBodega2, javax.swing.GroupLayout.PREFERRED_SIZE, 153, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(txtRtfPorc, javax.swing.GroupLayout.PREFERRED_SIZE, 48, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        pnlInvisibleLayout.setVerticalGroup(
            pnlInvisibleLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlInvisibleLayout.createSequentialGroup()
                .addGap(5, 5, 5)
                .addGroup(pnlInvisibleLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txtBodega, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtIdSistema, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtBodega2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtRtfPorc, javax.swing.GroupLayout.PREFERRED_SIZE, 0, Short.MAX_VALUE))
                .addGap(5, 5, 5))
        );

        javax.swing.GroupLayout jPanel4Layout = new javax.swing.GroupLayout(jPanel4);
        jPanel4.setLayout(jPanel4Layout);
        jPanel4Layout.setHorizontalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(scrProductos)
                    .addComponent(jPanel7, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jPanel6, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(pnlInvisible, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(jPanel4Layout.createSequentialGroup()
                        .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(pnlDatosAdicionales, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(0, 0, Short.MAX_VALUE)))
                .addContainerGap())
        );
        jPanel4Layout.setVerticalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addGap(5, 5, 5)
                .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(16, 16, 16)
                .addComponent(pnlDatosAdicionales, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(scrProductos, javax.swing.GroupLayout.DEFAULT_SIZE, 239, Short.MAX_VALUE)
                .addGap(5, 5, 5)
                .addComponent(jPanel6, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(5, 5, 5)
                .addComponent(jPanel7, javax.swing.GroupLayout.PREFERRED_SIZE, 57, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(pnlInvisible, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
        );

        javax.swing.GroupLayout pnlFormularioLayout = new javax.swing.GroupLayout(pnlFormulario);
        pnlFormulario.setLayout(pnlFormularioLayout);
        pnlFormularioLayout.setHorizontalGroup(
            pnlFormularioLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlFormularioLayout.createSequentialGroup()
                .addGap(0, 0, 0)
                .addComponent(jPanel4, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(0, 0, 0)
                .addGroup(pnlFormularioLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(cmbListas, javax.swing.GroupLayout.PREFERRED_SIZE, 0, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
        );
        pnlFormularioLayout.setVerticalGroup(
            pnlFormularioLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlFormularioLayout.createSequentialGroup()
                .addGroup(pnlFormularioLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(pnlFormularioLayout.createSequentialGroup()
                        .addGap(273, 273, 273)
                        .addComponent(cmbListas, javax.swing.GroupLayout.PREFERRED_SIZE, 1, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(pnlFormularioLayout.createSequentialGroup()
                        .addGap(112, 112, 112)
                        .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(jPanel4, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(0, 0, 0))
        );

        scrFormulario.setViewportView(pnlFormulario);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(scrFormulario)
                .addGap(0, 0, 0))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                .addComponent(scrFormulario)
                .addGap(0, 0, 0))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void txtFacturaKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtFacturaKeyReleased
        if (evt.getKeyCode() == KeyEvent.VK_ENTER) {
            cargarFactura("FACT-" + txtFactura.getText());
        } else {
            btnLimpiarActionPerformed(null);
        }
    }//GEN-LAST:event_txtFacturaKeyReleased

    private void jPanel1FocusGained(java.awt.event.FocusEvent evt) {//GEN-FIRST:event_jPanel1FocusGained

    }//GEN-LAST:event_jPanel1FocusGained

    private void jPanel1MouseMoved(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jPanel1MouseMoved

    }//GEN-LAST:event_jPanel1MouseMoved

    private void jPanel1MouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jPanel1MouseEntered

    }//GEN-LAST:event_jPanel1MouseEntered

    private void cmbListasActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbListasActionPerformed

    }//GEN-LAST:event_cmbListasActionPerformed

    private void cmbListasItemStateChanged(java.awt.event.ItemEvent evt) {//GEN-FIRST:event_cmbListasItemStateChanged

    }//GEN-LAST:event_cmbListasItemStateChanged

    private void tblProductosKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_tblProductosKeyReleased
        BigDecimal iva, totalIva = BigDecimal.ZERO, impoconsumo, totalImpoconsumo = BigDecimal.ZERO, subtotalGeneral, valor, cantidad, descuento, subtotal,
                total = BigDecimal.ZERO, cantidadInicial, porcentaje2, porcentaje;

        int fila = tblProductos.getSelectedRow(), i = 3, j = 1;

        if (evt.getKeyCode() == KeyEvent.VK_ENTER) {

            try {
                int res = big.getBigDecimal(big.getMoneda((String) tblProductos.getValueAt(fila, i))).compareTo(big.getBigDecimal("1"));

                if (res == -1 || String.valueOf(tblProductos.getValueAt(fila, i)).equals("")) {
                    tblProductos.setValueAt(j, tblProductos.getSelectedRow(), i);
                }

            } catch (NumberFormatException e) {
                tblProductos.setValueAt(j, tblProductos.getSelectedRow(), i);
            }

            if (evt.getKeyCode() == KeyEvent.VK_ENTER) {
                if (tblProductos.getSelectedColumn() == 3) {
                    Double num = 0.0, num1 = 0.0;

                    try {
                        num = Double.parseDouble(tblProductos.getValueAt(tblProductos.getSelectedRow(), 3).toString());
                    } catch (Exception e) {
                    }

                    try {
                        num1 = Double.parseDouble(tblProductos.getValueAt(tblProductos.getSelectedRow(), 13).toString());
                    } catch (Exception e) {
                    }

                    if (num > num1) {
                        tblProductos.setValueAt("1", tblProductos.getSelectedRow(), 3);
                        tblProductosKeyReleased(evt);
                        ControladorAlertas.alertFail("Cantidad mayor a la de la venta");
                        return;
                    }
                }
            }

//            tblProductos.setValueAt(big.setMoneda(big.getMoneda(String.valueOf(tblProductos.getValueAt(fila, 5)))), fila, 5);
//
//            valor = big.getMoneda(String.valueOf(tblProductos.getValueAt(fila, 2)));
//            cantidad = big.getMoneda(String.valueOf(tblProductos.getValueAt(fila, 3)).replace(".", ","));
//            descuento = big.getMoneda(String.valueOf(tblProductos.getValueAt(fila, 5)));
//            iva = big.getBigDecimal(String.valueOf(tblProductos.getValueAt(fila, 6)));
//            subtotal = (valor.multiply(cantidad)).subtract(descuento);
//            iva = (big.getBigDecimal(subtotal).multiply(iva)).divide(new BigDecimal("100"));
//            total = subtotal.add(iva);
//
//            tblProductos.setValueAt(big.setNumero(cantidad), fila, 3);
//            tblProductos.setValueAt(big.setMoneda(subtotal), fila, 4);
//            tblProductos.setValueAt(big.setMonedaExacta(iva), fila, 7);
//            tblProductos.setValueAt(big.setMoneda(total), fila, 8);
            tblProductos.setValueAt(big.setMoneda(big.getMoneda(String.valueOf(tblProductos.getValueAt(fila, 5)))), fila, 5);

            valor = big.getMoneda(tblProductos.getValueAt(fila, 2).toString());
            cantidad = big.getMoneda(String.valueOf(tblProductos.getValueAt(fila, 3)).replace(".", ","));
            cantidadInicial = big.getMoneda(String.valueOf(tblProductos.getValueAt(fila, 13)).replace(".", ","));
            descuento = big.getMoneda(String.valueOf(tblProductos.getValueAt(fila, 14)));

            descuento = descuento.divide(cantidadInicial);
            descuento = descuento.multiply(cantidad);
            subtotal = valor.multiply(cantidad);

            iva = big.getMoneda(String.valueOf(tblProductos.getValueAt(fila, 6).toString().replace(".", ",")));
            iva = (iva.divide(big.getBigDecimal("100"))).add(big.getBigDecimal("1"));

            impoconsumo = big.getMoneda(String.valueOf(tblProductos.getValueAt(fila, 8).toString().replace(".", ",")));
            impoconsumo = (impoconsumo.divide(big.getBigDecimal("100"))).add(big.getBigDecimal("1"));

            subtotal = subtotal.subtract(descuento);
            subtotalGeneral = subtotal;

            if (DatosMaestra.isPrecioVentaConIva() || DatosMaestra.isPrecioVentaConImpoconsumo()) {
                BigDecimal[] desglose = Impuestos.desglosarIncluidos(subtotal, iva, impoconsumo,
                        DatosMaestra.isPrecioVentaConIva(), DatosMaestra.isPrecioVentaConImpoconsumo());
                if (DatosMaestra.isPrecioVentaConIva()) {
                    totalIva = desglose[1];
                }
                if (DatosMaestra.isPrecioVentaConImpoconsumo()) {
                    totalImpoconsumo = desglose[2];
                }
                subtotal = desglose[0];
            }

            if (!DatosMaestra.isPrecioVentaConIva()) {
                iva = big.getMoneda(String.valueOf(tblProductos.getValueAt(fila, 6)));
                iva = (iva.divide(big.getBigDecimal("100"))).add(big.getBigDecimal("1"));
                totalIva = subtotalGeneral.multiply(iva);
                totalIva = totalIva.subtract(subtotalGeneral);
            }

            if (!DatosMaestra.isPrecioVentaConImpoconsumo()) {
                impoconsumo = big.getMoneda(String.valueOf(tblProductos.getValueAt(fila, 8)));
                impoconsumo = (impoconsumo.divide(big.getBigDecimal("100"))).add(big.getBigDecimal("1"));
                totalImpoconsumo = subtotalGeneral.multiply(impoconsumo);
                totalImpoconsumo = totalImpoconsumo.subtract(subtotalGeneral);
            }

            total = subtotal.add(totalIva).add(totalImpoconsumo);

            tblProductos.setValueAt(big.setMoneda(subtotal), fila, 4);
            tblProductos.setValueAt(big.setMoneda(descuento), fila, 5);
            tblProductos.setValueAt(big.setMoneda(totalIva), fila, 7);
            tblProductos.setValueAt(big.setMoneda(totalImpoconsumo), fila, 9);
            tblProductos.setValueAt(big.setMoneda(total), fila, 10);

            switch (tblProductos.getValueAt(fila, 11).toString()) {
                case "1":
                    tblProductos.setValueAt(cantidad, fila, 12);
                    break;
                case "2":
                    tblProductos.setValueAt(cantidad.multiply(big.getBigDecimal(daoProducto.obtenerDatosProducto(tblProductos.getValueAt(fila, 0).toString(), Bodegas.predeterminada()).getCantidadLista(2))), fila, 12);
                    break;
                case "3":
                    tblProductos.setValueAt(cantidad.multiply(big.getBigDecimal(daoProducto.obtenerDatosProducto(tblProductos.getValueAt(fila, 0).toString(), Bodegas.predeterminada()).getCantidadLista(3))), fila, 12);
                    break;
                case "4":
                    tblProductos.setValueAt(cantidad.multiply(big.getBigDecimal(daoProducto.obtenerDatosProducto(tblProductos.getValueAt(fila, 0).toString(), Bodegas.predeterminada()).getCantidadLista(4))), fila, 12);
                    break;
            }
            cargarTotales();
        }

    }//GEN-LAST:event_tblProductosKeyReleased

    private void tblProductosMouseReleased(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tblProductosMouseReleased

    }//GEN-LAST:event_tblProductosMouseReleased

    private void tblProductosMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tblProductosMouseClicked

    }//GEN-LAST:event_tblProductosMouseClicked

    private void txtNitKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtNitKeyReleased

    }//GEN-LAST:event_txtNitKeyReleased

    private void txtValorEfectivoKeyTyped(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtValorEfectivoKeyTyped
        metodos.soloNum(evt);
    }//GEN-LAST:event_txtValorEfectivoKeyTyped

    private void txtValorEfectivoKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtValorEfectivoKeyReleased
        if (evt.getKeyCode() == KeyEvent.VK_ENTER) {
            txtValorTotal.requestFocus();
            return;
        }

        if (txtValorEfectivo.getText().equals("") || txtValorEfectivo.getText().equals(this.simbolo) || txtValorEfectivo.getText().equals(this.simbolo + " ")) {
            txtValorEfectivo.setText("0");
        }

        txtValorEfectivo.setText(big.setMoneda(big.getMoneda(txtValorEfectivo.getText())));
        calcularValorEfectivo();
    }//GEN-LAST:event_txtValorEfectivoKeyReleased

    private void tblProductosMouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tblProductosMouseEntered
        // TODO add your handling code here:
    }//GEN-LAST:event_tblProductosMouseEntered

    private void btnGuardarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnGuardarActionPerformed
        if (tblProductos.isEditing()) {
            tblProductos.getCellEditor().stopCellEditing();
        }

        if (txtNombre.getText().equals("")) {
            ControladorAlertas.alertFail("Cargue una factura");
            txtFactura.requestFocus();
            return;
        }

        actualizarAlerta();
        if (!alertaValorNotaCredito().isEmpty()) {
            return;
        }

        if (!mostrarDatosAdicionales(true)) {
            return;
        }

        if (!instancias.getUsuario().equals("ADMIN")) {
            AccionesPermisos accion = new AccionesPermisos(false, false, false);
            VistaSolicitarPermisos permisos = new VistaSolicitarPermisos(null, TipoDocumento.NOTA_CREDITO.getValor(), accion,
                    big.setNumero(big.getMoneda(txtTotal.getText().replace("Total: ", ""))), BigDecimal.ZERO);
            permisos.setLocationRelativeTo(null);
            permisos.setVisible(true);
            return;
        } else {
            if (!ControladorAlertas.option("¿Desea continuar?")) {
                return;
            }
        }

        realizarNc();
    }//GEN-LAST:event_btnGuardarActionPerformed

    private void btnLimpiarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLimpiarActionPerformed
        CUFE_FACTURA_ELECTRONICA = "";
        rdPos.setSelected(false);
        porcentajeReteFuente = BigDecimal.ZERO;
        contieneReteIva = false;
        txtObservaciones.setEnabled(false);
        txtBodega.setText("");
        txtNit.setText("");
        txtNombre.setText("");
        txtVendedor.setText("");
        txtValorEfectivo.setText(this.simbolo + " 0");
        txtTotalNc.setText(this.simbolo + " 0");
        txtTotalImpoconsumo.setText(this.simbolo + " 0");
        txtTotalDescuentos.setText(this.simbolo + " 0");
        txtValorTotal.setText(this.simbolo + " 0");
        txtRiva.setText(this.simbolo + " 0");
        txtRtf.setText(this.simbolo + " 0");
        txtIvaEfectivo.setText(this.simbolo + " 0");
        txtObservaciones.setText("");
        lbAlerta.setText(" ");

        DefaultTableModel y = (DefaultTableModel) tblProductos.getModel();

        int i, j = tblProductos.getRowCount();

        for (i = 0; i < j; i++) {
            y.removeRow(0);
        }

        txtSubTotal.setText(this.simbolo + " 0");
        txtTotal.setText("Total: " + this.simbolo + " 0");
        txtTotalIva.setText(this.simbolo + " 0");

        txtFactura.requestFocus();

        if (evt != null) {
            txtFactura.setText("");
        }

        rdReembolsarNo.setSelected(true);
        terminal = null;

        String dsPrefijo = "";
        if (instancias.getIdNC() != null) {
            dsPrefijo = instancias.getIdNC();
        }

        lbNoNC.setText(dsPrefijo + (String) instancias.getSql().getNumConsecutivo("NC")[0]);
    }//GEN-LAST:event_btnLimpiarActionPerformed

    private void popBorrarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_popBorrarActionPerformed
        if (tblProductos.getSelectedRow() > -1) {
            int fila[] = tblProductos.getSelectedRows();

            DefaultTableModel modelo = (DefaultTableModel) tblProductos.getModel();

            for (int i = 0; i < fila.length; i++) {
                modelo.removeRow(fila[i]);
            }

            cargarTotales();
        } else {
            ControladorAlertas.alert("Seleccione un producto");
        }
    }//GEN-LAST:event_popBorrarActionPerformed

    private void btnInformacionAdicionalActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnInformacionAdicionalActionPerformed
        mostrarDatosAdicionales(false);
        txtFactura.requestFocus();
    }//GEN-LAST:event_btnInformacionAdicionalActionPerformed

    private boolean mostrarDatosAdicionales(boolean solicitarConfirmacion) {
        Vista.Productos.VistaDatosIngreso modal = new Vista.Productos.VistaDatosIngreso(instancias.getMenu(), pnlDatosAdicionales, "Nota crédito",
                solicitarConfirmacion, lbFacturaNo, lbNoNC);
        if (solicitarConfirmacion) {
            modal.alConfirmar(this::validarDatosNotaCredito);
        }
        return modal.mostrar();
    }

    private boolean validarDatosNotaCredito() {
        if (tblProductos.getRowCount() == 0 && big.getMoneda(txtValorEfectivo.getText()).compareTo(BigDecimal.ZERO) <= 0) {
            ControladorAlertas.alertFail("No hay producto ni valor en efectivo");
            return false;
        }

        if (instancias.getConfiguraciones().isFacturaElectronica()) {
            if (txtNit.getText().equals(Constantes.CLIENTE_POR_DEFECTO)) {
                ControladorAlertas.alert("No se puede realizar la NC a este cliente");
                return false;
            }

            if (txtObservaciones.getText().trim().isEmpty()) {
                ControladorAlertas.alert("Debe ingresar la observación de la nota credito");
                return false;
            }
        }

        if (esFacturacionElectronica()) {
            if (CUFE_FACTURA_ELECTRONICA == null || CUFE_FACTURA_ELECTRONICA.isEmpty()) {
                alertas.alert("No se puede generar nota crédito electrónica a una factura sin cufe");
                return false;
            }

            ModeloContacto datosCliente = instancias.getSql().getDatosTercero(txtIdSistema.getText());
            String vendedor = SeleccionEmpleado.nombre(cmbVendedor.getSelectedItem());
            Object[] datosValidacion = new Object[]{cmbConcepto.getSelectedIndex() == 0, txtObservaciones.getText()};
            if (!squemaFacturacionElectronica.validaciones_facturacionElectronica(datosCliente, vendedor, datosValidacion, false, true)) {
                return false;
            }
        }

        String tipoFacturacion = esFacturacionElectronica() ? Constantes.FACTURACION_ELECTRONICA : "";
        return squemaFacturacion.validaciones_detalle_facturacion(tblProductos, tipoFacturacion, TipoDocumento.NOTA_CREDITO.getValor());
    }

    private void txtTotalNcKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtTotalNcKeyReleased
        // TODO add your handling code here:
    }//GEN-LAST:event_txtTotalNcKeyReleased

    private void txtTotalNcKeyTyped(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtTotalNcKeyTyped
        // TODO add your handling code here:
    }//GEN-LAST:event_txtTotalNcKeyTyped

    private void txtNombreActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtNombreActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtNombreActionPerformed

    private void txtBodegaKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtBodegaKeyReleased
        // TODO add your handling code here:
    }//GEN-LAST:event_txtBodegaKeyReleased

    private void lbTotalDescuentoMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_lbTotalDescuentoMouseClicked

    }//GEN-LAST:event_lbTotalDescuentoMouseClicked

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

    private void txtIdSistemaKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtIdSistemaKeyReleased
        // TODO add your handling code here:
    }//GEN-LAST:event_txtIdSistemaKeyReleased

    private void txtBodega2KeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtBodega2KeyReleased
        // TODO add your handling code here:
    }//GEN-LAST:event_txtBodega2KeyReleased

    private void cmbVendedorMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_cmbVendedorMouseClicked

    }//GEN-LAST:event_cmbVendedorMouseClicked

    private void cmbPorcentajeIvaItemStateChanged(java.awt.event.ItemEvent evt) {//GEN-FIRST:event_cmbPorcentajeIvaItemStateChanged
        calcularValorEfectivo();
    }//GEN-LAST:event_cmbPorcentajeIvaItemStateChanged

    private void cmbTipoImpuestoItemStateChanged(java.awt.event.ItemEvent evt) {//GEN-FIRST:event_cmbTipoImpuestoItemStateChanged
        if (evt.getStateChange() == java.awt.event.ItemEvent.SELECTED) {
            cargarTarifasEfectivo();
            calcularValorEfectivo();
        }
    }//GEN-LAST:event_cmbTipoImpuestoItemStateChanged

    private void tblComprobantesMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tblComprobantesMouseClicked
        for (int i = 0; i < tblComprobantes.getRowCount(); i++) {
            tblComprobantes.setValueAt(false, i, 2);
        }

        if (tblComprobantes.getSelectedRow() == -1) {
            tblComprobantes.setValueAt(true, 0, 2);
        } else {
            tblComprobantes.setValueAt(true, tblComprobantes.getSelectedRow(), 2);
        }
    }//GEN-LAST:event_tblComprobantesMouseClicked

    private void tblComprobantesMouseExited(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tblComprobantesMouseExited
        for (int i = 0; i < tblComprobantes.getRowCount(); i++) {
            tblComprobantes.setValueAt(false, i, 2);
        }

        if (tblComprobantes.getSelectedRow() == -1) {
            tblComprobantes.setValueAt(true, 0, 2);
        } else {
            tblComprobantes.setValueAt(true, tblComprobantes.getSelectedRow(), 2);
        }
    }//GEN-LAST:event_tblComprobantesMouseExited

    private void calcularValorEfectivo() {
        BigDecimal impuesto = impuestoEfectivo();
        txtIvaEfectivo.setText(big.setMoneda(impuesto));
        txtValorTotal.setText(big.setMoneda(big.getMoneda(txtValorEfectivo.getText()).add(impuesto)));

        cargarTotales();
    }

    private BigDecimal impuestoEfectivo() {
        return big.getMoneda(txtValorEfectivo.getText()).multiply(big.getBigDecimal(porcentajeEfectivo()))
                .divide(big.getBigDecimal(100), 2, RoundingMode.HALF_UP);
    }

    private boolean esFacturacionElectronica() {
        return instancias.getConfiguraciones().isFacturaElectronica() && (Boolean) tblComprobantes.getValueAt(0, 2) == true;
    }

    public void cargarFactura(String factura) {
        btnLimpiarActionPerformed(null);
        txtFactura.setText(factura.replace("FACT-", ""));

        ModeloFactura nodo = (ModeloFactura) new DaoDocumentos().obtenerPorFactura(DaoDocumentos.TIPOS_FACTURA, factura);

        if (nodo == null) {
            ControladorAlertas.alert("Esta factura no existe");
            return;
        }

        if (nodo.isAnulada()) {
            ControladorAlertas.alertFail("Esta factura se encuentra anulada");
            return;
        }

        if (Constantes.esFacturacionElectronica(nodo.getTipoComprobante())) {
            String cufe = obtenerCufeFactura(nodo.getFactura());
            if (cufe == null) {
                alertas.alertFail("Error al consultar la factura electrónica");
                return;
            }
            if (cufe.isEmpty()) {
                alertas.alertFail(Constantes.FACTURACION_ELECTRONICA_POS.equals(nodo.getTipoComprobante())
                        ? "Documento POS sin cude" : "Factura sin cufe");
                return;
            }

            CUFE_FACTURA_ELECTRONICA = cufe;
        }

        try {
            Object[][] nc = instancias.getSql().getDatosNc(nodo.getFactura());

            if (nc[0][0] != null) {
                double v1 = Double.parseDouble(nc[0][1].toString());
                double v2;
                try {
                    v2 = Double.parseDouble(nc[0][2].toString());
                } catch (Exception e) {
                    v2 = Double.parseDouble(nc[0][2].toString().substring(2, nc[0][2].toString().length()).replace(".", ""));
                }

                if (v1 < v2) {
                    double valor = v2 - v1;
                    BigDecimal valor2 = big.getBigDecimal(valor);
                    txtTotalNc.setText(big.setMoneda((valor2)));
                } else {
                    ControladorAlertas.alert("Limite de notas creditos");
                    return;
                }
            }
        } catch (Exception e) {
            txtTotalNc.setText(big.setMoneda(nodo.getTotal()));
        }

        txtRtfPorc.setText(nodo.getPorcentajeReteFuente().toPlainString());

        tblProductos.setModel(instancias.getSql().getRegistrosVentasPlu(nodo.getFactura()));

        txtBodega.setText(nodo.getBodega());
        configurarColumnasProductos();

        for (int i = 0; i < tblProductos.getRowCount(); i++) {
            tblProductos.setValueAt(big.setMoneda(big.getBigDecimal((String) tblProductos.getValueAt(i, 2))), i, 2);
            //tblProductos.setValueAt(big.setNumero(big.getBigDecimal((String) tblProductos.getValueAt(i, 3))), i, 3);
            tblProductos.setValueAt(big.setNumero(big.getBigDecimal((String) tblProductos.getValueAt(i, 10))), i, 10);
//            tblProductos.setValueAt(big.getBigDecimal((String) tblProductos.getValueAt(i, 11)), i, 11);
            tblProductos.setValueAt(big.setMoneda(big.getBigDecimal((String) tblProductos.getValueAt(i, 4))), i, 4);
            tblProductos.setValueAt(big.setMoneda(big.getBigDecimal((String) tblProductos.getValueAt(i, 5))), i, 5);
            tblProductos.setValueAt(big.setMoneda(big.getBigDecimal((String) tblProductos.getValueAt(i, 14))), i, 14);
            tblProductos.setValueAt(big.setMoneda(big.getBigDecimal((String) tblProductos.getValueAt(i, 7))), i, 7);
            tblProductos.setValueAt(big.setMoneda(big.getBigDecimal((String) tblProductos.getValueAt(i, 9))), i, 9);
            tblProductos.setValueAt(big.setMoneda(big.getMoneda((String) tblProductos.getValueAt(i, 10))), i, 10);
        }

        ModeloContacto nodoCliente = instancias.getSql().getDatosTercero(nodo.getCliente());
        txtIdSistema.setText(nodoCliente.getIdSistema());
        txtNit.setText(nodoCliente.getId());
        txtVendedor.setText(nodo.getVendedor());

        if (nodo.getReteIva().compareTo(BigDecimal.ZERO) > 0) {
            txtRiva.setText(big.setMonedaExacta(nodo.getReteIva()));
        }

        if (nodo.getReteFuente().compareTo(BigDecimal.ZERO) > 0) {
            txtRtf.setText(big.setMonedaExacta(nodo.getReteFuente()));
        }

        if (nodoCliente.getNombre() != null) {
            txtNombre.setText(nodoCliente.getNombre());
        }

        if (Constantes.FACTURACION_ELECTRONICA_POS.equals(nodo.getTipoComprobante())) {
            rdPos.setSelected(true);
        }

        txtObservaciones.setEnabled(true);
        cargarTotales();

        this.porcentajeReteFuente = big.getMoneda(txtRtf.getText()).multiply(big.getBigDecimal(100)).divide(big.getMoneda(txtSubTotal.getText()), 2, RoundingMode.HALF_UP);
        if (nodo.getReteIva().compareTo(BigDecimal.ZERO) > 0) {
            this.contieneReteIva = true;
        }
    }

    private String obtenerCufeFactura(String factura) {
        DaoDocumentosElectronicos daoElectronicos = new DaoDocumentosElectronicos();
        String cufe = daoElectronicos.obtenerCufe(factura);
        if (!cufe.isEmpty()) {
            return cufe;
        }
        String numeroFactura = factura.replace("FACT-", "");
        try {
            ConsultaFacturaElectronicaDTO datosFactura = consumidorFacturacionElectronica.consultarFacturaElectronica(numeroFactura);
            cufe = datosFactura.getCufe() == null ? "" : datosFactura.getCufe().trim();
        } catch (Exception ex) {
            Logger.getLogger(VistaNotaCredito.class.getName()).log(Level.WARNING, "No se pudo consultar el CUFE de " + factura, ex);
            return null;
        }
        if (!cufe.isEmpty()) {
            int i = 0;
            while (i < numeroFactura.length() && !Character.isDigit(numeroFactura.charAt(i))) {
                i++;
            }
            daoElectronicos.guardarCufe(factura, ModeloDocumentoElectronico.FACTURA, numeroFactura.substring(0, i), numeroFactura.substring(i), cufe);
        }
        return cufe;
    }

    public Object[] getOcultarIvaPanama() {
        return new Object[]{tblProductos, lbReteIva, txtRiva, lbRtf, txtRtf, txtTotalImpoconsumo,
            lbImpoconsumo};
    }

    public Object[] getOcultarIva() {
        return new Object[]{null, lbReteIva, txtRiva, txtTotalIva, lbRtf, txtRtf, txtTotalImpoconsumo,
            lbImpoconsumo, lbTipoImpuesto, cmbTipoImpuesto, lbIva, cmbPorcentajeIva, lbCodigo2, txtIvaEfectivo};
    }

    private String obtenerPrefijoNotaCredito() {
        String dsPrefijo = "";
        if (instancias.getIdNC() != null) {
            dsPrefijo = instancias.getIdNC();
        }

        return dsPrefijo;
    }

    private String obtenerRegimen(boolean esResponsableIva) {
        String regimenAdquirente = "SIMPLE";
        if (esResponsableIva) {
            regimenAdquirente = "ORDINARIO";
        }

        return regimenAdquirente;
    }

    private String[] obtenerDatosFactura() {
        String referenciaFactura = txtFactura.getText();
        String[] datosFactura = new String[2];
        int i = 0;

        // Encuentra el índice donde comienza el número de la factura
        while (i < referenciaFactura.length() && !Character.isDigit(referenciaFactura.charAt(i))) {
            i++;
        }

        // Divide la cadena en prefijo y número
        String dsPrefijoFacturaReferencia = referenciaFactura.substring(0, i);
        String dsNumeroFacturaReferencia = referenciaFactura.substring(i);

        datosFactura[0] = dsPrefijoFacturaReferencia;
        datosFactura[1] = dsNumeroFacturaReferencia;
        return datosFactura;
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

    private ModeloDescuentos[] obtenerDescuentosFactura(BigDecimal descuentosDocumento) {

        String codigoDescuento = "", descripcionDescuento = "";
        for (int i = 0; i < tblProductos.getRowCount(); i++) {
            if (!"Sin-Permiso".equals(tblProductos.getValueAt(i, 20).toString())) {
                codigoDescuento = tblProductos.getValueAt(i, 20).toString().split("///")[0];
                try {
                    descripcionDescuento = tblProductos.getValueAt(i, 20).toString().split("///")[1];
                } catch (Exception e) {
                }
            }
        }

        BigDecimal valorBase = big.getMoneda(txtTotalDescuentos.getText()).add(big.getMoneda(txtSubTotal.getText()));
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

    private ModeloDescuentos[] obtenerDescuentosProducto(ModeloDetalleProductos informacionProducto, int filaProducto) {

        String codigoDescuento = "", descripcionDescuento = "";
        if (!"".equals(tblProductos.getValueAt(filaProducto, 20).toString())) {
            codigoDescuento = tblProductos.getValueAt(filaProducto, 20).toString().split("///")[0];
            try {
                descripcionDescuento = tblProductos.getValueAt(filaProducto, 20).toString().split("///")[1];
            } catch (Exception e) {
            }
        }

        BigDecimal valorBase = big.getMoneda(tblProductos.getValueAt(filaProducto, 4).toString());
        BigDecimal descuentoProducto = big.getMoneda(tblProductos.getValueAt(filaProducto, 5).toString());
        ModeloDescuentos[] informacionDescuentos = new ModeloDescuentos[1];

        if (descuentoProducto.compareTo(BigDecimal.ZERO) > 0) {
            ModeloDescuentos modeloDescuento = new ModeloDescuentos();
            modeloDescuento.setTipo(false);
            modeloDescuento.setRazonDescuento(descripcionDescuento);
            modeloDescuento.setValorDescuento(formatoDosDecimales.format(descuentoProducto).replace(",", "."));
            modeloDescuento.setValorBase(formatoDosDecimales.format(valorBase).replace(",", "."));

            BigDecimal porcentajeDescuento = descuentoProducto.multiply(BigDecimal.valueOf(100)).divide(valorBase.add(descuentoProducto), 0, RoundingMode.HALF_UP);
            modeloDescuento.setPorcentaje(formatoDosDecimales.format(porcentajeDescuento).replace(",", "."));
            modeloDescuento.setCodigoDescuento(codigoDescuento);
            informacionDescuentos[0] = modeloDescuento;
        }

        return informacionDescuentos;
    }

    private ModeloDetalleProductos obtenerProductoEfectivo(String notaCredito) {
        ModeloDetalleProductos modeloIndividual = new ModeloDetalleProductos();
        modeloIndividual.setNumeroFactura(notaCredito);
        modeloIndividual.setCodigoArticulo("EFECTIVO");
        modeloIndividual.setEstandarProducto("UNSPSC");
        modeloIndividual.setDescripcionArticulo("EFECTIVO");
        boolean esImpoconsumo = esImpoconsumoEfectivo();
        BigDecimal porcentaje = big.getBigDecimal(porcentajeEfectivo());
        modeloIndividual.setPorcentajeIva(esImpoconsumo ? BigDecimal.ZERO : porcentaje);
        modeloIndividual.setPorcentajeConsumo(esImpoconsumo ? porcentaje : BigDecimal.ZERO);
        modeloIndividual.setCantidad("1");
        modeloIndividual.setPrecioUnitario(big.getMoneda(txtValorEfectivo.getText()));
        modeloIndividual.setValorTotalArticulo(big.getMoneda(txtValorEfectivo.getText()));
        BigDecimal valorIva = impuestoEfectivo();
        modeloIndividual.setValorIva(esImpoconsumo ? BigDecimal.ZERO : valorIva);
        modeloIndividual.setValorConsumo(esImpoconsumo ? valorIva : BigDecimal.ZERO);
        modeloIndividual.setUnidadMedida("UNIDAD");
        modeloIndividual.setValorTotalBruto(big.getMoneda(txtValorEfectivo.getText()));
        modeloIndividual.setValorTotalImpuestosRetenciones(big.getMoneda(txtValorEfectivo.getText()).add(valorIva));
        modeloIndividual.setCodigoVendedor(instancias.getSql().getIdEmpleado(SeleccionEmpleado.nombre(cmbVendedor.getSelectedItem())));
        modeloIndividual.setObservacionDetalle("");

        ModeloDescuentos[] descuentoProducto = new ModeloDescuentos[0];
        modeloIndividual.setDescuentoProducto(descuentoProducto);

        Object[][] impuestosProducto = new Object[1][4];
        impuestosProducto[0][0] = big.getMoneda(txtValorEfectivo.getText());
        impuestosProducto[0][1] = valorIva;
        impuestosProducto[0][2] = formatoDosDecimales.format(porcentajeEfectivo()).replace(",", ".");
        impuestosProducto[0][3] = esImpoconsumo ? "INC" : "IVA";

        modeloIndividual.setImpuestosProducto(impuestosProducto);

        return modeloIndividual;
    }

    private String codigoProductoElectronico(int fila) {
        String codigoFacturado = textoCelda(fila, COLUMNA_CODIGO_FACTURADO);
        if (!codigoFacturado.isEmpty()) {
            return codigoFacturado;
        }

        String idSistema = textoCelda(fila, Constantes.COLUMNA_ID_SISTEMA_NOTA_CREDITO);
        String codigo = textoCelda(fila, COLUMNA_CODIGO_PRODUCTO);
        int plu = numeroLista(textoCelda(fila, COLUMNA_PLU));

        if (plu > ModeloListaPrecio.LISTA_PRINCIPAL) {
            for (ModeloListaPrecio lista : new DaoListaPrecio().obtenerListas(idSistema)) {
                if (lista.getNumeroLista() == plu && !lista.esVacia()) {
                    codigo = lista.getCodigo() == null ? "" : lista.getCodigo().trim();
                    break;
                }
            }
        }

        return codigo.isEmpty() ? idSistema : codigo;
    }

    private String textoCelda(int fila, int columna) {
        Object valor = tblProductos.getValueAt(fila, columna);
        return valor == null ? "" : valor.toString().trim();
    }

    private int numeroLista(String valor) {
        try {
            return (int) Double.parseDouble(valor.replace(',', '.'));
        } catch (NumberFormatException e) {
            return ModeloListaPrecio.LISTA_PRINCIPAL;
        }
    }

    private ModeloDetalleProductos[] obtenerDetalleProductos(String notaCredito) {

        int cantidadTotal = big.getMoneda(txtValorEfectivo.getText()).compareTo(BigDecimal.ZERO) > 0 ? tblProductos.getRowCount() + 1 : tblProductos.getRowCount();
        ModeloDetalleProductos[] detalladoProductos = new ModeloDetalleProductos[cantidadTotal];

        for (int i = 0; i < tblProductos.getRowCount(); i++) {
            ModeloDetalleProductos modeloIndividual = new ModeloDetalleProductos();
            modeloIndividual.setNumeroFactura(notaCredito);
            modeloIndividual.setCodigoArticulo(codigoProductoElectronico(i));
            modeloIndividual.setEstandarProducto("UNSPSC");
            modeloIndividual.setDescripcionArticulo(tblProductos.getValueAt(i, Constantes.COLUMNA_DESCRIPCION_PRODUCTO).toString());
            modeloIndividual.setPorcentajeIva(big.getBigDecimal(tblProductos.getValueAt(i, 6).toString()));
            modeloIndividual.setPorcentajeConsumo(big.getBigDecimal(tblProductos.getValueAt(i, 8).toString()));
            modeloIndividual.setCantidad(tblProductos.getValueAt(i, 3).toString());
            modeloIndividual.setPrecioUnitario(big.getMoneda(tblProductos.getValueAt(i, 2).toString()));
            modeloIndividual.setValorTotalArticulo(big.getMoneda(tblProductos.getValueAt(i, 10).toString()));

            BigDecimal totalIva = big.getMoneda(tblProductos.getValueAt(i, 7).toString());
            BigDecimal totalImpoconsumo = big.getMoneda(tblProductos.getValueAt(i, 9).toString());
            modeloIndividual.setValorIva(totalIva);
            modeloIndividual.setValorConsumo(totalImpoconsumo);
            modeloIndividual.setUnidadMedida(tblProductos.getValueAt(i, 21).toString());

            BigDecimal valorTotalBruto = big.getMoneda(tblProductos.getValueAt(i, 2).toString()).multiply(big.getBigDecimal(tblProductos.getValueAt(i, 3).toString()));
            if (DatosMaestra.isPrecioVentaConIva()) {
                valorTotalBruto = valorTotalBruto.subtract(totalIva);
            }
            if (DatosMaestra.isPrecioVentaConImpoconsumo()) {
                valorTotalBruto = valorTotalBruto.subtract(totalImpoconsumo);
            }

            modeloIndividual.setValorTotalBruto(valorTotalBruto);
            modeloIndividual.setValorTotalImpuestosRetenciones(big.getMoneda(tblProductos.getValueAt(i, 9).toString()).add(big.getMoneda(tblProductos.getValueAt(i, 7).toString())));
            modeloIndividual.setCodigoVendedor(instancias.getSql().getIdEmpleado(SeleccionEmpleado.nombre(cmbVendedor.getSelectedItem())));
            modeloIndividual.setObservacionDetalle("");

            ModeloDescuentos[] resultadosDescuentos = obtenerDescuentosProducto(modeloIndividual, i);
            modeloIndividual.setDescuentoProducto(resultadosDescuentos);

            Object[][] impuestosProducto = obtenerImpuestosPorProducto(modeloIndividual, i);
            modeloIndividual.setImpuestosProducto(impuestosProducto);

            detalladoProductos[i] = modeloIndividual;
        }

        if (big.getMoneda(txtValorEfectivo.getText()).compareTo(BigDecimal.ZERO) > 0) {
            detalladoProductos[tblProductos.getRowCount()] = obtenerProductoEfectivo(notaCredito);
        }

        return detalladoProductos;
    }

    private ModeloFacturacionElectronica crearModeloFacturacionEletronica(String notaCredito, ModeloContacto datosCliente) {

        if (enumTipoIdentificacion.obtenerTipoIdentificacion(datosCliente.getTipo()).isEmpty()) {
            ControladorAlertas.alertFail("El tipo de identificación del cliente (" + datosCliente.getTipo()
                    + ") no es válido para documentos electrónicos, modifíquelo en Contactos");
            return null;
        }

        ModeloFacturacionElectronica modeloFacturacionElectronica = new ModeloFacturacionElectronica();
        modeloFacturacionElectronica.setDsPrefijo(obtenerPrefijoNotaCredito());
        modeloFacturacionElectronica.setDsNumeroFactura(notaCredito.replace("NC-", "").replace(obtenerPrefijoNotaCredito(), ""));
        modeloFacturacionElectronica.setDsVendedor(SeleccionEmpleado.nombre(cmbVendedor.getSelectedItem()));
        modeloFacturacionElectronica.setFechaEmision(metodos.fecha4(metodosGenerales.fecha()) + " " + metodosGenerales.fechaHora().split(" ")[1]);
        modeloFacturacionElectronica.setFechaVencimiento(metodos.fecha4(metodosGenerales.fecha()));
        modeloFacturacionElectronica.setEmailAdquiriente(datosCliente.getEmail());
        modeloFacturacionElectronica.setTipoIdentificacionAdquiriente(enumTipoIdentificacion.obtenerTipoIdentificacion(datosCliente.getTipo()));
        modeloFacturacionElectronica.setIdentificacionAdquiriente(datosCliente.getId());
        modeloFacturacionElectronica.setDigitoVerificacionAdquiriente(datosCliente.getId().split("-")[1]);
        modeloFacturacionElectronica.setCodigoPostalAdquirente(datosCliente.getCodigoPostal());
        modeloFacturacionElectronica.setTipoPersonaAdquiriente(enumTipoPersona.obtenerTipoPersona(datosCliente.getNaturaleza()));

        if (enumTipoIdentificacion.esNit(datosCliente.getTipo())) {
            modeloFacturacionElectronica.setNombresAdquiriente(datosCliente.getNombre());
            modeloFacturacionElectronica.setPrimerApellido(datosCliente.getNombre());
        } else {
            modeloFacturacionElectronica.setNombresAdquiriente(datosCliente.getpNombre());
            modeloFacturacionElectronica.setSegundoNombre(datosCliente.getsNombre());
            modeloFacturacionElectronica.setPrimerApellido(datosCliente.getpApellido());
            modeloFacturacionElectronica.setSegundoApellido(datosCliente.getsApellido());
        }

        modeloFacturacionElectronica.setDireccionAdquiriente(datosCliente.getDireccion());
        modeloFacturacionElectronica.setAdquirenteResponsable(datosCliente.isResponsableIva());
        modeloFacturacionElectronica.setRegimenAdquirente(obtenerRegimen(datosCliente.isResponsableIva()));
        modeloFacturacionElectronica.setTelefonoAdquiriente(datosCliente.getTelefono());

        Object[][] datosDepartamentoYCiudad = instancias.getSql().getCodigoLugar(datosCliente.getDepartamento(), datosCliente.getCiudad());
        if (null != datosDepartamentoYCiudad[0][1]) {
            String cdDaneCiudad = datosDepartamentoYCiudad[0][1].toString();
            modeloFacturacionElectronica.setCdDaneCiudad(cdDaneCiudad.substring(2, cdDaneCiudad.length()));
            modeloFacturacionElectronica.setDsNombreCiudad(datosCliente.getCiudad());
            modeloFacturacionElectronica.setCdDaneDepartamento(datosDepartamentoYCiudad[0][0].toString());
            modeloFacturacionElectronica.setDsNombreDepartamento(datosCliente.getDepartamento());
            modeloFacturacionElectronica.setCdIsoPais("CO");
            modeloFacturacionElectronica.setDsNombrePais(datosCliente.getPais());
        } else {
            alertas.alertFail("Revisar la ciudad y departamento del cliente");
            return null;
        }

        modeloFacturacionElectronica.setSnDistribucionFisica("N");
        modeloFacturacionElectronica.setValorNeto(big.getMoneda(txtTotal.getText().replace("Total: ", "")));
        modeloFacturacionElectronica.setDsObservacion(txtObservaciones.getText());
        modeloFacturacionElectronica.setTipoDocumentoElectronico("NOTA_CREDITO");

        BigDecimal porcentajeIva = big.getMoneda(txtTotalIva.getText()).divide(big.getMoneda(txtSubTotal.getText()), 2, BigDecimal.ROUND_HALF_UP).multiply(big.getBigDecimal(100));
        modeloFacturacionElectronica.setPorcentajeIva(porcentajeIva);

        BigDecimal porcentajeConsumo = big.getMoneda(txtTotalImpoconsumo.getText()).divide(big.getMoneda(txtSubTotal.getText()), 2, BigDecimal.ROUND_HALF_UP).multiply(big.getBigDecimal(100));
        modeloFacturacionElectronica.setPorcentajeConsumo(porcentajeConsumo);

        modeloFacturacionElectronica.setDsPorcentajeReteFuente(this.porcentajeReteFuente);
        modeloFacturacionElectronica.setDsRetencionFuente(big.getMoneda(txtRtf.getText()));
        modeloFacturacionElectronica.setDsPorcentajeReteIva(big.getMoneda(txtRiva.getText()).compareTo(BigDecimal.ZERO) > 0 ? big.getBigDecimal(15) : BigDecimal.ZERO);
        modeloFacturacionElectronica.setDsRetencionIva(big.getMoneda(txtRiva.getText()));

        BigDecimal porcentajeDescuento = big.getMoneda(txtTotalDescuentos.getText()).divide(big.getMoneda(txtSubTotal.getText()), 2, BigDecimal.ROUND_HALF_UP).multiply(big.getBigDecimal(100));
        modeloFacturacionElectronica.setDsPorcentajeDescuento(porcentajeDescuento);
        modeloFacturacionElectronica.setDsDescuento(big.getMoneda(txtTotalDescuentos.getText()));

        BigDecimal valorBaseImponible = BigDecimal.ZERO;
        for (int i = 0; i < tblProductos.getRowCount(); i++) {
            if (Integer.parseInt(tblProductos.getValueAt(i, 6).toString()) > 0 || Integer.parseInt(tblProductos.getValueAt(i, 8).toString()) > 0) {
                valorBaseImponible = valorBaseImponible.add(big.getMoneda(tblProductos.getValueAt(i, 4).toString()));
            }
        }

        if (big.getMoneda(txtValorEfectivo.getText()).compareTo(BigDecimal.ZERO) > 0) {
            valorBaseImponible = valorBaseImponible.add(big.getMoneda(txtValorEfectivo.getText()));
        }

        modeloFacturacionElectronica.setValorBaseImponible(valorBaseImponible);
        modeloFacturacionElectronica.setValorBrutoMasTributos(big.getMoneda(txtTotal.getText().replace("Total: ", "")).add(big.getMoneda(txtTotalDescuentos.getText())));
        modeloFacturacionElectronica.setDescuentoTotal(big.getMoneda(txtTotalDescuentos.getText()));
        modeloFacturacionElectronica.setCargoTotal(BigDecimal.ZERO);
        modeloFacturacionElectronica.setAnticipoTotal(BigDecimal.ZERO);
        modeloFacturacionElectronica.setValorTotalImpuestoConsumo(big.getMoneda(txtTotalImpoconsumo.getText()));
        modeloFacturacionElectronica.setMoneda("COP");
        modeloFacturacionElectronica.setValorBruto(big.getMoneda(txtSubTotal.getText()).add(big.getMoneda(txtTotalDescuentos.getText())));
        modeloFacturacionElectronica.setValorIva(big.getMoneda(txtTotalIva.getText()));

        String tipoOperacion = rdPos.isSelected() ? "NOTA_CREDITO_POS" : "NOTA_CREDITO_REFERENCIA";
        int tipoPlantilla = rdPos.isSelected() ? 2 : 1;
        modeloFacturacionElectronica.setTipoOperacion(tipoOperacion);
        modeloFacturacionElectronica.setCdTipoPlantilla(tipoPlantilla);

        modeloFacturacionElectronica.setVersionDian("2");
        modeloFacturacionElectronica.setResponsabilidadesFiscales(DatosMaestra.getResponsabilidadesFiscales());

        modeloFacturacionElectronica.setPrefijoFacturaReferencia(obtenerDatosFactura()[0]);
        modeloFacturacionElectronica.setNumeroFacturaReferencia(obtenerDatosFactura()[1]);
        modeloFacturacionElectronica.setCufe(CUFE_FACTURA_ELECTRONICA);
        modeloFacturacionElectronica.setConceptoNotaCredito(cmbConcepto.getSelectedItem().toString());
        modeloFacturacionElectronica.setDescripcionNotaCredito(txtObservaciones.getText());

        ModeloDescuentos[] resultadosDescuentos = obtenerDescuentosFactura(modeloFacturacionElectronica.getDescuentoTotal());
        modeloFacturacionElectronica.setDescuentosFactura(resultadosDescuentos);

        Object[] informacionDePagos = obtenerInformacionDePagos();
        modeloFacturacionElectronica.setFormaPago(informacionDePagos[0].toString());
        modeloFacturacionElectronica.setMedioPago(informacionDePagos[1].toString());
        modeloFacturacionElectronica.setFechaVencimientoPago(informacionDePagos[2].toString());
        modeloFacturacionElectronica.setIdPago(informacionDePagos[3].toString());

        ModeloDetalleImpuestos resultadosImpuestos = obtenerImpuestosFacturas(this.porcentajeReteFuente);
        modeloFacturacionElectronica.setImpuestosFactura(resultadosImpuestos);

        ModeloDetalleProductos[] detalleProductos = obtenerDetalleProductos(notaCredito);
        modeloFacturacionElectronica.setDetalleProductos(detalleProductos);

        return modeloFacturacionElectronica;
    }

    private Object[] obtenerInformacionDePagos() {
        String minutosFactura = metodosGenerales.hora().split(":")[0];
        String segundosFactura = metodosGenerales.hora().split(":")[1];
        if (minutosFactura.length() == 1) {
            minutosFactura = "0" + minutosFactura;
        }

        if (segundosFactura.length() == 1) {
            segundosFactura = "0" + segundosFactura;
        }

        Object[] informacionMetodosPagos = new Object[4];
        if (rdReembolsarSi.isSelected()) {
            informacionMetodosPagos[0] = "CONTADO";
            informacionMetodosPagos[1] = "EFECTIVO";
            informacionMetodosPagos[2] = metodos.fechaConsulta(metodosGenerales.fecha()) + " " + minutosFactura + ":" + segundosFactura + ":00";
            informacionMetodosPagos[3] = "NC-DEVOL";
        } else {
            informacionMetodosPagos[0] = "CONTADO";
            informacionMetodosPagos[1] = "BONOS";
            informacionMetodosPagos[2] = metodos.fechaConsulta(metodosGenerales.fecha()) + " " + minutosFactura + ":" + segundosFactura + ":00";
            informacionMetodosPagos[3] = "NC-DEVOL";
        }

        return informacionMetodosPagos;
    }

    private ModeloDetalleImpuestos obtenerImpuestosFacturas(BigDecimal dsPorcentajeReteFuente) {

        List<Integer> ivas = new ArrayList<Integer>();
        List<Integer> impoconsumos = new ArrayList<Integer>();
        for (int i = 0; i < tblProductos.getRowCount(); i++) {
            int porcentajeIva = Integer.parseInt(tblProductos.getValueAt(i, 6).toString());
            int porcentajeConsumo = Integer.parseInt(tblProductos.getValueAt(i, 8).toString());

            if (porcentajeIva != 0 && !ivas.contains(porcentajeIva)) {
                ivas.add(porcentajeIva);
            }

            if (porcentajeConsumo != 0 && !impoconsumos.contains(porcentajeConsumo)) {
                impoconsumos.add(porcentajeConsumo);
            }
        }

        boolean hayEfectivo = big.getMoneda(txtValorEfectivo.getText()).compareTo(BigDecimal.ZERO) > 0;
        int porcentajeSeleccionado = porcentajeEfectivo();
        List<Integer> destinoEfectivo = esImpoconsumoEfectivo() ? impoconsumos : ivas;
        if (hayEfectivo && porcentajeSeleccionado != 0 && !destinoEfectivo.contains(porcentajeSeleccionado)) {
            destinoEfectivo.add(porcentajeSeleccionado);
        }

        Object[][] informacionImpuestoIva = new Object[ivas.size()][4];
        Object[][] informacionImpuestoImpoconsumo = new Object[impoconsumos.size()][4];
        Object[][] informacionReteIva = new Object[1][4];
        Object[][] informacionReteFuente = new Object[1][4];

        for (int i = 0; i < ivas.size(); i++) {
            BigDecimal subtotal = BigDecimal.ZERO;
            BigDecimal impuesto = BigDecimal.ZERO;
            for (int j = 0; j < tblProductos.getRowCount(); j++) {
                if (Integer.parseInt(tblProductos.getValueAt(j, 6).toString()) == ivas.get(i)) {
                    subtotal = subtotal.add(big.getMoneda(tblProductos.getValueAt(j, 4).toString()));
                    impuesto = impuesto.add(big.getMoneda(tblProductos.getValueAt(j, 7).toString()));
                }
            }

            if (hayEfectivo && !esImpoconsumoEfectivo() && ivas.get(i) == porcentajeSeleccionado) {
                subtotal = subtotal.add(big.getMoneda(txtValorEfectivo.getText()));
                impuesto = impuesto.add(big.getMoneda(txtIvaEfectivo.getText()));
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
                if (Integer.parseInt(tblProductos.getValueAt(j, 8).toString()) == impoconsumos.get(i)) {
                    subtotal = subtotal.add(big.getMoneda(tblProductos.getValueAt(j, 4).toString()));
                    impuesto = impuesto.add(big.getMoneda(tblProductos.getValueAt(j, 9).toString()));
                }
            }

            if (hayEfectivo && esImpoconsumoEfectivo() && impoconsumos.get(i) == porcentajeSeleccionado) {
                subtotal = subtotal.add(big.getMoneda(txtValorEfectivo.getText()));
                impuesto = impuesto.add(big.getMoneda(txtIvaEfectivo.getText()));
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
            informacionReteFuente[0][0] = big.getMoneda(txtSubTotal.getText());
            informacionReteFuente[0][1] = big.getMoneda(txtRtf.getText());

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

    public void realizarNc() {

        if (instancias.getConfiguraciones().isFacturaElectronica()) {
            if (txtNit.getText().equals(Constantes.CLIENTE_POR_DEFECTO)) {
                ControladorAlertas.alert("No se puede realizar la NC a este cliente");
                return;
            }

            if (txtObservaciones.getText().equals("")) {
                ControladorAlertas.alert("Debe ingresar la observación de la nota credito");
                return;
            }
        }

        if (txtNombre.getText().equals("")) {
            ControladorAlertas.alertFail("Cargue una factura");
            txtFactura.requestFocus();
            return;
        }

        if (tblProductos.getRowCount() == 0 && txtValorEfectivo.getText().equals(this.simbolo + " 0")) {
            ControladorAlertas.alertFail("No hay producto ni valor en efectivo");
            txtValorEfectivo.requestFocus();
            return;
        }

        double v2 = new Double(big.getMoneda(txtTotal.getText().replace("Total: ", "")).toString());
        double v3 = new Double(big.getMoneda(txtTotalNc.getText()).toString());

        if (v2 > v3) {
            Object[][] nc = instancias.getSql().getDatosNc("FACT-" + txtFactura.getText());

            if (nc.length > 0) {
                ControladorAlertas.alert("Esta factura ya tiene nota creditos");
            } else {
                ControladorAlertas.alert("Valor mayor al de la factura");
            }

            return;
        }

        String dsPrefijo = "";
        if (instancias.getIdNC() != null) {
            dsPrefijo = instancias.getIdNC();
        }

        String factura = "NC-" + dsPrefijo + instancias.getSql().getNumConsecutivo("NC")[0];

        if (instancias.getConfiguraciones().isFacturaElectronica() && (Boolean) tblComprobantes.getValueAt(0, 2) == true) {
            boolean facturaElectronicaExitosa = false;
            ModeloContacto datosCliente = instancias.getSql().getDatosTercero(txtIdSistema.getText());
            ModeloFacturacionElectronica modeloFacturacionElectronica = crearModeloFacturacionEletronica(factura, datosCliente);

            try {
                facturaElectronicaExitosa = consumidorFacturacionElectronica.generarFacturacionElectronica(modeloFacturacionElectronica, false, false, true, false, factura);
            } catch (Exception ex) {
                System.err.println("Hubo un error al enviar el JSON de la factura electronica: " + ex);
            }

            if (!facturaElectronicaExitosa) {
                return;
            }
        }

        ModeloFactura nodoCaja = (ModeloFactura) new DaoDocumentos().obtenerPorFactura(DaoDocumentos.TIPOS_FACTURA, "FACT-" + txtFactura.getText());

        //PROCESO GUARDAR VENTA
        for (int i = 0; i < tblProductos.getRowCount(); i++) {
            Object vectVenta[] = {nodoCaja.getFactura() + " NC", tblProductos.getValueAt(i, 0).toString().replace("'", "//"),
                big.getMoneda((String) tblProductos.getValueAt(i, 2)).multiply(big.getBigDecimal("-1")), "-" + tblProductos.getValueAt(i, 12),
                big.getMoneda((String) tblProductos.getValueAt(i, 5)).multiply(big.getBigDecimal("-1")),
                big.getMoneda((String) tblProductos.getValueAt(i, 10)).multiply(big.getBigDecimal("-1")),
                big.getMoneda((String) tblProductos.getValueAt(i, 7)).multiply(big.getBigDecimal("-1")),
                big.getMoneda((String) tblProductos.getValueAt(i, 4)).multiply(big.getBigDecimal("-1")),
                "NC-" + lbNoNC.getText(), "0", "0", tblProductos.getValueAt(i, 1), tblProductos.getValueAt(i, 11),
                "-" + tblProductos.getValueAt(i, 3), "REALIZADO", big.getBigDecimal(tblProductos.getValueAt(i, 6)).toString(),
                "", big.getMoneda("0"), "", "", tblProductos.getValueAt(i, 15), tblProductos.getValueAt(i, 16),
                big.getBigDecimal(tblProductos.getValueAt(i, 8)).toString(), big.getMoneda((String) tblProductos.getValueAt(i, 9)).multiply(big.getBigDecimal("-1"))};

            ndNotasCredito nodoVent = metodos.llenarNotasCredito(vectVenta);

            if (!instancias.getSql().agregarNotasCredito(nodoVent)) {
                ControladorAlertas.alertFail("Error guardar la nota credito");
            }
        }

        if (!txtValorTotal.getText().equals(this.simbolo + " 0")) {
            ModeloProducto nodo = daoProducto.obtenerDatosProducto("EFECTIVO", Bodegas.predeterminada());
            boolean esImpoconsumo = esImpoconsumoEfectivo();
            BigDecimal impuesto = big.getMoneda(txtIvaEfectivo.getText()).multiply(big.getBigDecimal("-1"));
            String porcentaje = String.valueOf(porcentajeEfectivo());
            Object vectVenta[] = {
                nodoCaja.getFactura() + " NC", nodo.getIdSistema(),
                big.getMoneda(txtValorEfectivo.getText()).multiply(big.getBigDecimal("-1")), "-" + 1, big.getMoneda("0"),
                big.getMoneda(txtValorTotal.getText()).multiply(big.getBigDecimal("-1")),
                esImpoconsumo ? BigDecimal.ZERO : impuesto,
                big.getMoneda(txtValorEfectivo.getText()).multiply(big.getBigDecimal("-1")), "NC-" + lbNoNC.getText(),
                big.getBigDecimal("0"), "0", "EFECTIVO", "1", "1", "REALIZADO", esImpoconsumo ? "0" : porcentaje,
                "", big.getMoneda("0"), "", "", "", "", esImpoconsumo ? porcentaje : "0", esImpoconsumo ? impuesto : BigDecimal.ZERO
            };

            ndNotasCredito nodoVent = metodos.llenarNotasCredito(vectVenta);

            if (!instancias.getSql().agregarNotasCredito(nodoVent)) {
                ControladorAlertas.alertFail("Error al guardar efectivo NC");
            }
        }

        Object[] vector = {factura, nodoCaja.getCliente(), nodoCaja.getFactura(), big.getMoneda(txtTotal.getText().replace("Total: ", "")),
            big.getMoneda(txtTotal.getText().replace("Total: ", "")), false, instancias.getUsuario(), metodos.fechaConsulta(metodosGenerales.fecha()),
            txtVendedor.getText(), instancias.getTerminal(), nodoCaja.getResolucion(),
            rdReembolsarSi.isSelected(), metodosGenerales.hora(), txtBodega.getText(), txtObservaciones.getText()};

        ndNc nodo = metodos.llenarNc(vector);

        if (!instancias.getSql().agregarNc(nodo)) {
            ControladorAlertas.alertFail("Error al guardar la NC");
            return;
        }

        TipoDocumento tipoMovimiento = TipoDocumento.NOTA_CREDITO;
        String idBodega = Bodegas.predeterminada();
        List<MovimientoInventario> productos = generarListadoProductos(idBodega);
        ServicioInventario servicioInventario = new ServicioInventario(productos, new ArrayList<DetalleProducto>(), tipoMovimiento, "", idBodega, instancias.getUsuario(), null);

        try {
            servicioInventario.procesarMovimiento();
        } catch (SQLException ex) {
            Logger.getLogger(VistaInventarioInicial.class.getName()).log(Level.SEVERE, null, ex);
        }

        if (!instancias.getSql().aumentarConsecutivo("NC", Integer.parseInt((String) instancias.getSql().getNumConsecutivo("NC")[0]) + 1)) {
            ControladorAlertas.alertFail("Hubo un problema al guardar en el consecutivo de la nota credito");
        }

        //System.out.println("entonces ");
        lbNoNC.setText(dsPrefijo + (String) instancias.getSql().getNumConsecutivo("NC")[0]);
        ControladorAlertas.alertSuccess("Nota credito exitosa");
        String observaciones = txtObservaciones.getText();

        btnLimpiarActionPerformed(null);

        String infoEmpresa = metodosGenerales.convertToMultiline(instancias.getInformacionEmpresaReimpresion() + "" + nodo.getResolucion());
        GeneradorReporteNotaCredito generador = new GeneradorReporteNotaCredito(instancias);
        new Impresiones.Documentos.ServicioImpresionDocumentos().imprimir(Impresiones.Documentos.TipoDocumentoImpresion.NOTA_CREDITO,
                (copia, imprimirDirecto) -> generador.imprimirNotaCredito(factura, observaciones, infoEmpresa,
                        Impresiones.Documentos.ServicioImpresionDocumentos.etiquetaCopia(copia), imprimirDirecto));
        txtFactura.setText("");
    }

    private List<MovimientoInventario> generarListadoProductos(String idBodega) {

        List<MovimientoInventario> movimientos = new ArrayList<>();

        for (int i = 0; i < tblProductos.getRowCount(); i++) {
            ModeloProducto producto = daoProducto.obtenerDatosProducto(tblProductos.getValueAt(i, 0).toString(), idBodega);
            BigDecimal cantidad = Utilidades.convertirBigDecimal(tblProductos.getValueAt(i, 12).toString());
            String idDetalleProducto = obtenerValorTabla(i, 16);
            MovimientoInventario inventario = new MovimientoInventario(producto, cantidad, BigDecimal.ZERO, idDetalleProducto);
            movimientos.add(inventario);
        }

        return movimientos;
    }

    private String obtenerValorTabla(int row, int col) {
        Object value = tblProductos.getValueAt(row, col);
        return value != null ? value.toString() : "";
    }

    public void consultarMaestros() {
    }

    public void setVendedores(String[] Vendedores) {
        cmbVendedor.removeAllItems();
        for (String Vendedore : Vendedores) {
            cmbVendedor.addItem(Vendedore);
        }
    }

    public void cargarTotales() {

        int i;
        BigDecimal subtotal = big.getBigDecimal("0"), iva = big.getBigDecimal("0"), impuesto = big.getBigDecimal("0"), total = big.getBigDecimal("0"),
                descuentos = big.getBigDecimal("0"), impoconsumo = big.getBigDecimal("0");

        for (i = 0; i < tblProductos.getRowCount(); i++) {
            subtotal = subtotal.add(big.getMoneda(String.valueOf(tblProductos.getValueAt(i, 4))));
            descuentos = descuentos.add(big.getMoneda(String.valueOf(tblProductos.getValueAt(i, 5))));
            impoconsumo = impoconsumo.add(big.getMoneda(String.valueOf(tblProductos.getValueAt(i, 9))));
            iva = iva.add(big.getMoneda(String.valueOf(tblProductos.getValueAt(i, 7))));
            total = total.add(big.getMoneda(String.valueOf(tblProductos.getValueAt(i, 10))));
        }

        BigDecimal impuestoEfectivo = BigDecimal.ZERO;
        try {
            impuestoEfectivo = big.getMoneda(txtIvaEfectivo.getText());
        } catch (Exception e) {
        }

        subtotal = subtotal.add(big.getMoneda(txtValorEfectivo.getText()));
        total = total.add(big.getMoneda(txtValorTotal.getText()));
        if (esImpoconsumoEfectivo()) {
            impoconsumo = impoconsumo.add(impuestoEfectivo);
        } else {
            iva = iva.add(impuestoEfectivo);
        }

        if (this.porcentajeReteFuente.compareTo(BigDecimal.ZERO) > 0) {
            txtRtf.setText(big.setMonedaExacta(subtotal.multiply(this.porcentajeReteFuente).divide(big.getBigDecimal(100), 2, RoundingMode.HALF_UP)));
        }

        if (contieneReteIva) {
            txtRiva.setText(big.setMonedaExacta(iva.multiply(big.getBigDecimal(15)).divide(big.getBigDecimal(100), 2, RoundingMode.HALF_UP)));
        }

        txtSubTotal.setText(big.setMoneda(subtotal));
        txtTotalIva.setText(big.setMoneda(iva));
        txtTotalImpoconsumo.setText(big.setMoneda(impoconsumo));
        txtTotalDescuentos.setText(big.setMoneda(descuentos));
        txtTotal.setText("Total: " + big.setMoneda(total));
        BigDecimal unidades = BigDecimal.ZERO;
        for (int fila = 0; fila < tblProductos.getRowCount(); fila++) {
            unidades = unidades.add(big.getBigDecimal(String.valueOf(tblProductos.getValueAt(fila, 3)).replace(",", ".")));
        }
        txtCantProductos.setText(String.valueOf(tblProductos.getRowCount()));
        txtCantUnidades.setText(Utilidades.formatearCantidadVista(unidades));
        actualizarAlerta();
    }

    private String alertaValorNotaCredito() {
        if (txtNombre.getText().isEmpty()) {
            return "";
        }
        if (big.getMoneda(txtTotal.getText().replace("Total: ", "")).compareTo(big.getMoneda(txtTotalNc.getText())) <= 0) {
            return "";
        }
        Object[][] nc = instancias.getSql().getDatosNc("FACT-" + txtFactura.getText());
        return nc.length > 0 ? "El valor supera el restante de notas crédito de la factura" : "Valor mayor al de la factura";
    }

    private void actualizarAlerta() {
        String alerta = alertaValorNotaCredito();
        lbAlerta.setText(alerta.isEmpty() ? " " : alerta);
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private Vista.Estilos.Componentes.BotonAccion btnGuardar;
    private Vista.Estilos.Componentes.BotonAccion btnInformacionAdicional;
    private Vista.Estilos.Componentes.BotonAccion btnLimpiar;
    private javax.swing.ButtonGroup buttonGroup1;
    private Vista.Estilos.Componentes.CampoLista cmbConcepto;
    private Vista.Estilos.Componentes.CampoLista cmbListas;
    private Vista.Estilos.Componentes.CampoLista cmbPorcentajeIva;
    private Vista.Estilos.Componentes.CampoLista cmbTipoImpuesto;
    private Vista.Estilos.Componentes.CampoLista cmbVendedor;
    private Vista.Estilos.Componentes.Etiqueta jLabel3;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JPanel jPanel5;
    private Vista.Estilos.Componentes.PanelTarjeta jPanel6;
    private Vista.Estilos.Componentes.PanelTarjeta jPanel7;
    private javax.swing.JPopupMenu jPopupMenu1;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane12;
    private javax.swing.JLabel lbAlerta;
    private Vista.Estilos.Componentes.Etiqueta lbCargar;
    private Vista.Estilos.Componentes.Etiqueta lbCodigo;
    private Vista.Estilos.Componentes.Etiqueta lbCodigo1;
    private Vista.Estilos.Componentes.Etiqueta lbCodigo2;
    private Vista.Estilos.Componentes.Etiqueta lbCreditos;
    private Vista.Estilos.Componentes.Etiqueta lbDireccion1;
    private Vista.Estilos.Componentes.Etiqueta lbFacturaNo;
    private Vista.Estilos.Componentes.Etiqueta lbImpoconsumo;
    private Vista.Estilos.Componentes.Etiqueta lbIva;
    private Vista.Estilos.Componentes.Etiqueta lbNit;
    private Vista.Estilos.Componentes.Etiqueta lbNoNC;
    private Vista.Estilos.Componentes.Etiqueta lbObservaciones;
    private Vista.Estilos.Componentes.Etiqueta lbReteIva;
    private Vista.Estilos.Componentes.Etiqueta lbRtf;
    private Vista.Estilos.Componentes.Etiqueta lbSubtotal1;
    private Vista.Estilos.Componentes.Etiqueta lbTipoImpuesto;
    private Vista.Estilos.Componentes.Etiqueta lbTotalDescuento;
    private Vista.Estilos.Componentes.Etiqueta lbTotalDescuento1;
    private Vista.Estilos.Componentes.Etiqueta lbTotalDescuento2;
    private Vista.Estilos.Componentes.Etiqueta lbTotalPie;
    private Vista.Estilos.Componentes.Etiqueta lbVendedor;
    private Vista.Estilos.Componentes.Etiqueta lbVendedor1;
    private Vista.Estilos.Componentes.Etiqueta lbVendedor3;
    private javax.swing.JPanel pnlCantidades;
    private javax.swing.JPanel pnlDatosAdicionales;
    private javax.swing.JPanel pnlFormulario;
    private javax.swing.JPanel pnlInvisible;
    private javax.swing.JMenuItem popBorrar;
    private javax.swing.JRadioButton rdPos;
    private javax.swing.JRadioButton rdReembolsarNo;
    private javax.swing.JRadioButton rdReembolsarSi;
    private javax.swing.JScrollPane scrFormulario;
    private javax.swing.JScrollPane scrProductos;
    private javax.swing.JSeparator sepCliente;
    private javax.swing.JSeparator sepColumnas;
    private javax.swing.JSeparator sepTotalPie;
    private Vista.Estilos.Componentes.TablaEstilo tblComprobantes;
    private Vista.Estilos.Componentes.TablaEstilo tblProductos;
    private Vista.Estilos.Componentes.CampoTexto txtBodega;
    private Vista.Estilos.Componentes.CampoTexto txtBodega2;
    private Vista.Estilos.Componentes.Etiqueta txtCantProductos;
    private Vista.Estilos.Componentes.Etiqueta txtCantUnidades;
    private Vista.Estilos.Componentes.CampoTexto txtFactura;
    private Vista.Estilos.Componentes.CampoTexto txtIdSistema;
    private Vista.Estilos.Componentes.Etiqueta txtIva3;
    private Vista.Estilos.Componentes.CampoTexto txtIvaEfectivo;
    private Vista.Estilos.Componentes.CampoTexto txtNit;
    private Vista.Estilos.Componentes.CampoTexto txtNombre;
    private javax.swing.JTextArea txtObservaciones;
    private Vista.Estilos.Componentes.Etiqueta txtRiva;
    private Vista.Estilos.Componentes.Etiqueta txtRtf;
    private Vista.Estilos.Componentes.CampoTexto txtRtfPorc;
    private Vista.Estilos.Componentes.Etiqueta txtSubTotal;
    private Vista.Estilos.Componentes.Etiqueta txtTotal;
    private Vista.Estilos.Componentes.Etiqueta txtTotalDescuentos;
    private Vista.Estilos.Componentes.Etiqueta txtTotalImpoconsumo;
    private Vista.Estilos.Componentes.Etiqueta txtTotalIva;
    private Vista.Estilos.Componentes.CampoTexto txtTotalNc;
    private Vista.Estilos.Componentes.CampoTexto txtValorEfectivo;
    private Vista.Estilos.Componentes.CampoTexto txtValorTotal;
    private Vista.Estilos.Componentes.CampoTexto txtVendedor;
    // End of variables declaration//GEN-END:variables
}
