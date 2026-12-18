package Vistas.Estilos;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import javax.swing.AbstractButton;
import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

public final class EstiloFormulario {

    public enum Variante {
        PRIMARIO, SECUNDARIO, CONTORNO, SUAVE, PELIGRO, DESTACADO, INFORMATIVO
    }

    private static final String MARCA_ESTILO = "hasnet.estiloAplicado";

    public static void marcar(JComponent componente) {
        componente.putClientProperty(MARCA_ESTILO, Boolean.TRUE);
    }

    public static boolean estaMarcado(JComponent componente) {
        return Boolean.TRUE.equals(componente.getClientProperty(MARCA_ESTILO));
    }

    public static final Color FONDO_PANTALLA = new Color(251, 252, 253);
    public static final Color TARJETA = Color.WHITE;
    public static final Color BORDE_TARJETA = new Color(221, 226, 232);
    public static final Color FILA = Color.WHITE;
    public static final Color FILA_ALTERNA = new Color(245, 247, 250);
    public static final Color FONDO_TABLA_VACIA = new Color(250, 251, 252);
    public static final Color HOVER_SUAVE = new Color(238, 241, 245);

    private static final String FUENTE = "Arial";
    private static final String FUENTE_TITULOS = "Arial";
    private static final Color PRIMARIO_HOVER = new Color(39, 174, 96);
    private static final Color SECUNDARIO_HOVER = new Color(205, 209, 215);

    private EstiloFormulario() {
    }

