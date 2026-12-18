package Vistas.Estilos.Componentes;

import Vistas.Estilos.EstiloFormulario;
import Vistas.Estilos.EstiloModal;
import java.awt.Color;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.JTextField;

public class CampoTexto extends JTextField {

    private static final String FUENTE = "Arial";

    public CampoTexto() {
        super();
        EstiloFormulario.marcar(this);
        setFont(new Font(FUENTE, Font.PLAIN, 13));
        setForeground(EstiloModal.TEXTO);
        setDisabledTextColor(EstiloModal.TEXTO);
        setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(EstiloModal.BORDE),
                BorderFactory.createEmptyBorder(2, 8, 2, 8)));
        actualizarFondo();
    }

    @Override
    public void setFont(Font fuente) {
        super.setFont(fuente == null ? null : new Font(FUENTE, fuente.getStyle(), fuente.getSize()));
    }

    @Override
    public void setText(String texto) {
        super.setText(texto);
        if (!isFocusOwner()) {
            setCaretPosition(0);
        }
    }

    @Override
    public void setEditable(boolean editable) {
        super.setEditable(editable);
        actualizarFondo();
    }

    @Override
    public void setEnabled(boolean habilitado) {
        super.setEnabled(habilitado);
        actualizarFondo();
    }

    private void actualizarFondo() {
        setBackground(isEditable() && isEnabled() ? Color.WHITE : EstiloModal.FONDO_SOLO_LECTURA);
    }
}
