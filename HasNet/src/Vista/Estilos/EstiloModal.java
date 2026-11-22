package Vista.Estilos;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import javax.swing.AbstractButton;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JScrollPane;
import javax.swing.JSeparator;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.SwingConstants;
import javax.swing.border.Border;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import javax.swing.text.JTextComponent;

public final class EstiloModal {

    public static final Color ENCABEZADO = new Color(44, 62, 80);
    public static final Color ENCABEZADO_SECUNDARIO = new Color(174, 214, 241);
    public static final Color BORDE = new Color(220, 224, 230);
    public static final Color FONDO_SUAVE = new Color(247, 249, 250);
    public static final Color FONDO_SOLO_LECTURA = new Color(241, 243, 245);
    public static final Color TEXTO = new Color(44, 62, 80);
    public static final Color TEXTO_SECUNDARIO = new Color(120, 130, 140);
    public static final Color PRIMARIO = new Color(46, 204, 113);
    public static final Color SECUNDARIO = new Color(220, 223, 228);
    public static final Color PELIGRO = new Color(241, 148, 138);
    public static final Color SELECCION = new Color(214, 234, 248);
    public static final Color LINEA_TABLA = new Color(226, 231, 237);

    private static final String FUENTE = "Arial";
    private static final String FUENTE_TITULOS = "Century Gothic";
    private static final String MARCA_ESTILIZADO = "estiloModalAplicado";

    private EstiloModal() {
    }

    public static JPanel encabezado(String seccion, String titulo) {
        JPanel encabezado = new JPanel();
        encabezado.setLayout(new BoxLayout(encabezado, BoxLayout.Y_AXIS));
        encabezado.setBackground(ENCABEZADO);
        encabezado.setBorder(BorderFactory.createEmptyBorder(14, 22, 14, 22));

        JLabel lbSeccion = new JLabel(seccion == null ? "" : seccion.toUpperCase());
        lbSeccion.setFont(new Font(FUENTE_TITULOS, Font.BOLD, 12));
        lbSeccion.setForeground(ENCABEZADO_SECUNDARIO);
        encabezado.add(lbSeccion);

        if (titulo != null && !titulo.trim().isEmpty()) {
            JLabel lbTitulo = new JLabel(titulo.trim().toUpperCase());
            lbTitulo.setFont(new Font(FUENTE_TITULOS, Font.BOLD, 20));
            lbTitulo.setForeground(Color.WHITE);
            encabezado.add(Box.createVerticalStrut(3));
            encabezado.add(lbTitulo);
        }
        return encabezado;
    }

    public static JPanel encabezado(String seccion, String titulo, JComponent fuenteEtiqueta, JComponent fuenteDato) {
        JPanel izquierda = encabezado(seccion, titulo);
        if (fuenteDato == null) {
            return izquierda;
        }
        izquierda.setBorder(BorderFactory.createEmptyBorder());

        JPanel derecha = new JPanel();
        derecha.setLayout(new BoxLayout(derecha, BoxLayout.Y_AXIS));
        derecha.setOpaque(false);

        JLabel lbEtiqueta = new JLabel();
        lbEtiqueta.setFont(new Font(FUENTE_TITULOS, Font.BOLD, 12));
        lbEtiqueta.setForeground(ENCABEZADO_SECUNDARIO);
        lbEtiqueta.setAlignmentX(java.awt.Component.RIGHT_ALIGNMENT);
        derecha.add(lbEtiqueta);

        JLabel lbDato = new JLabel();
        lbDato.setFont(new Font(FUENTE_TITULOS, Font.BOLD, 22));
        lbDato.setForeground(Color.WHITE);
        lbDato.setAlignmentX(java.awt.Component.RIGHT_ALIGNMENT);
        derecha.add(Box.createVerticalStrut(3));
        derecha.add(lbDato);

        JPanel encabezado = new JPanel(new BorderLayout(20, 0));
        encabezado.setBackground(ENCABEZADO);
        encabezado.setBorder(BorderFactory.createEmptyBorder(14, 22, 14, 22));
        encabezado.add(izquierda, BorderLayout.CENTER);
        encabezado.add(derecha, BorderLayout.EAST);

        enlazarTexto(encabezado, fuenteEtiqueta, lbEtiqueta, true);
        enlazarTexto(encabezado, fuenteDato, lbDato, false);
        return encabezado;
    }

