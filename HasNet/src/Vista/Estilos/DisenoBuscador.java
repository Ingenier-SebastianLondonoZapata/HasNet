package Vista.Estilos;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.util.List;
import javax.swing.AbstractButton;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.ButtonGroup;
import javax.swing.ButtonModel;
import javax.swing.DefaultButtonModel;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.text.JTextComponent;

public final class DisenoBuscador {

    private static final Dimension TAMANO_PREFERIDO = new Dimension(960, 620);

    private final JDialog dialogo;
    private final JTextComponent campo;
    private final List<JRadioButton> filtros = new ArrayList<>();
    private final JLabel lbFiltroActual = new JLabel();

    private DisenoBuscador(JDialog dialogo, JTextComponent campo) {
        this.dialogo = dialogo;
        this.campo = campo;
    }

    public static void aplicar(JDialog dialogo, JTextComponent campo, JScrollPane desplazamiento, JTable tabla,
            JRadioButton[] filtros, AbstractButton seleccionar, AbstractButton... registrar) {
        new DisenoBuscador(dialogo, campo).construir(desplazamiento, tabla, filtros, seleccionar, registrar);
    }

    private void construir(JScrollPane desplazamiento, JTable tabla, JRadioButton[] opciones,
            AbstractButton seleccionar, AbstractButton[] registrar) {
        if (opciones != null) {
            for (JRadioButton opcion : opciones) {
                if (opcion != null) {
                    filtros.add(opcion);
                }
            }
        }
        prepararFiltros();

        JPanel encabezado = new JPanel(new BorderLayout());
        EstiloFormulario.tarjeta(encabezado, 10, 14);
        encabezado.add(construirBusqueda(), BorderLayout.CENTER);

        estilizarTabla(desplazamiento, tabla);

        JPanel contenido = new JPanel(new BorderLayout(0, 12));
        contenido.setBackground(EstiloFormulario.FONDO_PANTALLA);
        contenido.setBorder(BorderFactory.createEmptyBorder(16, 20, 14, 20));
        contenido.add(encabezado, BorderLayout.NORTH);
        contenido.add(desplazamiento, BorderLayout.CENTER);
        contenido.add(construirPie(seleccionar, registrar), BorderLayout.SOUTH);
        contenido.setPreferredSize(TAMANO_PREFERIDO);
        EstiloFormulario.marcar(contenido);

        dialogo.setContentPane(contenido);
        dialogo.pack();
        dialogo.setLocationRelativeTo(dialogo.getOwner());
    }

    private JPanel construirBusqueda() {
        JLabel lbBuscar = new JLabel("Buscar:");
        EstiloFormulario.etiqueta(lbBuscar);
        if (campo instanceof javax.swing.JTextField) {
            EstiloFormulario.campo(campo, 15);
        }
        campo.setPreferredSize(new Dimension(380, 36));

        JPanel busqueda = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        busqueda.setOpaque(false);
        busqueda.add(lbBuscar);
        busqueda.add(campo);

        if (filtros.size() > 1) {
            campo.setToolTipText("Escriba para filtrar. Flechas izquierda/derecha cambian el campo de búsqueda");
            JLabel lbFiltro = new JLabel("Filtrar por:");
            EstiloFormulario.etiqueta(lbFiltro);
            busqueda.add(Box.createHorizontalStrut(14));
            busqueda.add(lbFiltro);
            busqueda.add(construirSelector());
            campo.addKeyListener(new KeyAdapter() {
                @Override
                public void keyPressed(KeyEvent e) {
                    if (e.getKeyCode() == KeyEvent.VK_RIGHT || e.getKeyCode() == KeyEvent.VK_LEFT) {
                        e.consume();
                        cambiarFiltro(e.getKeyCode() == KeyEvent.VK_RIGHT ? 1 : -1, false);
                    }
                }
            });
        }
        return busqueda;
    }

    private JPanel construirSelector() {
        lbFiltroActual.setFont(new Font("Century Gothic", Font.BOLD, 13));
        lbFiltroActual.setForeground(EstiloModal.ENCABEZADO);
        lbFiltroActual.setHorizontalAlignment(SwingConstants.CENTER);
        lbFiltroActual.setPreferredSize(new Dimension(120, 34));
        actualizarEtiqueta();

        JButton anterior = new JButton();
        JButton siguiente = new JButton();
        EstiloFormulario.botonIcono(anterior, IconoAccion.Tipo.ANTERIOR, "Filtro anterior (flecha izquierda)");
        EstiloFormulario.botonIcono(siguiente, IconoAccion.Tipo.SIGUIENTE, "Filtro siguiente (flecha derecha)");
        anterior.setPreferredSize(new Dimension(34, 34));
        siguiente.setPreferredSize(new Dimension(34, 34));
        anterior.addActionListener(e -> cambiarFiltro(-1, true));
        siguiente.addActionListener(e -> cambiarFiltro(1, true));

        JPanel selector = new JPanel(new BorderLayout());
        selector.setBackground(Color.WHITE);
        selector.setBorder(BorderFactory.createLineBorder(EstiloFormulario.BORDE_TARJETA));
        selector.add(anterior, BorderLayout.WEST);
        selector.add(lbFiltroActual, BorderLayout.CENTER);
        selector.add(siguiente, BorderLayout.EAST);
        EstiloFormulario.marcar(selector);
        return selector;
    }

