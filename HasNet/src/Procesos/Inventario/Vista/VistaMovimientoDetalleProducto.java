package Procesos.Inventario.Vista;

import Vista.Buscadores.BuscadoresCatalogo;
import Vista.Buscadores.VistaBuscadorCatalogo;

import Controlador.Alertas.ControladorAlertas;

import Utilidades.Contactos.Bodegas;

import Dao.Productos.DaoProducto;

import Enums.DetalleTipoProducto;
import Enums.TipoDocumento;
import Modelo.Inventario.DetalleProducto;
import Vista.Productos.ReceptorDetallado;
import Vista.Productos.ReceptorProductoSalida;
import Vista.Productos.VistaAjusteInventario;
import Vista.Productos.VistaIngreso;
import Vista.Productos.VistaInventarioInicial;
import Vista.Ventas.VistaFactura;
import clases.Instancias;
import Utilidades.SelectorFechaAdaptable;
import Utilidades.Utilidades;
import clases.big;
import clases.metodosGenerales;
import Modelo.Productos.ModeloProducto;
import java.awt.Color;
import javax.swing.JComponent;
import javax.swing.KeyStroke;
import javax.swing.RowFilter;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.event.KeyEvent;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.math.BigDecimal;
import java.util.List;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.swing.JDialog;
import javax.swing.table.TableColumn;

public final class VistaMovimientoDetalleProducto extends javax.swing.JDialog {
    private final DaoProducto daoProducto = new DaoProducto();

    Instancias instancias;
    metodosGenerales metodos = new metodosGenerales();
    String prodOficial = "";
    String tipoDocumento = "";
    String tipoMovimiento = "";
    String tipoProducto = "";
    BigDecimal valorUnitarioDigitado;
    TableRowSorter modeloOrdenado;

    private final Map<String, List<Object[]>> origenesPorClave = new LinkedHashMap<>();

    public VistaMovimientoDetalleProducto(java.awt.Frame parent, boolean modal, ModeloProducto producto, List<DetalleProducto> detallesProductos,
            String tipoMovimiento, String tipoDocumento, BigDecimal valorUnitario) {
        super(parent, modal);
        initComponents();

        this.getRootPane().registerKeyboardAction(accion("cerrar", this), KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), JComponent.WHEN_IN_FOCUSED_WINDOW);
        instancias = Instancias.getInstancias();

        this.setTitle("Detallado");

        DefaultTableModel modelo = (DefaultTableModel) tblDetalle.getModel();
        modeloOrdenado = new TableRowSorter<>(modelo);
        tblDetalle.setRowSorter(modeloOrdenado);

        this.prodOficial = producto.getIdSistema();
        this.tipoProducto = producto.getTipoProducto();
        this.tipoMovimiento = tipoMovimiento;
        this.tipoDocumento = tipoDocumento;
        this.valorUnitarioDigitado = valorUnitario;

        lbTitulo.setText(producto.getDescripcion());

