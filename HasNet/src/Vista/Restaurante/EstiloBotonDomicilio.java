package Vista.Restaurante;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Ellipse2D;
import java.awt.geom.RoundRectangle2D;
import javax.swing.AbstractButton;
import javax.swing.ButtonModel;
import javax.swing.JComponent;
import javax.swing.plaf.basic.BasicButtonUI;

public class EstiloBotonDomicilio extends BasicButtonUI {

    private static final Color ARRIBA = new Color(230, 126, 34);
    private static final Color ABAJO = new Color(202, 111, 30);
    private static final Color ARRIBA_RESALTADO = new Color(240, 145, 60);
    private static final Color ABAJO_RESALTADO = new Color(214, 122, 38);
    private static final Color ARRIBA_PRESIONADO = new Color(186, 98, 24);
    private static final Color ABAJO_PRESIONADO = new Color(160, 84, 20);
    private static final Color BORDE = new Color(150, 75, 15, 170);
    private static final Color TEXTO_SECUNDARIO = new Color(255, 232, 205);
    private static final String TITULO = "NUEVO DOMICILIO";
    private static final String SUBTITULO = "Clic para crear";
    private static final int ARCO = 16;

    public static void aplicar(AbstractButton boton) {
        boton.setUI(new EstiloBotonDomicilio());
        boton.setText("");
        boton.setIcon(null);
        boton.setBorder(null);
        boton.setContentAreaFilled(false);
        boton.setFocusPainted(false);
        boton.setOpaque(false);
        boton.setRolloverEnabled(true);
        boton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    @Override
    public Dimension getPreferredSize(JComponent c) {
        return new Dimension(241, 52);
    }

    @Override
    public void paint(Graphics g, JComponent c) {
        AbstractButton boton = (AbstractButton) c;
        ButtonModel modelo = boton.getModel();
        Graphics2D g2 = (Graphics2D) g.create();
        try {
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);

            int ancho = c.getWidth() - 5;
            int alto = c.getHeight() - 5;

            for (int i = 4; i >= 1; i--) {
                g2.setColor(new Color(0, 0, 0, 12 * i));
                g2.fill(new RoundRectangle2D.Float(i, i, ancho, alto, ARCO, ARCO));
            }

            Color arriba = ARRIBA;
            Color abajo = ABAJO;
            if (modelo.isPressed()) {
                arriba = ARRIBA_PRESIONADO;
                abajo = ABAJO_PRESIONADO;
            } else if (modelo.isRollover()) {
                arriba = ARRIBA_RESALTADO;
                abajo = ABAJO_RESALTADO;
            }
            g2.setPaint(new GradientPaint(0, 0, arriba, 0, alto, abajo));
            g2.fill(new RoundRectangle2D.Float(0, 0, ancho, alto, ARCO, ARCO));

            g2.setPaint(new GradientPaint(0, 0, new Color(255, 255, 255, 60), 0, alto / 2f, new Color(255, 255, 255, 0)));
            g2.fill(new RoundRectangle2D.Float(0, 0, ancho, alto / 2f, ARCO, ARCO));

            g2.setColor(BORDE);
            g2.setStroke(new BasicStroke(1.2f));
            g2.draw(new RoundRectangle2D.Float(0, 0, ancho, alto, ARCO, ARCO));

            dibujarMoto(g2, 14, alto / 2);

            g2.setColor(new Color(255, 255, 255, 60));
            g2.setStroke(new BasicStroke(1f));
            g2.drawLine(62, 9, 62, alto - 9);

            int xTexto = 74;
            g2.setColor(Color.WHITE);
            g2.setFont(new Font("Century Gothic", Font.BOLD, 15));
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(TITULO, xTexto, alto / 2 - 1);

            g2.setColor(TEXTO_SECUNDARIO);
            g2.setFont(new Font("Century Gothic", Font.PLAIN, 11));
            g2.drawString(SUBTITULO, xTexto, alto / 2 + fm.getDescent() + 10);
        } finally {
            g2.dispose();
        }
    }

    private void dibujarMoto(Graphics2D g2, int x, int centroY) {
        Color trazo = new Color(255, 255, 255, 230);
        g2.setColor(trazo);
        g2.setStroke(new BasicStroke(2.4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

        int ruedaY = centroY + 7;
        g2.draw(new Ellipse2D.Float(x, ruedaY - 6, 12, 12));
        g2.draw(new Ellipse2D.Float(x + 26, ruedaY - 6, 12, 12));

        g2.drawLine(x + 6, ruedaY, x + 14, ruedaY - 9);
        g2.drawLine(x + 14, ruedaY - 9, x + 26, ruedaY - 9);
        g2.drawLine(x + 26, ruedaY - 9, x + 32, ruedaY);
        g2.drawLine(x + 26, ruedaY - 9, x + 28, ruedaY - 18);
        g2.drawLine(x + 24, ruedaY - 18, x + 32, ruedaY - 18);

        g2.fillRoundRect(x + 2, ruedaY - 23, 13, 12, 3, 3);
        g2.setColor(ABAJO);
        g2.setStroke(new BasicStroke(1.4f));
        g2.drawLine(x + 2, ruedaY - 17, x + 15, ruedaY - 17);

        g2.setColor(new Color(255, 255, 255, 150));
        g2.setStroke(new BasicStroke(1.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.drawLine(x - 9, ruedaY - 14, x - 3, ruedaY - 14);
        g2.drawLine(x - 11, ruedaY - 8, x - 2, ruedaY - 8);
    }
}
