package Vista.Productos;

import Dao.Productos.DaoProducto;

import Utilidades.Contactos.Bodegas;
import Utilidades.Utilidades;
import clases.Instancias;
import clases.metodosGenerales;
import Modelo.Productos.ModeloListaPrecio;
import Modelo.Productos.ModeloProducto;
import Vista.Ventas.VistaFactura;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import java.math.BigDecimal;
import java.math.RoundingMode;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.KeyStroke;
import javax.swing.table.DefaultTableModel;

public class VistaSeleccionarPLU extends javax.swing.JDialog {
    private final DaoProducto daoProducto = new DaoProducto();

    private Instancias instancias;
    private String codigo;
    private String opc, baseUtilizada;
    private VistaFactura factura;

    public VistaFactura getFactura() {
        return factura;
    }

    public void setFactura(VistaFactura factura) {
        this.factura = factura;
    }

    public VistaSeleccionarPLU(java.awt.Frame parent, boolean modal, String base) {
        super(parent, modal);
        initComponents();
        ajustarAnchoPantalla();
        this.setLocationRelativeTo(null);
        baseUtilizada = base;
        tblRegistros.setDefaultRenderer(Object.class, new RenderizadorPlu());
        configurarEditorIngresar();
        this.getRootPane().registerKeyboardAction(accion("cerrar", this), KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), JComponent.WHEN_ANCESTOR_OF_FOCUSED_COMPONENT);
    }

    private void ajustarAnchoPantalla() {
        java.awt.Rectangle pantalla = java.awt.GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
        setSize(Math.max(getWidth(), pantalla.width - 40), getHeight());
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

        jScrollPane1 = new javax.swing.JScrollPane();
        tblRegistros = new Vista.Estilos.Componentes.TablaEstilo();
        btnIngresar = new Vista.Estilos.Componentes.BotonAccion();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Seleccionar PLU");

        tblRegistros.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "PLU", "Descripción", "Referencia", "Ubicación", "Unidades", "Inventario", "Ingresar", "plu"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false, true, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tblRegistros.setFont(new java.awt.Font("Arial", 0, 18)); // NOI18N
        tblRegistros.setRowHeight(24);
        tblRegistros.setSelectionBackground(new java.awt.Color(0, 0, 0));
        tblRegistros.getTableHeader().setReorderingAllowed(false);
        tblRegistros.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tblRegistrosMouseClicked(evt);
            }
        });
        jScrollPane1.setViewportView(tblRegistros);
        if (tblRegistros.getColumnModel().getColumnCount() > 0) {
            tblRegistros.getColumnModel().getColumn(0).setMinWidth(110);
            tblRegistros.getColumnModel().getColumn(0).setPreferredWidth(130);
            tblRegistros.getColumnModel().getColumn(0).setMaxWidth(180);
            tblRegistros.getColumnModel().getColumn(2).setMinWidth(100);
            tblRegistros.getColumnModel().getColumn(2).setPreferredWidth(120);
            tblRegistros.getColumnModel().getColumn(2).setMaxWidth(170);
            tblRegistros.getColumnModel().getColumn(3).setMinWidth(160);
            tblRegistros.getColumnModel().getColumn(3).setPreferredWidth(240);
            tblRegistros.getColumnModel().getColumn(3).setMaxWidth(400);
            tblRegistros.getColumnModel().getColumn(4).setMinWidth(95);
            tblRegistros.getColumnModel().getColumn(4).setPreferredWidth(100);
            tblRegistros.getColumnModel().getColumn(4).setMaxWidth(120);
            tblRegistros.getColumnModel().getColumn(5).setMinWidth(105);
            tblRegistros.getColumnModel().getColumn(5).setPreferredWidth(115);
            tblRegistros.getColumnModel().getColumn(5).setMaxWidth(140);
            tblRegistros.getColumnModel().getColumn(6).setMinWidth(95);
            tblRegistros.getColumnModel().getColumn(6).setPreferredWidth(105);
            tblRegistros.getColumnModel().getColumn(6).setMaxWidth(130);
            tblRegistros.getColumnModel().getColumn(7).setResizable(false);
            tblRegistros.getColumnModel().getColumn(7).setMinWidth(0);
            tblRegistros.getColumnModel().getColumn(7).setPreferredWidth(0);
            tblRegistros.getColumnModel().getColumn(7).setMaxWidth(0);
        }

        btnIngresar.setText("Ingresar");
        btnIngresar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnIngresarActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addGap(0, 0, Short.MAX_VALUE)
                        .addComponent(btnIngresar, javax.swing.GroupLayout.PREFERRED_SIZE, 100, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(layout.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 886, Short.MAX_VALUE)))
                .addContainerGap())
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 260, Short.MAX_VALUE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(btnIngresar, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(10, 10, 10))
        );

        getAccessibleContext().setAccessibleName("PLU");

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnIngresarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnIngresarActionPerformed
        for (int i = 0; i < tblRegistros.getRowCount(); i++) {
            BigDecimal cantidadAIngresar = Utilidades.convertirBigDecimal(tblRegistros.getValueAt(i, 6).toString());
            int numeroPlu = Integer.parseInt(tblRegistros.getValueAt(i, 7).toString());

            if (cantidadAIngresar.compareTo(BigDecimal.ZERO) > 0) {
                switch (opc) {
                    case "factura":
                        factura.setPlu(false);
                        factura.cargarProducto(codigo, cantidadAIngresar, numeroPlu, "", "", "", true, "", "", "", "", "");
                        break;
                    case "ordenCompra":
                        instancias.getOrdenCompra().setPlu(false);
                        instancias.getOrdenCompra().cargarProducto(codigo, cantidadAIngresar, numeroPlu, "");
                        break;
                    case "ingreso":
                        instancias.getIngresos().setPlu(false);
                        instancias.getIngresos().cargarProducto(codigo, cantidadAIngresar, numeroPlu, "");
                        break;
                    case "diseño":
                        instancias.getCosteo().setPlu(false);
                        instancias.getCosteo().cargarProducto(codigo, (((String) tblRegistros.getValueAt(i, 6))), numeroPlu);
                        break;
                    case "ajuste":
                        instancias.getVistaAjusteInventario().setPlu(false);
                        instancias.getVistaAjusteInventario().cargarProducto(codigo, cantidadAIngresar, numeroPlu, "", "", "", "", "", "", "");
                        break;
                    case "inventarioInicial":
                        instancias.getInventarioInicial().cargarProductoPlu(codigo, cantidadAIngresar, numeroPlu);
                        break;
                    case "trasladoInterno":
                        instancias.getTrasladosInternos().setPlu(false);
                        instancias.getTrasladosInternos().cargarProducto(codigo, cantidadAIngresar, numeroPlu, "", "", "", "", "", "", "");
                        break;
                    default:
                        instancias.setValorCampo((String) tblRegistros.getValueAt(tblRegistros.getSelectedRow(), 0));
                        metodosGenerales.presionarEnter(instancias.getCampoActual());
                        break;
                }
            }
        }

        this.dispose();
    }//GEN-LAST:event_btnIngresarActionPerformed

    private void tblRegistrosMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tblRegistrosMouseClicked
        int fila = tblRegistros.rowAtPoint(evt.getPoint());
        if (fila < 0) {
            return;
        }

        if (evt.getClickCount() == 2) {
            if (tblRegistros.isEditing()) {
                tblRegistros.getCellEditor().cancelCellEditing();
            }
            tblRegistros.setValueAt("1", fila, 6);
            btnIngresarActionPerformed(null);
            return;
        }

        if (tblRegistros.columnAtPoint(evt.getPoint()) != 6 || !tblRegistros.isEditing()) {
            tblRegistros.changeSelection(fila, 6, false, false);
            if (tblRegistros.editCellAt(fila, 6) && tblRegistros.getEditorComponent() != null) {
                tblRegistros.getEditorComponent().requestFocusInWindow();
            }
        }
    }//GEN-LAST:event_tblRegistrosMouseClicked

    public void setInstancias(Instancias instancias, String cod) {
        this.instancias = instancias;
        this.codigo = cod;

        String bodega = "bdProductos".equalsIgnoreCase(baseUtilizada) ? Bodegas.predeterminada()
                : Bodegas.resolver(baseUtilizada);
        ModeloProducto producto = daoProducto.obtenerDatosProducto(codigo, bodega);
        BigDecimal fisico = producto.getFisicoInventario() == null ? BigDecimal.ZERO : producto.getFisicoInventario();

        DefaultTableModel modelo = (DefaultTableModel) tblRegistros.getModel();
        modelo.setRowCount(0);
        modelo.addRow(new Object[]{producto.getCodigo() + "-1", producto.getDescripcion(), producto.getReferencia(),
            producto.getUbicacion1(), Utilidades.formatearCantidadVista(BigDecimal.ONE), Utilidades.formatearCantidadVista(fisico),
            "0", ModeloListaPrecio.LISTA_PRINCIPAL});

        for (ModeloListaPrecio lista : producto.getListasPlu()) {
            BigDecimal unidades = lista.getCantidad() == null ? BigDecimal.ZERO : lista.getCantidad();
            BigDecimal inventarioPlu = unidades.signum() == 0 ? BigDecimal.ZERO : fisico.divide(unidades, 2, RoundingMode.HALF_DOWN);
            modelo.addRow(new Object[]{lista.getCodigo(), lista.getDescripcion(), producto.getReferencia(), lista.getUbicacion(),
                Utilidades.formatearCantidadVista(unidades), Utilidades.formatearCantidadVista(inventarioPlu), "0", lista.getNumeroLista()});
        }
    }

    private void configurarEditorIngresar() {
        final javax.swing.JTextField campo = new javax.swing.JTextField();
        campo.setHorizontalAlignment(javax.swing.JTextField.RIGHT);
        campo.setFont(tblRegistros.getFont());
        campo.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(46, 204, 113)));
        tblRegistros.getColumnModel().getColumn(6).setCellEditor(new javax.swing.DefaultCellEditor(campo) {
            @Override
            public java.awt.Component getTableCellEditorComponent(javax.swing.JTable tabla, Object valor, boolean seleccionado, int fila, int columna) {
                super.getTableCellEditorComponent(tabla, valor, seleccionado, fila, columna);
                BigDecimal numero = Utilidades.convertirBigDecimal(valor == null ? "" : valor.toString());
                campo.setText(numero.signum() == 0 ? "" : Utilidades.formatearCantidad(numero));
                return campo;
            }
        });
    }

    private static class RenderizadorPlu extends javax.swing.table.DefaultTableCellRenderer {

        private static final java.awt.Color TEXTO_ROJO = new java.awt.Color(156, 0, 6);
        private static final java.awt.Color FONDO_ROJO = new java.awt.Color(255, 199, 206);
        private static final java.awt.Color TEXTO_AMARILLO = new java.awt.Color(146, 137, 77);
        private static final java.awt.Color FONDO_AMARILLO = new java.awt.Color(251, 238, 152);
        private static final java.awt.Color TEXTO_VERDE = new java.awt.Color(98, 146, 77);
        private static final java.awt.Color FONDO_VERDE = new java.awt.Color(161, 243, 158);

        @Override
        public java.awt.Component getTableCellRendererComponent(javax.swing.JTable tabla, Object valor, boolean seleccionado,
                boolean foco, int fila, int columna) {
            super.getTableCellRendererComponent(tabla, valor, seleccionado, foco, fila, columna);
            boolean numerica = columna >= 4 && columna <= 6;
            setHorizontalAlignment(numerica ? javax.swing.SwingConstants.RIGHT : javax.swing.SwingConstants.LEFT);
            setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 6, 0, 6));

            BigDecimal numero = Utilidades.convertirBigDecimal(valor == null ? "" : valor.toString());
            if (numerica) {
                setText(Utilidades.formatearCantidadVista(numero));
            }
            if (columna == 5 && numero.compareTo(BigDecimal.ONE) < 0) {
                colorear(TEXTO_ROJO, FONDO_ROJO);
            } else if (columna == 6) {
                colorear(numero.signum() > 0 ? TEXTO_VERDE : TEXTO_AMARILLO, numero.signum() > 0 ? FONDO_VERDE : FONDO_AMARILLO);
            } else if (seleccionado) {
                colorear(tabla.getSelectionForeground(), tabla.getSelectionBackground());
            } else {
                colorear(java.awt.Color.BLACK, java.awt.Color.WHITE);
            }
            return this;
        }

        private void colorear(java.awt.Color texto, java.awt.Color fondo) {
            setOpaque(true);
            setForeground(texto);
            setBackground(fondo);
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
            java.util.logging.Logger.getLogger(VistaSeleccionarPLU.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(VistaSeleccionarPLU.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(VistaSeleccionarPLU.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(VistaSeleccionarPLU.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the dialog */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                VistaSeleccionarPLU dialog = new VistaSeleccionarPLU(new javax.swing.JFrame(), true, "");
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
    private Vista.Estilos.Componentes.BotonAccion btnIngresar;
    private javax.swing.JScrollPane jScrollPane1;
    private Vista.Estilos.Componentes.TablaEstilo tblRegistros;
    // End of variables declaration//GEN-END:variables
}