        if (this.tipoMovimiento.equals("Entrada")) {
            configurarEntrada(tipoProducto, detallesProductos, modelo);
        } else {
            configurarSalida(tipoProducto, prodOficial, modelo);
        }
        ajustarAPantalla();
    }

    private void ajustarAPantalla() {
        pack();
        java.awt.Rectangle area = java.awt.GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
        setSize(Math.min(getWidth(), area.width), Math.min(getHeight(), area.height));
    }

    /**
     * Configura columnas, encabezados, filtros y filas para un movimiento de
     * Entrada.
     */
    private void configurarEntrada(String tipoProd, List<DetalleProducto> detallesProductos, DefaultTableModel modelo) {
        if (detallesProductos == null) {
            detallesProductos = new java.util.ArrayList<>();
        }

        ocultarColumna(4);
        ocultarColumna(5);

        if (DetalleTipoProducto.esSerialOImei(tipoProd)) {
            pnlColor.setVisible(false);
            pnlFechaLote.setVisible(false);

            for (DetalleProducto detalle : detallesProductos) {
                modelo.addRow(new Object[]{detalle.getImei(), detalle.getColor(), "", BigDecimal.ONE, false, "", ""});
            }

            tituloColumna(0, "Imei");
            ocultarColumna(2);
            ocultarColumna(3);

            if (esTipo(tipoProd, DetalleTipoProducto.IMEI)) {
                lbFiltro1.setText("Imei:");
            } else {
                tituloColumna(0, "Serial");
                lbFiltro1.setText("Serial:");
                lbImei.setText("Serial:");
            }

            tituloColumna(1, "Color");
            tblDetalle.getTableHeader().repaint();

            if (esTipo(tipoProd, DetalleTipoProducto.SERIAL)) {
                lbFiltro2.setVisible(false);
                txtFiltro2.setVisible(false);
                txtColor.setVisible(false);
                lbColor1.setVisible(false);
                ocultarColumna(1);
            }

            lbFiltro2.setText("Color:");
            lbFiltro3.setVisible(false);
            txtFiltro3.setVisible(false);
            txtImei.requestFocus();
        } else if (DetalleTipoProducto.esColorOTalla(tipoProd)) {
            lbFiltro1.setText("Color:");
            lbFiltro2.setText("Talla:");

            txtColor1.requestFocus();

            tituloColumna(0, "Color");
            tituloColumna(1, "Talla");

            if (esTipo(tipoProd, DetalleTipoProducto.COLOR)) {
                lbTalla.setVisible(false);
                txtTalla.setVisible(false);
                lbFiltro2.setVisible(false);
                txtFiltro2.setVisible(false);
                lbFiltro3.setVisible(false);
                txtFiltro3.setVisible(false);
                ocultarColumna(1);
            } else if (esTipo(tipoProd, DetalleTipoProducto.COLOR_TALLA)) {
                lbFiltro3.setVisible(false);
                txtFiltro3.setVisible(false);
            } else {
                tituloColumna(0, "Talla");
                lbFiltro1.setText("Talla:");
                lbFiltro2.setVisible(false);
                txtFiltro2.setVisible(false);
                lbFiltro3.setVisible(false);
                txtFiltro3.setVisible(false);
                lbColor.setVisible(false);
                txtColor1.setVisible(false);
                ocultarColumna(1);
                txtTalla.requestFocus();
            }

            tblDetalle.getTableHeader().repaint();

            for (DetalleProducto detalle : detallesProductos) {
                if (esTipo(tipoProd, DetalleTipoProducto.TALLA)) {
                    modelo.addRow(new Object[]{detalle.getTalla(), "", "", Utilidades.formatearCantidadVista(detalle.getCantidad()), false, "", ""});
                } else {
                    modelo.addRow(new Object[]{detalle.getColor(), detalle.getTalla(), "", Utilidades.formatearCantidadVista(detalle.getCantidad()), false, "", ""});
                }
            }

            pnlFechaLote.setVisible(false);
            pnlImei.setVisible(false);
            ocultarColumna(2);
        } else if (esTipo(tipoProd, DetalleTipoProducto.FECHA_LOTE)) {
            tituloColumna(0, "Lote");
            tituloColumna(1, "Fecha Vence");
            tituloColumna(2, "Temperatura");
            tblDetalle.getTableHeader().repaint();

            lbFiltro1.setText("Lote:");
            lbFiltro2.setText("Fecha V:");
            lbFiltro3.setText("Temp:");

            for (DetalleProducto detalle : detallesProductos) {
                modelo.addRow(new Object[]{detalle.getLote(), detalle.getFechaVencimiento(), detalle.getTemperatura(),
                    Utilidades.formatearCantidadVista(detalle.getCantidad()), false, "", ""});
            }

            pnlImei.setVisible(false);
            pnlColor.setVisible(false);
            dtFVence.requestFocus();
        }
    }

    /**
     * Configura columnas, encabezados, filtros y filas para un movimiento de
     * Salida.
     */
    private void configurarSalida(String tipoProd, String producto, DefaultTableModel modelo) {
        Object[][] existencias = instancias.getSql().obtenerProductosDetallePorProducto(producto, Bodegas.predeterminada());
        if (!DetalleTipoProducto.esSerialOImei(tipoProd)) {
            existencias = descontarCargadoEnDocumento(existencias);
        }

        pnlColor.setVisible(false);
        pnlFechaLote.setVisible(false);
        pnlImei.setVisible(false);

        if (DetalleTipoProducto.esSerialOImei(tipoProd)) {
            if (esTipo(tipoProd, DetalleTipoProducto.SERIAL) || esTipo(tipoProd, DetalleTipoProducto.SERIAL_COLOR)) {
                tituloColumna(0, "Serial");
            } else {
                tituloColumna(0, "Imei");
            }

            tituloColumna(1, "Color");
            tblDetalle.getTableHeader().repaint();

            for (Object[] reg : existencias) {
                modelo.addRow(new Object[]{reg[3], reg[7], "", "1", false, "", reg[8]});
            }

            if (esTipo(tipoProd, DetalleTipoProducto.SERIAL)) {
                lbFiltro2.setVisible(false);
                txtFiltro2.setVisible(false);
                txtColor.setVisible(false);
                lbColor1.setVisible(false);
                ocultarColumna(1);
            }

            ocultarColumna(2);
            ocultarColumna(3);
            ocultarColumna(5);

            if (esTipo(tipoProd, DetalleTipoProducto.IMEI)) {
                lbFiltro1.setText("Imei:");
            } else {
                lbFiltro1.setText("Serial:");
            }

            lbFiltro2.setText("Color:");
            lbFiltro3.setVisible(false);
            txtFiltro3.setVisible(false);
        } else if (DetalleTipoProducto.esColorOTalla(tipoProd)) {
            tituloColumna(0, "Color");
            tituloColumna(1, "Talla");

            lbFiltro1.setText("Color:");
            lbFiltro2.setText("Talla:");

            if (esTipo(tipoProd, DetalleTipoProducto.TALLA)) {
                tituloColumna(0, "Talla");
                for (Object[] reg : apilarExistencias(existencias)) {
                    modelo.addRow(new Object[]{reg[9], "", "", Utilidades.formatearCantidadVista(reg[2].toString()), false, "", reg[8]});
                }
            } else {
                for (Object[] reg : apilarExistencias(existencias)) {
                    modelo.addRow(new Object[]{reg[7], reg[9], "", Utilidades.formatearCantidadVista(reg[2].toString()), false, "", reg[8]});
                }
            }

            tblDetalle.getTableHeader().repaint();

            if (esTipo(tipoProd, DetalleTipoProducto.TALLA)) {
                lbFiltro1.setText("Talla:");
                lbFiltro2.setVisible(false);
                txtFiltro2.setVisible(false);
            } else if (esTipo(tipoProd, DetalleTipoProducto.COLOR)) {
                lbFiltro2.setVisible(false);
                txtFiltro2.setVisible(false);
            }

            if (!esTipo(tipoProd, DetalleTipoProducto.COLOR_TALLA)) {
                ocultarColumna(1);
            }

            ocultarColumna(2);
            lbFiltro3.setVisible(false);
            txtFiltro3.setVisible(false);
        } else if (esTipo(tipoProd, DetalleTipoProducto.FECHA_LOTE)) {
            tituloColumna(0, "Lote");
            tituloColumna(1, "Fecha Vence");
            tituloColumna(2, "Temperatura");

            lbFiltro1.setText("Lote:");
            lbFiltro2.setText("Fecha V:");
            lbFiltro3.setText("Temp:");

            for (Object[] reg : apilarExistencias(existencias)) {
                modelo.addRow(new Object[]{reg[4], reg[5], reg[6], Utilidades.formatearCantidadVista(reg[2].toString()), false, "", reg[8]});
            }
        }
    }

    private Object[][] descontarCargadoEnDocumento(Object[][] existencias) {
        List<Object[]> restantes = new ArrayList<>();
        for (Object[] reg : existencias) {
            BigDecimal disponible = Utilidades.convertirBigDecimal(reg[2].toString())
                    .subtract(cantidadYaCargada(String.valueOf(reg[8])));
            if (disponible.signum() > 0) {
                Object[] copia = reg.clone();
                copia[2] = disponible.toPlainString();
                restantes.add(copia);
            }
        }
        return restantes.toArray(new Object[0][]);
    }

    private BigDecimal cantidadYaCargada(String idDetalle) {
        VistaFactura vistaDocumento = obtenerVistaDocumento();
        if (vistaDocumento != null) {
            return vistaDocumento.cantidadCargadaDetalle(idDetalle);
        }
        ReceptorProductoSalida receptor = obtenerReceptorSalida();
        return receptor == null ? BigDecimal.ZERO : receptor.cantidadCargadaDetalle(idDetalle);
    }

    private List<Object[]> apilarExistencias(Object[][] existencias) {
        origenesPorClave.clear();
        Map<String, Object[]> apiladas = new LinkedHashMap<>();

        for (Object[] reg : existencias) {
            String clave = claveExistencia(reg);
            BigDecimal disponible = Utilidades.convertirBigDecimal(reg[2].toString());

            Object[] apilada = apiladas.get(clave);
            if (apilada == null) {
                apilada = new Object[reg.length];
                System.arraycopy(reg, 0, apilada, 0, reg.length);
                apilada[2] = disponible;
                apiladas.put(clave, apilada);
                origenesPorClave.put(clave, new ArrayList<Object[]>());
            } else {
                apilada[2] = ((BigDecimal) apilada[2]).add(disponible);
            }

            origenesPorClave.get(clave).add(new Object[]{reg[8], disponible});
        }

        for (List<Object[]> origenes : origenesPorClave.values()) {
            Collections.sort(origenes, new Comparator<Object[]>() {
                @Override
                public int compare(Object[] a, Object[] b) {
                    return compararIds(String.valueOf(a[0]), String.valueOf(b[0]));
                }
            });
        }

        return new ArrayList<>(apiladas.values());
    }

    private static int compararIds(String a, String b) {
        try {
            return Long.valueOf(a).compareTo(Long.valueOf(b));
        } catch (NumberFormatException e) {
            return a.compareTo(b);
        }
    }

    private String claveExistencia(Object[] reg) {
        if (esTipo(tipoProducto, DetalleTipoProducto.TALLA)) {
            return String.valueOf(reg[9]);
        }
        if (esTipo(tipoProducto, DetalleTipoProducto.COLOR)) {
            return String.valueOf(reg[7]);
        }
        if (esTipo(tipoProducto, DetalleTipoProducto.COLOR_TALLA)) {
            return reg[7] + "|" + reg[9];
        }
        return reg[4] + "|" + reg[5] + "|" + reg[6];
    }

    private String claveFila(int fila) {
        Object detalle1 = tblDetalle.getValueAt(fila, 0);
        Object detalle2 = tblDetalle.getValueAt(fila, 1);
        Object detalle3 = tblDetalle.getValueAt(fila, 2);

        if (esTipo(tipoProducto, DetalleTipoProducto.TALLA) || esTipo(tipoProducto, DetalleTipoProducto.COLOR)) {
            return String.valueOf(detalle1);
        }
        if (esTipo(tipoProducto, DetalleTipoProducto.COLOR_TALLA)) {
            return detalle1 + "|" + detalle2;
        }
        return detalle1 + "|" + detalle2 + "|" + detalle3;
    }

    private void ocultarColumna(int columna) {
        TableColumn col = tblDetalle.getColumnModel().getColumn(columna);
        col.setMinWidth(0);
        col.setPreferredWidth(0);
        col.setMaxWidth(0);
    }

    private String obtenerValorTabla(int row, int col) {
        Object value = tblDetalle.getValueAt(row, col);
        return value != null ? value.toString() : "";
    }

    private void tituloColumna(int columna, String texto) {
        tblDetalle.getTableHeader().getColumnModel().getColumn(columna).setHeaderValue(texto);
    }

    private static boolean esTipo(String valor, DetalleTipoProducto tipo) {
        return tipo.getValue().equals(valor);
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

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        filtro = new javax.swing.ButtonGroup();
        jPopupMenu1 = new javax.swing.JPopupMenu();
        popBorrar = new javax.swing.JMenuItem();
        jPanel1 = new javax.swing.JPanel();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblDetalle = new Vista.Estilos.Componentes.TablaEstilo();
        lbTitulo = new Vista.Estilos.Componentes.Etiqueta();
        btnCargarRegistros = new Vista.Estilos.Componentes.BotonAccion();
        pnlImei = new javax.swing.JPanel();
        lbImei = new Vista.Estilos.Componentes.Etiqueta();
        txtImei = new Vista.Estilos.Componentes.CampoTexto();
        btnCargarImei = new Vista.Estilos.Componentes.BotonAccion();
        lbColor1 = new Vista.Estilos.Componentes.Etiqueta();
        txtColor = new Vista.Estilos.Componentes.CampoTexto();
        pnlBuscadorColorTalla = new Vista.Estilos.Componentes.PanelTarjeta();
        lbFiltro1 = new Vista.Estilos.Componentes.Etiqueta();
        txtFiltro1 = new Vista.Estilos.Componentes.CampoTexto();
        lbFiltro2 = new Vista.Estilos.Componentes.Etiqueta();
        txtFiltro2 = new Vista.Estilos.Componentes.CampoTexto();
        lbFiltro3 = new Vista.Estilos.Componentes.Etiqueta();
        txtFiltro3 = new Vista.Estilos.Componentes.CampoTexto();
        jSeparator1 = new javax.swing.JSeparator();
        pnlColor = new javax.swing.JPanel();
        lbColor = new Vista.Estilos.Componentes.Etiqueta();
        txtColor1 = new Vista.Estilos.Componentes.CampoTexto();
        btnCargarColor = new Vista.Estilos.Componentes.BotonAccion();
        txtCant = new Vista.Estilos.Componentes.CampoTexto();
        jLabel6 = new Vista.Estilos.Componentes.Etiqueta();
        lbTalla = new Vista.Estilos.Componentes.Etiqueta();
        txtTalla = new Vista.Estilos.Componentes.CampoTexto();
        pnlFechaLote = new javax.swing.JPanel();
        jLabel1 = new Vista.Estilos.Componentes.Etiqueta();
        jLabel2 = new Vista.Estilos.Componentes.Etiqueta();
        txtLote = new Vista.Estilos.Componentes.CampoTexto();
        btnCargarFecha = new Vista.Estilos.Componentes.BotonAccion();
        jLabel3 = new Vista.Estilos.Componentes.Etiqueta();
        txtTemp = new Vista.Estilos.Componentes.CampoTexto();
        jLabel4 = new Vista.Estilos.Componentes.Etiqueta();
        txtCant1 = new Vista.Estilos.Componentes.CampoTexto();
        dtFVence = new SelectorFechaAdaptable();

        popBorrar.setFont(new java.awt.Font("Arial", 1, 14)); // NOI18N
        popBorrar.setIcon(new javax.swing.ImageIcon(getClass().getResource("/imagenes/comun/eliminar-cancelar-icono-4935-16.png"))); // NOI18N
        popBorrar.setText("Borrar");
        popBorrar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                popBorrarActionPerformed(evt);
            }
        });
        jPopupMenu1.add(popBorrar);

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("ANULACIÓN");
        setResizable(false);
        addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                formKeyPressed(evt);
            }
            public void keyReleased(java.awt.event.KeyEvent evt) {
                formKeyReleased(evt);
            }
        });

        jPanel1.setBackground(new java.awt.Color(251, 252, 253));

        tblDetalle.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Detalle 1", "Detalle 2", "Detalle 3", "Cant", "Sel", "Cant", "Codigo"
            }
        ) {
            Class[] types = new Class [] {
                java.lang.Object.class, java.lang.Object.class, java.lang.Object.class, java.lang.Object.class, java.lang.Boolean.class, java.lang.Object.class, java.lang.Object.class
            };
            boolean[] canEdit = new boolean [] {
                false, false, false, false, true, true, true
            };

            public Class getColumnClass(int columnIndex) {
                return types [columnIndex];
            }

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tblDetalle.setComponentPopupMenu(jPopupMenu1);
        tblDetalle.setFont(new java.awt.Font("Arial", 0, 16)); // NOI18N
        tblDetalle.setRowHeight(30);
        tblDetalle.getTableHeader().setReorderingAllowed(false);
        tblDetalle.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tblDetalleMouseClicked(evt);
            }
        });
        jScrollPane1.setViewportView(tblDetalle);
        if (tblDetalle.getColumnModel().getColumnCount() > 0) {
            tblDetalle.getColumnModel().getColumn(3).setMinWidth(50);
            tblDetalle.getColumnModel().getColumn(3).setPreferredWidth(100);
            tblDetalle.getColumnModel().getColumn(3).setMaxWidth(120);
            tblDetalle.getColumnModel().getColumn(4).setMinWidth(40);
            tblDetalle.getColumnModel().getColumn(4).setPreferredWidth(40);
            tblDetalle.getColumnModel().getColumn(4).setMaxWidth(40);
            tblDetalle.getColumnModel().getColumn(5).setMinWidth(50);
            tblDetalle.getColumnModel().getColumn(5).setPreferredWidth(50);
            tblDetalle.getColumnModel().getColumn(5).setMaxWidth(60);
            tblDetalle.getColumnModel().getColumn(6).setMinWidth(0);
            tblDetalle.getColumnModel().getColumn(6).setPreferredWidth(0);
            tblDetalle.getColumnModel().getColumn(6).setMaxWidth(0);
        }

        lbTitulo.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lbTitulo.setText("DETALLADO DEL PRODUCTO:");
        lbTitulo.setFont(new java.awt.Font("Arial", 1, 16)); // NOI18N

        btnCargarRegistros.setText("Cargar");
        btnCargarRegistros.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCargarRegistrosActionPerformed(evt);
            }
        });

        pnlImei.setBackground(new java.awt.Color(251, 252, 253));

        lbImei.setText("Imei:");
        lbImei.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N

        txtImei.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        txtImei.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        txtImei.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtImeiKeyReleased(evt);
            }
        });

        btnCargarImei.setIcon(new javax.swing.ImageIcon(getClass().getResource("/imagenes/procesos/aceptar1.png"))); // NOI18N
        btnCargarImei.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCargarImeiActionPerformed(evt);
            }
        });

        lbColor1.setText("Color:");
        lbColor1.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N

        txtColor.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        txtColor.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        txtColor.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtColorKeyReleased(evt);
            }
        });

        javax.swing.GroupLayout pnlImeiLayout = new javax.swing.GroupLayout(pnlImei);
        pnlImei.setLayout(pnlImeiLayout);
        pnlImeiLayout.setHorizontalGroup(
            pnlImeiLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlImeiLayout.createSequentialGroup()
                .addGap(0, 0, 0)
                .addComponent(lbImei, javax.swing.GroupLayout.PREFERRED_SIZE, 46, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(txtImei, javax.swing.GroupLayout.PREFERRED_SIZE, 139, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(20, 20, 20)
                .addComponent(lbColor1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(txtColor, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(btnCargarImei, javax.swing.GroupLayout.PREFERRED_SIZE, 46, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
        );
        pnlImeiLayout.setVerticalGroup(
            pnlImeiLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlImeiLayout.createSequentialGroup()
                .addGap(5, 5, 5)
                .addGroup(pnlImeiLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(btnCargarImei, javax.swing.GroupLayout.PREFERRED_SIZE, 0, Short.MAX_VALUE)
                    .addGroup(pnlImeiLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(lbImei, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(txtImei, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(lbColor1, javax.swing.GroupLayout.DEFAULT_SIZE, 30, Short.MAX_VALUE)
                        .addComponent(txtColor, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(5, 5, 5))
        );

        pnlBuscadorColorTalla.setTitulo("Buscador");

        lbFiltro1.setText("Filtro 1:");
        lbFiltro1.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N

        txtFiltro1.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        txtFiltro1.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtFiltro1KeyReleased(evt);
            }
        });

        lbFiltro2.setText("Filtro 2:");
        lbFiltro2.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N

        txtFiltro2.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        txtFiltro2.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtFiltro2KeyReleased(evt);
            }
        });

        lbFiltro3.setText("Filtro 3:");
        lbFiltro3.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N

        txtFiltro3.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        txtFiltro3.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtFiltro3KeyReleased(evt);
            }
        });

        javax.swing.GroupLayout pnlBuscadorColorTallaLayout = new javax.swing.GroupLayout(pnlBuscadorColorTalla);
        pnlBuscadorColorTalla.setLayout(pnlBuscadorColorTallaLayout);
        pnlBuscadorColorTallaLayout.setHorizontalGroup(
            pnlBuscadorColorTallaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlBuscadorColorTallaLayout.createSequentialGroup()
                .addGap(5, 5, 5)
                .addComponent(lbFiltro1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(txtFiltro1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(22, 22, 22)
                .addComponent(lbFiltro2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(txtFiltro2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(21, 21, 21)
                .addComponent(lbFiltro3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(txtFiltro3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
        );
        pnlBuscadorColorTallaLayout.setVerticalGroup(
            pnlBuscadorColorTallaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlBuscadorColorTallaLayout.createSequentialGroup()
                .addGap(3, 3, 3)
                .addGroup(pnlBuscadorColorTallaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(txtFiltro3, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lbFiltro3, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtFiltro2, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lbFiltro2, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtFiltro1, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lbFiltro1, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(5, 5, 5))
        );

        jSeparator1.setForeground(new java.awt.Color(221, 226, 232));

        pnlColor.setBackground(new java.awt.Color(251, 252, 253));

        lbColor.setText("Color:");
        lbColor.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N

        txtColor1.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        txtColor1.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        txtColor1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtColor1ActionPerformed(evt);
            }
        });
        txtColor1.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtColor1KeyReleased(evt);
            }
        });

        btnCargarColor.setIcon(new javax.swing.ImageIcon(getClass().getResource("/imagenes/procesos/aceptar1.png"))); // NOI18N
        btnCargarColor.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCargarColorActionPerformed(evt);
            }
        });

        txtCant.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        txtCant.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        txtCant.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyTyped(java.awt.event.KeyEvent evt) {
                txtCantKeyTyped(evt);
            }
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtCantKeyReleased(evt);
            }
        });

        jLabel6.setText("Cantidad:");
        jLabel6.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N

        lbTalla.setText("Talla:");
        lbTalla.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N

        txtTalla.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        txtTalla.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        txtTalla.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyTyped(java.awt.event.KeyEvent evt) {
                txtTallaKeyTyped(evt);
            }
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtTallaKeyReleased(evt);
            }
        });

        javax.swing.GroupLayout pnlColorLayout = new javax.swing.GroupLayout(pnlColor);
        pnlColor.setLayout(pnlColorLayout);
        pnlColorLayout.setHorizontalGroup(
            pnlColorLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlColorLayout.createSequentialGroup()
                .addGap(0, 0, 0)
                .addComponent(lbColor, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(txtColor1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(lbTalla, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(txtTalla, javax.swing.GroupLayout.PREFERRED_SIZE, 66, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jLabel6, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(txtCant, javax.swing.GroupLayout.PREFERRED_SIZE, 59, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(btnCargarColor, javax.swing.GroupLayout.PREFERRED_SIZE, 46, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
        );
        pnlColorLayout.setVerticalGroup(
            pnlColorLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlColorLayout.createSequentialGroup()
                .addGap(4, 4, 4)
                .addGroup(pnlColorLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addGroup(pnlColorLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(txtColor1, javax.swing.GroupLayout.DEFAULT_SIZE, 30, Short.MAX_VALUE)
                        .addComponent(txtCant, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(jLabel6, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(txtTalla, javax.swing.GroupLayout.DEFAULT_SIZE, 30, Short.MAX_VALUE)
                        .addComponent(lbTalla, javax.swing.GroupLayout.DEFAULT_SIZE, 30, Short.MAX_VALUE))
                    .addComponent(lbColor, javax.swing.GroupLayout.DEFAULT_SIZE, 31, Short.MAX_VALUE)
                    .addComponent(btnCargarColor, javax.swing.GroupLayout.PREFERRED_SIZE, 0, Short.MAX_VALUE))
                .addGap(4, 4, 4))
        );

        pnlFechaLote.setBackground(new java.awt.Color(251, 252, 253));

        jLabel1.setText("Fecha de vencimiento:");
        jLabel1.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N

        jLabel2.setText("Número lote:");
        jLabel2.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N

        txtLote.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        txtLote.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        txtLote.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtLoteKeyReleased(evt);
            }
        });

        btnCargarFecha.setIcon(new javax.swing.ImageIcon(getClass().getResource("/imagenes/procesos/aceptar1.png"))); // NOI18N
        btnCargarFecha.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCargarFechaActionPerformed(evt);
            }
        });

        jLabel3.setText("Cantidad:");
        jLabel3.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N

        txtTemp.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        txtTemp.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        txtTemp.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtTempKeyReleased(evt);
            }
        });

        jLabel4.setText("Temperatura:");
        jLabel4.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N

        txtCant1.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        txtCant1.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        txtCant1.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtCant1KeyReleased(evt);
            }
        });

        javax.swing.GroupLayout pnlFechaLoteLayout = new javax.swing.GroupLayout(pnlFechaLote);
        pnlFechaLote.setLayout(pnlFechaLoteLayout);
        pnlFechaLoteLayout.setHorizontalGroup(
            pnlFechaLoteLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlFechaLoteLayout.createSequentialGroup()
                .addGap(0, 0, 0)
                .addGroup(pnlFechaLoteLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(jLabel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jLabel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(pnlFechaLoteLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(dtFVence, javax.swing.GroupLayout.DEFAULT_SIZE, 117, Short.MAX_VALUE)
                    .addComponent(txtLote, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(18, 18, 18)
                .addGroup(pnlFechaLoteLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel4, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(pnlFechaLoteLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(txtTemp, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(txtCant1, javax.swing.GroupLayout.PREFERRED_SIZE, 62, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addComponent(btnCargarFecha, javax.swing.GroupLayout.PREFERRED_SIZE, 44, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        pnlFechaLoteLayout.setVerticalGroup(
            pnlFechaLoteLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlFechaLoteLayout.createSequentialGroup()
                .addGap(3, 3, 3)
                .addGroup(pnlFechaLoteLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(pnlFechaLoteLayout.createSequentialGroup()
                        .addGroup(pnlFechaLoteLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(txtCant1, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(dtFVence, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(3, 3, 3)
                        .addGroup(pnlFechaLoteLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel4, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(txtTemp, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(txtLote, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(5, 5, 5))
                    .addGroup(pnlFechaLoteLayout.createSequentialGroup()
                        .addComponent(btnCargarFecha, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addContainerGap())))
        );

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(btnCargarRegistros, javax.swing.GroupLayout.PREFERRED_SIZE, 149, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                .addGap(25, 25, 25)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(jSeparator1)
                    .addComponent(lbTitulo, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(pnlBuscadorColorTalla, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jScrollPane1, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, 506, Short.MAX_VALUE)
                    .addComponent(pnlImei, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(pnlColor, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(pnlFechaLote, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(25, 25, 25))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                .addGap(5, 5, 5)
                .addComponent(lbTitulo, javax.swing.GroupLayout.PREFERRED_SIZE, 29, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(5, 5, 5)
                .addComponent(pnlBuscadorColorTalla, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 345, Short.MAX_VALUE)
                .addGap(2, 2, 2)
                .addComponent(pnlFechaLote, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(3, 3, 3)
                .addComponent(pnlColor, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(2, 2, 2)
                .addComponent(pnlImei, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(2, 2, 2)
                .addComponent(jSeparator1, javax.swing.GroupLayout.PREFERRED_SIZE, 10, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(btnCargarRegistros, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(14, 14, 14))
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

    private void formKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_formKeyPressed

    }//GEN-LAST:event_formKeyPressed

    private void formKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_formKeyReleased
        // TODO add your handling code here:
    }//GEN-LAST:event_formKeyReleased

    private void btnCargarRegistrosActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCargarRegistrosActionPerformed
        if (tblDetalle.isEditing()) {
            tblDetalle.getCellEditor().stopCellEditing();
        }

        tblDetalle.removeEditor();
        tblDetalle.clearSelection();
        ModeloProducto productoOficial = daoProducto.obtenerDatosProducto(prodOficial, Bodegas.predeterminada());

        if (tipoMovimiento.equals("Entrada")) {
            if (!validarEntrada()) {
                return;
            }
            procesarEntrada(productoOficial);
        } else {
            if (!validarSalida()) {
                return;
            }
            procesarSalida(productoOficial);
        }

        this.dispose();
    }//GEN-LAST:event_btnCargarRegistrosActionPerformed

    private boolean validarEntrada() {
        if (tblDetalle.getRowCount() == 0) {
            ControladorAlertas.alert("Debe ingresar almenos un registro");
            txtImei.requestFocus();
            return false;
        }

        for (int i = 0; i < tblDetalle.getRowCount(); i++) {
            if (DetalleTipoProducto.esSerialOImei(tipoProducto)) {
                String id = "";
                try {
                    id = instancias.getSql().imeiExistente(obtenerValorTabla(i, 0));
                } catch (Exception e) {
                }
                if (id != null && !id.equals("")) {
                    String etiqueta = esTipo(tipoProducto, DetalleTipoProducto.IMEI) ? "imei" : "serial";
                    ControladorAlertas.alertFail("El " + etiqueta + " '" + obtenerValorTabla(i, 0) + "' ya existe !");
                    return false;
                }
            } else {
                BigDecimal cantidad;

                try {
                    cantidad = Utilidades.convertirBigDecimal(obtenerValorTabla(i, 3));
                } catch (Exception e) {
                    seleccionarCeldaError(i, 1);
                    ControladorAlertas.alertFail("Cantidad invalida");
                    return false;
                }

                if (cantidad.compareTo(BigDecimal.ZERO) <= 0) {
                    seleccionarCeldaError(i, 1);
                    ControladorAlertas.alertFail("Cantidad debe ser mayor a 0");
                    return false;
                }
            }
        }
        return true;
    }

    private boolean validarSalida() {
        for (int i = 0; i < tblDetalle.getRowCount(); i++) {

            if (!(Boolean) tblDetalle.getValueAt(i, 4)) {
                continue;
            }

            if (!DetalleTipoProducto.esSerialOImei(tipoProducto)) {

                BigDecimal cantidad;
                try {
                    cantidad = Utilidades.convertirBigDecimal(obtenerValorTabla(i, 5));
                } catch (Exception e) {
                    seleccionarCeldaError(i, 1);
                    ControladorAlertas.alert("La cantidad es inválida");
                    return false;
                }

                if (cantidad.compareTo(BigDecimal.ZERO) <= 0) {
                    seleccionarCeldaError(i, 1);
                    ControladorAlertas.alert("La cantidad debe ser mayor a 0");
                    return false;
                }

                BigDecimal stock = Utilidades.convertirBigDecimal(obtenerValorTabla(i, 3).replace(".", "").replace(",", "."));
                if (stock.compareTo(cantidad) < 0) {
                    seleccionarCeldaError(i, 1);
                    ControladorAlertas.alert("¡Cantidades insuficientes!");
                    return false;
                }
            }
        }
        return true;
    }

    private void seleccionarCeldaError(int fila, int columna) {
        tblDetalle.setColumnSelectionInterval(columna, columna);
        tblDetalle.setRowSelectionInterval(fila, fila);
        tblDetalle.editCellAt(fila, columna);
        tblDetalle.transferFocus();
    }

    private void procesarEntrada(ModeloProducto productoOficial) {
        if (this.tipoDocumento.equals(TipoDocumento.COMPRA.getValor()) || this.tipoDocumento.equals(TipoDocumento.ORDEN_COMPRA.getValor())) {
            VistaIngreso vista = this.tipoDocumento.equals(TipoDocumento.COMPRA.getValor())
                    ? instancias.getIngresos()
                    : instancias.getOrdenCompra();
            cargarDetalleEnVista(vista, productoOficial);
        } else if (tipoDocumento.equals(TipoDocumento.AJUSTE_ENTRADA.getValor())) {
            cargarDetalleEnVista(instancias.getVistaAjusteInventario(), productoOficial);
        } else if (tipoDocumento.equals(TipoDocumento.INVENTARIO_INICIAL.getValor())) {
            cargarDetalleInventarioInicial(productoOficial);
        }
    }

    private BigDecimal cargarFilasDetalle(String idProducto, String descripcion, ReceptorDetallado receptor) {
        BigDecimal cantidadTotal = BigDecimal.ZERO;

        if (DetalleTipoProducto.esSerialOImei(tipoProducto)) {
            for (int i = 0; i < tblDetalle.getRowCount(); i++) {
                cantidadTotal = cantidadTotal.add(BigDecimal.ONE);
                receptor.cargarDetallado(idProducto, obtenerValorTabla(i, 0), "", "", "",
                        BigDecimal.ONE, descripcion, obtenerValorTabla(i, 1), "");
            }
        } else if (DetalleTipoProducto.esColorOTalla(tipoProducto)) {
            for (int i = 0; i < tblDetalle.getRowCount(); i++) {
                BigDecimal cantidad = big.getMoneda(obtenerValorTabla(i, 3));
                cantidadTotal = cantidadTotal.add(cantidad);
                if (esTipo(tipoProducto, DetalleTipoProducto.TALLA)) {
                    receptor.cargarDetallado(idProducto, "", "", "", "", cantidad, descripcion, "", obtenerValorTabla(i, 0));
                } else {
                    receptor.cargarDetallado(idProducto, "", "", "", "", cantidad, descripcion, obtenerValorTabla(i, 0), obtenerValorTabla(i, 1));
                }
            }
        } else if (esTipo(tipoProducto, DetalleTipoProducto.FECHA_LOTE)) {
            for (int i = 0; i < tblDetalle.getRowCount(); i++) {
                BigDecimal cantidad = big.getMoneda(obtenerValorTabla(i, 3));
                cantidadTotal = cantidadTotal.add(cantidad);
                receptor.cargarDetallado(idProducto, "", obtenerValorTabla(i, 0), obtenerValorTabla(i, 1),
                        obtenerValorTabla(i, 2), cantidad, descripcion, "", "");
            }
        }
        return cantidadTotal;
    }

    private void cargarDetalleEnVista(VistaAjusteInventario vista, ModeloProducto productoOficial) {
        vista.eliminarRegistros(productoOficial.getIdSistema());
        BigDecimal cantidadTotal = cargarFilasDetalle(productoOficial.getIdSistema(), productoOficial.getDescripcion(), vista);
        vista.cargarProducto(productoOficial.getIdSistema(), cantidadTotal, 1, "Check-seguridad", "", "", "", "", "", "");
    }

    private void cargarDetalleEnVista(VistaIngreso vista, ModeloProducto productoOficial) {
        vista.eliminarRegistros(productoOficial.getIdSistema());
        BigDecimal cantidadTotal = cargarFilasDetalle(productoOficial.getIdSistema(), productoOficial.getDescripcion(), vista);
        vista.cargarProductoDesdeDetalleProducto(productoOficial.getIdSistema(), cantidadTotal, this.valorUnitarioDigitado);
    }

    private void cargarDetalleInventarioInicial(ModeloProducto productoOficial) {
        VistaInventarioInicial invInicial = instancias.getInventarioInicial();
        invInicial.eliminarRegistros(productoOficial.getIdSistema());
        BigDecimal cantidadTotal = cargarFilasDetalle(productoOficial.getIdSistema(), productoOficial.getDescripcion(), invInicial);
        invInicial.actualizarCantidadProducto(productoOficial.getIdSistema(), cantidadTotal);
    }

    private void procesarSalida(ModeloProducto productoOficial) {
        for (int i = 0; i < tblDetalle.getRowCount(); i++) {
            if (!(Boolean) tblDetalle.getValueAt(i, 4)) {
                continue;
            }

            BigDecimal cantidad = Utilidades.convertirBigDecimal(obtenerValorTabla(i, 5));
            List<Object[]> origenes = origenesPorClave.get(claveFila(i));
            if (DetalleTipoProducto.esSerialOImei(tipoProducto) || origenes == null) {
                despacharFilaSalida(i, productoOficial, cantidad, obtenerValorTabla(i, 6));
                continue;
            }

            // La fila apila varios ingresos: se saca primero de los más antiguos
            BigDecimal pendiente = cantidad;
            for (Object[] origen : origenes) {
                if (pendiente.signum() <= 0) {
                    break;
                }

                BigDecimal tomado = pendiente.min((BigDecimal) origen[1]);
                if (tomado.signum() > 0) {
                    despacharFilaSalida(i, productoOficial, tomado, String.valueOf(origen[0]));
                    pendiente = pendiente.subtract(tomado);
                }
            }
        }
    }

    private void despacharFilaSalida(int i, ModeloProducto productoOficial, BigDecimal cantidad, String cod) {
        String imei = obtenerValorTabla(i, 0);
        String color = obtenerValorTabla(i, 1);
        String lote = obtenerValorTabla(i, 0);
        String temp = obtenerValorTabla(i, 2);
        String fechaV = obtenerValorTabla(i, 1);
        String id = productoOficial.getIdSistema();

        VistaFactura vistaDocumento = obtenerVistaDocumento();
        if (vistaDocumento != null) {
            if (DetalleTipoProducto.esSerialOImei(tipoProducto)) {
                vistaDocumento.cargarProducto(id, BigDecimal.ONE, 1, imei, "", cod, false, "", color, "", "", "");
            } else if (DetalleTipoProducto.esColorOTalla(tipoProducto)) {
                vistaDocumento.cargarProducto(id, cantidad, 1, "", "", cod, false, color, imei, "", "", "");
            } else if (esTipo(tipoProducto, DetalleTipoProducto.FECHA_LOTE)) {
                vistaDocumento.cargarProducto(id, cantidad, 1, "", lote, cod, false, "", lote, temp, fechaV, "");
            }
            return;
        }

        ReceptorProductoSalida receptor = obtenerReceptorSalida();
        if (receptor != null) {
            if (DetalleTipoProducto.esSerialOImei(tipoProducto)) {
                receptor.cargarProducto(id, BigDecimal.ONE, 1, imei, "", cod, "", color, "", "");
            } else if (DetalleTipoProducto.esColorOTalla(tipoProducto)) {
                receptor.cargarProducto(id, cantidad, 1, "", "", cod, color, imei, "", "");
            } else if (esTipo(tipoProducto, DetalleTipoProducto.FECHA_LOTE)) {
                receptor.cargarProducto(id, cantidad, 1, "", lote, cod, "", lote, temp, fechaV);
            }
        }
    }

    private VistaFactura obtenerVistaDocumento() {
        if (tipoDocumento.equals(TipoDocumento.FACTURACION.getValor())) {
            return instancias.getFactura();
        }
        if (tipoDocumento.equals(TipoDocumento.CREDITO.getValor())) {
            return instancias.getFacturaCreditos();
        }
        if (tipoDocumento.equals(TipoDocumento.PLAN_SEPARE.getValor())) {
            return instancias.getPlanSepare();
        }
        if (tipoDocumento.equals(TipoDocumento.MESA.getValor())) {
            return instancias.getMesa1();
        }
        if (tipoDocumento.equals(TipoDocumento.PEDIDO.getValor())) {
            return instancias.getPedido();
        }
        if (tipoDocumento.equals(TipoDocumento.COTIZACION.getValor())) {
            return instancias.getCotiza();
        }
        return null;
    }

    private ReceptorProductoSalida obtenerReceptorSalida() {
        if (tipoDocumento.equals(TipoDocumento.AJUSTE_SALIDA.getValor())) {
            return instancias.getVistaAjusteInventario();
        }
        if (tipoDocumento.equals("trasladoInterno")) {
            return instancias.getTrasladosInternos();
        }
        return null;
    }

    private void btnCargarImeiActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCargarImeiActionPerformed
        DefaultTableModel modelo = (DefaultTableModel) tblDetalle.getModel();

        String imei, color;
        imei = txtImei.getText();
        color = txtColor.getText();

        if (color.equals("")) {
            if (esTipo(tipoProducto, DetalleTipoProducto.IMEI) || esTipo(tipoProducto, DetalleTipoProducto.SERIAL_COLOR)) {
                ControladorAlertas.alert("¡ Ingrese el color !");
                return;
            }
        }

        if (imei.equals("")) {
            if (esTipo(tipoProducto, DetalleTipoProducto.IMEI)) {
                ControladorAlertas.alert("¡ Ingrese el imei !");
                return;
            } else {
                ControladorAlertas.alert("¡ Ingrese el serial !");
                return;
            }
        }

        if (esTipo(tipoProducto, DetalleTipoProducto.IMEI)) {
            if (imei.length() != 15) {
                ControladorAlertas.alert("Imei errado, verifique el número");
                return;
            }
        }

        for (int i = 0; i < tblDetalle.getRowCount(); i++) {
            if (imei.equals(obtenerValorTabla(i, 0))) {
                if (esTipo(tipoProducto, DetalleTipoProducto.IMEI)) {
                    ControladorAlertas.alert("Este imei ya esta cargado");
                    return;
                } else {
                    ControladorAlertas.alert("Este serial ya esta cargado");
                    return;
                }
            }
        }

        modelo.addRow(new Object[]{imei, color, "", 1, false, "", ""});
        txtImei.setText("");
        txtColor.setText("");
        txtImei.requestFocus();

        if (esTipo(tipoProducto, DetalleTipoProducto.IMEI)) {
            txtImei.setBackground(new Color(255, 255, 204));
        }
    }//GEN-LAST:event_btnCargarImeiActionPerformed

    private void popBorrarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_popBorrarActionPerformed
        if (tblDetalle.getSelectedRow() > -1) {

            int fila = tblDetalle.getSelectedRow();

            DefaultTableModel modelo = (DefaultTableModel) tblDetalle.getModel();
            modelo.removeRow(fila);

            tblDetalle.removeEditor();
        } else {
            ControladorAlertas.alert("Seleccione un registro");
        }
    }//GEN-LAST:event_popBorrarActionPerformed

    private void txtImeiKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtImeiKeyReleased
        if (esTipo(tipoProducto, DetalleTipoProducto.IMEI)) {
            if (txtImei.getText().length() != 15) {
                txtImei.setBackground(new Color(255, 255, 204));
            } else {
                txtImei.setBackground(new Color(153, 255, 153));
            }
        }

        if (evt.getKeyCode() == KeyEvent.VK_ENTER) {
            if (esTipo(tipoProducto, DetalleTipoProducto.SERIAL)) {
                btnCargarImeiActionPerformed(null);
            } else {
                txtColor.requestFocus();
            }
        }
    }//GEN-LAST:event_txtImeiKeyReleased

    private void txtFiltro1KeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtFiltro1KeyReleased
        modeloOrdenado.setRowFilter(RowFilter.regexFilter("(?i)" + txtFiltro1.getText(), 0));
    }//GEN-LAST:event_txtFiltro1KeyReleased

    private void txtColorKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtColorKeyReleased
        if (evt.getKeyCode() == KeyEvent.VK_ENTER) {
            if (!txtColor.getText().equals("")) {
                btnCargarImeiActionPerformed(null);
            } else {
                ventanaColores(txtColor.getText());
            }
        } else {
            txtColor.setText("");
        }
    }//GEN-LAST:event_txtColorKeyReleased

    private void txtFiltro2KeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtFiltro2KeyReleased
        modeloOrdenado.setRowFilter(RowFilter.regexFilter("(?i)" + txtFiltro2.getText(), 1));
    }//GEN-LAST:event_txtFiltro2KeyReleased

    private void txtFiltro3KeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtFiltro3KeyReleased
        modeloOrdenado.setRowFilter(RowFilter.regexFilter("(?i)" + txtFiltro3.getText(), 2));
    }//GEN-LAST:event_txtFiltro3KeyReleased

    private void txtColor1KeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtColor1KeyReleased
        if (evt.getKeyCode() == KeyEvent.VK_ENTER) {
            if (!txtColor1.getText().equals("")) {
                if (esTipo(tipoProducto, DetalleTipoProducto.COLOR)) {
                    txtCant.requestFocus();
                } else {
                    txtTalla.requestFocus();
                }
            } else {
                ventanaColores1(txtColor1.getText());
            }
        } else {
            txtColor1.setText("");
        }
    }//GEN-LAST:event_txtColor1KeyReleased

    private void btnCargarColorActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCargarColorActionPerformed
        BigDecimal cantidad = Utilidades.convertirBigDecimal(txtCant.getText());
        if (cantidad.compareTo(BigDecimal.ZERO) <= 0) {
            ControladorAlertas.alert("Ingrese la cantidad");
            return;
        }

        if (esTipo(tipoProducto, DetalleTipoProducto.TALLA)) {
            if (txtTalla.getText().equals("")) {
                ControladorAlertas.alert("¡Ingrese una talla!");
                return;
            } else {
                for (int i = 0; i < tblDetalle.getRowCount(); i++) {
                    if (txtTalla.getText().equals(obtenerValorTabla(i, 0))) {
                        BigDecimal cantidadActual = Utilidades.convertirBigDecimal(obtenerValorTabla(i, 3));
                        BigDecimal cantidadTotal = cantidadActual.add(cantidad);
                        tblDetalle.setValueAt(Utilidades.formatearCantidadVista(cantidadTotal), i, 3);
                        txtCant.setText("");
                        txtColor1.setText("");
                        txtTalla.setText("");
                        txtTalla.requestFocus();
                        return;
                    }
                }
            }
        }

        if (esTipo(tipoProducto, DetalleTipoProducto.COLOR)) {
            if (txtColor1.getText().equals("")) {
                ControladorAlertas.alert("¡Ingrese un color!");
                return;
            } else {
                for (int i = 0; i < tblDetalle.getRowCount(); i++) {
                    if (txtColor1.getText().equals(obtenerValorTabla(i, 0))) {
                        BigDecimal cantidadActual = Utilidades.convertirBigDecimal(obtenerValorTabla(i, 3));
                        BigDecimal cantidadTotal = cantidadActual.add(cantidad);
                        tblDetalle.setValueAt(Utilidades.formatearCantidadVista(cantidadTotal), i, 3);
                        txtCant.setText("");
                        txtColor1.setText("");
                        txtTalla.setText("");
                        txtColor1.requestFocus();
                        return;
                    }
                }
            }
        }

        if (esTipo(tipoProducto, DetalleTipoProducto.COLOR_TALLA)) {
            if (txtTalla.getText().equals("")) {
                ControladorAlertas.alert("¡Ingrese una talla!");
                return;
            }

            if (txtColor1.getText().equals("")) {
                ControladorAlertas.alert("¡Ingrese un color!");
                return;
            }

            for (int i = 0; i < tblDetalle.getRowCount(); i++) {
                if (txtColor1.getText().equals(obtenerValorTabla(i, 0)) && txtTalla.getText().equals(obtenerValorTabla(i, 1))) {
                    BigDecimal cantidadActual = Utilidades.convertirBigDecimal(obtenerValorTabla(i, 3));
                    BigDecimal cantidadTotal = cantidadActual.add(cantidad);
                    tblDetalle.setValueAt(Utilidades.formatearCantidadVista(cantidadTotal), i, 3);
                    txtCant.setText("");
                    txtColor1.setText("");
                    txtTalla.setText("");
                    txtColor1.requestFocus();
                    return;
                }
            }
        }

        DefaultTableModel modelo = (DefaultTableModel) tblDetalle.getModel();

        if (esTipo(tipoProducto, DetalleTipoProducto.TALLA)) {
            modelo.addRow(new Object[]{txtTalla.getText(), "", "", Utilidades.formatearCantidadVista(cantidad), false, "", ""});
        } else {
            modelo.addRow(new Object[]{txtColor1.getText(), txtTalla.getText(), "", Utilidades.formatearCantidadVista(cantidad), false, "", ""});
        }

        txtCant.setText("");
        txtColor1.setText("");
        txtTalla.setText("");
        txtColor1.requestFocus();
    }//GEN-LAST:event_btnCargarColorActionPerformed

    private void txtCantKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtCantKeyReleased
        if (evt.getKeyCode() == KeyEvent.VK_ENTER) {
            btnCargarColorActionPerformed(null);
        }
    }//GEN-LAST:event_txtCantKeyReleased

    private void txtColor1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtColor1ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtColor1ActionPerformed

    private void txtCantKeyTyped(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtCantKeyTyped
        metodos.soloNum(evt);
    }//GEN-LAST:event_txtCantKeyTyped

    private void txtTallaKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtTallaKeyReleased
        if (evt.getKeyCode() == KeyEvent.VK_ENTER) {
            if (!txtTalla.getText().equals("")) {
                txtCant.requestFocus();
            } else {
                ventanaTallas(txtTalla.getText());
            }
        } else {
            txtTalla.setText("");
        }
    }//GEN-LAST:event_txtTallaKeyReleased

    private void txtTallaKeyTyped(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtTallaKeyTyped
        // TODO add your handling code here:
    }//GEN-LAST:event_txtTallaKeyTyped

    private void btnCargarFechaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCargarFechaActionPerformed
        DefaultTableModel modelo = (DefaultTableModel) tblDetalle.getModel();
        BigDecimal cantidad = Utilidades.convertirBigDecimal(txtCant1.getText());
        if (cantidad.compareTo(BigDecimal.ZERO) <= 0) {
            ControladorAlertas.alert("¡Ingrese la cantidad!");
            return;
        }

        String lote = txtLote.getText();
        String temperatura = txtTemp.getText();
        String fechaVencimiento;

        try {
            fechaVencimiento = metodos.desdeDate(dtFVence.getCalendar());
        } catch (Exception e) {
            ControladorAlertas.alert("Falta fecha de vencimiento");
            return;
        }

        modelo.addRow(new Object[]{lote, fechaVencimiento, temperatura, Utilidades.formatearCantidadVista(cantidad)});

        txtCant1.setText("");
        txtLote.setText("");
        txtTemp.setText("");
        dtFVence.setCalendar(null);
    }//GEN-LAST:event_btnCargarFechaActionPerformed

    private void txtCant1KeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtCant1KeyReleased
        if (evt.getKeyCode() == KeyEvent.VK_ENTER) {
            txtLote.requestFocus();
        }
    }//GEN-LAST:event_txtCant1KeyReleased

    private void txtLoteKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtLoteKeyReleased
        if (evt.getKeyCode() == KeyEvent.VK_ENTER) {
            txtTemp.requestFocus();
        }
    }//GEN-LAST:event_txtLoteKeyReleased

    private void txtTempKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtTempKeyReleased
        if (evt.getKeyCode() == KeyEvent.VK_ENTER) {
            btnCargarFechaActionPerformed(null);
        }
    }//GEN-LAST:event_txtTempKeyReleased

    private void tblDetalleMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tblDetalleMouseClicked
        if (evt.getClickCount() >= 1 && tblDetalle.getSelectedColumn() != 4 && this.tipoMovimiento.equals("Salida")) {
            tblDetalle.setValueAt(true, tblDetalle.getSelectedRow(), 4);
            tblDetalle.editCellAt(tblDetalle.getSelectedRow(), 5);
            tblDetalle.setColumnSelectionInterval(5, 5);
            tblDetalle.transferFocus();
        }
    }//GEN-LAST:event_tblDetalleMouseClicked

    public void ventanaTallas(String nit) {
        VistaBuscadorCatalogo buscar = BuscadoresCatalogo.tallas(instancias.getMenu(), rootPaneCheckingEnabled);
        buscar.setLocationRelativeTo(null);
        instancias.setCampoActual(txtTalla);
        txtTalla.requestFocus();
        buscar.noEncontrado(nit);
        buscar.show();
    }

    public void ventanaColores(String nit) {
        VistaBuscadorCatalogo buscar = BuscadoresCatalogo.colores(instancias.getMenu(), rootPaneCheckingEnabled);
        buscar.setLocationRelativeTo(null);
        instancias.setCampoActual(txtColor);
        txtColor.requestFocus();
        buscar.noEncontrado(nit);
        buscar.show();
    }

    public void ventanaColores1(String nit) {
        VistaBuscadorCatalogo buscar = BuscadoresCatalogo.colores(instancias.getMenu(), rootPaneCheckingEnabled);
        buscar.setLocationRelativeTo(null);
        instancias.setCampoActual(txtColor1);
        txtColor1.requestFocus();
        buscar.noEncontrado(nit);
        buscar.show();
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
            java.util.logging.Logger.getLogger(VistaMovimientoDetalleProducto.class
                    .getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(VistaMovimientoDetalleProducto.class
                    .getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(VistaMovimientoDetalleProducto.class
                    .getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(VistaMovimientoDetalleProducto.class
                    .getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>
        //</editor-fold>

        /* Create and display the dialog */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                VistaMovimientoDetalleProducto dialog = new VistaMovimientoDetalleProducto(new javax.swing.JFrame(), true, null, null, "", "", BigDecimal.ZERO);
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
    private Vista.Estilos.Componentes.BotonAccion btnCargarColor;
    private Vista.Estilos.Componentes.BotonAccion btnCargarFecha;
    private Vista.Estilos.Componentes.BotonAccion btnCargarImei;
    private Vista.Estilos.Componentes.BotonAccion btnCargarRegistros;
    private com.toedter.calendar.JDateChooser dtFVence;
    private javax.swing.ButtonGroup filtro;
    private Vista.Estilos.Componentes.Etiqueta jLabel1;
    private Vista.Estilos.Componentes.Etiqueta jLabel2;
    private Vista.Estilos.Componentes.Etiqueta jLabel3;
    private Vista.Estilos.Componentes.Etiqueta jLabel4;
    private Vista.Estilos.Componentes.Etiqueta jLabel6;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPopupMenu jPopupMenu1;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JSeparator jSeparator1;
    private Vista.Estilos.Componentes.Etiqueta lbColor;
    private Vista.Estilos.Componentes.Etiqueta lbColor1;
    private Vista.Estilos.Componentes.Etiqueta lbFiltro1;
    private Vista.Estilos.Componentes.Etiqueta lbFiltro2;
    private Vista.Estilos.Componentes.Etiqueta lbFiltro3;
    private Vista.Estilos.Componentes.Etiqueta lbImei;
    private Vista.Estilos.Componentes.Etiqueta lbTalla;
    private Vista.Estilos.Componentes.Etiqueta lbTitulo;
    private Vista.Estilos.Componentes.PanelTarjeta pnlBuscadorColorTalla;
    private javax.swing.JPanel pnlColor;
    private javax.swing.JPanel pnlFechaLote;
    private javax.swing.JPanel pnlImei;
    private javax.swing.JMenuItem popBorrar;
    private Vista.Estilos.Componentes.TablaEstilo tblDetalle;
    private Vista.Estilos.Componentes.CampoTexto txtCant;
    private Vista.Estilos.Componentes.CampoTexto txtCant1;
    private Vista.Estilos.Componentes.CampoTexto txtColor;
    private Vista.Estilos.Componentes.CampoTexto txtColor1;
    private Vista.Estilos.Componentes.CampoTexto txtFiltro1;
    private Vista.Estilos.Componentes.CampoTexto txtFiltro2;
    private Vista.Estilos.Componentes.CampoTexto txtFiltro3;
    private Vista.Estilos.Componentes.CampoTexto txtImei;
    private Vista.Estilos.Componentes.CampoTexto txtLote;
    private Vista.Estilos.Componentes.CampoTexto txtTalla;
    private Vista.Estilos.Componentes.CampoTexto txtTemp;
    // End of variables declaration//GEN-END:variables

}
