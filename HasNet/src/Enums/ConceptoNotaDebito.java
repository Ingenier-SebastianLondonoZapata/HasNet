package Enums;

public enum ConceptoNotaDebito {

    INTERESES("Intereses"),
    GASTOS_COBRAR("Gastos por cobrar"),
    CAMBIO_VALOR("Cambio del valor"),
    OTROS("Otros");

    private final String descripcion;

    ConceptoNotaDebito(String descripcion) {
        this.descripcion = descripcion;
    }

    public String getCodigo() {
        return name();
    }

    public String getDescripcion() {
        return descripcion;
    }

    public static String codigoDeDescripcion(Object descripcion) {
        for (ConceptoNotaDebito concepto : values()) {
            if (concepto.descripcion.equals(descripcion)) {
                return concepto.getCodigo();
            }
        }
        return "";
    }
}
