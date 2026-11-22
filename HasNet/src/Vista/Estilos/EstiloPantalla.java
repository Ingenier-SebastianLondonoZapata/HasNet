package Vista.Estilos;

import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Font;
import java.awt.Graphics;
import javax.swing.AbstractButton;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JInternalFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JScrollPane;
import javax.swing.JSeparator;
import javax.swing.JSpinner;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.border.Border;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.TableCellRenderer;
import javax.swing.text.JTextComponent;

public final class EstiloPantalla {

    private static final String FUENTE = "Arial";
    private static final String FUENTE_TITULOS = "Century Gothic";
    private static final String[] PREFIJOS_LIBRERIAS = {"datechooser.", "com.", "org.", "net.", "de.", "sun.", "jdk."};

    private EstiloPantalla() {
    }

    public static <T extends JInternalFrame> T aplicar(T formulario) {
        aplicar(formulario.getContentPane());
        return formulario;
    }

    public static void aplicar(Container raiz) {
        if (raiz instanceof JComponent) {
            ((JComponent) raiz).setOpaque(true);
        }
        raiz.setBackground(EstiloFormulario.FONDO_PANTALLA);
        recorrer(raiz);
    }

    private static void recorrer(Container contenedor) {
        for (Component hijo : contenedor.getComponents()) {
            if (esComponenteExterno(hijo) || tienePinturaPropia(hijo)) {
                continue;
            }
            estilizar(hijo);
            if (hijo instanceof JTable || hijo instanceof JComboBox || hijo instanceof JSpinner || hijo instanceof AbstractButton) {
                continue;
            }
            if (hijo instanceof Container) {
                recorrer((Container) hijo);
            }
        }
    }

    private static void estilizar(Component componente) {
        if (!(componente instanceof JComponent) || EstiloFormulario.estaMarcado((JComponent) componente)) {
            return;
        }

        if (componente instanceof JScrollPane) {
            desplazamiento((JScrollPane) componente);
        } else if (componente instanceof JTabbedPane) {
            pestanas((JTabbedPane) componente);
        } else if (componente instanceof JPanel) {
            panel((JPanel) componente);
        } else if (componente instanceof JButton) {
            boton((JButton) componente);
        } else if (componente instanceof JCheckBox || componente instanceof JRadioButton) {
            opcion((AbstractButton) componente);
        } else if (componente instanceof JTextArea) {
            areaTexto((JTextArea) componente);
        } else if (componente instanceof JTextComponent) {
            campo((JTextComponent) componente);
        } else if (componente instanceof JComboBox) {
            combo((JComboBox<?>) componente);
        } else if (componente instanceof JLabel) {
            etiqueta((JLabel) componente);
        } else if (componente instanceof JSeparator) {
            componente.setForeground(EstiloFormulario.BORDE_TARJETA);
            componente.setBackground(EstiloFormulario.FONDO_PANTALLA);
        }
    }

    private static void panel(JPanel panel) {
        if (panel.getParent() instanceof JTabbedPane) {
            panel.setOpaque(true);
            panel.setBackground(EstiloFormulario.TARJETA);
            EstiloFormulario.marcar(panel);
            return;
        }
        Border borde = panel.getBorder();
        if (borde instanceof TitledBorder) {
            TitledBorder titulo = (TitledBorder) borde;
            titulo.setBorder(BorderFactory.createLineBorder(EstiloFormulario.BORDE_TARJETA));
            titulo.setTitleColor(EstiloModal.TEXTO_SECUNDARIO);
            titulo.setTitleFont(new Font(FUENTE_TITULOS, Font.BOLD, 13));
            if (titulo.getTitle() == null || titulo.getTitle().trim().isEmpty()) {
                EstiloFormulario.tarjeta(panel, 2, 6);
                return;
            }
            panel.setOpaque(true);
            panel.setBackground(EstiloFormulario.TARJETA);
            EstiloFormulario.marcar(panel);
        } else if (esBordeVisible(borde)) {
            EstiloFormulario.tarjeta(panel, 2, 4);
        } else {
            panel.setOpaque(false);
            EstiloFormulario.marcar(panel);
        }
    }

