package Procesos.Facturacion.Vista;

import Controlador.Alertas.ControladorAlertas;
import Modelo.Maestra.ModeloResolucion;
import Utilidades.Constantes;
import Utilidades.Contactos.SeleccionEmpleado;
import java.util.List;

public class VistaSeleccionComprobante extends javax.swing.JDialog {

    private final List<ModeloResolucion> resoluciones;
    private boolean aceptado;

    public VistaSeleccionComprobante(java.awt.Frame parent, List<ModeloResolucion> resoluciones, String[] vendedores,
            String vendedorInicial, boolean permitirUnificar) {
        super(parent, true);
        this.resoluciones = resoluciones;
        initComponents();
        chkUnificar.setVisible(permitirUnificar);

        for (int i = 0; i < resoluciones.size(); i++) {
            String descripcion = resoluciones.get(i).getDescripcionResolucion();
            cmbComprobante.addItem(descripcion != null ? descripcion : "Comprobante " + (i + 1));
        }

        boolean tieneMarcador = vendedores.length > 0 && SeleccionEmpleado.esMarcador(vendedores[0]);
        if (!tieneMarcador) {
            cmbVendedor.addItem(SeleccionEmpleado.SELECCIONE_VENDEDOR);
        }
        for (String vendedor : vendedores) {
            cmbVendedor.addItem(vendedor);
        }
        cmbVendedor.setSelectedIndex(0);
        if (vendedorInicial != null && !vendedorInicial.trim().isEmpty()) {
            for (int i = 0; i < cmbVendedor.getItemCount(); i++) {
                if (vendedorInicial.trim().equalsIgnoreCase(String.valueOf(cmbVendedor.getItemAt(i)).trim())) {
                    cmbVendedor.setSelectedIndex(i);
                    break;
                }
            }
        }

        actualizarObligatoriedadVendedor();
        getRootPane().setDefaultButton(btnAceptar);
        pack();
        setLocationRelativeTo(parent);
    }

    public boolean isAceptado() {
        return aceptado;
    }

    public int getIndiceComprobante() {
        return cmbComprobante.getSelectedIndex();
    }

    public boolean isUnificar() {
        return chkUnificar.isVisible() && chkUnificar.isSelected();
    }

    public String getVendedor() {
        return SeleccionEmpleado.nombre(cmbVendedor.getSelectedItem());
    }

    private boolean esElectronicaSeleccionada() {
        int indice = cmbComprobante.getSelectedIndex();
        return indice >= 0 && indice < resoluciones.size()
                && Constantes.esFacturacionElectronica(resoluciones.get(indice).getTipoResolucion());
    }

