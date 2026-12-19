package Vista.Ventas;

import Controlador.Alertas.ControladorAlertas;
import Vista.Estilos.EstiloModal;

import clases.Instancias;
import clases.big;
import clases.metodosGenerales;
import java.awt.Color;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.function.BooleanSupplier;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JPanel;
import javax.swing.KeyStroke;

public class VistaInformacionAdicional extends javax.swing.JDialog {

    BigDecimal NC, valorTotal, valorNeto;
    String cliente, simbolo;
    private boolean soloInformacion;
    private String tituloPago;
    private javax.swing.JTextField txtDiasPlazo;
    private BooleanSupplier validacionAntesDePagar;
    private boolean aceptado;
    Instancias instancias = Instancias.getInstancias();
    metodosGenerales metodos = new metodosGenerales();

    public String getCliente() {
        return cliente;
    }

    public void setCliente(String cliente) {
        this.cliente = cliente;
    }

    public void setValidacionAntesDePagar(BooleanSupplier validacionAntesDePagar) {
        this.validacionAntesDePagar = validacionAntesDePagar;
    }

    public boolean isAceptado() {
        return aceptado;
    }

    public BigDecimal getNC() {
        return NC;
    }

    public void setNC(BigDecimal NC) {
        this.NC = NC;
    }

    public VistaInformacionAdicional(java.awt.Frame parent, boolean modal, BigDecimal valor, Instancias instancias, String cliente, BigDecimal valorNeto) {
        super(parent, modal);
        initComponents();
        Vista.Estilos.TotalEnLetras.aplicar(txtTotal, txtTotalDinero, txtTotalGeneral);
        setResizable(false);
        this.setLocationRelativeTo(null);
        this.valorTotal = valor;
        this.valorNeto = valorNeto;

        instancias = Instancias.getInstancias();
        this.simbolo = instancias.getSimbolo();

        txtValor.setText(this.simbolo + " 0");
        txtNC.setText(this.simbolo + " 0");
        txtCheque.setText(this.simbolo + " 0");
        txtTarjetaDebito.setText(this.simbolo + " 0");
        txtTarjetaCredito.setText(this.simbolo + " 0");
        txtTransferencia.setText(this.simbolo + " 0");
        txtTotalPropina.setText(this.simbolo + " 0");
        txtTotalGeneral.setText(this.simbolo + " 0");

        txtTotal.setText(big.setMoneda(valor));
        txtEfectivo.setText(big.setMoneda(valor));
        txtValor.requestFocus();
        this.cliente = cliente;

        this.NC = saldoNotasCredito(cliente);

        configurarPropina();

        instancias.getSql().cambiarEstFact("ON");

        calcularEfectivo();

        this.getRootPane().registerKeyboardAction(accion("FINALIZAR", this), KeyStroke.getKeyStroke(KeyEvent.VK_F5, 0), JComponent.WHEN_ANCESTOR_OF_FOCUSED_COMPONENT);
        cerrarConEscape();
        pnlInformacionAdicional.setVisible(false);
        aplicarDisenoPago(valor);
    }

    public void mostrarConsecutivo(javax.swing.JComponent etiqueta, javax.swing.JComponent numero) {
        if (tituloPago == null || !(getContentPane().getLayout() instanceof java.awt.BorderLayout)) {
            return;
        }
        java.awt.Container contenido = getContentPane();
        java.awt.Component encabezadoActual = ((java.awt.BorderLayout) contenido.getLayout()).getLayoutComponent(java.awt.BorderLayout.NORTH);
        if (encabezadoActual != null) {
            contenido.remove(encabezadoActual);
        }
        contenido.add(EstiloModal.encabezado("Registrar pago", tituloPago, etiqueta, numero), java.awt.BorderLayout.NORTH);
        pack();
        setLocationRelativeTo(null);
    }

    private void aplicarDisenoPago(BigDecimal totalPagar) {
        for (javax.swing.JTextField campo : new javax.swing.JTextField[]{txtPorcPropina, txtTotalPropina}) {
            if (campo.isEditable()) {
                campo.setBackground(Color.WHITE);
            }
        }

        jPanel1.remove(btnGuardar);
        jPanel1.remove(btnCancelar);
        jPanel1.setBorder(javax.swing.BorderFactory.createEmptyBorder(6, 12, 6, 12));
        EstiloModal.estilizarContenido(jPanel1);

        txtValor.setBorder(javax.swing.BorderFactory.createCompoundBorder(
                javax.swing.BorderFactory.createLineBorder(EstiloModal.ENCABEZADO, 2),
                javax.swing.BorderFactory.createEmptyBorder(2, 6, 2, 6)));
        calcularEfectivo();
        btnPagarTodo.setBackground(Color.WHITE);
        btnPagarTodo.setToolTipText("Pagar el total en efectivo");

        btnGuardar.setText("GUARDAR");
        btnGuardar.setToolTipText("F5");
        EstiloModal.botonPrimario(btnGuardar);
        EstiloModal.botonSecundario(btnCancelar);

        JPanel contenido = new JPanel(new java.awt.BorderLayout());
        contenido.setBackground(Color.WHITE);
        tituloPago = "Total a pagar " + big.setMoneda(totalPagar);
        contenido.add(EstiloModal.encabezado("Registrar pago", tituloPago), java.awt.BorderLayout.NORTH);
        contenido.add(jPanel1, java.awt.BorderLayout.CENTER);
        contenido.add(EstiloModal.pie(null, btnCancelar, btnGuardar), java.awt.BorderLayout.SOUTH);
        setContentPane(contenido);
        pack();
        setLocationRelativeTo(null);
    }

    public VistaInformacionAdicional(java.awt.Frame parent, boolean modal, BigDecimal valor, Instancias instancias, String cliente, BigDecimal valorNeto, JPanel panelInformacion) {
        this(parent, modal, valor, instancias, cliente, valorNeto, panelInformacion, null);
    }