    private static void enlazarTexto(JComponent dueno, JComponent fuente, JLabel destino, boolean mayusculas) {
        if (fuente == null) {
            return;
        }
        Runnable copiar = () -> {
            String texto = textoDe(fuente).trim();
            destino.setText(mayusculas ? texto.toUpperCase() : texto);
        };
        copiar.run();

        Runnable desconectar;
        if (fuente instanceof javax.swing.text.JTextComponent) {
            javax.swing.text.JTextComponent campo = (javax.swing.text.JTextComponent) fuente;
            javax.swing.event.DocumentListener escucha = new javax.swing.event.DocumentListener() {
                @Override
                public void insertUpdate(javax.swing.event.DocumentEvent e) {
                    javax.swing.SwingUtilities.invokeLater(copiar);
                }

                @Override
                public void removeUpdate(javax.swing.event.DocumentEvent e) {
                    javax.swing.SwingUtilities.invokeLater(copiar);
                }

                @Override
                public void changedUpdate(javax.swing.event.DocumentEvent e) {
                    javax.swing.SwingUtilities.invokeLater(copiar);
                }
            };
            javax.swing.text.Document documento = campo.getDocument();
            documento.addDocumentListener(escucha);
            desconectar = () -> documento.removeDocumentListener(escucha);
        } else {
            java.beans.PropertyChangeListener escucha = e -> copiar.run();
            fuente.addPropertyChangeListener("text", escucha);
            desconectar = () -> fuente.removePropertyChangeListener("text", escucha);
        }

        dueno.addHierarchyListener(e -> {
            if ((e.getChangeFlags() & java.awt.event.HierarchyEvent.DISPLAYABILITY_CHANGED) != 0 && !dueno.isDisplayable()) {
                desconectar.run();
            }
        });
    }

    private static String textoDe(JComponent fuente) {
        String texto = null;
        if (fuente instanceof javax.swing.text.JTextComponent) {
            texto = ((javax.swing.text.JTextComponent) fuente).getText();
        } else if (fuente instanceof JLabel) {
            texto = ((JLabel) fuente).getText();
        }
        return texto == null ? "" : texto;
    }

    public static JPanel cuerpo(JComponent contenido) {
        JPanel cuerpo = new JPanel(new BorderLayout());
        cuerpo.setBackground(Color.WHITE);
        cuerpo.setBorder(BorderFactory.createEmptyBorder(14, 18, 10, 18));
        cuerpo.add(contenido, BorderLayout.CENTER);
        return cuerpo;
    }

