package Enums;

public enum ConceptoNotaCredito {

    DEVOLUCION_BIENES("Devolución de parte de los bienes; no aceptación de partes del servicio"),
    ANULACION_FACTURA("Anulación de factura electrónica"),
    REBAJA_APLICADA("Rebaja total aplicada"),
    DESCUENTO_APLICADO("Descuento total aplicado"),
    RESCISION("Rescisión: nulidad por falta de requisitos"),
    OTROS("Otros");

    private final String descripcion;

    ConceptoNotaCredito(String descripcion) {
        this.descripcion = descripcion;
    }

    public String getCodigo() {
        return name();
    }

    public String getDescripcion() {
        return descripcion;
    }

    public static String codigoDeDescripcion(Object descripcion) {
        for (ConceptoNotaCredito concepto : values()) {
            if (concepto.descripcion.equals(descripcion)) {
                return concepto.getCodigo();
            }
        }
        return "";
    }
}
