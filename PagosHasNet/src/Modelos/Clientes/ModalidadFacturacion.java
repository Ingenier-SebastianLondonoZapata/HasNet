package Modelos.Clientes;

public enum ModalidadFacturacion {

    SIN_FACTURACION("Sin FE", false, false),
    PRUEBAS("Pruebas", true, true),
    PRODUCCION("Producción", true, false);

    private final String etiqueta;
    private final boolean facturaElectronica;
    private final boolean pruebas;

    ModalidadFacturacion(String etiqueta, boolean facturaElectronica, boolean pruebas) {
        this.etiqueta = etiqueta;
        this.facturaElectronica = facturaElectronica;
        this.pruebas = pruebas;
    }

    public static ModalidadFacturacion desde(boolean facturaElectronica, boolean pruebas) {
        if (!facturaElectronica) {
            return SIN_FACTURACION;
        }
        return pruebas ? PRUEBAS : PRODUCCION;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    public boolean isFacturaElectronica() {
        return facturaElectronica;
    }

    public boolean isPruebas() {
        return pruebas;
    }
}
