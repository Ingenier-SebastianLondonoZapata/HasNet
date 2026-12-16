package Vista.Productos;

import Controlador.Alertas.ControladorAlertas;
import Dao.Productos.DaoProducto;
import Modelo.Inventario.MovimientoInventario;
import Modelo.Inventario.PonderadoPendiente;
import Modelo.Inventario.UltimoPonderado;
import Modelo.Productos.ModeloProducto;
import Procesos.Inventario.Servicio.ServicioActualizacionPonderado;
import Utilidades.Contactos.Bodegas;
import Utilidades.DatosMaestra;
import Vista.Estilos.EstiloFormulario;
import clases.Instancias;
import clases.big;
import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.SQLException;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.regex.Pattern;
import javax.swing.AbstractAction;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JTable;
import javax.swing.KeyStroke;
import javax.swing.RowFilter;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.event.TableModelEvent;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableColumn;
import javax.swing.table.TableRowSorter;

public class VistaAnalisisCostoUtilidad extends javax.swing.JDialog {

    private static final int COL_CODIGO = 0;
    private static final int COL_PRODUCTO = 1;
    private static final int COL_CANTIDAD = 2;
    private static final int COL_COSTO_COMPRA = 3;
    private static final int COL_PONDERADO_ACTUAL = 4;
    private static final int COL_PONDERADO_NUEVO = 5;
    private static final int COL_VARIACION = 6;
    private static final int COL_PRECIO = 7;
    private static final int COL_UTILIDAD = 8;
    private static final int COL_MARGEN = 9;
    private static final int COL_EXISTENCIAS = 10;
    private static final int COL_ID = 11;

    private static final BigDecimal CIEN = new BigDecimal("100");
    private static final BigDecimal MARGEN_BAJO = new BigDecimal("15");
    private static final int TAMANO_VALOR = 22;
    private static final int TAMANO_VALOR_MINIMO = 12;

    private static final Color VERDE = new Color(30, 132, 73);
    private static final Color VERDE_FONDO = new Color(232, 246, 237);
    private static final Color ROJO = new Color(192, 57, 43);
    private static final Color ROJO_FONDO = new Color(253, 236, 234);
    private static final Color AMBAR = new Color(176, 112, 0);
    private static final Color AMBAR_FONDO = new Color(254, 245, 224);
    private static final Color GRIS = new Color(120, 130, 140);
    private static final Color TEXTO = new Color(44, 62, 80);
    private static final Color AZUL = new Color(31, 97, 141);

    private final DaoProducto daoProducto = new DaoProducto();
    private final ServicioActualizacionPonderado servicioPonderado = new ServicioActualizacionPonderado();
    private final List<Linea> lineas = new ArrayList<>();
    private final DefaultTableModel modelo;
    private final TableRowSorter<DefaultTableModel> ordenador;
    private final boolean precioConImpuestos;
    private boolean llenando;

