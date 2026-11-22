package Vista.Aterrizaje.Menu;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import javax.swing.Icon;

public final class IconoMenu implements Icon {

    public enum Tipo {
        VENTAS, PRODUCTOS, TERCEROS, TESORERIA, CARTERA, AGENDA, VETERINARIA, MEDICO,
        OFTALMOLOGIA, PARQUEADERO, RECORDATORIO, LABORATORIO, CONSULTAR_PRECIOS, ABRIR_CAJA
    }

    private final Tipo tipo;
    private final Color color;
    private final int tamano;

    public IconoMenu(Tipo tipo, Color color, int tamano) {
        this.tipo = tipo;
        this.color = color;
        this.tamano = tamano;
    }

    public static Tipo paraModulo(ModuloMenu modulo) {
        switch (modulo) {
            case VENTAS:
                return Tipo.VENTAS;
            case PRODUCTOS:
                return Tipo.PRODUCTOS;
            case TERCEROS:
                return Tipo.TERCEROS;
            case TESORERIA:
                return Tipo.TESORERIA;
            case CARTERA:
                return Tipo.CARTERA;
            case AGENDA:
                return Tipo.AGENDA;
            case VETERINARIA:
                return Tipo.VETERINARIA;
            case MEDICO:
                return Tipo.MEDICO;
            case OFTALMOLOGIA:
                return Tipo.OFTALMOLOGIA;
            case PARQUEADERO:
                return Tipo.PARQUEADERO;
            case RECORDATORIO:
                return Tipo.RECORDATORIO;
            default:
                return Tipo.LABORATORIO;
        }
    }

    @Override
    public int getIconWidth() {
        return tamano;
    }

    @Override
    public int getIconHeight() {
        return tamano;
    }

