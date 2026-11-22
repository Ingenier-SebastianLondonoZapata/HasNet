package Vista.Restaurante;

import Controlador.Alertas.ControladorAlertas;

import Utilidades.Contactos.Bodegas;

import Dao.Productos.DaoProducto;

import Utilidades.Utilidades;
import clases.Instancias;
import Modelo.Productos.ModeloProducto;
import Modelo.Contactos.ModeloContacto;
import Vista.Productos.VistaBuscadorProductos;
import java.awt.event.KeyEvent;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JComponent;
import javax.swing.KeyStroke;
import javax.swing.table.DefaultTableModel;

public class VistaProductosCambio extends javax.swing.JDialog {

    private static final String TITULO = "Productos para cambio";
    private static final String DISENO_SIN_NOMBRE = "DISEÑO SIN NOMBRE";
    private static final String CANTIDAD_INICIAL = "1";
    private static final int COLUMNA_ID = 0;
    private static final int COLUMNA_DESCRIPCION = 1;
    private static final int COLUMNA_CANTIDAD = 2;

    private final DaoProducto daoProducto = new DaoProducto();
    private final Instancias instancias = Instancias.getInstancias();
    private final DefaultTableModel modelo;
    private final boolean modoCambio;
    private final String idProducto;
    private final ModeloProducto diseno;
    private final int filaPreparacion;

    public static VistaProductosCambio paraDiseno(String idProducto, String descripcionProducto, String codigoDiseno, String descripcionDiseno) {
        VistaProductosCambio vista = new VistaProductosCambio(false, idProducto, codigoDiseno, -1);
        vista.configurarDiseno(descripcionProducto, descripcionDiseno);
        return vista;
    }

    public static VistaProductosCambio paraPreparacion(String idProducto, String codigoPrincipal, int fila, String descripcionActual) {
        VistaProductosCambio vista = new VistaProductosCambio(true, idProducto, codigoPrincipal, fila);
        vista.configurarCambio(descripcionActual);
        return vista;
    }

