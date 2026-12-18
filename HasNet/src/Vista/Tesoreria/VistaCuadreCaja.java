package Vista.Tesoreria;

import Utilidades.DatosMaestra;
import Controlador.Alertas.ControladorAlertas;

import Impresiones.ImpresionesCuadreCaja.GeneradorReporteCuadreCaja;
import formularios.Ventas.*;
import clases.Instancias;
import clases.Ventas.ndCaja;
import clases.big;
import clases.metodosGenerales;
import Modelo.Tesoreria.ModeloDocumentoCuadre;
import Modelo.Tesoreria.ModeloResumenCuadre;
import Procesos.Tesoreria.Servicio.ServicioCuadreCaja;
import Validaciones.Tesoreria.squemaCuadreCaja;
import java.awt.Color;
import java.awt.Dimension;
import java.math.BigDecimal;
import java.util.List;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;

public class VistaCuadreCaja extends javax.swing.JInternalFrame {

    private static final int FILA_VENTAS_CONTADO = 0;
    private static final int FILA_VENTAS_CREDITO = 1;
    private static final int FILA_VENTAS_SISTECREDITO = 2;
    private static final int FILA_TOTAL_VENTAS = 3;
    private static final int FILA_ABONOS_CARTERA = 4;
    private static final int FILA_ABONOS_PLAN_SEPARE = 5;
    private static final int FILA_TOTAL_ABONOS = 6;
    private static final int FILA_CUOTAS_INICIALES = 7;
    private static final int FILA_GASTOS = 8;
    private static final int FILA_NC_REEMBOLSADAS = 9;
    private static final int FILA_NC_NO_REEMBOLSADAS = 10;
    private static final int FILA_INFORMATIVOS = 11;
    private static final int FILA_PLAN_SEPARES = 12;
    private static final java.util.Set<Integer> FILAS_TITULO = new java.util.HashSet<>(java.util.Arrays.asList(
            FILA_TOTAL_VENTAS, FILA_TOTAL_ABONOS, FILA_INFORMATIVOS));
    private static final Color COLOR_FILA_TITULO = new Color(222, 230, 239);
    private static final Color COLOR_TEXTO_TITULO = new Color(44, 62, 80);
    private static final int FILA_VENTAS_DOMICILIO = 13;
    private static final int FILA_PRODUCTO_DOMICILIO = 14;

    private static final int DESGLOSE_BASE = 0;
    private static final int DESGLOSE_EFECTIVO = 1;
    private static final int DESGLOSE_PROPINAS = 2;
    private static final int DESGLOSE_GASTOS = 3;
    private static final int DESGLOSE_NC_REEMBOLSADAS = 4;
    private static final int DESGLOSE_RECOGIDAS = 5;
    private static final int DESGLOSE_TOTAL = 6;

    private static final Color COLOR_CORRECTO = new Color(39, 174, 96);
    private static final Color COLOR_FALTANTE = new Color(192, 57, 43);
    private static final Color COLOR_SOBRANTE = new Color(230, 126, 34);

    private final ServicioCuadreCaja servicioCuadreCaja = new ServicioCuadreCaja();
    private final squemaCuadreCaja squemaCuadreCaja = new squemaCuadreCaja();

    Instancias instancias;
    metodosGenerales metodos = new metodosGenerales();
    private JComponent Barra = ((javax.swing.plaf.basic.BasicInternalFrameUI) getUI()).getNorthPane();

    DefaultTableModel modeloDocumento;
    private ModeloResumenCuadre resumen = new ModeloResumenCuadre();
    String simbolo = "";

