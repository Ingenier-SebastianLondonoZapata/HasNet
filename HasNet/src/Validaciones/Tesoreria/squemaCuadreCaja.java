package Validaciones.Tesoreria;

import Controlador.Alertas.ControladorAlertas;
import java.util.ArrayList;
import java.util.List;

public class squemaCuadreCaja {

    public boolean validacionesCuadre(boolean hayMovimientos, int cantidadCongeladas, boolean esRestaurante) {

        List<Object> errores_validacion = new ArrayList<>();

        if (!hayMovimientos) {
            errores_validacion.add("No hay movimientos para cuadrar en esta fecha (facturas, abonos, planes separe, notas crédito, gastos, base o recogidas)");
        }

        if (cantidadCongeladas > 0) {
            errores_validacion.add(esRestaurante ? "¡Hay mesas sin finalizar!" : "¡Hay congeladas sin finalizar!");
        }

        if (errores_validacion.size() > 0) {
            ControladorAlertas.alertaGrandeListado("Se presentaron los siguientes errores...", errores_validacion, false);
            return false;
        }

        return true;
    }
}
