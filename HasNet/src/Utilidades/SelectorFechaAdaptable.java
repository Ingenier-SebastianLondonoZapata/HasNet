package Utilidades;

import com.toedter.calendar.JDateChooser;
import java.awt.Dimension;
import java.awt.GraphicsConfiguration;
import java.awt.Insets;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.Toolkit;
import java.awt.event.ActionEvent;

public class SelectorFechaAdaptable extends JDateChooser {

    @Override
    public void actionPerformed(ActionEvent e) {
        super.actionPerformed(e);
        if (popup == null || !popup.isShowing() || !calendarButton.isShowing()) {
            return;
        }

        Rectangle area = areaVisible();
        Dimension tamano = popup.getPreferredSize();
        Point boton = calendarButton.getLocationOnScreen();

        int x = boton.x + calendarButton.getWidth() - tamano.width;
        int y = boton.y + calendarButton.getHeight();

        if (y + tamano.height > area.y + area.height) {
            y = boton.y - tamano.height;
        }

        x = Math.max(area.x, Math.min(x, area.x + area.width - tamano.width));
        y = Math.max(area.y, Math.min(y, area.y + area.height - tamano.height));

        popup.setLocation(x, y);
    }

    private Rectangle areaVisible() {
        GraphicsConfiguration configuracion = calendarButton.getGraphicsConfiguration();
        Rectangle pantalla = configuracion.getBounds();
        Insets bordes = Toolkit.getDefaultToolkit().getScreenInsets(configuracion);
        return new Rectangle(
                pantalla.x + bordes.left,
                pantalla.y + bordes.top,
                pantalla.width - bordes.left - bordes.right,
                pantalla.height - bordes.top - bordes.bottom);
    }
}