    private void actualizarObligatoriedadVendedor() {
        boolean obligatorio = esElectronicaSeleccionada();
        lbVendedor.setText(obligatorio ? "Vendedor: *" : "Vendedor:");
        lbVendedor.setFont(lbVendedor.getFont().deriveFont(obligatorio ? java.awt.Font.BOLD : java.awt.Font.PLAIN));
        lbAviso.setText(obligatorio ? "La factura electrónica exige seleccionar el vendedor." : " ");
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        pnlContenido = new Vista.Estilos.Componentes.PanelTarjeta();
        lbComprobante = new Vista.Estilos.Componentes.Etiqueta();
        cmbComprobante = new Vista.Estilos.Componentes.CampoLista();
        lbVendedor = new Vista.Estilos.Componentes.Etiqueta();
        cmbVendedor = new Vista.Estilos.Componentes.CampoLista();
        lbAviso = new Vista.Estilos.Componentes.Etiqueta();
        chkUnificar = new javax.swing.JCheckBox();
        btnCancelar = new Vista.Estilos.Componentes.BotonAccion();
        btnAceptar = new Vista.Estilos.Componentes.BotonAccion();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Facturar documentos");
        setResizable(false);

        pnlContenido.setTitulo("Datos de la factura");

        lbComprobante.setFont(new java.awt.Font("Arial", 1, 14)); // NOI18N
        lbComprobante.setText("Comprobante: *");

        cmbComprobante.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        cmbComprobante.addItemListener(new java.awt.event.ItemListener() {
            public void itemStateChanged(java.awt.event.ItemEvent evt) {
                cmbComprobanteItemStateChanged(evt);
            }
        });

        lbVendedor.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        lbVendedor.setText("Vendedor:");

        cmbVendedor.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N

        lbAviso.setFont(new java.awt.Font("Arial", 2, 12)); // NOI18N
        lbAviso.setForeground(new java.awt.Color(95, 107, 119));
        lbAviso.setText("La factura electrónica exige seleccionar el vendedor.");

        chkUnificar.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        chkUnificar.setText("Unificar factura para documentos del mismo cliente");
        chkUnificar.setOpaque(false);

        btnCancelar.setText("CANCELAR");
        btnCancelar.setVariante("SECUNDARIO");
        btnCancelar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCancelarActionPerformed(evt);
            }
        });

        btnAceptar.setText("ACEPTAR");
        btnAceptar.setVariante("PRIMARIO");
        btnAceptar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnAceptarActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout pnlContenidoLayout = new javax.swing.GroupLayout(pnlContenido);
        pnlContenido.setLayout(pnlContenidoLayout);
        pnlContenidoLayout.setHorizontalGroup(
            pnlContenidoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlContenidoLayout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addGroup(pnlContenidoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(pnlContenidoLayout.createSequentialGroup()
                        .addGroup(pnlContenidoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(lbComprobante, javax.swing.GroupLayout.PREFERRED_SIZE, 110, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(lbVendedor, javax.swing.GroupLayout.PREFERRED_SIZE, 110, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(8, 8, 8)
                        .addGroup(pnlContenidoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(cmbComprobante, javax.swing.GroupLayout.DEFAULT_SIZE, 320, Short.MAX_VALUE)
                            .addComponent(cmbVendedor, javax.swing.GroupLayout.DEFAULT_SIZE, 320, Short.MAX_VALUE)
                            .addComponent(lbAviso, javax.swing.GroupLayout.DEFAULT_SIZE, 320, Short.MAX_VALUE)))
                    .addGroup(pnlContenidoLayout.createSequentialGroup()
                        .addGap(114, 114, 114)
                        .addComponent(chkUnificar, javax.swing.GroupLayout.DEFAULT_SIZE, 324, Short.MAX_VALUE))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, pnlContenidoLayout.createSequentialGroup()
                        .addGap(0, 0, Short.MAX_VALUE)
                        .addComponent(btnCancelar, javax.swing.GroupLayout.PREFERRED_SIZE, 130, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(8, 8, 8)
                        .addComponent(btnAceptar, javax.swing.GroupLayout.PREFERRED_SIZE, 130, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(16, 16, 16))
        );
        pnlContenidoLayout.setVerticalGroup(
            pnlContenidoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlContenidoLayout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addGroup(pnlContenidoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lbComprobante, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(cmbComprobante, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(3, 3, 3)
                .addGroup(pnlContenidoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lbVendedor, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(cmbVendedor, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(4, 4, 4)
                .addComponent(lbAviso, javax.swing.GroupLayout.PREFERRED_SIZE, 20, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(4, 4, 4)
                .addComponent(chkUnificar, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(12, 12, 12)
                .addGroup(pnlContenidoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(btnCancelar, javax.swing.GroupLayout.PREFERRED_SIZE, 38, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnAceptar, javax.swing.GroupLayout.PREFERRED_SIZE, 38, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(16, 16, 16))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(pnlContenido, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(pnlContenido, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void cmbComprobanteItemStateChanged(java.awt.event.ItemEvent evt) {//GEN-FIRST:event_cmbComprobanteItemStateChanged
        if (evt.getStateChange() == java.awt.event.ItemEvent.SELECTED) {
            actualizarObligatoriedadVendedor();
        }
    }//GEN-LAST:event_cmbComprobanteItemStateChanged

    private void btnCancelarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCancelarActionPerformed
        aceptado = false;
        dispose();
    }//GEN-LAST:event_btnCancelarActionPerformed

    private void btnAceptarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAceptarActionPerformed
        if (cmbComprobante.getSelectedIndex() < 0) {
            ControladorAlertas.alert("Seleccione el comprobante");
            cmbComprobante.requestFocus();
            return;
        }
        if (esElectronicaSeleccionada() && getVendedor().isEmpty()) {
            ControladorAlertas.alert("Seleccione el vendedor: la factura electrónica lo exige");
            cmbVendedor.requestFocus();
            return;
        }
        aceptado = true;
        dispose();
    }//GEN-LAST:event_btnAceptarActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private Vista.Estilos.Componentes.BotonAccion btnAceptar;
    private Vista.Estilos.Componentes.BotonAccion btnCancelar;
    private javax.swing.JCheckBox chkUnificar;
    private Vista.Estilos.Componentes.CampoLista cmbComprobante;
    private Vista.Estilos.Componentes.CampoLista cmbVendedor;
    private Vista.Estilos.Componentes.Etiqueta lbAviso;
    private Vista.Estilos.Componentes.Etiqueta lbComprobante;
    private Vista.Estilos.Componentes.Etiqueta lbVendedor;
    private Vista.Estilos.Componentes.PanelTarjeta pnlContenido;
    // End of variables declaration//GEN-END:variables
}
