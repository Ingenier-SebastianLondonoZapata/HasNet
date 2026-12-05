package Vista.Estilos.Componentes;

import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Insets;
import java.awt.LayoutManager;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

public class PanelOpciones extends JPanel {

    private int altoCalculado = -1;

    public PanelOpciones() {
        super(new FlowLayout(FlowLayout.LEFT, 6, 4));
        setOpaque(false);
    }

    @Override
    public Dimension getPreferredSize() {
        if (isPreferredSizeSet()) {
            return super.getPreferredSize();
        }
        int ancho = anchoDisponible();
        Dimension fila = medir(Integer.MAX_VALUE);
        if (ancho <= 0) {
            return fila;
        }
        return new Dimension(fila.width, medir(ancho).height);
    }

    @Override
    public Dimension getMinimumSize() {
        if (isMinimumSizeSet()) {
            return super.getMinimumSize();
        }
        Insets bordes = getInsets();
        int hueco = huecoHorizontal();
        int ancho = 0;
        for (Component hijo : getComponents()) {
            if (hijo.isVisible()) {
                ancho = Math.max(ancho, hijo.getPreferredSize().width);
            }
        }
        return new Dimension(ancho + hueco * 2 + bordes.left + bordes.right, getPreferredSize().height);
    }

    @Override
    public void doLayout() {
        super.doLayout();
        int alto = medir(getWidth()).height;
        if (getWidth() > 0 && alto != altoCalculado) {
            altoCalculado = alto;
            SwingUtilities.invokeLater(new Runnable() {
                @Override
                public void run() {
                    Container padre = getParent();
                    revalidate();
                    if (padre != null) {
                        padre.revalidate();
                        padre.repaint();
                    }
                }
            });
        }
    }

    private int anchoDisponible() {
        return getWidth();
    }

    private int huecoHorizontal() {
        LayoutManager layout = getLayout();
        return layout instanceof FlowLayout ? ((FlowLayout) layout).getHgap() : 0;
    }

    private int huecoVertical() {
        LayoutManager layout = getLayout();
        return layout instanceof FlowLayout ? ((FlowLayout) layout).getVgap() : 0;
    }

    private Dimension medir(int anchoMaximo) {
        Insets bordes = getInsets();
        int hh = huecoHorizontal();
        int hv = huecoVertical();
        int limite = anchoMaximo == Integer.MAX_VALUE ? Integer.MAX_VALUE : anchoMaximo - bordes.left - bordes.right - hh * 2;

        int anchoTotal = 0;
        int altoTotal = 0;
        int anchoFila = 0;
        int altoFila = 0;
        for (Component hijo : getComponents()) {
            if (!hijo.isVisible()) {
                continue;
            }
            Dimension d = hijo.getPreferredSize();
            if (anchoFila > 0 && anchoFila + hh + d.width > limite) {
                anchoTotal = Math.max(anchoTotal, anchoFila);
                altoTotal += altoFila + hv;
                anchoFila = 0;
                altoFila = 0;
            }
            anchoFila += (anchoFila > 0 ? hh : 0) + d.width;
            altoFila = Math.max(altoFila, d.height);
        }
        anchoTotal = Math.max(anchoTotal, anchoFila);
        altoTotal += altoFila;
        return new Dimension(anchoTotal + hh * 2 + bordes.left + bordes.right, altoTotal + hv * 2 + bordes.top + bordes.bottom);
    }
}
