package Vista.Productos;

import Vista.Buscadores.BuscadoresCatalogo;
import Vista.Buscadores.VistaBuscadorCatalogo;

import Controlador.Alertas.ControladorAlertas;

import Modelo.Productos.ModeloListaPrecio;
import Utilidades.Contactos.Bodegas;

import Dao.Productos.DaoProducto;

import Enums.TipoProducto;
import Modelo.Inventario.UltimoPonderado;
import Modelo.Productos.LineaCosteoDiseno;
import Utilidades.Utilidades;
import Dao.Productos.DaoDiseno;
import Impresiones.ImpresionesArmado.GeneradorReporteArmado;
import Modelo.Productos.LineaArmado;
import Modelo.Productos.ModeloArmado;
import Procesos.Inventario.Servicio.ServicioActualizacionPonderado;
import Procesos.Inventario.Servicio.ServicioArmado;
import Procesos.Inventario.Servicio.ServicioModificacionDiseno;
import Utilidades.DatosMaestra;
import clases.Instancias;
import Modelo.Productos.ModeloProducto;
import clases.big;
import clases.metodosGenerales;
import Vista.Restaurante.VistaProductosCambio;
import java.awt.Dimension;
import java.awt.Event;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.swing.JComponent;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;
import javax.swing.table.DefaultTableModel;

public class VistaDiseno extends javax.swing.JInternalFrame {

    private final DaoProducto daoProducto = new DaoProducto();

    private final ServicioActualizacionPonderado servicioActualizacionPonderado = new ServicioActualizacionPonderado();
    private final ServicioArmado servicioArmado = new ServicioArmado();

    private static final int TAB_DISENO = 0;
    private static final int TAB_ARMADO = 1;

    private String idSistemaArmado = "";

    String simbolo;
    DefaultTableModel modeloPro;
    metodosGenerales metodos = new metodosGenerales();
    Instancias instancias;
    Object[][] grupos;

    private JComponent Barra = ((javax.swing.plaf.basic.BasicInternalFrameUI) getUI()).getNorthPane();
    private boolean plu = false;

    public boolean isPlu() {
        return plu;
    }

    public void setPlu(boolean plu) {
        this.plu = plu;
    }

    public VistaDiseno() {
        initComponents();
        Vista.Estilos.TotalEnLetras.aplicar(txtCostoTotal);
        modeloPro = (DefaultTableModel) tblProductos.getModel();

        Barra = ((javax.swing.plaf.basic.BasicInternalFrameUI) getUI()).getNorthPane();
        Barra.setSize(0, 0);
        Barra.setPreferredSize(new Dimension(0, 0));
        setBorder(null);
        repaint();

        btnBusProd.setEnabled(false);
        txtCodProducto.setEnabled(false);
        txtCantidadDiseno.setText(DatosMaestra.getCantidadEstablecidaAlCargar());
        txtCantidadArmado.setText(DatosMaestra.getCantidadEstablecidaAlCargar());

        instancias = Instancias.getInstancias();
        actualizarGrupos();

        simbolo = instancias.getSimbolo();

        configurarColumnasCosteo(tblProductos);
        configurarColumnasCosteo(tblProductosArmado);

        chkManejarInventario.setText(
                "<html>"
                + "Este diseño no maneja inventario propio. Al momento de <br>"
                + "realizar la factura, el sistema descontará automáticamente <br>"
                + "del inventario las cantidades correspondientes a cada uno <br>"
                + "de los productos que componen el diseño."
                + "</html>"
        );

        pnlDisenoProducto.registerKeyboardAction(accion("guardar"), "guardar", KeyStroke.getKeyStroke(KeyEvent.VK_G, Event.CTRL_MASK), JComponent.WHEN_IN_FOCUSED_WINDOW);
        pnlDisenoProducto.registerKeyboardAction(accion("limpiar"), "limpiar", KeyStroke.getKeyStroke(KeyEvent.VK_L, Event.CTRL_MASK), JComponent.WHEN_IN_FOCUSED_WINDOW);
        pnlDisenoProducto.registerKeyboardAction(accion("productos"), "productos", KeyStroke.getKeyStroke(KeyEvent.VK_P, Event.CTRL_MASK), JComponent.WHEN_IN_FOCUSED_WINDOW);
        pnlDisenoProducto.registerKeyboardAction(accion("modificar"), "modificar", KeyStroke.getKeyStroke(KeyEvent.VK_M, Event.CTRL_MASK), JComponent.WHEN_IN_FOCUSED_WINDOW);

        iniciarArmado();
        configurarPermisos();

        tabContenedor.addChangeListener(new ChangeListener() {
            @Override
            public void stateChanged(ChangeEvent e) {
                actualizarTitulo();
            }
        });
    }

    private void iniciarArmado() {
        txtIdSistema.setVisible(false);
        tblProductosArmado.setComponentPopupMenu(jPopupMenu1);

        pnlArmadoProducto.registerKeyboardAction(accionArmado("guardar"), "guardarArmado", KeyStroke.getKeyStroke(KeyEvent.VK_G, Event.CTRL_MASK), JComponent.WHEN_IN_FOCUSED_WINDOW);
        pnlArmadoProducto.registerKeyboardAction(accionArmado("limpiar"), "limpiarArmado", KeyStroke.getKeyStroke(KeyEvent.VK_L, Event.CTRL_MASK), JComponent.WHEN_IN_FOCUSED_WINDOW);
        pnlArmadoProducto.registerKeyboardAction(accionArmado("productos"), "productosArmado", KeyStroke.getKeyStroke(KeyEvent.VK_P, Event.CTRL_MASK), JComponent.WHEN_IN_FOCUSED_WINDOW);
        
        limpiarArmado();
    }

    private void configurarPermisos() {
        boolean puedeDisenar = instancias.getUsuarioLog().isDisenos();
        boolean puedeArmar = instancias.getUsuarioLog().isArmados();

        tabContenedor.setEnabledAt(TAB_DISENO, puedeDisenar);
        tabContenedor.setEnabledAt(TAB_ARMADO, puedeArmar);

        if (!puedeDisenar && puedeArmar) {
            tabContenedor.setSelectedIndex(TAB_ARMADO);
        }
    }

    public void seleccionarPestanaArmado() {
        seleccionarPestana(TAB_ARMADO);
    }

    public void seleccionarPestanaDiseno() {
        seleccionarPestana(TAB_DISENO);
    }

    private void seleccionarPestana(int indice) {
        if (!tabContenedor.isEnabledAt(indice)) {
            ControladorAlertas.alert("No tiene permisos para esta función");
            return;
        }

        tabContenedor.setSelectedIndex(indice);
        actualizarTitulo();
    }

    private void actualizarTitulo() {
        if (instancias == null || instancias.getMenu() == null) {
            return;
        }

        if (tabContenedor.getSelectedIndex() == TAB_ARMADO) {
            instancias.getMenu().cambiarTitulo("ARMADO DE PRODUCTO DISEÑADO");
        } else {
            instancias.getMenu().cambiarTitulo("DISEÑO DE PRODUCTO");
        }
    }

