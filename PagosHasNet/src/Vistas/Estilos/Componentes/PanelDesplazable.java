package Vistas.Estilos.Componentes;

import java.awt.Container;
import java.awt.Dimension;
import java.awt.Rectangle;
import javax.swing.JPanel;
import javax.swing.JViewport;
import javax.swing.Scrollable;

public class PanelDesplazable extends JPanel implements Scrollable {

    private static final int INCREMENTO = 24;

    @Override
    public Dimension getPreferredScrollableViewportSize() {
        return getPreferredSize();
    }

    @Override
    public int getScrollableUnitIncrement(Rectangle visible, int orientacion, int direccion) {
        return INCREMENTO;
    }

    @Override
    public int getScrollableBlockIncrement(Rectangle visible, int orientacion, int direccion) {
        return Math.max(INCREMENTO, visible.height - INCREMENTO);
    }

    @Override
    public boolean getScrollableTracksViewportWidth() {
        Container padre = getParent();
        return padre instanceof JViewport && padre.getWidth() >= getMinimumSize().width;
    }

    @Override
    public boolean getScrollableTracksViewportHeight() {
        Container padre = getParent();
        return padre instanceof JViewport && padre.getHeight() >= getPreferredSize().height;
    }
}
