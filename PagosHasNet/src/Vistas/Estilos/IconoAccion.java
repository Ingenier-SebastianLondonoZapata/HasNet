package Vistas.Estilos;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Path2D;
import javax.swing.Icon;

public final class IconoAccion implements Icon {

    public enum Tipo {
        DESCARGAR, IMPORTAR, DOCUMENTO, GUARDAR, LIMPIAR, BUSCAR, AGREGAR, IMPRIMIR, EDITAR, LISTA, BLOQUEAR,
        IMAGEN, PRESENTACIONES, ANTERIOR, SIGUIENTE, AYUDA
    }

    private static final int TAMANO = 16;

    private final Tipo tipo;
    private final Color color;

    public IconoAccion(Tipo tipo, Color color) {
        this.tipo = tipo;
        this.color = color;
    }

    @Override
    public void paintIcon(Component c, Graphics g, int x, int y) {
        Graphics2D g2 = (Graphics2D) g.create();
        try {
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(c != null && !c.isEnabled() ? EstiloModal.TEXTO_SECUNDARIO : color);
            g2.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.translate(x, y);

            switch (tipo) {
                case DESCARGAR:
                    bandeja(g2);
                    g2.drawLine(8, 2, 8, 10);
                    flecha(g2, 8, 10, true);
                    break;
                case IMPORTAR:
                    bandeja(g2);
                    g2.drawLine(8, 3, 8, 11);
                    flecha(g2, 8, 3, false);
                    break;
                case GUARDAR:
                    Path2D.Float marca = new Path2D.Float();
                    marca.moveTo(2.5f, 8.5f);
                    marca.lineTo(6.5f, 12.5f);
                    marca.lineTo(13.5f, 4f);
                    g2.draw(marca);
                    break;
                case LIMPIAR:
                    g2.drawLine(2, 4, 14, 4);
                    g2.drawLine(6, 4, 6, 2);
                    g2.drawLine(6, 2, 10, 2);
                    g2.drawLine(10, 2, 10, 4);
                    Path2D.Float caneca = new Path2D.Float();
                    caneca.moveTo(3.5f, 4);
                    caneca.lineTo(4.5f, 14.5f);
                    caneca.lineTo(11.5f, 14.5f);
                    caneca.lineTo(12.5f, 4);
                    g2.draw(caneca);
                    g2.drawLine(8, 7, 8, 12);
                    break;
                case BUSCAR:
                    g2.drawOval(2, 2, 9, 9);
                    g2.drawLine(10, 10, 14, 14);
                    break;
                case AGREGAR:
                    g2.drawLine(8, 2, 8, 14);
                    g2.drawLine(2, 8, 14, 8);
                    break;
                case IMPRIMIR:
                    g2.drawRect(4, 2, 8, 4);
                    g2.drawRoundRect(1, 6, 14, 6, 2, 2);
                    g2.drawRect(4, 10, 8, 4);
                    break;
                case LISTA:
                    for (int fila = 3; fila <= 13; fila += 5) {
                        g2.drawLine(2, fila, 3, fila);
                        g2.drawLine(6, fila, 14, fila);
                    }
                    break;
                case BLOQUEAR:
                    g2.drawOval(2, 2, 12, 12);
                    g2.drawLine(4, 12, 12, 4);
                    break;
                case EDITAR:
                    Path2D.Float lapiz = new Path2D.Float();
                    lapiz.moveTo(2.5f, 13.5f);
                    lapiz.lineTo(3.5f, 10f);
                    lapiz.lineTo(11f, 2.5f);
                    lapiz.lineTo(13.5f, 5f);
                    lapiz.lineTo(6f, 12.5f);
                    lapiz.closePath();
                    g2.draw(lapiz);
                    break;
                case IMAGEN:
                    g2.drawRoundRect(1, 2, 14, 12, 3, 3);
                    g2.drawOval(9, 4, 3, 3);
                    Path2D.Float montana = new Path2D.Float();
                    montana.moveTo(1.5f, 12.5f);
                    montana.lineTo(6f, 8f);
                    montana.lineTo(9f, 11f);
                    montana.lineTo(11f, 9f);
                    montana.lineTo(14.5f, 12.5f);
                    g2.draw(montana);
                    break;
                case PRESENTACIONES:
                    Path2D.Float capa = new Path2D.Float();
                    capa.moveTo(8, 1.5f);
                    capa.lineTo(14.5f, 5);
                    capa.lineTo(8, 8.5f);
                    capa.lineTo(1.5f, 5);
                    capa.closePath();
                    g2.draw(capa);
                    Path2D.Float capas = new Path2D.Float();
                    capas.moveTo(1.5f, 8.5f);
                    capas.lineTo(8, 12f);
                    capas.lineTo(14.5f, 8.5f);
                    capas.moveTo(1.5f, 11.5f);
                    capas.lineTo(8, 15f);
                    capas.lineTo(14.5f, 11.5f);
                    g2.draw(capas);
                    break;
                case ANTERIOR:
                    g2.drawPolyline(new int[]{10, 5, 10}, new int[]{3, 8, 13}, 3);
                    break;
                case SIGUIENTE:
                    g2.drawPolyline(new int[]{6, 11, 6}, new int[]{3, 8, 13}, 3);
                    break;
                case AYUDA:
                    g2.fillOval(1, 1, 14, 14);
                    g2.setColor(java.awt.Color.WHITE);
                    g2.setStroke(new BasicStroke(1.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                    g2.drawArc(5, 3, 6, 6, 160, -250);
                    g2.drawLine(8, 9, 8, 10);
                    g2.fillOval(7, 11, 2, 2);
                    break;
                default:
                    documento(g2);
                    break;
            }
        } finally {
            g2.dispose();
        }
    }

    private void bandeja(Graphics2D g2) {
        Path2D.Float bandeja = new Path2D.Float();
        bandeja.moveTo(2, 10);
        bandeja.lineTo(2, 14);
        bandeja.lineTo(14, 14);
        bandeja.lineTo(14, 10);
        g2.draw(bandeja);
    }

    private void flecha(Graphics2D g2, int x, int y, boolean haciaAbajo) {
        int direccion = haciaAbajo ? -1 : 1;
        g2.drawLine(x, y, x - 3, y + 3 * direccion);
        g2.drawLine(x, y, x + 3, y + 3 * direccion);
    }

    private void documento(Graphics2D g2) {
        Path2D.Float hoja = new Path2D.Float();
        hoja.moveTo(3, 1.5f);
        hoja.lineTo(10, 1.5f);
        hoja.lineTo(13, 4.5f);
        hoja.lineTo(13, 14.5f);
        hoja.lineTo(3, 14.5f);
        hoja.closePath();
        g2.draw(hoja);
        g2.drawLine(6, 8, 10, 8);
        g2.drawLine(6, 11, 10, 11);
    }

    @Override
    public int getIconWidth() {
        return TAMANO;
    }

    @Override
    public int getIconHeight() {
        return TAMANO;
    }
}
