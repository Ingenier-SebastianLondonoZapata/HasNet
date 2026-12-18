package Vista.Tesoreria;

import Utilidades.DatosMaestra;
import Procesos.Compras.Servicio.ServicioAnulacionCompras;
import Consumidor.DocumentoSoporte.ConsumidorDocumentoSoporte;
import Controlador.Alertas.ControladorAlertas;
import Impresiones.ImpresionesEgresos.GeneradorReporteEgreso;
import Dao.Configuraciones.DaoResoluciones;
import Dao.Egresos.DaoEgresos;
import Enums.TipoDocumento;
import Modelo.DocumentoSoporte.Entrada.ModeloDocumentoSoporte;
import Modelo.DocumentosElectronicos.ModeloDescuentos;
import Modelo.DocumentosElectronicos.ModeloDetalleImpuestos;
import Modelo.DocumentosElectronicos.ModeloDetalleProductos;
import Modelo.Maestra.ModeloResolucion;
import Modelo.Egresos.ModeloEgreso;
import Modelo.Egresos.ModeloDetalleEgreso;
import clases.Instancias;
import Modelo.Contactos.ModeloContacto;
import Utilidades.Constantes;
import Utilidades.DocumentosElectronicos;
import Utilidades.Numeros;
import Utilidades.Utilidades;
import Validaciones.DocumentoSoporte.squemaDocumentoSoporte;
import Validaciones.Tesoreria.squemaEgresos;
import clases.big;
import clases.convertirNumeroALetras;
import clases.metodosGenerales;
import formularios.Tesoreria.buscEgresos;
import Vista.Contactos.VistaBuscadorContactos;
import java.awt.Dimension;
import java.awt.Event;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.TreeMap;
import javax.swing.JComponent;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import javax.swing.table.DefaultTableModel;

public class VistaGastos extends javax.swing.JInternalFrame {

    private static final String IMPUESTO_IVA = "IVA";
    private static final String IMPUESTO_IMPOCONSUMO = "IMPOCONSUMO";
    private String CODIGO_CONCEPTO_SELECCIONADO = "";
    private boolean recalculandoFila = false;

    private final DaoResoluciones daoResoluciones = new DaoResoluciones();
    private final DaoEgresos daoEgresos = new DaoEgresos();
    private static final int MAXIMO_OBSERVACIONES = 300;
    private String documentoSoporteEmitido;

    private final DocumentosElectronicos documentosElectronicos = new DocumentosElectronicos();
    private final ConsumidorDocumentoSoporte consumidorDocumentoSoporte = new ConsumidorDocumentoSoporte();
    private final squemaDocumentoSoporte squemaDocumentoSoporte = new squemaDocumentoSoporte();
    private final ControladorAlertas alertas = new ControladorAlertas();
    private final squemaEgresos squemaEgresos = new squemaEgresos();
    private ModeloContacto DATOS_CLIENTE_CARGADO = null;
    DefaultTableModel modeloTablaConceptos;

    metodosGenerales metodos = new metodosGenerales();
    private Instancias instancias;
    private Boolean mensaje = true;
    private JComponent Barra = ((javax.swing.plaf.basic.BasicInternalFrameUI) getUI()).getNorthPane();
    private Dimension dimBarra = null;
    private TreeMap<String, String[]> codigos;
    convertirNumeroALetras convertirNumeroALetras = new convertirNumeroALetras();
    String ingresoAsociado = "", tipoMovimiento = "", consecutivoBanco = "", simbolo = "";
    Boolean saltarPasos = false, cancelarEgreso = false;
    DecimalFormat df = new DecimalFormat("#.00");

    public String getConsecutivoBanco() {
        return consecutivoBanco;
    }

    public void setConsecutivoBanco(String consecutivoBanco) {
        this.consecutivoBanco = consecutivoBanco;
    }

    public String getIngresoAsociado() {
        return ingresoAsociado;
    }

    public void setIngresoAsociado(String ingresoAsociado) {
        this.ingresoAsociado = ingresoAsociado;
    }

    public Boolean getSaltarPasos() {
        return saltarPasos;
    }

    public void setSaltarPasos(Boolean saltarPasos) {
        this.saltarPasos = saltarPasos;
    }

    public Boolean getCancelarEgreso() {
        return cancelarEgreso;
    }

    public void setCancelarEgreso(Boolean cancelarEgreso) {
        this.cancelarEgreso = cancelarEgreso;
    }

    public VistaGastos() {

        initComponents();

        Vista.Estilos.TotalEnLetras.aplicar(txtTotal, lbTotalPie);
        codigos = new TreeMap();

        instancias = Instancias.getInstancias();

        simbolo = instancias.getSimbolo();
        txtCheque.setText(this.simbolo + " 0");
        txtBanco.setText(this.simbolo + " 0");
        txtTarjetaCredito.setText(this.simbolo + " 0");
        txtTransferencia.setText(this.simbolo + " 0");

        Barra = ((javax.swing.plaf.basic.BasicInternalFrameUI) getUI()).getNorthPane();
        dimBarra = Barra.getPreferredSize();
        Barra.setSize(0, 0);
        Barra.setPreferredSize(new Dimension(0, 0));
        setBorder(null);
        repaint();

        btnLimpiarActionPerformed(null);
        Object[][] codigos = instancias.getSql().getCodsEgresos();

        pnlFormulario.registerKeyboardAction(accion("guardar"), "guardar", KeyStroke.getKeyStroke(KeyEvent.VK_G, Event.CTRL_MASK), JComponent.WHEN_IN_FOCUSED_WINDOW);
        pnlFormulario.registerKeyboardAction(accion("limpiar"), "limpiar", KeyStroke.getKeyStroke(KeyEvent.VK_L, Event.CTRL_MASK), JComponent.WHEN_IN_FOCUSED_WINDOW);
        pnlFormulario.registerKeyboardAction(accion("proveedor"), "proveedor", KeyStroke.getKeyStroke(KeyEvent.VK_P, Event.CTRL_MASK), JComponent.WHEN_IN_FOCUSED_WINDOW);
        pnlFormulario.registerKeyboardAction(accion("terceros"), "terceros", KeyStroke.getKeyStroke(KeyEvent.VK_T, Event.CTRL_MASK), JComponent.WHEN_IN_FOCUSED_WINDOW);

        actualizarTablaConceptos();
        actualizarTablaResoluciones();
        establecerTipoImpresion();

        tapEgresos.setSelectedIndex(1);
        btnModificarConcepto.setVisible(false);
        btnInactivarConcepto.setVisible(false);

        pnlDatosAdicionales.setVisible(false);
        lbLetras5.setVisible(false);
        lbNoEgreso.setVisible(false);
        configurarColumnasImpuesto();
        txtTotal.addPropertyChangeListener("text", e -> lbTotalPie.setText("TOTAL " + txtTotal.getText()));
        lbTotalPie.setText("TOTAL " + txtTotal.getText());
        mostrarTextoCompletoAlPasarMouse(txtNombreCliente);
    }