    public VistaInformacionAdicional(java.awt.Frame parent, boolean modal, BigDecimal valor, Instancias instancias, String cliente, BigDecimal valorNeto,
            JPanel panelInformacion, javax.swing.JTextField campoDiasPlazo) {
        this(parent, modal, valor, instancias, cliente, valorNeto);
        instalarPanelInformacion(panelInformacion);
        vincularDiasPlazo(campoDiasPlazo);
        pack();
        setLocationRelativeTo(null);
    }

    public VistaInformacionAdicional(java.awt.Frame parent, JPanel panelInformacion) {
        this(parent, panelInformacion, "");
    }

    public VistaInformacionAdicional(java.awt.Frame parent, JPanel panelInformacion, String documento) {
        this(parent, panelInformacion, documento, null, null);
    }

    public VistaInformacionAdicional(java.awt.Frame parent, JPanel panelInformacion, String documento,
            javax.swing.JComponent etiquetaNumero, javax.swing.JComponent numero) {
        super(parent, true);
        initComponents();
        Vista.Estilos.TotalEnLetras.aplicar(txtTotal, txtTotalDinero, txtTotalGeneral);
        setResizable(false);
        this.soloInformacion = true;
        setTitle("Información adicional");

        EstiloModal.estilizarContenido(panelInformacion);
        panelInformacion.setVisible(true);

        btnGuardar.setText("ACEPTAR");
        EstiloModal.botonPrimario(btnGuardar);

        JPanel contenido = new JPanel(new java.awt.BorderLayout());
        contenido.setBackground(Color.WHITE);
        contenido.add(EstiloModal.encabezado("Información adicional", documento, etiquetaNumero, numero), java.awt.BorderLayout.NORTH);
        contenido.add(EstiloModal.cuerpo(panelInformacion), java.awt.BorderLayout.CENTER);
        contenido.add(EstiloModal.pie(null, btnGuardar), java.awt.BorderLayout.SOUTH);

        setContentPane(contenido);
        this.getRootPane().registerKeyboardAction(accion("FINALIZAR", this), KeyStroke.getKeyStroke(KeyEvent.VK_F5, 0), JComponent.WHEN_ANCESTOR_OF_FOCUSED_COMPONENT);
        cerrarConEscape();
        pack();
        setLocationRelativeTo(null);
    }

