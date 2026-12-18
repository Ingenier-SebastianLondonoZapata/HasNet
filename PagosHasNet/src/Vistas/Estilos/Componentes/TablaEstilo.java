package Vistas.Estilos.Componentes;

import Vistas.Estilos.EstiloFormulario;
import java.awt.Component;
import java.awt.Container;
import java.awt.Font;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.event.MouseEvent;
import javax.swing.JLabel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JViewport;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.TableCellRenderer;
import javax.swing.table.TableModel;

public class TablaEstilo extends JTable {

    private static final String FUENTE = "Arial";

    private boolean scrollHorizontalAutomatico;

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

    public boolean isScrollHorizontalAutomatico() {
        return scrollHorizontalAutomatico;
    }

    public void setScrollHorizontalAutomatico(boolean scrollHorizontalAutomatico) {
        this.scrollHorizontalAutomatico = scrollHorizontalAutomatico;
        revalidate();
    }

    @Override
    public boolean getScrollableTracksViewportWidth() {
        if (!scrollHorizontalAutomatico || getAutoResizeMode() == AUTO_RESIZE_OFF) {
            return super.getScrollableTracksViewportWidth();
        }
        Container padre = getParent();
        return !(padre instanceof JViewport) || getPreferredSize().width <= padre.getWidth();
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

    @Override
    public String getToolTipText(MouseEvent evento) {
        Point punto = evento.getPoint();
        int fila = rowAtPoint(punto);
        int columna = columnAtPoint(punto);
        if (fila < 0 || columna < 0) {
            return super.getToolTipText(evento);
        }

        Component celda = prepareRenderer(getCellRenderer(fila, columna), fila, columna);
        String texto = celda instanceof JLabel ? ((JLabel) celda).getText() : String.valueOf(getValueAt(fila, columna));
        if (texto == null || texto.trim().isEmpty() || "null".equals(texto)) {
            return super.getToolTipText(evento);
        }

        Rectangle area = getCellRect(fila, columna, false);
        if (celda.getPreferredSize().width > area.width) {
            return texto;
        }
        return super.getToolTipText(evento);
    }

    private boolean usaRenderizadorEstandar() {
        TableCellRenderer renderizador = getDefaultRenderer(Object.class);
        return renderizador == null || renderizador.getClass() == DefaultTableCellRenderer.UIResource.class
                || renderizador.getClass() == DefaultTableCellRenderer.class;
    }
}
