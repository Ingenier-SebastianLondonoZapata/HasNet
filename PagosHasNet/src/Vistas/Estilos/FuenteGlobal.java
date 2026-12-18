package Vistas.Estilos;

import java.awt.Font;
import java.util.ArrayList;
import java.util.List;
import javax.swing.UIManager;
import javax.swing.plaf.FontUIResource;

public final class FuenteGlobal {

    public static final String FUENTE = "Arial";

    private FuenteGlobal() {
    }

    public static void aplicar() {
        List<Object> claves = new ArrayList<>(UIManager.getLookAndFeelDefaults().keySet());
        claves.addAll(UIManager.getDefaults().keySet());
        for (Object clave : claves) {
            Object valor = UIManager.get(clave);
            if (valor instanceof Font) {
                Font fuente = (Font) valor;
                UIManager.put(clave, new FontUIResource(FUENTE, fuente.getStyle(), fuente.getSize()));
            }
        }
    }
}
