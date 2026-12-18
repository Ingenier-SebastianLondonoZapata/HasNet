package Vistas.Estilos.Componentes;

import Vistas.Estilos.EstiloFormulario;
import Vistas.Estilos.EstiloModal;
import java.awt.Color;
import java.awt.Font;
import javax.swing.JComboBox;

@SuppressWarnings("rawtypes")
public class CampoLista extends JComboBox {

    private static final String FUENTE = "Arial";

    public CampoLista() {
        super();
        EstiloFormulario.marcar(this);
        setFont(new Font(FUENTE, Font.PLAIN, 13));
        setForeground(EstiloModal.TEXTO);
        setBackground(Color.WHITE);
    }

    @Override
    public void setFont(Font fuente) {
        super.setFont(fuente == null ? null : new Font(FUENTE, fuente.getStyle(), fuente.getSize()));
    }
}
