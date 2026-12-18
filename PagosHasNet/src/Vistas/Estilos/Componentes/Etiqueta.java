package Vistas.Estilos.Componentes;

import Vistas.Estilos.EstiloFormulario;
import Vistas.Estilos.EstiloModal;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Insets;
import javax.swing.JLabel;
import javax.swing.SwingUtilities;
import javax.swing.plaf.basic.BasicHTML;
import javax.swing.text.View;

public class Etiqueta extends JLabel {

    private static final String FUENTE = "Arial";
    private static final String FUENTE_TITULOS = "Arial";

    private boolean ajusteAlAncho;

    public Etiqueta() {
        super();
        EstiloFormulario.marcar(this);
        setFont(new Font(FUENTE, Font.PLAIN, 13));
        setForeground(EstiloModal.TEXTO);
    }

    @Override
    public void setFont(Font fuente) {
        if (fuente == null) {
            super.setFont(null);
            return;
        }
        String familia = fuente.isBold() ? FUENTE_TITULOS : FUENTE;
        super.setFont(new Font(familia, fuente.getStyle(), fuente.getSize()));
    }

    public boolean isAjusteAlAncho() {
        return ajusteAlAncho;
    }

    public void setAjusteAlAncho(boolean ajusteAlAncho) {
        this.ajusteAlAncho = ajusteAlAncho;
        revalidate();
    }

    @Override
    public Dimension getPreferredSize() {
        Dimension base = super.getPreferredSize();
        View vista = (View) getClientProperty(BasicHTML.propertyKey);
        if (!ajusteAlAncho || isPreferredSizeSet() || vista == null || getWidth() <= 0) {
            return base;
        }
        Insets bordes = getInsets();
        int disponible = Math.max(1, getWidth() - bordes.left - bordes.right);
        vista.setSize(disponible, 0);
        int alto = (int) Math.ceil(vista.getPreferredSpan(View.Y_AXIS));
        return new Dimension(base.width, alto + bordes.top + bordes.bottom);
    }

    @Override
    public void setBounds(int x, int y, int ancho, int alto) {
        boolean cambioAncho = ancho != getWidth();
        super.setBounds(x, y, ancho, alto);
        if (ajusteAlAncho && cambioAncho) {
            SwingUtilities.invokeLater(this::revalidate);
        }
    }
}
