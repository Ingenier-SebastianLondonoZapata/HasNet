package Vista.Tesoreria;

import Controlador.Alertas.ControladorAlertas;
import clases.Instancias;
import clases.big;
import clases.metodosGenerales;
import java.math.BigDecimal;
import javax.swing.JTextField;

public class VistaMediosPagoGasto extends javax.swing.JDialog {

    private final BigDecimal total;
    private final String simbolo;
    private final metodosGenerales metodos = new metodosGenerales();
    private boolean aceptado;

    public VistaMediosPagoGasto(java.awt.Frame parent, boolean modal, BigDecimal total) {
        super(parent, modal);
        initComponents();
        setResizable(false);
        this.total = total == null ? BigDecimal.ZERO : total;
        this.simbolo = Instancias.getInstancias().getSimbolo();

        lbValorTotal.setText(big.setMoneda(this.total));
        for (JTextField campo : camposOtrosMedios()) {
            campo.setText(this.simbolo + " 0");
        }
        calcularEfectivo();
        getRootPane().setDefaultButton(btnAceptar);
        setLocationRelativeTo(null);
    }

    public boolean isAceptado() {
        return aceptado;
    }

    public BigDecimal getEfectivo() {
        return big.getMoneda(txtEfectivo.getText());
    }

    public BigDecimal getCheque() {
        return big.getMoneda(txtCheque.getText());
    }

    public BigDecimal getTarjetaDebito() {
        return big.getMoneda(txtTarjetaDebito.getText());
    }

    public BigDecimal getTarjetaCredito() {
        return big.getMoneda(txtTarjetaCredito.getText());
    }

    public BigDecimal getTransferencia() {
        return big.getMoneda(txtTransferencia.getText());
    }

    public String getMedioPrincipal() {
        String[] medios = {"EFECTIVO", "CHEQUE", "TARJETA_DEBITO", "TARJETA_CREDITO", "TRANSFERENCIA_DEBITO"};
        BigDecimal[] valores = {getEfectivo(), getCheque(), getTarjetaDebito(), getTarjetaCredito(), getTransferencia()};
        String medio = medios[0];
        BigDecimal mayor = BigDecimal.ZERO;
        for (int i = 0; i < valores.length; i++) {
            if (valores[i].compareTo(mayor) > 0) {
                mayor = valores[i];
                medio = medios[i];
            }
        }
        return medio;
    }

    private JTextField[] camposOtrosMedios() {
        return new JTextField[]{txtCheque, txtTarjetaDebito, txtTarjetaCredito, txtTransferencia};
    }

    private BigDecimal otrosMedios() {
        BigDecimal suma = BigDecimal.ZERO;
        for (JTextField campo : camposOtrosMedios()) {
            suma = suma.add(big.getMoneda(campo.getText()));
        }
        return suma;
    }

    private void calcularEfectivo() {
        txtEfectivo.setText(big.setMoneda(total.subtract(otrosMedios()).max(BigDecimal.ZERO)));
    }

