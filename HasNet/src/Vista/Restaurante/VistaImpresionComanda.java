package Vista.Restaurante;

import Impresiones.ImpresionesRestaurante.GeneradorReporteRestaurante;
import Utilidades.DatosMaestra;
import clases.Instancias;
import clases.metodosGenerales;
import java.util.List;
import javax.swing.table.DefaultTableModel;

public class VistaImpresionComanda extends javax.swing.JDialog {

    private Instancias instancias;
    private final String vendedor;
    metodosGenerales metodos = new metodosGenerales();

    public VistaImpresionComanda(java.awt.Frame parent, boolean modal, String observaciones, String vendedor) {
        super(parent, modal);
        initComponents();

        this.setLocationRelativeTo(null);
        this.vendedor = vendedor;
        txtObservaciones.setText(observaciones);
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel();
        txtNit = new javax.swing.JTextField();
        lbNit1 = new Vista.Estilos.Componentes.Etiqueta();
        txtCongelada = new Vista.Estilos.Componentes.Etiqueta();
        lbInstruccion = new Vista.Estilos.Componentes.Etiqueta();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblProductos = new Vista.Estilos.Componentes.TablaEstilo();
        lbObservaciones = new Vista.Estilos.Componentes.Etiqueta();
        jScrollPane2 = new javax.swing.JScrollPane();
        txtObservaciones = new javax.swing.JTextArea();
        btnNoGenerarComanda = new Vista.Estilos.Componentes.BotonAccion();
        btnGenerarComanda = new Vista.Estilos.Componentes.BotonAccion();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setUndecorated(true);

        jPanel1.setBackground(new java.awt.Color(255, 255, 255));
        jPanel1.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(52, 152, 219), 2));

        txtNit.setEditable(false);
        txtNit.setBackground(new java.awt.Color(255, 255, 255));
        txtNit.setFont(new java.awt.Font("Arial", 1, 30)); // NOI18N
        txtNit.setForeground(new java.awt.Color(44, 62, 80));
        txtNit.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        txtNit.setText("Mesa. 5");
        txtNit.setBorder(null);
        txtNit.setName("CC/NIT"); // NOI18N
        txtNit.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtNitKeyReleased(evt);
            }
            public void keyTyped(java.awt.event.KeyEvent evt) {
                txtNitKeyTyped(evt);
            }
        });

        lbNit1.setFont(new java.awt.Font("Arial", 0, 13)); // NOI18N
        lbNit1.setForeground(new java.awt.Color(120, 130, 140));
        lbNit1.setText("Comanda de la congelada No.");

        txtCongelada.setFont(new java.awt.Font("Arial", 1, 13)); // NOI18N
        txtCongelada.setForeground(new java.awt.Color(120, 130, 140));
        txtCongelada.setText("123");

        lbInstruccion.setFont(new java.awt.Font("Arial", 1, 14)); // NOI18N
        lbInstruccion.setForeground(new java.awt.Color(44, 62, 80));
        lbInstruccion.setText("Marque los productos que desea enviar a cocina");

        tblProductos.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        tblProductos.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Codigo", "Producto", "Enviar", "Plato"
            }
        ) {
            Class[] types = new Class [] {
                java.lang.Object.class, java.lang.Object.class, java.lang.Boolean.class, java.lang.Object.class
            };
            boolean[] canEdit = new boolean [] {
                false, false, true, true
            };

            public Class getColumnClass(int columnIndex) {
                return types [columnIndex];
            }

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tblProductos.setRowHeight(30);
        tblProductos.getTableHeader().setReorderingAllowed(false);
        jScrollPane1.setViewportView(tblProductos);
        if (tblProductos.getColumnModel().getColumnCount() > 0) {
            tblProductos.getColumnModel().getColumn(0).setMinWidth(0);
            tblProductos.getColumnModel().getColumn(0).setPreferredWidth(0);
            tblProductos.getColumnModel().getColumn(0).setMaxWidth(0);
            tblProductos.getColumnModel().getColumn(2).setMinWidth(80);
            tblProductos.getColumnModel().getColumn(2).setPreferredWidth(80);
            tblProductos.getColumnModel().getColumn(2).setMaxWidth(80);
            tblProductos.getColumnModel().getColumn(3).setMinWidth(0);
            tblProductos.getColumnModel().getColumn(3).setPreferredWidth(0);
            tblProductos.getColumnModel().getColumn(3).setMaxWidth(0);
        }

        lbObservaciones.setFont(new java.awt.Font("Arial", 1, 13)); // NOI18N
        lbObservaciones.setForeground(new java.awt.Color(44, 62, 80));
        lbObservaciones.setText("Observaciones");

        jScrollPane2.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(221, 226, 232)));

        txtObservaciones.setEditable(false);
        txtObservaciones.setBackground(new java.awt.Color(247, 249, 250));
        txtObservaciones.setColumns(20);
        txtObservaciones.setFont(new java.awt.Font("Arial", 0, 13)); // NOI18N
        txtObservaciones.setForeground(new java.awt.Color(44, 62, 80));
        txtObservaciones.setLineWrap(true);
        txtObservaciones.setRows(3);
        txtObservaciones.setWrapStyleWord(true);
        jScrollPane2.setViewportView(txtObservaciones);

        btnNoGenerarComanda.setVariante("SECUNDARIO");
        btnNoGenerarComanda.setText("NO GENERAR");
        btnNoGenerarComanda.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnNoGenerarComandaActionPerformed(evt);
            }
        });

        btnGenerarComanda.setVariante("PRIMARIO");
        btnGenerarComanda.setText("GENERAR COMANDA");
        btnGenerarComanda.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnGenerarComandaActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(20, 20, 20)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(txtNit)
                    .addGroup(javax.swing.GroupLayout.Alignment.CENTER, jPanel1Layout.createSequentialGroup()
                        .addComponent(lbNit1)
                        .addGap(4, 4, 4)
                        .addComponent(txtCongelada))
                    .addComponent(lbInstruccion, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 520, Short.MAX_VALUE)
                    .addComponent(lbObservaciones, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jScrollPane2)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                        .addComponent(btnNoGenerarComanda, javax.swing.GroupLayout.PREFERRED_SIZE, 170, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(8, 8, 8)
                        .addComponent(btnGenerarComanda, javax.swing.GroupLayout.PREFERRED_SIZE, 190, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(20, 20, 20))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(18, 18, 18)
                .addComponent(txtNit, javax.swing.GroupLayout.PREFERRED_SIZE, 44, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(2, 2, 2)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lbNit1)
                    .addComponent(txtCongelada))
                .addGap(16, 16, 16)
                .addComponent(lbInstruccion)
                .addGap(6, 6, 6)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 240, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(14, 14, 14)
                .addComponent(lbObservaciones)
                .addGap(4, 4, 4)
                .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 60, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnNoGenerarComanda, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnGenerarComanda, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18))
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

    private void txtNitKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtNitKeyReleased

    }//GEN-LAST:event_txtNitKeyReleased

    private void txtNitKeyTyped(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtNitKeyTyped
        // TODO add your handling code here:
    }//GEN-LAST:event_txtNitKeyTyped

    private void btnGenerarComandaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnGenerarComandaActionPerformed
        String congelada = "CONGELADA-" + txtCongelada.getText();

        String condicion = "where factura = '" + congelada + "' AND (";
        boolean entro = false;
        for (int i = 0; i < tblProductos.getRowCount(); i++) {
            if ((Boolean) tblProductos.getValueAt(i, 2) == true) {
                condicion = condicion + " consecutivo ='" + tblProductos.getValueAt(i, 3).toString() + "' OR";
                entro = true;
            }
        }
        if (entro) {
            condicion = condicion.substring(0, condicion.length() - 2) + ") ";
        } else {
            condicion = "where factura ='" + congelada + "' ";
        }

        String impresoraComanda = DatosMaestra.getImpresoraComanda();
        String condicionComanda = condicion;
        String numero = txtCongelada.getText();
        String observaciones = txtObservaciones.getText();
        String mesa = txtNit.getText().replace("MESA-", "");

        this.dispose();

        GeneradorReporteRestaurante reporteRestaurante = new GeneradorReporteRestaurante(instancias);
        new Impresiones.Documentos.ServicioImpresionDocumentos().imprimir(Impresiones.Documentos.TipoDocumentoImpresion.COMANDA,
                (copia, imprimirDirecto) -> reporteRestaurante.verComanda(condicionComanda, numero, observaciones, numero,
                        mesa, !imprimirDirecto, impresoraComanda, vendedor));
    }//GEN-LAST:event_btnGenerarComandaActionPerformed

    private void btnNoGenerarComandaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnNoGenerarComandaActionPerformed
        this.dispose();
    }//GEN-LAST:event_btnNoGenerarComandaActionPerformed

    public void setInstancias(Instancias instancias, String congelada, Boolean estado, List<Object> productosIniciales) {
        this.instancias = instancias;
        txtCongelada.setText(congelada);

        Object[][] mat = instancias.getSql().getProductosVenta("CONGELADA-" + congelada);

        for (Object[] reg : mat) {
            if (reg[8] != null && !reg[8].toString().trim().isEmpty()) {
                txtNit.setText(reg[8].toString());
            }
            ((DefaultTableModel) tblProductos.getModel()).addRow(new Object[]{reg[0], reg[2], estado, reg[9] == null ? "" : reg[9]});
        }

        if (productosIniciales != null && !productosIniciales.isEmpty()) {
            for (int i = 0; i < tblProductos.getRowCount(); i++) {
                Object codigo = tblProductos.getValueAt(i, 3);
                tblProductos.setValueAt(!productosIniciales.contains(codigo), i, 2);
            }
        }
    }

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
            java.util.logging.Logger.getLogger(VistaImpresionComanda.class
                    .getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(VistaImpresionComanda.class
                    .getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(VistaImpresionComanda.class
                    .getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(VistaImpresionComanda.class
                    .getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the dialog */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                VistaImpresionComanda dialog = new VistaImpresionComanda(new javax.swing.JFrame(), true, null, "");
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
    private Vista.Estilos.Componentes.BotonAccion btnGenerarComanda;
    private Vista.Estilos.Componentes.BotonAccion btnNoGenerarComanda;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private Vista.Estilos.Componentes.Etiqueta lbInstruccion;
    private Vista.Estilos.Componentes.Etiqueta lbNit1;
    private Vista.Estilos.Componentes.Etiqueta lbObservaciones;
    private Vista.Estilos.Componentes.TablaEstilo tblProductos;
    private Vista.Estilos.Componentes.Etiqueta txtCongelada;
    private javax.swing.JTextField txtNit;
    private javax.swing.JTextArea txtObservaciones;
    // End of variables declaration//GEN-END:variables
}