    private static void pestanas(JTabbedPane pestanas) {
        EstiloFormulario.marcar(pestanas);
        pestanas.setBackground(EstiloFormulario.TARJETA);
        pestanas.setForeground(EstiloModal.TEXTO);
        pestanas.setFont(new Font(FUENTE_TITULOS, Font.BOLD, 12));
    }

    private static boolean esBordeVisible(Border borde) {
        if (borde == null || borde instanceof EmptyBorder) {
            return false;
        }
        if (borde instanceof CompoundBorder) {
            CompoundBorder compuesto = (CompoundBorder) borde;
            return esBordeVisible(compuesto.getOutsideBorder()) || esBordeVisible(compuesto.getInsideBorder());
        }
        return true;
    }

    private static void desplazamiento(JScrollPane desplazamiento) {
        Component vista = desplazamiento.getViewport().getView();
        if (vista instanceof JTable) {
            tabla(desplazamiento, (JTable) vista);
        } else if (vista instanceof JTextArea) {
            desplazamiento.setBorder(BorderFactory.createLineBorder(EstiloModal.BORDE));
            EstiloFormulario.marcar(desplazamiento);
        } else {
            desplazamiento.setBorder(null);
            desplazamiento.getViewport().setBackground(EstiloFormulario.FONDO_PANTALLA);
            EstiloFormulario.marcar(desplazamiento);
        }
    }

    private static void tabla(JScrollPane desplazamiento, JTable tabla) {
        if (EstiloFormulario.estaMarcado(tabla)) {
            return;
        }
        if (usaRenderizadorEstandar(tabla)) {
            EstiloFormulario.tabla(desplazamiento, tabla);
            return;
        }
        EstiloFormulario.tablaSinRenderizador(desplazamiento, tabla);
        tabla.setBackground(EstiloFormulario.FILA);
        tabla.setFillsViewportHeight(false);
    }

    private static boolean usaRenderizadorEstandar(JTable tabla) {
        TableCellRenderer renderizador = tabla.getDefaultRenderer(Object.class);
        return renderizador == null || renderizador.getClass() == DefaultTableCellRenderer.UIResource.class
                || renderizador.getClass() == DefaultTableCellRenderer.class;
    }

    private static final String REACCIONA_A_TEXTO = "hasnet.boton.reaccionaTexto";

    private static void boton(JButton boton) {
        if (CatalogoAcciones.clasificar(boton) != null && !Boolean.TRUE.equals(boton.getClientProperty(REACCIONA_A_TEXTO))) {
            boton.putClientProperty(REACCIONA_A_TEXTO, Boolean.TRUE);
            boton.addPropertyChangeListener("text", evento -> reclasificar(boton));
            boton.addPropertyChangeListener("icon", evento -> {
                if (evento.getNewValue() instanceof javax.swing.ImageIcon) {
                    reclasificar(boton);
                }
            });
        }
        estilizarBoton(boton);
    }

    private static void reclasificar(JButton boton) {
        if (CatalogoAcciones.clasificar(boton) != null) {
            estilizarBoton(boton);
        }
    }

    private static void estilizarBoton(JButton boton) {
        CatalogoAcciones.Accion accion = CatalogoAcciones.clasificar(boton);
        int fuente = tamanoAcotado(boton.getFont(), 11, 13);
        boolean soloIcono = boton.getText() == null || boton.getText().trim().isEmpty();

        if (accion != null) {
            EstiloFormulario.botonCompacto(boton, accion.getIcono(), accion.getVariante(), fuente);
        } else if (soloIcono || esColorNeutro(boton.getBackground())) {
            EstiloFormulario.botonCompacto(boton, null, EstiloFormulario.Variante.CONTORNO, fuente);
        } else {
            return;
        }

        if (soloIcono) {
            boton.setBorder(BorderFactory.createLineBorder(EstiloModal.BORDE));
            EstiloFormulario.asegurarAltoMinimo(boton);
        }
    }