    @Override
    public void paintIcon(Component c, Graphics g, int x, int y) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        g2.translate(x, y);
        double escala = tamano / 24.0;
        g2.scale(escala, escala);
        g2.setColor(color);
        g2.setStroke(new BasicStroke(1.7f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        dibujar(g2);
        g2.dispose();
    }

    private void dibujar(Graphics2D g) {
        switch (tipo) {
            case VENTAS:
                g.draw(polilinea(2, 4, 5, 4, 7.5, 15, 18, 15, 20.5, 7, 6, 7));
                g.draw(circulo(9, 19, 1.6));
                g.draw(circulo(16.5, 19, 1.6));
                break;
            case PRODUCTOS:
                g.draw(poligono(12, 2.5, 20.5, 7, 12, 11.5, 3.5, 7));
                g.draw(polilinea(3.5, 7, 3.5, 16.5, 12, 21, 20.5, 16.5, 20.5, 7));
                g.draw(new Line2D.Double(12, 11.5, 12, 21));
                break;
            case TERCEROS:
                g.draw(circulo(9, 8, 3.3));
                g.draw(arcoSuperior(3, 14, 12, 12));
                g.draw(circulo(17, 9, 2.6));
                g.draw(new java.awt.geom.Arc2D.Double(12.5, 14.5, 9, 10, 0, 100, java.awt.geom.Arc2D.OPEN));
                break;
            case TESORERIA:
                g.draw(new RoundRectangle2D.Double(2.5, 6, 19, 14, 3, 3));
                g.draw(polilinea(5, 6, 16, 3, 17, 6));
                g.draw(new RoundRectangle2D.Double(14.5, 10.5, 7, 5, 2, 2));
                g.fill(circulo(17.5, 13, 0.9));
                break;
            case CARTERA:
                g.draw(new RoundRectangle2D.Double(4.5, 2.5, 15, 19, 2, 2));
                g.draw(new Line2D.Double(8, 8, 16, 8));
                g.draw(new Line2D.Double(8, 12, 16, 12));
                g.draw(new Line2D.Double(8, 16, 12.5, 16));
                break;
            case AGENDA:
                g.draw(new RoundRectangle2D.Double(3, 5, 18, 16, 2.5, 2.5));
                g.draw(new Line2D.Double(3, 10, 21, 10));
                g.draw(new Line2D.Double(8, 3, 8, 7));
                g.draw(new Line2D.Double(16, 3, 16, 7));
                g.fill(circulo(8, 14.5, 1));
                g.fill(circulo(12, 14.5, 1));
                g.fill(circulo(16, 14.5, 1));
                break;
            case VETERINARIA:
                g.draw(new Ellipse2D.Double(7, 12, 10, 8.5));
                g.draw(circulo(5.5, 9.5, 1.8));
                g.draw(circulo(9.5, 5.5, 1.8));
                g.draw(circulo(14.5, 5.5, 1.8));
                g.draw(circulo(18.5, 9.5, 1.8));
                break;
            case MEDICO:
                g.draw(poligono(9, 3, 15, 3, 15, 9, 21, 9, 21, 15, 15, 15, 15, 21, 9, 21, 9, 15, 3, 15, 3, 9, 9, 9));
                break;
            case OFTALMOLOGIA: {
                Path2D ojo = new Path2D.Double();
                ojo.moveTo(2, 12);
                ojo.quadTo(12, 2.5, 22, 12);
                ojo.quadTo(12, 21.5, 2, 12);
                g.draw(ojo);
                g.draw(circulo(12, 12, 3.2));
                break;
            }
            case PARQUEADERO:
                g.draw(new RoundRectangle2D.Double(2.5, 10.5, 19, 6.5, 3, 3));
                g.draw(polilinea(5.5, 10.5, 7.5, 6, 16.5, 6, 18.5, 10.5));
                g.draw(circulo(7.5, 17.5, 2));
                g.draw(circulo(16.5, 17.5, 2));
                break;
            case RECORDATORIO: {
                Path2D campana = new Path2D.Double();
                campana.moveTo(6, 16);
                campana.lineTo(6, 11);
                campana.curveTo(6, 7, 8.5, 5, 12, 5);
                campana.curveTo(15.5, 5, 18, 7, 18, 11);
                campana.lineTo(18, 16);
                g.draw(campana);
                g.draw(new Line2D.Double(4, 16.5, 20, 16.5));
                g.draw(new Line2D.Double(12, 2.8, 12, 5));
                g.draw(arcoInferior(10, 17.5, 4, 4));
                break;
            }
            case LABORATORIO:
                g.draw(polilinea(9.5, 3, 9.5, 9, 4, 19.5, 4.5, 21, 19.5, 21, 20, 19.5, 14.5, 9, 14.5, 3));
                g.draw(new Line2D.Double(8, 3, 16, 3));
                g.draw(new Line2D.Double(6.5, 15, 17.5, 15));
                break;
            case CONSULTAR_PRECIOS:
                g.draw(poligono(3, 12.5, 12.5, 3, 21, 3, 21, 11.5, 11.5, 21));
                g.draw(circulo(16.5, 7.5, 1.6));
                break;
            default:
                g.draw(new RoundRectangle2D.Double(2.5, 13, 19, 8, 2, 2));
                g.draw(new Line2D.Double(9, 17, 15, 17));
                g.draw(new RoundRectangle2D.Double(6, 3.5, 12, 6.5, 1.5, 1.5));
                g.draw(new Line2D.Double(12, 10, 12, 13));
                break;
        }
    }

    private static Ellipse2D circulo(double cx, double cy, double r) {
        return new Ellipse2D.Double(cx - r, cy - r, r * 2, r * 2);
    }

    private static Path2D polilinea(double... puntos) {
        Path2D ruta = new Path2D.Double();
        ruta.moveTo(puntos[0], puntos[1]);
        for (int i = 2; i < puntos.length; i += 2) {
            ruta.lineTo(puntos[i], puntos[i + 1]);
        }
        return ruta;
    }

    private static Path2D poligono(double... puntos) {
        Path2D ruta = polilinea(puntos);
        ruta.closePath();
        return ruta;
    }

    private static java.awt.geom.Arc2D arcoSuperior(double x, double y, double ancho, double alto) {
        return new java.awt.geom.Arc2D.Double(x, y, ancho, alto, 0, 180, java.awt.geom.Arc2D.OPEN);
    }

    private static java.awt.geom.Arc2D arcoInferior(double x, double y, double ancho, double alto) {
        return new java.awt.geom.Arc2D.Double(x, y, ancho, alto, 180, 180, java.awt.geom.Arc2D.OPEN);
    }
}
