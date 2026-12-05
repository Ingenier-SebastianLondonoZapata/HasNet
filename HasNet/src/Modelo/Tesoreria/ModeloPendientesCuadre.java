package Modelo.Tesoreria;

import java.util.LinkedHashMap;
import java.util.Map;

public class ModeloPendientesCuadre {

    private final Map<String, Integer> conteos = new LinkedHashMap<>();
    private String fechaMasAntigua;

    public void agregar(String tipo, int cantidad, String fecha) {
        if (cantidad <= 0) {
            return;
        }
        conteos.put(tipo, cantidad);
        if (fecha != null && (fechaMasAntigua == null || fecha.compareTo(fechaMasAntigua) < 0)) {
            fechaMasAntigua = fecha;
        }
    }

    public boolean hayPendientes() {
        return !conteos.isEmpty();
    }

    public Map<String, Integer> getConteos() {
        return conteos;
    }

    public String getFechaMasAntigua() {
        return fechaMasAntigua;
    }
}
