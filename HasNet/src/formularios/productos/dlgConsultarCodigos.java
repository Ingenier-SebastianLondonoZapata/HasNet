package formularios.productos;

import Utilidades.Contactos.Bodegas;

import Dao.Productos.DaoProducto;

import Vista.Productos.VistaBuscadorProductos;
import clases.Instancias;
import clases.big;
import Modelo.Productos.ModeloProducto;
import java.awt.Color;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.awt.image.BufferedImage;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.swing.ImageIcon;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.KeyStroke;
import jbarcodebean.JBarcodeBean;
import net.sourceforge.jbarcodebean.model.Code128;

public class dlgConsultarCodigos extends javax.swing.JDialog {
    private final DaoProducto daoProducto = new DaoProducto();

    String simbolo = "";
    private Instancias instancias;
    private dlgConsultarCodigos consultar;
    private tiempo t;
    private int cant;
    private JBarcodeBean barcode;

    public dlgConsultarCodigos(java.awt.Frame parent, boolean modal) {
        super(parent, modal);

        initComponents();

        Vista.Estilos.TotalEnLetras.aplicar(lblTotal);
        instancias = Instancias.getInstancias();
        consultar = this;
        cant = 10;

        simbolo = instancias.getSimbolo();

        t = new tiempo(consultar);
        txtCodigo.requestFocus();

        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                t.stop();
                consultar.dispose();
            }
        });
        this.limpiar();
        lblTiempo.setText(cant + "");
        this.setLocationRelativeTo(null);
        barcode = new JBarcodeBean();

        this.getRootPane().registerKeyboardAction(accion("cerrar", this), KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), JComponent.WHEN_ANCESTOR_OF_FOCUSED_COMPONENT);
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

    public void limpiar() {
        lblNombre.setText("ESCANEE UN PRODUCTO");
        lblValor.setText(this.simbolo + " 0");
        lblTotal.setText(this.simbolo + " 0");
        lblArticulos.setText("0");
        jLabel1.setIcon(null);
    }

    public void menosSegundos(int seg) {
        lblTiempo.setText((cant - seg) + "");
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel();
        btnBuscTerceros = new Vista.Estilos.Componentes.BotonAccion();
        txtCodigo = new Vista.Estilos.Componentes.CampoTexto();
        lblLimpiaEn = new Vista.Estilos.Componentes.Etiqueta();
        lblTiempo = new Vista.Estilos.Componentes.Etiqueta();
        lblNombre = new Vista.Estilos.Componentes.Etiqueta();
        jLabel1 = new Vista.Estilos.Componentes.Etiqueta();
        jPanel4 = new Vista.Estilos.Componentes.PanelTarjeta();
        jLabel10 = new Vista.Estilos.Componentes.Etiqueta();
        lblValor = new Vista.Estilos.Componentes.Etiqueta();
        jPanel3 = new Vista.Estilos.Componentes.PanelTarjeta();
        jLabel9 = new Vista.Estilos.Componentes.Etiqueta();
        lblArticulos = new Vista.Estilos.Componentes.CampoTexto();
        jPanel5 = new Vista.Estilos.Componentes.PanelTarjeta();
        jLabel8 = new Vista.Estilos.Componentes.Etiqueta();
        lblTotal = new Vista.Estilos.Componentes.Etiqueta();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Verificador de precios");
        setResizable(false);

        jPanel1.setBackground(new java.awt.Color(251, 252, 253));

        btnBuscTerceros.setIcon(new javax.swing.ImageIcon(getClass().getResource("/imagenes/comun/buscar1.png"))); // NOI18N
        btnBuscTerceros.setToolTipText("Buscar producto");
        btnBuscTerceros.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnBuscTercerosActionPerformed(evt);
            }
        });

        txtCodigo.setFont(new java.awt.Font("Arial", 0, 16)); // NOI18N
        txtCodigo.setToolTipText("Escanee o digite el código del producto y presione Enter");
        txtCodigo.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtCodigoKeyReleased(evt);
            }
        });

        lblLimpiaEn.setFont(new java.awt.Font("Arial", 0, 12)); // NOI18N
        lblLimpiaEn.setForeground(new java.awt.Color(120, 130, 140));
        lblLimpiaEn.setText("Se limpia en");

        lblTiempo.setFont(new java.awt.Font("Arial", 1, 14)); // NOI18N
        lblTiempo.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblTiempo.setText("10");

        lblNombre.setFont(new java.awt.Font("Arial", 1, 22)); // NOI18N
        lblNombre.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblNombre.setText("NOMBRE");

        jLabel1.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);

        jLabel10.setFont(new java.awt.Font("Arial", 0, 12)); // NOI18N
        jLabel10.setForeground(new java.awt.Color(120, 130, 140));
        jLabel10.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel10.setText("VALOR UNITARIO");

        lblValor.setFont(new java.awt.Font("Arial", 1, 26)); // NOI18N
        lblValor.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);

        javax.swing.GroupLayout jPanel4Layout = new javax.swing.GroupLayout(jPanel4);
        jPanel4.setLayout(jPanel4Layout);
        jPanel4Layout.setHorizontalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addGap(8, 8, 8)
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel10, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(lblValor, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(8, 8, 8))
        );
        jPanel4Layout.setVerticalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addGap(8, 8, 8)
                .addComponent(jLabel10)
                .addGap(4, 4, 4)
                .addComponent(lblValor, javax.swing.GroupLayout.DEFAULT_SIZE, 40, Short.MAX_VALUE)
                .addGap(8, 8, 8))
        );

        jLabel9.setFont(new java.awt.Font("Arial", 0, 12)); // NOI18N
        jLabel9.setForeground(new java.awt.Color(120, 130, 140));
        jLabel9.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel9.setText("CANTIDAD");

        lblArticulos.setFont(new java.awt.Font("Arial", 1, 24)); // NOI18N
        lblArticulos.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        lblArticulos.setText("0");
        lblArticulos.setToolTipText("Cambie la cantidad y presione Enter para recalcular el total");
        lblArticulos.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                lblArticulosKeyReleased(evt);
            }
        });

        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addGap(8, 8, 8)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel9, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(lblArticulos, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(8, 8, 8))
        );
        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addGap(8, 8, 8)
                .addComponent(jLabel9)
                .addGap(4, 4, 4)
                .addComponent(lblArticulos, javax.swing.GroupLayout.DEFAULT_SIZE, 40, Short.MAX_VALUE)
                .addGap(8, 8, 8))
        );

        jLabel8.setFont(new java.awt.Font("Arial", 0, 12)); // NOI18N
        jLabel8.setForeground(new java.awt.Color(120, 130, 140));
        jLabel8.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel8.setText("TOTAL");

        lblTotal.setFont(new java.awt.Font("Arial", 1, 26)); // NOI18N
        lblTotal.setForeground(new java.awt.Color(39, 174, 96));
        lblTotal.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);

        javax.swing.GroupLayout jPanel5Layout = new javax.swing.GroupLayout(jPanel5);
        jPanel5.setLayout(jPanel5Layout);
        jPanel5Layout.setHorizontalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel5Layout.createSequentialGroup()
                .addGap(8, 8, 8)
                .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel8, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(lblTotal, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(8, 8, 8))
        );
        jPanel5Layout.setVerticalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel5Layout.createSequentialGroup()
                .addGap(8, 8, 8)
                .addComponent(jLabel8)
                .addGap(4, 4, 4)
                .addComponent(lblTotal, javax.swing.GroupLayout.DEFAULT_SIZE, 40, Short.MAX_VALUE)
                .addGap(8, 8, 8))
        );

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(20, 20, 20)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addComponent(btnBuscTerceros, javax.swing.GroupLayout.PREFERRED_SIZE, 44, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(4, 4, 4)
                        .addComponent(txtCodigo, javax.swing.GroupLayout.DEFAULT_SIZE, 380, Short.MAX_VALUE)
                        .addGap(12, 12, 12)
                        .addComponent(lblLimpiaEn)
                        .addGap(4, 4, 4)
                        .addComponent(lblTiempo, javax.swing.GroupLayout.PREFERRED_SIZE, 24, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(lblNombre, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jLabel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addComponent(jPanel4, javax.swing.GroupLayout.DEFAULT_SIZE, 200, Short.MAX_VALUE)
                        .addGap(10, 10, 10)
                        .addComponent(jPanel3, javax.swing.GroupLayout.PREFERRED_SIZE, 120, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(10, 10, 10)
                        .addComponent(jPanel5, javax.swing.GroupLayout.DEFAULT_SIZE, 200, Short.MAX_VALUE)))
                .addGap(20, 20, 20))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                    .addComponent(btnBuscTerceros, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtCodigo, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblLimpiaEn)
                    .addComponent(lblTiempo))
                .addGap(14, 14, 14)
                .addComponent(lblNombre, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(4, 4, 4)
                .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 70, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(12, 12, 12)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(jPanel4, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jPanel3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jPanel5, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(20, 20, 20))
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

    private void txtCodigoKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtCodigoKeyReleased
        if (evt.getKeyCode() == KeyEvent.VK_ENTER) {
            String codigo = txtCodigo.getText();

            ModeloProducto nodo = null;

            String codigoProd = "";
            if (codigo.equals("")) {
                codigoProd = "";
            } else {
                nodo = daoProducto.obtenerDatosProducto(codigo, Bodegas.predeterminada());
                if (nodo.getIdSistema() != null) {
                    codigoProd = nodo.getIdSistema();
                }
            }

            if (!codigoProd.equals("")) {
                ponerImagen(nodo.getCodigo());
                lblNombre.setText(nodo.getDescripcion());
                lblValor.setText(big.setMoneda(big.getBigDecimal(nodo.getL1())));
                lblArticulos.setText((Integer.parseInt(lblArticulos.getText()) + 1) + "");
                lblTotal.setText(big.setMoneda(big.getBigDecimal(nodo.getL1()).multiply(big.getBigDecimal(lblArticulos.getText()))));
                txtCodigo.setText("");
            } else {
                ventanaProductos(codigo);
            }
        }
        t.segundos = 0;
        this.menosSegundos(0);
    }//GEN-LAST:event_txtCodigoKeyReleased

    private void lblArticulosKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_lblArticulosKeyReleased
        if (evt.getKeyCode() == KeyEvent.VK_ENTER) {
            lblTotal.setText(big.setMoneda(big.getMoneda(lblValor.getText()).multiply(big.getBigDecimal(lblArticulos.getText()))));
        }
    }//GEN-LAST:event_lblArticulosKeyReleased

    private void btnBuscTercerosActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBuscTercerosActionPerformed
        ventanaProductos("");
    }//GEN-LAST:event_btnBuscTercerosActionPerformed

    public void ventanaProductos(String codigo) {
        VistaBuscadorProductos buscar = new VistaBuscadorProductos(null, true, false, "");
        buscar.setLocationRelativeTo(null);
        instancias.setBusProductos(buscar);
        instancias.setCampoActual(txtCodigo);
        txtCodigo.requestFocus();
        buscar.noEncontrado(codigo.replace("'", "//"));
        buscar.show();
    }

    private void ponerImagen(String codigo) {
        jLabel1.setIcon(null);
        if (codigo == null || codigo.trim().isEmpty() || jLabel1.getWidth() <= 0 || jLabel1.getHeight() <= 0) {
            return;
        }

        try {
            barcode.setCodeType(new Code128());
            barcode.setCode(codigo.trim());
            barcode.setCheckDigit(false);
            barcode.setBackground(Color.WHITE);
            BufferedImage imagen = barcode.draw(new BufferedImage(jLabel1.getWidth(), jLabel1.getHeight(), BufferedImage.TYPE_INT_RGB));
            jLabel1.setIcon(new ImageIcon(imagen));
        } catch (RuntimeException ex) {
            Logger.getLogger(dlgConsultarCodigos.class.getName()).log(Level.WARNING, null, ex);
        }
    }

    class tiempo extends Thread {

        private dlgConsultarCodigos consultar;
        public int segundos;

        public tiempo(dlgConsultarCodigos consultar) {
            this.consultar = consultar;
            start();
        }

        @Override
        public void run() {
            while (true) {
                if (segundos > cant) {
                    consultar.limpiar();
                    segundos = 0;
                } else {
                    try {
                        this.sleep(1000);
                        consultar.menosSegundos(segundos);
                        segundos++;
                    } catch (Exception e) {
                    }
                }

            }
        }

    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private Vista.Estilos.Componentes.BotonAccion btnBuscTerceros;
    private Vista.Estilos.Componentes.Etiqueta jLabel1;
    private Vista.Estilos.Componentes.Etiqueta jLabel10;
    private Vista.Estilos.Componentes.Etiqueta jLabel8;
    private Vista.Estilos.Componentes.Etiqueta jLabel9;
    private javax.swing.JPanel jPanel1;
    private Vista.Estilos.Componentes.PanelTarjeta jPanel3;
    private Vista.Estilos.Componentes.PanelTarjeta jPanel4;
    private Vista.Estilos.Componentes.PanelTarjeta jPanel5;
    private Vista.Estilos.Componentes.CampoTexto lblArticulos;
    private Vista.Estilos.Componentes.Etiqueta lblLimpiaEn;
    private Vista.Estilos.Componentes.Etiqueta lblNombre;
    private Vista.Estilos.Componentes.Etiqueta lblTiempo;
    private Vista.Estilos.Componentes.Etiqueta lblTotal;
    private Vista.Estilos.Componentes.Etiqueta lblValor;
    private Vista.Estilos.Componentes.CampoTexto txtCodigo;
    // End of variables declaration//GEN-END:variables
}
