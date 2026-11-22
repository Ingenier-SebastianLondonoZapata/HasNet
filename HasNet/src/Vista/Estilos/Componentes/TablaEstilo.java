package Vista.Estilos.Componentes;

import Vista.Estilos.EstiloFormulario;
import java.awt.Container;
import java.awt.Font;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JViewport;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.TableCellRenderer;
import javax.swing.table.TableModel;

public class TablaEstilo extends JTable {

    private static final String FUENTE = "Arial";

    public TablaEstilo() {
        super();
        setFont(new Font(FUENTE, Font.PLAIN, 14));
    }

    public TablaEstilo(TableModel modelo) {
        super(modelo);
        setFont(new Font(FUENTE, Font.PLAIN, 14));
    }

    @Override
    public void setFont(Font fuente) {
        super.setFont(fuente == null ? null : new Font(FUENTE, fuente.getStyle(), fuente.getSize()));
    }

    @Override
    public void addNotify() {
        super.addNotify();
        if (EstiloFormulario.estaMarcado(this)) {
            return;
        }
        Container padre = getParent();
        if (padre instanceof JViewport && padre.getParent() instanceof JScrollPane) {
            JScrollPane desplazamiento = (JScrollPane) padre.getParent();
            TableCellRenderer actual = getDefaultRenderer(Object.class);
            boolean renderizadorEstandar = usaRenderizadorEstandar();
            EstiloFormulario.tablaSinRenderizador(desplazamiento, this);
            if (actual instanceof EstiloFormulario.RenderizadorCeldas) {
                return;
            }
            if (renderizadorEstandar) {
                setDefaultRenderer(Object.class, new EstiloFormulario.RenderizadorCeldas());
            } else {
                setBackground(EstiloFormulario.FILA);
                setFillsViewportHeight(false);
            }
        }
    }

    private boolean usaRenderizadorEstandar() {
        TableCellRenderer renderizador = getDefaultRenderer(Object.class);
        return renderizador == null || renderizador.getClass() == DefaultTableCellRenderer.UIResource.class
                || renderizador.getClass() == DefaultTableCellRenderer.class;
    }
}
