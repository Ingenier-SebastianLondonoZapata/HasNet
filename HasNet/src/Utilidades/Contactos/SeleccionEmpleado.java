package Utilidades.Contactos;

import java.util.Arrays;
import java.util.List;

public final class SeleccionEmpleado {

    public static final String SELECCIONE_VENDEDOR = "Seleccione un vendedor";
    public static final String SELECCIONE_TECNICO = "Seleccione un técnico";
    public static final String SELECCIONE_MECANICO = "Seleccione un mecánico";
    public static final String SELECCIONE_DOMICILIARIO = "Seleccione un domiciliario";

    private static final List<String> MARCADORES = Arrays.asList(
            SELECCIONE_VENDEDOR, SELECCIONE_TECNICO, SELECCIONE_MECANICO, SELECCIONE_DOMICILIARIO);

    private SeleccionEmpleado() {
    }

    public static boolean esMarcador(String valor) {
        return valor != null && MARCADORES.contains(valor.trim());
    }

    public static String nombre(Object seleccion) {
        if (seleccion == null) {
            return "";
        }
        String valor = seleccion.toString().trim();
        return esMarcador(valor) ? "" : valor;
    }

    public static String[] conMarcador(String marcador, Object[][] registros) {
        String[] nombres = new String[registros.length + 1];
        nombres[0] = marcador;
        for (int i = 0; i < registros.length; i++) {
            nombres[i + 1] = registros[i][0].toString();
        }
        return nombres;
    }
}