    private ActionListener accionArmado(final String opc) {
        return new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                switch (opc) {
                    case "limpiar":
                        if (btnNuevo1.isEnabled() && btnNuevo1.isVisible()) {
                            btnNuevo1ActionPerformed(null);
                        }
                        break;
                    case "guardar":
                        if (btnGuardar1.isEnabled() && btnGuardar1.isVisible()) {
                            btnGuardar1ActionPerformed(null);
                        }
                        break;
                    case "productos":
                        if (btnBusProd3.isEnabled() && btnBusProd3.isVisible()) {
                            btnBusProd3ActionPerformed(null);
                        }
                        break;
                }
            }
        };
    }

    private ActionListener accion(final String opc) {
        ActionListener a = new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                switch (opc) {
                    case "guardar":
                        if ((btnGuardar.isEnabled()) && (btnGuardar.isVisible())) {
                            btnGuardarActionPerformed(null);
                        }
                        break;
                    case "productos":
                        if ((btnBusProd.isEnabled()) && (btnBusProd.isVisible())) {
                            btnBusProdActionPerformed(null);
                        }
                        break;

                    case "modificar":
                        if ((btnActualizar.isEnabled()) && (btnActualizar.isVisible())) {
                            btnActualizarActionPerformed(null);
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
        buttonGroup1 = new javax.swing.ButtonGroup();
        jPanel2 = new javax.swing.JPanel();
        tabContenedor = new javax.swing.JTabbedPane();
        scrFormulario = new javax.swing.JScrollPane();
        pnlDisenoProducto = new javax.swing.JPanel();
        scrProductos = new javax.swing.JScrollPane();
        tblProductos = new Vista.Estilos.Componentes.TablaEstilo();
        lbNit7 = new Vista.Estilos.Componentes.Etiqueta();
        txtCostoTotal = new Vista.Estilos.Componentes.CampoTexto();
        pnlInformacionDiseno = new Vista.Estilos.Componentes.PanelTarjeta();
        lbNit = new Vista.Estilos.Componentes.Etiqueta();
        txtCodigo = new Vista.Estilos.Componentes.CampoTexto();
        btnBusProd1 = new Vista.Estilos.Componentes.BotonAccion();
        lbRazon1 = new Vista.Estilos.Componentes.Etiqueta();
        txtInventario = new Vista.Estilos.Componentes.CampoTexto();
        lbRazon = new Vista.Estilos.Componentes.Etiqueta();
        txtDescripcion = new Vista.Estilos.Componentes.CampoTexto();
        chkManejarInventario = new javax.swing.JCheckBox();
        lbCupo1 = new Vista.Estilos.Componentes.Etiqueta();
        txtPuntoMinimo = new Vista.Estilos.Componentes.CampoTexto();
        lbTelefono = new Vista.Estilos.Componentes.Etiqueta();
        txtGrupo = new Vista.Estilos.Componentes.CampoLista();
        lbCupo2 = new Vista.Estilos.Componentes.Etiqueta();
        txtMedida = new Vista.Estilos.Componentes.CampoTexto();
        pnlValores = new Vista.Estilos.Componentes.PanelTarjeta();
        lbEmail = new Vista.Estilos.Componentes.Etiqueta();
        lbDepartamento = new Vista.Estilos.Componentes.Etiqueta();
        lbCiudad = new Vista.Estilos.Componentes.Etiqueta();
        txtIva = new Vista.Estilos.Componentes.CampoTexto();
        txtL1 = new Vista.Estilos.Componentes.CampoTexto();
        txtL2 = new Vista.Estilos.Componentes.CampoTexto();
        lbEmail1 = new Vista.Estilos.Componentes.Etiqueta();
        txtImpoconsumo = new Vista.Estilos.Componentes.CampoTexto();
        lbFecha = new Vista.Estilos.Componentes.Etiqueta();
        txtL3 = new Vista.Estilos.Componentes.CampoTexto();
        lbCupo = new Vista.Estilos.Componentes.Etiqueta();
        txtL4 = new Vista.Estilos.Componentes.CampoTexto();
        jPanel1 = new javax.swing.JPanel();
        lbDepartamento4 = new Vista.Estilos.Componentes.Etiqueta();
        txtMaximo = new Vista.Estilos.Componentes.CampoTexto();
        lbDepartamento2 = new Vista.Estilos.Componentes.Etiqueta();
        txtMinima = new Vista.Estilos.Componentes.CampoTexto();
        txtUtilidad1 = new Vista.Estilos.Componentes.CampoTexto();
        txtUtilidad2 = new Vista.Estilos.Componentes.CampoTexto();
        jPanel5 = new javax.swing.JPanel();
        btnActualizar = new Vista.Estilos.Componentes.BotonAccion();
        btnGuardar = new Vista.Estilos.Componentes.BotonAccion();
        btnNuevo = new Vista.Estilos.Componentes.BotonAccion();
        lbCantidadDiseno = new Vista.Estilos.Componentes.Etiqueta();
        txtCantidadDiseno = new Vista.Estilos.Componentes.CampoTexto();
        lbNit8 = new Vista.Estilos.Componentes.Etiqueta();
        txtCodProducto = new Vista.Estilos.Componentes.CampoTexto();
        btnBusProd = new Vista.Estilos.Componentes.BotonAccion();
        pnlArmadoProducto = new javax.swing.JPanel();
        jPanel3 = new Vista.Estilos.Componentes.PanelTarjeta();
        lbDescripcion = new Vista.Estilos.Componentes.Etiqueta();
        lbCodigo = new Vista.Estilos.Componentes.Etiqueta();
        txtDescripcionArmado = new Vista.Estilos.Componentes.CampoTexto();
        txtCodigoArmado = new Vista.Estilos.Componentes.CampoTexto();
        lbCantidad = new Vista.Estilos.Componentes.Etiqueta();
        spCantidad = new javax.swing.JSpinner();
        txtValor2 = new Vista.Estilos.Componentes.CampoTexto();
        txtValor3 = new Vista.Estilos.Componentes.CampoTexto();
        lbCostoTotal = new Vista.Estilos.Componentes.Etiqueta();
        lbCostoUnidad = new Vista.Estilos.Componentes.Etiqueta();
        jSeparator1 = new javax.swing.JSeparator();
        btnNuevo1 = new Vista.Estilos.Componentes.BotonAccion();
        btnGuardar1 = new Vista.Estilos.Componentes.BotonAccion();
        btnBusProd2 = new Vista.Estilos.Componentes.BotonAccion();
        lbFacturaNo = new Vista.Estilos.Componentes.Etiqueta();
        lbNoFactura = new Vista.Estilos.Componentes.Etiqueta();
        jSeparator2 = new javax.swing.JSeparator();
        scrProductos1 = new javax.swing.JScrollPane();
        tblProductosArmado = new Vista.Estilos.Componentes.TablaEstilo();
        lbCantidadArmado = new Vista.Estilos.Componentes.Etiqueta();
        txtCantidadArmado = new Vista.Estilos.Componentes.CampoTexto();
        txtCodigoProducto = new Vista.Estilos.Componentes.CampoTexto();
        btnBusProd3 = new Vista.Estilos.Componentes.BotonAccion();
        txtIdSistema = new Vista.Estilos.Componentes.CampoTexto();
        lbAgregarProductoDiseno = new Vista.Estilos.Componentes.Etiqueta();

        popBorrar.setFont(new java.awt.Font("Arial", 1, 14)); // NOI18N
        popBorrar.setIcon(new javax.swing.ImageIcon(getClass().getResource("/imagenes/comun/eliminar-cancelar-icono-4935-16.png"))); // NOI18N
        popBorrar.setText("Borrar");
        popBorrar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                popBorrarActionPerformed(evt);
            }
        });
        jPopupMenu1.add(popBorrar);

        setTitle("Diseño");

        jPanel2.setBackground(new java.awt.Color(251, 252, 253));

        pnlDisenoProducto.setBackground(new java.awt.Color(255, 255, 255));

        tblProductos.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Codigo", "Descripción", "Cantidad", "Plu", "Cant2", "Cambio", "Costo ponderado", "Último costo", "Subtotal"
            }
        ) {
            Class[] types = new Class [] {
                java.lang.Object.class, java.lang.Object.class, java.lang.Object.class, java.lang.Object.class, java.lang.Object.class, java.lang.Boolean.class, java.lang.Object.class, java.lang.Object.class, java.lang.Object.class
            };
            boolean[] canEdit = new boolean [] {
                false, false, true, false, false, true, true, true, true
            };

            public Class getColumnClass(int columnIndex) {
                return types [columnIndex];
            }

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tblProductos.setComponentPopupMenu(jPopupMenu1);
        tblProductos.setFont(new java.awt.Font("Arial", 0, 18)); // NOI18N
        tblProductos.setRowHeight(24);
        tblProductos.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        tblProductos.getTableHeader().setReorderingAllowed(false);
        tblProductos.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseReleased(java.awt.event.MouseEvent evt) {
                tblProductosMouseReleased(evt);
            }
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tblProductosMouseClicked(evt);
            }
        });
        tblProductos.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                tblProductosKeyReleased(evt);
            }
        });
        scrProductos.setViewportView(tblProductos);
        if (tblProductos.getColumnModel().getColumnCount() > 0) {
            tblProductos.getColumnModel().getColumn(0).setMinWidth(0);
            tblProductos.getColumnModel().getColumn(0).setPreferredWidth(0);
            tblProductos.getColumnModel().getColumn(0).setMaxWidth(0);
            tblProductos.getColumnModel().getColumn(2).setMinWidth(40);
            tblProductos.getColumnModel().getColumn(2).setPreferredWidth(80);
            tblProductos.getColumnModel().getColumn(2).setMaxWidth(100);
            tblProductos.getColumnModel().getColumn(3).setMinWidth(0);
            tblProductos.getColumnModel().getColumn(3).setPreferredWidth(0);
            tblProductos.getColumnModel().getColumn(3).setMaxWidth(0);
            tblProductos.getColumnModel().getColumn(4).setMinWidth(0);
            tblProductos.getColumnModel().getColumn(4).setPreferredWidth(0);
            tblProductos.getColumnModel().getColumn(4).setMaxWidth(0);
            tblProductos.getColumnModel().getColumn(5).setMinWidth(80);
            tblProductos.getColumnModel().getColumn(5).setPreferredWidth(80);
            tblProductos.getColumnModel().getColumn(5).setMaxWidth(80);
            tblProductos.getColumnModel().getColumn(6).setMinWidth(90);
            tblProductos.getColumnModel().getColumn(6).setPreferredWidth(140);
            tblProductos.getColumnModel().getColumn(6).setMaxWidth(170);
            tblProductos.getColumnModel().getColumn(7).setMinWidth(90);
            tblProductos.getColumnModel().getColumn(7).setPreferredWidth(140);
            tblProductos.getColumnModel().getColumn(7).setMaxWidth(170);
            tblProductos.getColumnModel().getColumn(8).setMinWidth(90);
            tblProductos.getColumnModel().getColumn(8).setPreferredWidth(140);
            tblProductos.getColumnModel().getColumn(8).setMaxWidth(170);
        }

        lbNit7.setText("TOTAL COSTO DISEÑO:");
        lbNit7.setFont(new java.awt.Font("Arial", 1, 20)); // NOI18N

        txtCostoTotal.setEditable(false);
        txtCostoTotal.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        txtCostoTotal.setText("0");
        txtCostoTotal.setFont(new java.awt.Font("Arial", 1, 18)); // NOI18N
        txtCostoTotal.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtCostoTotalActionPerformed(evt);
            }
        });

        lbNit.setText("Código: *");
        lbNit.setFont(new java.awt.Font("Arial", 1, 14)); // NOI18N

        txtCodigo.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        txtCodigo.setName("Codigo"); // NOI18N
        txtCodigo.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusLost(java.awt.event.FocusEvent evt) {
                txtCodigoFocusLost(evt);
            }
        });
        txtCodigo.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyTyped(java.awt.event.KeyEvent evt) {
                txtCodigoKeyTyped(evt);
            }
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtCodigoKeyReleased(evt);
            }
        });

        btnBusProd1.setIcon(new javax.swing.ImageIcon(getClass().getResource("/imagenes/comun/buscar1.png"))); // NOI18N
        btnBusProd1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnBusProd1ActionPerformed(evt);
            }
        });

        lbRazon1.setText("Inventario:");
        lbRazon1.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N

        txtInventario.setEditable(false);
        txtInventario.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N

        lbRazon.setText("Descripción: *");
        lbRazon.setFont(new java.awt.Font("Arial", 1, 14)); // NOI18N

        txtDescripcion.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        txtDescripcion.setName("Descripción"); // NOI18N
        txtDescripcion.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtDescripcionKeyReleased(evt);
            }
        });

        chkManejarInventario.setBackground(new java.awt.Color(255, 255, 255));
        chkManejarInventario.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        chkManejarInventario.setText("Texto");
        chkManejarInventario.addChangeListener(new javax.swing.event.ChangeListener() {
            public void stateChanged(javax.swing.event.ChangeEvent evt) {
                chkManejarInventarioStateChanged(evt);
            }
        });

        lbCupo1.setText("Punto mínimo:");
        lbCupo1.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N

        txtPuntoMinimo.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        txtPuntoMinimo.setName("Punto minimo"); // NOI18N
        txtPuntoMinimo.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyTyped(java.awt.event.KeyEvent evt) {
                txtPuntoMinimoKeyTyped(evt);
            }
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtPuntoMinimoKeyReleased(evt);
            }
        });

        lbTelefono.setText("Grupo:");
        lbTelefono.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N

        txtGrupo.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N

        lbCupo2.setText("U. Medida:");
        lbCupo2.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N

        txtMedida.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        txtMedida.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        txtMedida.setName("Chip"); // NOI18N
        txtMedida.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtMedidaActionPerformed(evt);
            }
        });
        txtMedida.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyTyped(java.awt.event.KeyEvent evt) {
                txtMedidaKeyTyped(evt);
            }
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtMedidaKeyReleased(evt);
            }
        });

        pnlValores.setTitulo("Valores de venta");

        lbEmail.setText("% IVA:");
        lbEmail.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N

        lbDepartamento.setText("Lista 1: *");
        lbDepartamento.setFont(new java.awt.Font("Arial", 1, 14)); // NOI18N

        lbCiudad.setText("Lista 2:");
        lbCiudad.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N

        txtIva.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        txtIva.setName("IVA"); // NOI18N
        txtIva.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyTyped(java.awt.event.KeyEvent evt) {
                txtIvaKeyTyped(evt);
            }
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtIvaKeyReleased(evt);
            }
        });

        txtL1.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        txtL1.setName("Lista 1"); // NOI18N
        txtL1.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyTyped(java.awt.event.KeyEvent evt) {
                txtL1KeyTyped(evt);
            }
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtL1KeyReleased(evt);
            }
        });

        txtL2.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        txtL2.setName("Lista 2"); // NOI18N
        txtL2.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyTyped(java.awt.event.KeyEvent evt) {
                txtL2KeyTyped(evt);
            }
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtL2KeyReleased(evt);
            }
        });

        lbEmail1.setText("% Impo:");
        lbEmail1.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N

        txtImpoconsumo.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        txtImpoconsumo.setName("IVA"); // NOI18N
        txtImpoconsumo.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyTyped(java.awt.event.KeyEvent evt) {
                txtImpoconsumoKeyTyped(evt);
            }
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtImpoconsumoKeyReleased(evt);
            }
        });

        lbFecha.setText("Lista 3:");
        lbFecha.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N

        txtL3.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        txtL3.setName("Lista 3"); // NOI18N
        txtL3.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtL3ActionPerformed(evt);
            }
        });
        txtL3.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyTyped(java.awt.event.KeyEvent evt) {
                txtL3KeyTyped(evt);
            }
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtL3KeyReleased(evt);
            }
        });

        lbCupo.setText("Lista 4:");
        lbCupo.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N

        txtL4.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        txtL4.setName("Lista 4"); // NOI18N
        txtL4.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyTyped(java.awt.event.KeyEvent evt) {
                txtL4KeyTyped(evt);
            }
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtL4KeyReleased(evt);
            }
        });

        jPanel1.setBackground(new java.awt.Color(255, 255, 255));

        lbDepartamento4.setText("Utilidad máxima:");
        lbDepartamento4.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N

        txtMaximo.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        txtMaximo.setText("30");
        txtMaximo.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        txtMaximo.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtMaximoActionPerformed(evt);
            }
        });
        txtMaximo.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                txtMaximoKeyPressed(evt);
            }
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtMaximoKeyReleased(evt);
            }
        });

        lbDepartamento2.setText("Utilidad mínima:");
        lbDepartamento2.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N

        txtMinima.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        txtMinima.setText("20");
        txtMinima.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        txtMinima.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtMinimaActionPerformed(evt);
            }
        });
        txtMinima.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                txtMinimaKeyPressed(evt);
            }
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtMinimaKeyReleased(evt);
            }
        });

        txtUtilidad1.setEditable(false);
        txtUtilidad1.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        txtUtilidad1.setName("Utilidad"); // NOI18N
        txtUtilidad1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtUtilidad1ActionPerformed(evt);
            }
        });
        txtUtilidad1.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyTyped(java.awt.event.KeyEvent evt) {
                txtUtilidad1KeyTyped(evt);
            }
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtUtilidad1KeyReleased(evt);
            }
        });

        txtUtilidad2.setEditable(false);
        txtUtilidad2.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        txtUtilidad2.setName("IVA"); // NOI18N
        txtUtilidad2.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyTyped(java.awt.event.KeyEvent evt) {
                txtUtilidad2KeyTyped(evt);
            }
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtUtilidad2KeyReleased(evt);
            }
        });

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lbDepartamento2, javax.swing.GroupLayout.PREFERRED_SIZE, 130, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lbDepartamento4, javax.swing.GroupLayout.PREFERRED_SIZE, 130, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(8, 8, 8)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(txtMinima, javax.swing.GroupLayout.PREFERRED_SIZE, 60, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtMaximo, javax.swing.GroupLayout.PREFERRED_SIZE, 60, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(8, 8, 8)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(txtUtilidad1, javax.swing.GroupLayout.DEFAULT_SIZE, 120, Short.MAX_VALUE)
                    .addComponent(txtUtilidad2, javax.swing.GroupLayout.DEFAULT_SIZE, 120, Short.MAX_VALUE)))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lbDepartamento2, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtMinima, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtUtilidad1, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(3, 3, 3)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lbDepartamento4, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtMaximo, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtUtilidad2, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)))
        );

        javax.swing.GroupLayout pnlValoresLayout = new javax.swing.GroupLayout(pnlValores);
        pnlValores.setLayout(pnlValoresLayout);
        pnlValoresLayout.setHorizontalGroup(
            pnlValoresLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlValoresLayout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addGroup(pnlValoresLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(pnlValoresLayout.createSequentialGroup()
                        .addGroup(pnlValoresLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(lbEmail, javax.swing.GroupLayout.PREFERRED_SIZE, 130, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(lbDepartamento, javax.swing.GroupLayout.PREFERRED_SIZE, 130, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(lbFecha, javax.swing.GroupLayout.PREFERRED_SIZE, 130, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(8, 8, 8)
                        .addGroup(pnlValoresLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(txtIva, javax.swing.GroupLayout.DEFAULT_SIZE, 90, Short.MAX_VALUE)
                            .addComponent(txtL1, javax.swing.GroupLayout.DEFAULT_SIZE, 90, Short.MAX_VALUE)
                            .addComponent(txtL3, javax.swing.GroupLayout.DEFAULT_SIZE, 90, Short.MAX_VALUE))
                        .addGap(16, 16, 16)
                        .addGroup(pnlValoresLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(lbEmail1, javax.swing.GroupLayout.PREFERRED_SIZE, 70, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(lbCiudad, javax.swing.GroupLayout.PREFERRED_SIZE, 70, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(lbCupo, javax.swing.GroupLayout.PREFERRED_SIZE, 70, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(8, 8, 8)
                        .addGroup(pnlValoresLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(txtImpoconsumo, javax.swing.GroupLayout.DEFAULT_SIZE, 90, Short.MAX_VALUE)
                            .addComponent(txtL2, javax.swing.GroupLayout.DEFAULT_SIZE, 90, Short.MAX_VALUE)
                            .addComponent(txtL4, javax.swing.GroupLayout.DEFAULT_SIZE, 90, Short.MAX_VALUE)))
                    .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(12, 12, 12))
        );
        pnlValoresLayout.setVerticalGroup(
            pnlValoresLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlValoresLayout.createSequentialGroup()
                .addGap(8, 8, 8)
                .addGroup(pnlValoresLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lbEmail, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtIva, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lbEmail1, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtImpoconsumo, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(3, 3, 3)
                .addGroup(pnlValoresLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lbDepartamento, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtL1, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lbCiudad, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtL2, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(3, 3, 3)
                .addGroup(pnlValoresLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lbFecha, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtL3, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lbCupo, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtL4, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(10, 10, 10)
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(10, 10, 10))
        );

        jPanel5.setBackground(new java.awt.Color(255, 255, 255));

        btnActualizar.setText("MODIFICAR");
        btnActualizar.setEnabled(false);
        btnActualizar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnActualizarActionPerformed(evt);
            }
        });

        btnGuardar.setText("GUARDAR");
        btnGuardar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnGuardarActionPerformed(evt);
            }
        });

        btnNuevo.setText("NUEVO ");
        btnNuevo.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnNuevoActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel5Layout = new javax.swing.GroupLayout(jPanel5);
        jPanel5.setLayout(jPanel5Layout);
        jPanel5Layout.setHorizontalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel5Layout.createSequentialGroup()
                .addComponent(btnNuevo, javax.swing.GroupLayout.DEFAULT_SIZE, 140, Short.MAX_VALUE)
                .addGap(8, 8, 8)
                .addComponent(btnGuardar, javax.swing.GroupLayout.DEFAULT_SIZE, 140, Short.MAX_VALUE)
                .addGap(8, 8, 8)
                .addComponent(btnActualizar, javax.swing.GroupLayout.DEFAULT_SIZE, 140, Short.MAX_VALUE))
        );
        jPanel5Layout.setVerticalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel5Layout.createSequentialGroup()
                .addGap(0, 0, 0)
                .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnNuevo, javax.swing.GroupLayout.PREFERRED_SIZE, 41, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnGuardar, javax.swing.GroupLayout.PREFERRED_SIZE, 41, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnActualizar, javax.swing.GroupLayout.PREFERRED_SIZE, 41, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(0, 0, 0))
        );

        javax.swing.GroupLayout pnlInformacionDisenoLayout = new javax.swing.GroupLayout(pnlInformacionDiseno);
        pnlInformacionDiseno.setLayout(pnlInformacionDisenoLayout);
        pnlInformacionDisenoLayout.setHorizontalGroup(
            pnlInformacionDisenoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlInformacionDisenoLayout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addGroup(pnlInformacionDisenoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(pnlInformacionDisenoLayout.createSequentialGroup()
                        .addGroup(pnlInformacionDisenoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(lbNit, javax.swing.GroupLayout.PREFERRED_SIZE, 110, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(lbRazon, javax.swing.GroupLayout.PREFERRED_SIZE, 110, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(lbRazon1, javax.swing.GroupLayout.PREFERRED_SIZE, 110, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(lbCupo2, javax.swing.GroupLayout.PREFERRED_SIZE, 110, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(8, 8, 8)
                        .addGroup(pnlInformacionDisenoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(pnlInformacionDisenoLayout.createSequentialGroup()
                                .addComponent(txtCodigo, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addGap(4, 4, 4)
                                .addComponent(btnBusProd1, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addComponent(txtDescripcion, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addGroup(pnlInformacionDisenoLayout.createSequentialGroup()
                                .addGroup(pnlInformacionDisenoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(txtInventario, javax.swing.GroupLayout.DEFAULT_SIZE, 110, Short.MAX_VALUE)
                                    .addComponent(txtMedida, javax.swing.GroupLayout.DEFAULT_SIZE, 110, Short.MAX_VALUE))
                                .addGap(16, 16, 16)
                                .addGroup(pnlInformacionDisenoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(lbCupo1, javax.swing.GroupLayout.PREFERRED_SIZE, 105, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(lbTelefono, javax.swing.GroupLayout.PREFERRED_SIZE, 105, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addGap(8, 8, 8)
                                .addGroup(pnlInformacionDisenoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(txtPuntoMinimo, javax.swing.GroupLayout.DEFAULT_SIZE, 110, Short.MAX_VALUE)
                                    .addComponent(txtGrupo, javax.swing.GroupLayout.DEFAULT_SIZE, 110, Short.MAX_VALUE)))))
                    .addComponent(chkManejarInventario, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(pnlValores, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jPanel5, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(12, 12, 12))
        );
        pnlInformacionDisenoLayout.setVerticalGroup(
            pnlInformacionDisenoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlInformacionDisenoLayout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addGroup(pnlInformacionDisenoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lbNit, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtCodigo, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnBusProd1, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(3, 3, 3)
                .addGroup(pnlInformacionDisenoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lbRazon, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtDescripcion, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(3, 3, 3)
                .addGroup(pnlInformacionDisenoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lbRazon1, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtInventario, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lbCupo1, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtPuntoMinimo, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(3, 3, 3)
                .addGroup(pnlInformacionDisenoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lbCupo2, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtMedida, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lbTelefono, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtGrupo, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(12, 12, 12)
                .addComponent(chkManejarInventario)
                .addGap(12, 12, 12)
                .addComponent(pnlValores, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(12, 12, 12)
                .addComponent(jPanel5, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(12, 12, 12))
        );

        lbCantidadDiseno.setText("Cantidad:");
        lbCantidadDiseno.setFont(new java.awt.Font("Arial", 1, 14)); // NOI18N

        txtCantidadDiseno.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        txtCantidadDiseno.setText("1");
        txtCantidadDiseno.setDisabledTextColor(new java.awt.Color(0, 0, 0));
        txtCantidadDiseno.setEnabled(false);
        txtCantidadDiseno.setFont(new java.awt.Font("Arial", 0, 16)); // NOI18N
        txtCantidadDiseno.setName("combo"); // NOI18N

        lbNit8.setText("Cargar producto al diseño:");
        lbNit8.setFont(new java.awt.Font("Arial", 1, 14)); // NOI18N

        txtCodProducto.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        txtCodProducto.setName("combo"); // NOI18N
        txtCodProducto.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtCodProductoActionPerformed(evt);
            }
        });
        txtCodProducto.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtCodProductoKeyReleased(evt);
            }
        });

        btnBusProd.setIcon(new javax.swing.ImageIcon(getClass().getResource("/imagenes/comun/buscar1.png"))); // NOI18N
        btnBusProd.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnBusProdActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout pnlDisenoProductoLayout = new javax.swing.GroupLayout(pnlDisenoProducto);
        pnlDisenoProducto.setLayout(pnlDisenoProductoLayout);
        pnlDisenoProductoLayout.setHorizontalGroup(
            pnlDisenoProductoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlDisenoProductoLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(pnlDisenoProductoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(scrProductos)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, pnlDisenoProductoLayout.createSequentialGroup()
                        .addGap(0, 0, Short.MAX_VALUE)
                        .addComponent(lbNit7, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtCostoTotal, javax.swing.GroupLayout.PREFERRED_SIZE, 160, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(pnlDisenoProductoLayout.createSequentialGroup()
                        .addComponent(lbCantidadDiseno, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtCantidadDiseno, javax.swing.GroupLayout.PREFERRED_SIZE, 55, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(15, 15, 15)
                        .addComponent(lbNit8, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtCodProducto, javax.swing.GroupLayout.PREFERRED_SIZE, 160, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(0, 0, 0)
                        .addComponent(btnBusProd, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(0, 9, Short.MAX_VALUE)))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(pnlInformacionDiseno, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
        );
        pnlDisenoProductoLayout.setVerticalGroup(
            pnlDisenoProductoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlDisenoProductoLayout.createSequentialGroup()
                .addGap(10, 10, 10)
                .addGroup(pnlDisenoProductoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(pnlDisenoProductoLayout.createSequentialGroup()
                        .addGap(4, 4, 4)
                        .addGroup(pnlDisenoProductoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(lbCantidadDiseno, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(txtCantidadDiseno, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(lbNit8, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(txtCodProducto, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(btnBusProd, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(scrProductos, javax.swing.GroupLayout.PREFERRED_SIZE, 0, Short.MAX_VALUE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(pnlDisenoProductoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(lbNit7, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(txtCostoTotal, javax.swing.GroupLayout.PREFERRED_SIZE, 44, javax.swing.GroupLayout.PREFERRED_SIZE)))
                    .addComponent(pnlInformacionDiseno, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap())
        );

        scrFormulario.setViewportView(pnlDisenoProducto);

        tabContenedor.addTab("Diseño del producto", scrFormulario);

        pnlArmadoProducto.setBackground(new java.awt.Color(255, 255, 255));

        lbDescripcion.setText("Descripción:");
        lbDescripcion.setFont(new java.awt.Font("Arial", 0, 16)); // NOI18N

        lbCodigo.setText("Codigo: *");
        lbCodigo.setFont(new java.awt.Font("Arial", 1, 16)); // NOI18N
        lbCodigo.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                lbCodigoKeyReleased(evt);
            }
        });

        txtDescripcionArmado.setEditable(false);
        txtDescripcionArmado.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        txtDescripcionArmado.setName("Descripción"); // NOI18N
        txtDescripcionArmado.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtDescripcionArmadoKeyReleased(evt);
            }
        });

        txtCodigoArmado.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        txtCodigoArmado.setName("Codigo"); // NOI18N
        txtCodigoArmado.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtCodigoArmadoKeyReleased(evt);
            }
            public void keyTyped(java.awt.event.KeyEvent evt) {
                txtCodigoArmadoKeyTyped(evt);
            }
        });

        lbCantidad.setText("Cantidad:");
        lbCantidad.setFont(new java.awt.Font("Arial", 1, 16)); // NOI18N

        spCantidad.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        spCantidad.setModel(new javax.swing.SpinnerNumberModel(1, 1, null, 1));
        spCantidad.addChangeListener(new javax.swing.event.ChangeListener() {
            public void stateChanged(javax.swing.event.ChangeEvent evt) {
                spCantidadStateChanged(evt);
            }
        });

        txtValor2.setEditable(false);
        txtValor2.setText("0");
        txtValor2.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N

        txtValor3.setEditable(false);
        txtValor3.setText("0");
        txtValor3.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N

        lbCostoTotal.setText("Costo total:");
        lbCostoTotal.setFont(new java.awt.Font("Arial", 0, 16)); // NOI18N

        lbCostoUnidad.setText("Costo unidad:");
        lbCostoUnidad.setFont(new java.awt.Font("Arial", 0, 16)); // NOI18N

        jSeparator1.setForeground(new java.awt.Color(221, 226, 232));

        btnNuevo1.setText("NUEVO ");
        btnNuevo1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnNuevo1ActionPerformed(evt);
            }
        });

        btnGuardar1.setText("GUARDAR");
        btnGuardar1.setEnabled(false);
        btnGuardar1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnGuardar1ActionPerformed(evt);
            }
        });

        btnBusProd2.setIcon(new javax.swing.ImageIcon(getClass().getResource("/imagenes/comun/buscar1.png"))); // NOI18N
        btnBusProd2.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnBusProd2ActionPerformed(evt);
            }
        });

        lbFacturaNo.setBackground(new java.awt.Color(204, 204, 204));
        lbFacturaNo.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lbFacturaNo.setText("Armado No.");
        lbFacturaNo.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        lbFacturaNo.setOpaque(true);

        lbNoFactura.setBorder(javax.swing.BorderFactory.createEtchedBorder());
        lbNoFactura.setForeground(new java.awt.Color(255, 0, 0));
        lbNoFactura.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lbNoFactura.setText("3");
        lbNoFactura.setFont(new java.awt.Font("Arial", 1, 18)); // NOI18N

        jSeparator2.setForeground(new java.awt.Color(221, 226, 232));

        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel3Layout.createSequentialGroup()
                        .addComponent(btnNuevo1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnGuardar1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addGap(67, 67, 67))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel3Layout.createSequentialGroup()
                        .addComponent(lbFacturaNo, javax.swing.GroupLayout.PREFERRED_SIZE, 92, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(0, 0, 0)
                        .addComponent(lbNoFactura, javax.swing.GroupLayout.PREFERRED_SIZE, 101, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addContainerGap())
                    .addGroup(jPanel3Layout.createSequentialGroup()
                        .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jSeparator2)
                            .addComponent(jSeparator1)
                            .addGroup(jPanel3Layout.createSequentialGroup()
                                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addGroup(jPanel3Layout.createSequentialGroup()
                                        .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                                            .addComponent(lbCodigo, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                            .addComponent(lbDescripcion, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                        .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel3Layout.createSequentialGroup()
                                                .addComponent(txtCodigoArmado, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                                .addGap(0, 0, 0)
                                                .addComponent(btnBusProd2, javax.swing.GroupLayout.PREFERRED_SIZE, 58, javax.swing.GroupLayout.PREFERRED_SIZE))
                                            .addComponent(txtDescripcionArmado, javax.swing.GroupLayout.PREFERRED_SIZE, 271, javax.swing.GroupLayout.PREFERRED_SIZE)))
                                    .addGroup(jPanel3Layout.createSequentialGroup()
                                        .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                                            .addComponent(lbCantidad, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                            .addComponent(lbCostoTotal, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                            .addComponent(lbCostoUnidad, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                        .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                            .addComponent(txtValor3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                            .addComponent(txtValor2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                            .addComponent(spCantidad, javax.swing.GroupLayout.DEFAULT_SIZE, 130, Short.MAX_VALUE))))
                                .addGap(0, 0, Short.MAX_VALUE)))
                        .addContainerGap())))
        );
        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(lbNoFactura, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(lbFacturaNo, javax.swing.GroupLayout.PREFERRED_SIZE, 26, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(19, 19, 19)
                .addComponent(jSeparator2, javax.swing.GroupLayout.PREFERRED_SIZE, 10, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(txtCodigoArmado, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(lbCodigo, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(btnBusProd2, javax.swing.GroupLayout.DEFAULT_SIZE, 27, Short.MAX_VALUE))
                .addGap(3, 3, 3)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(txtDescripcionArmado, javax.swing.GroupLayout.DEFAULT_SIZE, 28, Short.MAX_VALUE)
                    .addComponent(lbDescripcion, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(15, 15, 15)
                .addComponent(jSeparator1, javax.swing.GroupLayout.PREFERRED_SIZE, 10, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(spCantidad, javax.swing.GroupLayout.DEFAULT_SIZE, 31, Short.MAX_VALUE)
                    .addComponent(lbCantidad, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(10, 10, 10)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(txtValor2, javax.swing.GroupLayout.DEFAULT_SIZE, 28, Short.MAX_VALUE)
                    .addComponent(lbCostoUnidad, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(3, 3, 3)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(lbCostoTotal, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(txtValor3, javax.swing.GroupLayout.DEFAULT_SIZE, 28, Short.MAX_VALUE))
                .addGap(30, 30, 30)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnNuevo1, javax.swing.GroupLayout.PREFERRED_SIZE, 41, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnGuardar1, javax.swing.GroupLayout.PREFERRED_SIZE, 41, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(21, Short.MAX_VALUE))
        );

        tblProductosArmado.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Codigo", "Descripción", "Cantidad", "Plu", "Cant2", "Cambio", "Costo ponderado", "Último costo", "Subtotal"
            }
        ) {
            Class[] types = new Class [] {
                java.lang.Object.class, java.lang.Object.class, java.lang.Object.class, java.lang.Object.class, java.lang.Object.class, java.lang.Boolean.class, java.lang.Object.class, java.lang.Object.class, java.lang.Object.class
            };
            boolean[] canEdit = new boolean [] {
                false, false, true, false, false, true, true, true, true
            };

            public Class getColumnClass(int columnIndex) {
                return types [columnIndex];
            }

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tblProductosArmado.setFont(new java.awt.Font("Arial", 0, 18)); // NOI18N
        tblProductosArmado.setRowHeight(24);
        tblProductosArmado.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        tblProductosArmado.getTableHeader().setReorderingAllowed(false);
        tblProductosArmado.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tblProductosArmadoMouseClicked(evt);
            }
            public void mouseReleased(java.awt.event.MouseEvent evt) {
                tblProductosArmadoMouseReleased(evt);
            }
        });
        tblProductosArmado.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                tblProductosArmadoKeyReleased(evt);
            }
        });
        scrProductos1.setViewportView(tblProductosArmado);
        if (tblProductosArmado.getColumnModel().getColumnCount() > 0) {
            tblProductosArmado.getColumnModel().getColumn(0).setMinWidth(0);
            tblProductosArmado.getColumnModel().getColumn(0).setPreferredWidth(0);
            tblProductosArmado.getColumnModel().getColumn(0).setMaxWidth(0);
            tblProductosArmado.getColumnModel().getColumn(2).setMinWidth(40);
            tblProductosArmado.getColumnModel().getColumn(2).setPreferredWidth(80);
            tblProductosArmado.getColumnModel().getColumn(2).setMaxWidth(100);
            tblProductosArmado.getColumnModel().getColumn(3).setMinWidth(0);
            tblProductosArmado.getColumnModel().getColumn(3).setPreferredWidth(0);
            tblProductosArmado.getColumnModel().getColumn(3).setMaxWidth(0);
            tblProductosArmado.getColumnModel().getColumn(4).setMinWidth(0);
            tblProductosArmado.getColumnModel().getColumn(4).setPreferredWidth(0);
            tblProductosArmado.getColumnModel().getColumn(4).setMaxWidth(0);
            tblProductosArmado.getColumnModel().getColumn(5).setMinWidth(80);
            tblProductosArmado.getColumnModel().getColumn(5).setPreferredWidth(80);
            tblProductosArmado.getColumnModel().getColumn(5).setMaxWidth(80);
            tblProductosArmado.getColumnModel().getColumn(6).setMinWidth(90);
            tblProductosArmado.getColumnModel().getColumn(6).setPreferredWidth(140);
            tblProductosArmado.getColumnModel().getColumn(6).setMaxWidth(170);
            tblProductosArmado.getColumnModel().getColumn(7).setMinWidth(90);
            tblProductosArmado.getColumnModel().getColumn(7).setPreferredWidth(140);
            tblProductosArmado.getColumnModel().getColumn(7).setMaxWidth(170);
            tblProductosArmado.getColumnModel().getColumn(8).setMinWidth(90);
            tblProductosArmado.getColumnModel().getColumn(8).setPreferredWidth(140);
            tblProductosArmado.getColumnModel().getColumn(8).setMaxWidth(170);
        }

        lbCantidadArmado.setText("Cantidad:");
        lbCantidadArmado.setFont(new java.awt.Font("Arial", 0, 16)); // NOI18N

        txtCantidadArmado.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        txtCantidadArmado.setText("1");
        txtCantidadArmado.setDisabledTextColor(new java.awt.Color(0, 0, 0));
        txtCantidadArmado.setEnabled(false);
        txtCantidadArmado.setFont(new java.awt.Font("Arial", 0, 16)); // NOI18N
        txtCantidadArmado.setName("combo"); // NOI18N

        txtCodigoProducto.setEnabled(false);
        txtCodigoProducto.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        txtCodigoProducto.setName("combo"); // NOI18N
        txtCodigoProducto.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtCodigoProductoActionPerformed(evt);
            }
        });
        txtCodigoProducto.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                txtCodigoProductoKeyPressed(evt);
            }
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtCodigoProductoKeyReleased(evt);
            }
        });

        btnBusProd3.setIcon(new javax.swing.ImageIcon(getClass().getResource("/imagenes/comun/buscar1.png"))); // NOI18N
        btnBusProd3.setEnabled(false);
        btnBusProd3.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnBusProd3ActionPerformed(evt);
            }
        });

        txtIdSistema.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        txtIdSistema.setName("Codigo"); // NOI18N
        txtIdSistema.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusLost(java.awt.event.FocusEvent evt) {
                txtIdSistemaFocusLost(evt);
            }
        });
        txtIdSistema.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtIdSistemaKeyReleased(evt);
            }
            public void keyTyped(java.awt.event.KeyEvent evt) {
                txtIdSistemaKeyTyped(evt);
            }
        });

        lbAgregarProductoDiseno.setText("Agregar producto al armado:");
        lbAgregarProductoDiseno.setFont(new java.awt.Font("Arial", 0, 16)); // NOI18N
        lbAgregarProductoDiseno.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                lbAgregarProductoDisenoKeyReleased(evt);
            }
        });

        javax.swing.GroupLayout pnlArmadoProductoLayout = new javax.swing.GroupLayout(pnlArmadoProducto);
        pnlArmadoProducto.setLayout(pnlArmadoProductoLayout);
        pnlArmadoProductoLayout.setHorizontalGroup(
            pnlArmadoProductoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlArmadoProductoLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(pnlArmadoProductoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(pnlArmadoProductoLayout.createSequentialGroup()
                        .addComponent(lbCantidadArmado, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtCantidadArmado, javax.swing.GroupLayout.PREFERRED_SIZE, 55, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(15, 15, 15)
                        .addComponent(lbAgregarProductoDiseno, javax.swing.GroupLayout.PREFERRED_SIZE, 208, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtCodigoProducto, javax.swing.GroupLayout.PREFERRED_SIZE, 180, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(0, 0, 0)
                        .addComponent(btnBusProd3, javax.swing.GroupLayout.PREFERRED_SIZE, 46, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(0, 65, Short.MAX_VALUE))
                    .addComponent(scrProductos1))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(pnlArmadoProductoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jPanel3, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtIdSistema, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, 141, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap())
        );
        pnlArmadoProductoLayout.setVerticalGroup(
            pnlArmadoProductoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlArmadoProductoLayout.createSequentialGroup()
                .addGap(10, 10, 10)
                .addGroup(pnlArmadoProductoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(pnlArmadoProductoLayout.createSequentialGroup()
                        .addComponent(jPanel3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 98, Short.MAX_VALUE)
                        .addComponent(txtIdSistema, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(pnlArmadoProductoLayout.createSequentialGroup()
                        .addGroup(pnlArmadoProductoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(lbCantidadArmado, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(txtCantidadArmado, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(btnBusProd3, javax.swing.GroupLayout.DEFAULT_SIZE, 30, Short.MAX_VALUE)
                            .addComponent(txtCodigoProducto, javax.swing.GroupLayout.DEFAULT_SIZE, 30, Short.MAX_VALUE)
                            .addComponent(lbAgregarProductoDiseno, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(scrProductos1, javax.swing.GroupLayout.PREFERRED_SIZE, 0, Short.MAX_VALUE)))
                .addContainerGap())
        );

        tabContenedor.addTab("Armar producto ya diseñado", pnlArmadoProducto);

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(tabContenedor)
                .addContainerGap())
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(tabContenedor)
                .addContainerGap())
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                .addComponent(jPanel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(0, 0, 0))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void tblProductosKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_tblProductosKeyReleased
        if (evt.getKeyCode() != KeyEvent.VK_ENTER) {
            return;
        }

        int fila = tblProductos.getSelectedRow();

        if (tblProductos.getSelectedColumn() == 2) {
            txtCodProducto.requestFocus();
        }

        int comparacion;
        try {
            comparacion = big.getBigDecimal(big.getMoneda((String) tblProductos.getValueAt(fila, 2))).compareTo(BigDecimal.ZERO);
        } catch (Exception e) {
            ControladorAlertas.alert("La cantidad debe ser mayor a 0");
            return;
        }

        if (comparacion <= 0) {
            tblProductos.setValueAt(1, fila, 2);
        }

        BigDecimal cantidad = Utilidades.convertirBigDecimal(tblProductos.getValueAt(fila, 2).toString());
        actualizarCantidadEquivalente(tblProductos, fila, cantidad);
        tblProductos.setValueAt(Utilidades.formatearCantidad(cantidad), fila, 2);
        calcularCostoDiseno();
    }//GEN-LAST:event_tblProductosKeyReleased

    private void txtCodProductoKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtCodProductoKeyReleased
        if (evt.getKeyCode() == KeyEvent.VK_ENTER) {
            String codigo = txtCodProducto.getText();
            cargarProducto(codigo.replace("'", "//"), cantidadEstablecida(txtCantidadDiseno), 1);
        } else if (Utilidades.esTeclaMultiplicar(evt, txtCodProducto.getText())) {
            asignarCantidad(txtCodProducto, txtCantidadDiseno);
        }
    }//GEN-LAST:event_txtCodProductoKeyReleased

    private boolean disenoGuardado() {
        String codigo = txtCodigo.getText().trim();
        if (codigo.isEmpty()) {
            return false;
        }
        ModeloProducto diseno = daoProducto.obtenerDatosProducto(codigo, Bodegas.predeterminada());
        return diseno != null && diseno.getIdSistema() != null && !diseno.getIdSistema().trim().isEmpty();
    }

    private void tblProductosMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tblProductosMouseClicked
        if (evt.getClickCount() >= 2) {
            String cod = "";

            try {
                cod = tblProductos.getValueAt(tblProductos.getSelectedRow(), 0).toString();
            } catch (Exception e) {
                ControladorAlertas.alertFail("Seleccione un producto de la tabla");
                return;
            }

            if (!(Boolean) tblProductos.getValueAt(tblProductos.getSelectedRow(), 5)) {
                ControladorAlertas.alertFail("Debe activar la opción de cambio");
                return;
            }

            if (!disenoGuardado()) {
                ControladorAlertas.alert("Debe guardar el diseño antes de configurar sus opciones de cambio");
                return;
            }

            Object descripcion = tblProductos.getValueAt(tblProductos.getSelectedRow(), 1);
            VistaProductosCambio relacionados = VistaProductosCambio.paraDiseno(cod, descripcion == null ? "" : descripcion.toString(),
                    txtCodigo.getText().trim(), txtDescripcion.getText().trim());
            relacionados.setVisible(true);
        }
    }//GEN-LAST:event_tblProductosMouseClicked

    private void tblProductosMouseReleased(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tblProductosMouseReleased

    }//GEN-LAST:event_tblProductosMouseReleased

    private void txtCodProductoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtCodProductoActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtCodProductoActionPerformed

    private void btnGuardarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnGuardarActionPerformed
        Object[] campos = {txtCodigo, txtDescripcion, txtL1};
        String faltantes = metodos.camposVacios(campos);

        Object[] campos2;
        if (chkManejarInventario.isSelected()) {
            campos2 = new Object[]{txtIva, txtL2, txtL4, txtL3};
        } else {
            campos2 = new Object[]{txtIva, txtL2, txtL4, txtL3, txtPuntoMinimo};
        }

        String faltantes2 = metodos.camposVacios(campos2);

        if (!faltantes.equals("")) {
            ControladorAlertas.alert("No puede continuar, faltan los siguientes campos: " + faltantes);
            return;
        }

        String errorDescripcion = Validaciones.Productos.ReglasDescripcionProducto.errorDescripcion(txtDescripcion.getText());
        if (errorDescripcion != null) {
            ControladorAlertas.alert(errorDescripcion);
            txtDescripcion.requestFocus();
            return;
        }

        calcularFilas();

        if (tblProductos.getRowCount() < 1) {
            ControladorAlertas.alert("No puede continuar, debe de agregar almenos un producto en la tabla");
            return;
        } else if (!faltantes2.equals("")) {
            ControladorAlertas.alert("Faltan los siguientes campos: " + faltantes2);
        }

        String consecutivo = "";
        if (ControladorAlertas.option("¿Desea continuar?")) {

            ModeloProducto nodo1 = daoProducto.obtenerDatosProducto(txtCodigo.getText(), Bodegas.predeterminada());
            if (nodo1.getIdSistema() != null) {
                ControladorAlertas.alert("¡El codigo ya existe!");
                txtCodigo.requestFocus();
                return;
            }

            if (txtCodigo.isEditable()) {
                ModeloProducto nodo = null;

                if (txtL4.getText().equals("")) {
                    txtL4.setText("0");
                }
                if (txtL2.getText().equals("")) {
                    txtL2.setText("0");
                }
                if (txtL3.getText().equals("")) {
                    txtL3.setText("0");
                }
                if (txtIva.getText().equals("")) {
                    txtIva.setText("0");
                }
                if (txtImpoconsumo.getText().equals("")) {
                    txtImpoconsumo.setText("0");
                }
                txtPuntoMinimo.setText(DaoProducto.minimoParaGuardar(txtPuntoMinimo.getText()));

                Boolean manejaInv = false;
                String tipo = "";
                if (chkManejarInventario.isSelected()) {
                    tipo = "FACTURA";
                    manejaInv = false;
                } else {
                    tipo = "COSTEO";
                    manejaInv = true;
                }

                String grupo = "";
                try {
                    grupo = instancias.getSql().getDatosGrupoPorNombre(txtGrupo.getSelectedItem().toString());
                } catch (Exception e) {
                }

                int num = Integer.parseInt(instancias.getSql().getNumConsecutivo("PROD")[0].toString());
                consecutivo = String.valueOf(num);
                for (int i = 0; i < 8 - String.valueOf(num).length(); i++) {
                    consecutivo = "0" + consecutivo;
                }

                if ("".equals(grupo)) {
                    grupo = null;
                }

                nodo = new ModeloProducto();
                nodo.setIdSistema("PROD-" + consecutivo);
                nodo.setCodigo(txtCodigo.getText().replace("'", "//"));
                nodo.setDescripcion(txtDescripcion.getText());
                nodo.setDescripcionLarga(txtDescripcion.getText());
                nodo.setGrupo(grupo);
                nodo.setIva(txtIva.getText());
                nodo.setImpoconsumoVenta(txtImpoconsumo.getText());
                nodo.setUsuario(tipo);
                nodo.setMinimo(txtPuntoMinimo.getText());
                nodo.setUnd(txtMedida.getText());
                nodo.setReferencia("");
                nodo.setCosto("0");
                nodo.setMinima(txtMinima.getText());
                nodo.setMaxima(txtMaximo.getText());
                nodo.setUbicacion1("");
                nodo.setPonderado("0");
                nodo.setTerminal(instancias.getTerminal());
                nodo.setClaseBuscador("");
                nodo.setManejaInventario(manejaInv);
                nodo.setPorcentaje("");
                nodo.setIndVentas("1");
                nodo.inicializarTextosOpcionales();

                BigDecimal precioLista1 = big.getMoneda(txtL1.getText());
                nodo.setL1(precioLista1.toString());
                BigDecimal[] preciosListas = {big.getMoneda(txtL2.getText()), big.getMoneda(txtL3.getText()), big.getMoneda(txtL4.getText())};
                for (int numeroLista = 2; numeroLista <= 4; numeroLista++) {
                    BigDecimal precio = preciosListas[numeroLista - 2];
                    if (precio.signum() > 0 && precio.compareTo(precioLista1) != 0) {
                        nodo.setLista(ModeloListaPrecio.conPrecio(numeroLista, precio));
                    }
                }

                if (!daoProducto.agregarProducto(nodo)) {
                    ControladorAlertas.alertFail("Error al guardar el producto");
                    return;
                }
            }

            //PROCESO GUARDAR COSTEO DEL DISEÑO
            guardarLineasCosteo("PROD-" + consecutivo, instancias.getUsuario());

            if (!instancias.getSql().agregarPonderado(metodos.fechaConsulta(metodosGenerales.fechaHora()), "PROD-" + consecutivo,
                    BigDecimal.ZERO, "0", "0", BigDecimal.ZERO, "0", instancias.getUsuario(), BigDecimal.ZERO, "")) {
                ControladorAlertas.alertFail("Error al guardar en el consecutivo del producto");
            }

            if (!instancias.getSql().agregarUltimoPonderado(metodos.fechaConsulta(metodosGenerales.fechaHora()), "PROD-" + consecutivo,
                    BigDecimal.ZERO, "0", "0", BigDecimal.ZERO, "0", instancias.getUsuario(), BigDecimal.ZERO, "")) {
                ControladorAlertas.alertFail("Error al guardar en el consecutivo del producto");
            }

            if (!instancias.getSql().aumentarConsecutivo("PROD", Integer.parseInt((String) instancias.getSql().getNumConsecutivo("PROD")[0]) + 1)) {
                ControladorAlertas.alertFail("Error al guardar en el consecutivo del producto");
            }

            ControladorAlertas.alertSuccess("Diseño registrado con éxito");

            if (!chkManejarInventario.isSelected()) {
                cargarCodigoArmado(txtCodigo.getText());
            }

            btnNuevoActionPerformed(evt);
        }
    }//GEN-LAST:event_btnGuardarActionPerformed

    private void popBorrarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_popBorrarActionPerformed
        JTable tabla = tablaActiva();

        if (tabla.getSelectedRow() < 0) {
            ControladorAlertas.alert("Seleccione un producto");
            return;
        }

        ((DefaultTableModel) tabla.getModel()).removeRow(tabla.getSelectedRow());

        if (tabla == tblProductos) {
            calcularCostoDiseno();
        } else {
            calcularCostoArmado();
        }
    }//GEN-LAST:event_popBorrarActionPerformed

    private void txtL4KeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtL4KeyReleased

        txtL4.setText(big.setMoneda(big.getMoneda(txtL4.getText())));

        if (evt.getKeyCode() == KeyEvent.VK_ENTER) {
            txtPuntoMinimo.requestFocus();
        }
    }//GEN-LAST:event_txtL4KeyReleased

    private void txtL4KeyTyped(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtL4KeyTyped
        metodos.soloNum(evt);
    }//GEN-LAST:event_txtL4KeyTyped

    private void txtDescripcionKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtDescripcionKeyReleased
        if (evt.getKeyCode() == KeyEvent.VK_ENTER) {
            txtGrupo.requestFocus();
        } else {
            if (!txtCodigo.getText().equals("") && !txtDescripcion.getText().equals("")) {
                btnBusProd.setEnabled(true);
                txtCodProducto.setEnabled(true);
            } else {
                btnBusProd.setEnabled(false);
                txtCodProducto.setEnabled(false);
            }
        }
    }//GEN-LAST:event_txtDescripcionKeyReleased

    private void txtIvaKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtIvaKeyReleased
        if (evt.getKeyCode() == KeyEvent.VK_ENTER) {
            txtL1.requestFocus();
        }
    }//GEN-LAST:event_txtIvaKeyReleased

    private void txtIvaKeyTyped(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtIvaKeyTyped
        metodos.soloNum(evt);
    }//GEN-LAST:event_txtIvaKeyTyped

    private void txtL3ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtL3ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtL3ActionPerformed

    private void txtL3KeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtL3KeyReleased
        if (evt.getKeyCode() == KeyEvent.VK_ENTER) {
            txtL4.requestFocus();
        } else {
            txtL3.setText(big.setMoneda(big.getMoneda(txtL3.getText())));
        }
    }//GEN-LAST:event_txtL3KeyReleased

    private void txtL3KeyTyped(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtL3KeyTyped
        metodos.soloNum(evt);
    }//GEN-LAST:event_txtL3KeyTyped

    private void txtL1KeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtL1KeyReleased
        if (evt.getKeyCode() == KeyEvent.VK_ENTER) {
            txtL2.requestFocus();
        } else {
            txtL1.setText(big.setMoneda(big.getMoneda(txtL1.getText())));
            if (btnGuardar.isEnabled()) {
                txtL2.setText(txtL1.getText());
                txtL3.setText(txtL1.getText());
                txtL4.setText(txtL1.getText());
            }
        }
    }//GEN-LAST:event_txtL1KeyReleased

    private void txtL1KeyTyped(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtL1KeyTyped
        metodos.soloNum(evt);
    }//GEN-LAST:event_txtL1KeyTyped

    private void txtCodigoKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtCodigoKeyReleased
        switch (evt.getKeyCode()) {
            case KeyEvent.VK_ENTER:
                buscarDisenoPorCodigo();
                break;
            case KeyEvent.VK_TAB:
                txtDescripcion.requestFocus();
                break;
            default:
                actualizarHabilitacionBusqueda();
        }
    }//GEN-LAST:event_txtCodigoKeyReleased

    private void buscarDisenoPorCodigo() {
        String codigo = txtCodigo.getText();
        if (codigo.equals("")) {
            ventanaProductos2();
            return;
        }

        ModeloProducto nodo = daoProducto.obtenerDatosProducto(codigo, Bodegas.predeterminada());
        boolean existe = nodo != null && nodo.getIdSistema() != null && !nodo.getIdSistema().equals("");

        if (!existe) {
            habilitarBusquedaProducto(false);
            txtDescripcion.requestFocus();
            return;
        }

        if (nodo != null && !nodo.getUsuario().equals(TipoProducto.GENERICO.getValue())) {
            cargarProductoDiseno(codigo);
        }
    }

    private void actualizarHabilitacionBusqueda() {
        boolean habilitar = !txtCodigo.getText().equals("") && !txtDescripcion.getText().equals("");
        habilitarBusquedaProducto(habilitar);
    }

    private void habilitarBusquedaProducto(boolean habilitar) {
        btnBusProd.setEnabled(habilitar);
        txtCodProducto.setEnabled(habilitar);
    }

    private void txtCodigoKeyTyped(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtCodigoKeyTyped

    }//GEN-LAST:event_txtCodigoKeyTyped

    private void txtL2KeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtL2KeyReleased
        if (evt.getKeyCode() == KeyEvent.VK_ENTER) {
            txtL3.requestFocus();
        } else {
            txtL2.setText(big.setMoneda(big.getMoneda(txtL2.getText())));
        }
    }//GEN-LAST:event_txtL2KeyReleased

    private void txtL2KeyTyped(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtL2KeyTyped
        metodos.soloNum(evt);
    }//GEN-LAST:event_txtL2KeyTyped

    private void txtPuntoMinimoKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtPuntoMinimoKeyReleased
        // TODO add your handling code here:
    }//GEN-LAST:event_txtPuntoMinimoKeyReleased

    private void txtPuntoMinimoKeyTyped(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtPuntoMinimoKeyTyped
        metodos.soloNum(evt);
    }//GEN-LAST:event_txtPuntoMinimoKeyTyped

    private void btnActualizarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnActualizarActionPerformed
        for (int i = 0; i < tblProductos.getRowCount(); i++) {
            BigDecimal cantidad = BigDecimal.ZERO;

            try {
                cantidad = Utilidades.convertirBigDecimal(tblProductos.getValueAt(i, 2).toString());
            } catch (Exception e) {
            }

            if (cantidad.compareTo(BigDecimal.ZERO) <= 0) {
                ControladorAlertas.alert("La cantidad debe ser mayor a 0");
                return;
            }
        }

        calcularFilas();

        if (ControladorAlertas.option("¿Desea continuar?")) {
            tblProductos.removeEditor();

            Boolean manejaInv = false;
            String tipo = "";
            if (chkManejarInventario.isSelected()) {
                manejaInv = false;
                tipo = "FACTURA";
            } else {
                manejaInv = true;
                tipo = "COSTEO";
            }

            ModeloProducto nodo = daoProducto.obtenerDatosProducto(txtCodigo.getText(), Bodegas.predeterminada());

            String grupo = "";
            try {
                grupo = instancias.getSql().getDatosGrupoPorNombre(txtGrupo.getSelectedItem().toString());
            } catch (Exception e) {
            }

            if ("".equals(grupo)) {
                grupo = null;
            }

            nodo.setGrupo(grupo);
            nodo.setUsuario(tipo);
            nodo.setTipoProd("FIJAS");
            nodo.setUnd(txtMedida.getText());
            nodo.setDescripcion(txtDescripcion.getText());
            nodo.setL1(big.getMoneda(txtL1.getText()).toString());
            nodo.setLista(ModeloListaPrecio.conPrecio(2, big.getMoneda(txtL2.getText())));
            nodo.setLista(ModeloListaPrecio.conPrecio(3, big.getMoneda(txtL3.getText())));
            nodo.setLista(ModeloListaPrecio.conPrecio(4, big.getMoneda(txtL4.getText())));
            nodo.setManejaInventario(manejaInv);
            nodo.setMinima(txtMinima.getText());
            nodo.setMaxima(txtMaximo.getText());
            nodo.setImpoconsumoVenta(txtImpoconsumo.getText());
            nodo.setIva(txtIva.getText());

            try {
                new ServicioModificacionDiseno().modificar(nodo, construirLineasCosteo(nodo.getIdSistema(), tipo));
            } catch (SQLException | RuntimeException ex) {
                Logger.getLogger(VistaDiseno.class.getName()).log(Level.SEVERE, null, ex);
                ControladorAlertas.alertFail("No se pudo modificar el diseño, no se guardó ningún cambio. Intente de nuevo.");
                return;
            }

            ControladorAlertas.alertSuccess("Diseño modificado con éxito");

            if (!chkManejarInventario.isSelected()) {
                cargarCodigoArmado(txtCodigo.getText());
            }

            btnNuevoActionPerformed(evt);
        }
    }//GEN-LAST:event_btnActualizarActionPerformed

    private void btnNuevoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnNuevoActionPerformed
        btnBusProd.setEnabled(false);
        txtCodProducto.setEnabled(false);
        txtCantidadDiseno.setText(DatosMaestra.getCantidadEstablecidaAlCargar());
        chkManejarInventario.setSelected(false);
        txtCodigo.setEditable(true);

        for (int x = 0; x < pnlInformacionDiseno.getComponentCount(); x++) {
            if (pnlInformacionDiseno.getComponent(x) instanceof JTextField) {
                JTextField textField = (JTextField) pnlInformacionDiseno.getComponent(x);
                textField.setText("");
            }
        }

        for (int x = 0; x < pnlValores.getComponentCount(); x++) {
            if (pnlValores.getComponent(x) instanceof JTextField) {
                JTextField textField = (JTextField) pnlValores.getComponent(x);
                textField.setText("");
            }
        }

        txtGrupo.setSelectedIndex(0);
        txtCostoTotal.setText(this.simbolo + " 0");

        DefaultTableModel y = (DefaultTableModel) tblProductos.getModel();
        int i, j = tblProductos.getRowCount();
        for (i = 0; i < j; i++) {
            y.removeRow(0);
        }

        txtCodigo.requestFocus();
        btnActualizar.setEnabled(false);
        btnGuardar.setEnabled(true);

        txtMinima.setText("20");
        txtMaximo.setText("30");
        txtUtilidad1.setText(this.simbolo + " 0");
        txtUtilidad2.setText(this.simbolo + " 0");
    }//GEN-LAST:event_btnNuevoActionPerformed

    private void txtCodigoFocusLost(java.awt.event.FocusEvent evt) {//GEN-FIRST:event_txtCodigoFocusLost

    }//GEN-LAST:event_txtCodigoFocusLost

    private void chkManejarInventarioStateChanged(javax.swing.event.ChangeEvent evt) {//GEN-FIRST:event_chkManejarInventarioStateChanged
        txtPuntoMinimo.setEnabled(!chkManejarInventario.isSelected());
    }//GEN-LAST:event_chkManejarInventarioStateChanged

    private void txtCostoTotalActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtCostoTotalActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtCostoTotalActionPerformed

    private void txtMedidaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtMedidaActionPerformed

    }//GEN-LAST:event_txtMedidaActionPerformed

    private void txtMedidaKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtMedidaKeyReleased
        if (evt.getKeyCode() == KeyEvent.VK_ENTER) {
            if (!txtMedida.getText().equals("")) {
                btnNuevo.requestFocus();
            } else {
                ventanaMedidas(txtMedida.getText());
            }
        } else {
            txtMedida.setText("");
        }
    }//GEN-LAST:event_txtMedidaKeyReleased

    private void txtMedidaKeyTyped(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtMedidaKeyTyped
        // TODO add your handling code here:
    }//GEN-LAST:event_txtMedidaKeyTyped

    private void txtMinimaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtMinimaActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtMinimaActionPerformed

    private void txtMinimaKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtMinimaKeyPressed
        metodos.soloNum(evt);
    }//GEN-LAST:event_txtMinimaKeyPressed

    private void txtMinimaKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtMinimaKeyReleased
        if (txtMinima.getText().equals("")) {
            txtMinima.setText("0");
        }

        if (evt.getKeyCode() == KeyEvent.VK_ENTER) {
            txtMaximo.requestFocus();
        }

        calcularUtilidad();
    }//GEN-LAST:event_txtMinimaKeyReleased

    private void txtUtilidad1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtUtilidad1ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtUtilidad1ActionPerformed

    private void txtUtilidad1KeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtUtilidad1KeyReleased
        // TODO add your handling code here:
    }//GEN-LAST:event_txtUtilidad1KeyReleased

    private void txtUtilidad1KeyTyped(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtUtilidad1KeyTyped
        // TODO add your handling code here:
    }//GEN-LAST:event_txtUtilidad1KeyTyped

    private void txtMaximoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtMaximoActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtMaximoActionPerformed

    private void txtMaximoKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtMaximoKeyPressed
        metodos.soloNum(evt);
    }//GEN-LAST:event_txtMaximoKeyPressed

    private void txtMaximoKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtMaximoKeyReleased
        if (evt.getKeyCode() == KeyEvent.VK_ENTER) {
            txtMedida.requestFocus();
        }

        calcularUtilidad();
    }//GEN-LAST:event_txtMaximoKeyReleased

    private void txtUtilidad2KeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtUtilidad2KeyReleased
        // TODO add your handling code here:
    }//GEN-LAST:event_txtUtilidad2KeyReleased

    private void txtUtilidad2KeyTyped(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtUtilidad2KeyTyped
        // TODO add your handling code here:
    }//GEN-LAST:event_txtUtilidad2KeyTyped

    private void btnBusProd1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBusProd1ActionPerformed
        ventanaProductos2();
    }//GEN-LAST:event_btnBusProd1ActionPerformed

    private void btnBusProdActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBusProdActionPerformed
        ventanaProductos("");
    }//GEN-LAST:event_btnBusProdActionPerformed

    private void txtImpoconsumoKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtImpoconsumoKeyReleased
        // TODO add your handling code here:
    }//GEN-LAST:event_txtImpoconsumoKeyReleased

    private void txtImpoconsumoKeyTyped(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtImpoconsumoKeyTyped
        metodos.soloNum(evt);
    }//GEN-LAST:event_txtImpoconsumoKeyTyped

    private void lbCodigoKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_lbCodigoKeyReleased
        if (evt.getKeyCode() == KeyEvent.VK_ENTER) {
            txtCodigoProducto.requestFocus();
        }
    }//GEN-LAST:event_lbCodigoKeyReleased

    private void txtDescripcionArmadoKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtDescripcionArmadoKeyReleased
        if (evt.getKeyCode() == KeyEvent.VK_ENTER) {
            spCantidad.requestFocus();
        }
    }//GEN-LAST:event_txtDescripcionArmadoKeyReleased

    private void txtCodigoArmadoKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtCodigoArmadoKeyReleased
        if (evt.getKeyCode() != KeyEvent.VK_ENTER) {
            return;
        }

        if (txtCodigoArmado.getText().isEmpty()) {
            ventanaProductosArmado();
            return;
        }

        cargarProductoArmado(txtCodigoArmado.getText().replace("'", "//"));
    }//GEN-LAST:event_txtCodigoArmadoKeyReleased

    private void txtCodigoArmadoKeyTyped(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtCodigoArmadoKeyTyped

    }//GEN-LAST:event_txtCodigoArmadoKeyTyped

    private void spCantidadStateChanged(javax.swing.event.ChangeEvent evt) {//GEN-FIRST:event_spCantidadStateChanged
        calcularCostoArmado();
    }//GEN-LAST:event_spCantidadStateChanged

    private void btnNuevo1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnNuevo1ActionPerformed
        limpiarArmado();
    }//GEN-LAST:event_btnNuevo1ActionPerformed

    private void btnGuardar1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnGuardar1ActionPerformed
        guardarArmado();
    }//GEN-LAST:event_btnGuardar1ActionPerformed

    private void btnBusProd2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBusProd2ActionPerformed
        ventanaProductosArmado();
    }//GEN-LAST:event_btnBusProd2ActionPerformed



    private void tblProductosArmadoMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tblProductosArmadoMouseClicked

    }//GEN-LAST:event_tblProductosArmadoMouseClicked

    private void tblProductosArmadoMouseReleased(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tblProductosArmadoMouseReleased

    }//GEN-LAST:event_tblProductosArmadoMouseReleased

    private void tblProductosArmadoKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_tblProductosArmadoKeyReleased
        if (evt.getKeyCode() != KeyEvent.VK_ENTER) {
            return;
        }

        int fila = tblProductosArmado.getSelectedRow();
        if (fila < 0) {
            return;
        }

        if (tblProductosArmado.getSelectedColumn() == 2) {
            txtCodigoProducto.requestFocus();
        }

        BigDecimal cantidad = Utilidades.convertirBigDecimal(tblProductosArmado.getValueAt(fila, 2).toString());

        if (cantidad.compareTo(BigDecimal.ZERO) <= 0) {
            tblProductosArmado.setValueAt("", fila, 2);
            tblProductosArmado.setValueAt("", fila, 4);
            ControladorAlertas.alertFail("Un diseño fijo debe llevar las cantidades");
            return;
        }

        actualizarCantidadEquivalente(tblProductosArmado, fila, cantidad);
        tblProductosArmado.setValueAt(Utilidades.formatearCantidad(cantidad), fila, 2);

        calcularCostoArmado();
    }//GEN-LAST:event_tblProductosArmadoKeyReleased

    private void txtCodigoProductoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtCodigoProductoActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtCodigoProductoActionPerformed

    private void txtCodigoProductoKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtCodigoProductoKeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtCodigoProductoKeyPressed

    private void txtCodigoProductoKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtCodigoProductoKeyReleased
        if (evt.getKeyCode() == KeyEvent.VK_ENTER) {
            cargarInsumoArmado(txtCodigoProducto.getText().replace("'", "//"));
        } else if (Utilidades.esTeclaMultiplicar(evt, txtCodigoProducto.getText())) {
            asignarCantidad(txtCodigoProducto, txtCantidadArmado);
        }
    }//GEN-LAST:event_txtCodigoProductoKeyReleased

    private void asignarCantidad(JTextField campoCodigo, JTextField campoCantidad) {
        BigDecimal cantidad = Utilidades.obtenerCantidadMultiplicar(campoCodigo.getText());
        campoCantidad.setText(Utilidades.formatearCantidadVista(cantidad));
        campoCodigo.setText("");
    }

    private String cantidadEstablecida(JTextField campoCantidad) {
        return Utilidades.formatearCantidad(Utilidades.obtenerCantidadMultiplicar(campoCantidad.getText()));
    }

    private void btnBusProd3ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBusProd3ActionPerformed
        ventanaInsumosArmado("");
    }//GEN-LAST:event_btnBusProd3ActionPerformed

    private void txtIdSistemaFocusLost(java.awt.event.FocusEvent evt) {//GEN-FIRST:event_txtIdSistemaFocusLost
        // TODO add your handling code here:
    }//GEN-LAST:event_txtIdSistemaFocusLost

    private void txtIdSistemaKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtIdSistemaKeyReleased
        // TODO add your handling code here:
    }//GEN-LAST:event_txtIdSistemaKeyReleased

    private void txtIdSistemaKeyTyped(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtIdSistemaKeyTyped
        // TODO add your handling code here:
    }//GEN-LAST:event_txtIdSistemaKeyTyped

    private void lbAgregarProductoDisenoKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_lbAgregarProductoDisenoKeyReleased
        // TODO add your handling code here:
    }//GEN-LAST:event_lbAgregarProductoDisenoKeyReleased

    public void calcularUtilidad() {
        BigDecimal totalCosto = big.getMoneda(txtCostoTotal.getText());
        BigDecimal utilidadMinima = Utilidades.convertirBigDecimal(txtMinima.getText());
        BigDecimal utilidadMaxima = Utilidades.convertirBigDecimal(txtMaximo.getText());

        BigDecimal valorUtilidadMinima = totalCosto
                .multiply(big.getBigDecimal(utilidadMinima).divide(big.getBigDecimal(100), 4, RoundingMode.HALF_UP))
                .add(totalCosto);

        BigDecimal valorUtilidadMaxima = totalCosto
                .multiply(big.getBigDecimal(utilidadMaxima).divide(big.getBigDecimal(100), 4, RoundingMode.HALF_UP))
                .add(totalCosto);

        txtUtilidad1.setText(big.setMoneda(valorUtilidadMinima.setScale(0, BigDecimal.ROUND_HALF_DOWN)));
        txtUtilidad2.setText(big.setMoneda(valorUtilidadMaxima.setScale(0, BigDecimal.ROUND_HALF_DOWN)));
    }

    public void calcularFilas() {
        for (int i = 0; i < tblProductos.getRowCount(); i++) {
            BigDecimal cantidad = Utilidades.convertirBigDecimal(tblProductos.getValueAt(i, 2).toString());
            actualizarCantidadEquivalente(tblProductos, i, cantidad);
            tblProductos.setValueAt(Utilidades.formatearCantidad(cantidad), i, 2);
        }
    }

    public void ventanaMedidas(String nit) {
        VistaBuscadorCatalogo buscar = BuscadoresCatalogo.medidas(instancias.getMenu(), rootPaneCheckingEnabled);
        buscar.setLocationRelativeTo(null);
        instancias.setCampoActual(txtMedida);
        txtMedida.requestFocus();
        buscar.noEncontrado(nit);
        buscar.show();
    }

    public void cargarProducto(String codigo, String cantidad, int plu) {

        for (int j = 0; j < tblProductos.getRowCount(); j++) {
            if (codigo.equalsIgnoreCase((String) tblProductos.getValueAt(j, 0))) {
                ControladorAlertas.alert("El producto ya esta cargado");
                tblProductos.setColumnSelectionInterval(3, 3);
                tblProductos.setRowSelectionInterval(j, j);
                tblProductos.editCellAt(j, 3);
                tblProductos.transferFocus();
                txtCodProducto.setText("");
                return;
            }
        }

        ModeloProducto nodo = null;
        String CodigoProd = "";
        if (codigo.equals("")) {
            CodigoProd = "";
        } else {
            nodo = daoProducto.obtenerDatosProducto(codigo, Bodegas.predeterminada());
            if (nodo.getIdSistema() != null) {
                CodigoProd = nodo.getIdSistema();
            }
        }

        if (!CodigoProd.equals("")) {

            if (this.plu) {
                this.plu = false;
                int cant = 0;
                if (nodo.isPluLista(2)) {
                    cant++;
                }
                if (nodo.isPluLista(3)) {
                    cant++;
                }
                if (nodo.isPluLista(4)) {
                    cant++;
                }
                if (cant > 0) {
                    VistaSeleccionarPLU pluu = new VistaSeleccionarPLU(null, true, "bdProductos");
                    pluu.setInstancias(instancias, nodo.getCodigo());
                    pluu.setOpc("diseño");
                    pluu.setVisible(true);
                    return;
                }
            }

            if (instancias.getSql().getProdActivo(nodo.getCodigo())) {
                ControladorAlertas.alertFail("Este producto esta inactivo");
            } else {
                String cant2 = "1";
                String desc = nodo.getDescripcion();
                String lista = nodo.getL1();
                switch (plu) {
                    case 2:
                        cant2 = nodo.getCantidadLista(2).toPlainString();
                        desc = nodo.getDescripcionLista(2);
                        lista = nodo.getPrecioLista(2).toPlainString();
                        break;
                    case 3:
                        cant2 = nodo.getCantidadLista(3).toPlainString();
                        desc = nodo.getDescripcionLista(3);
                        lista = nodo.getPrecioLista(3).toPlainString();
                        break;
                    case 4:
                        cant2 = nodo.getCantidadLista(4).toPlainString();
                        desc = nodo.getDescripcionLista(4);
                        lista = nodo.getPrecioLista(4).toPlainString();
                        break;
                }

                if (cantidad.contains(".")) {
                    cantidad = cantidad.replace(".", ",");
                }

                BigDecimal ponderado = BigDecimal.ZERO;
                BigDecimal ultimoCosto = BigDecimal.ZERO;
                try {
                    UltimoPonderado ultimoPonderado = servicioActualizacionPonderado.obtenerUltimoPonderado(nodo.getIdSistema());
                    ponderado = ultimoPonderado.getNuevoPonderado();
                    ultimoCosto = ultimoPonderado.getUltimoCosto();
                } catch (SQLException ex) {
                    Logger.getLogger(VistaInventarioInicial.class.getName()).log(Level.SEVERE, null, ex);
                }

                modeloPro.addRow(new Object[]{nodo.getIdSistema(), desc, cantidad, plu, (big.getBigDecimal(cant2).multiply(big.getMoneda(cantidad))),
                    false, big.setMoneda(ponderado), big.setMoneda(ultimoCosto)});

                calcularCostoDiseno();

                tblProductos.setColumnSelectionInterval(2, 2);
                tblProductos.setRowSelectionInterval(tblProductos.getRowCount() - 1, tblProductos.getRowCount() - 1);
                tblProductos.editCellAt(tblProductos.getRowCount() - 1, 2);
                tblProductos.transferFocus();

                txtCodProducto.setText("");
                txtCantidadDiseno.setText(DatosMaestra.getCantidadEstablecidaAlCargar());
            }
            return;
        }
        ventanaProductos(codigo);

    }

    public void ventanaProductos(String codigo) {
        VistaBuscadorProductos buscar = new VistaBuscadorProductos(instancias.getMenu(), rootPaneCheckingEnabled, false, "");
        buscar.setOpc("diseño");
        buscar.setLocationRelativeTo(null);
        instancias.setBusProductos(buscar);
        instancias.setCampoActual(txtCodProducto);
        txtCodProducto.requestFocus();
//        buscar.setInstancia(instancias);
        buscar.noEncontrado(codigo);
        buscar.show();
    }

    public void ventanaProductos2() {
        VistaBuscadorProductos buscar = new VistaBuscadorProductos(instancias.getMenu(), rootPaneCheckingEnabled, false, "desdeCosteo");
        buscar.setLocationRelativeTo(null);
        instancias.setBusProductos(buscar);
        instancias.setCampoActual(txtCodigo);
        txtCodigo.requestFocus();
//        buscar.setInstancia(instancias);
        buscar.show();
    }

    public void cargarProductoDiseno(String codigoProducto) {
        ModeloProducto nodo = daoProducto.obtenerDatosProducto(codigoProducto.replace("'", "//"), Bodegas.predeterminada());

        if (nodo.getCodigo() == null) {
            ventanaProductos2();
            return;
        }

        btnBusProd.setEnabled(true);
        txtCodProducto.setEnabled(true);
        txtCodigo.setEditable(false);
        txtCodigo.setText(nodo.getCodigo());
        txtDescripcion.setText(nodo.getDescripcion());

        try {
            String grupo = instancias.getSql().getDatosGrupoNombre(nodo.getGrupo());
            txtGrupo.setSelectedItem(grupo);
        } catch (Exception e) {
        }

        txtImpoconsumo.setText(nodo.getImpoconsumoVenta());
        txtIva.setText(nodo.getIva());
        txtL1.setText(big.setMoneda(big.getBigDecimal(nodo.getL1())));
        txtL2.setText(big.setMoneda(big.getBigDecimal(nodo.getPrecioLista(2))));
        txtL3.setText(big.setMoneda(big.getBigDecimal(nodo.getPrecioLista(3))));
        txtL4.setText(big.setMoneda(big.getBigDecimal(nodo.getPrecioLista(4))));
        txtPuntoMinimo.setText(nodo.getMinimo());
        txtMedida.setText(nodo.getUnd());
        txtDescripcion.requestFocus();
        btnActualizar.setEnabled(true);
        btnGuardar.setEnabled(false);

        if (nodo.getUsuario().equals(TipoProducto.PRODUCTO_DISENADO.getValue())) {
            chkManejarInventario.setSelected(true);
        } else {
            chkManejarInventario.setSelected(false);
        }

        txtInventario.setText(Utilidades.formatearCantidad(nodo.getFisicoInventario()));
        modeloPro = instancias.getSql().getProductosCosteo(nodo.getIdSistema());
        tblProductos.setModel(modeloPro);

        formatearFilasCosteo(tblProductos);
        configurarColumnasCosteo(tblProductos);
        calcularCostoDiseno();
    }

    private void formatearFilasCosteo(JTable tabla) {
        for (int i = 0; i < tabla.getRowCount(); i++) {
            tabla.setValueAt(big.setMoneda(big.getMoneda(tabla.getValueAt(i, 6).toString().replace(".", ","))), i, 6);
            tabla.setValueAt(big.setMoneda(big.getMoneda(tabla.getValueAt(i, 7).toString().replace(".", ","))), i, 7);
            tabla.setValueAt(Utilidades.formatearCantidad(tabla.getValueAt(i, 2).toString()), i, 2);
            tabla.setValueAt(Utilidades.formatearCantidad(tabla.getValueAt(i, 4).toString()), i, 4);

            BigDecimal valor = big.getMoneda(tabla.getValueAt(i, 6).toString());
            BigDecimal cantidad = Utilidades.convertirBigDecimal(tabla.getValueAt(i, 4).toString());
            BigDecimal total = cantidad.multiply(valor);
            tabla.setValueAt(big.setMoneda(total), i, 8);
        }
    }

    private void actualizarCantidadEquivalente(JTable tabla, int fila, BigDecimal cantidad) {
        String codigo = tabla.getValueAt(fila, 0).toString();
        String nivel = tabla.getValueAt(fila, 3).toString();

        if ("1".equals(nivel)) {
            tabla.setValueAt(Utilidades.formatearCantidad(cantidad), fila, 4);
            return;
        }

        if ("2".equals(nivel) || "3".equals(nivel) || "4".equals(nivel)) {
            BigDecimal equivalente = cantidad.multiply(factorConversion(codigo, Integer.parseInt(nivel)));
            tabla.setValueAt(Utilidades.formatearCantidad(equivalente), fila, 4);
        }
    }

    private BigDecimal factorConversion(String codigo, int nivel) {
        ModeloProducto producto = daoProducto.obtenerDatosProducto(codigo, Bodegas.predeterminada());
        switch (nivel) {
            case 2:
                return big.getMoneda(producto.getCantidadLista(2).toPlainString());
            case 3:
                return big.getMoneda(producto.getCantidadLista(3).toPlainString());
            default:
                return big.getMoneda(producto.getCantidadLista(4).toPlainString());
        }
    }

    private void configurarColumnasCosteo(JTable tabla) {
        if (tabla.getColumnModel().getColumnCount() <= 0) {
            return;
        }

        fijarAnchoColumna(tabla, 0, 0, 0, 0);
        fijarAnchoColumna(tabla, 2, 40, 80, 100);
        fijarAnchoColumna(tabla, 3, 0, 0, 0);
        fijarAnchoColumna(tabla, 4, 0, 0, 0);

        int anchoCambio = instancias.getConfiguraciones().isRestaurante() ? 80 : 0;
        fijarAnchoColumna(tabla, 5, anchoCambio, anchoCambio, anchoCambio);

        for (int columna = 6; columna <= 8; columna++) {
            fijarAnchoColumna(tabla, columna, 90, 140, 170);
        }
        Vista.Estilos.EstiloFormulario.anchoMinimoEncabezados(tabla);
    }

    private void fijarAnchoColumna(JTable tabla, int indice, int minimo, int preferido, int maximo) {
        javax.swing.table.TableColumn columna = tabla.getColumnModel().getColumn(indice);
        columna.setMinWidth(0);
        columna.setMaxWidth(maximo);
        columna.setMinWidth(minimo);
        columna.setPreferredWidth(preferido);
    }

    public void calcularCostoDiseno() {
        BigDecimal total = BigDecimal.ZERO;
        for (int i = 0; i < tblProductos.getRowCount(); i++) {
            BigDecimal cantidad = Utilidades.convertirBigDecimal(tblProductos.getValueAt(i, 2).toString());
            BigDecimal valor = big.getMoneda(tblProductos.getValueAt(i, 6).toString());
            BigDecimal subtotal = cantidad.multiply(valor);
            tblProductos.setValueAt(big.setMoneda(subtotal), i, 8);
            total = total.add(subtotal);
        }

        tblProductos.removeEditor();
        txtCostoTotal.setText(big.setMoneda(total));
        calcularUtilidad();
    }

    public void actualizarGrupos() {

        txtGrupo.removeAllItems();

        txtGrupo.addItem("");

        grupos = instancias.getSql().getRegistrosGrupos();
        for (Object[] grupo : grupos) {
            txtGrupo.addItem(grupo[1]);
        }
    }

    public void cargarProductos(Object[][] productos) {
        this.plu = false;
        String cantidadEstablecida = cantidadEstablecida(txtCantidadDiseno);

        for (int i = 0; i < productos.length; i++) {
            String codigo = productos[i][0].toString();
            String cantidad = productos[i][1].toString();
            if (cantidad.equals("0")) {
                cantidad = cantidadEstablecida;
            }
            cargarProducto(codigo, cantidad, 1);
            KeyEvent x = new KeyEvent(this, WIDTH, WIDTH, WIDTH, KeyEvent.VK_ENTER);
            tblProductosKeyReleased(x);
        }

        tblProductos.removeEditor();
        txtCodProducto.requestFocus();
    }

    private List<LineaCosteoDiseno> construirLineasCosteo(String codigoProducto, String usuario) {
        List<LineaCosteoDiseno> lineas = new ArrayList<>();

        String tipoProducto = chkManejarInventario.isSelected() ? "FACTURA" : "COSTEO";

        for (int i = 0; i < tblProductos.getRowCount(); i++) {
            lineas.add(new LineaCosteoDiseno(
                    tblProductos.getValueAt(i, 0).toString(),
                    obtenerMoneda(tblProductos, i, 2),
                    codigoProducto,
                    usuario,
                    tblProductos.getValueAt(i, 1).toString(),
                    tblProductos.getValueAt(i, 3).toString(),
                    obtenerMoneda(tblProductos, i, 4),
                    Boolean.TRUE.equals(tblProductos.getValueAt(i, 5)),
                    tipoProducto));
        }

        return lineas;
    }

    private void guardarLineasCosteo(String codigoProducto, String usuario) {
        try {
            new DaoDiseno().guardarLineasCosteo(construirLineasCosteo(codigoProducto, usuario));
        } catch (SQLException ex) {
            ControladorAlertas.alertFail("Hubo un problema al guardar el costeo del producto");
            Logger.getLogger(VistaDiseno.class.getName()).log(Level.SEVERE, null, ex);
        }
    }

    private BigDecimal obtenerMoneda(JTable tabla, int fila, int columna) {
        try {
            return big.getMoneda(String.valueOf(tabla.getValueAt(fila, columna)));
        } catch (Exception e) {
            return BigDecimal.ZERO;
        }
    }

    private JTable tablaActiva() {
        return tabContenedor.getSelectedIndex() == TAB_ARMADO ? tblProductosArmado : tblProductos;
    }

    private BigDecimal unidadesArmar() {
        return Utilidades.convertirBigDecimal(String.valueOf(spCantidad.getValue()));
    }

    private void limpiarArmado() {
        lbNoFactura.setText(servicioArmado.siguienteConsecutivo());
        idSistemaArmado = "";

        vaciarTabla(tblProductosArmado);

        txtCodigoArmado.setEditable(true);
        txtCodigoArmado.setText("");
        txtDescripcionArmado.setText("");
        txtCodigoProducto.setText("");
        txtCantidadArmado.setText(DatosMaestra.getCantidadEstablecidaAlCargar());
        txtIdSistema.setText("");
        spCantidad.setValue(1);

        // después del spinner: cambiarlo dispara el recálculo del costo
        txtValor2.setText("0");
        txtValor3.setText("0");

        btnGuardar1.setEnabled(false);
        btnBusProd3.setEnabled(false);
        txtCodigoProducto.setEnabled(false);
        txtCodigoArmado.requestFocus();
    }

    private void vaciarTabla(JTable tabla) {
        DefaultTableModel modelo = (DefaultTableModel) tabla.getModel();

        while (modelo.getRowCount() > 0) {
            modelo.removeRow(0);
        }
    }

    public void cargarProductoArmado(String codigo) {
        if (codigo == null || codigo.trim().isEmpty()) {
            ControladorAlertas.alert("Debe ingresar el codigo");
            return;
        }

        ModeloProducto nodo = daoProducto.obtenerDatosProducto(codigo, Bodegas.predeterminada());

        if (nodo.getIdSistema() == null) {
            ControladorAlertas.alertFail("El producto no existe");
            return;
        }

        if (!puedeArmarse(nodo)) {
            return;
        }

        idSistemaArmado = nodo.getIdSistema();

        txtCodigoArmado.setEditable(false);
        txtCodigoArmado.setText(nodo.getCodigo());
        txtIdSistema.setText(nodo.getIdSistema());
        txtDescripcionArmado.setText(nodo.getDescripcion());

        tblProductosArmado.setModel(instancias.getSql().getProductosCosteo(nodo.getIdSistema()));
        formatearFilasCosteo(tblProductosArmado);
        configurarColumnasCosteo(tblProductosArmado);

        btnGuardar1.setEnabled(true);
        btnBusProd3.setEnabled(true);
        txtCodigoProducto.setEnabled(true);
        txtDescripcionArmado.requestFocus();

        calcularCostoArmado();
    }

    private boolean puedeArmarse(ModeloProducto producto) {
        String tipo = producto.getUsuario() == null ? "" : producto.getUsuario().trim();

        if (TipoProducto.PRODUCTO_COSTEADO.getValue().equalsIgnoreCase(tipo)) {
            return true;
        }

        if (TipoProducto.PRODUCTO_DISENADO.getValue().equalsIgnoreCase(tipo)) {
            ControladorAlertas.alert("Este diseño no maneja inventario propio: sus insumos se descuentan al facturar, no se arma");
            return false;
        }

        ControladorAlertas.alert("Solo se pueden armar diseños que manejen inventario propio");
        return false;
    }

    public void cargarCodigoArmado(String codigo) {
        if (!tabContenedor.isEnabledAt(TAB_ARMADO)) {
            return;
        }

        cargarProductoArmado(codigo);
        seleccionarPestanaArmado();
    }

    private void cargarInsumoArmado(String codigo) {
        if (codigo == null || codigo.trim().isEmpty()) {
            ventanaInsumosArmado("");
            return;
        }

        ModeloProducto insumo = daoProducto.obtenerDatosProducto(codigo, Bodegas.predeterminada());

        if (insumo.getIdSistema() == null) {
            ventanaInsumosArmado(codigo);
            return;
        }

        if (insumoYaCargado(insumo.getIdSistema())) {
            return;
        }

        if (instancias.getSql().getProdActivo(insumo.getIdSistema())) {
            ControladorAlertas.alertFail("Este producto esta inactivo");
            return;
        }

        agregarInsumoArmado(insumo);
    }

    private boolean insumoYaCargado(String idSistema) {
        for (int i = 0; i < tblProductosArmado.getRowCount(); i++) {
            if (!idSistema.equalsIgnoreCase(String.valueOf(tblProductosArmado.getValueAt(i, 0)))) {
                continue;
            }

            ControladorAlertas.alert("El producto ya esta cargado");
            editarCantidadInsumo(i);
            return true;
        }

        return false;
    }

    private void agregarInsumoArmado(ModeloProducto insumo) {
        BigDecimal ponderado = BigDecimal.ZERO;
        BigDecimal ultimoCosto = BigDecimal.ZERO;

        try {
            UltimoPonderado ultimoPonderado = servicioActualizacionPonderado.obtenerUltimoPonderado(insumo.getIdSistema());
            ponderado = ultimoPonderado.getNuevoPonderado();
            ultimoCosto = ultimoPonderado.getUltimoCosto();
        } catch (SQLException ex) {
            Logger.getLogger(VistaDiseno.class.getName()).log(Level.SEVERE, null, ex);
        }

        String cantidad = cantidadEstablecida(txtCantidadArmado);

        ((DefaultTableModel) tblProductosArmado.getModel()).addRow(new Object[]{
            insumo.getIdSistema(), insumo.getDescripcion(), cantidad, "1", cantidad,
            Boolean.FALSE, big.setMoneda(ponderado), big.setMoneda(ultimoCosto), big.setMoneda(ponderado)});

        txtCantidadArmado.setText(DatosMaestra.getCantidadEstablecidaAlCargar());
        calcularCostoArmado();
        editarCantidadInsumo(tblProductosArmado.getRowCount() - 1);
    }

    private void editarCantidadInsumo(int fila) {
        txtCodigoProducto.setText("");
        tblProductosArmado.setColumnSelectionInterval(2, 2);
        tblProductosArmado.setRowSelectionInterval(fila, fila);
        tblProductosArmado.editCellAt(fila, 2);
        tblProductosArmado.transferFocus();
    }

    private void calcularCostoArmado() {
        tblProductosArmado.removeEditor();

        BigDecimal costoUnidad = BigDecimal.ZERO;

        for (int i = 0; i < tblProductosArmado.getRowCount(); i++) {
            BigDecimal subtotal = costoInsumoPorUnidad(i);
            tblProductosArmado.setValueAt(big.setMoneda(subtotal), i, 8);
            costoUnidad = costoUnidad.add(subtotal);
        }

        txtValor2.setText(big.setMoneda(costoUnidad));
        txtValor3.setText(big.setMoneda(costoUnidad.multiply(unidadesArmar())));
    }

    private BigDecimal costoInsumoPorUnidad(int fila) {
        BigDecimal cantidad = Utilidades.convertirBigDecimal(String.valueOf(tblProductosArmado.getValueAt(fila, 2)));
        return cantidad.multiply(obtenerMoneda(tblProductosArmado, fila, 6));
    }

    private void guardarArmado() {
        tblProductosArmado.removeEditor();

        if (idSistemaArmado.isEmpty()) {
            ControladorAlertas.alertFail("Debe seleccionar el producto a armar");
            return;
        }

        if (tblProductosArmado.getRowCount() == 0) {
            ControladorAlertas.alertFail("No ha añadido ningun producto");
            return;
        }

        for (int i = 0; i < tblProductosArmado.getRowCount(); i++) {
            BigDecimal cantidad = Utilidades.convertirBigDecimal(String.valueOf(tblProductosArmado.getValueAt(i, 2)));

            if (cantidad.compareTo(BigDecimal.ZERO) <= 0) {
                ControladorAlertas.alertFail("Todos los productos deben de tener cantidad");
                return;
            }

            actualizarCantidadEquivalente(tblProductosArmado, i, cantidad);
            tblProductosArmado.setValueAt(Utilidades.formatearCantidad(cantidad), i, 2);
        }

        calcularCostoArmado();

        if (!ControladorAlertas.option("¿Desea continuar?")) {
            return;
        }

        String documento;
        try {
            documento = servicioArmado.armar(construirArmado());
        } catch (SQLException | RuntimeException ex) {
            Logger.getLogger(VistaDiseno.class.getName()).log(Level.SEVERE, null, ex);
            ControladorAlertas.alertFail("Error al guardar el armado: " + ex.getMessage());
            return;
        }

        imprimirArmado(documento, "¿Desea imprimir el armado?");
        ControladorAlertas.alertSuccess("Armado guardado con exito");
        limpiarArmado();
    }

    private ModeloArmado construirArmado() {
        ModeloArmado armado = new ModeloArmado();
        armado.setProducto(idSistemaArmado);
        armado.setIdBodega(Bodegas.predeterminada());
        armado.setUnidades(unidadesArmar());
        armado.setCostoTotal(big.getMoneda(txtValor3.getText()));

        for (int i = 0; i < tblProductosArmado.getRowCount(); i++) {
            BigDecimal cantidadUnitaria = Utilidades.convertirBigDecimal(String.valueOf(tblProductosArmado.getValueAt(i, 4)));

            armado.agregarLinea(new LineaArmado(
                    String.valueOf(tblProductosArmado.getValueAt(i, 0)),
                    cantidadUnitaria,
                    cantidadUnitaria.multiply(armado.getUnidades()),
                    costoInsumoPorUnidad(i).multiply(armado.getUnidades())));
        }

        return armado;
    }

    private void imprimirArmado(String documento, String pregunta) {
        if (pregunta != null && !ControladorAlertas.option(pregunta)) {
            return;
        }

        String tipo = "pos".equals(DatosMaestra.getTipoImpresionPredeterminado()) ? "Pos" : "";
        new GeneradorReporteArmado(instancias).ver_Armado(documento, tipo);
    }

    public void ventanaProductosArmado() {
        VistaBuscadorProductos buscar = new VistaBuscadorProductos(instancias.getMenu(), rootPaneCheckingEnabled, false, "desdeCosteo");
        buscar.setLocationRelativeTo(null);
        instancias.setBusProductos(buscar);
        instancias.setCampoActual(txtCodigoArmado);
        txtCodigoArmado.requestFocus();
        buscar.show();
    }

    public void ventanaInsumosArmado(String codigo) {
        VistaBuscadorProductos buscar = new VistaBuscadorProductos(instancias.getMenu(), rootPaneCheckingEnabled, false, "");
        buscar.setLocationRelativeTo(null);
        instancias.setBusProductos(buscar);
        instancias.setCampoActual(txtCodigoProducto);
        txtCodigoProducto.requestFocus();
        buscar.noEncontrado(codigo);
        buscar.show();
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private Vista.Estilos.Componentes.BotonAccion btnActualizar;
    private Vista.Estilos.Componentes.BotonAccion btnBusProd;
    private Vista.Estilos.Componentes.BotonAccion btnBusProd1;
    private Vista.Estilos.Componentes.BotonAccion btnBusProd2;
    private Vista.Estilos.Componentes.BotonAccion btnBusProd3;
    private Vista.Estilos.Componentes.BotonAccion btnGuardar;
    private Vista.Estilos.Componentes.BotonAccion btnGuardar1;
    private Vista.Estilos.Componentes.BotonAccion btnNuevo;
    private Vista.Estilos.Componentes.BotonAccion btnNuevo1;
    private javax.swing.ButtonGroup buttonGroup1;
    private javax.swing.JCheckBox chkManejarInventario;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private Vista.Estilos.Componentes.PanelTarjeta jPanel3;
    private javax.swing.JPanel jPanel5;
    private javax.swing.JPopupMenu jPopupMenu1;
    private javax.swing.JSeparator jSeparator1;
    private javax.swing.JSeparator jSeparator2;
    private Vista.Estilos.Componentes.Etiqueta lbAgregarProductoDiseno;
    private Vista.Estilos.Componentes.Etiqueta lbCantidad;
    private Vista.Estilos.Componentes.Etiqueta lbCantidadArmado;
    private Vista.Estilos.Componentes.Etiqueta lbCantidadDiseno;
    private Vista.Estilos.Componentes.Etiqueta lbCiudad;
    private Vista.Estilos.Componentes.Etiqueta lbCodigo;
    private Vista.Estilos.Componentes.Etiqueta lbCostoTotal;
    private Vista.Estilos.Componentes.Etiqueta lbCostoUnidad;
    private Vista.Estilos.Componentes.Etiqueta lbCupo;
    private Vista.Estilos.Componentes.Etiqueta lbCupo1;
    private Vista.Estilos.Componentes.Etiqueta lbCupo2;
    private Vista.Estilos.Componentes.Etiqueta lbDepartamento;
    private Vista.Estilos.Componentes.Etiqueta lbDepartamento2;
    private Vista.Estilos.Componentes.Etiqueta lbDepartamento4;
    private Vista.Estilos.Componentes.Etiqueta lbDescripcion;
    private Vista.Estilos.Componentes.Etiqueta lbEmail;
    private Vista.Estilos.Componentes.Etiqueta lbEmail1;
    private Vista.Estilos.Componentes.Etiqueta lbFacturaNo;
    private Vista.Estilos.Componentes.Etiqueta lbFecha;
    private Vista.Estilos.Componentes.Etiqueta lbNit;
    private Vista.Estilos.Componentes.Etiqueta lbNit7;
    private Vista.Estilos.Componentes.Etiqueta lbNit8;
    private Vista.Estilos.Componentes.Etiqueta lbNoFactura;
    private Vista.Estilos.Componentes.Etiqueta lbRazon;
    private Vista.Estilos.Componentes.Etiqueta lbRazon1;
    private Vista.Estilos.Componentes.Etiqueta lbTelefono;
    private javax.swing.JPanel pnlArmadoProducto;
    private javax.swing.JPanel pnlDisenoProducto;
    private Vista.Estilos.Componentes.PanelTarjeta pnlInformacionDiseno;
    private Vista.Estilos.Componentes.PanelTarjeta pnlValores;
    private javax.swing.JMenuItem popBorrar;
    private javax.swing.JScrollPane scrFormulario;
    private javax.swing.JScrollPane scrProductos;
    private javax.swing.JScrollPane scrProductos1;
    private javax.swing.JSpinner spCantidad;
    private javax.swing.JTabbedPane tabContenedor;
    private Vista.Estilos.Componentes.TablaEstilo tblProductos;
    private Vista.Estilos.Componentes.TablaEstilo tblProductosArmado;
    private Vista.Estilos.Componentes.CampoTexto txtCantidadArmado;
    private Vista.Estilos.Componentes.CampoTexto txtCantidadDiseno;
    private Vista.Estilos.Componentes.CampoTexto txtCodProducto;
    private Vista.Estilos.Componentes.CampoTexto txtCodigo;
    private Vista.Estilos.Componentes.CampoTexto txtCodigoArmado;
    private Vista.Estilos.Componentes.CampoTexto txtCodigoProducto;
    private Vista.Estilos.Componentes.CampoTexto txtCostoTotal;
    private Vista.Estilos.Componentes.CampoTexto txtDescripcion;
    private Vista.Estilos.Componentes.CampoTexto txtDescripcionArmado;
    private Vista.Estilos.Componentes.CampoLista txtGrupo;
    private Vista.Estilos.Componentes.CampoTexto txtIdSistema;
    private Vista.Estilos.Componentes.CampoTexto txtImpoconsumo;
    private Vista.Estilos.Componentes.CampoTexto txtInventario;
    private Vista.Estilos.Componentes.CampoTexto txtIva;
    private Vista.Estilos.Componentes.CampoTexto txtL1;
    private Vista.Estilos.Componentes.CampoTexto txtL2;
    private Vista.Estilos.Componentes.CampoTexto txtL3;
    private Vista.Estilos.Componentes.CampoTexto txtL4;
    private Vista.Estilos.Componentes.CampoTexto txtMaximo;
    private Vista.Estilos.Componentes.CampoTexto txtMedida;
    private Vista.Estilos.Componentes.CampoTexto txtMinima;
    private Vista.Estilos.Componentes.CampoTexto txtPuntoMinimo;
    private Vista.Estilos.Componentes.CampoTexto txtUtilidad1;
    private Vista.Estilos.Componentes.CampoTexto txtUtilidad2;
    private Vista.Estilos.Componentes.CampoTexto txtValor2;
    private Vista.Estilos.Componentes.CampoTexto txtValor3;
    // End of variables declaration//GEN-END:variables
}
