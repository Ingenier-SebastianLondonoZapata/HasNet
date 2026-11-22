package Vista.Estilos.Componentes;

import Vista.Estilos.EstiloFormulario;
import Vista.Estilos.EstiloModal;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.JPanel;
import javax.swing.border.Border;
import javax.swing.border.TitledBorder;

public class PanelTarjeta extends JPanel {

    private String titulo = "";

    public PanelTarjeta() {
        super();
        EstiloFormulario.marcar(this);
        setOpaque(true);
        setBackground(EstiloFormulario.TARJETA);
        actualizarBorde();
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo == null ? "" : titulo;
        actualizarBorde();
    }

    private void actualizarBorde() {
        Border linea = BorderFactory.createLineBorder(EstiloFormulario.BORDE_TARJETA);
        if (titulo.trim().isEmpty()) {
            setBorder(BorderFactory.createCompoundBorder(linea, BorderFactory.createEmptyBorder(2, 4, 2, 4)));
            return;
        }
        TitledBorder conTitulo = BorderFactory.createTitledBorder(linea, titulo);
        conTitulo.setTitleColor(EstiloModal.TEXTO_SECUNDARIO);
        conTitulo.setTitleFont(new Font("Century Gothic", Font.BOLD, 13));
        setBorder(conTitulo);
    }
}
