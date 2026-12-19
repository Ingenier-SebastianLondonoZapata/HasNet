package clases;

public final class IdentificacionEmisor {

    private static final String TIPO_NIT = "NIT";
    private static final int[] PESOS = {3, 7, 13, 17, 19, 23, 29, 37, 41, 43, 47, 53, 59, 67, 71};

    private IdentificacionEmisor() {
    }

    public static String numero(String identificacion) {
        String valor = limpiar(identificacion);
        int guion = valor.indexOf('-');
        return guion < 0 ? valor : valor.substring(0, guion);
    }

    public static String nitConDigito(String tipoIdentificacion, String identificacion) {
        String valor = limpiar(identificacion);
        String numero = numero(valor);
        if (!TIPO_NIT.equals(tipoIdentificacion) || !numero.matches("[0-9]+")) {
            return valor;
        }
        return numero + "-" + digitoVerificacion(numero);
    }

    static int digitoVerificacion(String numero) {
        int suma = 0;
        for (int i = 0; i < numero.length() && i < PESOS.length; i++) {
            suma += Character.getNumericValue(numero.charAt(numero.length() - 1 - i)) * PESOS[i];
        }
        int residuo = suma % 11;
        return residuo > 1 ? 11 - residuo : residuo;
    }

    private static String limpiar(String identificacion) {
        String valor = identificacion == null ? "" : identificacion.trim().replaceAll("[\\s.]", "");
        while (valor.endsWith("-")) {
            valor = valor.substring(0, valor.length() - 1);
        }
        return valor;
    }
}
