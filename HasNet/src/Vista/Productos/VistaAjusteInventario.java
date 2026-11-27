package Vista.Productos;

import Utilidades.DetalleProducto.DescripcionDetalle;
import Controlador.Alertas.ControladorAlertas;

import Enums.EstadosDetalleProducto;
import Enums.TipoDocumento;
import Enums.TipoProducto;
import Utilidades.Contactos.Bodegas;
import Impresiones.ImpresionesProductos.GeneradorReporteProducto;
import Modelo.Inventario.DetalleProducto;
import Modelo.Inventario.UltimoPonderado;
import Modelo.Productos.LineaAjusteInventario;
import Modelo.Productos.ModeloAjusteInventario;
import Modelo.Productos.ResultadoPluProducto;
import Utilidades.DatosMaestra;
import Procesos.Inventario.Dao.DaoDetalleProducto;
import Procesos.Inventario.Servicio.ServicioActualizacionPonderado;
import Procesos.Inventario.Servicio.ServicioAjusteInventario;
import Utilidades.DetalleProducto.UtilidadesDetalleProducto;
import Utilidades.Utilidades;
import clases.Instancias;
import Modelo.Productos.ModeloProducto;
import clases.big;
import clases.metodosGenerales;
import clases.productos.ndCompra;
import Dao.Productos.DaoProducto;
import Procesos.Inventario.Vista.VistaMovimientoDetalleProducto;
import java.awt.Dimension;
import java.awt.Event;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.swing.JComponent;
import javax.swing.JScrollBar;
import javax.swing.JScrollPane;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;

public class VistaAjusteInventario extends javax.swing.JInternalFrame implements ReceptorDetallado, ReceptorProductoSalida {

    private final ServicioActualizacionPonderado servicioActualizacionPonderado = new ServicioActualizacionPonderado();
    private final DaoDetalleProducto daoDetalleProducto = new DaoDetalleProducto();
    private final DaoProducto daoProducto = new DaoProducto();
    private boolean validandoCantidadDetalle;
    private final ServicioAjusteInventario servicioAjusteInventario = new ServicioAjusteInventario();

    String simbolo = "";
    DefaultTableModel modeloTablaProductos;
    DefaultTableModel modeloPro1;
    Boolean preguntaLimpiar = true;
    metodosGenerales metodos = new metodosGenerales();
    Instancias instancias;

    //Barra de titulo
    private JComponent Barra = ((javax.swing.plaf.basic.BasicInternalFrameUI) getUI()).getNorthPane();
    private Dimension dimBarra = null;
    private String datosEmpresa, cantidadTotal;
    private boolean plu = false;
    private boolean saltarPasos = false;

    public boolean isPlu() {
        return plu;
    }

    public void setPlu(boolean plu) {
        this.plu = plu;
    }

    public VistaAjusteInventario() {
        initComponents();
        modeloTablaProductos = (DefaultTableModel) tblProductos.getModel();
        modeloPro1 = (DefaultTableModel) tblDetalle.getModel();

//        tblProductos.setDefaultRenderer(Object.class, new cambiarColorTabla(2, 0));
        instancias = Instancias.getInstancias();
        actualizarConsecutivoVista();

        txtFecha.setText(metodos.fecha());
        simbolo = instancias.getSimbolo();

        Barra = ((javax.swing.plaf.basic.BasicInternalFrameUI) getUI()).getNorthPane();
        dimBarra = Barra.getPreferredSize();
        Barra.setSize(0, 0);
        Barra.setPreferredSize(new Dimension(0, 0));
        setBorder(null);
        repaint();

        consultarMaestros();

        if (!DatosMaestra.isImprimirCodigo()) {
            tblProductos.getColumnModel().getColumn(0).setMinWidth(0);
            tblProductos.getColumnModel().getColumn(0).setPreferredWidth(0);
            tblProductos.getColumnModel().getColumn(0).setMaxWidth(0);
        }

        pnlFormulario.registerKeyboardAction(accion("guardar"), "guardar", KeyStroke.getKeyStroke(KeyEvent.VK_G, Event.CTRL_MASK), JComponent.WHEN_IN_FOCUSED_WINDOW);
        pnlFormulario.registerKeyboardAction(accion("limpiar"), "limpiar", KeyStroke.getKeyStroke(KeyEvent.VK_L, Event.CTRL_MASK), JComponent.WHEN_IN_FOCUSED_WINDOW);

        actualizarColumnasTabla();
        configurarEdicionDetalle();
        cargarProductosPrecargados();

        pnlInvisible.setVisible(false);

        modeloTablaProductos.addTableModelListener(e -> actualizarConteoProductos());
        modeloTablaProductos.addTableModelListener(this::validarCantidadDetalleEditada);
        actualizarConteoProductos();
    }

    private void configurarEdicionDetalle() {
        javax.swing.JTextField campoDetalle = new javax.swing.JTextField();
        campoDetalle.setBorder(new javax.swing.border.LineBorder(java.awt.Color.BLACK));
        tblProductos.getColumnModel().getColumn(11).setCellEditor(new javax.swing.DefaultCellEditor(campoDetalle) {
            @Override
            public boolean isCellEditable(java.util.EventObject evento) {
                return super.isCellEditable(evento) && !esFilaProductoDetallado(filaEnEdicion(evento));
            }
        });
    }

    private int filaEnEdicion(java.util.EventObject evento) {
        if (evento instanceof java.awt.event.MouseEvent) {
            return tblProductos.rowAtPoint(((java.awt.event.MouseEvent) evento).getPoint());
        }
        return tblProductos.getSelectionModel().getLeadSelectionIndex();
    }

    private boolean esFilaProductoDetallado(int fila) {
        if (fila < 0 || fila >= tblProductos.getRowCount()) {
            return true;
        }
        ModeloProducto producto = daoProducto.buscarPorCodigo(obtenerValorTabla(fila, 15));
        return producto.getTipoProducto() != null && Enums.DetalleTipoProducto.esTipoDetallado(producto.getTipoProducto());
    }

    private void actualizarConteoProductos() {
        BigDecimal unidades = BigDecimal.ZERO;
        for (int i = 0; i < modeloTablaProductos.getRowCount(); i++) {
            Object valor = modeloTablaProductos.getValueAt(i, 3);
            if (valor != null && !valor.toString().trim().isEmpty()) {
                try {
                    unidades = unidades.add(Utilidades.convertirBigDecimal(valor.toString()));
                } catch (RuntimeException e) {
                }
            }
        }
        lbCantUnidades.setText(Utilidades.formatearCantidadVista(unidades));
        lbCantProductos.setText(String.valueOf(modeloTablaProductos.getRowCount()));
    }

    public void consultarPermiso() {
        if (cmbTipoAjuste.getSelectedIndex() == 0) {
            if (!instancias.getUsuarioLog().isAjustesEntrada()) {
                ControladorAlertas.alertFail("No tiene permisos");
                btnGuardar.setEnabled(false);
                btnLimpiar.setEnabled(false);
            } else {
                btnGuardar.setEnabled(true);
                btnLimpiar.setEnabled(true);
            }
        } else {
            if (!instancias.getUsuarioLog().isAjustesSalida()) {
                ControladorAlertas.alertFail("No tiene permisos");
                btnGuardar.setEnabled(false);
                btnLimpiar.setEnabled(false);
            } else {
                btnGuardar.setEnabled(true);
                btnLimpiar.setEnabled(true);
            }
        }
    }

