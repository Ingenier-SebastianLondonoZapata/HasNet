package Vista.Ventas;

import Vista.Estilos.EstiloFormulario;
import Vista.Estilos.EstiloModal;
import clases.IconCellRenderer;
import java.awt.Color;
import java.awt.Component;
import java.util.Set;
import javax.swing.JComponent;
import javax.swing.JTable;

public class ModificarTablaVistaFactura extends IconCellRenderer {

    private static final Color VERDE_PRODUCTO_DISENADO = new Color(210, 245, 208);

    private final int columnaIdSistema;
    private final Set<String> productosDisenados;
    private final int columnaDetalle;

    public ModificarTablaVistaFactura(int columnaIdSistema, Set<String> productosDisenados, int columnaDetalle) {
        this.columnaIdSistema = columnaIdSistema;
        this.productosDisenados = productosDisenados;
        this.columnaDetalle = columnaDetalle;
    }

    @Override
    public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
        Component componente = super.getTableCellRendererComponent(table, value, isSelected, false, row, column);
        if (componente instanceof JComponent) {
            ((JComponent) componente).setBorder(EstiloFormulario.MARGEN_CELDA);
        }
        if (!isSelected) {
            componente.setBackground(esFilaDeProductoDisenado(table, row) ? VERDE_PRODUCTO_DISENADO : EstiloFormulario.fondoFila(row));
            componente.setForeground(EstiloModal.TEXTO);
        }
        if (componente instanceof JComponent) {
            ((JComponent) componente).setToolTipText(textoEmergente(table, value, column));
        }
        return componente;
    }

    private String textoEmergente(JTable table, Object value, int column) {
        if (table.convertColumnIndexToModel(column) != columnaDetalle || value == null) {
            return null;
        }
        String texto = value.toString().trim();
        if (texto.isEmpty()) {
            return null;
        }
        String seguro = texto.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\n", "<br>");
        return texto.length() > 60
                ? "<html><body style='width:300px'>" + seguro + "</body></html>"
                : "<html>" + seguro + "</html>";
    }

    private boolean esFilaDeProductoDisenado(JTable table, int row) {
        Object idSistema = table.getValueAt(row, columnaIdSistema);
        return idSistema != null && productosDisenados.contains(idSistema.toString());
    }
}