    private void formatear(JTextField campo) {
        if (campo.getText().equals("") || campo.getText().equals(simbolo) || campo.getText().equals(simbolo + " ")) {
            campo.setText("0");
        }
        campo.setText(big.setMoneda(big.getMoneda(campo.getText())));
        calcularEfectivo();
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        pnlMediosPago = new Vista.Estilos.Componentes.PanelTarjeta();
        lbTotal = new Vista.Estilos.Componentes.Etiqueta();
        lbValorTotal = new Vista.Estilos.Componentes.Etiqueta();
        lbEfectivo = new Vista.Estilos.Componentes.Etiqueta();
        txtEfectivo = new Vista.Estilos.Componentes.CampoTexto();
        lbCheque = new Vista.Estilos.Componentes.Etiqueta();
        txtCheque = new Vista.Estilos.Componentes.CampoTexto();
        lbTarjetaDebito = new Vista.Estilos.Componentes.Etiqueta();
        txtTarjetaDebito = new Vista.Estilos.Componentes.CampoTexto();
        lbTarjetaCredito = new Vista.Estilos.Componentes.Etiqueta();
        txtTarjetaCredito = new Vista.Estilos.Componentes.CampoTexto();
        lbTransferencia = new Vista.Estilos.Componentes.Etiqueta();
        txtTransferencia = new Vista.Estilos.Componentes.CampoTexto();
        btnCancelar = new Vista.Estilos.Componentes.BotonAccion();
        btnAceptar = new Vista.Estilos.Componentes.BotonAccion();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Medios de pago del gasto");

        lbTotal.setText("TOTAL:");
        lbTotal.setFont(new java.awt.Font("Arial", 1, 20)); // NOI18N

        lbValorTotal.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        lbValorTotal.setText("$ 0");
        lbValorTotal.setFont(new java.awt.Font("Arial", 1, 20)); // NOI18N

        lbEfectivo.setText("Efectivo:");
        lbEfectivo.setFont(new java.awt.Font("Arial", 0, 16)); // NOI18N

        txtEfectivo.setEditable(false);
        txtEfectivo.setHorizontalAlignment(javax.swing.JTextField.RIGHT);
        txtEfectivo.setText("0");
        txtEfectivo.setFont(new java.awt.Font("Arial", 0, 18)); // NOI18N

        lbCheque.setText("Cheque:");
        lbCheque.setFont(new java.awt.Font("Arial", 0, 16)); // NOI18N

        txtCheque.setHorizontalAlignment(javax.swing.JTextField.RIGHT);
        txtCheque.setText("0");
        txtCheque.setFont(new java.awt.Font("Arial", 0, 18)); // NOI18N
        txtCheque.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtChequeKeyReleased(evt);
            }
            public void keyTyped(java.awt.event.KeyEvent evt) {
                txtChequeKeyTyped(evt);
            }
        });

        lbTarjetaDebito.setText("Tarjeta débito:");
        lbTarjetaDebito.setFont(new java.awt.Font("Arial", 0, 16)); // NOI18N

        txtTarjetaDebito.setHorizontalAlignment(javax.swing.JTextField.RIGHT);
        txtTarjetaDebito.setText("0");
        txtTarjetaDebito.setFont(new java.awt.Font("Arial", 0, 18)); // NOI18N
        txtTarjetaDebito.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtTarjetaDebitoKeyReleased(evt);
            }
            public void keyTyped(java.awt.event.KeyEvent evt) {
                txtTarjetaDebitoKeyTyped(evt);
            }
        });

        lbTarjetaCredito.setText("Tarjeta crédito:");
        lbTarjetaCredito.setFont(new java.awt.Font("Arial", 0, 16)); // NOI18N

        txtTarjetaCredito.setHorizontalAlignment(javax.swing.JTextField.RIGHT);
        txtTarjetaCredito.setText("0");
        txtTarjetaCredito.setFont(new java.awt.Font("Arial", 0, 18)); // NOI18N
        txtTarjetaCredito.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtTarjetaCreditoKeyReleased(evt);
            }
            public void keyTyped(java.awt.event.KeyEvent evt) {
                txtTarjetaCreditoKeyTyped(evt);
            }
        });

        lbTransferencia.setText("Transferencia:");
        lbTransferencia.setFont(new java.awt.Font("Arial", 0, 16)); // NOI18N

        txtTransferencia.setHorizontalAlignment(javax.swing.JTextField.RIGHT);
        txtTransferencia.setText("0");
        txtTransferencia.setFont(new java.awt.Font("Arial", 0, 18)); // NOI18N
        txtTransferencia.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtTransferenciaKeyReleased(evt);
            }
            public void keyTyped(java.awt.event.KeyEvent evt) {
                txtTransferenciaKeyTyped(evt);
            }
        });

        btnCancelar.setText("CANCELAR");
        btnCancelar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCancelarActionPerformed(evt);
            }
        });

        btnAceptar.setText("ACEPTAR");
        btnAceptar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnAceptarActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout pnlMediosPagoLayout = new javax.swing.GroupLayout(pnlMediosPago);
        pnlMediosPago.setLayout(pnlMediosPagoLayout);
        pnlMediosPagoLayout.setHorizontalGroup(
            pnlMediosPagoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlMediosPagoLayout.createSequentialGroup()
                .addGap(15, 15, 15)
                .addGroup(pnlMediosPagoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(pnlMediosPagoLayout.createSequentialGroup()
                        .addGroup(pnlMediosPagoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(lbTotal, javax.swing.GroupLayout.PREFERRED_SIZE, 130, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(lbEfectivo, javax.swing.GroupLayout.PREFERRED_SIZE, 130, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(lbCheque, javax.swing.GroupLayout.PREFERRED_SIZE, 130, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(lbTarjetaDebito, javax.swing.GroupLayout.PREFERRED_SIZE, 130, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(lbTarjetaCredito, javax.swing.GroupLayout.PREFERRED_SIZE, 130, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(lbTransferencia, javax.swing.GroupLayout.PREFERRED_SIZE, 130, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(10, 10, 10)
                        .addGroup(pnlMediosPagoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(lbValorTotal, javax.swing.GroupLayout.DEFAULT_SIZE, 190, Short.MAX_VALUE)
                            .addComponent(txtEfectivo, javax.swing.GroupLayout.DEFAULT_SIZE, 190, Short.MAX_VALUE)
                            .addComponent(txtCheque, javax.swing.GroupLayout.DEFAULT_SIZE, 190, Short.MAX_VALUE)
                            .addComponent(txtTarjetaDebito, javax.swing.GroupLayout.DEFAULT_SIZE, 190, Short.MAX_VALUE)
                            .addComponent(txtTarjetaCredito, javax.swing.GroupLayout.DEFAULT_SIZE, 190, Short.MAX_VALUE)
                            .addComponent(txtTransferencia, javax.swing.GroupLayout.DEFAULT_SIZE, 190, Short.MAX_VALUE)))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, pnlMediosPagoLayout.createSequentialGroup()
                        .addGap(0, 0, Short.MAX_VALUE)
                        .addComponent(btnCancelar, javax.swing.GroupLayout.PREFERRED_SIZE, 130, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnAceptar, javax.swing.GroupLayout.PREFERRED_SIZE, 130, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(15, 15, 15))
        );
        pnlMediosPagoLayout.setVerticalGroup(
            pnlMediosPagoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlMediosPagoLayout.createSequentialGroup()
                .addGap(15, 15, 15)
                .addGroup(pnlMediosPagoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                    .addComponent(lbTotal, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lbValorTotal, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(6, 6, 6)
                .addGroup(pnlMediosPagoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                    .addComponent(lbEfectivo, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtEfectivo, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(4, 4, 4)
                .addGroup(pnlMediosPagoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                    .addComponent(lbCheque, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtCheque, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(4, 4, 4)
                .addGroup(pnlMediosPagoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                    .addComponent(lbTarjetaDebito, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtTarjetaDebito, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(4, 4, 4)
                .addGroup(pnlMediosPagoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                    .addComponent(lbTarjetaCredito, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtTarjetaCredito, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(4, 4, 4)
                .addGroup(pnlMediosPagoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                    .addComponent(lbTransferencia, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtTransferencia, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(15, 15, 15)
                .addGroup(pnlMediosPagoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnCancelar, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnAceptar, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(15, 15, 15))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(pnlMediosPago, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(pnlMediosPago, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void txtChequeKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtChequeKeyReleased
        formatear(txtCheque);
    }//GEN-LAST:event_txtChequeKeyReleased

    private void txtChequeKeyTyped(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtChequeKeyTyped
        metodos.soloNum(evt);
    }//GEN-LAST:event_txtChequeKeyTyped

    private void txtTarjetaDebitoKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtTarjetaDebitoKeyReleased
        formatear(txtTarjetaDebito);
    }//GEN-LAST:event_txtTarjetaDebitoKeyReleased

    private void txtTarjetaDebitoKeyTyped(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtTarjetaDebitoKeyTyped
        metodos.soloNum(evt);
    }//GEN-LAST:event_txtTarjetaDebitoKeyTyped

    private void txtTarjetaCreditoKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtTarjetaCreditoKeyReleased
        formatear(txtTarjetaCredito);
    }//GEN-LAST:event_txtTarjetaCreditoKeyReleased

    private void txtTarjetaCreditoKeyTyped(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtTarjetaCreditoKeyTyped
        metodos.soloNum(evt);
    }//GEN-LAST:event_txtTarjetaCreditoKeyTyped

    private void txtTransferenciaKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtTransferenciaKeyReleased
        formatear(txtTransferencia);
    }//GEN-LAST:event_txtTransferenciaKeyReleased

    private void txtTransferenciaKeyTyped(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtTransferenciaKeyTyped
        metodos.soloNum(evt);
    }//GEN-LAST:event_txtTransferenciaKeyTyped

    private void btnCancelarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCancelarActionPerformed
        aceptado = false;
        dispose();
    }//GEN-LAST:event_btnCancelarActionPerformed

    private void btnAceptarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAceptarActionPerformed
        if (otrosMedios().compareTo(total) > 0) {
            ControladorAlertas.alertFail("La suma de los medios de pago supera el total de la compra");
            return;
        }
        aceptado = true;
        dispose();
    }//GEN-LAST:event_btnAceptarActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private Vista.Estilos.Componentes.BotonAccion btnAceptar;
    private Vista.Estilos.Componentes.BotonAccion btnCancelar;
    private Vista.Estilos.Componentes.Etiqueta lbCheque;
    private Vista.Estilos.Componentes.Etiqueta lbEfectivo;
    private Vista.Estilos.Componentes.Etiqueta lbTarjetaCredito;
    private Vista.Estilos.Componentes.Etiqueta lbTarjetaDebito;
    private Vista.Estilos.Componentes.Etiqueta lbTotal;
    private Vista.Estilos.Componentes.Etiqueta lbTransferencia;
    private Vista.Estilos.Componentes.Etiqueta lbValorTotal;
    private Vista.Estilos.Componentes.PanelTarjeta pnlMediosPago;
    private Vista.Estilos.Componentes.CampoTexto txtCheque;
    private Vista.Estilos.Componentes.CampoTexto txtEfectivo;
    private Vista.Estilos.Componentes.CampoTexto txtTarjetaCredito;
    private Vista.Estilos.Componentes.CampoTexto txtTarjetaDebito;
    private Vista.Estilos.Componentes.CampoTexto txtTransferencia;
    // End of variables declaration//GEN-END:variables
}
