package Vista.Contactos;

import Controlador.Alertas.ControladorAlertas;
import Dao.Terceros.DaoContactos;
import Enums.TipoContacto;
import Modelo.Contactos.ModeloContacto;
import clases.Instancias;
import clases.metodosGenerales;
import Vista.Ventas.VistaFactura;
import java.awt.event.ActionEvent;
import java.util.Collections;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.KeyStroke;
import javax.swing.RowFilter;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;

public class VistaBuscadorContactos extends javax.swing.JDialog {

    DefaultTableModel modelo;
    TableRowSorter modeloOrdenado;
    Instancias instancias;
    private String opc = "";
    private VistaFactura factura;
    private boolean buscarInactivos;
    private String tipoBuscador = "";
    private TipoContacto tipoContacto;
    private boolean soloSeleccion;
    private String contactoSeleccionado;
    private javax.swing.JRadioButton[] opcionesFiltro;
    private final javax.swing.JLabel lbFiltroActual = new javax.swing.JLabel();

    public void setTipoContacto(TipoContacto tipoContacto) {
        this.tipoContacto = tipoContacto;
    }

    public String getTipoBuscador() {
        return tipoBuscador;
    }

    public void setTipoBuscador(String tipoBuscador) {
        this.tipoBuscador = tipoBuscador;
    }

    public VistaFactura getFactura() {
        return factura;
    }

    public void setFactura(VistaFactura factura) {
        this.factura = factura;
    }