    public void consultarMaestros() {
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
                }
            }
        };
        return a;
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPopupMenu1 = new javax.swing.JPopupMenu();
        popBorrar = new javax.swing.JMenuItem();
        scrFormulario = new javax.swing.JScrollPane();
        pnlFormulario = new javax.swing.JPanel();
        pnlInvisible = new javax.swing.JPanel();
        jScrollPane3 = new javax.swing.JScrollPane();
        tblDetalle = new Vista.Estilos.Componentes.TablaEstilo();
        jPanel3 = new javax.swing.JPanel();
        lbProducto = new Vista.Estilos.Componentes.Etiqueta();
        txtCodigoProducto = new Vista.Estilos.Componentes.CampoTexto();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblProductos = new Vista.Estilos.Componentes.TablaEstilo();
        lbProducto1 = new Vista.Estilos.Componentes.Etiqueta();
        txtCantidad = new Vista.Estilos.Componentes.CampoTexto();
        btnBusProd = new Vista.Estilos.Componentes.BotonAccion();
        pnlBotones = new Vista.Estilos.Componentes.PanelTarjeta();
        btnGuardar = new Vista.Estilos.Componentes.BotonAccion();
        btnLimpiar = new Vista.Estilos.Componentes.BotonAccion();
        lbNit4 = new Vista.Estilos.Componentes.Etiqueta();
        cmbTipoAjuste = new Vista.Estilos.Componentes.CampoLista();
        lbNit5 = new Vista.Estilos.Componentes.Etiqueta();
        lbNoFactura = new Vista.Estilos.Componentes.Etiqueta();
        lbNit6 = new Vista.Estilos.Componentes.Etiqueta();
        txtFecha = new Vista.Estilos.Componentes.Etiqueta();
        pnlTotales = new Vista.Estilos.Componentes.PanelTarjeta();
        lbProductos = new Vista.Estilos.Componentes.Etiqueta();
        lbCantProductos = new Vista.Estilos.Componentes.Etiqueta();
        lbUnidades = new Vista.Estilos.Componentes.Etiqueta();
        lbCantUnidades = new Vista.Estilos.Componentes.Etiqueta();
        lbNit3 = new Vista.Estilos.Componentes.Etiqueta();
        txtValor = new Vista.Estilos.Componentes.CampoTexto();

        popBorrar.setFont(new java.awt.Font("Calibri", 1, 14)); // NOI18N
        popBorrar.setIcon(new javax.swing.ImageIcon(getClass().getResource("/imagenes/comun/eliminar-cancelar-icono-4935-16.png"))); // NOI18N
        popBorrar.setText("Borrar");
        popBorrar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                popBorrarActionPerformed(evt);
            }
        });
        jPopupMenu1.add(popBorrar);

        setBackground(new java.awt.Color(255, 255, 255));
        setTitle("Factura");

        pnlFormulario.setBackground(new java.awt.Color(251, 252, 253));

        pnlInvisible.setBackground(new java.awt.Color(251, 252, 253));

        tblDetalle.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Cod", "Imei", "Lote", "F.Vence", "Temp", "cant", "descripcion", "color", "talla"
            }
        ));
        jScrollPane3.setViewportView(tblDetalle);

        javax.swing.GroupLayout pnlInvisibleLayout = new javax.swing.GroupLayout(pnlInvisible);
        pnlInvisible.setLayout(pnlInvisibleLayout);
        pnlInvisibleLayout.setHorizontalGroup(
            pnlInvisibleLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlInvisibleLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jScrollPane3)
                .addContainerGap())
        );
        pnlInvisibleLayout.setVerticalGroup(
            pnlInvisibleLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, pnlInvisibleLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jScrollPane3, javax.swing.GroupLayout.DEFAULT_SIZE, 96, Short.MAX_VALUE)
                .addContainerGap())
        );

        jPanel3.setBackground(new java.awt.Color(251, 252, 253));

        lbProducto.setText("Producto:");
        lbProducto.setFont(new java.awt.Font("Century Gothic", 1, 16)); // NOI18N
        lbProducto.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                lbProductoKeyReleased(evt);
            }
        });

        txtCodigoProducto.setFont(new java.awt.Font("Century Gothic", 0, 16)); // NOI18N
        txtCodigoProducto.setName("combo"); // NOI18N
        txtCodigoProducto.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtCodigoProductoKeyReleased(evt);
            }
        });

        tblProductos.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Codigo", "Descripcion", "Valor/Unit", "Cant", "Subtotal", "Iva %", "Iva", "Total", "Observaciones", "plu", "cant2", "Observaciones", "Inv. Inicial", "Inv. Final", "idProd", "idSistema", "costo", "porcImpo", "impoconsumo"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, true, true, false, true, true, false, true, false, false, true, false, false, false, true, true, true, true
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tblProductos.setComponentPopupMenu(jPopupMenu1);
        tblProductos.setFont(new java.awt.Font("Arial", 0, 15)); // NOI18N
        tblProductos.setRowHeight(27);
        tblProductos.getTableHeader().setReorderingAllowed(false);
        tblProductos.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tblProductosMouseClicked(evt);
            }
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                tblProductosMouseEntered(evt);
            }
            public void mousePressed(java.awt.event.MouseEvent evt) {
                tblProductosMousePressed(evt);
            }
        });
        tblProductos.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                tblProductosKeyReleased(evt);
            }
        });
        jScrollPane1.setViewportView(tblProductos);
        if (tblProductos.getColumnModel().getColumnCount() > 0) {
            tblProductos.getColumnModel().getColumn(0).setMinWidth(100);
            tblProductos.getColumnModel().getColumn(0).setPreferredWidth(200);
            tblProductos.getColumnModel().getColumn(0).setMaxWidth(300);
            tblProductos.getColumnModel().getColumn(2).setMinWidth(80);
            tblProductos.getColumnModel().getColumn(2).setPreferredWidth(100);
            tblProductos.getColumnModel().getColumn(2).setMaxWidth(150);
            tblProductos.getColumnModel().getColumn(3).setMinWidth(50);
            tblProductos.getColumnModel().getColumn(3).setPreferredWidth(50);
            tblProductos.getColumnModel().getColumn(3).setMaxWidth(50);
            tblProductos.getColumnModel().getColumn(4).setMinWidth(80);
            tblProductos.getColumnModel().getColumn(4).setPreferredWidth(100);
            tblProductos.getColumnModel().getColumn(4).setMaxWidth(150);
            tblProductos.getColumnModel().getColumn(5).setMinWidth(0);
            tblProductos.getColumnModel().getColumn(5).setPreferredWidth(0);
            tblProductos.getColumnModel().getColumn(5).setMaxWidth(0);
            tblProductos.getColumnModel().getColumn(6).setMinWidth(0);
            tblProductos.getColumnModel().getColumn(6).setPreferredWidth(0);
            tblProductos.getColumnModel().getColumn(6).setMaxWidth(0);
            tblProductos.getColumnModel().getColumn(7).setMinWidth(80);
            tblProductos.getColumnModel().getColumn(7).setPreferredWidth(100);
            tblProductos.getColumnModel().getColumn(7).setMaxWidth(150);
            tblProductos.getColumnModel().getColumn(8).setMinWidth(150);
            tblProductos.getColumnModel().getColumn(8).setPreferredWidth(200);
            tblProductos.getColumnModel().getColumn(8).setMaxWidth(230);
            tblProductos.getColumnModel().getColumn(9).setMinWidth(0);
            tblProductos.getColumnModel().getColumn(9).setPreferredWidth(0);
            tblProductos.getColumnModel().getColumn(9).setMaxWidth(0);
            tblProductos.getColumnModel().getColumn(10).setMinWidth(0);
            tblProductos.getColumnModel().getColumn(10).setPreferredWidth(0);
            tblProductos.getColumnModel().getColumn(10).setMaxWidth(0);
            tblProductos.getColumnModel().getColumn(11).setMinWidth(150);
            tblProductos.getColumnModel().getColumn(11).setPreferredWidth(200);
            tblProductos.getColumnModel().getColumn(11).setMaxWidth(230);
            tblProductos.getColumnModel().getColumn(12).setMinWidth(90);
            tblProductos.getColumnModel().getColumn(12).setPreferredWidth(90);
            tblProductos.getColumnModel().getColumn(12).setMaxWidth(110);
            tblProductos.getColumnModel().getColumn(13).setMinWidth(90);
            tblProductos.getColumnModel().getColumn(13).setPreferredWidth(90);
            tblProductos.getColumnModel().getColumn(13).setMaxWidth(110);
            tblProductos.getColumnModel().getColumn(14).setMinWidth(0);
            tblProductos.getColumnModel().getColumn(14).setPreferredWidth(0);
            tblProductos.getColumnModel().getColumn(14).setMaxWidth(0);
            tblProductos.getColumnModel().getColumn(15).setMinWidth(0);
            tblProductos.getColumnModel().getColumn(15).setPreferredWidth(0);
            tblProductos.getColumnModel().getColumn(15).setMaxWidth(0);
            tblProductos.getColumnModel().getColumn(16).setMinWidth(0);
            tblProductos.getColumnModel().getColumn(16).setPreferredWidth(0);
            tblProductos.getColumnModel().getColumn(16).setMaxWidth(0);
            tblProductos.getColumnModel().getColumn(17).setMinWidth(0);
            tblProductos.getColumnModel().getColumn(17).setPreferredWidth(0);
            tblProductos.getColumnModel().getColumn(17).setMaxWidth(0);
            tblProductos.getColumnModel().getColumn(18).setMinWidth(0);
            tblProductos.getColumnModel().getColumn(18).setPreferredWidth(0);
            tblProductos.getColumnModel().getColumn(18).setMaxWidth(0);
        }

        lbProducto1.setText("Cantidad:");
        lbProducto1.setFont(new java.awt.Font("Century Gothic", 1, 16)); // NOI18N
        lbProducto1.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                lbProducto1KeyReleased(evt);
            }
        });

        txtCantidad.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        txtCantidad.setText("1");
        txtCantidad.setDisabledTextColor(new java.awt.Color(0, 0, 0));
        txtCantidad.setEnabled(false);
        txtCantidad.setFont(new java.awt.Font("Century Gothic", 0, 18)); // NOI18N
        txtCantidad.setName("combo"); // NOI18N
        txtCantidad.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtCantidadKeyReleased(evt);
            }
        });

        btnBusProd.setIcon(new javax.swing.ImageIcon(getClass().getResource("/imagenes/comun/buscar1.png"))); // NOI18N
        btnBusProd.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnBusProdActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addGap(0, 0, 0)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jScrollPane1)
                    .addGroup(jPanel3Layout.createSequentialGroup()
                        .addComponent(lbProducto1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtCantidad, javax.swing.GroupLayout.PREFERRED_SIZE, 55, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(15, 15, 15)
                        .addComponent(lbProducto, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(2, 2, 2)
                        .addComponent(txtCodigoProducto, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addGap(0, 0, 0)
                        .addComponent(btnBusProd, javax.swing.GroupLayout.PREFERRED_SIZE, 43, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(0, 0, 0))
        );
        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addGap(18, 18, 18)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                    .addComponent(lbProducto1, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(txtCantidad, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(lbProducto, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(txtCodigoProducto, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(btnBusProd, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 185, Short.MAX_VALUE)
                .addGap(5, 5, 5))
        );

        btnGuardar.setText("GUARDAR");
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

        lbNit4.setText("Tipo ajuste:");
        lbNit4.setFont(new java.awt.Font("Century Gothic", 0, 16)); // NOI18N

        cmbTipoAjuste.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "Ajustes Entrada", "Ajuste Salida" }));
        cmbTipoAjuste.setFont(new java.awt.Font("Century Gothic", 0, 14)); // NOI18N
        cmbTipoAjuste.addItemListener(new java.awt.event.ItemListener() {
            public void itemStateChanged(java.awt.event.ItemEvent evt) {
                cmbTipoAjusteItemStateChanged(evt);
            }
        });

        lbNit5.setText("Ajuste #:");
        lbNit5.setFont(new java.awt.Font("Century Gothic", 1, 16)); // NOI18N

        lbNoFactura.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));
        lbNoFactura.setForeground(new java.awt.Color(255, 0, 0));
        lbNoFactura.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lbNoFactura.setText("3");
        lbNoFactura.setFont(new java.awt.Font("Century Gothic", 1, 18)); // NOI18N

        lbNit6.setText("Fecha ajuste:");
        lbNit6.setFont(new java.awt.Font("Century Gothic", 0, 16)); // NOI18N

        txtFecha.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));
        txtFecha.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        txtFecha.setFont(new java.awt.Font("Century Gothic", 1, 18)); // NOI18N

        javax.swing.GroupLayout pnlBotonesLayout = new javax.swing.GroupLayout(pnlBotones);
        pnlBotones.setLayout(pnlBotonesLayout);
        pnlBotonesLayout.setHorizontalGroup(
            pnlBotonesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlBotonesLayout.createSequentialGroup()
                .addGroup(pnlBotonesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(pnlBotonesLayout.createSequentialGroup()
                        .addGap(10, 10, 10)
                        .addComponent(btnGuardar, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnLimpiar, javax.swing.GroupLayout.PREFERRED_SIZE, 130, Short.MAX_VALUE))
                    .addGroup(pnlBotonesLayout.createSequentialGroup()
                        .addContainerGap()
                        .addGroup(pnlBotonesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(lbNit4, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(lbNit6, javax.swing.GroupLayout.DEFAULT_SIZE, 108, Short.MAX_VALUE)
                            .addComponent(lbNit5, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                        .addGap(7, 7, 7)
                        .addGroup(pnlBotonesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addComponent(txtFecha, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(cmbTipoAjuste, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(lbNoFactura, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))))
                .addContainerGap())
        );
        pnlBotonesLayout.setVerticalGroup(
            pnlBotonesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlBotonesLayout.createSequentialGroup()
                .addGap(10, 10, 10)
                .addGroup(pnlBotonesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lbNit5, javax.swing.GroupLayout.DEFAULT_SIZE, 30, Short.MAX_VALUE)
                    .addComponent(lbNoFactura, javax.swing.GroupLayout.DEFAULT_SIZE, 30, Short.MAX_VALUE))
                .addGap(3, 3, 3)
                .addGroup(pnlBotonesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(lbNit6, javax.swing.GroupLayout.DEFAULT_SIZE, 30, Short.MAX_VALUE)
                    .addComponent(txtFecha, javax.swing.GroupLayout.DEFAULT_SIZE, 30, Short.MAX_VALUE))
                .addGap(3, 3, 3)
                .addGroup(pnlBotonesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(lbNit4, javax.swing.GroupLayout.DEFAULT_SIZE, 30, Short.MAX_VALUE)
                    .addComponent(cmbTipoAjuste, javax.swing.GroupLayout.DEFAULT_SIZE, 30, Short.MAX_VALUE))
                .addGap(19, 19, 19)
                .addGroup(pnlBotonesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnGuardar, javax.swing.GroupLayout.PREFERRED_SIZE, 41, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnLimpiar, javax.swing.GroupLayout.PREFERRED_SIZE, 42, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(10, 10, 10))
        );

        lbProductos.setText("Productos:");
        lbProductos.setFont(new java.awt.Font("Century Gothic", 0, 16)); // NOI18N

        lbCantProductos.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lbCantProductos.setText("0");
        lbCantProductos.setFont(new java.awt.Font("Century Gothic", 1, 16)); // NOI18N

        lbUnidades.setText("Unidades:");
        lbUnidades.setFont(new java.awt.Font("Century Gothic", 0, 16)); // NOI18N

        lbCantUnidades.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lbCantUnidades.setText("0");
        lbCantUnidades.setFont(new java.awt.Font("Century Gothic", 1, 16)); // NOI18N

        lbNit3.setText("Valor ajuste:");
        lbNit3.setFont(new java.awt.Font("Century Gothic", 1, 16)); // NOI18N

        txtValor.setEditable(false);
        txtValor.setHorizontalAlignment(javax.swing.JTextField.RIGHT);
        txtValor.setText("0");
        txtValor.setFont(new java.awt.Font("Century Gothic", 1, 16)); // NOI18N

        javax.swing.GroupLayout pnlTotalesLayout = new javax.swing.GroupLayout(pnlTotales);
        pnlTotales.setLayout(pnlTotalesLayout);
        pnlTotalesLayout.setHorizontalGroup(
            pnlTotalesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlTotalesLayout.createSequentialGroup()
                .addGap(10, 10, 10)
                .addComponent(lbProductos, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lbCantProductos, javax.swing.GroupLayout.PREFERRED_SIZE, 60, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(20, 20, 20)
                .addComponent(lbUnidades, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lbCantUnidades, javax.swing.GroupLayout.PREFERRED_SIZE, 60, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(lbNit3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(txtValor, javax.swing.GroupLayout.PREFERRED_SIZE, 180, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(10, 10, 10))
        );
        pnlTotalesLayout.setVerticalGroup(
            pnlTotalesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlTotalesLayout.createSequentialGroup()
                .addGap(8, 8, 8)
                .addGroup(pnlTotalesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lbProductos, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lbCantProductos, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lbUnidades, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lbCantUnidades, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lbNit3, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtValor, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(8, 8, 8))
        );

        javax.swing.GroupLayout pnlFormularioLayout = new javax.swing.GroupLayout(pnlFormulario);
        pnlFormulario.setLayout(pnlFormularioLayout);
        pnlFormularioLayout.setHorizontalGroup(
            pnlFormularioLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlFormularioLayout.createSequentialGroup()
                .addGap(10, 10, 10)
                .addGroup(pnlFormularioLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jPanel3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(pnlInvisible, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(pnlTotales, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(pnlBotones, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
        );
        pnlFormularioLayout.setVerticalGroup(
            pnlFormularioLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlFormularioLayout.createSequentialGroup()
                .addComponent(jPanel3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(pnlTotales, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(pnlInvisible, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(5, 5, 5))
            .addGroup(pnlFormularioLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(pnlBotones, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(238, Short.MAX_VALUE))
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

    private void txtCodigoProductoKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtCodigoProductoKeyReleased
        if (evt.getKeyCode() == KeyEvent.VK_ENTER) {
            plu = true;
            String codigo = txtCodigoProducto.getText();
            cargarProducto(codigo.replace("'", "//"), Utilidades.convertirBigDecimal(txtCantidad.getText()), 1, "", "", "", "", "", "", "");
        } else if (Utilidades.esTeclaMultiplicar(evt, txtCodigoProducto.getText())) {
            BigDecimal cantidad = Utilidades.obtenerCantidadMultiplicar(txtCodigoProducto.getText());
            txtCantidad.setText(Utilidades.formatearCantidadVista(cantidad));
            txtCodigoProducto.setText("");
        }
    }//GEN-LAST:event_txtCodigoProductoKeyReleased

    private void btnGuardarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnGuardarActionPerformed
        if (tblProductos.getRowCount() == 0) {
            ControladorAlertas.alertFail("No ha añadido ningun producto");
            return;
        }

        recalcularFilas();

        ModeloAjusteInventario ajuste = construirAjuste();

        try {
            servicioAjusteInventario.validar(ajuste);
        } catch (IllegalArgumentException ex) {
            ControladorAlertas.alertFail(ex.getMessage());
            return;
        }

        if (!saltarPasos && !ControladorAlertas.option("¿Desea continuar?")) {
            return;
        }

        try {
            servicioAjusteInventario.guardar(ajuste);
        } catch (SQLException | RuntimeException ex) {
            Logger.getLogger(VistaAjusteInventario.class.getName()).log(Level.SEVERE, null, ex);
            ControladorAlertas.alertFail("Error al guardar el ajuste: " + ex.getMessage());
            return;
        }

        if (!saltarPasos) {
            ControladorAlertas.alertSuccess("Ajuste exitoso");
        }

        saltarPasos = false;

        if (ControladorAlertas.option("¿Desea imprimir?")) {
            generarReporte(ajuste);
        }

        preguntaLimpiar = false;
        btnLimpiarActionPerformed(evt);
    }//GEN-LAST:event_btnGuardarActionPerformed

    private void recalcularFilas() {
        for (int i = 0; i < tblProductos.getRowCount(); i++) {
            tblProductos.setColumnSelectionInterval(0, 0);
            tblProductos.setRowSelectionInterval(i, i);
            KeyEvent x = new KeyEvent(this, WIDTH, WIDTH, WIDTH, KeyEvent.VK_ENTER);
            tblProductosKeyReleased(x);
        }
    }

    private ModeloAjusteInventario construirAjuste() {
        boolean entrada = cmbTipoAjuste.getSelectedIndex() == 0;

        ModeloAjusteInventario ajuste = new ModeloAjusteInventario();
        ajuste.setEntrada(entrada);
        ajuste.setIdBodega(Bodegas.predeterminada());

        if (entrada) {
            ajuste.agregarDetallesProductos(generarDetallesProductos());
        }

        for (int i = 0; i < tblProductos.getRowCount(); i++) {
            ajuste.agregarLinea(construirLineaAjuste(i, entrada));
        }

        return ajuste;
    }

    private LineaAjusteInventario construirLineaAjuste(int fila, boolean entrada) {
        LineaAjusteInventario linea = new LineaAjusteInventario();
        linea.setIdSistema(obtenerValorTabla(fila, 15));
        linea.setDescripcion(obtenerValorTabla(fila, 1));
        linea.setPlu(obtenerValorTabla(fila, 9));
        linea.setIdDetalleProducto(obtenerValorTabla(fila, 14));
        linea.setObservaciones(entrada ? obtenerValorTabla(fila, 8) : obtenerValorTabla(fila, 11));
        linea.setDetalle(obtenerValorTabla(fila, 11));
        linea.setCantidad(numeroTabla(fila, 3));
        linea.setCantidadInventario(numeroTabla(fila, 10));
        linea.setValorUnitario(monedaTabla(fila, 2));
        linea.setSubtotal(monedaTabla(fila, 4));
        linea.setPorcentajeIva(numeroTabla(fila, 5));
        linea.setIva(monedaTabla(fila, 6));
        linea.setTotal(monedaTabla(fila, 7));
        linea.setCosto(monedaTabla(fila, 16));
        linea.setPorcentajeImpoconsumo(numeroTabla(fila, 17));
        linea.setImpoconsumo(monedaTabla(fila, 18));
        return linea;
    }

    private BigDecimal numeroTabla(int fila, int columna) {
        Object valor = tblProductos.getValueAt(fila, columna);
        if (valor instanceof BigDecimal) {
            return (BigDecimal) valor;
        }
        if (valor instanceof Number) {
            return new BigDecimal(valor.toString());
        }
        return Utilidades.convertirBigDecimal(obtenerValorTabla(fila, columna));
    }

    private BigDecimal monedaTabla(int fila, int columna) {
        String valor = obtenerValorTabla(fila, columna).trim();
        if (valor.isEmpty()) {
            return BigDecimal.ZERO;
        }
        return big.getMoneda(valor);
    }

    private void actualizarConsecutivoVista() {
        try {
            lbNoFactura.setText(servicioAjusteInventario.siguienteConsecutivo());
        } catch (SQLException ex) {
            Logger.getLogger(VistaAjusteInventario.class.getName()).log(Level.SEVERE, null, ex);
        }
    }

    private void btnLimpiarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLimpiarActionPerformed
        if (preguntaLimpiar) {
            if (!ControladorAlertas.option("¿Limpiar el ajuste?")) {
                return;
            }
        }

        preguntaLimpiar = true;

        txtCantidad.setText(DatosMaestra.getCantidadEstablecidaAlCargar());
        eliminarRegistrosTablas();

        txtValor.setText(this.simbolo + " 0");
        cantidadTotal = "0";
        tblProductos.removeEditor();
        actualizarConsecutivoVista();

        guardarMovimientosPrecargados();
    }//GEN-LAST:event_btnLimpiarActionPerformed

    private void popBorrarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_popBorrarActionPerformed
        if (tblProductos.getSelectedRow() > -1) {
            int fila = tblProductos.getSelectedRow();

            int num = tblDetalle.getRowCount();
            for (int i = num - 1; i >= 0; i--) {
                if (tblDetalle.getValueAt(i, 0).equals(tblProductos.getValueAt(fila, 15))) {
                    modeloPro1.removeRow(i);
                }
            }

            DefaultTableModel modelo = (DefaultTableModel) tblProductos.getModel();
            modelo.removeRow(fila);

            tblProductos.removeEditor();
            cargarTotales();
            guardarMovimientosPrecargados();
        } else {
            ControladorAlertas.alert("Seleccione un producto");
        }
    }//GEN-LAST:event_popBorrarActionPerformed


    private void lbProductoKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_lbProductoKeyReleased
        if (evt.getKeyCode() == KeyEvent.VK_ENTER) {
            txtCodigoProducto.requestFocus();
        }
    }//GEN-LAST:event_lbProductoKeyReleased


    private void cmbTipoAjusteItemStateChanged(java.awt.event.ItemEvent evt) {//GEN-FIRST:event_cmbTipoAjusteItemStateChanged
        consultarPermiso();
        actualizarColumnasTabla();

        eliminarRegistrosTablas();
        cargarProductosPrecargados();

        for (int i = 0; i < tblProductos.getRowCount(); i++) {
            calcularFila(i);
        }
    }//GEN-LAST:event_cmbTipoAjusteItemStateChanged

    private void tblProductosMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tblProductosMouseClicked
        if (tblProductos.getSelectedColumn() == 3) {
            ModeloProducto nodo = daoProducto.obtenerDatosProducto(tblProductos.getValueAt(tblProductos.getSelectedRow(), 15).toString(), Bodegas.predeterminada());
            String tipoProducto = Enums.DetalleTipoProducto.obtenerTipoProducto(nodo.getTipoProducto());

            if (cmbTipoAjuste.getSelectedIndex() == 0) {
                List<DetalleProducto> detallesProductos = generarDetallesProductos();
                String tipoMovimiento = "Entrada";
                String tipoDocumento = TipoDocumento.AJUSTE_ENTRADA.getValor();

                if (!tipoProducto.isEmpty()) {
                    VistaMovimientoDetalleProducto compraDetallada = new VistaMovimientoDetalleProducto(null, true, nodo, detallesProductos, tipoMovimiento, tipoDocumento, BigDecimal.ZERO);
                    compraDetallada.setLocationRelativeTo(null);
                    compraDetallada.setVisible(true);
                }
            } else {
                if (!tipoProducto.isEmpty() && esFilaSerialOImei(tblProductos.getSelectedRow())) {
                    ControladorAlertas.alert("La cantidad de un producto con IMEI o serial siempre es 1");
                }
            }
        }
    }//GEN-LAST:event_tblProductosMouseClicked

    private void tblProductosMouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tblProductosMouseEntered

    }//GEN-LAST:event_tblProductosMouseEntered

    private void tblProductosMousePressed(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tblProductosMousePressed

    }//GEN-LAST:event_tblProductosMousePressed

    private void tblProductosKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_tblProductosKeyReleased
        int filaSeleccionada = tblProductos.getSelectedRow();

        if (filaSeleccionada > -1) {
            if (evt.getKeyCode() == KeyEvent.VK_ENTER) {
                switch (tblProductos.getSelectedColumn()) {
                    case 1:
                        tblProductos.editCellAt(filaSeleccionada, 2);
                        tblProductos.setColumnSelectionInterval(2, 2);
                        tblProductos.transferFocus();
                        break;
                    case 2:
                        String codigoProducto = obtenerValorTabla(filaSeleccionada, 15);
                        if (!existeProductoDetalle(codigoProducto, filaSeleccionada) || cantidadDetalleEditable(filaSeleccionada)) {
                            tblProductos.editCellAt(filaSeleccionada, 3);
                            tblProductos.setColumnSelectionInterval(3, 3);
                            tblProductos.transferFocus();
                        } else {
                            txtCodigoProducto.requestFocus();
                        }
                        break;
                    case 3:
                    case 5:
                    case 6:
                        txtCodigoProducto.requestFocus();
                        break;
                    default:
                        break;
                }

                calcularFila(filaSeleccionada);
            } else if (evt.getKeyCode() == KeyEvent.VK_DELETE) {
                popBorrarActionPerformed(null);
            }
        }
    }//GEN-LAST:event_tblProductosKeyReleased

    private void lbProducto1KeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_lbProducto1KeyReleased
        // TODO add your handling code here:
    }//GEN-LAST:event_lbProducto1KeyReleased

    private void txtCantidadKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtCantidadKeyReleased
        // TODO add your handling code here:
    }//GEN-LAST:event_txtCantidadKeyReleased

    private void btnBusProdActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBusProdActionPerformed
        ventanaProductos("");
    }//GEN-LAST:event_btnBusProdActionPerformed

    private void generarReporte(ModeloAjusteInventario ajuste) {
        GeneradorReporteProducto reportes = new GeneradorReporteProducto(instancias);
        reportes.verAjusteInventario(ajuste.getDocumento());

        if (instancias.getConfiguraciones().isProductosDetallados() && ajuste.esEntrada()) {
            reportes.verIngresoDetalle(ajuste.getDocumento());
        }
    }

    private void eliminarRegistrosTablas() {
        while (tblProductos.getRowCount() > 0) {
            modeloTablaProductos.removeRow(0);
        }

        while (tblDetalle.getRowCount() > 0) {
            modeloPro1.removeRow(0);
        }
    }

    private String obtenerValorTabla(int row, int col) {
        Object value = tblProductos.getValueAt(row, col);
        return value != null ? value.toString() : "";
    }

    private List<DetalleProducto> generarDetallesProductos() {
        UtilidadesDetalleProducto utilidadesDetalleProducto = new UtilidadesDetalleProducto(tblDetalle);
        return utilidadesDetalleProducto.generarDetallesProductos(EstadosDetalleProducto.DISPONIBLE.getNombre());
    }

    public void eliminarRegistros(String codigo) {
        for (int i = tblDetalle.getRowCount() - 1; i >= 0; i--) {
            if (tblDetalle.getValueAt(i, 0).equals(codigo)) {
                modeloPro1.removeRow(i);
            }
        }

        for (int i = 0; i < tblProductos.getRowCount(); i++) {
            if (tblProductos.getValueAt(i, 15).equals(codigo)) {
                modeloTablaProductos.removeRow(i);
            }
        }
    }

    public void calcularFila(int fila) {
        ModeloProducto nodo = daoProducto.obtenerDatosProducto(tblProductos.getValueAt(fila, 15).toString(), Bodegas.predeterminada());

        BigDecimal valor = big.getMoneda(tblProductos.getValueAt(fila, 2).toString());
        BigDecimal cantidad = Utilidades.convertirBigDecimal(obtenerValorTabla(fila, 3));
        BigDecimal subtotal = valor.multiply(cantidad);

        tblProductos.setValueAt(big.setMoneda(subtotal), fila, 4);
        tblProductos.setValueAt("0", fila, 5);
        tblProductos.setValueAt(big.setMoneda(BigDecimal.ZERO), fila, 6);
        tblProductos.setValueAt("0", fila, 17);
        tblProductos.setValueAt(big.setMoneda(BigDecimal.ZERO), fila, 18);
        tblProductos.setValueAt(big.setMoneda(subtotal), fila, 7);

        tblProductos.setValueAt(big.setMoneda(valor), fila, 2);
        tblProductos.setValueAt(cantidad, fila, 3);

        int numeroPlu = Integer.parseInt(tblProductos.getValueAt(fila, 9).toString());
        ResultadoPluProducto resultadoPluProducto = daoProducto.obtenerDatosPluProducto(nodo, numeroPlu);
        BigDecimal cantidadPlu = resultadoPluProducto.getCantidadPlu();
        tblProductos.setValueAt(cantidad.multiply(cantidadPlu), fila, 10);

        BigDecimal inventarioActual = Utilidades.convertirBigDecimal(obtenerValorTabla(fila, 12));
        BigDecimal cantidadMovimiento = Utilidades.convertirBigDecimal(obtenerValorTabla(fila, 10));
        BigDecimal inventarioTotal = cmbTipoAjuste.getSelectedIndex() == 0
                ? inventarioActual.add(cantidadMovimiento)
                : inventarioActual.subtract(cantidadMovimiento);

        tblProductos.setValueAt(Utilidades.formatearCantidadVista(inventarioTotal), fila, 13);

        cargarTotales();
        guardarMovimientosPrecargados();
    }

    private void actualizarColumnasTabla() {
        if (instancias.getConfiguraciones().isProductosDetallados() && cmbTipoAjuste.getSelectedIndex() == 1) {
            tblProductos.getColumnModel().getColumn(8).setMinWidth(0);
            tblProductos.getColumnModel().getColumn(8).setPreferredWidth(0);
            tblProductos.getColumnModel().getColumn(8).setMaxWidth(0);
            tblProductos.getColumnModel().getColumn(11).setMinWidth(150);
            tblProductos.getColumnModel().getColumn(11).setPreferredWidth(200);
            tblProductos.getColumnModel().getColumn(11).setMaxWidth(230);
        } else {
            tblProductos.getColumnModel().getColumn(8).setMinWidth(150);
            tblProductos.getColumnModel().getColumn(8).setPreferredWidth(200);
            tblProductos.getColumnModel().getColumn(8).setMaxWidth(230);
            tblProductos.getColumnModel().getColumn(11).setMinWidth(0);
            tblProductos.getColumnModel().getColumn(11).setPreferredWidth(0);
            tblProductos.getColumnModel().getColumn(11).setMaxWidth(0);
        }
    }

    public void cargarProductosPrecargados() {
        String tipoDocumento = TipoDocumento.AJUSTE_ENTRADA.getValor();
        if (cmbTipoAjuste.getSelectedIndex() == 1) {
            tipoDocumento = TipoDocumento.AJUSTE_SALIDA.getValor();
        }

        List<DetalleProducto> detalles = daoDetalleProducto.obtenerDetalleProductosPrecargados(tipoDocumento);
        for (DetalleProducto detalle : detalles) {
            String fechaFormateada = detalle.getFechaVencimiento() != null
                    ? metodos.fecha(detalle.getFechaVencimiento().toString()) : "";
            modeloPro1.addRow(new Object[]{
                detalle.getProducto(),
                detalle.getImei(),
                detalle.getLote(),
                fechaFormateada,
                detalle.getTemperatura(),
                detalle.getCantidad(),
                detalle.getDescripcion(),
                detalle.getColor(),
                detalle.getTalla()
            });
        }

        Object[][] mat = instancias.getSql().getProductosPrecompra(tipoDocumento, instancias.getUsuario());

        for (Object[] reg : mat) {
            String codigoProducto = reg[0].toString();
            int numeroPlu = Integer.parseInt(reg[3].toString());
            cargarProducto(codigoProducto, Utilidades.convertirBigDecimal(reg[4].toString()), numeroPlu, "Check-seguridad", "", "", "", "", "", "");

            tblProductos.setValueAt(big.setMoneda(big.getBigDecimal(reg[5])), tblProductos.getRowCount() - 1, 2);
            tblProductos.setValueAt(reg[8], tblProductos.getRowCount() - 1, 14);

            String observaciones = reg[9].toString();
            if (cmbTipoAjuste.getSelectedIndex() == 1) {
                tblProductos.setValueAt(observaciones, tblProductos.getRowCount() - 1, 11);
            }
            tblProductos.setValueAt(observaciones, tblProductos.getRowCount() - 1, 8);

            KeyEvent x = new KeyEvent(this, WIDTH, WIDTH, WIDTH, KeyEvent.VK_ENTER);
            tblProductosKeyReleased(x);
        }
    }

    private void guardarMovimientosPrecargados() {
        String tipoDocumento = cmbTipoAjuste.getSelectedIndex() == 0
                ? TipoDocumento.AJUSTE_ENTRADA.getValor()
                : TipoDocumento.AJUSTE_SALIDA.getValor();
        guardarPreAjustes(tipoDocumento);
        guardarPreAjustesDetalle(tipoDocumento);
    }

    public void guardarPreAjustes(String tipoDocumento) {
        boolean noPuedaGuardar = false;
        while (!noPuedaGuardar) {
            noPuedaGuardar = instancias.getSql().eliminarPrecompra(tipoDocumento, instancias.getUsuario());
        }

        for (int i = 0; i < tblProductos.getRowCount(); i++) {
            String observaciones = cmbTipoAjuste.getSelectedIndex() == 0 ? obtenerValorTabla(i, 8) : obtenerValorTabla(i, 11);

            Object vectCompra[] = {
                tipoDocumento, tblProductos.getValueAt(i, 15), big.getMoneda((String) tblProductos.getValueAt(i, 2)), tblProductos.getValueAt(i, 3), "0",
                big.getMoneda((String) tblProductos.getValueAt(i, 7)), big.getMoneda((String) tblProductos.getValueAt(i, 6)),
                big.getMoneda((String) tblProductos.getValueAt(i, 4)), tblProductos.getValueAt(i, 5), tblProductos.getValueAt(i, 1),
                tblProductos.getValueAt(i, 9) + "", tblProductos.getValueAt(i, 10), big.getMoneda((String) tblProductos.getValueAt(i, 2)),
                tblProductos.getValueAt(i, 14).toString(), "0", "0", instancias.getUsuario(), observaciones
            };

            ndCompra nodoComp = metodos.llenarCompra(vectCompra);
            if (!instancias.getSql().agregarPrecompra(nodoComp)) {
                ControladorAlertas.alertFail("Hubo un problema al guardar la precompra");
            }
        }
    }

    public void guardarPreAjustesDetalle(String tipoDocumento) {
        while (!instancias.getSql().eliminarPrecompraDetalle(tipoDocumento)) {
        }

        List<DetalleProducto> detalles = new ArrayList<>();
        for (int i = 0; i < tblDetalle.getRowCount(); i++) {
            detalles.add(construirDetalleDesdeFilaTabla(i));
        }

        if (!daoDetalleProducto.guardarListaDetallesPrecargados(tipoDocumento, detalles)) {
            ControladorAlertas.alertFail("Error al guardar detalle del ajuste");
        }
    }

    private DetalleProducto construirDetalleDesdeFilaTabla(int fila) {
        String producto = tblDetalle.getValueAt(fila, 0).toString();
        String imei = tblDetalle.getValueAt(fila, 1).toString();
        String lote = tblDetalle.getValueAt(fila, 2).toString();
        String temperatura = tblDetalle.getValueAt(fila, 4).toString();
        String descripcion = tblDetalle.getValueAt(fila, 6).toString();
        String color = tblDetalle.getValueAt(fila, 7).toString();
        String talla = tblDetalle.getValueAt(fila, 8).toString();

        BigDecimal cantidad = Utilidades.convertirBigDecimal(tblDetalle.getValueAt(fila, 5).toString());
        if (cantidad.compareTo(BigDecimal.ZERO) <= 0) {
            cantidad = BigDecimal.ONE;
        }

        String fecha = tblDetalle.getValueAt(fila, 3).toString();
        if (fecha.isEmpty()) {
            fecha = metodosGenerales.fecha();
        }

        return new DetalleProducto(
                null, producto, descripcion, imei, lote, color, talla,
                LocalDate.parse(metodos.fechaConsulta(fecha)), temperatura, null, null, cantidad, null
        );
    }

    private boolean esSalida() {
        return cmbTipoAjuste.getSelectedIndex() == 1;
    }

    private boolean esFilaSerialOImei(int fila) {
        if (obtenerValorTabla(fila, 14).isEmpty()) {
            return false;
        }
        ModeloProducto producto = daoProducto.buscarPorCodigo(obtenerValorTabla(fila, 15));
        return producto.getTipoProducto() != null && Enums.DetalleTipoProducto.esSerialOImei(producto.getTipoProducto());
    }

    private boolean cantidadDetalleEditable(int fila) {
        return esSalida() && !obtenerValorTabla(fila, 14).isEmpty() && !esFilaSerialOImei(fila);
    }

    @Override
    public BigDecimal cantidadCargadaDetalle(String idDetalle) {
        BigDecimal total = BigDecimal.ZERO;
        for (int i = 0; i < tblProductos.getRowCount(); i++) {
            if (idDetalle.equals(obtenerValorTabla(i, 14))) {
                total = total.add(Utilidades.convertirBigDecimal(obtenerValorTabla(i, 3)));
            }
        }
        return total;
    }

    private boolean combinarDetalleExistente(String idDetalle, BigDecimal cantidad) {
        for (int i = 0; i < tblProductos.getRowCount(); i++) {
            if (!idDetalle.equals(obtenerValorTabla(i, 14))) {
                continue;
            }

            BigDecimal cantidadActual = Utilidades.convertirBigDecimal(obtenerValorTabla(i, 3));
            BigDecimal cantidadFinal = cantidadActual.add(cantidad);
            BigDecimal disponible = daoDetalleProducto.cantidadDisponible(idDetalle);
            if (cantidadFinal.compareTo(disponible) > 0) {
                ControladorAlertas.alert("No hay existencias suficientes de este detalle. Disponible: "
                        + Utilidades.formatearCantidadVista(disponible) + ", ya cargado: " + Utilidades.formatearCantidadVista(cantidadActual));
                return true;
            }

            validandoCantidadDetalle = true;
            try {
                tblProductos.setValueAt(Utilidades.formatearCantidadVista(cantidadFinal), i, 3);
            } finally {
                validandoCantidadDetalle = false;
            }
            calcularFila(i);
            limpiarCampoCodigo();
            tblProductos.setColumnSelectionInterval(0, 0);
            tblProductos.setRowSelectionInterval(i, i);
            txtCodigoProducto.requestFocus();
            return true;
        }
        return false;
    }

    private void validarCantidadDetalleEditada(javax.swing.event.TableModelEvent evento) {
        if (validandoCantidadDetalle || !esSalida() || evento.getType() != javax.swing.event.TableModelEvent.UPDATE
                || evento.getColumn() != 3 || !tblProductos.isEditing() || tblProductos.getEditingColumn() != 3) {
            return;
        }

        int fila = evento.getFirstRow();
        String idDetalle = fila < 0 ? "" : obtenerValorTabla(fila, 14);
        if (idDetalle.isEmpty()) {
            return;
        }

        BigDecimal cantidad = Utilidades.convertirBigDecimal(obtenerValorTabla(fila, 3));
        String correccion = null;
        String mensaje = null;
        if (esFilaSerialOImei(fila)) {
            if (cantidad.compareTo(BigDecimal.ONE) != 0) {
                correccion = "1";
                mensaje = "La cantidad de un producto con IMEI o serial siempre es 1";
            }
        } else {
            BigDecimal disponible = daoDetalleProducto.cantidadDisponible(idDetalle);
            if (cantidad.compareTo(disponible) > 0) {
                correccion = Utilidades.formatearCantidadVista(disponible);
                mensaje = "No hay existencias suficientes de este detalle. Disponible: " + correccion;
            }
        }

        if (correccion == null) {
            return;
        }

        validandoCantidadDetalle = true;
        try {
            modeloTablaProductos.setValueAt(correccion, fila, 3);
        } finally {
            validandoCantidadDetalle = false;
        }
        final String aviso = mensaje;
        SwingUtilities.invokeLater(() -> ControladorAlertas.alert(aviso));
    }

    private void eliminarProductoDetalladoExistente(String idProd) {
        for (int i = 0; i < tblProductos.getRowCount(); i++) {
            String idProducto = obtenerValorTabla(i, 14);
            if (!idProducto.isEmpty() && idProducto.equals(idProd)) {
                modeloTablaProductos.removeRow(i);
                break;
            }
        }
    }

    private boolean combinarConFilaExistente(ModeloProducto nodo, int plu, BigDecimal cantidad) {
        for (int i = 0; i < tblProductos.getRowCount(); i++) {
            boolean mismoProducto = nodo.getIdSistema().equals(tblProductos.getValueAt(i, 15).toString());
            boolean mismoPlu = plu == Integer.parseInt(tblProductos.getValueAt(i, 9).toString());
            if (!mismoProducto || !mismoPlu) {
                continue;
            }

            BigDecimal cantidadActual = Utilidades.convertirBigDecimal(tblProductos.getValueAt(i, 3).toString());
            BigDecimal cantidadFinal = cantidadActual.add(cantidad);
            tblProductos.setValueAt(Utilidades.formatearCantidadVista(cantidadFinal), i, 3);

            calcularFila(i);
            limpiarCampoCodigo();
            tblProductos.setColumnSelectionInterval(0, 0);
            tblProductos.setRowSelectionInterval(i, i);
            txtCodigoProducto.requestFocus();
            return true;
        }

        return false;
    }

    private void limpiarCampoCodigo() {
        txtCodigoProducto.setText("");
        txtCantidad.setText(DatosMaestra.getCantidadEstablecidaAlCargar());
    }

    public void cargarProducto(String codigo, BigDecimal cantidad, int pluProducto, String imei, String lote, String idProd, String talla, String color,
            String temp, String fechaVence) {

        tblProductos.removeEditor();
        if (esSalida() && !idProd.isEmpty() && imei.isEmpty() && combinarDetalleExistente(idProd, cantidad)) {
            return;
        }
        eliminarProductoDetalladoExistente(idProd);

        ModeloProducto nodo = daoProducto.buscarPorCodigo(codigo);

        if (nodo.getCodigo() == null || nodo.getCodigo().isEmpty()) {
            ventanaProductos(codigo);
            return;
        }

        if (instancias.getSql().getProdActivo(nodo.getCodigo())) {
            ControladorAlertas.alertFail("Este producto esta inactivo");
            lbProducto.requestFocus();
            return;
        }

        String tipo = Enums.DetalleTipoProducto.obtenerTipoProducto(nodo.getTipoProducto());

        if (DatosMaestra.isCombinarProductos() && nodo.getUsuario().equals(TipoProducto.GENERICO.getValue())
                && tipo.isEmpty() && combinarConFilaExistente(nodo, pluProducto, cantidad)) {
            return;
        }

        String tipoMov, tipoDocumento;
        if (cmbTipoAjuste.getSelectedIndex() == 0) {
            tipoMov = "Entrada";
            tipoDocumento = TipoDocumento.AJUSTE_ENTRADA.getValor();
        } else {
            tipoMov = "Salida";
            tipoDocumento = TipoDocumento.AJUSTE_SALIDA.getValor();
        }

        boolean yaTieneInformacion = !imei.isEmpty() || !lote.isEmpty() || !talla.isEmpty() || !color.isEmpty() || !temp.isEmpty() || !fechaVence.isEmpty();

        if (!tipo.equals("") && idProd.equals("") && !yaTieneInformacion) {
            VistaMovimientoDetalleProducto compraDetallada = new VistaMovimientoDetalleProducto(null, true, nodo, null, tipoMov, tipoDocumento, BigDecimal.ZERO);
            compraDetallada.setLocationRelativeTo(null);
            compraDetallada.setVisible(true);
            txtCodigoProducto.setText("");
        } else {
            if (this.plu) {
                this.plu = false;
                if (daoProducto.productoConPlu(nodo)) {
                    VistaSeleccionarPLU pluu = new VistaSeleccionarPLU(null, true, "bdProductos");
                    pluu.setInstancias(instancias, nodo.getCodigo());
                    pluu.setOpc("ajuste");
                    pluu.setVisible(true);
                    return;
                }
            }

            if (imei.equals("Check-seguridad")) {
                imei = "";
            }

            ResultadoPluProducto resultadoPluProducto = daoProducto.obtenerDatosPluProducto(nodo, pluProducto);
            BigDecimal cantidadPlu = resultadoPluProducto.getCantidadPlu();
            String descripcion = resultadoPluProducto.getDescripcion();
            String codigoProducto = resultadoPluProducto.getCodigoLista();

            BigDecimal cantidadFisicoInventarioActual = resultadoPluProducto.getCantidadFisicoInventarioActual();
            BigDecimal res = BigDecimal.ONE;
            if (cmbTipoAjuste.getSelectedIndex() == 0) {
                res = cantidadFisicoInventarioActual.add(cantidad);
            } else {
                res = cantidadFisicoInventarioActual.subtract(cantidad);
            }

            BigDecimal ponderado = BigDecimal.ZERO;
            try {
                UltimoPonderado ultimoPonderado = servicioActualizacionPonderado.obtenerUltimoPonderado(nodo.getIdSistema());
                ponderado = ultimoPonderado.getNuevoPonderado();
            } catch (SQLException ex) {
                Logger.getLogger(VistaInventarioInicial.class.getName()).log(Level.SEVERE, null, ex);
            }

            BigDecimal subtotal = ponderado.multiply(cantidad);

            String detalle = describirDetalle(tipo, imei, lote, talla, color, temp, fechaVence);
            if (detalle.isEmpty() && !tipo.isEmpty()) {
                detalle = resumirDetalleRegistrado(nodo.getIdSistema(), tipo);
            }

            modeloTablaProductos.addRow(new Object[]{
                codigoProducto,
                descripcion,
                big.setMoneda(ponderado),
                Utilidades.formatearCantidadVista(cantidad),
                big.setMoneda(subtotal),
                "0",
                big.setMoneda(BigDecimal.ZERO),
                big.setMoneda(subtotal),
                "",
                pluProducto,
                cantidadPlu,
                detalle,
                Utilidades.formatearCantidadVista(cantidadFisicoInventarioActual),
                Utilidades.formatearCantidadVista(res),
                idProd,
                nodo.getIdSistema(),
                big.setMoneda(ponderado),
                "0",
                big.setMoneda(BigDecimal.ZERO)
            });

            limpiarCampoCodigo();
            marcarFocoTabla(tipo.isEmpty() || (esSalida() && !Enums.DetalleTipoProducto.esSerialOImei(tipo)));
        }
    }

    private String describirDetalle(String tipo, String imei, String lote, String talla, String color, String temp, String fechaVence) {
        return DescripcionDetalle.describir(tipo, imei, lote, talla, color, temp, fechaVence);
    }

    private String resumirDetalleRegistrado(String idProducto, String tipo) {
        boolean unitario = Enums.DetalleTipoProducto.esSerialOImei(tipo);
        List<String> resumen = new ArrayList<>();
        for (int i = 0; i < tblDetalle.getRowCount(); i++) {
            if (!String.valueOf(tblDetalle.getValueAt(i, 0)).equals(idProducto)) {
                continue;
            }

            String descripcion = describirDetalle(tipo, valorDetalle(i, 1), valorDetalle(i, 2), valorDetalle(i, 8),
                    valorDetalle(i, 7), valorDetalle(i, 4), valorDetalle(i, 3));
            if (descripcion.isEmpty()) {
                continue;
            }

            if (!unitario) {
                BigDecimal cantidad = Utilidades.convertirBigDecimal(valorDetalle(i, 5));
                descripcion = descripcion + " (" + Utilidades.formatearCantidadVista(cantidad) + ")";
            }
            resumen.add(descripcion);
        }
        return String.join(" | ", resumen);
    }

    private String valorDetalle(int fila, int columna) {
        Object valor = tblDetalle.getValueAt(fila, columna);
        return valor == null ? "" : valor.toString();
    }

    private boolean existeProductoDetalle(String codigoProducto, int filaSeleccionada) {
        for (int i = 0; i < tblDetalle.getRowCount(); i++) {
            String producto = tblDetalle.getValueAt(i, 0).toString();
            if (producto.equals(codigoProducto)) {
                return true;
            }
        }

        return esFilaProductoDetallado(filaSeleccionada);
    }

    private void marcarFocoTabla(boolean cantidadEditable) {
        final int ultimaFila = tblProductos.getRowCount() - 1;
        if (ultimaFila < 0) {
            return;
        }

        boolean focoEnValor = DatosMaestra.getFocoDespuesDeCargarProducto().equals("Valor");
        if (DatosMaestra.isUsarLector() || (!focoEnValor && !cantidadEditable)) {
            tblProductos.setRowSelectionInterval(ultimaFila, ultimaFila);
            txtCodigoProducto.requestFocus();
        } else {
            int columna = focoEnValor ? 2 : 3;
            tblProductos.setColumnSelectionInterval(columna, columna);
            tblProductos.setRowSelectionInterval(ultimaFila, ultimaFila);
            tblProductos.editCellAt(ultimaFila, columna);
            tblProductos.transferFocus();
        }

        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                tblProductos.scrollRectToVisible(tblProductos.getCellRect(ultimaFila, 0, true));

                JScrollPane scrollPane = (JScrollPane) SwingUtilities.getAncestorOfClass(JScrollPane.class, tblProductos);
                if (scrollPane != null) {
                    JScrollBar barraVertical = scrollPane.getVerticalScrollBar();
                    barraVertical.setValue(barraVertical.getMaximum());
                }
            }
        });
    }

    public void cargarDetallado(String prod, String imei, String lote, String fechaVence, String temp,
            BigDecimal cantidad, String nombre, String color, String talla) {
        modeloPro1.addRow(new Object[]{prod, imei, lote, fechaVence, temp, cantidad, nombre, color, talla});
    }

    public void ventanaProductos(String codigo) {
        VistaBuscadorProductos buscar = new VistaBuscadorProductos(null, true, false, "");
        buscar.setOpc("ajuste");
        buscar.setLocationRelativeTo(null);
        instancias.setBusProductos(buscar);
        instancias.setCampoActual(txtCodigoProducto);
        txtCodigoProducto.requestFocus();
        buscar.noEncontrado(codigo.replace("'", "//"));
        buscar.show();
    }

    public void cargarTotales() {
        BigDecimal total = big.getBigDecimal("0");
        BigDecimal cantidad = big.getBigDecimal("0");

        for (int i = 0; i < tblProductos.getRowCount(); i++) {
            total = total.add(big.getMoneda(String.valueOf(tblProductos.getValueAt(i, 7))));
            cantidad = cantidad.add(big.getMoneda(String.valueOf(tblProductos.getValueAt(i, 3).toString().replace(".", ","))));
        }

        this.cantidadTotal = cantidad + "";
        txtValor.setText(big.setMoneda(total));
    }

    public void setDatosEmpresa(String datos) {
        //lbInfoEmpresa.setText(metodosGenerales.convertToMultiline("Aqui va la\ninformacion \nde la \nempresa"));
        datosEmpresa = datos;
    }

    public void cargarProductos(Object[][] productos) {
        String cantEstablecida = txtCantidad.getText();
        for (Object[] producto : productos) {
            String codigo = producto[0].toString();
            String cantidad = producto[1].toString();
            if (cantidad.equals("0")) {
                cantidad = cantEstablecida;
            }

            this.plu = true;
            cargarProducto(codigo, Utilidades.convertirBigDecimal(cantidad), 1, "", "", "", "", "", "", "");
            calcularFila(tblProductos.getRowCount() - 1);
        }
    }

    public void ajustesExterno(Object[][] productos) {
        cmbTipoAjuste.setSelectedIndex(1);

        for (Object[] prod : productos) {
            cargarProducto(prod[0].toString(), Utilidades.convertirBigDecimal(prod[1].toString()), 1, "", "", "", "", "", "", "");
        }

        int xyz = tblProductos.getRowCount();
        tblProductos.removeEditor();

        if (xyz > 0) {
            for (int i = 0; i < xyz; i++) {
                tblProductos.setColumnSelectionInterval(0, 0);
                tblProductos.setRowSelectionInterval(i, i);
                KeyEvent x = new KeyEvent(this, WIDTH, WIDTH, WIDTH, KeyEvent.VK_ENTER);
                tblProductosKeyReleased(x);
            }
        }

        saltarPasos = true;
        btnGuardarActionPerformed(null);
    }


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private Vista.Estilos.Componentes.BotonAccion btnBusProd;
    private Vista.Estilos.Componentes.BotonAccion btnGuardar;
    private Vista.Estilos.Componentes.BotonAccion btnLimpiar;
    private Vista.Estilos.Componentes.CampoLista cmbTipoAjuste;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPopupMenu jPopupMenu1;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane3;
    private Vista.Estilos.Componentes.Etiqueta lbCantProductos;
    private Vista.Estilos.Componentes.Etiqueta lbCantUnidades;
    private Vista.Estilos.Componentes.Etiqueta lbNit3;
    private Vista.Estilos.Componentes.Etiqueta lbNit4;
    private Vista.Estilos.Componentes.Etiqueta lbNit5;
    private Vista.Estilos.Componentes.Etiqueta lbNit6;
    private Vista.Estilos.Componentes.Etiqueta lbNoFactura;
    private Vista.Estilos.Componentes.Etiqueta lbProducto;
    private Vista.Estilos.Componentes.Etiqueta lbProducto1;
    private Vista.Estilos.Componentes.Etiqueta lbProductos;
    private Vista.Estilos.Componentes.Etiqueta lbUnidades;
    private Vista.Estilos.Componentes.PanelTarjeta pnlBotones;
    private javax.swing.JPanel pnlFormulario;
    private javax.swing.JPanel pnlInvisible;
    private Vista.Estilos.Componentes.PanelTarjeta pnlTotales;
    private javax.swing.JMenuItem popBorrar;
    private javax.swing.JScrollPane scrFormulario;
    private Vista.Estilos.Componentes.TablaEstilo tblDetalle;
    private Vista.Estilos.Componentes.TablaEstilo tblProductos;
    private Vista.Estilos.Componentes.CampoTexto txtCantidad;
    private Vista.Estilos.Componentes.CampoTexto txtCodigoProducto;
    private Vista.Estilos.Componentes.Etiqueta txtFecha;
    private Vista.Estilos.Componentes.CampoTexto txtValor;
    // End of variables declaration//GEN-END:variables
}
