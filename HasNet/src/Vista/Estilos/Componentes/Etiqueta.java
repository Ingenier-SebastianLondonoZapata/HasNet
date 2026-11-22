package Vista.Estilos.Componentes;

import Vista.Estilos.EstiloFormulario;
import Vista.Estilos.EstiloModal;
import java.awt.Font;
import javax.swing.JLabel;

public class Etiqueta extends JLabel {

    private static final String FUENTE = "Arial";
    private static final String FUENTE_TITULOS = "Century Gothic";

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
}