    public VistaCuadreCaja() {
        initComponents();
        Vista.Estilos.TotalEnLetras.aplicar(txtTotal);

        instancias = Instancias.getInstancias();

        simbolo = instancias.getSimbolo();
        lbConsecutivo.setText("" + instancias.getSql().getNumConsecutivo("CUADRE")[0]);

        Barra = ((javax.swing.plaf.basic.BasicInternalFrameUI) getUI()).getNorthPane();
        Barra.setSize(0, 0);
        Barra.setPreferredSize(new Dimension(0, 0));
        setBorder(null);
        repaint();

        configurarFilasTitulo();

        modeloDocumento = (DefaultTableModel) tblDocumentos.getModel();
        tblDocumentos.setRowSorter(new TableRowSorter<>(modeloDocumento));

        Object[][] usuarios = instancias.getSql().getUsuarios();

        for (Object[] usuario : usuarios) {
            cmbUsuarios.addItem(usuario[0]);
        }

        cmbUsuarios.setSelectedItem(instancias.getUsuario());

        btnActualizarActionPerformed(null);
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jTabbedPane1 = new javax.swing.JTabbedPane();
        scrTotalizados = new javax.swing.JScrollPane();
        pnlTotalizadosCuaddreCaja = new Vista.Estilos.Componentes.PanelDesplazable();
        jPanel4 = new Vista.Estilos.Componentes.PanelTarjeta();
        lbNit18 = new Vista.Estilos.Componentes.Etiqueta();
        dtFechaCuadre = new datechooser.beans.DateChooserCombo();
        lbNit19 = new Vista.Estilos.Componentes.Etiqueta();
        cmbUsuarios = new Vista.Estilos.Componentes.CampoLista();
        lbNit12 = new Vista.Estilos.Componentes.Etiqueta();
        lbConsecutivo = new Vista.Estilos.Componentes.Etiqueta();
        btnGuardarBase = new Vista.Estilos.Componentes.BotonAccion();
        btnReimprimir1 = new Vista.Estilos.Componentes.BotonAccion();
        lbPendientes = new Vista.Estilos.Componentes.Etiqueta();
        lblBannerMovimientos = new Vista.Estilos.Componentes.Etiqueta();
        jScrollPane2 = new javax.swing.JScrollPane();
        tblMovimientos = new Vista.Estilos.Componentes.TablaEstilo();
        lblBannerCuadre = new Vista.Estilos.Componentes.Etiqueta();
        pnlCuadre = new Vista.Estilos.Componentes.PanelTarjeta();
        lbColMedio = new Vista.Estilos.Componentes.Etiqueta();
        lbColEsperado = new Vista.Estilos.Componentes.Etiqueta();
        lbColContado = new Vista.Estilos.Componentes.Etiqueta();
        lbColDiferencia = new Vista.Estilos.Componentes.Etiqueta();
        lbNit10 = new Vista.Estilos.Componentes.Etiqueta();
        lbNit9 = new Vista.Estilos.Componentes.Etiqueta();
        lbNit7 = new Vista.Estilos.Componentes.Etiqueta();
        lbNitTransferencia = new Vista.Estilos.Componentes.Etiqueta();
        lbNit8 = new Vista.Estilos.Componentes.Etiqueta();
        lbNit11 = new Vista.Estilos.Componentes.Etiqueta();
        lbEsperadoEfectivo = new Vista.Estilos.Componentes.Etiqueta();
        lbEsperadoCheque = new Vista.Estilos.Componentes.Etiqueta();
        lbEsperadoTarjeta = new Vista.Estilos.Componentes.Etiqueta();
        lbEsperadoTransferencia = new Vista.Estilos.Componentes.Etiqueta();
        lbEsperadoNotaCredito = new Vista.Estilos.Componentes.Etiqueta();
        lbTotalEsperado = new Vista.Estilos.Componentes.Etiqueta();
        txtEfectivo = new Vista.Estilos.Componentes.CampoTexto();
        txtCheque = new Vista.Estilos.Componentes.CampoTexto();
        txtTarjeta = new Vista.Estilos.Componentes.CampoTexto();
        txtTransferencia = new Vista.Estilos.Componentes.CampoTexto();
        txtNotaCredito = new Vista.Estilos.Componentes.CampoTexto();
        txtTotal = new Vista.Estilos.Componentes.Etiqueta();
        lbDifEfectivo = new Vista.Estilos.Componentes.Etiqueta();
        lbDifCheque = new Vista.Estilos.Componentes.Etiqueta();
        lbDifTarjeta = new Vista.Estilos.Componentes.Etiqueta();
        lbDifTransferencia = new Vista.Estilos.Componentes.Etiqueta();
        lbDifNotaCredito = new Vista.Estilos.Componentes.Etiqueta();
        lbDifTotal = new Vista.Estilos.Componentes.Etiqueta();
        jSeparator1 = new javax.swing.JSeparator();
        lblBannerEfectivo = new Vista.Estilos.Componentes.Etiqueta();
        jScrollPane4 = new javax.swing.JScrollPane();
        tblDesgloseEfectivo = new Vista.Estilos.Componentes.TablaEstilo();
        pnlResultado = new Vista.Estilos.Componentes.PanelTarjeta();
        mensaje = new Vista.Estilos.Componentes.Etiqueta();
        txtIndicadorValores = new Vista.Estilos.Componentes.CampoTexto();
        lbTituloLetras = new Vista.Estilos.Componentes.Etiqueta();
        lbLetras = new Vista.Estilos.Componentes.Etiqueta();
        pnlAcciones = new javax.swing.JPanel();
        btnActualizar = new Vista.Estilos.Componentes.BotonAccion();
        btnLimpiar = new Vista.Estilos.Componentes.BotonAccion();
        btnGuardarRecogidaParcial = new Vista.Estilos.Componentes.BotonAccion();
        btnGuardar = new Vista.Estilos.Componentes.BotonAccion();
        scrFormulario = new javax.swing.JScrollPane();
        pnlDetalleCuadreCaja = new javax.swing.JPanel();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblDocumentos = new Vista.Estilos.Componentes.TablaEstilo();

        setTitle("Factura");

        pnlTotalizadosCuaddreCaja.setBackground(new java.awt.Color(255, 255, 255));

        jPanel4.setTitulo("DATOS DEL CUADRE");

        lbNit18.setText("Fecha del cuadre:");
        lbNit18.setFont(new java.awt.Font("Arial", 1, 16)); // NOI18N

        dtFechaCuadre.setFieldFont(new java.awt.Font("Arial", java.awt.Font.PLAIN, 14));
        dtFechaCuadre.addSelectionChangedListener(new datechooser.events.SelectionChangedListener() {
            public void onSelectionChange(datechooser.events.SelectionChangedEvent evt) {
                dtFechaCuadreOnSelectionChange(evt);
            }
        });

        lbNit19.setText("Usuario:");
        lbNit19.setFont(new java.awt.Font("Arial", 1, 16)); // NOI18N

        cmbUsuarios.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        cmbUsuarios.addItemListener(new java.awt.event.ItemListener() {
            public void itemStateChanged(java.awt.event.ItemEvent evt) {
                cmbUsuariosItemStateChanged(evt);
            }
        });
        cmbUsuarios.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusGained(java.awt.event.FocusEvent evt) {
                cmbUsuariosFocusGained(evt);
            }
        });
        cmbUsuarios.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cmbUsuariosActionPerformed(evt);
            }
        });

        lbNit12.setBackground(new java.awt.Color(228, 232, 236));
        lbNit12.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lbNit12.setText("Cuadre No.");
        lbNit12.setFont(new java.awt.Font("Arial", 1, 15)); // NOI18N
        lbNit12.setOpaque(true);

        lbConsecutivo.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(184, 193, 202)));
        lbConsecutivo.setForeground(new java.awt.Color(192, 57, 43));
        lbConsecutivo.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lbConsecutivo.setText("1");
        lbConsecutivo.setFont(new java.awt.Font("Arial", 1, 20)); // NOI18N

        btnGuardarBase.setText("GUARDAR BASE");
        btnGuardarBase.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnGuardarBaseActionPerformed(evt);
            }
        });

        btnReimprimir1.setIcon(new javax.swing.ImageIcon(getClass().getResource("/imagenes/comun/imprimir.png"))); // NOI18N
        btnReimprimir1.setToolTipText("Imprimir bases del día");
        btnReimprimir1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnReimprimir1ActionPerformed(evt);
            }
        });

        lbPendientes.setBackground(new java.awt.Color(255, 243, 224));
        lbPendientes.setFont(new java.awt.Font("Arial", 1, 13)); // NOI18N
        lbPendientes.setForeground(new java.awt.Color(176, 96, 0));
        lbPendientes.setText("Hay documentos pendientes de días anteriores");
        lbPendientes.setOpaque(true);

        javax.swing.GroupLayout jPanel4Layout = new javax.swing.GroupLayout(jPanel4);
        jPanel4.setLayout(jPanel4Layout);
        jPanel4Layout.setHorizontalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addGap(10, 10, 10)
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lbPendientes, 0, 0, Short.MAX_VALUE)
                    .addGroup(jPanel4Layout.createSequentialGroup()
                        .addComponent(lbNit18, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(8, 8, 8)
                        .addComponent(dtFechaCuadre, javax.swing.GroupLayout.PREFERRED_SIZE, 130, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(30, 30, 30)
                        .addComponent(lbNit19, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(8, 8, 8)
                        .addComponent(cmbUsuarios, javax.swing.GroupLayout.PREFERRED_SIZE, 210, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnGuardarBase, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(3, 3, 3)
                        .addComponent(btnReimprimir1, javax.swing.GroupLayout.PREFERRED_SIZE, 47, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(lbNit12, javax.swing.GroupLayout.PREFERRED_SIZE, 110, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(0, 0, 0)
                        .addComponent(lbConsecutivo, javax.swing.GroupLayout.PREFERRED_SIZE, 90, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(10, 10, 10))
        );
        jPanel4Layout.setVerticalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addGap(2, 2, 2)
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                    .addComponent(lbNit18, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(dtFechaCuadre, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lbNit19, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(cmbUsuarios, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lbNit12, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lbConsecutivo, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnGuardarBase, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, 0, Short.MAX_VALUE)
                    .addComponent(btnReimprimir1, javax.swing.GroupLayout.PREFERRED_SIZE, 0, Short.MAX_VALUE))
                .addGap(4, 4, 4)
                .addComponent(lbPendientes, javax.swing.GroupLayout.PREFERRED_SIZE, 24, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(6, 6, 6))
        );

        lblBannerMovimientos.setBackground(new java.awt.Color(44, 62, 80));
        lblBannerMovimientos.setForeground(new java.awt.Color(255, 255, 255));
        lblBannerMovimientos.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblBannerMovimientos.setText("MOVIMIENTOS DEL DÍA");
        lblBannerMovimientos.setFont(new java.awt.Font("Arial", 1, 16)); // NOI18N
        lblBannerMovimientos.setOpaque(true);

        tblMovimientos.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {"Ventas de contado", null},
                {"Ventas a crédito", null},
                {"Ventas a sistecrédito", null},
                {"TOTAL VENTAS", null},
                {"Abonos cartera", null},
                {"Abonos plan separe", null},
                {"TOTAL ABONOS", null},
                {"Cuotas iniciales", null},
                {"Gastos", null},
                {"Notas crédito reembolsadas", null},
                {"Notas crédito no reembolsadas", null},
                {"INFORMATIVOS (no suman)", null},
                {"Plan separes generados", null},
                {"Ventas por domicilio", null},
                {"Producto domicilio", null}
            },
            new String [] {
                "Concepto", "Valor"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tblMovimientos.setFont(new java.awt.Font("Arial", 1, 14)); // NOI18N
        tblMovimientos.setRowHeight(24);
        tblMovimientos.getTableHeader().setResizingAllowed(false);
        tblMovimientos.getTableHeader().setReorderingAllowed(false);
        jScrollPane2.setViewportView(tblMovimientos);
        if (tblMovimientos.getColumnModel().getColumnCount() > 0) {
            tblMovimientos.getColumnModel().getColumn(1).setMinWidth(90);
            tblMovimientos.getColumnModel().getColumn(1).setPreferredWidth(120);
            tblMovimientos.getColumnModel().getColumn(1).setMaxWidth(150);
        }

        lblBannerCuadre.setBackground(new java.awt.Color(39, 174, 96));
        lblBannerCuadre.setForeground(new java.awt.Color(255, 255, 255));
        lblBannerCuadre.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblBannerCuadre.setText("CUADRE POR MEDIO DE PAGO  -  Escriba lo que contó en caja");
        lblBannerCuadre.setFont(new java.awt.Font("Arial", 1, 16)); // NOI18N
        lblBannerCuadre.setOpaque(true);

        lbColMedio.setForeground(new java.awt.Color(95, 107, 119));
        lbColMedio.setText("MEDIO DE PAGO");
        lbColMedio.setFont(new java.awt.Font("Arial", 1, 13)); // NOI18N

        lbColEsperado.setForeground(new java.awt.Color(95, 107, 119));
        lbColEsperado.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        lbColEsperado.setText("DEBE HABER");
        lbColEsperado.setFont(new java.awt.Font("Arial", 1, 13)); // NOI18N

        lbColContado.setForeground(new java.awt.Color(95, 107, 119));
        lbColContado.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        lbColContado.setText("USTED CONTÓ");
        lbColContado.setFont(new java.awt.Font("Arial", 1, 13)); // NOI18N

        lbColDiferencia.setForeground(new java.awt.Color(95, 107, 119));
        lbColDiferencia.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        lbColDiferencia.setText("DIFERENCIA");
        lbColDiferencia.setFont(new java.awt.Font("Arial", 1, 13)); // NOI18N

        lbNit10.setText("Efectivo");
        lbNit10.setFont(new java.awt.Font("Arial", 0, 17)); // NOI18N

        lbNit9.setText("Cheque");
        lbNit9.setFont(new java.awt.Font("Arial", 0, 17)); // NOI18N

        lbNit7.setText("Tarjeta");
        lbNit7.setFont(new java.awt.Font("Arial", 0, 17)); // NOI18N

        lbNitTransferencia.setText("Transferencia");
        lbNitTransferencia.setFont(new java.awt.Font("Arial", 0, 17)); // NOI18N

        lbNit8.setText("Nota crédito");
        lbNit8.setFont(new java.awt.Font("Arial", 0, 17)); // NOI18N

        lbNit11.setText("TOTAL");
        lbNit11.setFont(new java.awt.Font("Arial", 1, 20)); // NOI18N

        lbEsperadoEfectivo.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        lbEsperadoEfectivo.setText("$ 0");
        lbEsperadoEfectivo.setFont(new java.awt.Font("Arial", 0, 17)); // NOI18N

        lbEsperadoCheque.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        lbEsperadoCheque.setText("$ 0");
        lbEsperadoCheque.setFont(new java.awt.Font("Arial", 0, 17)); // NOI18N

        lbEsperadoTarjeta.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        lbEsperadoTarjeta.setText("$ 0");
        lbEsperadoTarjeta.setFont(new java.awt.Font("Arial", 0, 17)); // NOI18N

        lbEsperadoTransferencia.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        lbEsperadoTransferencia.setText("$ 0");
        lbEsperadoTransferencia.setFont(new java.awt.Font("Arial", 0, 17)); // NOI18N

        lbEsperadoNotaCredito.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        lbEsperadoNotaCredito.setText("$ 0");
        lbEsperadoNotaCredito.setFont(new java.awt.Font("Arial", 0, 17)); // NOI18N

        lbTotalEsperado.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        lbTotalEsperado.setText("$ 0");
        lbTotalEsperado.setFont(new java.awt.Font("Arial", 1, 20)); // NOI18N

        txtEfectivo.setHorizontalAlignment(javax.swing.JTextField.RIGHT);
        txtEfectivo.setText("$ 0");
        txtEfectivo.setFont(new java.awt.Font("Arial", 0, 18)); // NOI18N
        txtEfectivo.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtEfectivoActionPerformed(evt);
            }
        });
        txtEfectivo.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtEfectivoKeyReleased(evt);
            }
            public void keyTyped(java.awt.event.KeyEvent evt) {
                txtEfectivoKeyTyped(evt);
            }
        });

        txtCheque.setHorizontalAlignment(javax.swing.JTextField.RIGHT);
        txtCheque.setText("$ 0");
        txtCheque.setFont(new java.awt.Font("Arial", 0, 18)); // NOI18N
        txtCheque.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtChequeActionPerformed(evt);
            }
        });
        txtCheque.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                txtChequeKeyPressed(evt);
            }
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtChequeKeyReleased(evt);
            }
            public void keyTyped(java.awt.event.KeyEvent evt) {
                txtChequeKeyTyped(evt);
            }
        });

        txtTarjeta.setHorizontalAlignment(javax.swing.JTextField.RIGHT);
        txtTarjeta.setText("$ 0");
        txtTarjeta.setFont(new java.awt.Font("Arial", 0, 18)); // NOI18N
        txtTarjeta.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtTarjetaActionPerformed(evt);
            }
        });
        txtTarjeta.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtTarjetaKeyReleased(evt);
            }
            public void keyTyped(java.awt.event.KeyEvent evt) {
                txtTarjetaKeyTyped(evt);
            }
        });

        txtTransferencia.setHorizontalAlignment(javax.swing.JTextField.RIGHT);
        txtTransferencia.setText("$ 0");
        txtTransferencia.setFont(new java.awt.Font("Arial", 0, 18)); // NOI18N
        txtTransferencia.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtTransferenciaKeyReleased(evt);
            }
            public void keyTyped(java.awt.event.KeyEvent evt) {
                txtTransferenciaKeyTyped(evt);
            }
        });

        txtNotaCredito.setHorizontalAlignment(javax.swing.JTextField.RIGHT);
        txtNotaCredito.setText("$ 0");
        txtNotaCredito.setFont(new java.awt.Font("Arial", 0, 18)); // NOI18N
        txtNotaCredito.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtNotaCreditoActionPerformed(evt);
            }
        });
        txtNotaCredito.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtNotaCreditoKeyReleased(evt);
            }
            public void keyTyped(java.awt.event.KeyEvent evt) {
                txtNotaCreditoKeyTyped(evt);
            }
        });

        txtTotal.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        txtTotal.setText("$ 0");
        txtTotal.setFont(new java.awt.Font("Arial", 1, 20)); // NOI18N

        lbDifEfectivo.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        lbDifEfectivo.setText("$ 0");
        lbDifEfectivo.setFont(new java.awt.Font("Arial", 1, 16)); // NOI18N

        lbDifCheque.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        lbDifCheque.setText("$ 0");
        lbDifCheque.setFont(new java.awt.Font("Arial", 1, 16)); // NOI18N

        lbDifTarjeta.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        lbDifTarjeta.setText("$ 0");
        lbDifTarjeta.setFont(new java.awt.Font("Arial", 1, 16)); // NOI18N

        lbDifTransferencia.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        lbDifTransferencia.setText("$ 0");
        lbDifTransferencia.setFont(new java.awt.Font("Arial", 1, 16)); // NOI18N

        lbDifNotaCredito.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        lbDifNotaCredito.setText("$ 0");
        lbDifNotaCredito.setFont(new java.awt.Font("Arial", 1, 16)); // NOI18N

        lbDifTotal.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        lbDifTotal.setText("$ 0");
        lbDifTotal.setFont(new java.awt.Font("Arial", 1, 20)); // NOI18N

        jSeparator1.setForeground(new java.awt.Color(184, 193, 202));

        javax.swing.GroupLayout pnlCuadreLayout = new javax.swing.GroupLayout(pnlCuadre);
        pnlCuadre.setLayout(pnlCuadreLayout);
        pnlCuadreLayout.setHorizontalGroup(
            pnlCuadreLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlCuadreLayout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addGroup(pnlCuadreLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(pnlCuadreLayout.createSequentialGroup()
                        .addGroup(pnlCuadreLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(lbColMedio, javax.swing.GroupLayout.DEFAULT_SIZE, 141, Short.MAX_VALUE)
                            .addComponent(lbNit10, javax.swing.GroupLayout.DEFAULT_SIZE, 140, Short.MAX_VALUE)
                            .addComponent(lbNit9, javax.swing.GroupLayout.DEFAULT_SIZE, 140, Short.MAX_VALUE)
                            .addComponent(lbNit7, javax.swing.GroupLayout.DEFAULT_SIZE, 140, Short.MAX_VALUE)
                            .addComponent(lbNitTransferencia, javax.swing.GroupLayout.DEFAULT_SIZE, 140, Short.MAX_VALUE)
                            .addComponent(lbNit8, javax.swing.GroupLayout.DEFAULT_SIZE, 140, Short.MAX_VALUE)
                            .addComponent(lbNit11, javax.swing.GroupLayout.DEFAULT_SIZE, 140, Short.MAX_VALUE))
                        .addGap(10, 10, 10)
                        .addGroup(pnlCuadreLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(lbColEsperado, javax.swing.GroupLayout.DEFAULT_SIZE, 151, Short.MAX_VALUE)
                            .addComponent(lbEsperadoEfectivo, javax.swing.GroupLayout.DEFAULT_SIZE, 150, Short.MAX_VALUE)
                            .addComponent(lbEsperadoCheque, javax.swing.GroupLayout.DEFAULT_SIZE, 150, Short.MAX_VALUE)
                            .addComponent(lbEsperadoTarjeta, javax.swing.GroupLayout.DEFAULT_SIZE, 150, Short.MAX_VALUE)
                            .addComponent(lbEsperadoTransferencia, javax.swing.GroupLayout.DEFAULT_SIZE, 150, Short.MAX_VALUE)
                            .addComponent(lbEsperadoNotaCredito, javax.swing.GroupLayout.DEFAULT_SIZE, 150, Short.MAX_VALUE)
                            .addComponent(lbTotalEsperado, javax.swing.GroupLayout.DEFAULT_SIZE, 150, Short.MAX_VALUE))
                        .addGap(10, 10, 10)
                        .addGroup(pnlCuadreLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(lbColContado, javax.swing.GroupLayout.DEFAULT_SIZE, 171, Short.MAX_VALUE)
                            .addComponent(txtEfectivo, javax.swing.GroupLayout.DEFAULT_SIZE, 170, Short.MAX_VALUE)
                            .addComponent(txtCheque, javax.swing.GroupLayout.DEFAULT_SIZE, 170, Short.MAX_VALUE)
                            .addComponent(txtTarjeta, javax.swing.GroupLayout.DEFAULT_SIZE, 170, Short.MAX_VALUE)
                            .addComponent(txtTransferencia, javax.swing.GroupLayout.DEFAULT_SIZE, 170, Short.MAX_VALUE)
                            .addComponent(txtNotaCredito, javax.swing.GroupLayout.DEFAULT_SIZE, 170, Short.MAX_VALUE)
                            .addComponent(txtTotal, javax.swing.GroupLayout.DEFAULT_SIZE, 170, Short.MAX_VALUE))
                        .addGap(10, 10, 10)
                        .addGroup(pnlCuadreLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(lbColDiferencia, javax.swing.GroupLayout.DEFAULT_SIZE, 151, Short.MAX_VALUE)
                            .addComponent(lbDifEfectivo, javax.swing.GroupLayout.DEFAULT_SIZE, 150, Short.MAX_VALUE)
                            .addComponent(lbDifCheque, javax.swing.GroupLayout.DEFAULT_SIZE, 150, Short.MAX_VALUE)
                            .addComponent(lbDifTarjeta, javax.swing.GroupLayout.DEFAULT_SIZE, 150, Short.MAX_VALUE)
                            .addComponent(lbDifTransferencia, javax.swing.GroupLayout.DEFAULT_SIZE, 150, Short.MAX_VALUE)
                            .addComponent(lbDifNotaCredito, javax.swing.GroupLayout.DEFAULT_SIZE, 150, Short.MAX_VALUE)
                            .addComponent(lbDifTotal, javax.swing.GroupLayout.DEFAULT_SIZE, 150, Short.MAX_VALUE)))
                    .addComponent(jSeparator1))
                .addGap(12, 12, 12))
        );
        pnlCuadreLayout.setVerticalGroup(
            pnlCuadreLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlCuadreLayout.createSequentialGroup()
                .addGap(6, 6, 6)
                .addGroup(pnlCuadreLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                    .addComponent(lbColMedio, javax.swing.GroupLayout.PREFERRED_SIZE, 20, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lbColEsperado, javax.swing.GroupLayout.PREFERRED_SIZE, 20, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lbColContado, javax.swing.GroupLayout.PREFERRED_SIZE, 20, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lbColDiferencia, javax.swing.GroupLayout.PREFERRED_SIZE, 20, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(3, 3, 3)
                .addGroup(pnlCuadreLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                    .addComponent(lbNit10, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lbEsperadoEfectivo, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtEfectivo, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lbDifEfectivo, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(3, 3, 3)
                .addGroup(pnlCuadreLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                    .addComponent(lbNit9, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lbEsperadoCheque, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtCheque, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lbDifCheque, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(3, 3, 3)
                .addGroup(pnlCuadreLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                    .addComponent(lbNit7, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lbEsperadoTarjeta, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtTarjeta, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lbDifTarjeta, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(3, 3, 3)
                .addGroup(pnlCuadreLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                    .addComponent(lbNitTransferencia, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lbEsperadoTransferencia, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtTransferencia, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lbDifTransferencia, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(3, 3, 3)
                .addGroup(pnlCuadreLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                    .addComponent(lbNit8, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lbEsperadoNotaCredito, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtNotaCredito, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lbDifNotaCredito, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(6, 6, 6)
                .addComponent(jSeparator1, javax.swing.GroupLayout.PREFERRED_SIZE, 2, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(6, 6, 6)
                .addGroup(pnlCuadreLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                    .addComponent(lbNit11, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lbTotalEsperado, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtTotal, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lbDifTotal, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(6, 6, 6))
        );

        lblBannerEfectivo.setBackground(new java.awt.Color(36, 90, 129));
        lblBannerEfectivo.setForeground(new java.awt.Color(255, 255, 255));
        lblBannerEfectivo.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblBannerEfectivo.setText("¿DE DÓNDE SALE EL EFECTIVO QUE DEBE HABER?");
        lblBannerEfectivo.setFont(new java.awt.Font("Arial", 1, 16)); // NOI18N
        lblBannerEfectivo.setOpaque(true);

        tblDesgloseEfectivo.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {"(+) Base de caja", null},
                {"(+) Efectivo recibido en ventas, abonos y cuotas iniciales", null},
                {"(+) Propinas", null},
                {"(-) Gastos pagados", null},
                {"(-) Notas crédito reembolsadas", null},
                {"(-) Recogidas parciales", null},
                {"(=) EFECTIVO QUE DEBE HABER EN CAJA", null}
            },
            new String [] {
                "Concepto", "Valor"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tblDesgloseEfectivo.setFont(new java.awt.Font("Arial", 1, 14)); // NOI18N
        tblDesgloseEfectivo.setRowHeight(22);
        tblDesgloseEfectivo.getTableHeader().setResizingAllowed(false);
        tblDesgloseEfectivo.getTableHeader().setReorderingAllowed(false);
        jScrollPane4.setViewportView(tblDesgloseEfectivo);
        if (tblDesgloseEfectivo.getColumnModel().getColumnCount() > 0) {
            tblDesgloseEfectivo.getColumnModel().getColumn(1).setMinWidth(110);
            tblDesgloseEfectivo.getColumnModel().getColumn(1).setPreferredWidth(150);
            tblDesgloseEfectivo.getColumnModel().getColumn(1).setMaxWidth(170);
        }

        pnlResultado.setTitulo("RESULTADO DEL CUADRE");

        mensaje.setBackground(new java.awt.Color(204, 255, 204));
        mensaje.setForeground(new java.awt.Color(0, 102, 0));
        mensaje.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        mensaje.setText("CUADRE DE CAJA CORRECTO");
        mensaje.setFont(new java.awt.Font("Arial", 1, 15)); // NOI18N
        mensaje.setOpaque(true);

        txtIndicadorValores.setEditable(false);
        txtIndicadorValores.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        txtIndicadorValores.setFont(new java.awt.Font("Arial", 1, 18)); // NOI18N
        txtIndicadorValores.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtIndicadorValoresActionPerformed(evt);
            }
        });

        lbTituloLetras.setForeground(new java.awt.Color(95, 107, 119));
        lbTituloLetras.setText("TOTAL CONTADO EN LETRAS");
        lbTituloLetras.setFont(new java.awt.Font("Arial", 1, 13)); // NOI18N

        lbLetras.setText("CERO PESOS");
        lbLetras.setVerticalAlignment(javax.swing.SwingConstants.TOP);
        lbLetras.setFont(new java.awt.Font("Arial", 1, 16)); // NOI18N

        javax.swing.GroupLayout pnlResultadoLayout = new javax.swing.GroupLayout(pnlResultado);
        pnlResultado.setLayout(pnlResultadoLayout);
        pnlResultadoLayout.setHorizontalGroup(
            pnlResultadoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlResultadoLayout.createSequentialGroup()
                .addGap(10, 10, 10)
                .addComponent(mensaje, javax.swing.GroupLayout.PREFERRED_SIZE, 300, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(6, 6, 6)
                .addComponent(txtIndicadorValores, javax.swing.GroupLayout.PREFERRED_SIZE, 210, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(20, 20, 20)
                .addGroup(pnlResultadoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lbTituloLetras, javax.swing.GroupLayout.DEFAULT_SIZE, 494, Short.MAX_VALUE)
                    .addComponent(lbLetras, javax.swing.GroupLayout.DEFAULT_SIZE, 480, Short.MAX_VALUE))
                .addGap(10, 10, 10))
        );
        pnlResultadoLayout.setVerticalGroup(
            pnlResultadoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlResultadoLayout.createSequentialGroup()
                .addGap(2, 2, 2)
                .addGroup(pnlResultadoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(pnlResultadoLayout.createSequentialGroup()
                        .addGap(10, 10, 10)
                        .addGroup(pnlResultadoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                            .addComponent(mensaje, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(txtIndicadorValores, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE)))
                    .addGroup(pnlResultadoLayout.createSequentialGroup()
                        .addComponent(lbTituloLetras, javax.swing.GroupLayout.PREFERRED_SIZE, 18, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(2, 2, 2)
                        .addComponent(lbLetras, javax.swing.GroupLayout.DEFAULT_SIZE, 38, Short.MAX_VALUE)))
                .addGap(6, 6, 6))
        );

        pnlAcciones.setBackground(new java.awt.Color(255, 255, 255));

        btnActualizar.setText("ACTUALIZAR ");
        btnActualizar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnActualizarActionPerformed(evt);
            }
        });

        btnLimpiar.setText("LIMPIAR");
        btnLimpiar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnLimpiarActionPerformed(evt);
            }
        });

        btnGuardarRecogidaParcial.setText("GUARDAR RECOGIDA PARCIAL");
        btnGuardarRecogidaParcial.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnGuardarRecogidaParcialActionPerformed(evt);
            }
        });

        btnGuardar.setText("GUARDAR CUADRE");
        btnGuardar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnGuardarActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout pnlAccionesLayout = new javax.swing.GroupLayout(pnlAcciones);
        pnlAcciones.setLayout(pnlAccionesLayout);
        pnlAccionesLayout.setHorizontalGroup(
            pnlAccionesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlAccionesLayout.createSequentialGroup()
                .addComponent(btnActualizar, javax.swing.GroupLayout.PREFERRED_SIZE, 130, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(6, 6, 6)
                .addComponent(btnLimpiar, javax.swing.GroupLayout.PREFERRED_SIZE, 125, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 252, Short.MAX_VALUE)
                .addComponent(btnGuardarRecogidaParcial, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(btnGuardar, javax.swing.GroupLayout.PREFERRED_SIZE, 171, javax.swing.GroupLayout.PREFERRED_SIZE))
        );
        pnlAccionesLayout.setVerticalGroup(
            pnlAccionesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlAccionesLayout.createSequentialGroup()
                .addGroup(pnlAccionesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                    .addComponent(btnActualizar, javax.swing.GroupLayout.PREFERRED_SIZE, 42, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnLimpiar, javax.swing.GroupLayout.PREFERRED_SIZE, 42, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnGuardarRecogidaParcial, javax.swing.GroupLayout.PREFERRED_SIZE, 42, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnGuardar, javax.swing.GroupLayout.PREFERRED_SIZE, 42, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(0, 0, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout pnlTotalizadosCuaddreCajaLayout = new javax.swing.GroupLayout(pnlTotalizadosCuaddreCaja);
        pnlTotalizadosCuaddreCaja.setLayout(pnlTotalizadosCuaddreCajaLayout);
        pnlTotalizadosCuaddreCajaLayout.setHorizontalGroup(
            pnlTotalizadosCuaddreCajaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlTotalizadosCuaddreCajaLayout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGroup(pnlTotalizadosCuaddreCajaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addGroup(pnlTotalizadosCuaddreCajaLayout.createSequentialGroup()
                        .addGroup(pnlTotalizadosCuaddreCajaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(lblBannerMovimientos, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(jScrollPane2, javax.swing.GroupLayout.DEFAULT_SIZE, 370, Short.MAX_VALUE))
                        .addGap(12, 12, 12)
                        .addGroup(pnlTotalizadosCuaddreCajaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(lblBannerCuadre, javax.swing.GroupLayout.PREFERRED_SIZE, 678, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(pnlCuadre, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(lblBannerEfectivo, javax.swing.GroupLayout.PREFERRED_SIZE, 678, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jScrollPane4, javax.swing.GroupLayout.PREFERRED_SIZE, 678, javax.swing.GroupLayout.PREFERRED_SIZE)))
                    .addComponent(pnlResultado, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(pnlAcciones, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jPanel4, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        pnlTotalizadosCuaddreCajaLayout.setVerticalGroup(
            pnlTotalizadosCuaddreCajaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlTotalizadosCuaddreCajaLayout.createSequentialGroup()
                .addGap(8, 8, 8)
                .addComponent(jPanel4, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(8, 8, 8)
                .addGroup(pnlTotalizadosCuaddreCajaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(pnlTotalizadosCuaddreCajaLayout.createSequentialGroup()
                        .addComponent(lblBannerMovimientos, javax.swing.GroupLayout.PREFERRED_SIZE, 26, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(0, 0, 0)
                        .addComponent(jScrollPane2))
                    .addGroup(pnlTotalizadosCuaddreCajaLayout.createSequentialGroup()
                        .addComponent(lblBannerCuadre, javax.swing.GroupLayout.PREFERRED_SIZE, 26, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(0, 0, 0)
                        .addComponent(pnlCuadre, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(8, 8, 8)
                        .addComponent(lblBannerEfectivo, javax.swing.GroupLayout.PREFERRED_SIZE, 26, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(0, 0, 0)
                        .addComponent(jScrollPane4, javax.swing.GroupLayout.DEFAULT_SIZE, 230, Short.MAX_VALUE)))
                .addGap(8, 8, 8)
                .addComponent(pnlResultado, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(6, 6, 6)
                .addComponent(pnlAcciones, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(8, 8, 8))
        );

        scrTotalizados.setViewportView(pnlTotalizadosCuaddreCaja);

        jTabbedPane1.addTab("Totalizados del cuadre de caja", scrTotalizados);

        pnlDetalleCuadreCaja.setBackground(new java.awt.Color(255, 255, 255));

        tblDocumentos.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Documento", "Efectivo", "Tarjeta", "Cheque", "NC", "TOTAL", "id", "Cuota Inicial", "Terminal", ".-.", "Forma Pago", "TarjetaCredito", "Lugar", "Propina", "sisteCredito"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false, false, true, true, true, true, true, true, true, true
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tblDocumentos.setEnabled(false);
        tblDocumentos.setFont(new java.awt.Font("Arial", 0, 18)); // NOI18N
        tblDocumentos.setRowHeight(25);
        tblDocumentos.getTableHeader().setResizingAllowed(false);
        tblDocumentos.getTableHeader().setReorderingAllowed(false);
        tblDocumentos.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tblDocumentosMouseClicked(evt);
            }
            public void mousePressed(java.awt.event.MouseEvent evt) {
                tblDocumentosMousePressed(evt);
            }
        });
        jScrollPane1.setViewportView(tblDocumentos);
        if (tblDocumentos.getColumnModel().getColumnCount() > 0) {
            tblDocumentos.getColumnModel().getColumn(0).setMinWidth(180);
            tblDocumentos.getColumnModel().getColumn(0).setPreferredWidth(230);
            tblDocumentos.getColumnModel().getColumn(0).setMaxWidth(300);
            tblDocumentos.getColumnModel().getColumn(1).setMinWidth(0);
            tblDocumentos.getColumnModel().getColumn(1).setPreferredWidth(0);
            tblDocumentos.getColumnModel().getColumn(1).setMaxWidth(0);
            tblDocumentos.getColumnModel().getColumn(2).setMinWidth(0);
            tblDocumentos.getColumnModel().getColumn(2).setPreferredWidth(0);
            tblDocumentos.getColumnModel().getColumn(2).setMaxWidth(0);
            tblDocumentos.getColumnModel().getColumn(3).setMinWidth(0);
            tblDocumentos.getColumnModel().getColumn(3).setPreferredWidth(0);
            tblDocumentos.getColumnModel().getColumn(3).setMaxWidth(0);
            tblDocumentos.getColumnModel().getColumn(4).setResizable(false);
            tblDocumentos.getColumnModel().getColumn(4).setMinWidth(0);
            tblDocumentos.getColumnModel().getColumn(4).setPreferredWidth(0);
            tblDocumentos.getColumnModel().getColumn(4).setMaxWidth(0);
            tblDocumentos.getColumnModel().getColumn(5).setResizable(false);
            tblDocumentos.getColumnModel().getColumn(6).setMinWidth(0);
            tblDocumentos.getColumnModel().getColumn(6).setPreferredWidth(0);
            tblDocumentos.getColumnModel().getColumn(6).setMaxWidth(0);
            tblDocumentos.getColumnModel().getColumn(8).setMinWidth(130);
            tblDocumentos.getColumnModel().getColumn(8).setPreferredWidth(150);
            tblDocumentos.getColumnModel().getColumn(8).setMaxWidth(180);
            tblDocumentos.getColumnModel().getColumn(9).setMinWidth(0);
            tblDocumentos.getColumnModel().getColumn(9).setPreferredWidth(0);
            tblDocumentos.getColumnModel().getColumn(9).setMaxWidth(0);
            tblDocumentos.getColumnModel().getColumn(10).setMinWidth(180);
            tblDocumentos.getColumnModel().getColumn(10).setPreferredWidth(180);
            tblDocumentos.getColumnModel().getColumn(10).setMaxWidth(180);
            tblDocumentos.getColumnModel().getColumn(11).setMinWidth(0);
            tblDocumentos.getColumnModel().getColumn(11).setPreferredWidth(0);
            tblDocumentos.getColumnModel().getColumn(11).setMaxWidth(0);
            tblDocumentos.getColumnModel().getColumn(12).setMinWidth(0);
            tblDocumentos.getColumnModel().getColumn(12).setPreferredWidth(0);
            tblDocumentos.getColumnModel().getColumn(12).setMaxWidth(0);
            tblDocumentos.getColumnModel().getColumn(13).setMinWidth(100);
            tblDocumentos.getColumnModel().getColumn(13).setPreferredWidth(130);
            tblDocumentos.getColumnModel().getColumn(13).setMaxWidth(160);
            tblDocumentos.getColumnModel().getColumn(14).setMinWidth(0);
            tblDocumentos.getColumnModel().getColumn(14).setPreferredWidth(0);
            tblDocumentos.getColumnModel().getColumn(14).setMaxWidth(0);
        }

        javax.swing.GroupLayout pnlDetalleCuadreCajaLayout = new javax.swing.GroupLayout(pnlDetalleCuadreCaja);
        pnlDetalleCuadreCaja.setLayout(pnlDetalleCuadreCajaLayout);
        pnlDetalleCuadreCajaLayout.setHorizontalGroup(
            pnlDetalleCuadreCajaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlDetalleCuadreCajaLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 1058, Short.MAX_VALUE)
                .addContainerGap())
        );
        pnlDetalleCuadreCajaLayout.setVerticalGroup(
            pnlDetalleCuadreCajaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlDetalleCuadreCajaLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 692, Short.MAX_VALUE)
                .addContainerGap())
        );

        scrFormulario.setViewportView(pnlDetalleCuadreCaja);

        jTabbedPane1.addTab("Detalle del cuadre de caja", scrFormulario);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jTabbedPane1)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                .addGap(5, 5, 5)
                .addComponent(jTabbedPane1))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void txtTarjetaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtTarjetaActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtTarjetaActionPerformed

    private void txtNotaCreditoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtNotaCreditoActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtNotaCreditoActionPerformed

    private void txtChequeActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtChequeActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtChequeActionPerformed

    private void txtEfectivoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtEfectivoActionPerformed
        formatearCampo(txtEfectivo);
    }//GEN-LAST:event_txtEfectivoActionPerformed

    private void txtChequeKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtChequeKeyReleased
        formatearCampo(txtCheque);
    }//GEN-LAST:event_txtChequeKeyReleased

    private void txtTarjetaKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtTarjetaKeyReleased
        formatearCampo(txtTarjeta);
    }//GEN-LAST:event_txtTarjetaKeyReleased

    private void txtNotaCreditoKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtNotaCreditoKeyReleased
        formatearCampo(txtNotaCredito);
    }//GEN-LAST:event_txtNotaCreditoKeyReleased

    private void txtEfectivoKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtEfectivoKeyReleased
        formatearCampo(txtEfectivo);
    }//GEN-LAST:event_txtEfectivoKeyReleased

    private void txtEfectivoKeyTyped(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtEfectivoKeyTyped
        metodos.soloNum(evt);
    }//GEN-LAST:event_txtEfectivoKeyTyped

    private void txtChequeKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtChequeKeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtChequeKeyPressed

    private void txtChequeKeyTyped(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtChequeKeyTyped
        metodos.soloNum(evt);
    }//GEN-LAST:event_txtChequeKeyTyped

    private void txtTarjetaKeyTyped(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtTarjetaKeyTyped
        metodos.soloNum(evt);
    }//GEN-LAST:event_txtTarjetaKeyTyped

    private void txtTransferenciaKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtTransferenciaKeyReleased
        formatearCampo(txtTransferencia);
    }//GEN-LAST:event_txtTransferenciaKeyReleased

    private void txtTransferenciaKeyTyped(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtTransferenciaKeyTyped
        metodos.soloNum(evt);
    }//GEN-LAST:event_txtTransferenciaKeyTyped

    private void txtNotaCreditoKeyTyped(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtNotaCreditoKeyTyped
        metodos.soloNum(evt);
    }//GEN-LAST:event_txtNotaCreditoKeyTyped

    private void txtIndicadorValoresActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtIndicadorValoresActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtIndicadorValoresActionPerformed

    private void btnGuardarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnGuardarActionPerformed
        cargarTotalesCuadreCaja();

        BigDecimal totalFacturas = resumen.getTotalVentas();
        int congeladas = instancias.getSql().getDatosCongelada().length;

        BigDecimal efectivoContado = big.getMoneda(txtEfectivo.getText());
        BigDecimal chequeContado = big.getMoneda(txtCheque.getText());
        BigDecimal tarjetaContada = big.getMoneda(txtTarjeta.getText());
        BigDecimal transferenciaContada = big.getMoneda(txtTransferencia.getText());
        BigDecimal notaCreditoContada = big.getMoneda(txtNotaCredito.getText());

        boolean hayMovimientos = !resumen.getDocumentos().isEmpty()
                || resumen.getBase().signum() != 0 || resumen.getRecogidaPendiente().signum() != 0;

        if (!squemaCuadreCaja.validacionesCuadre(hayMovimientos, congeladas, instancias.getConfiguraciones().isRestaurante())) {
            return;
        }

        if (ControladorAlertas.option("¿Desea continuar?")) {
            String documento = "CUADRE-" + instancias.getSql().getNumConsecutivo("CUADRE")[0];
            String usuario = instancias.getUsuario();
            String fecha = metodos.desdeDate(dtFechaCuadre.getCurrent());

            if (instancias.getUsuario().equals("ADMIN")) {
                usuario = cmbUsuarios.getSelectedItem().toString();
            }

            BigDecimal totalContado = efectivoContado.add(chequeContado).add(tarjetaContada).add(transferenciaContada).add(notaCreditoContada);
            BigDecimal recogidaPendiente = resumen.getRecogidaPendiente();
            BigDecimal diferencia = totalContado.subtract(resumen.getTotalEsperado());
            BigDecimal base = resumen.getBase();
            BigDecimal totalEfectivo = resumen.getEfectivoEsperado().add(base);

            Object[] vector = {documento, fecha, metodosGenerales.hora(), efectivoContado,
                tarjetaContada, chequeContado, notaCreditoContada, "cajero",
                totalContado.add(recogidaPendiente), totalFacturas.add(resumen.getTotalAbonos()), diferencia,
                usuario, instancias.getTerminal(), resumen.getGastosRegistrados(), recogidaPendiente,
                base, totalFacturas, resumen.getVentasCredito(),
                resumen.getVentasContado(), resumen.getNotasCreditoRealizadas(), totalEfectivo, resumen.getCheque(), resumen.getTarjeta(),
                resumen.getNotasCreditoRecibidas(), resumen.getContContado(), resumen.getContCredito(), resumen.getContNcRecibidas(),
                resumen.getContNcRealizadas(), resumen.getContEfectivo(), resumen.getContCheque(), resumen.getContTarjeta(), resumen.getContAbonos(),
                resumen.getTotalAbonos(), resumen.getPrimeraFactura(), resumen.getUltimaFactura(), resumen.getPrimerAbono(), resumen.getUltimoAbono(),
                resumen.getFacturasPlanSepare(), resumen.getCuotasIniciales(), resumen.getContCuotasIniciales(), resumen.getContGastos(),
                resumen.getNotasCreditoReembolsadas(), resumen.getContNcReembolsadas(), BigDecimal.ZERO, resumen.getAbonosCartera(),
                resumen.getAbonosPlanSepare(), resumen.getVentasDomicilio(), resumen.getProductoDomicilio(), resumen.getPropinas(),
                resumen.getVentasSistecredito(), transferenciaContada, resumen.getTransferencia(), resumen.getContTransferencia(),
                resumen.getGastosEfectivo()
            };

            ndCaja nodo = metodos.llenarCaja(vector);

            if (!instancias.getSql().agregarCuadreCaja(nodo)) {
                ControladorAlertas.alertFail("Hubo un problema al guardar el cuadre");
                return;
            }

            String fechaConsulta = metodos.fechaConsulta(metodos.desdeDate2(dtFechaCuadre.getCurrent()));
            if (!servicioCuadreCaja.marcarDocumentosCuadrados(documento, fechaConsulta, obtenerUsuarioCuadre())) {
                ControladorAlertas.alertFail("Error al actualizar el estado de los documentos del cuadre, llamar a soporte técnico.");
                return;
            }

            modeloDocumento.setRowCount(0);

            if (!instancias.getSql().aumentarConsecutivo("CUADRE", Integer.parseInt((String) instancias.getSql().getNumConsecutivo("CUADRE")[0]) + 1)) {
                ControladorAlertas.alertFail("Hubo un problema al guardar en el consecutivo del cuadre");
            }

            ControladorAlertas.alertSuccess("Cuadre exitoso");

            lbConsecutivo.setText((String) instancias.getSql().getNumConsecutivo("CUADRE")[0]);

            btnLimpiarActionPerformed(evt);
            limpiarTablasCuadreCaja();

            String tipoImpresion = "";
            if (DatosMaestra.getTipoImpresionPredeterminado().equals("pos")) {
                tipoImpresion = "Pos";
            }

            new GeneradorReporteCuadreCaja(instancias).verCuadreCaja(documento, tipoImpresion, instancias.getInformacionEmpresa());

            if (DatosMaestra.isImprimirCuadreFiscal()) {
                new GeneradorReporteCuadreCaja(instancias).verCuadreFiscal(documento, instancias.getInformacionEmpresa());
            }
        }
    }//GEN-LAST:event_btnGuardarActionPerformed

    private void btnLimpiarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLimpiarActionPerformed
        txtEfectivo.setText("$ 0");
        txtCheque.setText("$ 0");
        txtTarjeta.setText("$ 0");
        txtTransferencia.setText("$ 0");
        txtNotaCredito.setText("$ 0");
        calcularTotal();
    }//GEN-LAST:event_btnLimpiarActionPerformed

    private void btnActualizarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnActualizarActionPerformed
        cargarTotalesCuadreCaja();
    }//GEN-LAST:event_btnActualizarActionPerformed

    private void btnGuardarRecogidaParcialActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnGuardarRecogidaParcialActionPerformed
        if (!instancias.getUsuario().equals("ADMIN")) {
            dlgPedirContrasena contrasena = new dlgPedirContrasena(null, true, "caja");
            contrasena.setLocationRelativeTo(null);
            contrasena.setVisible(true);
        } else {
            dlgRecogidaParcial parcial = new dlgRecogidaParcial(null, true, "caja");
            parcial.setLocationRelativeTo(null);
            parcial.setVisible(true);
        }

    }//GEN-LAST:event_btnGuardarRecogidaParcialActionPerformed

    private void btnGuardarBaseActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnGuardarBaseActionPerformed
        if (!instancias.getUsuario().equals("ADMIN")) {
            dlgPedirContrasena contrasena = new dlgPedirContrasena(null, true, "cajaBase");
            contrasena.setLocationRelativeTo(null);
            contrasena.setVisible(true);
        } else {
            dlgRecogidaParcial parcial = new dlgRecogidaParcial(null, true, "cajaBase");
            parcial.setLocationRelativeTo(null);
            parcial.setVisible(true);
        }
    }//GEN-LAST:event_btnGuardarBaseActionPerformed

    private void cmbUsuariosItemStateChanged(java.awt.event.ItemEvent evt) {//GEN-FIRST:event_cmbUsuariosItemStateChanged
        cargarTotalesCuadreCaja();
    }//GEN-LAST:event_cmbUsuariosItemStateChanged

    private void cmbUsuariosFocusGained(java.awt.event.FocusEvent evt) {//GEN-FIRST:event_cmbUsuariosFocusGained
        if (!instancias.getUsuario().equals("ADMIN")) {
            dtFechaCuadre.requestFocus();
            ControladorAlertas.alertFail("No tiene permisos para abrir esta lista");
        }
    }//GEN-LAST:event_cmbUsuariosFocusGained

    private void btnReimprimir1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnReimprimir1ActionPerformed
        if (instancias.getUsuario().equals("ADMIN")) {
            new GeneradorReporteCuadreCaja(instancias).verBase(" where fecha = '" + metodos.desdeDate(dtFechaCuadre.getCurrent()) + "' ;", instancias.getInformacionEmpresa());
        } else {
            new GeneradorReporteCuadreCaja(instancias).verBase(" where usuario ='" + Instancias.getInstancias().getUsuario() + "'  and fecha = '" + metodos.desdeDate(dtFechaCuadre.getCurrent()) + "' ;", instancias.getInformacionEmpresa());
        }
    }//GEN-LAST:event_btnReimprimir1ActionPerformed

    private void cmbUsuariosActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbUsuariosActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_cmbUsuariosActionPerformed

    private void tblDocumentosMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tblDocumentosMouseClicked

    }//GEN-LAST:event_tblDocumentosMouseClicked

    private void tblDocumentosMousePressed(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tblDocumentosMousePressed
        // TODO add your handling code here:
    }//GEN-LAST:event_tblDocumentosMousePressed

    private void dtFechaCuadreOnSelectionChange(datechooser.events.SelectionChangedEvent evt) {//GEN-FIRST:event_dtFechaCuadreOnSelectionChange
        cargarTotalesCuadreCaja();
    }//GEN-LAST:event_dtFechaCuadreOnSelectionChange

    public void actualizar() {
        btnActualizarActionPerformed(null);
    }

    public void desdeCajaPendiente(String usuario, String fecha) {
        cmbUsuarios.setSelectedItem(usuario);
        dtFechaCuadre.setSelectedDate(metodos.haciaDate(metodos.fecha3(fecha)));
    }

    private void formatearCampo(javax.swing.JTextField campo) {
        if (campo.getText().equals("") || campo.getText().equals(this.simbolo) || campo.getText().equals(this.simbolo + " ")) {
            campo.setText("0");
        }

        campo.setText(big.setMoneda(big.getMoneda(campo.getText())));
        calcularTotal();
    }

    public void calcularTotal() {
        BigDecimal efectivo = big.getMoneda(txtEfectivo.getText());
        BigDecimal cheque = big.getMoneda(txtCheque.getText());
        BigDecimal tarjeta = big.getMoneda(txtTarjeta.getText());
        BigDecimal transferencia = big.getMoneda(txtTransferencia.getText());
        BigDecimal notaCredito = big.getMoneda(txtNotaCredito.getText());
        BigDecimal totalContado = efectivo.add(cheque).add(tarjeta).add(transferencia).add(notaCredito);

        txtTotal.setText(big.setMoneda(totalContado));
        String letras = Vista.Estilos.TotalEnLetras.enLetras(big.setMoneda(totalContado));
        lbLetras.setText("<html>" + (letras == null ? "" : letras) + "</html>");

        mostrarDiferencia(lbDifEfectivo, efectivo.subtract(resumen.getEfectivoEnCaja()));
        mostrarDiferencia(lbDifCheque, cheque.subtract(resumen.getCheque()));
        mostrarDiferencia(lbDifTarjeta, tarjeta.subtract(resumen.getTarjeta()));
        mostrarDiferencia(lbDifTransferencia, transferencia.subtract(resumen.getTransferencia()));
        mostrarDiferencia(lbDifNotaCredito, notaCredito.subtract(resumen.getNotasCreditoRecibidas()));

        BigDecimal diferencia = totalContado.subtract(resumen.getTotalEsperado());
        mostrarDiferencia(lbDifTotal, diferencia);
        txtIndicadorValores.setText(big.setMoneda(diferencia));

        int comparacion = diferencia.signum();

        if (comparacion < 0) {
            mensaje.setBackground(new java.awt.Color(255, 204, 204));
            mensaje.setForeground(new java.awt.Color(153, 0, 0));
            mensaje.setText("ATENCIÓN: TIENE UN FALTANTE");
        } else if (comparacion > 0) {
            mensaje.setBackground(new java.awt.Color(255, 236, 204));
            mensaje.setForeground(new java.awt.Color(176, 96, 0));
            mensaje.setText("ATENCIÓN: TIENE UN SOBRANTE");
        } else {
            mensaje.setBackground(new java.awt.Color(204, 255, 204));
            mensaje.setForeground(new java.awt.Color(0, 102, 0));
            mensaje.setText("CUADRE DE CAJA CORRECTO");
        }
        txtIndicadorValores.setForeground(colorDiferencia(diferencia));
    }

    private void mostrarDiferencia(JLabel etiqueta, BigDecimal diferencia) {
        etiqueta.setText(big.setMoneda(diferencia));
        etiqueta.setForeground(colorDiferencia(diferencia));
        if (diferencia.signum() < 0) {
            etiqueta.setToolTipText("Faltan " + big.setMoneda(diferencia.negate()));
        } else if (diferencia.signum() > 0) {
            etiqueta.setToolTipText("Sobran " + big.setMoneda(diferencia));
        } else {
            etiqueta.setToolTipText("Correcto");
        }
    }

    private static Color colorDiferencia(BigDecimal diferencia) {
        if (diferencia.signum() < 0) {
            return COLOR_FALTANTE;
        }
        return diferencia.signum() > 0 ? COLOR_SOBRANTE : COLOR_CORRECTO;
    }

    public void cargarTotalesCuadreCaja() {
        String fecha = metodos.fechaConsulta(metodos.desdeDate2(dtFechaCuadre.getCurrent()));
        resumen = servicioCuadreCaja.calcular(fecha, obtenerUsuarioCuadre());

        mostrarDocumentos(resumen.getDocumentos());
        mostrarTotales(resumen);
        mostrarPendientesAnteriores(fecha);

        calcularTotal();
    }

    private void mostrarPendientesAnteriores(String fecha) {
        Modelo.Tesoreria.ModeloPendientesCuadre pendientes = servicioCuadreCaja.pendientesAnteriores(fecha, obtenerUsuarioCuadre());
        lbPendientes.setVisible(pendientes.hayPendientes());
        if (!pendientes.hayPendientes()) {
            return;
        }
        List<String> partes = new java.util.ArrayList<>();
        for (java.util.Map.Entry<String, Integer> conteo : pendientes.getConteos().entrySet()) {
            partes.add(conteo.getValue() + " " + conteo.getKey());
        }
        String detalle = String.join(", ", partes) + " (desde el " + fechaLegible(pendientes.getFechaMasAntigua()) + ")";
        lbPendientes.setText("  PENDIENTES DE DÍAS ANTERIORES: " + detalle);
        lbPendientes.setToolTipText("<html>Hay documentos de días anteriores que no se han cuadrado:<br>" + detalle
                + "<br>Seleccione esas fechas en el cuadre para cuadrarlos.</html>");
    }

    private static String fechaLegible(String fecha) {
        if (fecha == null || fecha.length() < 10) {
            return fecha == null ? "" : fecha;
        }
        return fecha.substring(8, 10) + "/" + fecha.substring(5, 7) + "/" + fecha.substring(0, 4);
    }

    private String obtenerUsuarioCuadre() {
        String usuario = instancias.getUsuario();
        if (usuario.equals("ADMIN")) {
            usuario = cmbUsuarios.getSelectedItem().toString();
        }
        return usuario.equals("ADMIN") ? null : usuario;
    }

    private void mostrarDocumentos(List<ModeloDocumentoCuadre> documentos) {
        modeloDocumento.setRowCount(0);

        for (ModeloDocumentoCuadre documento : documentos) {
            boolean esFactura = documento.getTipo() == ModeloDocumentoCuadre.Tipo.FACTURA;

            modeloDocumento.addRow(new Object[]{
                documento.getId(),
                big.setMoneda(documento.getEfectivo()),
                big.setMoneda(documento.getTarjeta().add(documento.getTarjetaCredito())),
                big.setMoneda(documento.getCheque()),
                big.setMoneda(documento.getNotaCredito()),
                big.setMoneda(documento.getTotal()),
                documento.getReferencia(),
                big.setMoneda(documento.getCuotaInicial()),
                nombreTerminal(documento.getTerminal()),
                documento.getComprobante(),
                obtenerFormaPago(documento),
                esFactura ? big.setMoneda(documento.getTarjetaCredito()) : null,
                esFactura ? documento.getLugar() : null,
                big.setMoneda(documento.getPropina()),
                esFactura ? (documento.isSisteCredito() ? "1" : "0") : null
            });
        }
    }

    private static String nombreTerminal(String terminal) {
        return terminal == null ? "" : terminal.replaceFirst("^TERM-", "TERMINAL-");
    }

    private String obtenerFormaPago(ModeloDocumentoCuadre documento) {
        switch (documento.getTipo()) {
            case FACTURA:
                if (!documento.isCredito()) {
                    String medios = mediosDePago(documento);
                    return medios.isEmpty() ? "Efectivo" : medios;
                }
                return documento.isSisteCredito() ? "Sistecrédito" : "Crédito";
            case NOTA_CREDITO:
                return documento.isReembolsada() ? "Reembolzada" : "No Reembolzada";
            default:
                return mediosDePago(documento);
        }
    }

    private static String mediosDePago(ModeloDocumentoCuadre documento) {
        List<String> medios = new java.util.ArrayList<>();
        if (esPositivo(documento.getEfectivo())) {
            medios.add("Efectivo");
        }
        if (esPositivo(documento.getTarjeta()) || esPositivo(documento.getTarjetaCredito())) {
            medios.add("Tarjeta");
        }
        if (esPositivo(documento.getCheque())) {
            medios.add("Cheque");
        }
        if (esPositivo(documento.getTransferencia())) {
            medios.add("Transferencia");
        }
        if (esPositivo(documento.getNotaCredito())) {
            medios.add("Nota crédito");
        }
        return String.join(" + ", medios);
    }

    private static boolean esPositivo(BigDecimal valor) {
        return valor != null && valor.signum() > 0;
    }

    private void mostrarTotales(ModeloResumenCuadre datos) {
        ponerValor(tblMovimientos, FILA_VENTAS_CONTADO, datos.getVentasContado());
        ponerValor(tblMovimientos, FILA_VENTAS_CREDITO, datos.getVentasCredito());
        ponerValor(tblMovimientos, FILA_VENTAS_SISTECREDITO, datos.getVentasSistecredito());
        ponerValor(tblMovimientos, FILA_TOTAL_VENTAS, datos.getTotalVentas());
        ponerValor(tblMovimientos, FILA_ABONOS_CARTERA, datos.getAbonosCartera());
        ponerValor(tblMovimientos, FILA_ABONOS_PLAN_SEPARE, datos.getAbonosPlanSepare());
        ponerValor(tblMovimientos, FILA_TOTAL_ABONOS, datos.getTotalAbonos());
        ponerValor(tblMovimientos, FILA_CUOTAS_INICIALES, datos.getCuotasIniciales());
        ponerValor(tblMovimientos, FILA_GASTOS, datos.getGastosRegistrados());
        ponerValor(tblMovimientos, FILA_NC_REEMBOLSADAS, datos.getNotasCreditoReembolsadas());
        ponerValor(tblMovimientos, FILA_NC_NO_REEMBOLSADAS, datos.getNotasCreditoNoReembolsadas());
        ponerValor(tblMovimientos, FILA_PLAN_SEPARES, datos.getFacturasPlanSepare());
        ponerValor(tblMovimientos, FILA_VENTAS_DOMICILIO, datos.getVentasDomicilio());
        ponerValor(tblMovimientos, FILA_PRODUCTO_DOMICILIO, datos.getProductoDomicilio());

        ponerValor(tblDesgloseEfectivo, DESGLOSE_BASE, datos.getBase());
        ponerValor(tblDesgloseEfectivo, DESGLOSE_EFECTIVO, datos.getEfectivo());
        ponerValor(tblDesgloseEfectivo, DESGLOSE_PROPINAS, datos.getPropinas());
        ponerValor(tblDesgloseEfectivo, DESGLOSE_GASTOS, datos.getGastosEfectivo());
        ponerValor(tblDesgloseEfectivo, DESGLOSE_NC_REEMBOLSADAS, datos.getNotasCreditoReembolsadas());
        ponerValor(tblDesgloseEfectivo, DESGLOSE_RECOGIDAS, datos.getRecogidaPendiente());
        ponerValor(tblDesgloseEfectivo, DESGLOSE_TOTAL, datos.getEfectivoEnCaja());

        lbEsperadoEfectivo.setText(big.setMoneda(datos.getEfectivoEnCaja()));
        lbEsperadoCheque.setText(big.setMoneda(datos.getCheque()));
        lbEsperadoTarjeta.setText(big.setMoneda(datos.getTarjeta()));
        lbEsperadoTransferencia.setText(big.setMoneda(datos.getTransferencia()));
        lbEsperadoNotaCredito.setText(big.setMoneda(datos.getNotasCreditoRecibidas()));
        lbTotalEsperado.setText(big.setMoneda(datos.getTotalEsperado()));
    }

    private void configurarFilasTitulo() {
        javax.swing.table.TableCellRenderer titulo = new javax.swing.table.DefaultTableCellRenderer() {
            @Override
            public java.awt.Component getTableCellRendererComponent(javax.swing.JTable tabla, Object valor, boolean seleccionada,
                    boolean foco, int fila, int columna) {
                super.getTableCellRendererComponent(tabla, valor, false, false, fila, columna);
                setBorder(Vista.Estilos.EstiloFormulario.MARGEN_CELDA);
                setFont(tabla.getFont().deriveFont(java.awt.Font.BOLD));
                setBackground(COLOR_FILA_TITULO);
                setForeground(COLOR_TEXTO_TITULO);
                return this;
            }
        };
        aplicarFilasTitulo(tblMovimientos, FILAS_TITULO, titulo);
        aplicarFilasTitulo(tblDesgloseEfectivo, java.util.Collections.singleton(DESGLOSE_TOTAL), titulo);
    }

    private static void aplicarFilasTitulo(javax.swing.JTable tablaDestino, java.util.Set<Integer> filas,
            javax.swing.table.TableCellRenderer titulo) {
        for (int columna = 0; columna < tablaDestino.getColumnModel().getColumnCount(); columna++) {
            tablaDestino.getColumnModel().getColumn(columna).setCellRenderer((tabla, valor, seleccionada, foco, fila, col) -> {
                javax.swing.table.TableCellRenderer renderer = filas.contains(tabla.convertRowIndexToModel(fila))
                        ? titulo : tabla.getDefaultRenderer(tabla.getColumnClass(col));
                return renderer.getTableCellRendererComponent(tabla, valor, seleccionada, foco, fila, col);
            });
        }
    }

    private void ponerValor(javax.swing.JTable tabla, int fila, BigDecimal valor) {
        tabla.setValueAt(big.setMoneda(valor), fila, 1);
    }

    public void desdeRecogida(String valor) {

        if (DatosMaestra.isImprimirRecogida()) {
            new GeneradorReporteCuadreCaja(instancias).verRecogidaParcial(valor, big.setMoneda(resumen.getRecogidaPendiente()));
        }

        btnActualizarActionPerformed(null);
    }

    private void limpiarTablasCuadreCaja() {
        resumen = new ModeloResumenCuadre();
        mostrarTotales(resumen);
        calcularTotal();
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private Vista.Estilos.Componentes.BotonAccion btnActualizar;
    private Vista.Estilos.Componentes.BotonAccion btnGuardar;
    private Vista.Estilos.Componentes.BotonAccion btnGuardarBase;
    private Vista.Estilos.Componentes.BotonAccion btnGuardarRecogidaParcial;
    private Vista.Estilos.Componentes.BotonAccion btnLimpiar;
    private Vista.Estilos.Componentes.BotonAccion btnReimprimir1;
    private Vista.Estilos.Componentes.CampoLista cmbUsuarios;
    private datechooser.beans.DateChooserCombo dtFechaCuadre;
    private Vista.Estilos.Componentes.PanelTarjeta jPanel4;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JScrollPane jScrollPane4;
    private javax.swing.JSeparator jSeparator1;
    private javax.swing.JTabbedPane jTabbedPane1;
    private Vista.Estilos.Componentes.Etiqueta lbColContado;
    private Vista.Estilos.Componentes.Etiqueta lbColDiferencia;
    private Vista.Estilos.Componentes.Etiqueta lbColEsperado;
    private Vista.Estilos.Componentes.Etiqueta lbColMedio;
    private Vista.Estilos.Componentes.Etiqueta lbConsecutivo;
    private Vista.Estilos.Componentes.Etiqueta lbDifCheque;
    private Vista.Estilos.Componentes.Etiqueta lbDifEfectivo;
    private Vista.Estilos.Componentes.Etiqueta lbDifNotaCredito;
    private Vista.Estilos.Componentes.Etiqueta lbDifTarjeta;
    private Vista.Estilos.Componentes.Etiqueta lbDifTransferencia;
    private Vista.Estilos.Componentes.Etiqueta lbDifTotal;
    private Vista.Estilos.Componentes.Etiqueta lbEsperadoCheque;
    private Vista.Estilos.Componentes.Etiqueta lbEsperadoEfectivo;
    private Vista.Estilos.Componentes.Etiqueta lbEsperadoNotaCredito;
    private Vista.Estilos.Componentes.Etiqueta lbEsperadoTarjeta;
    private Vista.Estilos.Componentes.Etiqueta lbEsperadoTransferencia;
    private Vista.Estilos.Componentes.Etiqueta lbLetras;
    private Vista.Estilos.Componentes.Etiqueta lbNit10;
    private Vista.Estilos.Componentes.Etiqueta lbNit11;
    private Vista.Estilos.Componentes.Etiqueta lbNit12;
    private Vista.Estilos.Componentes.Etiqueta lbNit18;
    private Vista.Estilos.Componentes.Etiqueta lbNit19;
    private Vista.Estilos.Componentes.Etiqueta lbNit7;
    private Vista.Estilos.Componentes.Etiqueta lbNitTransferencia;
    private Vista.Estilos.Componentes.Etiqueta lbNit8;
    private Vista.Estilos.Componentes.Etiqueta lbNit9;
    private Vista.Estilos.Componentes.Etiqueta lbPendientes;
    private Vista.Estilos.Componentes.Etiqueta lbTituloLetras;
    private Vista.Estilos.Componentes.Etiqueta lbTotalEsperado;
    private Vista.Estilos.Componentes.Etiqueta lblBannerCuadre;
    private Vista.Estilos.Componentes.Etiqueta lblBannerEfectivo;
    private Vista.Estilos.Componentes.Etiqueta lblBannerMovimientos;
    private Vista.Estilos.Componentes.Etiqueta mensaje;
    private javax.swing.JPanel pnlAcciones;
    private Vista.Estilos.Componentes.PanelTarjeta pnlCuadre;
    private javax.swing.JPanel pnlDetalleCuadreCaja;
    private Vista.Estilos.Componentes.PanelTarjeta pnlResultado;
    private Vista.Estilos.Componentes.PanelDesplazable pnlTotalizadosCuaddreCaja;
    private javax.swing.JScrollPane scrFormulario;
    private javax.swing.JScrollPane scrTotalizados;
    private Vista.Estilos.Componentes.TablaEstilo tblDesgloseEfectivo;
    private Vista.Estilos.Componentes.TablaEstilo tblDocumentos;
    private Vista.Estilos.Componentes.TablaEstilo tblMovimientos;
    private Vista.Estilos.Componentes.CampoTexto txtCheque;
    private Vista.Estilos.Componentes.CampoTexto txtEfectivo;
    private Vista.Estilos.Componentes.CampoTexto txtIndicadorValores;
    private Vista.Estilos.Componentes.CampoTexto txtNotaCredito;
    private Vista.Estilos.Componentes.CampoTexto txtTarjeta;
    private Vista.Estilos.Componentes.CampoTexto txtTransferencia;
    private Vista.Estilos.Componentes.Etiqueta txtTotal;
    // End of variables declaration//GEN-END:variables
}