    public static JPanel pie(JComponent izquierda, JComponent... derecha) {
        JPanel pie = new JPanel(new BorderLayout());
        pie.setBackground(FONDO_SUAVE);
        pie.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, BORDE),
                BorderFactory.createEmptyBorder(12, 22, 12, 22)));

        if (izquierda != null) {
            JPanel panelIzquierdo = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
            panelIzquierdo.setOpaque(false);
            panelIzquierdo.add(izquierda);
            pie.add(panelIzquierdo, BorderLayout.WEST);
        }

        JPanel panelDerecho = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        panelDerecho.setOpaque(false);
        for (JComponent componente : derecha) {
            panelDerecho.add(componente);
        }
        pie.add(panelDerecho, BorderLayout.EAST);
        return pie;
    }

    public static void botonPrimario(AbstractButton boton) {
        boton(boton, PRIMARIO, Color.WHITE);
    }

    public static void botonSecundario(AbstractButton boton) {
        boton(boton, SECUNDARIO, TEXTO);
    }

    public static void botonPeligro(AbstractButton boton) {
        boton(boton, PELIGRO, new Color(120, 40, 30));
    }

    private static void boton(AbstractButton boton, Color fondo, Color texto) {
        boton.setBackground(fondo);
        boton.setForeground(texto);
        boton.setFont(new Font(FUENTE_TITULOS, Font.BOLD, 14));
        boton.setFocusPainted(false);
        boton.setBorder(BorderFactory.createEmptyBorder(8, 18, 8, 18));
        boton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        boton.setHorizontalTextPosition(SwingConstants.LEFT);
        Dimension tamano = boton.getPreferredSize();
        boton.setPreferredSize(new Dimension(Math.max(120, tamano.width), 40));
    }

    public static void botonHerramienta(AbstractButton boton, IconoAccion.Tipo tipoIcono, boolean destacado) {
        Color fondo = destacado ? ENCABEZADO : Color.WHITE;
        Color fondoHover = destacado ? new Color(60, 84, 107) : FONDO_SUAVE;
        Color texto = destacado ? Color.WHITE : TEXTO;
        Color borde = destacado ? ENCABEZADO : BORDE;

        EstiloFormulario.marcar(boton);
        boton.setContentAreaFilled(false);
        boton.setOpaque(true);
        boton.setBackground(fondo);
        boton.setForeground(texto);
        boton.setFont(new Font(FUENTE_TITULOS, Font.BOLD, 12));
        boton.setFocusPainted(false);
        boton.setIcon(new IconoAccion(tipoIcono, texto));
        boton.setIconTextGap(8);
        boton.setHorizontalAlignment(SwingConstants.CENTER);
        boton.setHorizontalTextPosition(SwingConstants.RIGHT);
        boton.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(borde),
                BorderFactory.createEmptyBorder(5, 14, 5, 14)));
        boton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        boton.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseEntered(java.awt.event.MouseEvent e) {
                if (boton.isEnabled()) {
                    boton.setBackground(fondoHover);
                }
            }

            @Override
            public void mouseExited(java.awt.event.MouseEvent e) {
                boton.setBackground(fondo);
            }
        });
    }

    public static void estilizarContenido(Container contenedor) {
        if (contenedor instanceof JComponent) {
            JComponent componente = (JComponent) contenedor;
            if (Boolean.TRUE.equals(componente.getClientProperty(MARCA_ESTILIZADO))) {
                return;
            }
            componente.putClientProperty(MARCA_ESTILIZADO, Boolean.TRUE);
        }
        estilizarComponente(contenedor);
        recorrer(contenedor);
    }

    private static void recorrer(Container contenedor) {
        for (Component hijo : contenedor.getComponents()) {
            estilizarComponente(hijo);
            if (hijo instanceof JTable || hijo instanceof JComboBox || hijo instanceof JSpinner) {
                continue;
            }
            if (hijo instanceof JScrollPane) {
                Component vista = ((JScrollPane) hijo).getViewport().getView();
                if (vista != null) {
                    estilizarComponente(vista);
                    if (vista instanceof Container && !(vista instanceof JTable)) {
                        recorrer((Container) vista);
                    }
                }
                continue;
            }
            if (hijo instanceof Container) {
                recorrer((Container) hijo);
            }
        }
    }

    private static void estilizarComponente(Component componente) {
        if (componente instanceof JTable) {
            estilizarTabla((JTable) componente);
        } else if (componente instanceof JScrollPane) {
            JScrollPane desplazamiento = (JScrollPane) componente;
            desplazamiento.setBorder(BorderFactory.createLineBorder(BORDE));
            desplazamiento.getViewport().setBackground(Color.WHITE);
        } else if (componente instanceof JTextArea) {
            JTextArea area = (JTextArea) componente;
            area.setFont(conFamilia(area.getFont(), FUENTE));
            area.setForeground(TEXTO);
            area.setBorder(BorderFactory.createEmptyBorder(6, 8, 6, 8));
        } else if (componente instanceof JTextComponent) {
            estilizarCampo((JTextComponent) componente);
        } else if (componente instanceof JLabel) {
            JLabel etiqueta = (JLabel) componente;
            etiqueta.setFont(conFamilia(etiqueta.getFont(), FUENTE));
            if (esColorPorDefecto(etiqueta.getForeground())) {
                etiqueta.setForeground(TEXTO);
            }
            if (etiqueta.isOpaque() && esFondoGris(etiqueta.getBackground())) {
                etiqueta.setBackground(FONDO_SUAVE);
                etiqueta.setBorder(BorderFactory.createLineBorder(BORDE));
            }
        } else if (componente instanceof JComboBox) {
            JComboBox<?> combo = (JComboBox<?>) componente;
            combo.setFont(conFamilia(combo.getFont(), FUENTE));
            combo.setForeground(TEXTO);
            if (combo.isEnabled()) {
                combo.setBackground(Color.WHITE);
            }
        } else if (componente instanceof JCheckBox || componente instanceof JRadioButton) {
            AbstractButton opcion = (AbstractButton) componente;
            opcion.setOpaque(false);
            opcion.setFocusPainted(false);
            opcion.setFont(conFamilia(opcion.getFont(), FUENTE));
            if (esColorPorDefecto(opcion.getForeground())) {
                opcion.setForeground(TEXTO);
            }
        } else if (componente instanceof JButton) {
            JButton boton = (JButton) componente;
            if (esFondoGris(boton.getBackground())) {
                boton.setBackground(SECUNDARIO);
            }
            boton.setFocusPainted(false);
            boton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        } else if (componente instanceof JSeparator) {
            componente.setForeground(BORDE);
            componente.setBackground(Color.WHITE);
        } else if (componente instanceof JPanel) {
            JPanel panel = (JPanel) componente;
            if (esFondoGris(panel.getBackground())) {
                panel.setBackground(FONDO_SUAVE);
                if (!(panel.getBorder() instanceof TitledBorder)) {
                    panel.setBorder(BorderFactory.createLineBorder(BORDE));
                }
            } else {
                panel.setBackground(Color.WHITE);
            }
            if (panel.getBorder() instanceof TitledBorder) {
                TitledBorder titulo = (TitledBorder) panel.getBorder();
                titulo.setTitleColor(TEXTO_SECUNDARIO);
                titulo.setBorder(BorderFactory.createLineBorder(BORDE));
            }
        }
    }

    private static void estilizarCampo(JTextComponent campo) {
        if (campo.getParent() instanceof JComboBox || campo.getParent() instanceof JSpinner.DefaultEditor) {
            return;
        }
        campo.setFont(conFamilia(campo.getFont(), FUENTE));
        Border margen = BorderFactory.createEmptyBorder(2, 6, 2, 6);
        campo.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(BORDE), margen));
        boolean soloLectura = !campo.isEditable() || !campo.isEnabled();
        if (soloLectura && esFondoClaro(campo.getBackground())) {
            campo.setBackground(FONDO_SOLO_LECTURA);
        } else if (!soloLectura && esFondoClaro(campo.getBackground())) {
            campo.setBackground(Color.WHITE);
        }
        if (esColorPorDefecto(campo.getForeground())) {
            campo.setForeground(TEXTO);
        }
        campo.setDisabledTextColor(TEXTO);
    }

    public static void estilizarTabla(JTable tabla) {
        tabla.setFont(conFamilia(tabla.getFont(), FUENTE));
        tabla.setRowHeight(Math.max(tabla.getRowHeight(), 28));
        tabla.setShowVerticalLines(false);
        tabla.setShowHorizontalLines(true);
        tabla.setIntercellSpacing(new Dimension(0, 1));
        tabla.setGridColor(LINEA_TABLA);
        tabla.setSelectionBackground(SELECCION);
        tabla.setSelectionForeground(TEXTO);
        tabla.setFillsViewportHeight(true);
        tabla.setBackground(Color.WHITE);

        JTableHeader encabezado = tabla.getTableHeader();
        if (encabezado != null) {
            encabezado.setFont(new Font(FUENTE, Font.BOLD, 13));
            encabezado.setBackground(new Color(236, 240, 241));
            encabezado.setForeground(TEXTO);
            encabezado.setPreferredSize(new Dimension(encabezado.getPreferredSize().width, 30));
            if (encabezado.getDefaultRenderer() instanceof DefaultTableCellRenderer) {
                ((DefaultTableCellRenderer) encabezado.getDefaultRenderer()).setHorizontalAlignment(SwingConstants.LEFT);
            }
        }
    }

    private static Font conFamilia(Font actual, String familia) {
        if (actual == null) {
            return new Font(familia, Font.PLAIN, 13);
        }
        return new Font(familia, actual.getStyle(), actual.getSize());
    }

    private static boolean esColorPorDefecto(Color color) {
        if (color == null) {
            return true;
        }
        int maximo = Math.max(color.getRed(), Math.max(color.getGreen(), color.getBlue()));
        int minimo = Math.min(color.getRed(), Math.min(color.getGreen(), color.getBlue()));
        return maximo < 80 && maximo - minimo < 20;
    }

    private static boolean esFondoClaro(Color color) {
        return color == null || (color.getRed() > 225 && color.getGreen() > 225 && color.getBlue() > 225);
    }

    private static boolean esFondoGris(Color color) {
        if (color == null) {
            return false;
        }
        int maximo = Math.max(color.getRed(), Math.max(color.getGreen(), color.getBlue()));
        int minimo = Math.min(color.getRed(), Math.min(color.getGreen(), color.getBlue()));
        return maximo - minimo < 12 && maximo >= 190 && maximo < 250;
    }
}
