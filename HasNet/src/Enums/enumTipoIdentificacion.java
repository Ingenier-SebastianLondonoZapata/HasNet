package Enums;

public class enumTipoIdentificacion {

    public enum TipoIdentificacion {

        RC("Registro civil", "REGISTRO_CIVIL"),
        TI("Tarjeta de identidad", "TARJETA_IDENTIDAD"),
        CC("Cédula de ciudadanía", "CEDULA_CIUDADANIA"),
        TE("Tarjeta de extranjería", "TARJETA_EXTRANJERIA"),
        CE("Cédula de extranjería", "CEDULA_EXTRANJERIA"),
        NIT("Nit", "NIT"),
        PA("Pasaporte", "PASAPORTE"),
        DIE("Documento de identificación extranjero", "DOC_ID_EXTRANJERO"),
        PEP("Permiso especial de permanencia", "PEP"),
        PPT("Permiso por protección temporal", "PPT"),
        NIT_OTRO_PAIS("Nit de otro país", "NIT_OTRO_PAIS"),
        NUIP("Número único de identificación", "NUIP");

        String tipo;
        String descripcion;

        TipoIdentificacion(String tipo, String descripcion) {
            this.tipo = tipo;
            this.descripcion = descripcion;
        }

        public String getValue() {
            return tipo;
        }

        public String getDescripcion() {
            return descripcion;
        }
    }

    public static String obtenerTipoIdentificacion(String descripcion) {
        TipoIdentificacion tipo = buscar(descripcion);
        return tipo == null ? "" : tipo.getDescripcion();
    }

    public static boolean esNit(String descripcion) {
        TipoIdentificacion tipo = buscar(descripcion);
        return tipo == TipoIdentificacion.NIT || tipo == TipoIdentificacion.NIT_OTRO_PAIS;
    }

    private static TipoIdentificacion buscar(String descripcion) {
        if (descripcion == null) {
            return null;
        }
        for (TipoIdentificacion tipo : TipoIdentificacion.values()) {
            if (tipo.getValue().equalsIgnoreCase(descripcion.trim())) {
                return tipo;
            }
        }
        return null;
    }
}
