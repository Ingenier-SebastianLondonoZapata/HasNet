package Vista.Productos;

import Controlador.Alertas.ControladorAlertas;
import Enums.DetalleTipoProducto;
import Enums.EstadosDetalleProducto;
import Enums.TipoDocumento;
import Utilidades.Contactos.Bodegas;
import Modelo.Inventario.DetalleProducto;
import Modelo.Inventario.LineaInventarioInicial;
import Modelo.Productos.ModeloListaPrecio;
import Modelo.Productos.ModeloProducto;
import Modelo.Productos.ResultadoPluProducto;
import Modelo.Inventario.LineaImportacionInventarioInicial;
import Modelo.Inventario.ResultadoImportacionInventarioInicial;
import Procesos.Inventario.Servicio.ServicioImportacionInventarioInicial;
import Procesos.Inventario.Servicio.ServicioInventarioInicial;
import Procesos.Inventario.Vista.VistaMovimientoDetalleProducto;
import Utilidades.DatosMaestra;
import Utilidades.DetalleProducto.UtilidadesDetalleProducto;
import Utilidades.ImportacionesExcel.DescargadorPlantillas;
import Utilidades.Utilidades;
import clases.Instancias;
import clases.big;
import clases.metodosGenerales;
import Dao.Productos.DaoProducto;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.event.KeyEvent;
import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.event.TableModelEvent;
import javax.swing.event.TableModelListener;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableModel;

/**
 * Inventario inicial de muchos productos a la vez. Cada producto es una fila de
 * la tabla con la cantidad a ingresar, el costo por unidad y el total; arriba
 * se agregan por código y también se puede cargar un Excel (.xls). Los
 * productos con tipo (imei, serial, color, talla, lote) guardan su detalle en
 * {@code tblDetalle} (oculta), que usa la misma ventana de detalle de siempre.
 */
public class VistaInventarioInicial extends javax.swing.JInternalFrame implements ReceptorDetallado {

    private static final int COL_CODIGO = 0;
    private static final int COL_DESCRIPCION = 1;
    private static final int COL_TIPO = 2;
    private static final int COL_CANTIDAD = 3;
    private static final int COL_COSTO = 4;
    private static final int COL_TOTAL = 5;
    private static final int COL_DETALLE = 6;
    private static final int COL_ID = 7;
    private static final int COL_PLU = 8;
    private static final int COL_FACTOR = 9;
    private static final int COL_CANT2 = 10;
    private static final int MAXIMO_ERRORES_MOSTRADOS = 60;

    private final DaoProducto daoProducto = new DaoProducto();
    private final ControladorAlertas alertas = new ControladorAlertas();
    private final ServicioInventarioInicial servicioInventarioInicial = new ServicioInventarioInicial();

    String simbolo = "";
    metodosGenerales metodos = new metodosGenerales();
    private Instancias instancias;
    private JComponent Barra = ((javax.swing.plaf.basic.BasicInternalFrameUI) getUI()).getNorthPane();
    DefaultTableModel modeloPro1;

    // Productos de la carga (idSistema -> producto), en el orden en que se agregaron
    private final Map<String, ModeloProducto> productosCargados = new LinkedHashMap<>();
    private DefaultTableModel modeloInventario;
    private JTable tblInventario;
    private JLabel lbUnidades;
    private JLabel lbProductos;
    private JLabel lbCostoGeneral;
    private boolean recalculando;
    private boolean excelCargado;

