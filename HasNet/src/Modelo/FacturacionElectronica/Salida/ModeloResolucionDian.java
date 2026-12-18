package Modelo.FacturacionElectronica.Salida;

import org.json.JSONObject;

public class ModeloResolucionDian {

    private final String prefijo;
    private final String resolucion;
    private final String fechaResolucion;
    private final String fechaExpedicion;
    private final String fechaVencimiento;
    private final String numeracionInicio;
    private final String numeracionFin;
    private final String contingencia;

    public ModeloResolucionDian(JSONObject datos) {
        prefijo = datos.optString("dsPrefijo", "").trim();
        resolucion = datos.optString("resolucionDian", "").trim();
        fechaResolucion = datos.optString("feResolucion", "").trim();
        fechaExpedicion = datos.optString("feExpedicion", "").trim();
        fechaVencimiento = datos.optString("feVencimiento", "").trim();
        numeracionInicio = datos.optString("nmInicio", "").trim();
        numeracionFin = datos.optString("nmFin", "").trim();
        contingencia = datos.optString("snContingencia", "").trim();
    }

    public String getPrefijo() {
        return prefijo;
    }

    public String getResolucion() {
        return resolucion;
    }

    public String getFechaResolucion() {
        return fechaResolucion;
    }

    public String getFechaExpedicion() {
        return fechaExpedicion;
    }

    public String getFechaVencimiento() {
        return fechaVencimiento;
    }

    public String getNumeracionInicio() {
        return numeracionInicio;
    }

    public String getNumeracionFin() {
        return numeracionFin;
    }

    public boolean isContingencia() {
        return "S".equalsIgnoreCase(contingencia);
    }
}
