package formularios.productos;

import Vista.Buscadores.BuscadoresCatalogo;
import Vista.Buscadores.VistaBuscadorCatalogo;

import Controlador.Alertas.ControladorAlertas;

import clases.Instancias;
import clases.productos.ndProceso;
import Utilidades.BaseDatos.SQL;
import clases.metodosGenerales;
import java.awt.Dimension;
import java.awt.event.KeyEvent;
import javax.swing.JComponent;
import javax.swing.JTextField;

public class infProcesos extends javax.swing.JInternalFrame {

    metodosGenerales metodos = new metodosGenerales();
    private Instancias instancias;
    private JComponent Barra = ((javax.swing.plaf.basic.BasicInternalFrameUI) getUI()).getNorthPane();
    private Dimension dimBarra = null;

    public infProcesos() {

        initComponents();

        lbInfoObligatorios.setText(metodosGenerales.convertToMultiline("Los campos marcados (*) son obligatorios."));

        Barra = ((javax.swing.plaf.basic.BasicInternalFrameUI) getUI()).getNorthPane();
        dimBarra = Barra.getPreferredSize();
        Barra.setSize(0, 0);
        Barra.setPreferredSize(new Dimension(0, 0));
        setBorder(null);
        repaint();

        instancias = Instancias.getInstancias();

    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        scrFormulario = new javax.swing.JScrollPane();
        pnlFormulario = new javax.swing.JPanel();
        lbNit10 = new Vista.Estilos.Componentes.Etiqueta();
        jPanel1 = new Vista.Estilos.Componentes.PanelTarjeta();
        lbTelefono = new Vista.Estilos.Componentes.Etiqueta();
        lbCelular = new Vista.Estilos.Componentes.Etiqueta();
        lbRazon = new Vista.Estilos.Componentes.Etiqueta();
        lbNit = new Vista.Estilos.Componentes.Etiqueta();
        txtNombre = new Vista.Estilos.Componentes.CampoTexto();
        txtCodigo = new Vista.Estilos.Componentes.CampoTexto();
        jScrollPane1 = new javax.swing.JScrollPane();
        txtObservaciones = new javax.swing.JTextArea();
        cmbUnidad = new Vista.Estilos.Componentes.CampoLista();
        lbInfoObligatorios = new Vista.Estilos.Componentes.Etiqueta();
        jPanel2 = new javax.swing.JPanel();
        btnGuardar = new Vista.Estilos.Componentes.BotonAccion();
        btnNuevo = new Vista.Estilos.Componentes.BotonAccion();
        btnBuscar = new Vista.Estilos.Componentes.BotonAccion();
        btnActualizar = new Vista.Estilos.Componentes.BotonAccion();
        btnBusProd = new Vista.Estilos.Componentes.BotonAccion();

        setTitle("Factura");

        pnlFormulario.setBackground(new java.awt.Color(251, 252, 253));

        lbNit10.setFont(new java.awt.Font("Bell MT", 1, 36)); // NOI18N
        lbNit10.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lbNit10.setText("PROCESOS");


        lbTelefono.setFont(new java.awt.Font("Bell MT", 1, 16)); // NOI18N
        lbTelefono.setText("Unidad de medida:   *");

        lbCelular.setFont(new java.awt.Font("Bell MT", 1, 16)); // NOI18N
        lbCelular.setText("Observaciones:");

        lbRazon.setFont(new java.awt.Font("Bell MT", 1, 16)); // NOI18N
        lbRazon.setText("Nombre:                    *");

        lbNit.setFont(new java.awt.Font("Bell MT", 1, 16)); // NOI18N
        lbNit.setText("Codigo:                      *");

        txtNombre.setName("Nombre"); // NOI18N
        txtNombre.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtNombreKeyReleased(evt);
            }
        });

        txtCodigo.setName("Codigo"); // NOI18N
        txtCodigo.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtCodigoKeyReleased(evt);
            }
            public void keyTyped(java.awt.event.KeyEvent evt) {
                txtCodigoKeyTyped(evt);
            }
        });

        txtObservaciones.setColumns(20);
        txtObservaciones.setRows(5);
        jScrollPane1.setViewportView(txtObservaciones);

        cmbUnidad.setEditable(true);
        cmbUnidad.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "km", "hm", "dam", "m", "dm", "cm", "mm", "kg", "hg", "dag", "g", "dg", "cg", "mg", "km (kilómetro)", "hm (hectómetro)", "dam (decámetro)", "m (metro)", "dm (decímetro)", "cm (centímetro)", "mm (milímetro)", "kg (kilogramo)", "hg (hectogramo)", "dag (decagramo)", "g (gramo)", "dg (decigramo)", "cg (centigramo)", "mg (miligramo)" }));
        cmbUnidad.setSelectedIndex(-1);
        cmbUnidad.setName("Unidad de medida"); // NOI18N

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(lbCelular, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(lbTelefono, javax.swing.GroupLayout.DEFAULT_SIZE, 154, Short.MAX_VALUE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 430, Short.MAX_VALUE)
                            .addComponent(cmbUnidad, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(lbRazon, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(lbNit, javax.swing.GroupLayout.DEFAULT_SIZE, 154, Short.MAX_VALUE))
                        .addGap(4, 4, 4)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(txtNombre)
                            .addComponent(txtCodigo))))
                .addContainerGap())
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lbNit)
                    .addComponent(txtCodigo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lbRazon)
                    .addComponent(txtNombre, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lbTelefono)
                    .addComponent(cmbUnidad, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lbCelular)
                    .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        lbInfoObligatorios.setText("Los campos marcados (*) son obligatorios. Ademas de por lo menos un medio de ");
        lbInfoObligatorios.setHorizontalTextPosition(javax.swing.SwingConstants.CENTER);

        jPanel2.setBackground(new java.awt.Color(251, 252, 253));

        btnGuardar.setText("GUARDAR       ");
        btnGuardar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnGuardarActionPerformed(evt);
            }
        });

        btnNuevo.setText("NUEVO         ");
        btnNuevo.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnNuevoActionPerformed(evt);
            }
        });

        btnBuscar.setText("BUSCAR        ");
        btnBuscar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnBuscarActionPerformed(evt);
            }
        });

        btnActualizar.setText("MODIFICAR  ");
        btnActualizar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnActualizarActionPerformed(evt);
            }
        });

        btnBusProd.setText("LISTADO        ");
        btnBusProd.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnBusProdActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(btnNuevo, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(btnBuscar, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(btnActualizar, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                    .addComponent(btnGuardar, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(btnBusProd, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addComponent(btnNuevo)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnBuscar)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(btnActualizar)
                            .addComponent(btnBusProd)))
                    .addComponent(btnGuardar))
                .addContainerGap(58, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout pnlFormularioLayout = new javax.swing.GroupLayout(pnlFormulario);
        pnlFormulario.setLayout(pnlFormularioLayout);
        pnlFormularioLayout.setHorizontalGroup(
            pnlFormularioLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
            .addGroup(javax.swing.GroupLayout.Alignment.LEADING, pnlFormularioLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(pnlFormularioLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(jPanel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(lbInfoObligatorios, javax.swing.GroupLayout.PREFERRED_SIZE, 318, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(49, 49, 49))
            .addComponent(lbNit10, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        pnlFormularioLayout.setVerticalGroup(
            pnlFormularioLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlFormularioLayout.createSequentialGroup()
                .addComponent(lbNit10, javax.swing.GroupLayout.PREFERRED_SIZE, 63, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(9, 9, 9)
                .addGroup(pnlFormularioLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(pnlFormularioLayout.createSequentialGroup()
                        .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(lbInfoObligatorios, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap(220, Short.MAX_VALUE))
        );

        scrFormulario.setViewportView(pnlFormulario);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(scrFormulario)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(scrFormulario)
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void txtCodigoKeyTyped(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtCodigoKeyTyped

    }//GEN-LAST:event_txtCodigoKeyTyped

    private void txtCodigoKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtCodigoKeyReleased

        if (evt.getKeyCode() == KeyEvent.VK_ENTER) {
            ndProceso nodo = instancias.getSql().getDatosProceso(txtCodigo.getText().replace("'", "//"));

            if (nodo.getCodigo() == null) {
                txtNombre.requestFocus();

            } else {
                cargarCliente(txtCodigo.getText());
            }
        }

    }//GEN-LAST:event_txtCodigoKeyReleased

    private void txtNombreKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtNombreKeyReleased
        if (evt.getKeyCode() == KeyEvent.VK_ENTER) {
            cmbUnidad.requestFocus();
        }
    }//GEN-LAST:event_txtNombreKeyReleased

    private void btnGuardarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnGuardarActionPerformed
        Object[] campos = {txtCodigo, txtNombre};
        String faltantes = metodos.camposVacios(campos);
        faltantes += metodos.comboVacio(cmbUnidad);

        if (!faltantes.equals("")) {
            ControladorAlertas.alert("No puede continuar, faltan los siguientes campos: " + faltantes);
            return;
        }
        if (ControladorAlertas.option("¿Desea continuar?")) {

            //try {
            ndProceso nodo = instancias.getSql().getDatosProceso(txtCodigo.getText().replace("'", "//"));

            if (nodo.getCodigo() != null) {
                ControladorAlertas.alertFail("El proceso ya existe");
                txtCodigo.requestFocus();
                return;
            }

            Object[] vector = {txtCodigo.getText().replace("'", "//"), txtNombre.getText(), cmbUnidad.getSelectedItem(), txtObservaciones.getText()};

            nodo = metodos.llenarProceso(vector);

            if (!instancias.getSql().agregarProceso(nodo)) {
                ControladorAlertas.alertFail("Hubo un problema al guardar el proceso");
                return;
            }

            ControladorAlertas.alertSuccess("Proceso registrado con éxito");

            btnNuevoActionPerformed(evt);

            /*} catch (Exception e) {
             ControladorAlertas.alertFail("Hubo un problema al guardar el producto");
             }*/
        }
    }//GEN-LAST:event_btnGuardarActionPerformed

    private void btnNuevoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnNuevoActionPerformed
        txtCodigo.setEditable(true);

        for (int x = 0; x < jPanel1.getComponentCount(); x++) {
            if (jPanel1.getComponent(x) instanceof JTextField) {
                JTextField textField = (JTextField) jPanel1.getComponent(x);
                textField.setText("");
            }
        }

        txtObservaciones.setText("");
        cmbUnidad.setSelectedIndex(0);

        txtCodigo.requestFocus();
        btnActualizar.setEnabled(false);
        btnGuardar.setEnabled(true);

    }//GEN-LAST:event_btnNuevoActionPerformed

    private void btnBuscarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBuscarActionPerformed
        cargarCliente(txtCodigo.getText());
    }//GEN-LAST:event_btnBuscarActionPerformed

    private void btnActualizarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnActualizarActionPerformed
        Object[] campos = {txtCodigo, txtNombre};
        String faltantes = metodos.camposVacios(campos);
        faltantes += metodos.comboVacio(cmbUnidad);

        if (!faltantes.equals("")) {
            ControladorAlertas.alert("No puede continuar, faltan los siguientes campos: " + faltantes);
            return;
        }

        if (ControladorAlertas.option("¿Desea continuar?")) {

            try {

                Object[] vector = {txtCodigo.getText().replace("'", "//"), txtNombre.getText(), cmbUnidad.getSelectedItem(), txtObservaciones.getText()};

                ndProceso nodo = metodos.llenarProceso(vector);

                if (!instancias.getSql().modificarProceso(nodo)) {
                    ControladorAlertas.alertFail("Hubo un problema al modificar el proceso");
                }

                ControladorAlertas.alertSuccess("Proceso modificado con éxito");

                btnNuevoActionPerformed(evt);

            } catch (Exception e) {
                ControladorAlertas.alertFail("Hubo un problema al modificar el proceso");
            }
        }
    }//GEN-LAST:event_btnActualizarActionPerformed

    private void btnBusProdActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBusProdActionPerformed
        ventanaProductos("");
    }//GEN-LAST:event_btnBusProdActionPerformed

    public void cargarCliente(String cod) {

        if (cod.equals("")) {
            ControladorAlertas.alert("Debe ingresar el codigo");
        } else {

            ndProceso nodo = instancias.getSql().getDatosProceso(cod.replace("'", "//"));

            if (nodo.getCodigo() != null) {
                txtCodigo.setEditable(false);
                txtNombre.setText(nodo.getNombre());
                cmbUnidad.setSelectedItem(nodo.getUnd());
                txtObservaciones.setText(nodo.getObservaciones());
                txtNombre.requestFocus();
                btnActualizar.setEnabled(true);
                btnGuardar.setEnabled(false);

                return;
            }

            ControladorAlertas.alertFail("El producto no existe");
        }
    }

    public void ventanaProductos(String codigo) {
        VistaBuscadorCatalogo buscar = BuscadoresCatalogo.procesos(null, rootPaneCheckingEnabled);
        buscar.setLocationRelativeTo(null);
        instancias.setCampoActual(txtCodigo);
        txtCodigo.requestFocus();
        buscar.noEncontrado(codigo.replace("'", "//"));
        buscar.show();
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private Vista.Estilos.Componentes.BotonAccion btnActualizar;
    private Vista.Estilos.Componentes.BotonAccion btnBusProd;
    private Vista.Estilos.Componentes.BotonAccion btnBuscar;
    private Vista.Estilos.Componentes.BotonAccion btnGuardar;
    private Vista.Estilos.Componentes.BotonAccion btnNuevo;
    private Vista.Estilos.Componentes.CampoLista cmbUnidad;
    private Vista.Estilos.Componentes.PanelTarjeta jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JScrollPane jScrollPane1;
    private Vista.Estilos.Componentes.Etiqueta lbCelular;
    private Vista.Estilos.Componentes.Etiqueta lbInfoObligatorios;
    private Vista.Estilos.Componentes.Etiqueta lbNit;
    private Vista.Estilos.Componentes.Etiqueta lbNit10;
    private Vista.Estilos.Componentes.Etiqueta lbRazon;
    private Vista.Estilos.Componentes.Etiqueta lbTelefono;
    private javax.swing.JPanel pnlFormulario;
    private javax.swing.JScrollPane scrFormulario;
    private Vista.Estilos.Componentes.CampoTexto txtCodigo;
    private Vista.Estilos.Componentes.CampoTexto txtNombre;
    private javax.swing.JTextArea txtObservaciones;
    // End of variables declaration//GEN-END:variables
}