    private void prepararFiltros() {
        if (filtros.isEmpty()) {
            return;
        }
        ButtonGroup grupo = null;
        for (JRadioButton opcion : filtros) {
            ButtonModel modelo = opcion.getModel();
            if (modelo instanceof DefaultButtonModel && ((DefaultButtonModel) modelo).getGroup() != null) {
                grupo = ((DefaultButtonModel) modelo).getGroup();
            }
            opcion.setText(textoFiltro(opcion.getText()));
        }
        if (grupo == null) {
            grupo = new ButtonGroup();
        }
        for (JRadioButton opcion : filtros) {
            ButtonModel modelo = opcion.getModel();
            if (!(modelo instanceof DefaultButtonModel) || ((DefaultButtonModel) modelo).getGroup() == null) {
                grupo.add(opcion);
            }
        }
        if (indiceSeleccionado() < 0) {
            filtros.get(0).setSelected(true);
        }
    }

    private static String textoFiltro(String texto) {
        if (texto == null) {
            return "";
        }
        String limpio = texto.trim();
        switch (CatalogoAcciones.normalizar(limpio)) {
            case "CODIGO":
                return "Código";
            case "DESCRIPCION":
                return "Descripción";
            default:
                return limpio;
        }
    }

    private int indiceSeleccionado() {
        for (int i = 0; i < filtros.size(); i++) {
            if (filtros.get(i).isSelected()) {
                return i;
            }
        }
        return -1;
    }

    private void cambiarFiltro(int paso, boolean volverAFiltrar) {
        int actual = Math.max(indiceSeleccionado(), 0);
        int siguiente = (actual + paso + filtros.size()) % filtros.size();
        filtros.get(siguiente).doClick(0);
        actualizarEtiqueta();
        campo.requestFocusInWindow();
        if (volverAFiltrar) {
            campo.dispatchEvent(new KeyEvent(campo, KeyEvent.KEY_RELEASED, System.currentTimeMillis(), 0,
                    KeyEvent.VK_SHIFT, KeyEvent.CHAR_UNDEFINED));
        }
    }

    private void actualizarEtiqueta() {
        int indice = indiceSeleccionado();
        lbFiltroActual.setText(indice < 0 ? "" : filtros.get(indice).getText());
    }

    private static void estilizarTabla(JScrollPane desplazamiento, JTable tabla) {
        tabla.setFont(new Font("Arial", Font.PLAIN, 13));
        if (EstiloFormulario.estaMarcado(tabla)) {
            return;
        }
        if (tabla.getDefaultRenderer(Object.class).getClass() == DefaultTableCellRenderer.UIResource.class) {
            EstiloFormulario.tabla(desplazamiento, tabla);
        } else {
            EstiloFormulario.tablaSinRenderizador(desplazamiento, tabla);
        }
    }

    private static JPanel construirPie(AbstractButton seleccionar, AbstractButton[] registrar) {
        JPanel pie = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        pie.setOpaque(false);
        if (registrar != null) {
            for (AbstractButton boton : registrar) {
                if (boton == null) {
                    continue;
                }
                boton.setText(textoRegistrar(boton.getText()));
                EstiloFormulario.boton(boton, IconoAccion.Tipo.AGREGAR, EstiloFormulario.Variante.CONTORNO);
                tamanoNatural(boton);
                pie.add(boton);
            }
        }
        if (seleccionar != null) {
            seleccionar.setText("SELECCIONAR");
            seleccionar.setToolTipText("Seleccionar el registro (Enter)");
            EstiloFormulario.boton(seleccionar, IconoAccion.Tipo.GUARDAR, EstiloFormulario.Variante.PRIMARIO);
            tamanoNatural(seleccionar);
            pie.add(seleccionar);
        }
        return pie;
    }

    private static void tamanoNatural(AbstractButton boton) {
        boton.setPreferredSize(null);
        boton.setMinimumSize(null);
        boton.setMaximumSize(null);
        Dimension natural = boton.getPreferredSize();
        boton.setPreferredSize(new Dimension(Math.max(natural.width, 130), Math.max(natural.height, EstiloFormulario.ALTO_MINIMO_BOTON)));
    }

    private static String textoRegistrar(String texto) {
        String normalizado = CatalogoAcciones.normalizar(texto);
        if (normalizado.isEmpty() || "NUEVO".equals(normalizado)) {
            return "NUEVO";
        }
        return normalizado;
    }
}