    private VistaProductosCambio(boolean modoCambio, String idProducto, String codigoPrincipal, int filaPreparacion) {
        super((java.awt.Frame) null, true);
        initComponents();

        this.modelo = (DefaultTableModel) tblListado.getModel();
        this.modoCambio = modoCambio;
        this.idProducto = idProducto;
        this.filaPreparacion = filaPreparacion;
        this.diseno = estaVacio(codigoPrincipal) ? null : daoProducto.obtenerDatosProducto(codigoPrincipal, Bodegas.predeterminada());

        setTitle(TITULO);
        construirDiseno();
        getRootPane().registerKeyboardAction(e -> dispose(), KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), JComponent.WHEN_ANCESTOR_OF_FOCUSED_COMPONENT);
    }

    private void configurarDiseno(String descripcionProducto, String descripcionDiseno) {
        lbEncabezado.setText("OPCIONES DE CAMBIO DEL DISEÑO");
        lbProducto.setText(primeroConTexto(descripcionDiseno, descripcionDe(diseno), DISENO_SIN_NOMBRE));
        txtNombre.setText(primeroConTexto(descripcionProducto, descripcionDe(producto(idProducto)), idProducto));
        lbVacio.setText("<html><center>Aún no hay opciones de cambio para este producto.<br>"
                + "Busque un producto arriba para agregarlo.</center></html>");
        lbAyuda.setText("Edite la cantidad directamente en la tabla");
        lbAviso.setVisible(!disenoGuardado());
        if (disenoGuardado()) {
            cargarRelacionados();
        }
        finalizarConfiguracion();
        txtCod.requestFocusInWindow();
    }

    private void configurarCambio(String descripcionActual) {
        lbEncabezado.setText("CAMBIAR PRODUCTO");
        lbProducto.setText(descripcionActual);
        pnlSuperior.setVisible(false);
        btnQuitar.setVisible(false);
        btnGuardar.setText("CARGAR");
        lbVacio.setText("<html><center>Este producto no tiene opciones de cambio configuradas.</center></html>");
        lbAyuda.setText("Doble clic sobre una opción para cambiarla");

        if (disenoGuardado()) {
            agregarProductoOriginal();
            cargarRelacionados();
        }
        quitarFilaPorDescripcion(descripcionActual);
        finalizarConfiguracion();
    }

    private void finalizarConfiguracion() {
        actualizarEstadoVacio();
        if (modelo.getRowCount() > 0) {
            tblListado.setRowSelectionInterval(0, 0);
        }
        pack();
        setLocationRelativeTo(null);
    }

    private static final java.awt.Color COLOR_ENCABEZADO = new java.awt.Color(44, 62, 80);
    private static final java.awt.Color COLOR_ENCABEZADO_SECUNDARIO = new java.awt.Color(174, 214, 241);
    private static final java.awt.Color COLOR_BORDE = new java.awt.Color(220, 224, 230);
    private static final java.awt.Color COLOR_FONDO_SUAVE = new java.awt.Color(247, 249, 250);
    private static final java.awt.Color COLOR_TEXTO_SECUNDARIO = new java.awt.Color(120, 130, 140);
    private static final java.awt.Color COLOR_GUARDAR = new java.awt.Color(46, 204, 113);
    private static final java.awt.Color COLOR_QUITAR = new java.awt.Color(241, 148, 138);
    private static final java.awt.Color COLOR_CANCELAR = new java.awt.Color(220, 223, 228);
    private static final String TARJETA_TABLA = "tabla";
    private static final String TARJETA_VACIA = "vacia";

    private final javax.swing.JLabel lbEncabezado = new javax.swing.JLabel();
    private final javax.swing.JLabel lbVacio = new javax.swing.JLabel("", javax.swing.SwingConstants.CENTER);
    private final javax.swing.JLabel lbAyuda = new javax.swing.JLabel();
    private final javax.swing.JLabel lbAviso = new javax.swing.JLabel(
            "Guarde el diseño para poder registrar sus opciones de cambio.");
    private final javax.swing.JPanel pnlSuperior = new javax.swing.JPanel();
    private final javax.swing.JPanel pnlTarjetaProducto =new javax.swing.JPanel(new java.awt.BorderLayout(0, 2));
    private final javax.swing.JPanel pnlBusqueda = new javax.swing.JPanel(new java.awt.BorderLayout(0, 6));
    private final java.awt.CardLayout tarjetasTabla = new java.awt.CardLayout();
    private final javax.swing.JPanel pnlContenidoTabla = new javax.swing.JPanel(tarjetasTabla);
    private final javax.swing.JButton btnQuitar = new javax.swing.JButton("QUITAR");
    private final javax.swing.JButton btnCancelar = new javax.swing.JButton("CANCELAR");
    private final javax.swing.JButton btnBuscar = new javax.swing.JButton();

    private void construirDiseno() {
        javax.swing.JPanel raiz = new javax.swing.JPanel(new java.awt.BorderLayout());
        raiz.setBackground(java.awt.Color.WHITE);
        raiz.add(construirEncabezado(), java.awt.BorderLayout.NORTH);
        raiz.add(construirCuerpo(), java.awt.BorderLayout.CENTER);
        raiz.add(construirPie(), java.awt.BorderLayout.SOUTH);
        setContentPane(raiz);
        setResizable(false);
        raiz.setPreferredSize(new java.awt.Dimension(640, 600));

        estilizarTabla();
        modelo.addTableModelListener(e -> actualizarEstadoVacio());
    }

    private javax.swing.JPanel construirEncabezado() {
        javax.swing.JPanel encabezado = new javax.swing.JPanel();
        encabezado.setLayout(new javax.swing.BoxLayout(encabezado, javax.swing.BoxLayout.Y_AXIS));
        encabezado.setBackground(COLOR_ENCABEZADO);
        encabezado.setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 22, 16, 22));

        lbEncabezado.setFont(new java.awt.Font("Century Gothic", java.awt.Font.BOLD, 12));
        lbEncabezado.setForeground(COLOR_ENCABEZADO_SECUNDARIO);
        lbProducto.setFont(new java.awt.Font("Century Gothic", java.awt.Font.BOLD, 22));
        lbProducto.setForeground(java.awt.Color.WHITE);
        lbProducto.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);

        encabezado.add(lbEncabezado);
        encabezado.add(javax.swing.Box.createVerticalStrut(4));
        encabezado.add(lbProducto);
        return encabezado;
    }

    private javax.swing.JPanel construirCuerpo() {
        javax.swing.JPanel cuerpo = new javax.swing.JPanel(new java.awt.BorderLayout(0, 12));
        cuerpo.setBackground(java.awt.Color.WHITE);
        cuerpo.setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 22, 12, 22));

        pnlSuperior.setLayout(new javax.swing.BoxLayout(pnlSuperior, javax.swing.BoxLayout.Y_AXIS));
        pnlSuperior.setOpaque(false);
        javax.swing.JPanel superior = pnlSuperior;

        lbAviso.setOpaque(true);
        lbAviso.setBackground(new java.awt.Color(254, 245, 231));
        lbAviso.setForeground(new java.awt.Color(156, 100, 12));
        lbAviso.setFont(new java.awt.Font("Arial", java.awt.Font.BOLD, 13));
        lbAviso.setBorder(javax.swing.BorderFactory.createCompoundBorder(
                javax.swing.BorderFactory.createLineBorder(new java.awt.Color(245, 203, 167)),
                javax.swing.BorderFactory.createEmptyBorder(8, 12, 8, 12)));
        lbAviso.setAlignmentX(java.awt.Component.LEFT_ALIGNMENT);
        lbAviso.setMaximumSize(new java.awt.Dimension(Integer.MAX_VALUE, 40));

        pnlTarjetaProducto.setBackground(COLOR_FONDO_SUAVE);
        pnlTarjetaProducto.setBorder(javax.swing.BorderFactory.createCompoundBorder(
                javax.swing.BorderFactory.createLineBorder(COLOR_BORDE),
                javax.swing.BorderFactory.createEmptyBorder(10, 14, 10, 14)));
        pnlTarjetaProducto.add(etiquetaSeccion("PRODUCTO DEL DISEÑO"), java.awt.BorderLayout.NORTH);
        txtNombre.setFont(new java.awt.Font("Century Gothic", java.awt.Font.BOLD, 17));
        txtNombre.setForeground(COLOR_ENCABEZADO);
        pnlTarjetaProducto.add(txtNombre, java.awt.BorderLayout.CENTER);
        pnlTarjetaProducto.setAlignmentX(java.awt.Component.LEFT_ALIGNMENT);
        pnlTarjetaProducto.setMaximumSize(new java.awt.Dimension(Integer.MAX_VALUE, 70));

        pnlBusqueda.setOpaque(false);
        pnlBusqueda.add(etiquetaSeccion("AGREGAR OPCIÓN DE CAMBIO"), java.awt.BorderLayout.NORTH);
        javax.swing.JPanel filaBusqueda = new javax.swing.JPanel(new java.awt.BorderLayout(6, 0));
        filaBusqueda.setOpaque(false);
        txtCod.setFont(new java.awt.Font("Arial", java.awt.Font.PLAIN, 15));
        txtCod.setToolTipText("Escriba el código o nombre del producto y presione Enter");
        txtCod.setBorder(javax.swing.BorderFactory.createCompoundBorder(
                javax.swing.BorderFactory.createLineBorder(COLOR_BORDE),
                javax.swing.BorderFactory.createEmptyBorder(4, 8, 4, 8)));
        txtCod.setPreferredSize(new java.awt.Dimension(200, 36));
        btnBuscar.setIcon(new javax.swing.ImageIcon(getClass().getResource("/imagenes/comun/buscar1.png")));
        btnBuscar.setToolTipText("Buscar producto");
        btnBuscar.setBackground(COLOR_CANCELAR);
        btnBuscar.setFocusPainted(false);
        btnBuscar.setPreferredSize(new java.awt.Dimension(48, 36));
        btnBuscar.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
        btnBuscar.addActionListener(e -> ventanaProductos(txtCod.getText().trim()));
        filaBusqueda.add(txtCod, java.awt.BorderLayout.CENTER);
        filaBusqueda.add(btnBuscar, java.awt.BorderLayout.EAST);
        pnlBusqueda.add(filaBusqueda, java.awt.BorderLayout.CENTER);
        pnlBusqueda.setAlignmentX(java.awt.Component.LEFT_ALIGNMENT);
        pnlBusqueda.setMaximumSize(new java.awt.Dimension(Integer.MAX_VALUE, 70));

        superior.add(lbAviso);
        superior.add(javax.swing.Box.createVerticalStrut(10));
        superior.add(pnlTarjetaProducto);
        superior.add(javax.swing.Box.createVerticalStrut(12));
        superior.add(pnlBusqueda);
        cuerpo.add(superior, java.awt.BorderLayout.NORTH);

        javax.swing.JScrollPane desplazamiento = new javax.swing.JScrollPane(tblListado);
        desplazamiento.setBorder(javax.swing.BorderFactory.createLineBorder(COLOR_BORDE));
        desplazamiento.getViewport().setBackground(java.awt.Color.WHITE);

        lbVacio.setFont(new java.awt.Font("Arial", java.awt.Font.PLAIN, 14));
        lbVacio.setForeground(COLOR_TEXTO_SECUNDARIO);
        javax.swing.JPanel vacio = new javax.swing.JPanel(new java.awt.BorderLayout());
        vacio.setBackground(COLOR_FONDO_SUAVE);
        vacio.setBorder(javax.swing.BorderFactory.createDashedBorder(COLOR_BORDE, 1.5f, 6f, 4f, false));
        vacio.add(lbVacio, java.awt.BorderLayout.CENTER);

        pnlContenidoTabla.setOpaque(false);
        pnlContenidoTabla.add(desplazamiento, TARJETA_TABLA);
        pnlContenidoTabla.add(vacio, TARJETA_VACIA);
        cuerpo.add(pnlContenidoTabla, java.awt.BorderLayout.CENTER);

        lbAyuda.setFont(new java.awt.Font("Arial", java.awt.Font.ITALIC, 12));
        lbAyuda.setForeground(COLOR_TEXTO_SECUNDARIO);
        cuerpo.add(lbAyuda, java.awt.BorderLayout.SOUTH);
        return cuerpo;
    }

    private javax.swing.JPanel construirPie() {
        javax.swing.JPanel pie = new javax.swing.JPanel(new java.awt.BorderLayout());
        pie.setBackground(COLOR_FONDO_SUAVE);
        pie.setBorder(javax.swing.BorderFactory.createCompoundBorder(
                javax.swing.BorderFactory.createMatteBorder(1, 0, 0, 0, COLOR_BORDE),
                javax.swing.BorderFactory.createEmptyBorder(12, 22, 12, 22)));

        estilizarBoton(btnQuitar, COLOR_QUITAR, new java.awt.Color(120, 40, 30));
        btnQuitar.setToolTipText("Quitar la opción seleccionada");
        btnQuitar.addActionListener(e -> popBorrarActionPerformed(null));
        estilizarBoton(btnCancelar, COLOR_CANCELAR, COLOR_ENCABEZADO);
        btnCancelar.addActionListener(e -> dispose());
        estilizarBoton(btnGuardar, COLOR_GUARDAR, java.awt.Color.WHITE);
        btnGuardar.setPreferredSize(new java.awt.Dimension(150, 40));

        javax.swing.JPanel izquierda = new javax.swing.JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 0, 0));
        izquierda.setOpaque(false);
        izquierda.add(btnQuitar);
        pie.add(izquierda, java.awt.BorderLayout.WEST);

        javax.swing.JPanel botones = new javax.swing.JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT, 8, 0));
        botones.setOpaque(false);
        botones.add(btnCancelar);
        botones.add(btnGuardar);
        pie.add(botones, java.awt.BorderLayout.EAST);
        return pie;
    }

    private javax.swing.JLabel etiquetaSeccion(String texto) {
        javax.swing.JLabel etiqueta = new javax.swing.JLabel(texto);
        etiqueta.setFont(new java.awt.Font("Arial", java.awt.Font.BOLD, 11));
        etiqueta.setForeground(COLOR_TEXTO_SECUNDARIO);
        return etiqueta;
    }

    private void estilizarBoton(javax.swing.JButton boton, java.awt.Color fondo, java.awt.Color texto) {
        boton.setBackground(fondo);
        boton.setForeground(texto);
        boton.setFont(new java.awt.Font("Century Gothic", java.awt.Font.BOLD, 14));
        boton.setFocusPainted(false);
        boton.setBorder(javax.swing.BorderFactory.createEmptyBorder(8, 16, 8, 16));
        boton.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
        if (boton.getPreferredSize().height < 40) {
            boton.setPreferredSize(new java.awt.Dimension(Math.max(110, boton.getPreferredSize().width), 40));
        }
    }

    private void estilizarTabla() {
        tblListado.setFont(new java.awt.Font("Arial", java.awt.Font.PLAIN, 15));
        tblListado.setRowHeight(34);
        tblListado.setShowVerticalLines(false);
        tblListado.setGridColor(new java.awt.Color(236, 239, 242));
        tblListado.setSelectionBackground(new java.awt.Color(214, 234, 248));
        tblListado.setSelectionForeground(COLOR_ENCABEZADO);
        tblListado.setFillsViewportHeight(true);
        tblListado.setIntercellSpacing(new java.awt.Dimension(0, 1));
        tblListado.putClientProperty("terminateEditOnFocusLost", Boolean.TRUE);

        javax.swing.table.JTableHeader encabezado = tblListado.getTableHeader();
        encabezado.setFont(new java.awt.Font("Arial", java.awt.Font.BOLD, 13));
        encabezado.setBackground(new java.awt.Color(236, 240, 241));
        encabezado.setForeground(COLOR_ENCABEZADO);
        encabezado.setPreferredSize(new java.awt.Dimension(0, 32));
        tblListado.getColumnModel().getColumn(COLUMNA_DESCRIPCION).setHeaderValue("Producto");
        tblListado.getColumnModel().getColumn(COLUMNA_CANTIDAD).setHeaderValue("Cantidad");

        tblListado.getColumnModel().getColumn(COLUMNA_DESCRIPCION).setCellRenderer(new javax.swing.table.DefaultTableCellRenderer() {
            @Override
            public java.awt.Component getTableCellRendererComponent(javax.swing.JTable tabla, Object valor, boolean seleccionado,
                    boolean foco, int fila, int columna) {
                super.getTableCellRendererComponent(tabla, valor, seleccionado, false, fila, columna);
                setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 12, 0, 12));
                return this;
            }
        });
        javax.swing.table.DefaultTableCellRenderer centrado = new javax.swing.table.DefaultTableCellRenderer();
        centrado.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        javax.swing.table.TableColumn cantidad = tblListado.getColumnModel().getColumn(COLUMNA_CANTIDAD);
        cantidad.setCellRenderer(centrado);
        cantidad.setMinWidth(100);
        cantidad.setPreferredWidth(110);
        cantidad.setMaxWidth(130);

        javax.swing.JTextField editorCantidad = new javax.swing.JTextField();
        editorCantidad.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        editorCantidad.setFont(tblListado.getFont());
        cantidad.setCellEditor(new javax.swing.DefaultCellEditor(editorCantidad));
    }

    private void actualizarEstadoVacio() {
        tarjetasTabla.show(pnlContenidoTabla, modelo.getRowCount() == 0 ? TARJETA_VACIA : TARJETA_TABLA);
        btnQuitar.setEnabled(modelo.getRowCount() > 0);
    }

    private boolean disenoGuardado() {
        return diseno != null && !estaVacio(diseno.getIdSistema());
    }

    private ModeloProducto producto(String codigo) {
        return estaVacio(codigo) ? null : daoProducto.obtenerDatosProducto(codigo, Bodegas.predeterminada());
    }

    private void cargarRelacionados() {
        ModeloProducto original = producto(idProducto);
        if (original == null || estaVacio(original.getIdSistema())) {
            return;
        }
        for (Object[] relacionado : instancias.getSql().getProductosRelacionados(original.getIdSistema(), diseno.getIdSistema())) {
            modelo.addRow(new Object[]{relacionado[3], relacionado[4], relacionado[5]});
        }
    }

    private void agregarProductoOriginal() {
        ModeloProducto original = producto(idProducto);
        if (original != null && !estaVacio(original.getIdSistema())
                && instancias.getSql().getProductosRelacionados(original.getIdSistema(), diseno.getIdSistema()).length > 0) {
            modelo.addRow(new Object[]{original.getIdSistema(), original.getDescripcion(), CANTIDAD_INICIAL});
        }
    }

    private void quitarFilaPorDescripcion(String descripcion) {
        for (int i = 0; i < modelo.getRowCount(); i++) {
            if (String.valueOf(modelo.getValueAt(i, COLUMNA_DESCRIPCION)).equals(descripcion)) {
                modelo.removeRow(i);
                return;
            }
        }
    }

    private static String descripcionDe(ModeloProducto producto) {
        return producto == null ? null : producto.getDescripcion();
    }

    private static String primeroConTexto(String... opciones) {
        for (String opcion : opciones) {
            if (!estaVacio(opcion)) {
                return opcion.trim();
            }
        }
        return "";
    }

    private static boolean estaVacio(String texto) {
        return texto == null || texto.trim().isEmpty() || "null".equalsIgnoreCase(texto.trim());
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPopupMenu1 = new javax.swing.JPopupMenu();
        popBorrar = new javax.swing.JMenuItem();
        jPanel1 = new javax.swing.JPanel();
        txtCampo = new javax.swing.JTextField();
        lbSeleccionados = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblListado = new javax.swing.JTable();
        txtCod = new javax.swing.JTextField();
        btnGuardar = new javax.swing.JButton();
        jSeparator1 = new javax.swing.JSeparator();
        lbProducto = new javax.swing.JLabel();
        txtNombre = new javax.swing.JLabel();
        lbRelacionados = new javax.swing.JLabel();

        popBorrar.setFont(new java.awt.Font("Calibri", 1, 14)); // NOI18N
        popBorrar.setIcon(new javax.swing.ImageIcon(getClass().getResource("/imagenes/comun/eliminar-cancelar-icono-4935-16.png"))); // NOI18N
        popBorrar.setText("Borrar");
        popBorrar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                popBorrarActionPerformed(evt);
            }
        });
        jPopupMenu1.add(popBorrar);

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setResizable(false);

        jPanel1.setBackground(new java.awt.Color(255, 255, 255));

        txtCampo.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtCampoKeyReleased(evt);
            }
        });

        lbSeleccionados.setFont(new java.awt.Font("Century Gothic", 1, 16)); // NOI18N
        lbSeleccionados.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        lbSeleccionados.setText("Seleccionado");

        tblListado.setFont(new java.awt.Font("Century Gothic", 0, 18)); // NOI18N
        tblListado.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Codigo", "Descripcion", "Cant"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, true
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tblListado.setComponentPopupMenu(jPopupMenu1);
        tblListado.setRowHeight(27);
        tblListado.getTableHeader().setReorderingAllowed(false);
        tblListado.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tblListadoMouseClicked(evt);
            }
        });
        tblListado.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                tblListadoKeyReleased(evt);
            }
        });
        jScrollPane1.setViewportView(tblListado);
        if (tblListado.getColumnModel().getColumnCount() > 0) {
            tblListado.getColumnModel().getColumn(0).setMinWidth(0);
            tblListado.getColumnModel().getColumn(0).setPreferredWidth(0);
            tblListado.getColumnModel().getColumn(0).setMaxWidth(0);
            tblListado.getColumnModel().getColumn(2).setMinWidth(50);
            tblListado.getColumnModel().getColumn(2).setPreferredWidth(90);
            tblListado.getColumnModel().getColumn(2).setMaxWidth(130);
        }

        txtCod.setFont(new java.awt.Font("Century Gothic", 0, 24)); // NOI18N
        txtCod.setHorizontalAlignment(javax.swing.JTextField.LEFT);
        txtCod.setDisabledTextColor(new java.awt.Color(0, 0, 0));
        txtCod.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtCodKeyReleased(evt);
            }
        });

        btnGuardar.setBackground(new java.awt.Color(46, 204, 113));
        btnGuardar.setFont(new java.awt.Font("Century Gothic", 1, 16)); // NOI18N
        btnGuardar.setIcon(new javax.swing.ImageIcon(getClass().getResource("/imagenes/comun/guardar.png"))); // NOI18N
        btnGuardar.setText("GUARDAR");
        btnGuardar.setToolTipText("Ctrl+I");
        btnGuardar.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnGuardar.setHorizontalTextPosition(javax.swing.SwingConstants.LEFT);
        btnGuardar.setMargin(new java.awt.Insets(2, 14, 2, 5));
        btnGuardar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnGuardarActionPerformed(evt);
            }
        });
        btnGuardar.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                btnGuardarKeyReleased(evt);
            }
        });

        jSeparator1.setForeground(new java.awt.Color(0, 0, 0));

        lbProducto.setFont(new java.awt.Font("Century Gothic", 1, 20)); // NOI18N
        lbProducto.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lbProducto.setText("NOMBRE PRODUCTO");

        txtNombre.setFont(new java.awt.Font("Century Gothic", 1, 18)); // NOI18N
        txtNombre.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        txtNombre.setText("NOMBRE PRODUCTO SELECCIONADO");

        lbRelacionados.setFont(new java.awt.Font("Century Gothic", 1, 16)); // NOI18N
        lbRelacionados.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        lbRelacionados.setText("Relacionados");

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addContainerGap()
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jSeparator1)
                            .addComponent(lbProducto, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 507, Short.MAX_VALUE)))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(5, 5, 5)
                        .addComponent(txtCampo, javax.swing.GroupLayout.PREFERRED_SIZE, 2, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(0, 0, Short.MAX_VALUE)))
                .addContainerGap())
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                    .addComponent(lbRelacionados, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(lbSeleccionados, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(txtNombre, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addComponent(txtCod, javax.swing.GroupLayout.PREFERRED_SIZE, 278, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(0, 0, Short.MAX_VALUE)))
                .addContainerGap())
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(btnGuardar, javax.swing.GroupLayout.PREFERRED_SIZE, 151, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(181, 181, 181))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(lbProducto, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(3, 3, 3)
                .addComponent(jSeparator1, javax.swing.GroupLayout.PREFERRED_SIZE, 10, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(15, 15, 15)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(txtNombre, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(lbSeleccionados, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(5, 5, 5)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(txtCod, javax.swing.GroupLayout.PREFERRED_SIZE, 26, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lbRelacionados, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 396, Short.MAX_VALUE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(btnGuardar)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(txtCampo, javax.swing.GroupLayout.PREFERRED_SIZE, 0, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, 0))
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

    private void txtCampoKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtCampoKeyReleased
        if (evt.getKeyCode() == KeyEvent.VK_ENTER) {
            ModeloContacto nodo = instancias.getSql().getDatosTercero(txtCampo.getText());
            tblListado.setValueAt(nodo.getId(), tblListado.getSelectedRow(), 3);
            tblListado.setValueAt(nodo.getNombre(), tblListado.getSelectedRow(), 4);
        }
    }//GEN-LAST:event_txtCampoKeyReleased

    private void tblListadoKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_tblListadoKeyReleased

    }//GEN-LAST:event_tblListadoKeyReleased

    private void btnGuardarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnGuardarActionPerformed
        if (tblListado.isEditing()) {
            tblListado.getCellEditor().stopCellEditing();
        }
        if (modoCambio ? cargarCambio() : guardarRelacionados()) {
            dispose();
        }
    }//GEN-LAST:event_btnGuardarActionPerformed

    private boolean cargarCambio() {
        int fila = tblListado.getSelectedRow();
        if (fila < 0) {
            ControladorAlertas.alert("Seleccione el producto por el cual desea cambiar");
            return false;
        }
        BigDecimal cantidad = Utilidades.convertirBigDecimal(String.valueOf(tblListado.getValueAt(fila, COLUMNA_CANTIDAD)));
        instancias.getPreparacion().cambiarDeProducto(filaPreparacion, String.valueOf(tblListado.getValueAt(fila, COLUMNA_ID)),
                String.valueOf(tblListado.getValueAt(fila, COLUMNA_DESCRIPCION)), cantidad);
        return true;
    }

    private boolean guardarRelacionados() {
        if (!disenoGuardado()) {
            ControladorAlertas.alertFail("Para relacionar un cambio, el diseño ya debe estar guardado");
            return false;
        }
        if (modelo.getRowCount() == 0) {
            ControladorAlertas.alertFail("No ha cargado ningun producto relacionado");
            return false;
        }
        for (int i = 0; i < modelo.getRowCount(); i++) {
            if (cantidadValida(modelo.getValueAt(i, COLUMNA_CANTIDAD)) == null) {
                ControladorAlertas.alertFail("Ingrese cantidad válida de " + modelo.getValueAt(i, COLUMNA_DESCRIPCION));
                return false;
            }
        }

        try {
            instancias.getSql().eliminar_registro("bdRelacionados", "prod = ? and idProducto = ?", idProducto, diseno.getIdSistema());
            for (int i = 0; i < modelo.getRowCount(); i++) {
                if (!instancias.getSql().agregarProductosRelacionados(diseno.getIdSistema(), idProducto, txtNombre.getText(),
                        String.valueOf(modelo.getValueAt(i, COLUMNA_ID)), String.valueOf(modelo.getValueAt(i, COLUMNA_DESCRIPCION)),
                        cantidadValida(modelo.getValueAt(i, COLUMNA_CANTIDAD)))) {
                    ControladorAlertas.alertFail("Hubo un error al guardar los productos relacionados");
                    return false;
                }
            }
        } catch (Exception e) {
            ControladorAlertas.alertFail("Hubo un error al guardar los productos relacionados: " + e.getMessage());
            return false;
        }

        ControladorAlertas.alertSuccess("Productos guardados con exito!");
        return true;
    }

    private static String cantidadValida(Object valor) {
        if (valor == null) {
            return null;
        }
        String texto = valor.toString().trim().replace(",", ".");
        try {
            return Double.parseDouble(texto) > 0 ? texto : null;
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private void btnGuardarKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_btnGuardarKeyReleased
        // TODO add your handling code here:
    }//GEN-LAST:event_btnGuardarKeyReleased

    private void txtCodKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtCodKeyReleased
        if (evt.getKeyCode() == KeyEvent.VK_ENTER) {
            String codigo = txtCod.getText();
            cargarProducto(codigo.replace("'", "//"));
        }
    }//GEN-LAST:event_txtCodKeyReleased

    private void popBorrarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_popBorrarActionPerformed
        if (tblListado.getSelectedRow() > -1) {
            int fila = tblListado.getSelectedRow();

            DefaultTableModel modelo = (DefaultTableModel) tblListado.getModel();
            modelo.removeRow(fila);
        } else {
            ControladorAlertas.alert("Seleccione un producto");
        }
    }//GEN-LAST:event_popBorrarActionPerformed

    private void tblListadoMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tblListadoMouseClicked
        if (evt.getClickCount() > 1 && modoCambio) {
            btnGuardarActionPerformed(null);
        }
    }//GEN-LAST:event_tblListadoMouseClicked

    public void cargarProducto(String codigo) {
        ModeloProducto encontrado = producto(codigo);
        if (encontrado == null || estaVacio(encontrado.getIdSistema())) {
            ventanaProductos(codigo);
            return;
        }

        int existente = filaDe(encontrado.getIdSistema());
        if (existente >= 0) {
            ControladorAlertas.alert("El producto ya esta cargado");
            tblListado.setRowSelectionInterval(existente, existente);
            tblListado.editCellAt(existente, COLUMNA_CANTIDAD);
        } else if (encontrado.getIdSistema().equalsIgnoreCase(idProducto)) {
            ControladorAlertas.alert("No puede relacionar el mismo producto como opción de cambio");
        } else {
            agregarOpcion(encontrado);
        }
        txtCod.setText("");
    }

    private void cargarSeleccionados(List<String> ids) {
        List<String> repetidos = new ArrayList<>();
        int agregados = 0;
        for (String id : ids) {
            ModeloProducto encontrado = producto(id);
            if (encontrado == null || estaVacio(encontrado.getIdSistema())) {
                continue;
            }
            if (encontrado.getIdSistema().equalsIgnoreCase(idProducto)) {
                repetidos.add(encontrado.getDescripcion() + " (es el mismo producto del diseño)");
            } else if (filaDe(encontrado.getIdSistema()) >= 0) {
                repetidos.add(encontrado.getDescripcion() + " (ya estaba cargado)");
            } else {
                agregarOpcion(encontrado);
                agregados++;
            }
        }
        txtCod.setText("");

        if (agregados > 0) {
            int ultima = modelo.getRowCount() - 1;
            tblListado.setRowSelectionInterval(ultima, ultima);
            tblListado.scrollRectToVisible(tblListado.getCellRect(ultima, 0, true));
        }
        if (!repetidos.isEmpty()) {
            ControladorAlertas.alertaGrandeListado("No se agregaron los siguientes productos...", new ArrayList<Object>(repetidos), false);
        }
        txtCod.requestFocusInWindow();
    }

    private void agregarOpcion(ModeloProducto producto) {
        modelo.addRow(new Object[]{producto.getIdSistema(), producto.getDescripcion(), CANTIDAD_INICIAL});
    }

    private int filaDe(String idSistema) {
        for (int fila = 0; fila < modelo.getRowCount(); fila++) {
            if (idSistema.equalsIgnoreCase(String.valueOf(modelo.getValueAt(fila, COLUMNA_ID)))) {
                return fila;
            }
        }
        return -1;
    }

    public void ventanaProductos(String codigo) {
        VistaBuscadorProductos buscar = new VistaBuscadorProductos(instancias.getMenu(), rootPaneCheckingEnabled, false, "");
        buscar.setLocationRelativeTo(null);
        buscar.setAlSeleccionarVarios(this::cargarSeleccionados);
        instancias.setBusProductos(buscar);
        instancias.setCampoActual(txtCod);
        txtCod.requestFocus();
        buscar.noEncontrado(codigo);
        buscar.show();
    }


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnGuardar;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPopupMenu jPopupMenu1;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JSeparator jSeparator1;
    private javax.swing.JLabel lbProducto;
    private javax.swing.JLabel lbRelacionados;
    private javax.swing.JLabel lbSeleccionados;
    private javax.swing.JMenuItem popBorrar;
    private javax.swing.JTable tblListado;
    private javax.swing.JTextField txtCampo;
    private javax.swing.JTextField txtCod;
    private javax.swing.JLabel txtNombre;
    // End of variables declaration//GEN-END:variables
}