    public static void tarjeta(JComponent panel, int margenVertical, int margenHorizontal) {
        marcar(panel);
        panel.setOpaque(true);
        panel.setBackground(TARJETA);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDE_TARJETA),
                BorderFactory.createEmptyBorder(margenVertical, margenHorizontal, margenVertical, margenHorizontal)));
    }

    public static void etiqueta(JLabel etiqueta) {
        marcar(etiqueta);
        etiqueta.setFont(new Font(FUENTE_TITULOS, Font.BOLD, 13));
        etiqueta.setForeground(EstiloModal.TEXTO);
    }

    public static void etiquetaSecundaria(JLabel etiqueta, int tamano) {
        marcar(etiqueta);
        etiqueta.setFont(new Font(FUENTE, Font.PLAIN, tamano));
        etiqueta.setForeground(EstiloModal.TEXTO_SECUNDARIO);
    }

    public static void valor(JLabel etiqueta, int tamano) {
        marcar(etiqueta);
        etiqueta.setFont(new Font(FUENTE, Font.BOLD, tamano));
        etiqueta.setForeground(EstiloModal.TEXTO);
    }

    public static void campo(javax.swing.text.JTextComponent campo, int tamano) {
        marcar(campo);
        campo.setFont(new Font(FUENTE, campo.getFont() == null ? Font.PLAIN : campo.getFont().getStyle(), tamano));
        campo.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(EstiloModal.BORDE),
                BorderFactory.createEmptyBorder(2, 8, 2, 8)));
        if (campo.isEditable() && campo.isEnabled()) {
            campo.setBackground(Color.WHITE);
        } else if (esClaro(campo.getBackground())) {
            campo.setBackground(EstiloModal.FONDO_SOLO_LECTURA);
        }
        if (esOscuroPorDefecto(campo.getForeground())) {
            campo.setForeground(EstiloModal.TEXTO);
        }
        campo.setDisabledTextColor(EstiloModal.TEXTO);
    }

    public static final javax.swing.border.Border MARGEN_CELDA = BorderFactory.createEmptyBorder(0, 8, 0, 8);

    public static Color fondoFila(int fila) {
        return fila % 2 == 0 ? FILA : FILA_ALTERNA;
    }

    public static void tabla(JScrollPane desplazamiento, JTable tabla) {
        tablaSinRenderizador(desplazamiento, tabla);
        tabla.setDefaultRenderer(Object.class, new RenderizadorCeldas());
    }

    public static void casillas(JTable tabla) {
        tabla.setDefaultRenderer(Boolean.class, new RenderizadorCasilla());
    }

    public static void tablaSinRenderizador(JScrollPane desplazamiento, JTable tabla) {
        marcar(tabla);
        marcar(desplazamiento);
        int altoFila = tabla.getRowHeight();
        EstiloModal.estilizarTabla(tabla);
        tabla.setRowHeight(Math.max(altoFila, 28));
        tabla.setShowVerticalLines(false);
        tabla.setShowHorizontalLines(true);
        tabla.setIntercellSpacing(new java.awt.Dimension(0, 1));
        tabla.setGridColor(EstiloModal.LINEA_TABLA);
        tabla.setFillsViewportHeight(true);
        tabla.setBackground(FONDO_TABLA_VACIA);
        tabla.setForeground(EstiloModal.TEXTO);

        javax.swing.table.JTableHeader encabezado = tabla.getTableHeader();
        if (encabezado != null) {
            encabezado.setDefaultRenderer(new RenderizadorEncabezado());
            encabezado.setPreferredSize(new java.awt.Dimension(encabezado.getPreferredSize().width, 32));
        }

        desplazamiento.setBorder(BorderFactory.createLineBorder(BORDE_TARJETA));
        desplazamiento.getViewport().setBackground(FONDO_TABLA_VACIA);
    }

    public static void anchoMinimoEncabezados(JTable tabla) {
        javax.swing.table.JTableHeader encabezado = tabla.getTableHeader();
        if (encabezado == null) {
            return;
        }
        javax.swing.table.TableColumnModel columnas = tabla.getColumnModel();
        for (int i = 0; i < columnas.getColumnCount(); i++) {
            javax.swing.table.TableColumn columna = columnas.getColumn(i);
            if (columna.getMaxWidth() == 0) {
                continue;
            }
            javax.swing.table.TableCellRenderer renderizador = columna.getHeaderRenderer() != null
                    ? columna.getHeaderRenderer() : encabezado.getDefaultRenderer();
            int ancho = renderizador.getTableCellRendererComponent(tabla, columna.getHeaderValue(), false, false, -1, i)
                    .getPreferredSize().width + 4;
            if (columna.getMaxWidth() < ancho) {
                columna.setMaxWidth(ancho);
            }
            columna.setMinWidth(ancho);
            if (columna.getPreferredWidth() < ancho) {
                columna.setPreferredWidth(ancho);
            }
        }
    }

    public static class RenderizadorCeldas extends javax.swing.table.DefaultTableCellRenderer {

        private static final javax.swing.border.Border MARGEN = MARGEN_CELDA;

        @Override
        public java.awt.Component getTableCellRendererComponent(JTable tabla, Object valor, boolean seleccionado,
                boolean foco, int fila, int columna) {
            JLabel celda = valor instanceof JLabel
                    ? (JLabel) valor
                    : (JLabel) super.getTableCellRendererComponent(tabla, valor, seleccionado, false, fila, columna);
            celda.setOpaque(true);
            celda.setBorder(MARGEN);
            if (seleccionado) {
                celda.setBackground(tabla.getSelectionBackground());
                celda.setForeground(tabla.getSelectionForeground());
            } else {
                celda.setBackground(fondoFila(fila));
                celda.setForeground(EstiloModal.TEXTO);
            }
            return celda;
        }
    }

    private static final class RenderizadorCasilla extends javax.swing.JCheckBox implements javax.swing.table.TableCellRenderer {

        private RenderizadorCasilla() {
            setHorizontalAlignment(SwingConstants.CENTER);
            setBorderPainted(false);
            setOpaque(true);
        }

        @Override
        public java.awt.Component getTableCellRendererComponent(JTable tabla, Object valor, boolean seleccionado,
                boolean foco, int fila, int columna) {
            setSelected(Boolean.TRUE.equals(valor));
            setBackground(seleccionado ? tabla.getSelectionBackground() : fondoFila(fila));
            return this;
        }
    }

    public static class RenderizadorEncabezado extends javax.swing.table.DefaultTableCellRenderer {

        private static final javax.swing.border.Border BORDE = BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 0, 1, new Color(70, 90, 110)),
                BorderFactory.createEmptyBorder(0, 8, 0, 8));

        @Override
        public java.awt.Component getTableCellRendererComponent(JTable tabla, Object valor, boolean seleccionado,
                boolean foco, int fila, int columna) {
            super.getTableCellRendererComponent(tabla, valor, false, false, fila, columna);
            setOpaque(true);
            setBackground(EstiloModal.ENCABEZADO);
            setForeground(Color.WHITE);
            setFont(new Font(FUENTE, Font.BOLD, 13));
            setHorizontalAlignment(SwingConstants.LEFT);
            setBorder(BORDE);
            return this;
        }
    }

    public static void boton(AbstractButton boton, IconoAccion.Tipo icono, Variante variante) {
        aplicarBoton(boton, icono, false, variante, 13, 18);
    }

    public static void botonCompacto(AbstractButton boton, IconoAccion.Tipo icono, Variante variante, int tamanoFuente) {
        aplicarBoton(boton, icono, icono == null, variante, tamanoFuente, 8);
        ocultarIconoSinEspacio(boton);
    }

    private static final String ICONO_COMPLETO = "hasnet.boton.icono";
    private static final String AJUSTE_INSTALADO = "hasnet.boton.ajusteInstalado";

    private static void ocultarIconoSinEspacio(AbstractButton boton) {
        boton.putClientProperty(ICONO_COMPLETO, boton.getIcon());
        if (!Boolean.TRUE.equals(boton.getClientProperty(AJUSTE_INSTALADO))) {
            boton.putClientProperty(AJUSTE_INSTALADO, Boolean.TRUE);
            boton.addComponentListener(new java.awt.event.ComponentAdapter() {
                @Override
                public void componentResized(java.awt.event.ComponentEvent e) {
                    ajustarIconoAlAncho(boton);
                }
            });
        }
        ajustarIconoAlAncho(boton);
    }

    private static void ajustarIconoAlAncho(AbstractButton boton) {
        Object guardado = boton.getClientProperty(ICONO_COMPLETO);
        String texto = boton.getText();
        if (!(guardado instanceof javax.swing.Icon) || texto == null || texto.trim().isEmpty()
                || texto.trim().toLowerCase().startsWith("<html") || boton.getWidth() == 0) {
            return;
        }
        javax.swing.Icon icono = (javax.swing.Icon) guardado;
        java.awt.Insets margen = boton.getInsets();
        int anchoTexto = boton.getFontMetrics(boton.getFont()).stringWidth(texto);
        int necesario = margen.left + margen.right + anchoTexto + icono.getIconWidth() + boton.getIconTextGap();
        javax.swing.Icon deseado = boton.getWidth() >= necesario ? icono : null;
        if (boton.getIcon() != deseado) {
            boton.setIcon(deseado);
        }
    }

    private static void aplicarBoton(AbstractButton boton, IconoAccion.Tipo icono, boolean conservarIcono,
            Variante variante, int tamanoFuente, int margenHorizontal) {
        if (boton instanceof JComponent) {
            marcar((JComponent) boton);
        }
        Color fondo;
        Color hover;
        Color texto;
        Color borde;
        switch (variante) {
            case DESTACADO:
                fondo = EstiloModal.ENCABEZADO;
                hover = new Color(60, 84, 107);
                texto = Color.WHITE;
                borde = EstiloModal.ENCABEZADO;
                break;
            case PELIGRO:
                fondo = new Color(253, 237, 236);
                hover = new Color(250, 219, 216);
                texto = new Color(169, 50, 38);
                borde = EstiloModal.PELIGRO;
                break;
            case PRIMARIO:
                fondo = EstiloModal.PRIMARIO;
                hover = PRIMARIO_HOVER;
                texto = Color.WHITE;
                borde = EstiloModal.PRIMARIO;
                break;
            case SECUNDARIO:
                fondo = EstiloModal.SECUNDARIO;
                hover = SECUNDARIO_HOVER;
                texto = EstiloModal.TEXTO;
                borde = EstiloModal.SECUNDARIO;
                break;
            case INFORMATIVO:
                fondo = new Color(235, 245, 251);
                hover = new Color(214, 234, 248);
                texto = new Color(31, 97, 141);
                borde = new Color(174, 214, 241);
                break;
            case SUAVE:
                fondo = TARJETA;
                hover = HOVER_SUAVE;
                texto = EstiloModal.TEXTO;
                borde = BORDE_TARJETA;
                break;
            default:
                fondo = Color.WHITE;
                hover = HOVER_SUAVE;
                texto = EstiloModal.TEXTO;
                borde = EstiloModal.BORDE;
                break;
        }

        boton.setContentAreaFilled(false);
        boton.setOpaque(true);
        boton.setBackground(fondo);
        boton.setForeground(texto);
        boton.setFont(new Font(FUENTE_TITULOS, Font.BOLD, tamanoFuente));
        boton.setFocusPainted(false);
        if (icono != null) {
            boton.setIcon(new IconoAccion(icono, texto));
        } else if (!conservarIcono) {
            boton.setIcon(null);
        }
        if ((icono != null || !conservarIcono) && Boolean.TRUE.equals(boton.getClientProperty(AJUSTE_INSTALADO))) {
            boton.putClientProperty(ICONO_COMPLETO, boton.getIcon());
        }
        boton.setIconTextGap(8);
        boton.setHorizontalAlignment(SwingConstants.CENTER);
        boton.setHorizontalTextPosition(SwingConstants.RIGHT);
        boton.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(borde),
                BorderFactory.createEmptyBorder(6, margenHorizontal, 6, margenHorizontal)));
        boton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        boton.putClientProperty(COLOR_FONDO, fondo);
        boton.putClientProperty(COLOR_HOVER, hover);
        boton.putClientProperty("hasnet.boton.borde", borde);
        instalarHover(boton);
        asegurarAltoMinimo(boton);
    }

    public static final int ALTO_MINIMO_BOTON = 38;
    public static final int ANCHO_ACCION_PRINCIPAL = 140;
    public static final int MARGEN_EXTRA_VOLVER = 50;

    public static void alinearFila(int alto, JComponent... componentes) {
        for (JComponent componente : componentes) {
            if (componente instanceof AbstractButton) {
                AbstractButton boton = (AbstractButton) componente;
                if (!estaMarcado(boton)) {
                    CatalogoAcciones.Accion accion = CatalogoAcciones.clasificar(boton);
                    botonCompacto(boton, accion == null ? null : accion.getIcono(),
                            accion == null ? Variante.CONTORNO : accion.getVariante(), 12);
                }
                fijarAltoBoton(boton, alto);
                continue;
            }
            componente.setPreferredSize(null);
            componente.setMinimumSize(null);
            java.awt.Dimension natural = componente.getPreferredSize();
            componente.setPreferredSize(new java.awt.Dimension(natural.width, alto));
            componente.setMinimumSize(new java.awt.Dimension(componente.getMinimumSize().width, alto));
            componente.setMaximumSize(new java.awt.Dimension(componente.getMaximumSize().width, alto));
        }
    }

    private static final String ALTO_BOTON = "hasnet.boton.alto";

    public static void fijarAltoBoton(AbstractButton boton, int alto) {
        boton.putClientProperty(ALTO_BOTON, alto);
        asegurarAltoMinimo(boton);
    }

    public static void asegurarAltoMinimo(AbstractButton boton) {
        boton.setPreferredSize(null);
        boton.setMinimumSize(null);
        java.awt.Dimension natural = boton.getPreferredSize();
        java.awt.Dimension minimo = boton.getMinimumSize();
        Object altoFijo = boton.getClientProperty(ALTO_BOTON);
        int alto = altoFijo instanceof Integer ? (Integer) altoFijo : Math.max(natural.height, ALTO_MINIMO_BOTON);
        boolean principal = CatalogoAcciones.esAccionPrincipal(boton);
        int ancho = principal ? Math.max(natural.width, ANCHO_ACCION_PRINCIPAL) : natural.width;
        int anchoMinimo = principal ? Math.max(minimo.width, ANCHO_ACCION_PRINCIPAL) : minimo.width;
        if (CatalogoAcciones.esAccionVolver(boton)) {
            ancho = natural.width + MARGEN_EXTRA_VOLVER;
            anchoMinimo = ancho;
        }
        boton.setPreferredSize(new java.awt.Dimension(ancho, alto));
        boton.setMinimumSize(new java.awt.Dimension(anchoMinimo, alto));
    }

    private static final String COLOR_FONDO = "hasnet.boton.fondo";
    private static final String COLOR_HOVER = "hasnet.boton.hover";
    private static final String HOVER_INSTALADO = "hasnet.boton.hoverInstalado";

    private static void instalarHover(AbstractButton boton) {
        if (Boolean.TRUE.equals(boton.getClientProperty(HOVER_INSTALADO))) {
            return;
        }
        boton.putClientProperty(HOVER_INSTALADO, Boolean.TRUE);
        boton.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseEntered(java.awt.event.MouseEvent e) {
                Object hover = boton.getClientProperty(COLOR_HOVER);
                if (boton.isEnabled() && hover instanceof Color) {
                    boton.setBackground((Color) hover);
                }
            }

            @Override
            public void mouseExited(java.awt.event.MouseEvent e) {
                Object fondo = boton.getClientProperty(COLOR_FONDO);
                if (fondo instanceof Color) {
                    boton.setBackground((Color) fondo);
                }
            }
        });
    }

    public static void botonIcono(AbstractButton boton, IconoAccion.Tipo icono, String ayuda) {
        boton(boton, icono, Variante.CONTORNO);
        boton.setText("");
        boton.setBorder(BorderFactory.createLineBorder(EstiloModal.BORDE));
        boton.setToolTipText(ayuda);
        boton.setPreferredSize(null);
        boton.setMinimumSize(null);
    }

    private static boolean esClaro(Color color) {
        return color == null || (color.getRed() > 225 && color.getGreen() > 225 && color.getBlue() > 225);
    }

    private static boolean esOscuroPorDefecto(Color color) {
        if (color == null) {
            return true;
        }
        int maximo = Math.max(color.getRed(), Math.max(color.getGreen(), color.getBlue()));
        int minimo = Math.min(color.getRed(), Math.min(color.getGreen(), color.getBlue()));
        return maximo < 80 && maximo - minimo < 20;
    }
}