    private void mostrarTextoCompletoAlPasarMouse(JTextField campo) {
        campo.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            @Override
            public void insertUpdate(javax.swing.event.DocumentEvent e) {
                actualizar();
            }

            @Override
            public void removeUpdate(javax.swing.event.DocumentEvent e) {
                actualizar();
            }

            @Override
            public void changedUpdate(javax.swing.event.DocumentEvent e) {
                actualizar();
            }

            private void actualizar() {
                String texto = campo.getText().trim();
                campo.setToolTipText(texto.isEmpty() ? null : texto);
            }
        });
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
//                    case "proveedor":
//                        if ((btnBuscTerceros1.isEnabled()) && (btnBuscTerceros1.isVisible())) {
//                            btnBuscTerceros1ActionPerformed(null);
//                        }
//                        break;
                    case "terceros":
                        if ((btnBuscTerceros.isEnabled()) && (btnBuscTerceros.isVisible())) {
                            btnBuscTercerosActionPerformed(null);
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

        grupoImpresion = new javax.swing.ButtonGroup();
        jPopupMenu1 = new javax.swing.JPopupMenu();
        popBorrar = new javax.swing.JMenuItem();
        tapEgresos = new javax.swing.JTabbedPane();
        jPanel4 = new javax.swing.JPanel();
        jScrollPane2 = new javax.swing.JScrollPane();
        tblConceptos = new Vista.Estilos.Componentes.TablaEstilo();
        jPanel5 = new Vista.Estilos.Componentes.PanelTarjeta();
        lbTelefono1 = new Vista.Estilos.Componentes.Etiqueta();
        lbTelefono2 = new Vista.Estilos.Componentes.Etiqueta();
        txtCodigoConcepto = new Vista.Estilos.Componentes.CampoTexto();
        txtDescripcionConcepto = new Vista.Estilos.Componentes.CampoTexto();
        lbTelefono3 = new Vista.Estilos.Componentes.Etiqueta();
        jPanel6 = new javax.swing.JPanel();
        btnInactivarConcepto = new Vista.Estilos.Componentes.BotonAccion();
        btnModificarConcepto = new Vista.Estilos.Componentes.BotonAccion();
        btnAgregarConcepto = new Vista.Estilos.Componentes.BotonAccion();
        btnNuevoConcepto = new Vista.Estilos.Componentes.BotonAccion();
        scrFormulario = new javax.swing.JScrollPane();
        pnlFormulario = new javax.swing.JPanel();
        pnlDatosAdicionales = new javax.swing.JPanel();
        txtTelefono = new Vista.Estilos.Componentes.CampoTexto();
        lbTelefono = new Vista.Estilos.Componentes.Etiqueta();
        lbRazon = new Vista.Estilos.Componentes.Etiqueta();
        lbNit = new Vista.Estilos.Componentes.Etiqueta();
        txtNombreCliente = new Vista.Estilos.Componentes.CampoTexto();
        txtIdCliente = new Vista.Estilos.Componentes.CampoTexto();
        btnBuscTerceros = new Vista.Estilos.Componentes.BotonAccion();
        lbLetras2 = new Vista.Estilos.Componentes.Etiqueta();
        txtTotal = new Vista.Estilos.Componentes.Etiqueta();
        lbLetras9 = new Vista.Estilos.Componentes.Etiqueta();
        txtSubTotal = new Vista.Estilos.Componentes.Etiqueta();
        lbLetras1 = new Vista.Estilos.Componentes.Etiqueta();
        lbAyudaTipoGasto = new Vista.Estilos.Componentes.Etiqueta();
        cmbTipoEgreso = new Vista.Estilos.Componentes.CampoLista();
        jSeparator1 = new javax.swing.JSeparator();
        lbObservaciones = new Vista.Estilos.Componentes.Etiqueta();
        lbCaracteres = new Vista.Estilos.Componentes.Etiqueta();
        scrObservaciones = new javax.swing.JScrollPane();
        txtObservaciones = new javax.swing.JTextArea();
        jSeparator2 = new javax.swing.JSeparator();
        jtblComprobantes = new javax.swing.JScrollPane();
        tblComprobantes = new Vista.Estilos.Componentes.TablaEstilo();
        lbLetras3 = new Vista.Estilos.Componentes.Etiqueta();
        txtIVA = new Vista.Estilos.Componentes.Etiqueta();
        lbImpoconsumo = new Vista.Estilos.Componentes.Etiqueta();
        txtImpoconsumo = new Vista.Estilos.Componentes.Etiqueta();
        pnlMediosPago = new Vista.Estilos.Componentes.PanelTarjeta();
        lbEfectivo = new Vista.Estilos.Componentes.Etiqueta();
        txtEfectivo = new Vista.Estilos.Componentes.CampoTexto();
        lbCheque = new Vista.Estilos.Componentes.Etiqueta();
        txtCheque = new Vista.Estilos.Componentes.CampoTexto();
        lbBanco = new Vista.Estilos.Componentes.Etiqueta();
        txtBanco = new Vista.Estilos.Componentes.CampoTexto();
        lbTarjetaCredito = new Vista.Estilos.Componentes.Etiqueta();
        txtTarjetaCredito = new Vista.Estilos.Componentes.CampoTexto();
        lbTransferencia = new Vista.Estilos.Componentes.Etiqueta();
        txtTransferencia = new Vista.Estilos.Componentes.CampoTexto();
        pnlTiposImpresion = new Vista.Estilos.Componentes.PanelTarjeta();
        rdPos = new javax.swing.JRadioButton();
        rdCarta = new javax.swing.JRadioButton();
        rdMediaCarta = new javax.swing.JRadioButton();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblEgresos = new Vista.Estilos.Componentes.TablaEstilo();
        jPanel1 = new javax.swing.JPanel();
        lbLetras8 = new Vista.Estilos.Componentes.Etiqueta();
        txtCodigo = new Vista.Estilos.Componentes.CampoTexto();
        btnBusProd = new Vista.Estilos.Componentes.BotonAccion();
        jPanel2 = new javax.swing.JPanel();
        btnGuardar = new Vista.Estilos.Componentes.BotonAccion();
        btnLimpiar = new Vista.Estilos.Componentes.BotonAccion();
        btnInformacionAdicional = new Vista.Estilos.Componentes.BotonAccion();
        lbTotalPie = new Vista.Estilos.Componentes.Etiqueta();
        lbLetras5 = new Vista.Estilos.Componentes.Etiqueta();
        lbNoEgreso = new Vista.Estilos.Componentes.Etiqueta();

        popBorrar.setFont(new java.awt.Font("Arial", 1, 14)); // NOI18N
        popBorrar.setIcon(new javax.swing.ImageIcon(getClass().getResource("/imagenes/comun/eliminar-cancelar-icono-4935-16.png"))); // NOI18N
        popBorrar.setText("Borrar");
        popBorrar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                popBorrarActionPerformed(evt);
            }
        });
        jPopupMenu1.add(popBorrar);

        setTitle("Egreso");

        jPanel4.setBackground(new java.awt.Color(255, 255, 255));

        tblConceptos.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Codigo", "Concepto", "Codigo Interno", "Estado"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tblConceptos.setFont(new java.awt.Font("Arial", 0, 18)); // NOI18N
        tblConceptos.setRowHeight(24);
        tblConceptos.getTableHeader().setReorderingAllowed(false);
        tblConceptos.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tblConceptosMouseClicked(evt);
            }
        });
        jScrollPane2.setViewportView(tblConceptos);

        lbTelefono1.setText("Descripción:");
        lbTelefono1.setFont(new java.awt.Font("Arial", 0, 17)); // NOI18N

        lbTelefono2.setText("Codigo:");
        lbTelefono2.setFont(new java.awt.Font("Arial", 0, 17)); // NOI18N

        txtCodigoConcepto.setFont(new java.awt.Font("Arial", 0, 18)); // NOI18N
        txtCodigoConcepto.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtCodigoConceptoKeyReleased(evt);
            }
        });

        txtDescripcionConcepto.setFont(new java.awt.Font("Arial", 0, 18)); // NOI18N
        txtDescripcionConcepto.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyTyped(java.awt.event.KeyEvent evt) {
                txtDescripcionConceptoKeyTyped(evt);
            }
        });

        lbTelefono3.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        lbTelefono3.setText("Crear un nuevo concepto");
        lbTelefono3.setFont(new java.awt.Font("Arial", 1, 20)); // NOI18N

        jPanel6.setBackground(new java.awt.Color(255, 255, 255));

        btnInactivarConcepto.setText("INACTIVAR");
        btnInactivarConcepto.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnInactivarConceptoActionPerformed(evt);
            }
        });

        btnModificarConcepto.setText("MODIFICAR");
        btnModificarConcepto.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnModificarConceptoActionPerformed(evt);
            }
        });

        btnAgregarConcepto.setText("GUARDAR");
        btnAgregarConcepto.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnAgregarConceptoActionPerformed(evt);
            }
        });

        btnNuevoConcepto.setText("NUEVO");
        btnNuevoConcepto.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnNuevoConceptoActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel6Layout = new javax.swing.GroupLayout(jPanel6);
        jPanel6.setLayout(jPanel6Layout);
        jPanel6Layout.setHorizontalGroup(
            jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel6Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(btnNuevoConcepto, javax.swing.GroupLayout.PREFERRED_SIZE, 140, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(btnInactivarConcepto, javax.swing.GroupLayout.PREFERRED_SIZE, 140, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(btnModificarConcepto, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(btnAgregarConcepto, javax.swing.GroupLayout.PREFERRED_SIZE, 140, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel6Layout.setVerticalGroup(
            jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel6Layout.createSequentialGroup()
                .addGap(0, 0, 0)
                .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(btnModificarConcepto, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(btnInactivarConcepto, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(btnAgregarConcepto, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnNuevoConcepto, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(0, 0, 0))
        );

        javax.swing.GroupLayout jPanel5Layout = new javax.swing.GroupLayout(jPanel5);
        jPanel5.setLayout(jPanel5Layout);
        jPanel5Layout.setHorizontalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel5Layout.createSequentialGroup()
                .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(jPanel6, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(jPanel5Layout.createSequentialGroup()
                        .addGap(10, 10, 10)
                        .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(lbTelefono3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addGroup(jPanel5Layout.createSequentialGroup()
                                .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                    .addComponent(txtCodigoConcepto, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                    .addComponent(lbTelefono2, javax.swing.GroupLayout.DEFAULT_SIZE, 405, Short.MAX_VALUE))
                                .addGap(11, 11, 11)
                                .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(txtDescripcionConcepto, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                    .addComponent(lbTelefono1, javax.swing.GroupLayout.DEFAULT_SIZE, 670, Short.MAX_VALUE))))))
                .addContainerGap())
        );
        jPanel5Layout.setVerticalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel5Layout.createSequentialGroup()
                .addGap(10, 10, 10)
                .addComponent(lbTelefono3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 10, Short.MAX_VALUE)
                .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(lbTelefono2, javax.swing.GroupLayout.DEFAULT_SIZE, 30, Short.MAX_VALUE)
                    .addComponent(lbTelefono1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(0, 0, 0)
                .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txtCodigoConcepto, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtDescripcionConcepto, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jPanel6, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
        );

        javax.swing.GroupLayout jPanel4Layout = new javax.swing.GroupLayout(jPanel4);
        jPanel4.setLayout(jPanel4Layout);
        jPanel4Layout.setHorizontalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addGap(10, 10, 10)
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jScrollPane2, javax.swing.GroupLayout.DEFAULT_SIZE, 1112, Short.MAX_VALUE)
                    .addComponent(jPanel5, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap())
        );
        jPanel4Layout.setVerticalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jPanel5, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane2, javax.swing.GroupLayout.DEFAULT_SIZE, 645, Short.MAX_VALUE)
                .addGap(15, 15, 15))
        );

        tapEgresos.addTab("Conceptos egreso", jPanel4);

        pnlFormulario.setBackground(new java.awt.Color(255, 255, 255));

        pnlDatosAdicionales.setBackground(new java.awt.Color(255, 255, 255));

        txtTelefono.setDisabledTextColor(new java.awt.Color(0, 0, 0));
        txtTelefono.setEnabled(false);
        txtTelefono.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        txtTelefono.setName("Teléfono"); // NOI18N
        txtTelefono.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtTelefonoKeyReleased(evt);
            }
            public void keyTyped(java.awt.event.KeyEvent evt) {
                txtTelefonoKeyTyped(evt);
            }
        });

        lbTelefono.setText("Teléfono:");
        lbTelefono.setFont(new java.awt.Font("Arial", 0, 16)); // NOI18N

        lbRazon.setText("Razón social:");
        lbRazon.setFont(new java.awt.Font("Arial", 0, 16)); // NOI18N

        lbNit.setText("CC ó Nit:");
        lbNit.setFont(new java.awt.Font("Arial", 0, 16)); // NOI18N
        lbNit.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                lbNitKeyReleased(evt);
            }
        });

        txtNombreCliente.setDisabledTextColor(new java.awt.Color(0, 0, 0));
        txtNombreCliente.setEnabled(false);
        txtNombreCliente.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        txtNombreCliente.setName("Razón social"); // NOI18N
        txtNombreCliente.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtNombreClienteKeyReleased(evt);
            }
        });

        txtIdCliente.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        txtIdCliente.setName("CC/NIT"); // NOI18N
        txtIdCliente.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtIdClienteKeyReleased(evt);
            }
            public void keyTyped(java.awt.event.KeyEvent evt) {
                txtIdClienteKeyTyped(evt);
            }
        });

        btnBuscTerceros.setIcon(new javax.swing.ImageIcon(getClass().getResource("/imagenes/comun/buscar1.png"))); // NOI18N
        btnBuscTerceros.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnBuscTercerosActionPerformed(evt);
            }
        });

        lbLetras2.setBackground(new java.awt.Color(255, 255, 255));
        lbLetras2.setText("Total:");
        lbLetras2.setFont(new java.awt.Font("Arial", 1, 22)); // NOI18N
        lbLetras2.setOpaque(true);

        txtTotal.setBackground(new java.awt.Color(255, 255, 255));
        txtTotal.setText("0");
        txtTotal.setFont(new java.awt.Font("Arial", 1, 22)); // NOI18N
        txtTotal.setOpaque(true);

        lbLetras9.setBackground(new java.awt.Color(255, 255, 255));
        lbLetras9.setText("Subtotal:");
        lbLetras9.setFont(new java.awt.Font("Arial", 0, 16)); // NOI18N
        lbLetras9.setOpaque(true);

        txtSubTotal.setBackground(new java.awt.Color(255, 255, 255));
        txtSubTotal.setText("0");
        txtSubTotal.setFont(new java.awt.Font("Arial", 0, 16)); // NOI18N
        txtSubTotal.setOpaque(true);

        lbLetras1.setBackground(new java.awt.Color(255, 255, 255));
        lbLetras1.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        lbLetras1.setText("Tipo de gasto:");
        lbLetras1.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        lbLetras1.setOpaque(true);

        lbAyudaTipoGasto.setForeground(new java.awt.Color(52, 152, 219));
        lbAyudaTipoGasto.setIcon(new Vista.Estilos.IconoAccion(Vista.Estilos.IconoAccion.Tipo.AYUDA, new java.awt.Color(52, 152, 219)));
        lbAyudaTipoGasto.setText("¿Cuál elijo?");
        lbAyudaTipoGasto.setToolTipText("<html><b>LOCAL:</b> gasto visible en el cuadre de caja.<br><b>GENERAL:</b> gasto no visible en el cuadre de caja.</html>");
        lbAyudaTipoGasto.setFont(new java.awt.Font("Arial", 0, 12)); // NOI18N
        lbAyudaTipoGasto.setHorizontalTextPosition(javax.swing.SwingConstants.LEADING);

        cmbTipoEgreso.setModel(new javax.swing.DefaultComboBoxModel(new String[] { " ", "LOCAL", "GENERAL" }));
        cmbTipoEgreso.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        cmbTipoEgreso.setName("Tipo"); // NOI18N

        jSeparator1.setForeground(new java.awt.Color(221, 226, 232));

        lbObservaciones.setText("Observaciones");
        lbObservaciones.setFont(new java.awt.Font("Arial", 0, 16)); // NOI18N

        lbCaracteres.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        lbCaracteres.setText("300");
        lbCaracteres.setFont(new java.awt.Font("Arial", 0, 16)); // NOI18N

        txtObservaciones.setColumns(20);
        txtObservaciones.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        txtObservaciones.setLineWrap(true);
        txtObservaciones.setRows(2);
        txtObservaciones.setWrapStyleWord(true);
        txtObservaciones.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtObservacionesKeyReleased(evt);
            }
        });
        scrObservaciones.setViewportView(txtObservaciones);

        jSeparator2.setForeground(new java.awt.Color(221, 226, 232));
        jSeparator2.setOrientation(javax.swing.SwingConstants.VERTICAL);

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

        lbLetras3.setBackground(new java.awt.Color(255, 255, 255));
        lbLetras3.setText("IVA:");
        lbLetras3.setFont(new java.awt.Font("Arial", 0, 16)); // NOI18N
        lbLetras3.setOpaque(true);

        txtIVA.setBackground(new java.awt.Color(255, 255, 255));
        txtIVA.setText("0");
        txtIVA.setFont(new java.awt.Font("Arial", 0, 16)); // NOI18N
        txtIVA.setOpaque(true);

        lbImpoconsumo.setBackground(new java.awt.Color(255, 255, 255));
        lbImpoconsumo.setText("Impoconsumo:");
        lbImpoconsumo.setFont(new java.awt.Font("Arial", 0, 16)); // NOI18N
        lbImpoconsumo.setOpaque(true);

        txtImpoconsumo.setBackground(new java.awt.Color(255, 255, 255));
        txtImpoconsumo.setText("0");
        txtImpoconsumo.setFont(new java.awt.Font("Arial", 0, 16)); // NOI18N
        txtImpoconsumo.setOpaque(true);

        pnlMediosPago.setTitulo("Medios de pago");

        lbEfectivo.setBackground(new java.awt.Color(255, 255, 255));
        lbEfectivo.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        lbEfectivo.setText("Efectivo:");
        lbEfectivo.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        lbEfectivo.setOpaque(true);

        txtEfectivo.setEditable(false);
        txtEfectivo.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        txtEfectivo.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtEfectivoActionPerformed(evt);
            }
        });

        lbCheque.setBackground(new java.awt.Color(255, 255, 255));
        lbCheque.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        lbCheque.setText("Cheque:");
        lbCheque.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        lbCheque.setOpaque(true);

        txtCheque.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        txtCheque.setName("Cheque"); // NOI18N
        txtCheque.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtChequeActionPerformed(evt);
            }
        });
        txtCheque.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtChequeKeyReleased(evt);
            }
            public void keyTyped(java.awt.event.KeyEvent evt) {
                txtChequeKeyTyped(evt);
            }
        });

        lbBanco.setBackground(new java.awt.Color(255, 255, 255));
        lbBanco.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        lbBanco.setText("Tarjeta débito:");
        lbBanco.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        lbBanco.setOpaque(true);

        txtBanco.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        txtBanco.setName("Banco"); // NOI18N
        txtBanco.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtBancoKeyReleased(evt);
            }
            public void keyTyped(java.awt.event.KeyEvent evt) {
                txtBancoKeyTyped(evt);
            }
        });

        lbTarjetaCredito.setBackground(new java.awt.Color(255, 255, 255));
        lbTarjetaCredito.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        lbTarjetaCredito.setText("Tarjeta crédito:");
        lbTarjetaCredito.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        lbTarjetaCredito.setOpaque(true);

        txtTarjetaCredito.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        txtTarjetaCredito.setName("TarjetaCredito"); // NOI18N
        txtTarjetaCredito.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtTarjetaCreditoKeyReleased(evt);
            }
            public void keyTyped(java.awt.event.KeyEvent evt) {
                txtTarjetaCreditoKeyTyped(evt);
            }
        });

        lbTransferencia.setBackground(new java.awt.Color(255, 255, 255));
        lbTransferencia.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        lbTransferencia.setText("Transferencia:");
        lbTransferencia.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        lbTransferencia.setOpaque(true);

        txtTransferencia.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        txtTransferencia.setName("Transferencia"); // NOI18N
        txtTransferencia.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtTransferenciaKeyReleased(evt);
            }
            public void keyTyped(java.awt.event.KeyEvent evt) {
                txtTransferenciaKeyTyped(evt);
            }
        });

        javax.swing.GroupLayout pnlMediosPagoLayout = new javax.swing.GroupLayout(pnlMediosPago);
        pnlMediosPago.setLayout(pnlMediosPagoLayout);
        pnlMediosPagoLayout.setHorizontalGroup(
            pnlMediosPagoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlMediosPagoLayout.createSequentialGroup()
                .addGap(10, 10, 10)
                .addGroup(pnlMediosPagoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(lbEfectivo)
                    .addComponent(lbCheque)
                    .addComponent(lbBanco)
                    .addComponent(lbTarjetaCredito)
                    .addComponent(lbTransferencia))
                .addGap(10, 10, 10)
                .addGroup(pnlMediosPagoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(txtEfectivo, javax.swing.GroupLayout.DEFAULT_SIZE, 147, Short.MAX_VALUE)
                    .addComponent(txtCheque, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(txtBanco, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(txtTarjetaCredito, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(txtTransferencia, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(10, 10, 10))
        );
        pnlMediosPagoLayout.setVerticalGroup(
            pnlMediosPagoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlMediosPagoLayout.createSequentialGroup()
                .addGap(4, 4, 4)
                .addGroup(pnlMediosPagoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                    .addComponent(lbEfectivo)
                    .addComponent(txtEfectivo, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(3, 3, 3)
                .addGroup(pnlMediosPagoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                    .addComponent(lbCheque)
                    .addComponent(txtCheque, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(3, 3, 3)
                .addGroup(pnlMediosPagoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                    .addComponent(lbBanco)
                    .addComponent(txtBanco, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(3, 3, 3)
                .addGroup(pnlMediosPagoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                    .addComponent(lbTarjetaCredito)
                    .addComponent(txtTarjetaCredito, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(3, 3, 3)
                .addGroup(pnlMediosPagoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                    .addComponent(lbTransferencia)
                    .addComponent(txtTransferencia, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(8, 8, 8))
        );

        pnlTiposImpresion.setTitulo("Tipos de impresión");

        rdPos.setBackground(new java.awt.Color(255, 255, 255));
        grupoImpresion.add(rdPos);
        rdPos.setFont(new java.awt.Font("Arial", 0, 12)); // NOI18N
        rdPos.setText("POS");

        rdCarta.setBackground(new java.awt.Color(255, 255, 255));
        grupoImpresion.add(rdCarta);
        rdCarta.setFont(new java.awt.Font("Arial", 0, 12)); // NOI18N
        rdCarta.setText("CARTA");

        rdMediaCarta.setBackground(new java.awt.Color(255, 255, 255));
        grupoImpresion.add(rdMediaCarta);
        rdMediaCarta.setFont(new java.awt.Font("Arial", 0, 12)); // NOI18N
        rdMediaCarta.setText("1/2 CARTA");

        javax.swing.GroupLayout pnlTiposImpresionLayout = new javax.swing.GroupLayout(pnlTiposImpresion);
        pnlTiposImpresion.setLayout(pnlTiposImpresionLayout);
        pnlTiposImpresionLayout.setHorizontalGroup(
            pnlTiposImpresionLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlTiposImpresionLayout.createSequentialGroup()
                .addGap(10, 10, 10)
                .addComponent(rdPos)
                .addGap(15, 15, 15)
                .addComponent(rdCarta)
                .addGap(15, 15, 15)
                .addComponent(rdMediaCarta)
                .addGap(10, 10, 10))
        );
        pnlTiposImpresionLayout.setVerticalGroup(
            pnlTiposImpresionLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlTiposImpresionLayout.createSequentialGroup()
                .addGap(2, 2, 2)
                .addGroup(pnlTiposImpresionLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(rdPos)
                    .addComponent(rdCarta)
                    .addComponent(rdMediaCarta))
                .addGap(6, 6, 6))
        );

        javax.swing.GroupLayout pnlDatosAdicionalesLayout = new javax.swing.GroupLayout(pnlDatosAdicionales);
        pnlDatosAdicionales.setLayout(pnlDatosAdicionalesLayout);
        pnlDatosAdicionalesLayout.setHorizontalGroup(
            pnlDatosAdicionalesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlDatosAdicionalesLayout.createSequentialGroup()
                .addGroup(pnlDatosAdicionalesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(pnlDatosAdicionalesLayout.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(lbLetras1)
                        .addGap(6, 6, 6)
                        .addComponent(lbAyudaTipoGasto)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED))
                    .addGroup(pnlDatosAdicionalesLayout.createSequentialGroup()
                        .addGroup(pnlDatosAdicionalesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                            .addGroup(javax.swing.GroupLayout.Alignment.LEADING, pnlDatosAdicionalesLayout.createSequentialGroup()
                                .addContainerGap()
                                .addComponent(cmbTipoEgreso, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                            .addGroup(pnlDatosAdicionalesLayout.createSequentialGroup()
                                .addGap(10, 10, 10)
                                .addGroup(pnlDatosAdicionalesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                    .addGroup(pnlDatosAdicionalesLayout.createSequentialGroup()
                                        .addGroup(pnlDatosAdicionalesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                            .addComponent(lbNit)
                                            .addComponent(lbRazon)
                                            .addComponent(lbTelefono))
                                        .addGap(10, 10, 10)
                                        .addGroup(pnlDatosAdicionalesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                            .addGroup(pnlDatosAdicionalesLayout.createSequentialGroup()
                                                .addComponent(txtIdCliente, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                                .addGap(0, 0, 0)
                                                .addComponent(btnBuscTerceros, javax.swing.GroupLayout.PREFERRED_SIZE, 42, javax.swing.GroupLayout.PREFERRED_SIZE))
                                            .addComponent(txtTelefono, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                            .addGroup(pnlDatosAdicionalesLayout.createSequentialGroup()
                                                .addComponent(txtNombreCliente, javax.swing.GroupLayout.PREFERRED_SIZE, 240, javax.swing.GroupLayout.PREFERRED_SIZE)
                                                .addGap(0, 0, Short.MAX_VALUE))))
                                    .addComponent(jSeparator1)
                                    .addComponent(jtblComprobantes, javax.swing.GroupLayout.PREFERRED_SIZE, 0, Short.MAX_VALUE)
                                    .addGroup(pnlDatosAdicionalesLayout.createSequentialGroup()
                                        .addComponent(lbObservaciones, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                        .addComponent(lbCaracteres, javax.swing.GroupLayout.PREFERRED_SIZE, 27, javax.swing.GroupLayout.PREFERRED_SIZE))
                                    .addComponent(scrObservaciones))))
                        .addGap(18, 18, 18)))
                .addComponent(jSeparator2, javax.swing.GroupLayout.PREFERRED_SIZE, 2, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addGroup(pnlDatosAdicionalesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(pnlDatosAdicionalesLayout.createSequentialGroup()
                        .addComponent(lbLetras2)
                        .addGap(8, 8, 8)
                        .addComponent(txtTotal, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addGroup(pnlDatosAdicionalesLayout.createSequentialGroup()
                        .addGroup(pnlDatosAdicionalesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(lbLetras9)
                            .addComponent(lbLetras3)
                            .addComponent(lbImpoconsumo))
                        .addGap(15, 15, 15)
                        .addGroup(pnlDatosAdicionalesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(txtSubTotal, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(txtIVA, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(txtImpoconsumo, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
                    .addComponent(pnlMediosPago, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(pnlTiposImpresion, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(20, 20, 20))
        );
        pnlDatosAdicionalesLayout.setVerticalGroup(
            pnlDatosAdicionalesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlDatosAdicionalesLayout.createSequentialGroup()
                .addGap(5, 5, 5)
                .addGroup(pnlDatosAdicionalesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(pnlDatosAdicionalesLayout.createSequentialGroup()
                        .addGroup(pnlDatosAdicionalesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                            .addComponent(lbNit)
                            .addComponent(txtIdCliente, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(btnBuscTerceros, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(3, 3, 3)
                        .addGroup(pnlDatosAdicionalesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                            .addComponent(lbRazon)
                            .addComponent(txtNombreCliente, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(3, 3, 3)
                        .addGroup(pnlDatosAdicionalesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                            .addComponent(lbTelefono)
                            .addComponent(txtTelefono, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(8, 8, 8)
                        .addComponent(jSeparator1, javax.swing.GroupLayout.PREFERRED_SIZE, 3, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(8, 8, 8)
                        .addComponent(jtblComprobantes, javax.swing.GroupLayout.PREFERRED_SIZE, 104, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(10, 10, 10)
                        .addGroup(pnlDatosAdicionalesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                            .addComponent(lbLetras1)
                            .addComponent(lbAyudaTipoGasto))
                        .addGap(3, 3, 3)
                        .addComponent(cmbTipoEgreso, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(15, 15, 15)
                        .addGroup(pnlDatosAdicionalesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(lbObservaciones, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(lbCaracteres, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(2, 2, 2)
                        .addComponent(scrObservaciones, javax.swing.GroupLayout.PREFERRED_SIZE, 67, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(jSeparator2)
                    .addGroup(pnlDatosAdicionalesLayout.createSequentialGroup()
                        .addComponent(pnlMediosPago, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(10, 10, 10)
                        .addComponent(pnlTiposImpresion, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(14, 14, 14)
                        .addGroup(pnlDatosAdicionalesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                            .addComponent(lbLetras2)
                            .addComponent(txtTotal, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(6, 6, 6)
                        .addGroup(pnlDatosAdicionalesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                            .addComponent(lbLetras9)
                            .addComponent(txtSubTotal, javax.swing.GroupLayout.PREFERRED_SIZE, 22, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(2, 2, 2)
                        .addGroup(pnlDatosAdicionalesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                            .addComponent(lbLetras3)
                            .addComponent(txtIVA, javax.swing.GroupLayout.PREFERRED_SIZE, 22, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(2, 2, 2)
                        .addGroup(pnlDatosAdicionalesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                            .addComponent(lbImpoconsumo)
                            .addComponent(txtImpoconsumo, javax.swing.GroupLayout.PREFERRED_SIZE, 22, javax.swing.GroupLayout.PREFERRED_SIZE))))
                .addGap(15, 15, 15))
        );

        tblEgresos.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "CODIGO", "CONCEPTO", "DESCRIPCIÓN", "SUBTOTAL", "TIPO IMP.", "% IMP.", "IMPUESTO", "TOTAL", "FACTURA", "CODIGOINTERNO"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, true, true, true, true, false, false, true, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tblEgresos.setComponentPopupMenu(jPopupMenu1);
        tblEgresos.setFont(new java.awt.Font("Arial", 0, 16)); // NOI18N
        tblEgresos.setRowHeight(24);
        tblEgresos.getTableHeader().setReorderingAllowed(false);
        tblEgresos.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseExited(java.awt.event.MouseEvent evt) {
                tblEgresosMouseExited(evt);
            }
            public void mouseReleased(java.awt.event.MouseEvent evt) {
                tblEgresosMouseReleased(evt);
            }
        });
        tblEgresos.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                tblEgresosKeyReleased(evt);
            }
            public void keyTyped(java.awt.event.KeyEvent evt) {
                tblEgresosKeyTyped(evt);
            }
        });
        jScrollPane1.setViewportView(tblEgresos);
        if (tblEgresos.getColumnModel().getColumnCount() > 0) {
            tblEgresos.getColumnModel().getColumn(0).setMinWidth(0);
            tblEgresos.getColumnModel().getColumn(0).setPreferredWidth(0);
            tblEgresos.getColumnModel().getColumn(0).setMaxWidth(0);
            tblEgresos.getColumnModel().getColumn(3).setMinWidth(100);
            tblEgresos.getColumnModel().getColumn(3).setPreferredWidth(130);
            tblEgresos.getColumnModel().getColumn(3).setMaxWidth(150);
            tblEgresos.getColumnModel().getColumn(4).setMinWidth(120);
            tblEgresos.getColumnModel().getColumn(4).setPreferredWidth(140);
            tblEgresos.getColumnModel().getColumn(4).setMaxWidth(160);
            tblEgresos.getColumnModel().getColumn(5).setMinWidth(75);
            tblEgresos.getColumnModel().getColumn(5).setPreferredWidth(75);
            tblEgresos.getColumnModel().getColumn(5).setMaxWidth(75);
            tblEgresos.getColumnModel().getColumn(6).setMinWidth(100);
            tblEgresos.getColumnModel().getColumn(6).setPreferredWidth(120);
            tblEgresos.getColumnModel().getColumn(6).setMaxWidth(120);
            tblEgresos.getColumnModel().getColumn(7).setMinWidth(100);
            tblEgresos.getColumnModel().getColumn(7).setPreferredWidth(130);
            tblEgresos.getColumnModel().getColumn(7).setMaxWidth(150);
            tblEgresos.getColumnModel().getColumn(8).setMinWidth(75);
            tblEgresos.getColumnModel().getColumn(8).setPreferredWidth(100);
            tblEgresos.getColumnModel().getColumn(8).setMaxWidth(125);
            tblEgresos.getColumnModel().getColumn(9).setMinWidth(0);
            tblEgresos.getColumnModel().getColumn(9).setPreferredWidth(0);
            tblEgresos.getColumnModel().getColumn(9).setMaxWidth(0);
        }

        jPanel1.setBackground(new java.awt.Color(255, 255, 255));

        lbLetras8.setBackground(new java.awt.Color(255, 255, 255));
        lbLetras8.setText("Concepto:");
        lbLetras8.setFont(new java.awt.Font("Arial", 1, 14)); // NOI18N
        lbLetras8.setOpaque(true);

        txtCodigo.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        txtCodigo.setName("combo"); // NOI18N
        txtCodigo.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusGained(java.awt.event.FocusEvent evt) {
                txtCodigoFocusGained(evt);
            }
        });
        txtCodigo.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtCodigoActionPerformed(evt);
            }
        });
        txtCodigo.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                txtCodigoKeyPressed(evt);
            }
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtCodigoKeyReleased(evt);
            }
        });

        btnBusProd.setIcon(new javax.swing.ImageIcon(getClass().getResource("/imagenes/comun/buscar1.png"))); // NOI18N
        btnBusProd.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnBusProdActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addComponent(lbLetras8, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(txtCodigo, javax.swing.GroupLayout.PREFERRED_SIZE, 290, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, 0)
                .addComponent(btnBusProd, javax.swing.GroupLayout.PREFERRED_SIZE, 58, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(690, Short.MAX_VALUE))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(5, 5, 5)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lbLetras8, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(txtCodigo, javax.swing.GroupLayout.DEFAULT_SIZE, 34, Short.MAX_VALUE)
                    .addComponent(btnBusProd, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
        );

        jPanel2.setBackground(new java.awt.Color(255, 255, 255));

        btnGuardar.setText("GUARDAR  ");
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

        lbTotalPie.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        lbTotalPie.setText("TOTAL $0");
        lbTotalPie.setFont(new java.awt.Font("Arial", 1, 22)); // NOI18N

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addComponent(btnGuardar, javax.swing.GroupLayout.PREFERRED_SIZE, 140, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(btnLimpiar, javax.swing.GroupLayout.PREFERRED_SIZE, 140, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(btnInformacionAdicional, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(lbTotalPie, javax.swing.GroupLayout.PREFERRED_SIZE, 300, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(10, 10, 10))
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGap(5, 5, 5)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(btnInformacionAdicional, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(btnGuardar, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(lbTotalPie, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(btnLimpiar, javax.swing.GroupLayout.DEFAULT_SIZE, 45, Short.MAX_VALUE)))
        );

        lbLetras5.setBackground(new java.awt.Color(255, 255, 255));
        lbLetras5.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        lbLetras5.setText("Gasto No.");
        lbLetras5.setFont(new java.awt.Font("Arial", 1, 16)); // NOI18N
        lbLetras5.setOpaque(true);

        lbNoEgreso.setBorder(javax.swing.BorderFactory.createEtchedBorder());
        lbNoEgreso.setForeground(new java.awt.Color(255, 0, 0));
        lbNoEgreso.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lbNoEgreso.setText("1");
        lbNoEgreso.setFont(new java.awt.Font("Arial", 1, 20)); // NOI18N

        javax.swing.GroupLayout pnlFormularioLayout = new javax.swing.GroupLayout(pnlFormulario);
        pnlFormulario.setLayout(pnlFormularioLayout);
        pnlFormularioLayout.setHorizontalGroup(
            pnlFormularioLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlFormularioLayout.createSequentialGroup()
                .addGap(10, 10, 10)
                .addGroup(pnlFormularioLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jScrollPane1)
                    .addComponent(jPanel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(pnlFormularioLayout.createSequentialGroup()
                        .addGroup(pnlFormularioLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(pnlFormularioLayout.createSequentialGroup()
                                .addComponent(lbLetras5, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(lbNoEgreso, javax.swing.GroupLayout.PREFERRED_SIZE, 114, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addComponent(pnlDatosAdicionales, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(0, 0, Short.MAX_VALUE)))
                .addGap(10, 10, 10))
        );
        pnlFormularioLayout.setVerticalGroup(
            pnlFormularioLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlFormularioLayout.createSequentialGroup()
                .addGap(10, 10, 10)
                .addComponent(pnlDatosAdicionales, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGroup(pnlFormularioLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lbLetras5, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lbNoEgreso, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 277, Short.MAX_VALUE)
                .addGap(5, 5, 5)
                .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(16, 16, 16))
        );

        scrFormulario.setViewportView(pnlFormulario);

        tapEgresos.addTab("Generar egreso", scrFormulario);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(tapEgresos)
                .addGap(0, 0, 0))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(tapEgresos)
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void txtIdClienteKeyTyped(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtIdClienteKeyTyped

    }//GEN-LAST:event_txtIdClienteKeyTyped

    private void txtIdClienteKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtIdClienteKeyReleased
        if (evt.getKeyCode() == KeyEvent.VK_ENTER) {
            cargarCliente(txtIdCliente.getText());
        } else if (!txtNombreCliente.getText().equals("")) {
            txtNombreCliente.setText("");
            DATOS_CLIENTE_CARGADO = null;
            txtTelefono.setText("");
        }
    }//GEN-LAST:event_txtIdClienteKeyReleased

    private void txtNombreClienteKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtNombreClienteKeyReleased
        if (evt.getKeyCode() == KeyEvent.VK_ENTER) {
            txtTelefono.requestFocus();
        }
    }//GEN-LAST:event_txtNombreClienteKeyReleased

    private void txtTelefonoKeyTyped(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtTelefonoKeyTyped
        metodos.soloNum(evt);
    }//GEN-LAST:event_txtTelefonoKeyTyped

    private void txtTelefonoKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtTelefonoKeyReleased

    }//GEN-LAST:event_txtTelefonoKeyReleased

    private void txtChequeActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtChequeActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtChequeActionPerformed

    private void tblEgresosKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_tblEgresosKeyReleased
        if (evt.getKeyCode() == KeyEvent.VK_ENTER) {

            int filaSeleccionada = tblEgresos.getSelectedRow();
            if (filaSeleccionada < 0) {
                return;
            }

            switch (tblEgresos.getSelectedColumn()) {
                case 2:
                    tblEgresos.editCellAt(filaSeleccionada, 3);
                    tblEgresos.setColumnSelectionInterval(3, 3);
                    tblEgresos.transferFocus();
                    break;
                case 3:
                case 4:
                    tblEgresos.editCellAt(filaSeleccionada, 5);
                    tblEgresos.setColumnSelectionInterval(5, 5);
                    tblEgresos.transferFocus();
                    break;
                case 5:
                    tblEgresos.editCellAt(filaSeleccionada, 8);
                    tblEgresos.setColumnSelectionInterval(8, 8);
                    tblEgresos.transferFocus();
                    break;
                case 8:
                    txtCodigo.requestFocus();
                    break;
                default:
                    break;
            }

            calcularValorFila();
            calcularValores();
        }
    }//GEN-LAST:event_tblEgresosKeyReleased

    private void txtEfectivoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtEfectivoActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtEfectivoActionPerformed

    private void txtObservacionesKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtObservacionesKeyReleased
        if (txtObservaciones.getText().length() > MAXIMO_OBSERVACIONES) {
            txtObservaciones.setText(txtObservaciones.getText().substring(0, MAXIMO_OBSERVACIONES));
        }
        lbCaracteres.setText(String.valueOf(MAXIMO_OBSERVACIONES - txtObservaciones.getText().length()));
    }//GEN-LAST:event_txtObservacionesKeyReleased

    private void tblEgresosKeyTyped(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_tblEgresosKeyTyped

    }//GEN-LAST:event_tblEgresosKeyTyped

    private void txtChequeKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtChequeKeyReleased
        if (txtCheque.getText().equals("") || txtCheque.getText().equals(this.simbolo) || txtCheque.getText().equals(this.simbolo + " ")) {
            txtCheque.setText("0");
        }

        txtCheque.setText(big.setMoneda(big.getMoneda(txtCheque.getText())));
        calcularValores();
    }//GEN-LAST:event_txtChequeKeyReleased

    private void txtBancoKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtBancoKeyReleased
        if (txtBanco.getText().equals("") || txtBanco.getText().equals(this.simbolo) || txtBanco.getText().equals(this.simbolo + " ")) {
            txtBanco.setText("0");
        }

        txtBanco.setText(big.setMoneda(big.getMoneda(txtBanco.getText())));
        calcularValores();
    }//GEN-LAST:event_txtBancoKeyReleased

    private void txtChequeKeyTyped(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtChequeKeyTyped
        metodos.soloNum(evt);
    }//GEN-LAST:event_txtChequeKeyTyped

    private void txtBancoKeyTyped(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtBancoKeyTyped
        metodos.soloNum(evt);
    }//GEN-LAST:event_txtBancoKeyTyped

    private void txtTarjetaCreditoKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtTarjetaCreditoKeyReleased
        formatearMedioPago(txtTarjetaCredito);
    }//GEN-LAST:event_txtTarjetaCreditoKeyReleased

    private void txtTarjetaCreditoKeyTyped(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtTarjetaCreditoKeyTyped
        metodos.soloNum(evt);
    }//GEN-LAST:event_txtTarjetaCreditoKeyTyped

    private void txtTransferenciaKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtTransferenciaKeyReleased
        formatearMedioPago(txtTransferencia);
    }//GEN-LAST:event_txtTransferenciaKeyReleased

    private void txtTransferenciaKeyTyped(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtTransferenciaKeyTyped
        metodos.soloNum(evt);
    }//GEN-LAST:event_txtTransferenciaKeyTyped

    private void formatearMedioPago(JTextField campo) {
        if (campo.getText().equals("") || campo.getText().equals(this.simbolo) || campo.getText().equals(this.simbolo + " ")) {
            campo.setText("0");
        }

        campo.setText(big.setMoneda(big.getMoneda(campo.getText())));
        calcularValores();
    }

    private void btnGuardarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnGuardarActionPerformed
        tblEgresos.removeEditor();

        if (!saltarPasos) {
            if (!solicitarInformacionAdicional()) {
                return;
            }
        }

        guardarEgreso();
    }//GEN-LAST:event_btnGuardarActionPerformed

    private void btnInformacionAdicionalActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnInformacionAdicionalActionPerformed
        mostrarDatosAdicionales(false);
        txtCodigo.requestFocus();
    }//GEN-LAST:event_btnInformacionAdicionalActionPerformed

    private boolean solicitarInformacionAdicional() {
        if (tblEgresos.getRowCount() == 0) {
            ControladorAlertas.alertFail("Debe agregar al menos un concepto");
            return false;
        }
        return mostrarDatosAdicionales(true);
    }

    private boolean mostrarDatosAdicionales(boolean solicitarConfirmacion) {
        Vista.Productos.VistaDatosIngreso modal = new Vista.Productos.VistaDatosIngreso(instancias.getMenu(), pnlDatosAdicionales, "Gasto",
                solicitarConfirmacion, lbLetras5, lbNoEgreso);
        if (solicitarConfirmacion) {
            modal.alConfirmar(this::confirmarGuardadoEgreso);
        }
        return modal.mostrar();
    }

    private boolean confirmarGuardadoEgreso() {
        if (!validarDatosEgreso() || !validarVigenciaComprobante()) {
            return false;
        }

        if (!ControladorAlertas.option("¿Desea continuar?")) {
            return false;
        }

        return emitirDocumentoSoporteSiAplica(identificadorEgresoActual());
    }

    private String identificadorEgresoActual() {
        return "EGR-" + instancias.getSql().getNumConsecutivo("EGR")[0].toString();
    }

    private boolean emitirDocumentoSoporteSiAplica(String identificadorEgreso) {
        if (!instancias.getConfiguraciones().isFacturaElectronica() || !Constantes.esDocumentoSoporte(obtenerTipoComprobante())) {
            return true;
        }

        if (identificadorEgreso.equals(documentoSoporteEmitido)) {
            return true;
        }

        boolean documentoSoporteExitoso = false;
        try {
            ModeloDocumentoSoporte modeloDocumentoSoporte = crearModeloDocumentoSoporte(identificadorEgreso, DATOS_CLIENTE_CARGADO);
            documentoSoporteExitoso = consumidorDocumentoSoporte.generarDocumentoSoporte(modeloDocumentoSoporte, false, identificadorEgreso);
        } catch (Exception ex) {
            System.err.println("Hubo un error al enviar el JSON del documento soporte: " + ex);
        }

        if (documentoSoporteExitoso) {
            documentoSoporteEmitido = identificadorEgreso;
        }
        return documentoSoporteExitoso;
    }

    private boolean validarDatosEgreso() {
        ModeloContacto datosCliente = DATOS_CLIENTE_CARGADO == null ? new ModeloContacto() : DATOS_CLIENTE_CARGADO;
        if (!squemaEgresos.validacionesEgreso(datosCliente, tipoEgresoSeleccionado())) {
            return false;
        }

        if (Constantes.esDocumentoSoporte(obtenerTipoComprobante())
                && !squemaDocumentoSoporte.validacionesDocumentoSoporte(datosCliente, true)) {
            return false;
        }

        if (!squemaEgresos.validacionesDetalleEgreso(tblEgresos, obtenerTipoComprobante())) {
            return false;
        }

        return validarMediosPago();
    }

    private boolean validarMediosPago() {
        BigDecimal otrosMedios = big.getMoneda(txtCheque.getText()).add(big.getMoneda(txtBanco.getText()))
                .add(big.getMoneda(txtTarjetaCredito.getText())).add(big.getMoneda(txtTransferencia.getText()));
        BigDecimal total = big.getMoneda(txtTotal.getText());
        if (otrosMedios.compareTo(total) > 0) {
            ControladorAlertas.alertFail("La suma de los medios de pago (" + big.setMoneda(otrosMedios)
                    + ") supera el total del gasto (" + big.setMoneda(total) + ")");
            return false;
        }
        return true;
    }

    public boolean validarVigenciaComprobante() {
        for (int i = 0; i < tblComprobantes.getRowCount(); i++) {
            if (Boolean.TRUE.equals(tblComprobantes.getValueAt(i, 2))) {
                Object idResolucion = tblComprobantes.getValueAt(i, 0);
                return "0".equals(String.valueOf(idResolucion)) || Validaciones.Configuraciones.VigenciaResolucion.validar(idResolucion);
            }
        }
        return true;
    }

    private void guardarEgreso() {

        cancelarEgreso = false;

        if (cancelarEgreso || !validarVigenciaComprobante() || !validarMediosPago()) {
            return;
        }

        if (!consecutivoBanco.equals("")) {
            ingresoAsociado = consecutivoBanco;
        }

        String prefijo = instancias.getIdEgreso() != null ? instancias.getIdEgreso() : "";
        String consecutivo = instancias.getSql().getNumConsecutivo("EGR")[0].toString();
        String identificadorEgreso = "EGR-" + consecutivo;
        String egreso2 = "EGR-" + prefijo + consecutivo;
        String estado = cmbTipoEgreso.getSelectedIndex() == 2 ? "REALIZADO" : "PENDIENTE";
        String tipoEgreso = tipoEgresoSeleccionado();

        String tipoComprobanteEgreso = Constantes.esDocumentoSoporte(obtenerTipoComprobante()) ? Constantes.DOCUMENTO_SOPORTE : Constantes.EGRESO_NORMAL;

        if (!emitirDocumentoSoporteSiAplica(identificadorEgreso)) {
            return;
        }
        documentoSoporteEmitido = null;

        ModeloEgreso egreso = new ModeloEgreso();
        egreso.setId(identificadorEgreso);
        egreso.setNit(txtIdCliente.getText());
        egreso.setRazon(txtNombreCliente.getText());
        egreso.setTelefono(txtTelefono.getText());
        egreso.setCred1(DATOS_CLIENTE_CARGADO.getIdSistema());
        egreso.setCred2("");
        egreso.setDeb1("");
        egreso.setDeb2("");
        egreso.setFecha(metodos.fechaConsulta(metodosGenerales.fecha()));
        egreso.setDocumento(identificadorEgreso.replace("EGR-", ""));
        egreso.setUsuario(instancias.getUsuario());
        egreso.setTerminal(instancias.getTerminal());
        egreso.setEstado(estado);
        egreso.setTipo(tipoEgreso);
        egreso.setIngresoAsociado(ingresoAsociado);
        egreso.setEgreso(egreso2);
        egreso.setTipoComprobante(tipoComprobanteEgreso);
        egreso.setObservaciones(txtObservaciones.getText().trim());
        egreso.setTotal(big.getMoneda(txtTotal.getText()));
        egreso.setSubtotal(big.getMoneda(txtSubTotal.getText()));
        egreso.setIva(big.getMoneda(txtIVA.getText()));
        egreso.setImpoconsumo(big.getMoneda(txtImpoconsumo.getText()));
        egreso.setCheque(big.getMoneda(txtCheque.getText()));
        egreso.setBanco(big.getMoneda(txtBanco.getText()));
        egreso.setTarjetaCredito(big.getMoneda(txtTarjetaCredito.getText()));
        egreso.setTransferencia(big.getMoneda(txtTransferencia.getText()));
        egreso.setEfectivo(big.getMoneda(txtEfectivo.getText()));

        if (!daoEgresos.agregarEgreso(egreso)) {

            boolean noPuedaGuardar = false;

            instancias.getSql().eliminarEgreso(identificadorEgreso);
            while (!noPuedaGuardar) {
                noPuedaGuardar = instancias.getSql().eliminarCodEgreso(identificadorEgreso);
            }

            ControladorAlertas.alertFail("Hubo un problema al guardar el egreso");
            return;
        }

        //PROCESO GUARDAR VENTA
        for (int i = 0; i < tblEgresos.getRowCount(); i++) {

            ModeloDetalleEgreso detalleEgreso = obtenerDetalleEgreso(identificadorEgreso, i);

            if (!daoEgresos.agregarDetalleEgreso(detalleEgreso)) {
                boolean noPuedaGuardar = false;
                instancias.getSql().eliminarEgreso(identificadorEgreso);
                while (!noPuedaGuardar) {
                    noPuedaGuardar = instancias.getSql().eliminarCodEgreso(identificadorEgreso);
                }

                ControladorAlertas.alertFail("Error al guardar detalle del egreso");
            }

            /*Object vectCods[] = {identificadorEgreso, tblEgresos.getValueAt(i, 8), tblEgresos.getValueAt(i, 2),
             big.getMoneda((String) tblEgresos.getValueAt(i, 6)), fact, tblEgresos.getValueAt(i, 0), 
             big.getMoneda((String) tblEgresos.getValueAt(i, 3)), big.getMoneda((String) tblEgresos.getValueAt(i, 5))};*/
            //ModeloDetalleEgreso nodoCods = metodos.llenarEgresoCods(vectCods);
        }

        //CAMBIAR CONSECUTIVO FACTURA
        if (!instancias.getSql().aumentarConsecutivo("EGR", Integer.parseInt((String) instancias.getSql().getNumConsecutivo("EGR")[0]) + 1)) {
            ControladorAlertas.alertFail("Hubo un problema al guardar en el consecutivo del egreso");
        }

        lbNoEgreso.setText((String) instancias.getSql().getNumConsecutivo("EGR")[0]);

        if (!saltarPasos) {
            ControladorAlertas.alertSuccess("Egreso exitoso");
        }

        GeneradorReporteEgreso generador = new GeneradorReporteEgreso(instancias);
        String totalEnLetras = Vista.Estilos.TotalEnLetras.enLetras(txtTotal.getText());
        String formato = formatoImpresion();
        new Impresiones.Documentos.ServicioImpresionDocumentos().imprimir(Impresiones.Documentos.TipoDocumentoImpresion.GASTO,
                (copia, imprimirDirecto) -> generador.verEgreso(identificadorEgreso, totalEnLetras, imprimirDirecto, formato,
                        Impresiones.Documentos.ServicioImpresionDocumentos.etiquetaSoloCopias(copia)));

        saltarPasos = false;
        btnLimpiarActionPerformed(null);
    }

    private void btnLimpiarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLimpiarActionPerformed
        for (JTextField campo : new JTextField[]{txtIdCliente, txtNombreCliente, txtTelefono}) {
            campo.setText("");
            campo.setEditable(true);
        }

        for (JTextField campo : new JTextField[]{txtEfectivo, txtCheque, txtBanco, txtTarjetaCredito, txtTransferencia}) {
            campo.setText("");
        }

        consecutivoBanco = "";

        txtCheque.setText(this.simbolo + " 0");
        txtBanco.setText(this.simbolo + " 0");
        txtTarjetaCredito.setText(this.simbolo + " 0");
        txtTransferencia.setText(this.simbolo + " 0");
        txtEfectivo.setText(this.simbolo + " 0");
        txtSubTotal.setText(this.simbolo + " 0");
        txtIVA.setText(this.simbolo + " 0");
        txtImpoconsumo.setText(this.simbolo + " 0");
        txtTotal.setText(this.simbolo + " 0");
        ingresoAsociado = "";

        DefaultTableModel x = (DefaultTableModel) tblEgresos.getModel();
        int i, j = tblEgresos.getRowCount();

        for (i = 0; i < j; i++) {
            x.removeRow(0);
        }

        cmbTipoEgreso.setSelectedIndex(0);
        txtObservaciones.setText("");
        lbCaracteres.setText(String.valueOf(MAXIMO_OBSERVACIONES));

        String prefijo = "";
        if (instancias.getIdEgreso() != null) {
            prefijo = instancias.getIdEgreso();
        }
        lbNoEgreso.setText(prefijo + (String) instancias.getSql().getNumConsecutivo("EGR")[0]);
    }//GEN-LAST:event_btnLimpiarActionPerformed

    private void btnBuscTercerosActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBuscTercerosActionPerformed
        ventanaTerceros("");
    }//GEN-LAST:event_btnBuscTercerosActionPerformed

    private void popBorrarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_popBorrarActionPerformed

        if (tblEgresos.getSelectedRow() > -1) {
            int fila = tblEgresos.getSelectedRow();

            DefaultTableModel modelo = (DefaultTableModel) tblEgresos.getModel();
            modelo.removeRow(fila);

            calcularValores();
        } else {
            ControladorAlertas.alert("Seleccione un producto");
        }
    }//GEN-LAST:event_popBorrarActionPerformed



    private void lbNitKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_lbNitKeyReleased
        if (evt.getKeyCode() == KeyEvent.VK_ENTER) {
            txtIdCliente.requestFocus();
        }
    }//GEN-LAST:event_lbNitKeyReleased

    private void txtCodigoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtCodigoActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtCodigoActionPerformed

    private void txtCodigoFocusGained(java.awt.event.FocusEvent evt) {//GEN-FIRST:event_txtCodigoFocusGained

    }//GEN-LAST:event_txtCodigoFocusGained

    private void txtCodigoKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtCodigoKeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtCodigoKeyPressed

    private void txtCodigoKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtCodigoKeyReleased
        if (evt.getKeyCode() == KeyEvent.VK_ENTER) {
            Object[][] datos = instancias.getSql().getDatosCodsEgreso(txtCodigo.getText());

            if (datos.length > 0) {
                Object[] fila = {datos[0][1].toString(), datos[0][2].toString(), "", this.simbolo + " 0", IMPUESTO_IVA, "0", this.simbolo + " 0", this.simbolo + " 0", "", datos[0][0].toString()};

                DefaultTableModel modelo = (DefaultTableModel) tblEgresos.getModel();
                modelo.addRow(fila);

                tblEgresos.setColumnSelectionInterval(2, 2);
                tblEgresos.setRowSelectionInterval(tblEgresos.getRowCount() - 1, tblEgresos.getRowCount() - 1);
                tblEgresos.editCellAt(tblEgresos.getRowCount() - 1, 2);
                tblEgresos.transferFocus();
                txtCodigo.setText("");
            } else {
                ventanaEgresos(txtCodigo.getText());
            }
        } else if (evt.getKeyCode() == KeyEvent.VK_TAB) {
            btnGuardar.requestFocus();
        }
    }//GEN-LAST:event_txtCodigoKeyReleased

    private void btnBusProdActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBusProdActionPerformed
        ventanaEgresos(txtCodigo.getText());
    }//GEN-LAST:event_btnBusProdActionPerformed

    private void tblEgresosMouseExited(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tblEgresosMouseExited
        calcularValorFila();
    }//GEN-LAST:event_tblEgresosMouseExited

    private void tblEgresosMouseReleased(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tblEgresosMouseReleased
        calcularValorFila();
    }//GEN-LAST:event_tblEgresosMouseReleased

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
    }//GEN-LAST:event_tblComprobantesMouseExited

    private void tblConceptosMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tblConceptosMouseClicked
        int filaSeleccionada = tblConceptos.getSelectedRow();
        boolean esConceptoPagoProveedores = tblConceptos.getValueAt(filaSeleccionada, 1).equals("PAGOS PROVEEDORES");

        if (filaSeleccionada != -1 && evt.getClickCount() == 2 && !esConceptoPagoProveedores) {
            String textoBotonEliminar = tblConceptos.getValueAt(filaSeleccionada, 3).equals("INACTIVO") ? "ACTIVAR" : "INACTIVAR";
            btnInactivarConcepto.setText(textoBotonEliminar);
            txtCodigoConcepto.setText(tblConceptos.getValueAt(filaSeleccionada, 0).toString());
            txtDescripcionConcepto.setText(tblConceptos.getValueAt(filaSeleccionada, 1).toString());
            this.CODIGO_CONCEPTO_SELECCIONADO = tblConceptos.getValueAt(filaSeleccionada, 2).toString();
            btnAgregarConcepto.setVisible(false);
            btnModificarConcepto.setVisible(true);
            btnInactivarConcepto.setVisible(true);
        }
    }//GEN-LAST:event_tblConceptosMouseClicked

    private void txtCodigoConceptoKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtCodigoConceptoKeyReleased
        if (evt.getKeyCode() == KeyEvent.VK_ENTER) {
            if (!txtCodigo.getText().equals("")) {
                cargarCodigo(txtCodigo.getText());
            }
        } else {
            //            limpiar();
        }
    }//GEN-LAST:event_txtCodigoConceptoKeyReleased

    private void txtDescripcionConceptoKeyTyped(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtDescripcionConceptoKeyTyped

    }//GEN-LAST:event_txtDescripcionConceptoKeyTyped

    private void btnModificarConceptoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnModificarConceptoActionPerformed
        if (!txtCodigoConcepto.getText().equals("") && this.CODIGO_CONCEPTO_SELECCIONADO != null) {
            if (!instancias.getSql().modificarCodEgreso(new Object[]{this.CODIGO_CONCEPTO_SELECCIONADO, txtDescripcionConcepto.getText(), txtCodigoConcepto.getText()})) {
                ControladorAlertas.alertFail("Error al modificar el concepto");
                return;
            }

            txtCodigoConcepto.setText("");
            txtDescripcionConcepto.setText("");
            this.CODIGO_CONCEPTO_SELECCIONADO = "";
            actualizarTablaConceptos();

            btnAgregarConcepto.setVisible(true);
            btnModificarConcepto.setVisible(false);
            btnInactivarConcepto.setVisible(false);

            ControladorAlertas.alertSuccess("Concepto modificado con exito");
        }
    }//GEN-LAST:event_btnModificarConceptoActionPerformed

    private void btnAgregarConceptoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAgregarConceptoActionPerformed
        if (validacionesCamposConceptos() && ControladorAlertas.option("¿Desea continuar?")) {

            if (!instancias.getSql().agregarCodEgreso(txtDescripcionConcepto.getText(), txtCodigoConcepto.getText())) {
                ControladorAlertas.alertFail("Error al guardar el concepto");
                return;
            }

            txtCodigoConcepto.setText("");
            txtDescripcionConcepto.setText("");
            actualizarTablaConceptos();

            ControladorAlertas.alertSuccess("Concepto registrado con exito");
            txtCodigoConcepto.requestFocus();
        }
    }//GEN-LAST:event_btnAgregarConceptoActionPerformed

    private void btnNuevoConceptoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnNuevoConceptoActionPerformed
        limpiarConcepto();
    }//GEN-LAST:event_btnNuevoConceptoActionPerformed

    private void limpiarConcepto() {
        txtCodigoConcepto.setText("");
        txtDescripcionConcepto.setText("");
        this.CODIGO_CONCEPTO_SELECCIONADO = null;
        btnInactivarConcepto.setText("INACTIVAR");
        btnAgregarConcepto.setVisible(true);
        btnModificarConcepto.setVisible(false);
        btnInactivarConcepto.setVisible(false);
        tblConceptos.clearSelection();
        txtCodigoConcepto.requestFocus();
    }

    private void btnInactivarConceptoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnInactivarConceptoActionPerformed
        if (btnInactivarConcepto.getText().equalsIgnoreCase("ACTIVAR")) {
            if (ControladorAlertas.option("¿Activar este concepto?")) {
                if (instancias.getSql().activarRegistro1(this.CODIGO_CONCEPTO_SELECCIONADO, "codsEgresos")) {
                    ControladorAlertas.alertSuccess("Concepto activado con éxito");
                }
            }
        } else {
            if (ControladorAlertas.option("¿Inactivar este concepto?")) {
                if (instancias.getSql().inactivarRegistro1(this.CODIGO_CONCEPTO_SELECCIONADO, "codsEgresos")) {
                    ControladorAlertas.alertSuccess("Concepto inactivado con éxito");
                }
            }
        }

        btnAgregarConcepto.setVisible(true);
        btnModificarConcepto.setVisible(false);
        btnInactivarConcepto.setVisible(false);
        actualizarTablaConceptos();
    }//GEN-LAST:event_btnInactivarConceptoActionPerformed

    private void cargarCodigo(String codigo) {
        for (int i = 0; i < tblConceptos.getRowCount(); i++) {
            if (tblConceptos.getValueAt(i, 0).equals(codigo)) {
                txtDescripcionConcepto.setText(tblConceptos.getValueAt(i, 1).toString());
                this.CODIGO_CONCEPTO_SELECCIONADO = tblConceptos.getValueAt(i, 2).toString();
                btnModificarConcepto.setEnabled(true);
                return;
            }
        }
        limpiar();
        ControladorAlertas.alert("El codigo no existe");
    }

    private ModeloDetalleEgreso obtenerDetalleEgreso(String identificadorEgreso, int fila) {
        String facturaRegistro = "";
        if (tblEgresos.getValueAt(fila, 8) != null) {
            facturaRegistro = tblEgresos.getValueAt(fila, 8).toString();
        }

        ModeloDetalleEgreso detalle = new ModeloDetalleEgreso(
                identificadorEgreso,
                tblEgresos.getValueAt(fila, 9).toString(),
                tblEgresos.getValueAt(fila, 2).toString(),
                facturaRegistro,
                tblEgresos.getValueAt(fila, 0).toString(),
                big.getMoneda((String) tblEgresos.getValueAt(fila, 3)),
                big.getMoneda((String) tblEgresos.getValueAt(fila, 6)),
                big.getMoneda((String) tblEgresos.getValueAt(fila, 7)),
                Integer.parseInt(tblEgresos.getValueAt(fila, 5).toString()));
        detalle.setTipoImpuesto(tipoImpuestoFila(fila));
        return detalle;
    }

    private String tipoImpuestoFila(int fila) {
        Object tipo = tblEgresos.getValueAt(fila, 4);
        return IMPUESTO_IMPOCONSUMO.equals(tipo) ? IMPUESTO_IMPOCONSUMO : IMPUESTO_IVA;
    }

    private Object[][] obtenerImpuestosPorProducto(ModeloDetalleProductos detalleProducto, int filaProducto) {

        Object[][] informacionImpuestosFactura = new Object[1][4];
        BigDecimal baseProducto = big.getMoneda(tblEgresos.getValueAt(filaProducto, 3).toString());

        if (detalleProducto.getValorIva().compareTo(BigDecimal.ZERO) > 0) {
            informacionImpuestosFactura[0][0] = baseProducto;
            informacionImpuestosFactura[0][1] = detalleProducto.getValorIva();
            informacionImpuestosFactura[0][2] = Numeros.formatoDosDecimales.format(detalleProducto.getPorcentajeIva()).replace(",", ".");
            informacionImpuestosFactura[0][3] = "IVA";
        } else if (detalleProducto.getValorConsumo().compareTo(BigDecimal.ZERO) > 0) {
            informacionImpuestosFactura[0][0] = baseProducto;
            informacionImpuestosFactura[0][1] = detalleProducto.getValorConsumo();
            informacionImpuestosFactura[0][2] = Numeros.formatoDosDecimales.format(detalleProducto.getPorcentajeConsumo()).replace(",", ".");
            informacionImpuestosFactura[0][3] = "INC";
        }

        return informacionImpuestosFactura;
    }

    private Object[][] agruparImpuestos(String tipoImpuesto, String codigoImpuesto) {
        List<Integer> porcentajes = new ArrayList<>();
        for (int i = 0; i < tblEgresos.getRowCount(); i++) {
            int porcentaje = Integer.parseInt(tblEgresos.getValueAt(i, 5).toString());
            if (tipoImpuesto.equals(tipoImpuestoFila(i)) && porcentaje != 0 && !porcentajes.contains(porcentaje)) {
                porcentajes.add(porcentaje);
            }
        }

        Object[][] informacion = new Object[porcentajes.size()][4];
        for (int i = 0; i < porcentajes.size(); i++) {
            BigDecimal subtotal = BigDecimal.ZERO;
            BigDecimal impuesto = BigDecimal.ZERO;
            for (int j = 0; j < tblEgresos.getRowCount(); j++) {
                if (tipoImpuesto.equals(tipoImpuestoFila(j)) && Integer.parseInt(tblEgresos.getValueAt(j, 5).toString()) == porcentajes.get(i)) {
                    subtotal = subtotal.add(big.getMoneda(tblEgresos.getValueAt(j, 3).toString()));
                    impuesto = impuesto.add(big.getMoneda(tblEgresos.getValueAt(j, 6).toString()));
                }
            }

            informacion[i][0] = subtotal;
            informacion[i][1] = impuesto;
            informacion[i][2] = Numeros.formatoDosDecimales.format(porcentajes.get(i)).replace(",", ".");
            informacion[i][3] = codigoImpuesto;
        }
        return informacion;
    }

    private ModeloDetalleImpuestos obtenerImpuestosEgreso() {
        Object[][] impoconsumos = agruparImpuestos(IMPUESTO_IMPOCONSUMO, "INC");

        ModeloDetalleImpuestos detalleImpuestos = new ModeloDetalleImpuestos();
        detalleImpuestos.setImpuestosIvas(agruparImpuestos(IMPUESTO_IVA, "IVA"));
        detalleImpuestos.setImpuestosImpoconsumo(impoconsumos.length > 0 ? impoconsumos : Utilidades.objetoVacio());
        detalleImpuestos.setImpuestosReteIva(Utilidades.objetoVacio());
        detalleImpuestos.setImpuestosReteFuente(Utilidades.objetoVacio());

        return detalleImpuestos;
    }

    private ModeloDetalleProductos[] obtenerDetalleProductos(String egreso) {

        int cantidadTotal = tblEgresos.getRowCount();
        ModeloDetalleProductos[] detalladoProductos = new ModeloDetalleProductos[cantidadTotal];

        for (int i = 0; i < tblEgresos.getRowCount(); i++) {
            ModeloDetalleProductos modeloIndividual = new ModeloDetalleProductos();
            modeloIndividual.setNumeroFactura(egreso);
            modeloIndividual.setEstandarProducto("UNSPSC");
            modeloIndividual.setUnidadMedida("UNIDAD");

            modeloIndividual.setValorTotalBruto(big.getMoneda(tblEgresos.getValueAt(i, 3).toString()));
            BigDecimal valorImpuesto = big.getMoneda(tblEgresos.getValueAt(i, 6).toString());
            BigDecimal porcentajeImpuesto = big.getBigDecimal(tblEgresos.getValueAt(i, 5).toString());
            boolean esImpoconsumo = IMPUESTO_IMPOCONSUMO.equals(tipoImpuestoFila(i));
            modeloIndividual.setValorIva(esImpoconsumo ? BigDecimal.ZERO : valorImpuesto);
            modeloIndividual.setPorcentajeIva(esImpoconsumo ? BigDecimal.ZERO : porcentajeImpuesto);
            modeloIndividual.setValorConsumo(esImpoconsumo ? valorImpuesto : BigDecimal.ZERO);
            modeloIndividual.setPorcentajeConsumo(esImpoconsumo ? porcentajeImpuesto : BigDecimal.ZERO);
            modeloIndividual.setDescripcionArticulo(tblEgresos.getValueAt(i, 1).toString());
            modeloIndividual.setObservacionDetalle(tblEgresos.getValueAt(i, 2).toString());
            modeloIndividual.setUnidadesEmpaque(BigDecimal.ONE);

            modeloIndividual.setCodigoArticulo(tblEgresos.getValueAt(i, 0).toString());
            modeloIndividual.setCodigoVendedor(DATOS_CLIENTE_CARGADO.getId());
            modeloIndividual.setPrecioUnitario(big.getMoneda(tblEgresos.getValueAt(i, 3).toString()));
            modeloIndividual.setCantidad("1");

            modeloIndividual.setFechaInicio(metodos.fecha4(metodosGenerales.fecha()));
            modeloIndividual.setCodigoGeneracion("POR_OPERACION");

            Object[][] impuestosProducto = obtenerImpuestosPorProducto(modeloIndividual, i);
            modeloIndividual.setImpuestosProducto(impuestosProducto);

            ModeloDescuentos[] resultadosDescuentos = new ModeloDescuentos[0];
            modeloIndividual.setDescuentoProducto(resultadosDescuentos);

            detalladoProductos[i] = modeloIndividual;
        }

        return detalladoProductos;
    }

    public void actualizarTablaResoluciones() {
        DefaultTableModel modeloComprobantes = (DefaultTableModel) tblComprobantes.getModel();;
        while (tblComprobantes.getRowCount() > 0) {
            modeloComprobantes.removeRow(0);
        }

        modeloComprobantes.addRow(new Object[]{"0", "EGRESO NORMAL", true, "", "", "", "", "", "", "", ""});

        List<ModeloResolucion> resoluciones = daoResoluciones.obtenerResoluciones(TipoDocumento.EGRESO.getValor());
        for (ModeloResolucion resolucion : resoluciones) {
            modeloComprobantes.addRow(new Object[]{resolucion.getIdResolucion(), resolucion.getDescripcionResolucion(), false, resolucion.getNumeroResolucion(), resolucion.getFechaInicio(),
                resolucion.getNumeracionDel(), resolucion.getNumeracionHasta(), resolucion.getTipoResolucion(), resolucion.getPrefijo(), resolucion.getConsecutivo(), resolucion.getDisenho()});
        }

        tblComprobantes.setValueAt(true, 0, 2);
        actualizarResolucion(0);
    }

    private void actualizarResolucion(int filaSeleccionada) {
        if (filaSeleccionada <= 0) {
            String prefijo = "";
            if (instancias.getIdEgreso() != null) {
                prefijo = instancias.getIdEgreso();
            }
            lbNoEgreso.setText(prefijo + (String) instancias.getSql().getNumConsecutivo("EGR")[0]);
        } else {
            String prefijo = "", consecutivo;
            if (null != tblComprobantes.getValueAt(filaSeleccionada, 8)) {
                prefijo = tblComprobantes.getValueAt(filaSeleccionada, 8).toString();
            }

            if (null == tblComprobantes.getValueAt(filaSeleccionada, 9)) {
                alertas.alert("Resolución sin consecutivo, verifique para que pueda continuar");
                return;
            } else {
                consecutivo = tblComprobantes.getValueAt(filaSeleccionada, 9).toString();
            }

            lbNoEgreso.setText(prefijo + consecutivo);
        }
    }

    private String obtenerResolucionDocumentoSoporte() {
        int filaSeleccionada = 0;
        for (int i = 0; i < tblComprobantes.getRowCount(); i++) {
            if ((Boolean) tblComprobantes.getValueAt(i, 2)) {
                filaSeleccionada = i;
                break;
            }
        }

        String resolucionDocumentoSoporte = "";
        if (null != tblComprobantes.getValueAt(filaSeleccionada, 3)) {
            resolucionDocumentoSoporte = tblComprobantes.getValueAt(filaSeleccionada, 3).toString();
        }

        return resolucionDocumentoSoporte;
    }

    private String obtenerPrefijoDocumentoSoporte() {
        int filaSeleccionada = 0;
        String prefijoDocumentoSoporte = "";

        for (int i = 0; i < tblComprobantes.getRowCount(); i++) {
            if ((Boolean) tblComprobantes.getValueAt(i, 2)) {
                filaSeleccionada = i;
                break;
            }
        }

        if (null != tblComprobantes.getValueAt(filaSeleccionada, 8)) {
            prefijoDocumentoSoporte = tblComprobantes.getValueAt(filaSeleccionada, 8).toString();
        }

        return prefijoDocumentoSoporte;
    }

    private ModeloDocumentoSoporte crearModeloDocumentoSoporte(String egreso, ModeloContacto datosCliente) {

        ModeloDocumentoSoporte modeloDocumentoSoporte = new ModeloDocumentoSoporte();

        modeloDocumentoSoporte.setDsPrefijo(obtenerPrefijoDocumentoSoporte());
        modeloDocumentoSoporte.setDsNumeroFactura(egreso.replace("EGR-", ""));

        String tipoOperacion = rdPos.isSelected() ? "POS" : "ESTANDAR";
        modeloDocumentoSoporte.setTipoOperacion(tipoOperacion);
        modeloDocumentoSoporte.setFechaEmision(metodos.fecha4(metodosGenerales.fecha()) + " " + metodosGenerales.fechaHora().split(" ")[1]);
        modeloDocumentoSoporte.setFechaVencimiento(metodos.fecha4(metodosGenerales.fecha()) + " " + metodosGenerales.fechaHora().split(" ")[1]);
        modeloDocumentoSoporte.setTipoDocumentoElectronico("SOPORTE_ADQUISICION");
        modeloDocumentoSoporte.setDsResolucionDian(obtenerResolucionDocumentoSoporte());

        if (!documentosElectronicos.construirDatosCliente(modeloDocumentoSoporte, datosCliente)) {
            return null;
        }

        modeloDocumentoSoporte.setFormaPago("CONTADO");
        modeloDocumentoSoporte.setMedioPago(medioPagoPrincipal());

        modeloDocumentoSoporte.setValorBruto(big.getMoneda(txtSubTotal.getText()));
        modeloDocumentoSoporte.setValorBrutoMasTributos(big.getMoneda(txtTotal.getText()));

        BigDecimal valorBaseImponible = BigDecimal.ZERO;
        for (int i = 0; i < tblEgresos.getRowCount(); i++) {
            if (Integer.parseInt(tblEgresos.getValueAt(i, 5).toString()) > 0) {
                valorBaseImponible = valorBaseImponible.add(big.getMoneda(tblEgresos.getValueAt(i, 3).toString()));
            }
        }

        modeloDocumentoSoporte.setValorBaseImponible(valorBaseImponible);
        modeloDocumentoSoporte.setDescuentoTotal(BigDecimal.ZERO);
        modeloDocumentoSoporte.setCargoTotal(BigDecimal.ZERO);
        modeloDocumentoSoporte.setValorNeto(big.getMoneda(txtTotal.getText()));
        String observaciones = txtObservaciones.getText().trim();
        modeloDocumentoSoporte.setDsObservacion(observaciones.isEmpty() ? null : observaciones);

        ModeloDetalleImpuestos resultadosImpuestos = obtenerImpuestosEgreso();
        modeloDocumentoSoporte.setImpuestosCompra(resultadosImpuestos);

        ModeloDetalleProductos[] detalleProductos = obtenerDetalleProductos(egreso);
        modeloDocumentoSoporte.setDetalleProductos(detalleProductos);

        ModeloDescuentos[] resultadosDescuentos = new ModeloDescuentos[0];
        modeloDocumentoSoporte.setDescuentosFactura(resultadosDescuentos);

        return modeloDocumentoSoporte;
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

    private void establecerTipoImpresion() {
        String predeterminado = DatosMaestra.getTipoImpresionPredeterminado();
        if ("pos".equals(predeterminado)) {
            rdPos.setSelected(true);
        } else if ("facturaCompleta".equals(predeterminado)) {
            rdCarta.setSelected(true);
        } else {
            rdMediaCarta.setSelected(true);
        }
    }

    private String tipoEgresoSeleccionado() {
        switch (cmbTipoEgreso.getSelectedIndex()) {
            case 1:
                return "LOCAL";
            case 2:
                return "GENERAL";
            default:
                return " ";
        }
    }

    private String formatoImpresion() {
        if (rdPos.isSelected()) {
            return GeneradorReporteEgreso.FORMATO_POS;
        }
        return rdCarta.isSelected() ? GeneradorReporteEgreso.FORMATO_CARTA : GeneradorReporteEgreso.FORMATO_MEDIA_CARTA;
    }

    public void limpiar() {
        btnLimpiarActionPerformed(null);
    }

    public void ventanaEgresos(String nit) {
        buscEgresos buscar = new buscEgresos(instancias.getMenu(), rootPaneCheckingEnabled);
        buscar.setLocationRelativeTo(null);
        instancias.setBuscarEgresos(buscar);
        instancias.setCampoActual(txtCodigo);
        txtCodigo.requestFocus();
        buscar.noEncontrado(nit);
        buscar.show();
    }

    private String medioPagoPrincipal() {
        String[] medios = {"EFECTIVO", "CHEQUE", "TARJETA_DEBITO", "TARJETA_CREDITO", "TRANSFERENCIA_DEBITO"};
        JTextField[] campos = {txtEfectivo, txtCheque, txtBanco, txtTarjetaCredito, txtTransferencia};
        String medio = medios[0];
        BigDecimal mayor = BigDecimal.ZERO;
        for (int i = 0; i < campos.length; i++) {
            BigDecimal valor = big.getMoneda(campos[i].getText());
            if (valor.compareTo(mayor) > 0) {
                mayor = valor;
                medio = medios[i];
            }
        }
        return medio;
    }

    public void cargarEgreso(String nit, BigDecimal total, String factura, String codEgreso, String concepto, String tipo, String ingresoAsociado,
            BigDecimal iva, BigDecimal subtotal, BigDecimal efectivo, BigDecimal tarjeta, BigDecimal cheque, BigDecimal rtf, BigDecimal rtIva, String desde) {
        cargarEgreso(nit, total, factura, codEgreso, concepto, tipo, ingresoAsociado, iva, subtotal, efectivo, tarjeta, BigDecimal.ZERO,
                BigDecimal.ZERO, cheque, rtf, rtIva, desde);
    }

    public void cargarEgreso(String nit, BigDecimal total, String factura, String codEgreso, String concepto, String tipo, String ingresoAsociado,
            BigDecimal iva, BigDecimal subtotal, BigDecimal efectivo, BigDecimal tarjeta, BigDecimal tarjetaCredito, BigDecimal transferencia,
            BigDecimal cheque, BigDecimal rtf, BigDecimal rtIva, String desde) {

        if (tipo.equals("GENERAL")) {
            cmbTipoEgreso.setSelectedIndex(2);
        } else {
            cmbTipoEgreso.setSelectedIndex(1);
        }

        txtIdCliente.setText(nit);

        txtCheque.setText(big.setMonedaExacta(cheque));
        txtBanco.setText(big.setMonedaExacta(tarjeta));
        txtTarjetaCredito.setText(big.setMonedaExacta(tarjetaCredito));
        txtTransferencia.setText(big.setMonedaExacta(transferencia));
        txtEfectivo.setText(big.setMonedaExacta(efectivo));

        cargarCliente(txtIdCliente.getText());
        this.ingresoAsociado = ingresoAsociado;
        Object dato[] = instancias.getSql().getInfoCodEgreso(codEgreso);

        Object[] fila = {dato[2].toString(), dato[1].toString(), concepto, big.setMoneda(subtotal), IMPUESTO_IVA, "0", big.setMoneda(iva),
            big.setMoneda(total), factura, dato[0].toString()};

        DefaultTableModel modelo = (DefaultTableModel) tblEgresos.getModel();
        modelo.addRow(fila);
        calcularValores();

        if (desde.equals("registrandoCompra")) {
            tipoMovimiento = "movCompra";
        } else if (desde.equals("registrandoPago")) {
            tipoMovimiento = "movPago";
        }

        guardarEgreso();
    }

    public void desdeLavadero(String nit, String valor, String factura, String codEgreso, String concepto, String ingresoAsociado, String tipo) {

        if (tipo.equals("GENERAL")) {
            cmbTipoEgreso.setSelectedIndex(2);
        } else {
            cmbTipoEgreso.setSelectedIndex(1);
        }

        txtIdCliente.setText(nit);
        cargarCliente(txtIdCliente.getText());

        this.ingresoAsociado = ingresoAsociado;
        Object dato[] = instancias.getSql().getInfoCodEgreso(codEgreso);

        Object[] fila = {dato[2].toString(), dato[1].toString(), concepto, valor, IMPUESTO_IVA, "0", this.simbolo + " 0", valor, factura, dato[0].toString()};

        DefaultTableModel modelo = (DefaultTableModel) tblEgresos.getModel();
        modelo.addRow(fila);
        calcularValores();

        guardarEgreso();
    }

    private void calcularValorFila() {
        int filaSeleccionada = tblEgresos.getSelectedRow();
        if (filaSeleccionada >= 0) {
            calcularValorFila(filaSeleccionada);
        }
    }

    private List<Integer> tarifasPermitidas(int fila) {
        return IMPUESTO_IMPOCONSUMO.equals(tipoImpuestoFila(fila)) ? Constantes.TARIFAS_IMPOCONSUMO_PERMITIDOS : Constantes.TARIFAS_IVAS_PERMITIDOS;
    }

    private void calcularValorFila(int fila) {
        BigDecimal subtotal;
        try {
            subtotal = big.getMoneda(tblEgresos.getValueAt(fila, 3).toString());
        } catch (Exception e) {
            subtotal = BigDecimal.ZERO;
        }

        int porcentaje;
        try {
            porcentaje = Integer.parseInt(tblEgresos.getValueAt(fila, 5).toString());
        } catch (Exception e) {
            porcentaje = 0;
        }
        if (!tarifasPermitidas(fila).contains(porcentaje)) {
            porcentaje = 0;
        }

        BigDecimal impuesto = BigDecimal.valueOf(porcentaje).multiply(subtotal).divide(big.getBigDecimal(100), RoundingMode.HALF_UP);
        BigDecimal total = subtotal.add(impuesto);

        tblEgresos.setValueAt(big.setMonedaExacta(subtotal), fila, 3);
        tblEgresos.setValueAt(porcentaje, fila, 5);
        tblEgresos.setValueAt(big.setMonedaExacta(impuesto), fila, 6);
        tblEgresos.setValueAt(big.setMonedaExacta(total), fila, 7);
    }

    private void configurarColumnasImpuesto() {
        tblEgresos.getColumnModel().getColumn(4).setCellEditor(new javax.swing.DefaultCellEditor(
                new javax.swing.JComboBox<>(new String[]{IMPUESTO_IVA, IMPUESTO_IMPOCONSUMO})));

        javax.swing.JComboBox<Integer> comboPorcentaje = new javax.swing.JComboBox<>();
        tblEgresos.getColumnModel().getColumn(5).setCellEditor(new javax.swing.DefaultCellEditor(comboPorcentaje) {
            @Override
            public java.awt.Component getTableCellEditorComponent(javax.swing.JTable tabla, Object valor, boolean seleccionado, int fila, int columna) {
                comboPorcentaje.removeAllItems();
                for (Integer tarifa : tarifasPermitidas(fila)) {
                    comboPorcentaje.addItem(tarifa);
                }
                return super.getTableCellEditorComponent(tabla, valor, seleccionado, fila, columna);
            }

            @Override
            public Object getCellEditorValue() {
                Object valor = comboPorcentaje.getSelectedItem();
                return valor == null ? 0 : valor;
            }
        });

        tblEgresos.getModel().addTableModelListener(e -> {
            int fila = e.getFirstRow();
            int columna = e.getColumn();
            if (recalculandoFila || fila < 0 || fila != e.getLastRow() || fila >= tblEgresos.getRowCount()
                    || (columna != 3 && columna != 4 && columna != 5)) {
                return;
            }
            recalculandoFila = true;
            try {
                calcularValorFila(fila);
                calcularValores();
            } finally {
                recalculandoFila = false;
            }
        });
    }

    public void calcularValores() {

        BigDecimal subtotal = big.getBigDecimal("0");
        BigDecimal iva = big.getBigDecimal("0");
        BigDecimal impoconsumo = big.getBigDecimal("0");
        BigDecimal total = big.getBigDecimal("0");

        for (int i = 0; i < tblEgresos.getRowCount(); i++) {
            subtotal = subtotal.add(big.getMoneda(((String) tblEgresos.getValueAt(i, 3))));
            BigDecimal impuesto = big.getMoneda(((String) tblEgresos.getValueAt(i, 6)));
            if (IMPUESTO_IMPOCONSUMO.equals(tipoImpuestoFila(i))) {
                impoconsumo = impoconsumo.add(impuesto);
            } else {
                iva = iva.add(impuesto);
            }
            total = total.add(big.getMoneda(((String) tblEgresos.getValueAt(i, 7))));
        }

        txtSubTotal.setText(big.setMoneda(subtotal));
        txtIVA.setText(big.setMoneda(iva));
        txtImpoconsumo.setText(big.setMoneda(impoconsumo));
        txtTotal.setText(big.setMoneda(total));

        total = total.subtract(big.getMoneda(txtBanco.getText())).subtract(big.getMoneda(txtCheque.getText()))
                .subtract(big.getMoneda(txtTarjetaCredito.getText())).subtract(big.getMoneda(txtTransferencia.getText()));

        int res = total.compareTo(big.getBigDecimal("0"));

        if (res == 1) {
            txtEfectivo.setText(big.setMoneda(total));
        } else {
            txtEfectivo.setText(this.simbolo + " 0");
        }

    }

    public void cargarCliente(String nit) {

        ModeloContacto nodo = instancias.getSql().getDatosTercero(nit);

        if (nodo.getId() != null) {

            if (nodo.isActivo()) {
                ControladorAlertas.alertFail("Este cliente esta inactivado");
                lbNit.requestFocus();
                return;
            }

            DATOS_CLIENTE_CARGADO = nodo;
            txtNombreCliente.setText(nodo.getNombre());
            txtTelefono.setText(nodo.getTelefono());
            txtNombreCliente.setEditable(false);
            txtTelefono.setEditable(false);
            return;
        }

        txtNombreCliente.setText("");
        txtTelefono.setText("");
        txtNombreCliente.setEditable(true);
        txtTelefono.setEditable(true);

        ventanaTerceros("");
    }

    public void ventanaTerceros(String nit) {
        VistaBuscadorContactos buscar = new VistaBuscadorContactos(instancias.getMenu(), rootPaneCheckingEnabled, false, null, "");
        buscar.setOpc("egreso");
        buscar.setLocationRelativeTo(null);
        instancias.setBusClientes(buscar);
        instancias.setCampoActual(txtIdCliente);
        txtIdCliente.requestFocus();
        buscar.noEncontrado(nit);
        buscar.show();
    }

    private void actualizarTablaConceptos() {
        String columNames[] = {"Codigo", "Concepto", "Codigo Interno", "Estado"};
        modeloTablaConceptos = (DefaultTableModel) tblConceptos.getModel();
        modeloTablaConceptos.setDataVector(instancias.getSql().getCodsEgresos(), columNames);

        if (tblConceptos.getColumnModel().getColumnCount() > 0) {
            tblConceptos.getColumnModel().getColumn(0).setMinWidth(75);
            tblConceptos.getColumnModel().getColumn(0).setPreferredWidth(105);
            tblConceptos.getColumnModel().getColumn(0).setMaxWidth(150);
            tblConceptos.getColumnModel().getColumn(2).setMinWidth(0);
            tblConceptos.getColumnModel().getColumn(2).setPreferredWidth(0);
            tblConceptos.getColumnModel().getColumn(2).setMaxWidth(0);
            tblConceptos.getColumnModel().getColumn(3).setMinWidth(50);
            tblConceptos.getColumnModel().getColumn(3).setPreferredWidth(90);
            tblConceptos.getColumnModel().getColumn(3).setMaxWidth(120);
        }

        for (int i = 0; i < tblConceptos.getRowCount(); i++) {
            tblConceptos.setValueAt(tblConceptos.getValueAt(i, 3).equals("0")
                    ? "ACTIVO"
                    : "INACTIVO", i, 3);
        }
    }

    private boolean validacionesCamposConceptos() {
        String concepto = txtDescripcionConcepto.getText();
        if (concepto.isEmpty()) {
            ControladorAlertas.alert("Debe ingresar un concepto");
            return false;
        }

        String codigoConcepto = txtCodigoConcepto.getText();
        if (codigoConcepto.isEmpty()) {
            ControladorAlertas.alert("Debe ingresar un codigo");
            return false;
        }

        Object[][] datos = instancias.getSql().getCodsEgresos();
        for (Object[] dato : datos) {
            if (dato[0].equals(codigoConcepto)) {
                ControladorAlertas.alert("El codigo ya existe");
                txtCodigoConcepto.requestFocus();
                return false;
            }
            if (dato[1].equals(concepto)) {
                ControladorAlertas.alert("El concepto ya existe");
                txtDescripcionConcepto.requestFocus();
                return false;
            }
        }

        return true;
    }

//    public void ventanaProveedores(String nit) {
//        buscProveedores buscar = new buscProveedores(instancias.getMenu(), rootPaneCheckingEnabled);
//        buscar.setLocationRelativeTo(null);
//        instancias.setBusProveedores(buscar);
//        instancias.setCampoActual(txtNit);
//        txtNit.requestFocus();
//        buscar.noEncontrado(nit);
//        buscar.show();
//    }
//    public void actualizarConceptos() {
//        cmbConcepto.removeAllItems();
//        this.codigos = new TreeMap();
//        Object[][] codigos = instancias.getSql().getCodsEgresos();
//
//        for (int i = 0; i < codigos.length; i++) {
//            cmbConcepto.addItem(codigos[i][1]);
//            this.codigos.put(codigos[i][1].toString(), new String[]{codigos[i][0].toString(), codigos[i][2].toString()});
//        }
//
//    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private Vista.Estilos.Componentes.BotonAccion btnAgregarConcepto;
    private Vista.Estilos.Componentes.BotonAccion btnBusProd;
    private Vista.Estilos.Componentes.BotonAccion btnBuscTerceros;
    private Vista.Estilos.Componentes.BotonAccion btnGuardar;
    private Vista.Estilos.Componentes.BotonAccion btnInactivarConcepto;
    private Vista.Estilos.Componentes.BotonAccion btnInformacionAdicional;
    private Vista.Estilos.Componentes.BotonAccion btnLimpiar;
    private Vista.Estilos.Componentes.BotonAccion btnModificarConcepto;
    private Vista.Estilos.Componentes.BotonAccion btnNuevoConcepto;
    private Vista.Estilos.Componentes.CampoLista cmbTipoEgreso;
    private javax.swing.ButtonGroup grupoImpresion;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel4;
    private Vista.Estilos.Componentes.PanelTarjeta jPanel5;
    private javax.swing.JPanel jPanel6;
    private javax.swing.JPopupMenu jPopupMenu1;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JSeparator jSeparator1;
    private javax.swing.JSeparator jSeparator2;
    private javax.swing.JScrollPane jtblComprobantes;
    private Vista.Estilos.Componentes.Etiqueta lbAyudaTipoGasto;
    private Vista.Estilos.Componentes.Etiqueta lbBanco;
    private Vista.Estilos.Componentes.Etiqueta lbCaracteres;
    private Vista.Estilos.Componentes.Etiqueta lbCheque;
    private Vista.Estilos.Componentes.Etiqueta lbEfectivo;
    private Vista.Estilos.Componentes.Etiqueta lbImpoconsumo;
    private Vista.Estilos.Componentes.Etiqueta lbLetras1;
    private Vista.Estilos.Componentes.Etiqueta lbLetras2;
    private Vista.Estilos.Componentes.Etiqueta lbLetras3;
    private Vista.Estilos.Componentes.Etiqueta lbLetras5;
    private Vista.Estilos.Componentes.Etiqueta lbLetras8;
    private Vista.Estilos.Componentes.Etiqueta lbLetras9;
    private Vista.Estilos.Componentes.Etiqueta lbNit;
    private Vista.Estilos.Componentes.Etiqueta lbNoEgreso;
    private Vista.Estilos.Componentes.Etiqueta lbObservaciones;
    private Vista.Estilos.Componentes.Etiqueta lbRazon;
    private Vista.Estilos.Componentes.Etiqueta lbTarjetaCredito;
    private Vista.Estilos.Componentes.Etiqueta lbTelefono;
    private Vista.Estilos.Componentes.Etiqueta lbTelefono1;
    private Vista.Estilos.Componentes.Etiqueta lbTelefono2;
    private Vista.Estilos.Componentes.Etiqueta lbTelefono3;
    private Vista.Estilos.Componentes.Etiqueta lbTotalPie;
    private Vista.Estilos.Componentes.Etiqueta lbTransferencia;
    private javax.swing.JPanel pnlDatosAdicionales;
    private javax.swing.JPanel pnlFormulario;
    private Vista.Estilos.Componentes.PanelTarjeta pnlMediosPago;
    private Vista.Estilos.Componentes.PanelTarjeta pnlTiposImpresion;
    private javax.swing.JMenuItem popBorrar;
    private javax.swing.JRadioButton rdCarta;
    private javax.swing.JRadioButton rdMediaCarta;
    private javax.swing.JRadioButton rdPos;
    private javax.swing.JScrollPane scrFormulario;
    private javax.swing.JScrollPane scrObservaciones;
    private javax.swing.JTabbedPane tapEgresos;
    private Vista.Estilos.Componentes.TablaEstilo tblComprobantes;
    private Vista.Estilos.Componentes.TablaEstilo tblConceptos;
    private Vista.Estilos.Componentes.TablaEstilo tblEgresos;
    private Vista.Estilos.Componentes.CampoTexto txtBanco;
    private Vista.Estilos.Componentes.CampoTexto txtCheque;
    private Vista.Estilos.Componentes.CampoTexto txtCodigo;
    private Vista.Estilos.Componentes.CampoTexto txtCodigoConcepto;
    private Vista.Estilos.Componentes.CampoTexto txtDescripcionConcepto;
    private Vista.Estilos.Componentes.CampoTexto txtEfectivo;
    private Vista.Estilos.Componentes.Etiqueta txtIVA;
    private Vista.Estilos.Componentes.CampoTexto txtIdCliente;
    private Vista.Estilos.Componentes.Etiqueta txtImpoconsumo;
    private Vista.Estilos.Componentes.CampoTexto txtNombreCliente;
    private javax.swing.JTextArea txtObservaciones;
    private Vista.Estilos.Componentes.Etiqueta txtSubTotal;
    private Vista.Estilos.Componentes.CampoTexto txtTarjetaCredito;
    private Vista.Estilos.Componentes.CampoTexto txtTelefono;
    private Vista.Estilos.Componentes.Etiqueta txtTotal;
    private Vista.Estilos.Componentes.CampoTexto txtTransferencia;
    // End of variables declaration//GEN-END:variables
}