    public VistaAnalisisCostoUtilidad(java.awt.Frame parent, boolean modal, List<MovimientoInventario> movimientos) {
        super(parent, modal);
        initComponents();

        modelo = (DefaultTableModel) tblProductos.getModel();
        ordenador = new TableRowSorter<>(modelo);
        tblProductos.setRowSorter(ordenador);
        precioConImpuestos = !"SinIva".equals(Instancias.getInstancias().getRegimen()) && DatosMaestra.isPreciosConImpuestos();

        configurarTabla();
        cargarLineas(movimientos == null ? Collections.<MovimientoInventario>emptyList() : movimientos);
        llenarTabla();
        actualizarResumen();
        pnlIndicadores.addComponentListener(new java.awt.event.ComponentAdapter() {
            @Override
            public void componentResized(java.awt.event.ComponentEvent evento) {
                SwingUtilities.invokeLater(VistaAnalisisCostoUtilidad.this::ajustarValoresAlAncho);
            }
        });

        modelo.addTableModelListener(evento -> {
            if (!llenando && evento.getType() == TableModelEvent.UPDATE && evento.getColumn() == COL_PRECIO
                    && evento.getFirstRow() >= 0) {
                int fila = evento.getFirstRow();
                SwingUtilities.invokeLater(() -> cambiarPrecio(fila));
            }
        });

        getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), "cerrar");
        getRootPane().getActionMap().put("cerrar", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (tblProductos.isEditing()) {
                    tblProductos.getCellEditor().cancelCellEditing();
                    return;
                }
                cerrar();
            }
        });

        pack();
        java.awt.Rectangle pantalla = java.awt.GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
        int ancho = pantalla.width * 90 / 100;
        int alto = pantalla.height * 90 / 100;
        setBounds(pantalla.x + (pantalla.width - ancho) / 2, pantalla.y + (pantalla.height - alto) / 2, ancho, alto);
    }

    private void configurarTabla() {
        int[][] anchos = {
            {0, 0, 0}, {270, 150, 0}, {60, 50, 90}, {115, 100, 140}, {135, 130, 160}, {135, 130, 160},
            {84, 84, 84}, {115, 105, 150}, {135, 125, 170}, {76, 76, 76}, {175, 150, 240}, {0, 0, 0}
        };
        for (int i = 0; i < anchos.length; i++) {
            TableColumn columna = tblProductos.getColumnModel().getColumn(i);
            columna.setMinWidth(anchos[i][1]);
            columna.setPreferredWidth(anchos[i][0]);
            if (anchos[i][2] > 0 || i == COL_ID || i == COL_CODIGO) {
                columna.setMaxWidth(anchos[i][2]);
            }
            columna.setCellRenderer(new RenderizadorAnalisis());
        }
        tblProductos.setAutoResizeMode(JTable.AUTO_RESIZE_SUBSEQUENT_COLUMNS);
        tblProductos.setSurrendersFocusOnKeystroke(true);
        tblProductos.putClientProperty("terminateEditOnFocusLost", Boolean.TRUE);
    }

    private void cargarLineas(List<MovimientoInventario> movimientos) {
        Map<String, Linea> agrupadas = new LinkedHashMap<>();
        for (MovimientoInventario movimiento : movimientos) {
            ModeloProducto producto = movimiento.getProducto();
            if (producto == null) {
                continue;
            }
            Linea linea = agrupadas.get(producto.getIdSistema());
            if (linea == null) {
                linea = new Linea(producto);
                agrupadas.put(producto.getIdSistema(), linea);
            }
            linea.cantidad = linea.cantidad.add(movimiento.getCantidad());
            linea.valorCompra = linea.valorCompra.add(movimiento.getCantidad().multiply(movimiento.getValorProducto()));
        }

        for (Linea linea : agrupadas.values()) {
            calcularPonderado(linea);
            lineas.add(linea);
        }
    }

    private void calcularPonderado(Linea linea) {
        if (linea.cantidad.signum() > 0) {
            linea.costoCompra = linea.valorCompra.divide(linea.cantidad, 4, RoundingMode.HALF_UP);
        }
        try {
            UltimoPonderado ultimo = servicioPonderado.obtenerUltimoPonderado(linea.producto.getIdSistema());
            linea.ultimoCosto = ultimo.getUltimoCosto();
            if (linea.cantidad.signum() > 0) {
                PonderadoPendiente calculo = servicioPonderado.calcular(linea.producto, linea.cantidad, linea.costoCompra,
                        new ArrayList<>());
                linea.ponderadoActual = calculo.getPonderadoAnterior();
                linea.ponderadoNuevo = calculo.getPonderadoNuevo();
                linea.existenciasActuales = calculo.getInventarioAnterior();
                linea.existenciasNuevas = calculo.getInventarioNuevo();
            } else {
                linea.ponderadoActual = ultimo.getNuevoPonderado();
                linea.ponderadoNuevo = ultimo.getNuevoPonderado();
            }
        } catch (SQLException ex) {
            Logger.getLogger(VistaAnalisisCostoUtilidad.class.getName()).log(Level.SEVERE, null, ex);
            linea.ponderadoNuevo = linea.costoCompra;
        }
    }

    private void llenarTabla() {
        llenando = true;
        try {
            modelo.setRowCount(0);
            for (Linea linea : lineas) {
                modelo.addRow(new Object[]{
                    linea.producto.getCodigo(),
                    linea.producto.getDescripcion(),
                    big.setNumero(linea.cantidad),
                    big.setMoneda(linea.costoCompra),
                    linea.ponderadoActual.signum() == 0 ? "Sin costo" : big.setMoneda(linea.ponderadoActual),
                    big.setMoneda(linea.ponderadoNuevo),
                    textoVariacion(linea),
                    big.setMoneda(linea.precioVenta),
                    linea.precioNeto(precioConImpuestos).signum() == 0 ? "Sin precio" : big.setMoneda(linea.utilidad(precioConImpuestos)),
                    textoMargen(linea),
                    big.setNumero(linea.existenciasActuales) + "  →  " + big.setNumero(linea.existenciasNuevas),
                    linea.producto.getIdSistema()
                });
            }
        } finally {
            llenando = false;
        }
    }

    private void actualizarFila(int fila) {
        Linea linea = lineas.get(fila);
        llenando = true;
        try {
            modelo.setValueAt(big.setMoneda(linea.precioVenta), fila, COL_PRECIO);
            modelo.setValueAt(linea.precioNeto(precioConImpuestos).signum() == 0 ? "Sin precio"
                    : big.setMoneda(linea.utilidad(precioConImpuestos)), fila, COL_UTILIDAD);
            modelo.setValueAt(textoMargen(linea), fila, COL_MARGEN);
        } finally {
            llenando = false;
        }
    }

    private void actualizarResumen() {
        BigDecimal totalCompra = BigDecimal.ZERO;
        BigDecimal unidades = BigDecimal.ZERO;
        BigDecimal utilidadTotal = BigDecimal.ZERO;
        BigDecimal ventaTotal = BigDecimal.ZERO;
        int suben = 0;
        int bajan = 0;
        int conPerdida = 0;
        int margenBajo = 0;
        int sinPrecio = 0;

        for (Linea linea : lineas) {
            totalCompra = totalCompra.add(linea.valorCompra);
            unidades = unidades.add(linea.cantidad);

            int cambio = linea.ponderadoNuevo.setScale(2, RoundingMode.HALF_UP)
                    .compareTo(linea.ponderadoActual.setScale(2, RoundingMode.HALF_UP));
            if (linea.ponderadoActual.signum() > 0 && cambio > 0) {
                suben++;
            } else if (linea.ponderadoActual.signum() > 0 && cambio < 0) {
                bajan++;
            }

            BigDecimal neto = linea.precioNeto(precioConImpuestos);
            if (neto.signum() > 0) {
                utilidadTotal = utilidadTotal.add(linea.utilidad(precioConImpuestos).multiply(linea.cantidad));
                ventaTotal = ventaTotal.add(neto.multiply(linea.cantidad));
            }
            BigDecimal margen = linea.margen(precioConImpuestos);
            if (margen == null) {
                sinPrecio++;
            } else if (margen.signum() < 0) {
                conPerdida++;
            } else if (margen.compareTo(MARGEN_BAJO) < 0) {
                margenBajo++;
            }
        }

        lbCompraValor.setText(valorTarjeta(big.setMoneda(totalCompra)));
        lbCompraDetalle.setText(enLineas(lineas.size() + (lineas.size() == 1 ? " producto" : " productos"),
                big.setNumero(unidades) + " und."));

        lbUtilidadValor.setText(valorTarjeta(big.setMoneda(utilidadTotal)));
        lbUtilidadValor.setForeground(utilidadTotal.signum() < 0 ? ROJO : VERDE);

        if (ventaTotal.signum() > 0) {
            BigDecimal margenPromedio = utilidadTotal.multiply(CIEN).divide(ventaTotal, 1, RoundingMode.HALF_UP);
            lbMargenValor.setText(valorTarjeta(porcentaje(margenPromedio)));
            lbMargenValor.setForeground(colorMargen(margenPromedio));
        } else {
            lbMargenValor.setText(valorTarjeta("Sin precio"));
            lbMargenValor.setForeground(GRIS);
        }
        lbMargenDetalle.setText(enLineas(precioConImpuestos ? "Sobre el precio sin impuestos" : "Sobre el precio de venta"));
        lbUtilidadDetalle.setText(enLineas("Al vender las unidades compradas"));

        if (suben == 0 && bajan == 0) {
            lbPonderadoValor.setText(valorTarjeta("Sin cambios"));
            lbPonderadoValor.setForeground(TEXTO);
        } else if (suben >= bajan) {
            lbPonderadoValor.setText(valorTarjeta("▲ " + suben + (suben == 1 ? " sube" : " suben")));
            lbPonderadoValor.setForeground(ROJO);
        } else {
            lbPonderadoValor.setText(valorTarjeta("▼ " + bajan + (bajan == 1 ? " baja" : " bajan")));
            lbPonderadoValor.setForeground(VERDE);
        }
        int iguales = lineas.size() - suben - bajan;
        lbPonderadoDetalle.setText(enLineas(suben + (suben == 1 ? " sube" : " suben"),
                bajan + (bajan == 1 ? " baja" : " bajan"),
                iguales + (iguales == 1 ? " igual o nuevo" : " iguales o nuevos")));

        int alertas = conPerdida + sinPrecio + margenBajo;
        if (alertas == 0) {
            lbAlertasValor.setText(valorTarjeta("Sin alertas"));
            lbAlertasValor.setForeground(VERDE);
        } else {
            lbAlertasValor.setText(valorTarjeta(alertas + (alertas == 1 ? " producto" : " productos")));
            lbAlertasValor.setForeground(conPerdida > 0 || sinPrecio > 0 ? ROJO : AMBAR);
        }
        lbAlertasDetalle.setText(enLineas(conPerdida + " con pérdida", sinPrecio + " sin precio",
                margenBajo + " con margen bajo " + MARGEN_BAJO + "%"));
        SwingUtilities.invokeLater(this::ajustarValoresAlAncho);
    }

    private void ajustarValoresAlAncho() {
        Vista.Estilos.Componentes.Etiqueta[] valores = {lbCompraValor, lbUtilidadValor, lbMargenValor, lbPonderadoValor, lbAlertasValor};
        for (Vista.Estilos.Componentes.Etiqueta valor : valores) {
            java.awt.Insets bordes = valor.getInsets();
            int disponible = valor.getWidth() - bordes.left - bordes.right;
            if (disponible <= 0) {
                continue;
            }
            String plano = valor.getText().replaceAll("<[^>]*>", "").replace("&nbsp;", " ").replace("&lt;", "<").replace("&amp;", "&");
            int tamano = TAMANO_VALOR;
            while (tamano > TAMANO_VALOR_MINIMO && palabraMasAncha(plano, new Font("Arial", Font.BOLD, tamano)) > disponible) {
                tamano--;
            }
            if (valor.getFont().getSize() != tamano) {
                valor.setFont(new Font("Arial", Font.BOLD, tamano));
            }
        }
    }

    private int palabraMasAncha(String texto, Font fuente) {
        java.awt.FontMetrics medidas = getFontMetrics(fuente);
        int maximo = 0;
        for (String palabra : texto.split(" ")) {
            maximo = Math.max(maximo, medidas.stringWidth(palabra));
        }
        return maximo;
    }

    private static String valorTarjeta(String valor) {
        String texto = valor.replace("&", "&amp;").replace("<", "&lt;")
                .replaceAll("^([$▲▼]) ", "$1&nbsp;").replaceAll("^([▲▼]&nbsp;\\d+) ", "$1&nbsp;");
        return "<html>" + texto + "</html>";
    }

    private static String enLineas(String... partes) {
        StringBuilder texto = new StringBuilder("<html>");
        for (int i = 0; i < partes.length; i++) {
            if (i > 0) {
                texto.append(" &nbsp;·&nbsp; ");
            }
            String parte = partes[i].replace("&", "&amp;").replace("<", "&lt;");
            texto.append(partes.length > 1 ? parte.replace(" ", "&nbsp;") : parte);
        }
        return texto.append("</html>").toString();
    }

    private void cambiarPrecio(int fila) {
        if (fila < 0 || fila >= lineas.size()) {
            return;
        }
        Linea linea = lineas.get(fila);
        Object valor = modelo.getValueAt(fila, COL_PRECIO);
        BigDecimal nuevoPrecio = leerValor(valor == null ? "" : valor.toString());

        if (nuevoPrecio == null || nuevoPrecio.signum() < 0) {
            ControladorAlertas.alertFail("El precio ingresado no es válido");
            actualizarFila(fila);
            return;
        }
        if (nuevoPrecio.compareTo(linea.precioVenta) == 0) {
            actualizarFila(fila);
            return;
        }

        String pregunta = "¿Desea cambiar el precio de venta de " + linea.producto.getDescripcion() + " de "
                + big.setMoneda(linea.precioVenta) + " a " + big.setMoneda(nuevoPrecio) + "?";
        if (!ControladorAlertas.option(pregunta)) {
            actualizarFila(fila);
            return;
        }

        ModeloProducto nodo = daoProducto.obtenerDatosProducto(linea.producto.getIdSistema(), Bodegas.predeterminada());
        if (nodo == null) {
            ControladorAlertas.alertFail("No se encontró el producto");
            actualizarFila(fila);
            return;
        }
        nodo.setL1(nuevoPrecio.toPlainString());
        if (!daoProducto.modificarProducto(nodo)) {
            ControladorAlertas.alertFail("Hubo un problema al modificar el producto");
            actualizarFila(fila);
            return;
        }

        linea.precioVenta = nuevoPrecio;
        actualizarFila(fila);
        actualizarResumen();
        ControladorAlertas.alertSuccess("Precio de venta actualizado");
    }

    private static BigDecimal leerValor(String texto) {
        String limpio = texto.replace(Instancias.getInstancias().getSimbolo(), "").replace("$", "").replace(" ", "").trim();
        if (limpio.isEmpty()) {
            return null;
        }
        limpio = limpio.replace(".", "").replace(",", ".");
        try {
            return new BigDecimal(limpio);
        } catch (NumberFormatException ex) {
            return null;
        }
    }

    private static BigDecimal leerPorcentaje(String texto) {
        if (texto == null || texto.trim().isEmpty()) {
            return BigDecimal.ZERO;
        }
        try {
            return new BigDecimal(texto.trim().replace(",", "."));
        } catch (NumberFormatException ex) {
            return BigDecimal.ZERO;
        }
    }

    private static String porcentaje(BigDecimal valor) {
        DecimalFormat formato = new DecimalFormat("#,##0.#", DecimalFormatSymbols.getInstance(new Locale("es", "CO")));
        return formato.format(valor) + "%";
    }

    private static String textoVariacion(Linea linea) {
        if (linea.ponderadoActual.signum() == 0) {
            return "Nuevo";
        }
        BigDecimal variacion = linea.variacion();
        if (variacion.signum() == 0) {
            return "= 0%";
        }
        return (variacion.signum() > 0 ? "▲ " : "▼ ") + porcentaje(variacion.abs());
    }

    private String textoMargen(Linea linea) {
        BigDecimal margen = linea.margen(precioConImpuestos);
        return margen == null ? "—" : porcentaje(margen);
    }

    private static Color colorMargen(BigDecimal margen) {
        if (margen == null || margen.signum() < 0) {
            return ROJO;
        }
        return margen.compareTo(MARGEN_BAJO) < 0 ? AMBAR : VERDE;
    }

    private static Color fondoMargen(BigDecimal margen) {
        if (margen == null || margen.signum() < 0) {
            return ROJO_FONDO;
        }
        return margen.compareTo(MARGEN_BAJO) < 0 ? AMBAR_FONDO : VERDE_FONDO;
    }

    private void cerrar() {
        dispose();
    }

    private final class RenderizadorAnalisis extends EstiloFormulario.RenderizadorCeldas {

        @Override
        public Component getTableCellRendererComponent(JTable tabla, Object valor, boolean seleccionado,
                boolean foco, int fila, int columna) {
            JLabel celda = (JLabel) super.getTableCellRendererComponent(tabla, valor, seleccionado, foco, fila, columna);
            int columnaModelo = tabla.convertColumnIndexToModel(columna);
            int filaModelo = tabla.convertRowIndexToModel(fila);
            Linea linea = filaModelo >= 0 && filaModelo < lineas.size() ? lineas.get(filaModelo) : null;

            celda.setHorizontalAlignment(columnaModelo == COL_CODIGO || columnaModelo == COL_PRODUCTO
                    ? SwingConstants.LEFT : SwingConstants.RIGHT);
            celda.setFont(tabla.getFont());
            celda.setToolTipText(null);
            if (linea == null) {
                return celda;
            }

            switch (columnaModelo) {
                case COL_COSTO_COMPRA:
                    if (linea.ultimoCosto.signum() > 0) {
                        celda.setToolTipText("Último costo de compra registrado: " + big.setMoneda(linea.ultimoCosto));
                    }
                    break;
                case COL_PONDERADO_ACTUAL:
                    if (!seleccionado && linea.ponderadoActual.signum() == 0) {
                        celda.setForeground(GRIS);
                    }
                    break;
                case COL_PONDERADO_NUEVO:
                    celda.setFont(tabla.getFont().deriveFont(Font.BOLD));
                    celda.setToolTipText("<html>(" + big.setNumero(linea.existenciasActuales) + " &times; "
                            + big.setMoneda(linea.ponderadoActual) + " + " + big.setNumero(linea.cantidad) + " &times; "
                            + big.setMoneda(linea.costoCompra) + ") &divide; " + big.setNumero(linea.existenciasNuevas) + "</html>");
                    break;
                case COL_VARIACION:
                    celda.setHorizontalAlignment(SwingConstants.CENTER);
                    if (!seleccionado) {
                        BigDecimal variacion = linea.ponderadoActual.signum() == 0 ? null : linea.variacion();
                        celda.setForeground(variacion == null || variacion.signum() == 0 ? GRIS
                                : variacion.signum() > 0 ? ROJO : VERDE);
                    }
                    celda.setToolTipText(linea.ponderadoActual.signum() == 0
                            ? "El producto no tenía costo ponderado" : "Cambio del costo ponderado");
                    break;
                case COL_PRECIO:
                    if (!seleccionado) {
                        celda.setForeground(AZUL);
                    }
                    celda.setToolTipText(precioConImpuestos
                            ? "Precio con impuestos. Sin impuestos: " + big.setMoneda(linea.precioNeto(true)) + ". Doble clic para cambiarlo"
                            : "Doble clic para cambiar el precio de venta");
                    break;
                case COL_UTILIDAD:
                    celda.setFont(tabla.getFont().deriveFont(Font.BOLD));
                    if (!seleccionado) {
                        celda.setForeground(linea.precioNeto(precioConImpuestos).signum() == 0 ? GRIS
                                : linea.utilidad(precioConImpuestos).signum() < 0 ? ROJO : VERDE);
                    }
                    celda.setToolTipText("Utilidad por unidad: precio" + (precioConImpuestos ? " sin impuestos " : " ")
                            + big.setMoneda(linea.precioNeto(precioConImpuestos)) + " − costo ponderado "
                            + big.setMoneda(linea.ponderadoNuevo));
                    break;
                case COL_MARGEN:
                    celda.setHorizontalAlignment(SwingConstants.CENTER);
                    celda.setFont(tabla.getFont().deriveFont(Font.BOLD));
                    if (!seleccionado) {
                        BigDecimal margen = linea.margen(precioConImpuestos);
                        celda.setForeground(colorMargen(margen));
                        celda.setBackground(fondoMargen(margen));
                    }
                    break;
                case COL_EXISTENCIAS:
                    celda.setHorizontalAlignment(SwingConstants.CENTER);
                    celda.setToolTipText("Existencias actuales → existencias después de la compra");
                    break;
                default:
                    break;
            }
            return celda;
        }
    }

    private static final class Linea {

        private final ModeloProducto producto;
        private BigDecimal cantidad = BigDecimal.ZERO;
        private BigDecimal valorCompra = BigDecimal.ZERO;
        private BigDecimal costoCompra = BigDecimal.ZERO;
        private BigDecimal ultimoCosto = BigDecimal.ZERO;
        private BigDecimal ponderadoActual = BigDecimal.ZERO;
        private BigDecimal ponderadoNuevo = BigDecimal.ZERO;
        private BigDecimal existenciasActuales = BigDecimal.ZERO;
        private BigDecimal existenciasNuevas = BigDecimal.ZERO;
        private BigDecimal precioVenta;
        private final BigDecimal factorImpuestos;

        private Linea(ModeloProducto producto) {
            this.producto = producto;
            this.precioVenta = leerPorcentaje(producto.getL1());
            this.factorImpuestos = BigDecimal.ONE.add(leerPorcentaje(producto.getIva()).add(leerPorcentaje(producto.getImpoconsumoVenta()))
                    .divide(CIEN, 6, RoundingMode.HALF_UP));
        }

        private BigDecimal precioNeto(boolean conImpuestos) {
            if (!conImpuestos) {
                return precioVenta;
            }
            return precioVenta.divide(factorImpuestos, 4, RoundingMode.HALF_UP);
        }

        private BigDecimal utilidad(boolean conImpuestos) {
            return precioNeto(conImpuestos).subtract(ponderadoNuevo);
        }

        private BigDecimal margen(boolean conImpuestos) {
            BigDecimal neto = precioNeto(conImpuestos);
            if (neto.signum() <= 0) {
                return null;
            }
            return utilidad(conImpuestos).multiply(CIEN).divide(neto, 1, RoundingMode.HALF_UP);
        }

        private BigDecimal variacion() {
            return ponderadoNuevo.subtract(ponderadoActual).multiply(CIEN).divide(ponderadoActual, 1, RoundingMode.HALF_UP);
        }
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        pnlFondo = new javax.swing.JPanel();
        pnlEncabezado = new javax.swing.JPanel();
        pnlTitulos = new javax.swing.JPanel();
        lbSeccion = new Vista.Estilos.Componentes.Etiqueta();
        lbTitulo = new Vista.Estilos.Componentes.Etiqueta();
        btnCerrarEncabezado = new Vista.Estilos.Componentes.BotonAccion();
        pnlCuerpo = new javax.swing.JPanel();
        pnlIndicadores = new javax.swing.JPanel();
        pnlCompra = new javax.swing.JPanel();
        lbCompraTitulo = new Vista.Estilos.Componentes.Etiqueta();
        lbCompraValor = new Vista.Estilos.Componentes.Etiqueta();
        lbCompraDetalle = new Vista.Estilos.Componentes.Etiqueta();
        pnlUtilidad = new javax.swing.JPanel();
        lbUtilidadTitulo = new Vista.Estilos.Componentes.Etiqueta();
        lbUtilidadValor = new Vista.Estilos.Componentes.Etiqueta();
        lbUtilidadDetalle = new Vista.Estilos.Componentes.Etiqueta();
        pnlMargen = new javax.swing.JPanel();
        lbMargenTitulo = new Vista.Estilos.Componentes.Etiqueta();
        lbMargenValor = new Vista.Estilos.Componentes.Etiqueta();
        lbMargenDetalle = new Vista.Estilos.Componentes.Etiqueta();
        pnlPonderado = new javax.swing.JPanel();
        lbPonderadoTitulo = new Vista.Estilos.Componentes.Etiqueta();
        lbPonderadoValor = new Vista.Estilos.Componentes.Etiqueta();
        lbPonderadoDetalle = new Vista.Estilos.Componentes.Etiqueta();
        pnlAlertas = new javax.swing.JPanel();
        lbAlertasTitulo = new Vista.Estilos.Componentes.Etiqueta();
        lbAlertasValor = new Vista.Estilos.Componentes.Etiqueta();
        lbAlertasDetalle = new Vista.Estilos.Componentes.Etiqueta();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblProductos = new Vista.Estilos.Componentes.TablaEstilo();
        lbNota = new Vista.Estilos.Componentes.Etiqueta();
        pnlPie = new javax.swing.JPanel();
        pnlBuscador = new javax.swing.JPanel();
        lbBuscar = new Vista.Estilos.Componentes.Etiqueta();
        txtBuscar = new Vista.Estilos.Componentes.CampoTexto();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Análisis de costos y utilidad");
        setUndecorated(true);

        pnlFondo.setBackground(new java.awt.Color(255, 255, 255));
        pnlFondo.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(44, 62, 80), 2));
        pnlFondo.setLayout(new java.awt.BorderLayout());

        pnlEncabezado.setBackground(new java.awt.Color(247, 249, 250));
        pnlEncabezado.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createMatteBorder(0, 0, 1, 0, new java.awt.Color(220, 224, 230)), javax.swing.BorderFactory.createEmptyBorder(12, 22, 12, 18)));
        pnlEncabezado.setLayout(new java.awt.BorderLayout(20, 0));

        pnlTitulos.setOpaque(false);
        pnlTitulos.setLayout(new java.awt.BorderLayout(0, 3));

        lbSeccion.setFont(new java.awt.Font("Arial", 1, 12)); // NOI18N
        lbSeccion.setForeground(new java.awt.Color(31, 97, 141));
        lbSeccion.setText("COMPRA EN CURSO  ·  CÁLCULO POR COSTO PONDERADO");
        pnlTitulos.add(lbSeccion, java.awt.BorderLayout.NORTH);

        lbTitulo.setFont(new java.awt.Font("Arial", 1, 20)); // NOI18N
        lbTitulo.setText("ANÁLISIS DE COSTOS Y UTILIDAD");
        pnlTitulos.add(lbTitulo, java.awt.BorderLayout.CENTER);

        pnlEncabezado.add(pnlTitulos, java.awt.BorderLayout.CENTER);

        btnCerrarEncabezado.setText("X  CERRAR");
        btnCerrarEncabezado.setToolTipText("Cerrar (Esc)");
        btnCerrarEncabezado.setVariante("PELIGRO");
        btnCerrarEncabezado.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCerrarEncabezadoActionPerformed(evt);
            }
        });
        pnlEncabezado.add(btnCerrarEncabezado, java.awt.BorderLayout.EAST);

        pnlFondo.add(pnlEncabezado, java.awt.BorderLayout.NORTH);

        pnlCuerpo.setBackground(new java.awt.Color(255, 255, 255));
        pnlCuerpo.setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 18, 10, 18));
        pnlCuerpo.setLayout(new java.awt.BorderLayout(0, 12));

        pnlIndicadores.setOpaque(false);
        pnlIndicadores.setLayout(new java.awt.GridLayout(1, 5, 10, 0));

        pnlCompra.setBackground(new java.awt.Color(247, 249, 250));
        pnlCompra.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(221, 226, 232)), javax.swing.BorderFactory.createEmptyBorder(10, 14, 10, 14)));
        pnlCompra.setLayout(new java.awt.BorderLayout(0, 4));

        lbCompraTitulo.setFont(new java.awt.Font("Arial", 1, 11)); // NOI18N

        lbCompraTitulo.setAjusteAlAncho(true);
        lbCompraTitulo.setForeground(new java.awt.Color(120, 130, 140));
        lbCompraTitulo.setText("<html>VALOR DE LA COMPRA</html>");
        pnlCompra.add(lbCompraTitulo, java.awt.BorderLayout.NORTH);

        lbCompraValor.setFont(new java.awt.Font("Arial", 1, 22)); // NOI18N

        lbCompraValor.setAjusteAlAncho(true);
        lbCompraValor.setText("$ 0");
        pnlCompra.add(lbCompraValor, java.awt.BorderLayout.CENTER);

        lbCompraDetalle.setFont(new java.awt.Font("Arial", 0, 11)); // NOI18N
        lbCompraDetalle.setForeground(new java.awt.Color(120, 130, 140));
        lbCompraDetalle.setAjusteAlAncho(true);
        lbCompraDetalle.setText("0 productos");
        pnlCompra.add(lbCompraDetalle, java.awt.BorderLayout.SOUTH);

        pnlIndicadores.add(pnlCompra);

        pnlUtilidad.setBackground(new java.awt.Color(247, 249, 250));
        pnlUtilidad.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(221, 226, 232)), javax.swing.BorderFactory.createEmptyBorder(10, 14, 10, 14)));
        pnlUtilidad.setLayout(new java.awt.BorderLayout(0, 4));

        lbUtilidadTitulo.setFont(new java.awt.Font("Arial", 1, 11)); // NOI18N

        lbUtilidadTitulo.setAjusteAlAncho(true);
        lbUtilidadTitulo.setForeground(new java.awt.Color(120, 130, 140));
        lbUtilidadTitulo.setText("<html>UTILIDAD ESTIMADA</html>");
        pnlUtilidad.add(lbUtilidadTitulo, java.awt.BorderLayout.NORTH);

        lbUtilidadValor.setFont(new java.awt.Font("Arial", 1, 22)); // NOI18N

        lbUtilidadValor.setAjusteAlAncho(true);
        lbUtilidadValor.setText("$ 0");
        pnlUtilidad.add(lbUtilidadValor, java.awt.BorderLayout.CENTER);

        lbUtilidadDetalle.setFont(new java.awt.Font("Arial", 0, 11)); // NOI18N
        lbUtilidadDetalle.setForeground(new java.awt.Color(120, 130, 140));
        lbUtilidadDetalle.setAjusteAlAncho(true);
        lbUtilidadDetalle.setText("Al vender las unidades compradas");
        pnlUtilidad.add(lbUtilidadDetalle, java.awt.BorderLayout.SOUTH);

        pnlIndicadores.add(pnlUtilidad);

        pnlMargen.setBackground(new java.awt.Color(247, 249, 250));
        pnlMargen.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(221, 226, 232)), javax.swing.BorderFactory.createEmptyBorder(10, 14, 10, 14)));
        pnlMargen.setLayout(new java.awt.BorderLayout(0, 4));

        lbMargenTitulo.setFont(new java.awt.Font("Arial", 1, 11)); // NOI18N

        lbMargenTitulo.setAjusteAlAncho(true);
        lbMargenTitulo.setForeground(new java.awt.Color(120, 130, 140));
        lbMargenTitulo.setText("<html>MARGEN PROMEDIO</html>");
        pnlMargen.add(lbMargenTitulo, java.awt.BorderLayout.NORTH);

        lbMargenValor.setFont(new java.awt.Font("Arial", 1, 22)); // NOI18N

        lbMargenValor.setAjusteAlAncho(true);
        lbMargenValor.setText("0%");
        pnlMargen.add(lbMargenValor, java.awt.BorderLayout.CENTER);

        lbMargenDetalle.setFont(new java.awt.Font("Arial", 0, 11)); // NOI18N
        lbMargenDetalle.setForeground(new java.awt.Color(120, 130, 140));
        lbMargenDetalle.setAjusteAlAncho(true);
        lbMargenDetalle.setText("Sobre el precio sin impuestos");
        pnlMargen.add(lbMargenDetalle, java.awt.BorderLayout.SOUTH);

        pnlIndicadores.add(pnlMargen);

        pnlPonderado.setBackground(new java.awt.Color(247, 249, 250));
        pnlPonderado.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(221, 226, 232)), javax.swing.BorderFactory.createEmptyBorder(10, 14, 10, 14)));
        pnlPonderado.setLayout(new java.awt.BorderLayout(0, 4));

        lbPonderadoTitulo.setFont(new java.awt.Font("Arial", 1, 11)); // NOI18N

        lbPonderadoTitulo.setAjusteAlAncho(true);
        lbPonderadoTitulo.setForeground(new java.awt.Color(120, 130, 140));
        lbPonderadoTitulo.setText("<html>COSTO PONDERADO</html>");
        pnlPonderado.add(lbPonderadoTitulo, java.awt.BorderLayout.NORTH);

        lbPonderadoValor.setFont(new java.awt.Font("Arial", 1, 22)); // NOI18N

        lbPonderadoValor.setAjusteAlAncho(true);
        lbPonderadoValor.setText("Sin cambios");
        pnlPonderado.add(lbPonderadoValor, java.awt.BorderLayout.CENTER);

        lbPonderadoDetalle.setFont(new java.awt.Font("Arial", 0, 11)); // NOI18N
        lbPonderadoDetalle.setForeground(new java.awt.Color(120, 130, 140));
        lbPonderadoDetalle.setAjusteAlAncho(true);
        lbPonderadoDetalle.setText("0 suben  ·  0 bajan");
        pnlPonderado.add(lbPonderadoDetalle, java.awt.BorderLayout.SOUTH);

        pnlIndicadores.add(pnlPonderado);

        pnlAlertas.setBackground(new java.awt.Color(247, 249, 250));
        pnlAlertas.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(221, 226, 232)), javax.swing.BorderFactory.createEmptyBorder(10, 14, 10, 14)));
        pnlAlertas.setLayout(new java.awt.BorderLayout(0, 4));

        lbAlertasTitulo.setFont(new java.awt.Font("Arial", 1, 11)); // NOI18N

        lbAlertasTitulo.setAjusteAlAncho(true);
        lbAlertasTitulo.setForeground(new java.awt.Color(120, 130, 140));
        lbAlertasTitulo.setText("<html>ALERTAS DE PRECIO</html>");
        pnlAlertas.add(lbAlertasTitulo, java.awt.BorderLayout.NORTH);

        lbAlertasValor.setFont(new java.awt.Font("Arial", 1, 22)); // NOI18N

        lbAlertasValor.setAjusteAlAncho(true);
        lbAlertasValor.setText("Sin alertas");
        pnlAlertas.add(lbAlertasValor, java.awt.BorderLayout.CENTER);

        lbAlertasDetalle.setFont(new java.awt.Font("Arial", 0, 11)); // NOI18N
        lbAlertasDetalle.setForeground(new java.awt.Color(120, 130, 140));
        lbAlertasDetalle.setAjusteAlAncho(true);
        lbAlertasDetalle.setText("0 con pérdida  ·  0 sin precio");
        pnlAlertas.add(lbAlertasDetalle, java.awt.BorderLayout.SOUTH);

        pnlIndicadores.add(pnlAlertas);

        pnlCuerpo.add(pnlIndicadores, java.awt.BorderLayout.NORTH);

        jScrollPane1.setPreferredSize(new java.awt.Dimension(1250, 380));

        tblProductos.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Código", "Producto", "Cant", "Costo compra", "Ponderado actual", "Ponderado nuevo", "Variación", "Precio venta", "Utilidad und.", "Margen", "Existencias", "idSistema"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false, false, true, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tblProductos.setRowHeight(30);
        tblProductos.getTableHeader().setReorderingAllowed(false);
        jScrollPane1.setViewportView(tblProductos);

        pnlCuerpo.add(jScrollPane1, java.awt.BorderLayout.CENTER);

        lbNota.setFont(new java.awt.Font("Arial", 0, 12)); // NOI18N
        lbNota.setForeground(new java.awt.Color(120, 130, 140));
        lbNota.setText("Costo ponderado = (existencias actuales × costo ponderado actual + unidades compradas × costo de compra) ÷ existencias totales. Para cambiar el precio de venta, haga doble clic sobre él.");
        pnlCuerpo.add(lbNota, java.awt.BorderLayout.SOUTH);

        pnlFondo.add(pnlCuerpo, java.awt.BorderLayout.CENTER);

        pnlPie.setBackground(new java.awt.Color(247, 249, 250));
        pnlPie.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createMatteBorder(1, 0, 0, 0, new java.awt.Color(220, 224, 230)), javax.swing.BorderFactory.createEmptyBorder(12, 18, 12, 18)));
        pnlPie.setLayout(new java.awt.BorderLayout(24, 0));

        pnlBuscador.setOpaque(false);
        pnlBuscador.setLayout(new java.awt.BorderLayout(10, 0));

        lbBuscar.setFont(new java.awt.Font("Arial", 1, 13)); // NOI18N
        lbBuscar.setText("Buscar producto");
        pnlBuscador.add(lbBuscar, java.awt.BorderLayout.WEST);

        txtBuscar.setToolTipText("Filtra por código o descripción");
        txtBuscar.setPreferredSize(new java.awt.Dimension(300, 36));
        txtBuscar.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtBuscarKeyReleased(evt);
            }
        });
        pnlBuscador.add(txtBuscar, java.awt.BorderLayout.CENTER);

        pnlPie.add(pnlBuscador, java.awt.BorderLayout.CENTER);

        pnlFondo.add(pnlPie, java.awt.BorderLayout.SOUTH);

        getContentPane().add(pnlFondo, java.awt.BorderLayout.CENTER);

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnCerrarEncabezadoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCerrarEncabezadoActionPerformed
        cerrar();
    }//GEN-LAST:event_btnCerrarEncabezadoActionPerformed

    private void txtBuscarKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtBuscarKeyReleased
        String texto = txtBuscar.getText().trim();
        ordenador.setRowFilter(texto.isEmpty() ? null
                : RowFilter.regexFilter("(?i)" + Pattern.quote(texto), COL_CODIGO, COL_PRODUCTO));
    }//GEN-LAST:event_txtBuscarKeyReleased

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private Vista.Estilos.Componentes.BotonAccion btnCerrarEncabezado;
    private javax.swing.JScrollPane jScrollPane1;
    private Vista.Estilos.Componentes.Etiqueta lbAlertasDetalle;
    private Vista.Estilos.Componentes.Etiqueta lbAlertasTitulo;
    private Vista.Estilos.Componentes.Etiqueta lbAlertasValor;
    private Vista.Estilos.Componentes.Etiqueta lbBuscar;
    private Vista.Estilos.Componentes.Etiqueta lbCompraDetalle;
    private Vista.Estilos.Componentes.Etiqueta lbCompraTitulo;
    private Vista.Estilos.Componentes.Etiqueta lbCompraValor;
    private Vista.Estilos.Componentes.Etiqueta lbMargenDetalle;
    private Vista.Estilos.Componentes.Etiqueta lbMargenTitulo;
    private Vista.Estilos.Componentes.Etiqueta lbMargenValor;
    private Vista.Estilos.Componentes.Etiqueta lbNota;
    private Vista.Estilos.Componentes.Etiqueta lbPonderadoDetalle;
    private Vista.Estilos.Componentes.Etiqueta lbPonderadoTitulo;
    private Vista.Estilos.Componentes.Etiqueta lbPonderadoValor;
    private Vista.Estilos.Componentes.Etiqueta lbSeccion;
    private Vista.Estilos.Componentes.Etiqueta lbTitulo;
    private Vista.Estilos.Componentes.Etiqueta lbUtilidadDetalle;
    private Vista.Estilos.Componentes.Etiqueta lbUtilidadTitulo;
    private Vista.Estilos.Componentes.Etiqueta lbUtilidadValor;
    private javax.swing.JPanel pnlAlertas;
    private javax.swing.JPanel pnlBuscador;
    private javax.swing.JPanel pnlCompra;
    private javax.swing.JPanel pnlCuerpo;
    private javax.swing.JPanel pnlEncabezado;
    private javax.swing.JPanel pnlFondo;
    private javax.swing.JPanel pnlIndicadores;
    private javax.swing.JPanel pnlMargen;
    private javax.swing.JPanel pnlPie;
    private javax.swing.JPanel pnlPonderado;
    private javax.swing.JPanel pnlTitulos;
    private javax.swing.JPanel pnlUtilidad;
    private Vista.Estilos.Componentes.TablaEstilo tblProductos;
    private Vista.Estilos.Componentes.CampoTexto txtBuscar;
    // End of variables declaration//GEN-END:variables
}