    private static void opcion(AbstractButton opcion) {
        EstiloFormulario.marcar(opcion);
        opcion.setOpaque(false);
        opcion.setFocusPainted(false);
        opcion.setFont(conFamilia(opcion.getFont(), FUENTE));
        if (esTextoPorDefecto(opcion.getForeground())) {
            opcion.setForeground(EstiloModal.TEXTO);
        }
    }

    private static void areaTexto(JTextArea area) {
        EstiloFormulario.marcar(area);
        area.setFont(conFamilia(area.getFont(), FUENTE));
        area.setForeground(EstiloModal.TEXTO);
        area.setMargin(new java.awt.Insets(6, 8, 6, 8));
    }

    private static void campo(JTextComponent campo) {
        Container padre = campo.getParent();
        if (padre instanceof JComboBox || padre instanceof JSpinner.DefaultEditor) {
            return;
        }
        EstiloFormulario.campo(campo, tamanoAcotado(campo.getFont(), 11, 18));
    }

    private static void combo(JComboBox<?> combo) {
        EstiloFormulario.marcar(combo);
        combo.setFont(conFamilia(combo.getFont(), FUENTE));
        combo.setForeground(EstiloModal.TEXTO);
        if (combo.isEnabled()) {
            combo.setBackground(Color.WHITE);
        }
    }

    private static void etiqueta(JLabel etiqueta) {
        EstiloFormulario.marcar(etiqueta);
        Font fuente = etiqueta.getFont();
        if (fuente != null) {
            boolean titulo = fuente.isBold() && fuente.getSize() <= 16;
            etiqueta.setFont(conFamilia(fuente, titulo ? FUENTE_TITULOS : FUENTE));
        }
        if (esTextoPorDefecto(etiqueta.getForeground())) {
            etiqueta.setForeground(EstiloModal.TEXTO);
        }
        if (etiqueta.isOpaque() && esColorNeutro(etiqueta.getBackground())) {
            etiqueta.setBackground(EstiloModal.FONDO_SOLO_LECTURA);
            etiqueta.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(EstiloModal.BORDE),
                    BorderFactory.createEmptyBorder(0, 6, 0, 6)));
        }
    }

    private static boolean esComponenteExterno(Component componente) {
        String nombre = componente.getClass().getName();
        for (String prefijo : PREFIJOS_LIBRERIAS) {
            if (nombre.startsWith(prefijo)) {
                return true;
            }
        }
        return false;
    }

    private static boolean tienePinturaPropia(Component componente) {
        Class<?> clase = componente.getClass();
        while (clase != null && !clase.getName().startsWith("javax.swing.") && !clase.getName().startsWith("java.awt.")) {
            if (declara(clase, "paintComponent") || declara(clase, "paint")) {
                return true;
            }
            clase = clase.getSuperclass();
        }
        return false;
    }

    private static boolean declara(Class<?> clase, String metodo) {
        try {
            clase.getDeclaredMethod(metodo, Graphics.class);
            return true;
        } catch (NoSuchMethodException e) {
            return false;
        }
    }

    private static int tamanoAcotado(Font fuente, int minimo, int maximo) {
        int tamano = fuente == null ? 13 : fuente.getSize();
        return Math.max(minimo, Math.min(maximo, tamano));
    }

    private static Font conFamilia(Font actual, String familia) {
        if (actual == null) {
            return new Font(familia, Font.PLAIN, 13);
        }
        return new Font(familia, actual.getStyle(), actual.getSize());
    }

    private static boolean esTextoPorDefecto(Color color) {
        if (color == null) {
            return true;
        }
        int maximo = Math.max(color.getRed(), Math.max(color.getGreen(), color.getBlue()));
        int minimo = Math.min(color.getRed(), Math.min(color.getGreen(), color.getBlue()));
        return maximo < 90 && maximo - minimo < 25;
    }

    private static boolean esColorNeutro(Color color) {
        if (color == null) {
            return true;
        }
        int maximo = Math.max(color.getRed(), Math.max(color.getGreen(), color.getBlue()));
        int minimo = Math.min(color.getRed(), Math.min(color.getGreen(), color.getBlue()));
        return maximo - minimo < 16 && maximo >= 180;
    }
}