    public VistaInventarioInicial() {
        initComponents();

        Barra = ((javax.swing.plaf.basic.BasicInternalFrameUI) getUI()).getNorthPane();
        Barra.setSize(0, 0);
        Barra.setPreferredSize(new Dimension(0, 0));
        setBorder(null);
        repaint();

        modeloPro1 = (DefaultTableModel) tblDetalle.getModel();
        instancias = Instancias.getInstancias();
        pnlInvisible.setVisible(false);
        simbolo = instancias.getSimbolo();
        txtCantidad.setText(DatosMaestra.getCantidadEstablecidaAlCargar());

        construirInterfaz();
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        grupoInventarios = new javax.swing.ButtonGroup();
        scrFormulario = new javax.swing.JScrollPane();
        pnlInventarioInicial = new javax.swing.JPanel();
        pnlInvisible = new javax.swing.JPanel();
        txtProducto1 = new Vista.Estilos.Componentes.CampoTexto();
        jScrollPane4 = new javax.swing.JScrollPane();
        tblDetalle = new Vista.Estilos.Componentes.TablaEstilo();
        pnlBotones = new Vista.Estilos.Componentes.PanelTarjeta();
        btnGuardar = new Vista.Estilos.Componentes.BotonAccion();
        btnLimpiar = new Vista.Estilos.Componentes.BotonAccion();
        pnlCargarProducto = new Vista.Estilos.Componentes.PanelTarjeta();
        lbCantidad = new Vista.Estilos.Componentes.Etiqueta();
        txtCantidad = new Vista.Estilos.Componentes.CampoTexto();
        jLabel2 = new Vista.Estilos.Componentes.Etiqueta();
        txtProducto = new Vista.Estilos.Componentes.CampoTexto();
        btnBusProd = new Vista.Estilos.Componentes.BotonAccion();
        btnCargarPlantilla = new Vista.Estilos.Componentes.BotonAccion();
        btnQuitarProducto = new Vista.Estilos.Componentes.BotonAccion();
        btnDescargarPlantilla = new Vista.Estilos.Componentes.BotonAccion();
        pnlTabla = new javax.swing.JPanel();

        setTitle("Factura");

        pnlInventarioInicial.setBackground(new java.awt.Color(251, 252, 253));

        txtProducto1.setFont(new java.awt.Font("Arial", 1, 14)); // NOI18N
        txtProducto1.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        txtProducto1.setDisabledTextColor(new java.awt.Color(255, 0, 0));
        txtProducto1.setEnabled(false);
        txtProducto1.setName("Codigo"); // NOI18N
        txtProducto1.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtProducto1KeyReleased(evt);
            }
        });

        tblDetalle.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Cod", "Imei", "Lote", "F.Vence", "Temp", "cant", "descripcion", "color", "talla"
            }
        ));
        jScrollPane4.setViewportView(tblDetalle);

        pnlInvisible.setBackground(new java.awt.Color(251, 252, 253));
        javax.swing.GroupLayout pnlInvisibleLayout = new javax.swing.GroupLayout(pnlInvisible);
        pnlInvisible.setLayout(pnlInvisibleLayout);
        pnlInvisibleLayout.setHorizontalGroup(
            pnlInvisibleLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlInvisibleLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(pnlInvisibleLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(pnlInvisibleLayout.createSequentialGroup()
                        .addComponent(txtProducto1, javax.swing.GroupLayout.PREFERRED_SIZE, 358, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(0, 0, Short.MAX_VALUE))
                    .addComponent(jScrollPane4))
                .addContainerGap())
        );
        pnlInvisibleLayout.setVerticalGroup(
            pnlInvisibleLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlInvisibleLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(txtProducto1)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane4, javax.swing.GroupLayout.PREFERRED_SIZE, 82, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
        );


        btnGuardar.setText("GUARDAR  ");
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

        btnLimpiar.setText("LIMPIAR  ");
        btnLimpiar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnLimpiarActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout pnlBotonesLayout = new javax.swing.GroupLayout(pnlBotones);
        pnlBotones.setLayout(pnlBotonesLayout);
        pnlBotonesLayout.setHorizontalGroup(
            pnlBotonesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlBotonesLayout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(btnGuardar)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(btnLimpiar)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        pnlBotonesLayout.setVerticalGroup(
            pnlBotonesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlBotonesLayout.createSequentialGroup()
                .addGap(5, 5, 5)
                .addGroup(pnlBotonesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnGuardar)
                    .addComponent(btnLimpiar))
                .addGap(10, 10, 10))
        );

        pnlCargarProducto.setTitulo("Cargar producto");

        lbCantidad.setFont(new java.awt.Font("Arial", 1, 16)); // NOI18N
        lbCantidad.setText("Cantidad:");

        txtCantidad.setFont(new java.awt.Font("Arial", 0, 18)); // NOI18N
        txtCantidad.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        txtCantidad.setText("1");
        txtCantidad.setDisabledTextColor(new java.awt.Color(0, 0, 0));
        txtCantidad.setEnabled(false);
        txtCantidad.setName("combo"); // NOI18N

        jLabel2.setFont(new java.awt.Font("Arial", 1, 16)); // NOI18N
        jLabel2.setText("Codigo:");
        jLabel2.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                jLabel2KeyReleased(evt);
            }
        });

        txtProducto.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        txtProducto.setName("Codigo"); // NOI18N
        txtProducto.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtProductoKeyReleased(evt);
            }
        });

        btnBusProd.setIcon(new javax.swing.ImageIcon(getClass().getResource("/imagenes/comun/buscar1.png"))); // NOI18N
        btnBusProd.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnBusProdActionPerformed(evt);
            }
        });

        btnCargarPlantilla.setText("Cargar plantilla");
        btnCargarPlantilla.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCargarPlantillaActionPerformed(evt);
            }
        });
        btnCargarPlantilla.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                btnCargarPlantillaKeyReleased(evt);
            }
        });

        btnQuitarProducto.setText("Quitar producto");
        btnQuitarProducto.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnQuitarProductoActionPerformed(evt);
            }
        });
        btnQuitarProducto.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                btnQuitarProductoKeyReleased(evt);
            }
        });

        btnDescargarPlantilla.setText("Descargar plantilla ");
        btnDescargarPlantilla.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnDescargarPlantillaActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout pnlCargarProductoLayout = new javax.swing.GroupLayout(pnlCargarProducto);
        pnlCargarProducto.setLayout(pnlCargarProductoLayout);
        pnlCargarProductoLayout.setHorizontalGroup(
            pnlCargarProductoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlCargarProductoLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(lbCantidad)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(txtCantidad, javax.swing.GroupLayout.PREFERRED_SIZE, 55, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(15, 15, 15)
                .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, 74, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(txtProducto, javax.swing.GroupLayout.PREFERRED_SIZE, 138, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, 0)
                .addComponent(btnBusProd, javax.swing.GroupLayout.PREFERRED_SIZE, 55, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 50, Short.MAX_VALUE)
                .addComponent(btnDescargarPlantilla)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(btnCargarPlantilla, javax.swing.GroupLayout.PREFERRED_SIZE, 179, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(btnQuitarProducto, javax.swing.GroupLayout.PREFERRED_SIZE, 179, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
        );
        pnlCargarProductoLayout.setVerticalGroup(
            pnlCargarProductoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlCargarProductoLayout.createSequentialGroup()
                .addGap(10, 10, 10)
                .addGroup(pnlCargarProductoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(lbCantidad, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(txtCantidad)
                    .addComponent(jLabel2,javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(txtProducto, javax.swing.GroupLayout.DEFAULT_SIZE, 30, Short.MAX_VALUE)
                    .addComponent(btnBusProd, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(btnQuitarProducto, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, pnlCargarProductoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(btnCargarPlantilla, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(btnDescargarPlantilla)))
                .addGap(9, 9, 9))
        );

        txtProducto.getAccessibleContext().setAccessibleName("");

        pnlTabla.setBackground(new java.awt.Color(251, 252, 253));

        javax.swing.GroupLayout pnlTablaLayout = new javax.swing.GroupLayout(pnlTabla);
        pnlTabla.setLayout(pnlTablaLayout);
        pnlTablaLayout.setHorizontalGroup(
            pnlTablaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 0, Short.MAX_VALUE)
        );
        pnlTablaLayout.setVerticalGroup(
            pnlTablaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 71, Short.MAX_VALUE)
        );

        javax.swing.GroupLayout pnlInventarioInicialLayout = new javax.swing.GroupLayout(pnlInventarioInicial);
        pnlInventarioInicial.setLayout(pnlInventarioInicialLayout);
        pnlInventarioInicialLayout.setHorizontalGroup(
            pnlInventarioInicialLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
            .addGroup(javax.swing.GroupLayout.Alignment.LEADING, pnlInventarioInicialLayout.createSequentialGroup()
                .addGap(15, 15, 15)
                .addGroup(pnlInventarioInicialLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                    .addComponent(pnlBotones, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(pnlTabla, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(pnlCargarProducto, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(pnlInvisible, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(15, 15, 15))
        );
        pnlInventarioInicialLayout.setVerticalGroup(
            pnlInventarioInicialLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlInventarioInicialLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(pnlCargarProducto, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(pnlTabla, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(pnlBotones, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(5, 5, 5)
                .addComponent(pnlInvisible, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(5, 5, 5))
        );

        scrFormulario.setViewportView(pnlInventarioInicial);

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

    // ------------------------------------------------------------------------------------------------
    // Interfaz: la tabla de productos reemplaza los campos de un solo producto
    // ------------------------------------------------------------------------------------------------
    /**
     * Arma la pantalla de varios productos reutilizando los controles que ya
     * existen (código, buscar, guardar, limpiar). Los campos del formulario
     * anterior (conteos, costo, total) siguen declarados pero ya no se
     * muestran; se pueden borrar del diseño.
     */
    private void construirInterfaz() {
        modeloInventario = new DefaultTableModel(new Object[][]{},
                new String[]{"Código", "Descripción", "Tipo", "Cantidad", "Costo unidad", "Total costo", "Detalle", "idSistema", "plu", "factor", "cant2"}) {
                    @Override
                    public boolean isCellEditable(int fila, int columna) {
                        if (columna == COL_COSTO) {
                            return true;
                        }
                        return columna == COL_CANTIDAD && String.valueOf(getValueAt(fila, COL_TIPO)).isEmpty();
                    }
                };

        tblInventario = new JTable(modeloInventario);
        tblInventario.setFont(new Font("Arial", Font.PLAIN, 14));
        tblInventario.setRowHeight(26);
        tblInventario.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tblInventario.getTableHeader().setReorderingAllowed(false);
        tblInventario.setSurrendersFocusOnKeystroke(true);

        int[] anchos = {120, 320, 90, 90, 120, 130, 100};
        for (int i = 0; i < anchos.length; i++) {
            tblInventario.getColumnModel().getColumn(i).setPreferredWidth(anchos[i]);
        }
        for (int columna : new int[]{COL_TIPO, COL_ID, COL_PLU, COL_FACTOR, COL_CANT2}) {
            tblInventario.getColumnModel().getColumn(columna).setMinWidth(0);
            tblInventario.getColumnModel().getColumn(columna).setPreferredWidth(0);
            tblInventario.getColumnModel().getColumn(columna).setMaxWidth(0);
        }

        modeloInventario.addTableModelListener(new TableModelListener() {
            @Override
            public void tableChanged(TableModelEvent evento) {
                if (!recalculando && evento.getType() == TableModelEvent.UPDATE
                        && (evento.getColumn() == COL_CANTIDAD || evento.getColumn() == COL_COSTO)) {
                    recalcularFila(evento.getFirstRow());
                }
            }
        });

        configurarBorradoFilas();

        tblInventario.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                int fila = tblInventario.rowAtPoint(evt.getPoint());
                int columna = tblInventario.columnAtPoint(evt.getPoint());
                if (fila >= 0 && columna == COL_DETALLE && !tipoDeFila(fila).isEmpty()) {
                    abrirDetalle(fila);
                }
            }
        });

        lbUnidades = new JLabel("0");
        lbProductos = new JLabel("0");
        lbCostoGeneral = new JLabel(" ");

        txtCantidad.setPreferredSize(new Dimension(70, 34));
        txtProducto.setPreferredSize(new Dimension(380, 34));
        btnBusProd.setPreferredSize(new Dimension(40, 34));

        JPanel herramientas = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        herramientas.setOpaque(false);
        herramientas.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnDescargarPlantilla.setText("DESCARGAR PLANTILLA");
        btnCargarPlantilla.setText("CARGAR INVENTARIO INICIAL");
        btnDescargarPlantilla.setToolTipText("Descargar la plantilla de Excel para cargar el inventario inicial");
        btnCargarPlantilla.setToolTipText("Cargar los productos desde la plantilla de Excel diligenciada");
        Vista.Estilos.EstiloModal.botonHerramienta(btnDescargarPlantilla, Vista.Estilos.IconoAccion.Tipo.DESCARGAR, false);
        Vista.Estilos.EstiloModal.botonHerramienta(btnCargarPlantilla, Vista.Estilos.IconoAccion.Tipo.IMPORTAR, true);
        for (JButton boton : new JButton[]{btnDescargarPlantilla, btnCargarPlantilla}) {
            Vista.Estilos.EstiloFormulario.fijarAltoBoton(boton, Vista.Estilos.EstiloFormulario.ALTO_MINIMO_BOTON);
            herramientas.add(boton);
        }

        Vista.Estilos.EstiloFormulario.etiqueta(lbCantidad);
        Vista.Estilos.EstiloFormulario.etiqueta(jLabel2);
        jLabel2.setText("Código:");
        Vista.Estilos.EstiloFormulario.campo(txtCantidad, 16);
        Vista.Estilos.EstiloFormulario.campo(txtProducto, 15);
        Vista.Estilos.EstiloFormulario.botonIcono(btnBusProd, Vista.Estilos.IconoAccion.Tipo.BUSCAR, "Buscar productos");
        btnBusProd.setPreferredSize(new Dimension(40, 34));
        txtCantidad.setPreferredSize(new Dimension(70, 34));
        txtProducto.setPreferredSize(new Dimension(380, 34));

        JPanel superior = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 6));
        Vista.Estilos.EstiloFormulario.tarjeta(superior, 0, 4);
        superior.setAlignmentX(Component.LEFT_ALIGNMENT);
        superior.add(lbCantidad);
        superior.add(txtCantidad);
        superior.add(jLabel2);
        JPanel campoBusqueda = new JPanel(new BorderLayout(0, 0));
        campoBusqueda.setOpaque(false);
        campoBusqueda.add(txtProducto, BorderLayout.CENTER);
        campoBusqueda.add(btnBusProd, BorderLayout.EAST);
        superior.add(campoBusqueda);

        JPanel encabezado = new JPanel();
        encabezado.setOpaque(false);
        encabezado.setLayout(new javax.swing.BoxLayout(encabezado, javax.swing.BoxLayout.Y_AXIS));
        encabezado.add(herramientas);
        encabezado.add(javax.swing.Box.createVerticalStrut(12));
        encabezado.add(superior);

        JPanel acciones = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        acciones.setOpaque(false);
        acciones.add(btnGuardar);
        acciones.add(btnLimpiar);

        JLabel etiquetaUnidades = new JLabel("Unidades:");
        JLabel etiquetaProductos = new JLabel("Productos:");
        Vista.Estilos.EstiloFormulario.etiquetaSecundaria(etiquetaUnidades, 13);
        Vista.Estilos.EstiloFormulario.etiquetaSecundaria(etiquetaProductos, 13);
        Vista.Estilos.EstiloFormulario.valor(lbUnidades, 14);
        Vista.Estilos.EstiloFormulario.valor(lbProductos, 14);

        JPanel conteos = new JPanel(new java.awt.GridLayout(2, 2, 12, 2));
        conteos.setOpaque(false);
        conteos.add(etiquetaUnidades);
        conteos.add(lbUnidades);
        conteos.add(etiquetaProductos);
        conteos.add(lbProductos);

        JLabel etiquetaTotal = new JLabel("COSTO TOTAL");
        etiquetaTotal.setFont(new Font("Arial", Font.BOLD, 14));
        etiquetaTotal.setForeground(Vista.Estilos.EstiloModal.TEXTO_SECUNDARIO);
        Vista.Estilos.EstiloFormulario.marcar(etiquetaTotal);
        lbCostoGeneral.setFont(new Font("Arial", Font.BOLD, 24));
        lbCostoGeneral.setForeground(Vista.Estilos.EstiloModal.ENCABEZADO);
        Vista.Estilos.EstiloFormulario.marcar(lbCostoGeneral);

        JPanel resumen = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        resumen.setOpaque(false);
        resumen.add(conteos);
        resumen.add(javax.swing.Box.createHorizontalStrut(60));
        resumen.add(etiquetaTotal);
        resumen.add(javax.swing.Box.createHorizontalStrut(10));
        resumen.add(lbCostoGeneral);
        resumen.add(javax.swing.Box.createHorizontalStrut(80));

        JPanel inferior = new JPanel(new BorderLayout());
        Vista.Estilos.EstiloFormulario.tarjeta(inferior, 8, 12);
        inferior.add(acciones, BorderLayout.WEST);
        inferior.add(resumen, BorderLayout.EAST);

        JScrollPane desplazamientoInventario = new JScrollPane(tblInventario);
        Vista.Estilos.EstiloFormulario.tabla(desplazamientoInventario, tblInventario);

        pnlTabla.removeAll();
        pnlTabla.setLayout(new BorderLayout(0, 10));
        pnlTabla.setBackground(Vista.Estilos.EstiloFormulario.FONDO_PANTALLA);
        pnlTabla.setBorder(javax.swing.BorderFactory.createEmptyBorder(10, 10, 10, 10));
        pnlTabla.add(encabezado, BorderLayout.NORTH);
        pnlTabla.add(desplazamientoInventario, BorderLayout.CENTER);
        pnlTabla.add(inferior, BorderLayout.SOUTH);

        getContentPane().removeAll();
        getContentPane().setLayout(new BorderLayout());
        getContentPane().add(pnlTabla, BorderLayout.CENTER);

        actualizarTotales();
    }

    private JButton crearBoton(String texto, Color fondo) {
        JButton boton = new JButton(texto);
        boton.setBackground(fondo);
        boton.setForeground(Color.WHITE);
        boton.setFont(new Font("Arial", Font.BOLD, 14));
        boton.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        return boton;
    }

    // ------------------------------------------------------------------------------------------------
    // Agregar productos
    // ------------------------------------------------------------------------------------------------
    private void txtProductoKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtProductoKeyReleased
        if (evt.getKeyCode() == KeyEvent.VK_ENTER) {
            cargarProducto(txtProducto.getText().replace("'", "//"), 1);
        } else if (Utilidades.esTeclaMultiplicar(evt, txtProducto.getText())) {
            BigDecimal cantidad = Utilidades.obtenerCantidadMultiplicar(txtProducto.getText());
            txtCantidad.setText(Utilidades.formatearCantidadVista(cantidad));
            txtProducto.setText("");
        }
    }//GEN-LAST:event_txtProductoKeyReleased

    private void btnBusProdActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBusProdActionPerformed
        ventanaProductos("");
    }//GEN-LAST:event_btnBusProdActionPerformed

    private void jLabel2KeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_jLabel2KeyReleased
        if (evt.getKeyCode() == KeyEvent.VK_ENTER) {
            txtProducto.requestFocus();
        }
    }//GEN-LAST:event_jLabel2KeyReleased

    /**
     * Agrega a la tabla el producto con el código indicado (también lo llama el
     * buscador de productos).
     */
    public void cargarProducto(String codigo, int plu) {
        if (codigo == null || codigo.trim().isEmpty()) {
            ventanaProductos("");
            return;
        }

        ModeloProducto nodo = daoProducto.obtenerDatosProducto(codigo, Bodegas.predeterminada());
        if (nodo.getIdSistema() == null) {
            ventanaProductos(codigo);
            return;
        }

        if (seleccionarPlu(nodo, codigo, Utilidades.convertirBigDecimal(txtCantidad.getText()))) {
            return;
        }

        String error = agregarProducto(nodo, Utilidades.convertirBigDecimal(txtCantidad.getText()), true);
        if (error != null) {
            if (error.contains("inactivo")) {
                ControladorAlertas.alertFail(error);
                txtProducto.requestFocus();
            } else {
                ControladorAlertas.alert(error);
            }
        }
    }

    /**
     * Lo llama el buscador de productos cuando se seleccionan varios a la vez:
     * {codigo, cantidad escrita (0 si no puso)}.
     */
    public void cargarProductos(Object[][] productos) {
        List<Object> omitidos = new ArrayList<>();
        BigDecimal cantidadEstablecida = Utilidades.convertirBigDecimal(txtCantidad.getText());

        for (Object[] seleccionado : productos) {
            String codigo = seleccionado[0].toString();
            ModeloProducto nodo = daoProducto.obtenerDatosProducto(codigo, Bodegas.predeterminada());
            if (nodo.getIdSistema() == null) {
                omitidos.add("El producto " + codigo + " no existe");
                continue;
            }

            BigDecimal cantidad = Utilidades.convertirBigDecimal(seleccionado[1].toString());
            if (cantidad.signum() <= 0) {
                cantidad = cantidadEstablecida;
            }
            if (seleccionarPlu(nodo, codigo, cantidad)) {
                continue;
            }
            // con varios productos no se abre el detalle uno por uno: se llena desde "Ver detalle" de cada fila
            String error = agregarProducto(nodo, cantidad, productos.length == 1);
            if (error != null) {
                omitidos.add(nodo.getCodigo() + ": " + error);
            }
        }

        if (!omitidos.isEmpty()) {
            ControladorAlertas.alertaGrandeListado("No se agregaron " + omitidos.size() + " productos:", omitidos, false);
        }
    }

    private boolean seleccionarPlu(ModeloProducto nodo, String codigoDigitado, BigDecimal cantidad) {
        if (!DetalleTipoProducto.obtenerTipoProducto(nodo.getTipoProducto()).isEmpty() || !daoProducto.productoConPlu(nodo)) {
            return false;
        }

        txtProducto.setText("");
        for (ModeloListaPrecio lista : nodo.getListasPlu()) {
            if (codigoDigitado != null && codigoDigitado.equalsIgnoreCase(lista.getCodigo())) {
                cargarProductoPlu(nodo.getIdSistema(), cantidad, lista.getNumeroLista());
                return true;
            }
        }

        VistaSeleccionarPLU seleccion = new VistaSeleccionarPLU(null, true, "bdProductos");
        seleccion.setInstancias(instancias, nodo.getIdSistema());
        seleccion.setOpc("inventarioInicial");
        seleccion.setLocationRelativeTo(null);
        seleccion.setVisible(true);
        return true;
    }

    public void cargarProductoPlu(String codigo, BigDecimal cantidad, int numeroPlu) {
        ModeloProducto nodo = daoProducto.obtenerDatosProducto(codigo, Bodegas.predeterminada());
        if (nodo.getIdSistema() == null || cantidad == null || cantidad.signum() <= 0) {
            return;
        }

        int fila = buscarFila(nodo.getIdSistema(), numeroPlu);
        if (fila >= 0) {
            modeloInventario.setValueAt(Utilidades.formatearCantidadVista(cantidadDeFila(fila).add(cantidad)), fila, COL_CANTIDAD);
            recalcularFila(fila);
            tblInventario.setRowSelectionInterval(fila, fila);
            txtProducto.requestFocus();
            return;
        }

        ResultadoPluProducto plu = daoProducto.obtenerDatosPluProducto(nodo, numeroPlu);
        String error = agregarProducto(nodo, cantidad, false, numeroPlu, plu.getCantidadPlu(), plu.getCodigoLista(), plu.getDescripcion());
        if (error != null) {
            ControladorAlertas.alert(error);
            return;
        }
        txtProducto.requestFocus();
    }

    private String agregarProducto(ModeloProducto nodo, BigDecimal cantidadInicial, boolean abrirDetalle) {
        return agregarProducto(nodo, cantidadInicial, abrirDetalle, ModeloListaPrecio.LISTA_PRINCIPAL, BigDecimal.ONE,
                nodo.getCodigo(), nodo.getDescripcion());
    }

    private String agregarProducto(ModeloProducto nodo, BigDecimal cantidadInicial, boolean abrirDetalle, int plu,
            BigDecimal unidadesPorPresentacion, String codigo, String descripcion) {
        String id = nodo.getIdSistema();

        if (instancias.getSql().getProdActivo(id)) {
            txtProducto.setText("");
            return "Este producto esta inactivo";
        }

        int filaExistente = buscarFila(id, plu);
        if (filaExistente >= 0) {
            tblInventario.setRowSelectionInterval(filaExistente, filaExistente);
            txtProducto.setText("");
            return "El producto ya está en la lista";
        }

        try {
            if (servicioInventarioInicial.tieneInventarioInicial(id)) {
                txtProducto.setText("");
                return "Este producto ya tiene inventario inicial";
            }
        } catch (SQLException ex) {
            Logger.getLogger(VistaInventarioInicial.class.getName()).log(Level.SEVERE, null, ex);
            return "No se pudo consultar el inventario inicial del producto";
        }

        BigDecimal costo;
        try {
            costo = servicioInventarioInicial.obtenerCostoSugerido(id);
        } catch (SQLException ex) {
            Logger.getLogger(VistaInventarioInicial.class.getName()).log(Level.SEVERE, null, ex);
            return "No se pudo consultar el último ponderado del producto";
        }

        String tipo = DetalleTipoProducto.obtenerTipoProducto(nodo.getTipoProducto());
        BigDecimal cantidad = tipo.isEmpty() ? cantidadInicial : BigDecimal.ZERO;
        productosCargados.put(id, nodo);
        agregarFila(nodo, tipo, cantidad, costo.multiply(unidadesPorPresentacion), plu, unidadesPorPresentacion, codigo,
                descripcion == null || descripcion.isEmpty() ? nodo.getDescripcion() : descripcion);
        txtProducto.setText("");
        txtCantidad.setText(DatosMaestra.getCantidadEstablecidaAlCargar());

        int fila = modeloInventario.getRowCount() - 1;
        tblInventario.setRowSelectionInterval(fila, fila);
        tblInventario.scrollRectToVisible(tblInventario.getCellRect(fila, 0, true));

        if (!abrirDetalle) {
            return null;
        }

        if (tipo.isEmpty() && DatosMaestra.isUsarLector()) {
            txtProducto.requestFocus();
        } else if (tipo.isEmpty()) {
            tblInventario.editCellAt(fila, COL_CANTIDAD);
            if (tblInventario.getEditorComponent() != null) {
                tblInventario.getEditorComponent().requestFocus();
            }
        } else {
            abrirDetalle(fila);
        }
        return null;
    }

    private void agregarFila(ModeloProducto producto, String tipo, BigDecimal cantidad, BigDecimal costo) {
        agregarFila(producto, tipo, cantidad, costo, ModeloListaPrecio.LISTA_PRINCIPAL, BigDecimal.ONE, producto.getCodigo(), producto.getDescripcion());
    }

    private void agregarFila(ModeloProducto producto, String tipo, BigDecimal cantidad, BigDecimal costo, int plu,
            BigDecimal unidadesPorPresentacion, String codigo, String descripcion) {
        recalculando = true;
        try {
            modeloInventario.addRow(new Object[]{codigo, descripcion, tipo,
                Utilidades.formatearCantidadVista(cantidad), big.setMoneda(costo), big.setMoneda(cantidad.multiply(costo)),
                tipo.isEmpty() ? "" : "Ver detalle", producto.getIdSistema(), plu, unidadesPorPresentacion,
                Utilidades.formatearCantidadVista(cantidad.multiply(unidadesPorPresentacion))});
        } finally {
            recalculando = false;
        }
        actualizarTotales();
    }

    private int buscarFila(String idSistema, int plu) {
        for (int i = 0; i < modeloInventario.getRowCount(); i++) {
            if (idSistema.equals(String.valueOf(modeloInventario.getValueAt(i, COL_ID))) && pluDeFila(i) == plu) {
                return i;
            }
        }
        return -1;
    }

    private int pluDeFila(int fila) {
        Object valor = modeloInventario.getValueAt(fila, COL_PLU);
        return valor instanceof Integer ? (Integer) valor : ModeloListaPrecio.LISTA_PRINCIPAL;
    }

    private BigDecimal unidadesPorPresentacionDeFila(int fila) {
        Object valor = modeloInventario.getValueAt(fila, COL_FACTOR);
        return valor instanceof BigDecimal ? (BigDecimal) valor : BigDecimal.ONE;
    }

    private BigDecimal unidadesDeFila(int fila) {
        return cantidadDeFila(fila).multiply(unidadesPorPresentacionDeFila(fila));
    }

    private void seleccionarFila(String idSistema) {
        int fila = buscarFila(idSistema);
        if (fila >= 0) {
            tblInventario.setRowSelectionInterval(fila, fila);
            tblInventario.scrollRectToVisible(tblInventario.getCellRect(fila, 0, true));
        }
    }

    private int buscarFila(String idSistema) {
        for (int i = 0; i < modeloInventario.getRowCount(); i++) {
            if (idSistema.equals(String.valueOf(modeloInventario.getValueAt(i, COL_ID)))) {
                return i;
            }
        }
        return -1;
    }

    private void configurarBorradoFilas() {
        javax.swing.JMenuItem borrar = new javax.swing.JMenuItem("Borrar");
        borrar.setFont(new Font("Arial", Font.BOLD, 14));
        borrar.setIcon(new javax.swing.ImageIcon(getClass().getResource("/imagenes/comun/eliminar-cancelar-icono-4935-16.png")));
        borrar.addActionListener(new java.awt.event.ActionListener() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                quitarProductoSeleccionado();
            }
        });
        javax.swing.JPopupMenu menu = new javax.swing.JPopupMenu();
        menu.add(borrar);
        tblInventario.setComponentPopupMenu(menu);

        tblInventario.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mousePressed(java.awt.event.MouseEvent evt) {
                if (javax.swing.SwingUtilities.isRightMouseButton(evt)) {
                    int fila = tblInventario.rowAtPoint(evt.getPoint());
                    if (fila >= 0) {
                        tblInventario.setRowSelectionInterval(fila, fila);
                    }
                }
            }
        });

        btnQuitarProducto.setVisible(false);
        tblInventario.getInputMap(javax.swing.JComponent.WHEN_FOCUSED)
                .put(javax.swing.KeyStroke.getKeyStroke(java.awt.event.KeyEvent.VK_DELETE, 0), "quitarProducto");
        tblInventario.getActionMap().put("quitarProducto", new javax.swing.AbstractAction() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                quitarProductoSeleccionado();
            }
        });
    }

    private void quitarProductoSeleccionado() {
        int fila = tblInventario.getSelectedRow();
        if (fila < 0) {
            ControladorAlertas.alert("Seleccione el producto que desea quitar");
            return;
        }

        if (tblInventario.isEditing()) {
            tblInventario.getCellEditor().stopCellEditing();
        }

        String id = String.valueOf(modeloInventario.getValueAt(fila, COL_ID));
        modeloInventario.removeRow(fila);
        if (buscarFila(id) < 0) {
            eliminarRegistros(id);
            productosCargados.remove(id);
        }
        actualizarTotales();
    }

    // ------------------------------------------------------------------------------------------------
    // Cantidades, costos y totales
    // ------------------------------------------------------------------------------------------------
    private String tipoDeFila(int fila) {
        return String.valueOf(modeloInventario.getValueAt(fila, COL_TIPO));
    }

    private BigDecimal cantidadDeFila(int fila) {
        return Utilidades.convertirBigDecimal(String.valueOf(modeloInventario.getValueAt(fila, COL_CANTIDAD)));
    }

    private BigDecimal costoDeFila(int fila) {
        try {
            return big.getMoneda(String.valueOf(modeloInventario.getValueAt(fila, COL_COSTO)));
        } catch (Exception e) {
            return BigDecimal.ZERO;
        }
    }

    /**
     * Vuelve a dar formato a la cantidad y al costo que escribió el usuario y
     * calcula el total de la fila.
     */
    private void recalcularFila(int fila) {
        if (fila < 0 || fila >= modeloInventario.getRowCount()) {
            return;
        }

        BigDecimal cantidad = cantidadDeFila(fila);
        BigDecimal costo = costoDeFila(fila);

        recalculando = true;
        try {
            modeloInventario.setValueAt(Utilidades.formatearCantidadVista(cantidad), fila, COL_CANTIDAD);
            modeloInventario.setValueAt(big.setMoneda(costo), fila, COL_COSTO);
            modeloInventario.setValueAt(big.setMoneda(cantidad.multiply(costo)), fila, COL_TOTAL);
            modeloInventario.setValueAt(Utilidades.formatearCantidadVista(unidadesDeFila(fila)), fila, COL_CANT2);
        } finally {
            recalculando = false;
        }

        actualizarTotales();
    }

    private void actualizarTotales() {
        BigDecimal unidades = BigDecimal.ZERO;
        BigDecimal costoGeneral = BigDecimal.ZERO;

        for (int i = 0; i < modeloInventario.getRowCount(); i++) {
            unidades = unidades.add(cantidadDeFila(i));
            costoGeneral = costoGeneral.add(cantidadDeFila(i).multiply(costoDeFila(i)));
        }

        lbUnidades.setText(Utilidades.formatearCantidadVista(unidades));
        lbProductos.setText(String.valueOf(modeloInventario.getRowCount()));
        lbCostoGeneral.setText(big.setMoneda(costoGeneral));
    }

    /**
     * Lo llama la ventana de detalle al confirmar: la cantidad del producto es
     * la suma de su detalle.
     */
    public void actualizarCantidadProducto(String idSistema, BigDecimal cantidad) {
        int fila = buscarFila(idSistema);
        if (fila >= 0) {
            modeloInventario.setValueAt(Utilidades.formatearCantidadVista(cantidad), fila, COL_CANTIDAD);
        }
    }

    // ------------------------------------------------------------------------------------------------
    // Detalle de los productos con tipo (imei, serial, color, talla, lote)
    // ------------------------------------------------------------------------------------------------
    private void abrirDetalle(int fila) {
        String id = String.valueOf(modeloInventario.getValueAt(fila, COL_ID));
        ModeloProducto nodo = productosCargados.get(id);

        VistaMovimientoDetalleProducto compraDetallada = new VistaMovimientoDetalleProducto(null, true, nodo, detallesDeProducto(id),
                "Entrada", TipoDocumento.INVENTARIO_INICIAL.getValor(), BigDecimal.ZERO);
        compraDetallada.setLocationRelativeTo(null);
        compraDetallada.setVisible(true);
    }

    /**
     * Detalle ya digitado de un producto, para volver a mostrarlo en la ventana
     * de detalle.
     */
    private List<DetalleProducto> detallesDeProducto(String idSistema) {
        List<DetalleProducto> detalles = new ArrayList<>();

        for (int i = 0; i < tblDetalle.getRowCount(); i++) {
            if (!idSistema.equals(obtenerValorTabla(i, 0))) {
                continue;
            }

            LocalDate fechaVence = Utilidades.convertirFecha(obtenerValorTabla(i, 3));
            BigDecimal cantidad = Utilidades.convertirBigDecimal(obtenerValorTabla(i, 5));
            detalles.add(new DetalleProducto("", idSistema, obtenerValorTabla(i, 6), obtenerValorTabla(i, 1), obtenerValorTabla(i, 2),
                    obtenerValorTabla(i, 7), obtenerValorTabla(i, 8), fechaVence, obtenerValorTabla(i, 4),
                    EstadosDetalleProducto.DISPONIBLE.getNombre(), Bodegas.predeterminada(), cantidad, cantidad));
        }

        return detalles;
    }

    private List<DetalleProducto> generarDetalleProductos() {
        UtilidadesDetalleProducto utilidadesDetalleProducto = new UtilidadesDetalleProducto(tblDetalle);
        return utilidadesDetalleProducto.generarDetallesProductos(EstadosDetalleProducto.DISPONIBLE.getNombre());
    }

    private String obtenerValorTabla(int row, int col) {
        Object value = tblDetalle.getValueAt(row, col);
        return value != null ? value.toString() : "";
    }

    @Override
    public void cargarDetallado(String prod, String imei, String lote, String fechaVence, String temp,
            BigDecimal cantidad, String nombre, String color, String talla) {
        modeloPro1.addRow(new Object[]{prod, imei, lote, fechaVence, temp, cantidad, nombre, color, talla});
    }

    /**
     * Borra el detalle de todos los productos.
     */
    public void eliminarRegistros() {
        while (modeloPro1.getRowCount() > 0) {
            modeloPro1.removeRow(0);
        }
    }

    /**
     * Borra el detalle de un solo producto.
     */
    public void eliminarRegistros(String idSistema) {
        for (int i = modeloPro1.getRowCount() - 1; i >= 0; i--) {
            if (idSistema.equals(obtenerValorTabla(i, 0))) {
                modeloPro1.removeRow(i);
            }
        }
    }

    // ------------------------------------------------------------------------------------------------
    // Excel
    // ------------------------------------------------------------------------------------------------
    private void cargarDesdeExcel() {
        if (excelCargado) {
            Boolean continuar = ControladorAlertas.option("Ya se cargó un Excel. Si continúa se limpiarán los productos cargados actualmente. ¿Desea continuar?");
            if (continuar == null || !continuar) {
                return;
            }
            limpiar();
        }

        JFileChooser examinar = new JFileChooser();
        examinar.setDialogTitle("Inventario inicial desde Excel (.xls, .xlsx)");
        examinar.setFileFilter(new FileNameExtensionFilter("Excel (*.xls, *.xlsx)", "xls", "xlsx"));
        if (examinar.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }

        File archivo = examinar.getSelectedFile().getAbsoluteFile();

        ResultadoImportacionInventarioInicial resultado;
        try {
            resultado = new ServicioImportacionInventarioInicial(instancias.getConfiguraciones().isProductosDetallados()).importar(archivo, new HashSet<>(productosCargados.keySet()),
                    identificadoresCargados());
        } catch (IOException ex) {
            Logger.getLogger(VistaInventarioInicial.class.getName()).log(Level.SEVERE, null, ex);
            ControladorAlertas.alertFail("No se pudo leer el archivo. Debe ser un Excel (.xls o .xlsx)");
            return;
        }

        for (LineaImportacionInventarioInicial linea : resultado.getLineas()) {
            productosCargados.put(linea.getProducto().getIdSistema(), linea.getProducto());
            for (Object[] detalle : linea.getDetalles()) {
                modeloPro1.addRow(detalle);
            }
            agregarFila(linea.getProducto(), linea.getTipo(), linea.getCantidad(), linea.getCostoUnidad());
        }
        excelCargado = !resultado.getLineas().isEmpty();

        if (resultado.getLineas().isEmpty() && !resultado.tieneErrores()) {
            ControladorAlertas.alert("El archivo no tiene productos para cargar");
            return;
        }

        if (!resultado.getAvisos().isEmpty()) {
            mostrarListado("Se cargaron productos combinados o con costos distintos. Revise:", resultado.getAvisos());
        }

        if (resultado.tieneErrores()) {
            mostrarListado("No se cargaron " + resultado.getErrores().size() + " filas o productos:", resultado.getErrores());
        }

        if (!resultado.getLineas().isEmpty()) {
            ControladorAlertas.alertSuccess("Se cargaron " + resultado.getLineas().size() + " productos desde el archivo");
        }
    }

    private void mostrarListado(String mensaje, List<String> detalles) {
        ControladorAlertas.alertaGrandeListado(mensaje, new ArrayList<Object>(detalles), false);
    }

    private Set<String> identificadoresCargados() {
        Set<String> identificadores = new HashSet<>();
        for (int i = 0; i < tblDetalle.getRowCount(); i++) {
            String identificador = obtenerValorTabla(i, 1);
            if (!identificador.isEmpty()) {
                identificadores.add(identificador);
            }
        }
        return identificadores;
    }

    private void btnGuardarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnGuardarActionPerformed
        guardar();
    }//GEN-LAST:event_btnGuardarActionPerformed

    private void btnGuardarKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_btnGuardarKeyReleased
        if (evt.getKeyCode() == KeyEvent.VK_ENTER) {
            guardar();
        }
    }//GEN-LAST:event_btnGuardarKeyReleased

    private void btnLimpiarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLimpiarActionPerformed
        limpiar();
    }//GEN-LAST:event_btnLimpiarActionPerformed

    private void guardar() {
        if (tblInventario.isEditing()) {
            tblInventario.getCellEditor().stopCellEditing();
        }

        if (modeloInventario.getRowCount() == 0) {
            ControladorAlertas.alert("Agregue al menos un producto");
            return;
        }

        List<LineaInventarioInicial> lineas = new ArrayList<>();
        BigDecimal costoGeneral = BigDecimal.ZERO;
        List<Object> errores = new ArrayList<>();
        int primeraFilaConError = -1;

        for (int i = 0; i < modeloInventario.getRowCount(); i++) {
            String id = String.valueOf(modeloInventario.getValueAt(i, COL_ID));
            String codigo = String.valueOf(modeloInventario.getValueAt(i, COL_CODIGO));
            BigDecimal cantidad = cantidadDeFila(i);
            BigDecimal costo = costoDeFila(i);
            
            boolean conError = false;

            if (cantidad.signum() <= 0) {
                errores.add("La cantidad del producto " + codigo + " debe ser mayor a 0");
                conError = true;
            }

            if (costo.compareTo(BigDecimal.ZERO) <= 0) {
                errores.add("El costo del producto " + codigo + " debe ser mayor a 0");
                conError = true;
            }

            if (conError) {
                if (primeraFilaConError < 0) {
                    primeraFilaConError = i;
                }
                continue;
            }

            LineaInventarioInicial linea = new LineaInventarioInicial(productosCargados.get(id), cantidad, costo, pluDeFila(i),
                    unidadesPorPresentacionDeFila(i), String.valueOf(modeloInventario.getValueAt(i, COL_DESCRIPCION)));
            lineas.add(linea);
            costoGeneral = costoGeneral.add(linea.getTotalCosto());
        }

        if (!errores.isEmpty()) {
            tblInventario.setRowSelectionInterval(primeraFilaConError, primeraFilaConError);
            tblInventario.scrollRectToVisible(tblInventario.getCellRect(primeraFilaConError, 0, true));
            ControladorAlertas.alertaGrandeListado("Corrija los siguientes errores para guardar el inventario inicial:", errores, false);
            return;
        }

        if (!ControladorAlertas.option("¿Guardar el inventario inicial de " + lineas.size() + " productos por un costo general de "
                + big.setMoneda(costoGeneral) + "?")) {
            return;
        }

        try {
            servicioInventarioInicial.guardar(lineas, generarDetalleProductos());
        } catch (SQLException | RuntimeException ex) {
            Logger.getLogger(VistaInventarioInicial.class.getName()).log(Level.SEVERE, null, ex);
            ControladorAlertas.alertFail(ex.getMessage() == null ? "No se pudo guardar el inventario inicial" : ex.getMessage());
            return;
        }

        ControladorAlertas.alertSuccess("Inventario agregado con éxito");
        limpiar();
    }

    private void limpiar() {
        if (tblInventario.isEditing()) {
            tblInventario.getCellEditor().cancelCellEditing();
        }

        while (modeloInventario.getRowCount() > 0) {
            modeloInventario.removeRow(0);
        }

        productosCargados.clear();
        excelCargado = false;
        eliminarRegistros();
        txtProducto.setText("");
        txtCantidad.setText(DatosMaestra.getCantidadEstablecidaAlCargar());
        actualizarTotales();
        txtProducto.requestFocus();
    }

    public void ventanaProductos(String codigo) {
        VistaBuscadorProductos buscar = new VistaBuscadorProductos(null, true, false, "");
        buscar.setOpc("inventarioInicial");
        buscar.setLocationRelativeTo(null);
        instancias.setBusProductos(buscar);
        instancias.setCampoActual(txtProducto);
        txtProducto.requestFocus();
        buscar.noEncontrado(codigo.replace("'", "//"));
        buscar.show();
    }

    private void btnCargarPlantillaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCargarPlantillaActionPerformed
        cargarDesdeExcel();
    }//GEN-LAST:event_btnCargarPlantillaActionPerformed

    private void btnCargarPlantillaKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_btnCargarPlantillaKeyReleased
        if (evt.getKeyCode() == KeyEvent.VK_ENTER) {
            cargarDesdeExcel();
        }
    }//GEN-LAST:event_btnCargarPlantillaKeyReleased

    private void txtProducto1KeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtProducto1KeyReleased
    }//GEN-LAST:event_txtProducto1KeyReleased

    private void btnQuitarProductoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnQuitarProductoActionPerformed
        quitarProductoSeleccionado();
    }//GEN-LAST:event_btnQuitarProductoActionPerformed

    private void btnQuitarProductoKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_btnQuitarProductoKeyReleased
        // TODO add your handling code here:
    }//GEN-LAST:event_btnQuitarProductoKeyReleased

    private void btnDescargarPlantillaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnDescargarPlantillaActionPerformed
        String plantilla = instancias.getConfiguraciones().isProductosDetallados()
                ? DescargadorPlantillas.CARGAR_INVENTARIO_DETALLADO : DescargadorPlantillas.CARGAR_INVENTARIO;
        DescargadorPlantillas.descargar(this, plantilla);
    }//GEN-LAST:event_btnDescargarPlantillaActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private Vista.Estilos.Componentes.BotonAccion btnBusProd;
    private Vista.Estilos.Componentes.BotonAccion btnCargarPlantilla;
    private Vista.Estilos.Componentes.BotonAccion btnDescargarPlantilla;
    private Vista.Estilos.Componentes.BotonAccion btnGuardar;
    private Vista.Estilos.Componentes.BotonAccion btnLimpiar;
    private Vista.Estilos.Componentes.BotonAccion btnQuitarProducto;
    private javax.swing.ButtonGroup grupoInventarios;
    private Vista.Estilos.Componentes.Etiqueta jLabel2;
    private javax.swing.JScrollPane jScrollPane4;
    private Vista.Estilos.Componentes.Etiqueta lbCantidad;
    private Vista.Estilos.Componentes.PanelTarjeta pnlBotones;
    private Vista.Estilos.Componentes.PanelTarjeta pnlCargarProducto;
    private javax.swing.JPanel pnlInventarioInicial;
    private javax.swing.JPanel pnlInvisible;
    private javax.swing.JPanel pnlTabla;
    private javax.swing.JScrollPane scrFormulario;
    private Vista.Estilos.Componentes.TablaEstilo tblDetalle;
    private Vista.Estilos.Componentes.CampoTexto txtCantidad;
    private Vista.Estilos.Componentes.CampoTexto txtProducto;
    private Vista.Estilos.Componentes.CampoTexto txtProducto1;
    // End of variables declaration//GEN-END:variables
}