    public VistaBuscadorContactos(java.awt.Frame parent, boolean modal, boolean buscarInactivos, Object[][] datos, String cod) {
        super(parent, modal);
        initComponents();
        construirDiseno();

        this.instancias = Instancias.getInstancias();

        try {
            tblRegistros.getSelectionModel().setSelectionInterval(0, 0);
        } catch (ArrayIndexOutOfBoundsException exp) {
        }

        this.buscarInactivos = buscarInactivos;

        this.getRootPane().registerKeyboardAction(accion("cerrar", this), KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), JComponent.WHEN_ANCESTOR_OF_FOCUSED_COMPONENT);
    }

    private void construirDiseno() {
        opcionesFiltro = new javax.swing.JRadioButton[]{rd2, rd1, rdTelefono};
        for (javax.swing.JRadioButton opcion : opcionesFiltro) {
            filtro.add(opcion);
        }
        rd2.setSelected(true);

        javax.swing.JLabel lbBuscar = new javax.swing.JLabel("Buscar:");
        Vista.Estilos.EstiloFormulario.etiqueta(lbBuscar);
        Vista.Estilos.EstiloFormulario.campo(txtId, 15);
        txtId.setPreferredSize(new java.awt.Dimension(380, 36));
        txtId.setToolTipText("Escriba para filtrar. Flechas izquierda/derecha cambian el campo de búsqueda");

        javax.swing.JLabel lbFiltro = new javax.swing.JLabel("Filtrar por:");
        Vista.Estilos.EstiloFormulario.etiqueta(lbFiltro);
        lbFiltroActual.setFont(new java.awt.Font("Century Gothic", java.awt.Font.BOLD, 13));
        lbFiltroActual.setForeground(Vista.Estilos.EstiloModal.ENCABEZADO);
        lbFiltroActual.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lbFiltroActual.setPreferredSize(new java.awt.Dimension(110, 34));
        javax.swing.JButton btnFiltroAnterior = new javax.swing.JButton();
        javax.swing.JButton btnFiltroSiguiente = new javax.swing.JButton();
        Vista.Estilos.EstiloFormulario.botonIcono(btnFiltroAnterior, Vista.Estilos.IconoAccion.Tipo.ANTERIOR, "Filtro anterior (flecha izquierda)");
        Vista.Estilos.EstiloFormulario.botonIcono(btnFiltroSiguiente, Vista.Estilos.IconoAccion.Tipo.SIGUIENTE, "Filtro siguiente (flecha derecha)");
        btnFiltroAnterior.setPreferredSize(new java.awt.Dimension(34, 34));
        btnFiltroSiguiente.setPreferredSize(new java.awt.Dimension(34, 34));
        btnFiltroAnterior.addActionListener(e -> cambiarFiltro(-1));
        btnFiltroSiguiente.addActionListener(e -> cambiarFiltro(1));

        javax.swing.JPanel selectorFiltro = new javax.swing.JPanel(new java.awt.BorderLayout());
        selectorFiltro.setBackground(java.awt.Color.WHITE);
        selectorFiltro.setBorder(javax.swing.BorderFactory.createLineBorder(Vista.Estilos.EstiloFormulario.BORDE_TARJETA));
        selectorFiltro.add(btnFiltroAnterior, java.awt.BorderLayout.WEST);
        selectorFiltro.add(lbFiltroActual, java.awt.BorderLayout.CENTER);
        selectorFiltro.add(btnFiltroSiguiente, java.awt.BorderLayout.EAST);

        javax.swing.JPanel busqueda = new javax.swing.JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 10, 0));
        busqueda.setOpaque(false);
        busqueda.add(lbBuscar);
        busqueda.add(txtId);
        busqueda.add(javax.swing.Box.createHorizontalStrut(14));
        busqueda.add(lbFiltro);
        busqueda.add(selectorFiltro);

        javax.swing.JPanel encabezado = new javax.swing.JPanel(new java.awt.BorderLayout());
        Vista.Estilos.EstiloFormulario.tarjeta(encabezado, 10, 14);
        encabezado.add(busqueda, java.awt.BorderLayout.CENTER);

        btnAgregarContacto.setText("NUEVO CONTACTO");
        Vista.Estilos.EstiloFormulario.boton(btnAgregarContacto, Vista.Estilos.IconoAccion.Tipo.AGREGAR, Vista.Estilos.EstiloFormulario.Variante.CONTORNO);
        btnEste.setText("SELECCIONAR");
        Vista.Estilos.EstiloFormulario.boton(btnEste, Vista.Estilos.IconoAccion.Tipo.GUARDAR, Vista.Estilos.EstiloFormulario.Variante.PRIMARIO);
        btnEste.setToolTipText("Seleccionar el contacto (Enter)");
        javax.swing.JPanel pie = new javax.swing.JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT, 10, 0));
        pie.setOpaque(false);
        pie.add(btnAgregarContacto);
        pie.add(btnEste);

        jPanel1.removeAll();
        jPanel1.setLayout(new java.awt.BorderLayout(0, 12));
        jPanel1.setBackground(Vista.Estilos.EstiloFormulario.FONDO_PANTALLA);
        jPanel1.setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 20, 14, 20));
        jPanel1.add(encabezado, java.awt.BorderLayout.NORTH);
        jPanel1.add(jScrollPane1, java.awt.BorderLayout.CENTER);
        jPanel1.add(pie, java.awt.BorderLayout.SOUTH);
        jPanel1.setPreferredSize(new java.awt.Dimension(1000, 640));
        Vista.Estilos.EstiloFormulario.marcar(jPanel1);
        Vista.Estilos.EstiloFormulario.tabla(jScrollPane1, tblRegistros);

        actualizarEtiquetaFiltro();
        pack();
    }

    private void cambiarFiltro(int paso) {
        int actual = 0;
        for (int i = 0; i < opcionesFiltro.length; i++) {
            if (opcionesFiltro[i].isSelected()) {
                actual = i;
            }
        }
        int siguiente = (actual + paso + opcionesFiltro.length) % opcionesFiltro.length;
        opcionesFiltro[siguiente].setSelected(true);
        actualizarEtiquetaFiltro();
        txtId.requestFocus();
    }

    private void actualizarEtiquetaFiltro() {
        for (javax.swing.JRadioButton opcion : opcionesFiltro) {
            if (opcion.isSelected()) {
                lbFiltroActual.setText(opcion.getText());
            }
        }
    }

    private RowFilter<Object, Object> filtroTexto(int columna) {
        return RowFilter.regexFilter("(?i)" + java.util.regex.Pattern.quote(txtId.getText()), columna);
    }

    private ActionListener accion(final String opc, final JDialog ventana) {
        ActionListener a = new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                switch (opc) {
                    case "cerrar":
                        ventana.dispose();
                        break;
                }
            }
        };
        return a;

    }

    public String getOpc() {
        return opc;
    }

    public void setOpc(String opc) {
        this.opc = opc;
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        filtro = new javax.swing.ButtonGroup();
        jPanel1 = new javax.swing.JPanel();
        rd4 = new javax.swing.JRadioButton();
        rd1 = new javax.swing.JRadioButton();
        rd2 = new javax.swing.JRadioButton();
        rdTelefono = new javax.swing.JRadioButton();
        txtId = new Vista.Estilos.Componentes.CampoTexto();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblRegistros = new Vista.Estilos.Componentes.TablaEstilo();
        btnEste = new Vista.Estilos.Componentes.BotonAccion();
        btnAgregarContacto = new Vista.Estilos.Componentes.BotonAccion();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Buscador de clientes...");

        jPanel1.setBackground(new java.awt.Color(251, 252, 253));

        rd4.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        rd4.setSelected(true);
        rd4.setText("General");
        rd4.addItemListener(new java.awt.event.ItemListener() {
            public void itemStateChanged(java.awt.event.ItemEvent evt) {
                rd4ItemStateChanged(evt);
            }
        });
        rd4.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                rd4ActionPerformed(evt);
            }
        });

        rd1.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        rd1.setText("Nombre");
        rd1.addItemListener(new java.awt.event.ItemListener() {
            public void itemStateChanged(java.awt.event.ItemEvent evt) {
                rd1ItemStateChanged(evt);
            }
        });

        rd2.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        rd2.setText("CC/Nit");
        rd2.addItemListener(new java.awt.event.ItemListener() {
            public void itemStateChanged(java.awt.event.ItemEvent evt) {
                rd2ItemStateChanged(evt);
            }
        });

        rdTelefono.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        rdTelefono.setText("Teléfono");
        rdTelefono.addItemListener(new java.awt.event.ItemListener() {
            public void itemStateChanged(java.awt.event.ItemEvent evt) {
                rdTelefonoItemStateChanged(evt);
            }
        });

        txtId.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        txtId.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtIdActionPerformed(evt);
            }
        });
        txtId.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtIdKeyReleased(evt);
            }
        });

        tblRegistros.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        tblRegistros.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Codigo", "Nombre", "Dirección", "Teléfono"
            }
        ));
        tblRegistros.setRowHeight(24);
        tblRegistros.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tblRegistrosMouseClicked(evt);
            }
        });
        tblRegistros.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                tblRegistrosKeyReleased(evt);
            }
        });
        jScrollPane1.setViewportView(tblRegistros);

        btnEste.setText("SELECCIONAR");
        btnEste.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnEsteActionPerformed(evt);
            }
        });

        btnAgregarContacto.setText("NUEVO CONTACTO");
        btnAgregarContacto.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnAgregarContactoActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 826, Short.MAX_VALUE)
                    .addComponent(txtId)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addComponent(rd4)
                        .addGap(10, 10, 10)
                        .addComponent(rd1)
                        .addGap(10, 10, 10)
                        .addComponent(rd2)
                        .addGap(10, 10, 10)
                        .addComponent(rdTelefono)
                        .addGap(0, 0, Short.MAX_VALUE)))
                .addContainerGap())
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(btnAgregarContacto, javax.swing.GroupLayout.PREFERRED_SIZE, 173, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(btnEste, javax.swing.GroupLayout.PREFERRED_SIZE, 140, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(10, 10, 10)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(rd1)
                    .addComponent(rd2)
                    .addComponent(rdTelefono)
                    .addComponent(rd4))
                .addGap(5, 5, 5)
                .addComponent(txtId, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(5, 5, 5)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 470, Short.MAX_VALUE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(btnEste, javax.swing.GroupLayout.PREFERRED_SIZE, 35, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnAgregarContacto, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(10, 10, 10))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnEsteActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEsteActionPerformed
        seleccionarContacto((String) tblRegistros.getValueAt(tblRegistros.getSelectedRow(), 0));
    }//GEN-LAST:event_btnEsteActionPerformed

    public void activarSoloSeleccion() {
        this.soloSeleccion = true;
    }

    public String getContactoSeleccionado() {
        return contactoSeleccionado;
    }

    private void seleccionarContacto(String identificacion) {
        if (soloSeleccion) {
            contactoSeleccionado = identificacion;
            this.dispose();
            return;
        }

        instancias.setValorCampo(identificacion);
        this.dispose();
        metodosGenerales.presionarEnter(instancias.getCampoActual());
    }

    private void registrarContacto() {
        VistaContactoRapido modal = new VistaContactoRapido(instancias.getMenu(), true);
        modal.preparar(tipoContactoInicial(), txtId.getText(), instancias.getConfiguraciones().isFacturaElectronica());
        modal.setVisible(true);

        if (!modal.isAceptado()) {
            txtId.requestFocus();
            return;
        }

        ModeloContacto contacto = modal.getContacto();
        if (!modal.isContactoNuevo()) {
            seleccionarContacto(contacto.getId());
            return;
        }

        if (!new DaoContactos().guardar(contacto, Collections.emptyList(), Collections.emptyList())) {
            ControladorAlertas.alertFail("No fue posible guardar el contacto");
            return;
        }

        ControladorAlertas.alertSuccess("Contacto registrado con éxito");
        seleccionarContacto(contacto.getId());
    }

    private TipoContacto tipoContactoInicial() {
        if (tipoContacto != null) {
            return tipoContacto;
        }
        switch (opc) {
            case "ingreso":
            case "egreso":
                return TipoContacto.PROVEEDOR;
            default:
                return TipoContacto.TERCERO;
        }
    }

    private void txtIdKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtIdKeyReleased
        filtrar(evt);
    }//GEN-LAST:event_txtIdKeyReleased

    public void filtrar(java.awt.event.KeyEvent evt) {
        if ((evt.getKeyCode() == 40 || evt.getKeyCode() == 38)) {
            int aumento = -1;

            if (evt.getKeyCode() == 40) {
                aumento = 1;
            }

            int fila = tblRegistros.getSelectionModel().getMinSelectionIndex() + aumento;
            try {

                if (fila == tblRegistros.getRowCount() && aumento == 1) {
                    fila = 0;
                }

                tblRegistros.getSelectionModel().setSelectionInterval(fila, fila);

            } catch (ArrayIndexOutOfBoundsException exp) {
            }
            return;
        }

        if (evt.getKeyCode() == KeyEvent.VK_ENTER) {
            btnEsteActionPerformed(null);
            return;
        }

        if (evt.getSource() == txtId && (evt.getKeyCode() == KeyEvent.VK_RIGHT || evt.getKeyCode() == KeyEvent.VK_LEFT)) {
            cambiarFiltro(evt.getKeyCode() == KeyEvent.VK_RIGHT ? 1 : -1);
            return;
        }

        if (modeloOrdenado == null) {
            return;
        }

        int i = -1;
        if (rd2.isSelected()) {
            modeloOrdenado.setRowFilter(filtroTexto(0));
            if (tblRegistros.getRowCount() == 0) {
                modeloOrdenado.setRowFilter(filtroTexto(1));
                if (tblRegistros.getRowCount() == 0) {
                    modeloOrdenado.setRowFilter(filtroTexto(3));
                }
            }
        } else if (rd1.isSelected()) {
            i = 1;
        } else if (rdTelefono.isSelected()) {
            i = 3;
        }
        if (i > -1) {
            modeloOrdenado.setRowFilter(filtroTexto(i));
        }

        try {
            tblRegistros.getSelectionModel().setSelectionInterval(0, 0);
        } catch (ArrayIndexOutOfBoundsException exp) {
        }

    }
    private void txtIdActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtIdActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtIdActionPerformed

    private void tblRegistrosKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_tblRegistrosKeyReleased
        if (evt.getKeyCode() == KeyEvent.VK_ENTER) {
            if (tblRegistros.getRowCount() > 1) {
                tblRegistros.getSelectionModel().setSelectionInterval(tblRegistros.getSelectionModel().getMinSelectionIndex() - 1, tblRegistros.getSelectionModel().getMinSelectionIndex() - 1);
            }
            btnEsteActionPerformed(null);
        }
    }//GEN-LAST:event_tblRegistrosKeyReleased

    private void tblRegistrosMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tblRegistrosMouseClicked
        if (evt.getClickCount() > 1) {
            btnEsteActionPerformed(null);
        }
    }//GEN-LAST:event_tblRegistrosMouseClicked

    private void btnAgregarContactoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAgregarContactoActionPerformed
        registrarContacto();
    }//GEN-LAST:event_btnAgregarContactoActionPerformed

    private void rd4ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_rd4ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_rd4ActionPerformed

    private void rd1ItemStateChanged(java.awt.event.ItemEvent evt) {//GEN-FIRST:event_rd1ItemStateChanged
        KeyEvent x = new KeyEvent(this, WIDTH, WIDTH, WIDTH, KeyEvent.CTRL_MASK);
        filtrar(x);
    }//GEN-LAST:event_rd1ItemStateChanged

    private void rd2ItemStateChanged(java.awt.event.ItemEvent evt) {//GEN-FIRST:event_rd2ItemStateChanged
        KeyEvent x = new KeyEvent(this, WIDTH, WIDTH, WIDTH, KeyEvent.CTRL_MASK);
        filtrar(x);
    }//GEN-LAST:event_rd2ItemStateChanged

    private void rdTelefonoItemStateChanged(java.awt.event.ItemEvent evt) {//GEN-FIRST:event_rdTelefonoItemStateChanged
        KeyEvent x = new KeyEvent(this, WIDTH, WIDTH, WIDTH, KeyEvent.CTRL_MASK);
        filtrar(x);
    }//GEN-LAST:event_rdTelefonoItemStateChanged

    private void rd4ItemStateChanged(java.awt.event.ItemEvent evt) {//GEN-FIRST:event_rd4ItemStateChanged
        KeyEvent x = new KeyEvent(this, WIDTH, WIDTH, WIDTH, KeyEvent.CTRL_MASK);
        filtrar(x);
    }//GEN-LAST:event_rd4ItemStateChanged

    public void noEncontrado(String codigo) {

        txtId.setText(codigo);

        //Siempre va a estar con la consulta, si es true osea, necesita buscar tambien los falsos ira vacia y buscara todo.
        String consulta = "";

        if (!buscarInactivos) {
            consulta = " Where activo = false ";
        }

        if (tipoBuscador.equals("convenio")) {
            if (consulta.equals("")) {
                consulta = " Where convenio <> '' ";
            } else {
                consulta = consulta + " AND convenio <> '' ";
            }
        }

        System.out.println("consulta " + consulta);
        tblRegistros.setModel(instancias.getSql().getRegistrosTerceros(consulta));
        modelo = (DefaultTableModel) tblRegistros.getModel();
        modeloOrdenado = new TableRowSorter<>(modelo);
        tblRegistros.setRowSorter(modeloOrdenado);

        txtId.requestFocus();

        modeloOrdenado.setRowFilter(RowFilter.regexFilter("(?i)" + java.util.regex.Pattern.quote(codigo), 1));
        try {
            tblRegistros.getSelectionModel().setSelectionInterval(0, 0);
        } catch (ArrayIndexOutOfBoundsException exp) {
        }

        if (tblRegistros.getColumnModel().getColumnCount() > 0) {
            tblRegistros.getColumnModel().getColumn(0).setMinWidth(130);
            tblRegistros.getColumnModel().getColumn(0).setPreferredWidth(130);
            tblRegistros.getColumnModel().getColumn(0).setMaxWidth(130);

            tblRegistros.getColumnModel().getColumn(2).setMinWidth(0);
            tblRegistros.getColumnModel().getColumn(2).setPreferredWidth(0);
            tblRegistros.getColumnModel().getColumn(2).setMaxWidth(0);

            tblRegistros.getColumnModel().getColumn(3).setMinWidth(130);
            tblRegistros.getColumnModel().getColumn(3).setPreferredWidth(130);
            tblRegistros.getColumnModel().getColumn(3).setMaxWidth(130);

            tblRegistros.getColumnModel().getColumn(4).setMinWidth(0);
            tblRegistros.getColumnModel().getColumn(4).setPreferredWidth(0);
            tblRegistros.getColumnModel().getColumn(4).setMaxWidth(0);

            tblRegistros.getColumnModel().getColumn(5).setMinWidth(100);
            tblRegistros.getColumnModel().getColumn(5).setPreferredWidth(120);
            tblRegistros.getColumnModel().getColumn(5).setMaxWidth(150);

        }
    }

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ClassNotFoundException ex) {
            java.util.logging.Logger.getLogger(VistaBuscadorContactos.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(VistaBuscadorContactos.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(VistaBuscadorContactos.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(VistaBuscadorContactos.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>

        /* Create and display the dialog */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                VistaBuscadorContactos dialog = new VistaBuscadorContactos(new javax.swing.JFrame(), true, false, null, "");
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
    private Vista.Estilos.Componentes.BotonAccion btnAgregarContacto;
    private Vista.Estilos.Componentes.BotonAccion btnEste;
    private javax.swing.ButtonGroup filtro;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JRadioButton rd1;
    private javax.swing.JRadioButton rd2;
    private javax.swing.JRadioButton rd4;
    private javax.swing.JRadioButton rdTelefono;
    private Vista.Estilos.Componentes.TablaEstilo tblRegistros;
    private Vista.Estilos.Componentes.CampoTexto txtId;
    // End of variables declaration//GEN-END:variables
}