    private void cerrarConEscape() {
        this.getRootPane().registerKeyboardAction(e -> cancelarYCerrar(),
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), JComponent.WHEN_IN_FOCUSED_WINDOW);
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent e) {
                cancelarYCerrar();
            }
        });
    }

    private void cancelarYCerrar() {
        if (!soloInformacion) {
            instancias.setCancelarFactura(true);
        }
        dispose();
    }

    private void instalarPanelInformacion(JPanel panelInformacion) {
        EstiloModal.estilizarContenido(panelInformacion);
        pnlInformacionAdicional.removeAll();
        pnlInformacionAdicional.add(panelInformacion, java.awt.BorderLayout.CENTER);
        pnlInformacionAdicional.setVisible(true);
    }

    private void vincularDiasPlazo(javax.swing.JTextField campoDiasPlazo) {
        txtDiasPlazo = campoDiasPlazo;
        if (txtDiasPlazo == null) {
            return;
        }

        txtDiasPlazo.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            @Override
            public void insertUpdate(javax.swing.event.DocumentEvent e) {
                actualizarEstadoPagos();
            }

            @Override
            public void removeUpdate(javax.swing.event.DocumentEvent e) {
                actualizarEstadoPagos();
            }

            @Override
            public void changedUpdate(javax.swing.event.DocumentEvent e) {
                actualizarEstadoPagos();
            }
        });
        actualizarEstadoPagos();
    }

    private boolean esVentaACredito() {
        if (txtDiasPlazo == null) {
            return false;
        }
        try {
            return Integer.parseInt(txtDiasPlazo.getText().trim()) > 0;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    private boolean esRestaurante() {
        return instancias.getConfiguraciones().isRestaurante();
    }

    private void configurarPropina() {
        boolean restaurante = esRestaurante();
        lbPropina.setVisible(restaurante);
        txtPorcPropina.setVisible(restaurante);
        txtTotalPropina.setVisible(restaurante);
        txtTotalPropina.setEditable(restaurante);
        txtPorcPropina.setEditable(restaurante);
        txtPorcPropina.setText("0");
        txtTotalPropina.setText(this.simbolo + " 0");
    }

    private void conservarPropina() {
        double porcPropina = 0;
        try {
            porcPropina = Double.parseDouble(txtPorcPropina.getText().replace(",", "."));
        } catch (NumberFormatException e) {
        }
        registrarPropina(porcPropina);
    }

    private void registrarPropina(double porcPropina) {
        if (!esRestaurante()) {
            instancias.setPorcPropina("0");
            instancias.setPropina(BigDecimal.ZERO);
            instancias.setTotalPropina(BigDecimal.ZERO);
            return;
        }

        BigDecimal totalPropina = big.getMoneda(txtTotalPropina.getText());
        instancias.setPorcPropina(String.valueOf(porcPropina));
        instancias.setPropina(porcPropina > 0 ? BigDecimal.ZERO : totalPropina);
        instancias.setTotalPropina(totalPropina);
    }

    private void actualizarEstadoPagos() {
        boolean habilitar = !esVentaACredito();

        if (!habilitar) {
            String cero = this.simbolo + " 0";
            txtValor.setText(cero);
            txtNC.setText(cero);
            txtCheque.setText(cero);
            txtTarjetaDebito.setText(cero);
            txtTarjetaCredito.setText(cero);
            txtTransferencia.setText(cero);
        }

        txtValor.setEnabled(habilitar);
        txtNC.setEnabled(habilitar);
        txtCheque.setEnabled(habilitar);
        txtTarjetaDebito.setEnabled(habilitar);
        txtTarjetaCredito.setEnabled(habilitar);
        txtTransferencia.setEnabled(habilitar);
        btnPagarTodo.setEnabled(habilitar);

        calcularEfectivo();

        if (!habilitar) {
            Color gris = new Color(230, 230, 230);
            txtValor.setBackground(gris);
            txtNC.setBackground(gris);
            txtCheque.setBackground(gris);
            txtTarjetaDebito.setBackground(gris);
            txtTarjetaCredito.setBackground(gris);
            txtTransferencia.setBackground(gris);
        }
    }

    public ActionListener accion(final String opc, final JDialog ventana) {
        ActionListener a = new ActionListener() {
            @Override

            public void actionPerformed(ActionEvent e) {
                switch (opc) {
                    case "FINALIZAR":
                        btnGuardarActionPerformed(null);
                        break;
                }
            }
        };
        return a;

    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        buttonGroup1 = new javax.swing.ButtonGroup();
        jPanel1 = new Vista.Estilos.Componentes.PanelTarjeta();
        btnGuardar = new Vista.Estilos.Componentes.BotonAccion();
        jSeparator1 = new javax.swing.JSeparator();
        btnCancelar = new Vista.Estilos.Componentes.BotonAccion();
        pnlInformacionAdicional = new javax.swing.JPanel();
        jPanel2 = new javax.swing.JPanel();
        lbEfectivo = new Vista.Estilos.Componentes.Etiqueta();
        txtEfectivo = new Vista.Estilos.Componentes.CampoTexto();
        lbEtiqueta = new Vista.Estilos.Componentes.Etiqueta();
        txtValor = new Vista.Estilos.Componentes.CampoTexto();
        btnPagarTodo = new Vista.Estilos.Componentes.BotonAccion();
        lbNC = new Vista.Estilos.Componentes.Etiqueta();
        lbCheque2 = new Vista.Estilos.Componentes.Etiqueta();
        txtNC = new Vista.Estilos.Componentes.CampoTexto();
        txtCheque = new Vista.Estilos.Componentes.CampoTexto();
        lbCheque7 = new Vista.Estilos.Componentes.Etiqueta();
        txtTarjetaDebito = new Vista.Estilos.Componentes.CampoTexto();
        lbCheque8 = new Vista.Estilos.Componentes.Etiqueta();
        txtTarjetaCredito = new Vista.Estilos.Componentes.CampoTexto();
        lbTransferencia = new Vista.Estilos.Componentes.Etiqueta();
        txtTransferencia = new Vista.Estilos.Componentes.CampoTexto();
        jSeparator2 = new javax.swing.JSeparator();
        txtTotalDinero = new Vista.Estilos.Componentes.CampoTexto();
        lbCheque1 = new Vista.Estilos.Componentes.Etiqueta();
        lbEtiqueta1 = new Vista.Estilos.Componentes.Etiqueta();
        lbPropina = new Vista.Estilos.Componentes.Etiqueta();
        txtTotal = new Vista.Estilos.Componentes.CampoTexto();
        txtTotalPropina = new Vista.Estilos.Componentes.CampoTexto();
        lbCheque9 = new Vista.Estilos.Componentes.Etiqueta();
        lbEtiqueta2 = new Vista.Estilos.Componentes.Etiqueta();
        txtTotalGeneral = new Vista.Estilos.Componentes.CampoTexto();
        txtCambio = new Vista.Estilos.Componentes.CampoTexto();
        txtPorcPropina = new Vista.Estilos.Componentes.CampoTexto();
        jSeparator4 = new javax.swing.JSeparator();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Información adicional");

        btnGuardar.setText("GUARDAR ");
        btnGuardar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnGuardarActionPerformed(evt);
            }
        });

        jSeparator1.setForeground(new java.awt.Color(221, 226, 232));
        jSeparator1.setOrientation(javax.swing.SwingConstants.VERTICAL);

        btnCancelar.setText("CANCELAR");
        btnCancelar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCancelarActionPerformed(evt);
            }
        });

        pnlInformacionAdicional.setBackground(new java.awt.Color(255, 255, 255));
        pnlInformacionAdicional.setLayout(new java.awt.BorderLayout());

        jPanel2.setBackground(new java.awt.Color(255, 255, 255));

        lbEfectivo.setFont(new java.awt.Font("Arial", 0, 16)); // NOI18N
        lbEfectivo.setText("Efectivo:");

        txtEfectivo.setEditable(false);
        txtEfectivo.setHorizontalAlignment(javax.swing.JTextField.RIGHT);
        txtEfectivo.setText("0");
        txtEfectivo.setFont(new java.awt.Font("Arial", 0, 18)); // NOI18N
        txtEfectivo.setName("Efectivo"); // NOI18N
        txtEfectivo.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtEfectivoKeyReleased(evt);
            }
        });

        lbEtiqueta.setFont(new java.awt.Font("Arial", 1, 24)); // NOI18N
        lbEtiqueta.setText("PAGA:");

        txtValor.setFont(new java.awt.Font("Arial", 0, 19)); // NOI18N
        txtValor.setHorizontalAlignment(javax.swing.JTextField.RIGHT);
        txtValor.setText("0");
        txtValor.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtValorKeyReleased(evt);
            }
        });

        btnPagarTodo.setIcon(new javax.swing.ImageIcon(getClass().getResource("/imagenes/ventas/pagarTotal.png"))); // NOI18N
        btnPagarTodo.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnPagarTodoActionPerformed(evt);
            }
        });

        lbNC.setFont(new java.awt.Font("Arial", 0, 16)); // NOI18N
        lbNC.setText("Nota crédito:");

        lbCheque2.setFont(new java.awt.Font("Arial", 0, 16)); // NOI18N
        lbCheque2.setText("Cheque:");

        txtNC.setFont(new java.awt.Font("Arial", 0, 18)); // NOI18N
        txtNC.setHorizontalAlignment(javax.swing.JTextField.RIGHT);
        txtNC.setText("0");
        txtNC.setName("N.C"); // NOI18N
        txtNC.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyTyped(java.awt.event.KeyEvent evt) {
                txtNCKeyTyped(evt);
            }
            public void keyPressed(java.awt.event.KeyEvent evt) {
                txtNCKeyPressed(evt);
            }
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtNCKeyReleased(evt);
            }
        });

        txtCheque.setFont(new java.awt.Font("Arial", 0, 18)); // NOI18N
        txtCheque.setHorizontalAlignment(javax.swing.JTextField.RIGHT);
        txtCheque.setText("0");
        txtCheque.setName("Cheque"); // NOI18N
        txtCheque.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyTyped(java.awt.event.KeyEvent evt) {
                txtChequeKeyTyped(evt);
            }
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtChequeKeyReleased(evt);
            }
        });

        lbCheque7.setFont(new java.awt.Font("Arial", 0, 16)); // NOI18N
        lbCheque7.setText("Tarjeta débito:");

        txtTarjetaDebito.setFont(new java.awt.Font("Arial", 0, 18)); // NOI18N
        txtTarjetaDebito.setHorizontalAlignment(javax.swing.JTextField.RIGHT);
        txtTarjetaDebito.setText("0");
        txtTarjetaDebito.setName("Cheque"); // NOI18N
        txtTarjetaDebito.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyTyped(java.awt.event.KeyEvent evt) {
                txtTarjetaDebitoKeyTyped(evt);
            }
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtTarjetaDebitoKeyReleased(evt);
            }
        });

        lbCheque8.setFont(new java.awt.Font("Arial", 0, 16)); // NOI18N
        lbCheque8.setText("Tarjeta crédito:");

        txtTarjetaCredito.setFont(new java.awt.Font("Arial", 0, 18)); // NOI18N
        txtTarjetaCredito.setHorizontalAlignment(javax.swing.JTextField.RIGHT);
        txtTarjetaCredito.setText("0");
        txtTarjetaCredito.setName("Cheque"); // NOI18N
        txtTarjetaCredito.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyTyped(java.awt.event.KeyEvent evt) {
                txtTarjetaCreditoKeyTyped(evt);
            }
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtTarjetaCreditoKeyReleased(evt);
            }
        });

        lbTransferencia.setFont(new java.awt.Font("Arial", 0, 16)); // NOI18N
        lbTransferencia.setText("Transferencia:");

        txtTransferencia.setFont(new java.awt.Font("Arial", 0, 18)); // NOI18N
        txtTransferencia.setHorizontalAlignment(javax.swing.JTextField.RIGHT);
        txtTransferencia.setText("0");
        txtTransferencia.setName("Transferencia"); // NOI18N
        txtTransferencia.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyTyped(java.awt.event.KeyEvent evt) {
                txtTransferenciaKeyTyped(evt);
            }
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtTransferenciaKeyReleased(evt);
            }
        });

        jSeparator2.setForeground(new java.awt.Color(221, 226, 232));

        txtTotalDinero.setEditable(false);
        txtTotalDinero.setFont(new java.awt.Font("Arial", 0, 18)); // NOI18N
        txtTotalDinero.setHorizontalAlignment(javax.swing.JTextField.RIGHT);
        txtTotalDinero.setText("0");
        txtTotalDinero.setName("Cheque"); // NOI18N
        txtTotalDinero.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyTyped(java.awt.event.KeyEvent evt) {
                txtTotalDineroKeyTyped(evt);
            }
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtTotalDineroKeyReleased(evt);
            }
        });

        lbCheque1.setFont(new java.awt.Font("Arial", 0, 16)); // NOI18N
        lbCheque1.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        lbCheque1.setText("Total Dinero:");

        lbEtiqueta1.setFont(new java.awt.Font("Arial", 0, 16)); // NOI18N
        lbEtiqueta1.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        lbEtiqueta1.setText("Total Factura:");

        lbPropina.setFont(new java.awt.Font("Arial", 0, 16)); // NOI18N
        lbPropina.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        lbPropina.setText("Propina %:");

        txtTotal.setEditable(false);
        txtTotal.setFont(new java.awt.Font("Arial", 0, 18)); // NOI18N
        txtTotal.setHorizontalAlignment(javax.swing.JTextField.RIGHT);
        txtTotal.setText("0");
        txtTotal.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtTotalKeyReleased(evt);
            }
        });

        txtTotalPropina.setFont(new java.awt.Font("Arial", 0, 18)); // NOI18N
        txtTotalPropina.setHorizontalAlignment(javax.swing.JTextField.RIGHT);
        txtTotalPropina.setText("0");
        txtTotalPropina.setDisabledTextColor(new java.awt.Color(0, 0, 0));
        txtTotalPropina.setName("Cheque"); // NOI18N
        txtTotalPropina.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyTyped(java.awt.event.KeyEvent evt) {
                txtTotalPropinaKeyTyped(evt);
            }
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtTotalPropinaKeyReleased(evt);
            }
        });

        lbCheque9.setFont(new java.awt.Font("Arial", 1, 24)); // NOI18N
        lbCheque9.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        lbCheque9.setText("TOTAL:");

        lbEtiqueta2.setFont(new java.awt.Font("Arial", 1, 24)); // NOI18N
        lbEtiqueta2.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        lbEtiqueta2.setText("CAMBIO:");

        txtTotalGeneral.setEditable(false);
        txtTotalGeneral.setFont(new java.awt.Font("Arial", 0, 19)); // NOI18N
        txtTotalGeneral.setHorizontalAlignment(javax.swing.JTextField.RIGHT);
        txtTotalGeneral.setText("0");
        txtTotalGeneral.setDisabledTextColor(new java.awt.Color(0, 0, 0));
        txtTotalGeneral.setEnabled(false);
        txtTotalGeneral.setName("Cheque"); // NOI18N
        txtTotalGeneral.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyTyped(java.awt.event.KeyEvent evt) {
                txtTotalGeneralKeyTyped(evt);
            }
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtTotalGeneralKeyReleased(evt);
            }
        });

        txtCambio.setEditable(false);
        txtCambio.setFont(new java.awt.Font("Arial", 0, 19)); // NOI18N
        txtCambio.setHorizontalAlignment(javax.swing.JTextField.RIGHT);
        txtCambio.setText("0");
        txtCambio.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtCambioKeyReleased(evt);
            }
        });

        txtPorcPropina.setFont(new java.awt.Font("Arial", 0, 18)); // NOI18N
        txtPorcPropina.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        txtPorcPropina.setText("0");
        txtPorcPropina.setName("Cheque"); // NOI18N
        txtPorcPropina.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyTyped(java.awt.event.KeyEvent evt) {
                txtPorcPropinaKeyTyped(evt);
            }
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtPorcPropinaKeyReleased(evt);
            }
        });

        jSeparator4.setForeground(new java.awt.Color(221, 226, 232));

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel2Layout.createSequentialGroup()
                .addGap(5, 5, 5)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(jSeparator4)
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(lbCheque9, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(lbEtiqueta2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(lbCheque1, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addGroup(jPanel2Layout.createSequentialGroup()
                                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(lbEtiqueta1, javax.swing.GroupLayout.PREFERRED_SIZE, 115, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addGroup(jPanel2Layout.createSequentialGroup()
                                        .addComponent(lbPropina, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                        .addComponent(txtPorcPropina, javax.swing.GroupLayout.PREFERRED_SIZE, 37, javax.swing.GroupLayout.PREFERRED_SIZE)))
                                .addGap(0, 72, Short.MAX_VALUE)))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(txtTotalDinero, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(txtTotal, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(txtTotalPropina, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(txtTotalGeneral, javax.swing.GroupLayout.DEFAULT_SIZE, 102, Short.MAX_VALUE)
                            .addComponent(txtCambio, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
                    .addComponent(jSeparator2, javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addComponent(lbCheque7, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(lbCheque2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(lbNC, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(lbCheque8, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(lbTransferencia, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addGroup(javax.swing.GroupLayout.Alignment.LEADING, jPanel2Layout.createSequentialGroup()
                                .addComponent(lbEtiqueta, javax.swing.GroupLayout.PREFERRED_SIZE, 118, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(0, 0, Short.MAX_VALUE))
                            .addComponent(lbEfectivo, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                        .addGap(3, 3, 3)
                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                            .addComponent(txtCheque, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(txtNC, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(txtValor, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, 175, Short.MAX_VALUE)
                            .addComponent(txtEfectivo, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(txtTarjetaDebito, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(txtTarjetaCredito, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(txtTransferencia, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(btnPagarTodo, javax.swing.GroupLayout.PREFERRED_SIZE, 39, javax.swing.GroupLayout.PREFERRED_SIZE))
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel2Layout.createSequentialGroup()
                .addGap(5, 5, 5)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(txtEfectivo, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lbEfectivo, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(1, 1, 1)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(txtValor, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lbEtiqueta, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnPagarTodo, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(3, 3, 3)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lbNC, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtNC, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(3, 3, 3)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(lbCheque2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(txtCheque, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(3, 3, 3)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(lbCheque7, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(txtTarjetaDebito, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(2, 2, 2)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lbCheque8, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtTarjetaCredito, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(2, 2, 2)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lbTransferencia, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtTransferencia, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jSeparator2, javax.swing.GroupLayout.PREFERRED_SIZE, 2, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(10, 10, 10)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lbCheque1, javax.swing.GroupLayout.PREFERRED_SIZE, 27, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtTotalDinero, javax.swing.GroupLayout.PREFERRED_SIZE, 29, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(3, 3, 3)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lbEtiqueta1, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtTotal, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(3, 3, 3)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(lbPropina, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(txtPorcPropina, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(txtTotalPropina, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jSeparator4, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(10, 10, 10)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(txtTotalGeneral, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lbCheque9, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(3, 3, 3)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(txtCambio, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lbEtiqueta2, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(10, 10, 10))
        );

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(5, 5, 5)
                .addComponent(pnlInformacionAdicional, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jSeparator1, javax.swing.GroupLayout.PREFERRED_SIZE, 2, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                        .addComponent(btnCancelar, javax.swing.GroupLayout.PREFERRED_SIZE, 140, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnGuardar, javax.swing.GroupLayout.PREFERRED_SIZE, 141, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(8, 8, 8)))
                .addContainerGap())
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(10, 10, 10)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(jSeparator1)
                    .addComponent(pnlInformacionAdicional, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jPanel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(btnGuardar, javax.swing.GroupLayout.PREFERRED_SIZE, 41, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnCancelar, javax.swing.GroupLayout.PREFERRED_SIZE, 41, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap())
        );

        btnGuardar.getAccessibleContext().setAccessibleDescription("Ctrl+F5");

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(0, 0, 0)
                .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void txtValorKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtValorKeyReleased
        if (evt.getKeyCode() == KeyEvent.VK_ENTER) {
            btnGuardarActionPerformed(null);
        } else {
            if (txtValor.getText().equals("") || txtValor.getText().equals(this.simbolo) || txtValor.getText().equals(this.simbolo + " ")) {
                txtValor.setText("0");
            }

            txtValor.setText(big.setMoneda(big.getMoneda(txtValor.getText())));
            calcularEfectivo();
        }
    }//GEN-LAST:event_txtValorKeyReleased

    private void txtTotalKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtTotalKeyReleased
        // TODO add your handling code here:
    }//GEN-LAST:event_txtTotalKeyReleased

    private void txtCambioKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtCambioKeyReleased
        // TODO add your handling code here:
    }//GEN-LAST:event_txtCambioKeyReleased

    private void txtChequeKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtChequeKeyReleased
        if (txtCheque.getText().equals("") || txtCheque.getText().equals(this.simbolo) || txtCheque.getText().equals(this.simbolo + " ")) {
            txtCheque.setText("0");
        }

        txtCheque.setText(big.setMonedaExacta(big.getMoneda(txtCheque.getText())));

        calcularEfectivo();
        if (big.getMoneda(txtTotalDinero.getText()).compareTo(valorTotal.add(big.getMoneda(txtTotalPropina.getText()))) == 1) {
            txtCheque.setText(big.setMoneda(big.getMoneda(txtCheque.getText().substring(0, txtCheque.getText().length() - 1))));
        }
        calcularEfectivo();
    }//GEN-LAST:event_txtChequeKeyReleased

    private void txtChequeKeyTyped(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtChequeKeyTyped
        metodos.soloNum(evt);
    }//GEN-LAST:event_txtChequeKeyTyped

    private void txtNCKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtNCKeyPressed

    }//GEN-LAST:event_txtNCKeyPressed

    private void txtNCKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtNCKeyReleased
        if (NC != null) {
            BigDecimal disponible = NC.setScale(0, java.math.RoundingMode.FLOOR);
            BigDecimal digitado = valorEntero(txtNC.getText());
            if (digitado.compareTo(disponible) > 0) {
                txtNC.setText(big.setMonedaExacta(disponible));
                ControladorAlertas.alert("El cliente solo cuenta con " + big.setMonedaExacta(disponible) + " en notas crédito");
            } else {
                txtNC.setText(big.setMonedaExacta(digitado));
            }

            calcularEfectivo();
            if (big.getMoneda(txtTotalDinero.getText()).compareTo(valorTotal.add(big.getMoneda(txtTotalPropina.getText()))) == 1) {
                txtNC.setText(big.setMoneda(big.getMoneda(txtNC.getText().substring(0, txtNC.getText().length() - 1))));
            }
            calcularEfectivo();
        } else {
            txtNC.setText(this.simbolo + " 0");
        }
    }//GEN-LAST:event_txtNCKeyReleased

    private BigDecimal saldoNotasCredito(String cliente) {
        BigDecimal total = BigDecimal.ZERO;
        for (Object[] nota : instancias.getSql().getNcCliente(cliente)) {
            try {
                total = total.add(big.getBigDecimal(nota[0]));
            } catch (RuntimeException e) {
                java.util.logging.Logger.getLogger(VistaInformacionAdicional.class.getName()).log(java.util.logging.Level.WARNING,
                        "Saldo de nota crédito no válido: " + nota[0], e);
            }
        }
        return total;
    }

    private static BigDecimal valorEntero(String texto) {
        String digitos = texto == null ? "" : texto.replaceAll("[^0-9]", "");
        return digitos.isEmpty() ? BigDecimal.ZERO : new BigDecimal(digitos);
    }

    private void txtNCKeyTyped(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtNCKeyTyped
        metodos.soloNum(evt);
    }//GEN-LAST:event_txtNCKeyTyped

    private void btnGuardarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnGuardarActionPerformed
        if (soloInformacion) {
            if (validacionAntesDePagar != null && !validacionAntesDePagar.getAsBoolean()) {
                return;
            }
            aceptado = true;
            this.dispose();
            return;
        }

        if (validacionAntesDePagar != null && !validacionAntesDePagar.getAsBoolean()) {
            return;
        }

        if (esVentaACredito()) {
            new FuncionalidadVentas().reiniciarPagos(instancias);
            conservarPropina();
            instancias.setCancelarFactura(false);
            this.dispose();
            return;
        }

        if (big.getMoneda(txtTotalDinero.getText()).compareTo(BigDecimal.ZERO) <= 0
                && big.getMoneda(txtTotalGeneral.getText()).compareTo(BigDecimal.ZERO) != 0) {
            ControladorAlertas.alertFail("Debe ingresar el metodo de pago");
            lbEtiqueta1.requestFocus();
            return;
        }

        if (big.getMoneda(txtCambio.getText()).compareTo(BigDecimal.ZERO) < 0) {
            ControladorAlertas.alert("Valor insuficiente");
            lbEtiqueta1.requestFocus();
            return;
        }

        double porcPropina = 0;
        if (esRestaurante()) {
            try {
                porcPropina = Double.parseDouble(txtPorcPropina.getText().replace(",", "."));
            } catch (Exception e) {
                ControladorAlertas.alertFail("Porcentaje de propina incorrecto. ");
                txtPorcPropina.requestFocus();
                return;
            }

            if (porcPropina < 0) {
                ControladorAlertas.alertFail("Ingrese un porcentaje válido. ");
                txtPorcPropina.requestFocus();
                return;
            }
        }

        instancias.setEfectivoDevuelta(big.getMoneda(txtEfectivo.getText()));
        instancias.setNcDevuelta(big.getMoneda(txtNC.getText()));
        instancias.setTarjetaDevuelta(big.getMoneda(txtTarjetaDebito.getText()));
        instancias.setTarjetaCredito(big.getMoneda(txtTarjetaCredito.getText()));
        instancias.setTransferencia(big.getMoneda(txtTransferencia.getText()));
        instancias.setChequeDevuelta(big.getMoneda(txtCheque.getText()));
        registrarPropina(porcPropina);

        if (big.getMoneda(txtCambio.getText()).compareTo(BigDecimal.ZERO) == - 1) {
            instancias.setDevuelta(big.getBigDecimal("0"));
        } else {
            instancias.setDevuelta(big.getMoneda(txtCambio.getText()));
        }

        if (!txtNC.getText().equals("") & !txtNC.getText().equals(this.simbolo) & !txtNC.getText().equals(this.simbolo + " ")) {
            Object[][] notas = instancias.getSql().getNcCliente(cliente);
            BigDecimal nc = big.getMoneda(txtNC.getText());

            for (Object[] nota : notas) {
                if (nc.compareTo(big.getBigDecimal("0")) == -1) {
                    break;
                } else if (big.getBigDecimal(nota[0]).compareTo(nc) == -1 || big.getBigDecimal(nota[0]).compareTo(nc) == 0) {
                    nc = nc.subtract(big.getBigDecimal(nota[0]));
                    if (!instancias.getSql().descontarNc((String) nota[1], "0")) {
                        ControladorAlertas.alertFail("Hubo un problema al modificar el saldo de la nota credito: " + nota[1]);
                    }
                } else {
                    if (!instancias.getSql().descontarNc((String) nota[1], String.valueOf((big.getBigDecimal(nota[0])).subtract(nc)))) {
                        ControladorAlertas.alertFail("Hubo un problema al modificar el saldo de la nota credito: " + nota[1]);
                    }
                    nc = nc.subtract(big.getBigDecimal(nota[0]));
                }
            }
        }

        instancias.setCancelarFactura(false);
        this.dispose();
    }//GEN-LAST:event_btnGuardarActionPerformed

    private void txtEfectivoKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtEfectivoKeyReleased
        if (txtEfectivo.getText().equals("") || txtEfectivo.getText().equals(this.simbolo) || txtEfectivo.getText().equals(this.simbolo + " ")) {
            txtEfectivo.setText("0");
        }

        txtEfectivo.setText(big.setMoneda(big.getMoneda(txtEfectivo.getText())));
        calcularEfectivo();
    }//GEN-LAST:event_txtEfectivoKeyReleased

    private void txtTotalDineroKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtTotalDineroKeyReleased
        // TODO add your handling code here:
    }//GEN-LAST:event_txtTotalDineroKeyReleased

    private void txtTotalDineroKeyTyped(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtTotalDineroKeyTyped
        // TODO add your handling code here:
    }//GEN-LAST:event_txtTotalDineroKeyTyped

    private void btnCancelarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCancelarActionPerformed
        instancias.setCancelarFactura(true);
        this.dispose();
    }//GEN-LAST:event_btnCancelarActionPerformed

    private void txtTarjetaDebitoKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtTarjetaDebitoKeyReleased
        if (txtTarjetaDebito.getText().equals("") || txtTarjetaDebito.getText().equals(this.simbolo) || txtTarjetaDebito.getText().equals(this.simbolo + " ")) {
            txtTarjetaDebito.setText("0");
        }

        txtTarjetaDebito.setText(big.setMoneda(big.getMoneda(txtTarjetaDebito.getText())));
        calcularEfectivo();

        if (big.getMoneda(txtTotalDinero.getText()).compareTo(valorTotal.add(big.getMoneda(txtTotalPropina.getText()))) == 1) {
            txtTarjetaDebito.setText(big.setMoneda(big.getMoneda(txtTarjetaDebito.getText().substring(0, txtTarjetaDebito.getText().length() - 1))));
        }
        calcularEfectivo();
    }//GEN-LAST:event_txtTarjetaDebitoKeyReleased

    private void txtTarjetaDebitoKeyTyped(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtTarjetaDebitoKeyTyped
        metodos.soloNum(evt);
    }//GEN-LAST:event_txtTarjetaDebitoKeyTyped

    private void txtTarjetaCreditoKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtTarjetaCreditoKeyReleased
        if (txtTarjetaCredito.getText().equals("") || txtTarjetaCredito.getText().equals(this.simbolo) || txtTarjetaCredito.getText().equals(this.simbolo + " ")) {
            txtTarjetaCredito.setText("0");
        }

        txtTarjetaCredito.setText(big.setMoneda(big.getMoneda(txtTarjetaCredito.getText())));

        calcularEfectivo();

        if (big.getMoneda(txtTotalDinero.getText()).compareTo(valorTotal.add(big.getMoneda(txtTotalPropina.getText()))) == 1) {
            txtTarjetaCredito.setText(big.setMoneda(big.getMoneda(txtTarjetaCredito.getText().substring(0, txtTarjetaCredito.getText().length() - 1))));
        }
        calcularEfectivo();
    }//GEN-LAST:event_txtTarjetaCreditoKeyReleased

    private void txtTarjetaCreditoKeyTyped(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtTarjetaCreditoKeyTyped
        metodos.soloNum(evt);
    }//GEN-LAST:event_txtTarjetaCreditoKeyTyped

    private void txtTransferenciaKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtTransferenciaKeyReleased
        if (txtTransferencia.getText().equals("") || txtTransferencia.getText().equals(this.simbolo) || txtTransferencia.getText().equals(this.simbolo + " ")) {
            txtTransferencia.setText("0");
        }

        txtTransferencia.setText(big.setMoneda(big.getMoneda(txtTransferencia.getText())));

        calcularEfectivo();

        if (big.getMoneda(txtTotalDinero.getText()).compareTo(valorTotal.add(big.getMoneda(txtTotalPropina.getText()))) == 1) {
            txtTransferencia.setText(big.setMoneda(big.getMoneda(txtTransferencia.getText().substring(0, txtTransferencia.getText().length() - 1))));
        }
        calcularEfectivo();
    }//GEN-LAST:event_txtTransferenciaKeyReleased

    private void txtTransferenciaKeyTyped(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtTransferenciaKeyTyped
        metodos.soloNum(evt);
    }//GEN-LAST:event_txtTransferenciaKeyTyped

    private void txtPorcPropinaKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtPorcPropinaKeyReleased
        if (!esRestaurante()) {
            return;
        }

        BigDecimal porcentaje;
        try {
            porcentaje = txtPorcPropina.getText().trim().isEmpty()
                    ? BigDecimal.ZERO
                    : BigDecimal.valueOf(Double.parseDouble(txtPorcPropina.getText().replace(",", ".")));
        } catch (NumberFormatException e) {
            return;
        }
        BigDecimal total = porcentaje.multiply(valorNeto).divide(big.getBigDecimal("100"));
        txtTotalPropina.setText(big.setMonedaExacta(total));
        txtPorcPropina.setText(big.setNumero(porcentaje));
        calcularEfectivo();
    }//GEN-LAST:event_txtPorcPropinaKeyReleased

    private void txtPorcPropinaKeyTyped(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtPorcPropinaKeyTyped
        metodos.soloNum(evt);
    }//GEN-LAST:event_txtPorcPropinaKeyTyped

    private void txtTotalPropinaKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtTotalPropinaKeyReleased
        if (!esRestaurante()) {
            return;
        }
        if (txtTotalPropina.getText().equals("") || txtTotalPropina.getText().equals(this.simbolo) || txtTotalPropina.getText().equals(this.simbolo + " ")) {
            txtTotalPropina.setText("0");
        }
        txtTotalPropina.setText(big.setMonedaExacta(big.getMoneda(txtTotalPropina.getText())));
        txtPorcPropina.setText("0");
        calcularEfectivo();
    }//GEN-LAST:event_txtTotalPropinaKeyReleased

    private void txtTotalPropinaKeyTyped(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtTotalPropinaKeyTyped
        metodos.soloNum(evt);
    }//GEN-LAST:event_txtTotalPropinaKeyTyped

    private void txtTotalGeneralKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtTotalGeneralKeyReleased
        // TODO add your handling code here:
    }//GEN-LAST:event_txtTotalGeneralKeyReleased

    private void txtTotalGeneralKeyTyped(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtTotalGeneralKeyTyped
        // TODO add your handling code here:
    }//GEN-LAST:event_txtTotalGeneralKeyTyped

    private void btnPagarTodoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnPagarTodoActionPerformed
        BigDecimal otrosPagos = big.getMoneda(txtNC.getText()).add(big.getMoneda(txtCheque.getText()))
                .add(big.getMoneda(txtTarjetaCredito.getText())).add(big.getMoneda(txtTarjetaDebito.getText()))
                .add(big.getMoneda(txtTransferencia.getText()));
        BigDecimal pendiente = valorTotal.add(big.getMoneda(txtTotalPropina.getText())).subtract(otrosPagos).max(BigDecimal.ZERO);
        txtValor.setText(big.setMoneda(pendiente));
        calcularEfectivo();
    }//GEN-LAST:event_btnPagarTodoActionPerformed

    public void calcularEfectivo() {
        BigDecimal efectivo, otrosPagos, total, totalPago;

        if (txtValor.getText().equals("") || txtValor.getText().equals(this.simbolo)) {
            txtValor.setText("0");
        }

        total = big.getMoneda(txtTotal.getText());

        otrosPagos = (big.getMoneda(txtNC.getText()).add(big.getMoneda(txtCheque.getText())))
                .add(big.getMoneda(txtTarjetaCredito.getText())).add(big.getMoneda(txtTarjetaDebito.getText()))
                .add(big.getMoneda(txtTransferencia.getText()));

        efectivo = total.subtract(otrosPagos);
        totalPago = otrosPagos.add(big.getMoneda(txtValor.getText()));

        int res = efectivo.compareTo(big.getBigDecimal("0"));

        if (res == 1) {
            txtEfectivo.setText(big.setMoneda(efectivo));
        } else {
            txtEfectivo.setText(this.simbolo + " 0");
        }

        txtTotalDinero.setText(big.setMoneda(big.getBigDecimal(totalPago)));

        BigDecimal valorTotal = this.valorTotal.add(big.getMoneda(txtTotalPropina.getText()));
        txtCambio.setText(big.setMoneda(totalPago.subtract(valorTotal)));
        txtTotalGeneral.setText(big.setMoneda(valorTotal));

        marcarEstadoPago(totalPago.subtract(valorTotal).compareTo(BigDecimal.ZERO) >= 0);
    }

    private static final Color FONDO_PAGO_INCOMPLETO = new Color(253, 236, 234);
    private static final Color TEXTO_PAGO_INCOMPLETO = new Color(169, 50, 38);
    private static final Color FONDO_PAGO_COMPLETO = new Color(232, 248, 240);
    private static final Color TEXTO_PAGO_COMPLETO = new Color(30, 132, 73);

    private void marcarEstadoPago(boolean completo) {
        Color fondo = completo ? FONDO_PAGO_COMPLETO : FONDO_PAGO_INCOMPLETO;
        Color texto = completo ? TEXTO_PAGO_COMPLETO : TEXTO_PAGO_INCOMPLETO;
        for (javax.swing.JTextField campo : new javax.swing.JTextField[]{txtValor, txtNC, txtCheque, txtTarjetaCredito, txtTarjetaDebito, txtTransferencia}) {
            campo.setBackground(fondo);
            campo.setForeground(texto);
        }
        txtCambio.setForeground(texto);
    }

    public static void main(String args[]) {
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                VistaInformacionAdicional dialog = new VistaInformacionAdicional(new javax.swing.JFrame(), true, new BigDecimal(BigInteger.ZERO), null, null, new BigDecimal(BigInteger.ZERO));
                dialog.addWindowListener(new java.awt.event.WindowAdapter() {
                    @Override
                    public void windowClosing(java.awt.event.WindowEvent e) {
                        System.exit(0);

                    }
                });
                dialog.setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private Vista.Estilos.Componentes.BotonAccion btnCancelar;
    private Vista.Estilos.Componentes.BotonAccion btnGuardar;
    private Vista.Estilos.Componentes.BotonAccion btnPagarTodo;
    private javax.swing.ButtonGroup buttonGroup1;
    private Vista.Estilos.Componentes.PanelTarjeta jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JSeparator jSeparator1;
    private javax.swing.JSeparator jSeparator2;
    private javax.swing.JSeparator jSeparator4;
    private Vista.Estilos.Componentes.Etiqueta lbCheque1;
    private Vista.Estilos.Componentes.Etiqueta lbCheque2;
    private Vista.Estilos.Componentes.Etiqueta lbCheque7;
    private Vista.Estilos.Componentes.Etiqueta lbCheque8;
    private Vista.Estilos.Componentes.Etiqueta lbCheque9;
    private Vista.Estilos.Componentes.Etiqueta lbEfectivo;
    private Vista.Estilos.Componentes.Etiqueta lbEtiqueta;
    private Vista.Estilos.Componentes.Etiqueta lbEtiqueta1;
    private Vista.Estilos.Componentes.Etiqueta lbEtiqueta2;
    private Vista.Estilos.Componentes.Etiqueta lbNC;
    private Vista.Estilos.Componentes.Etiqueta lbPropina;
    private javax.swing.JPanel pnlInformacionAdicional;
    private Vista.Estilos.Componentes.CampoTexto txtCambio;
    private Vista.Estilos.Componentes.CampoTexto txtCheque;
    private Vista.Estilos.Componentes.CampoTexto txtEfectivo;
    private Vista.Estilos.Componentes.CampoTexto txtNC;
    private Vista.Estilos.Componentes.CampoTexto txtPorcPropina;
    private Vista.Estilos.Componentes.CampoTexto txtTarjetaCredito;
    private Vista.Estilos.Componentes.CampoTexto txtTarjetaDebito;
    private Vista.Estilos.Componentes.CampoTexto txtTransferencia;
    private Vista.Estilos.Componentes.Etiqueta lbTransferencia;
    private Vista.Estilos.Componentes.CampoTexto txtTotal;
    private Vista.Estilos.Componentes.CampoTexto txtTotalDinero;
    private Vista.Estilos.Componentes.CampoTexto txtTotalGeneral;
    private Vista.Estilos.Componentes.CampoTexto txtTotalPropina;
    private Vista.Estilos.Componentes.CampoTexto txtValor;
    // End of variables declaration//GEN-END:variables
}
