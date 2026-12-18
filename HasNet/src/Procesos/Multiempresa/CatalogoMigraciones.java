package Procesos.Multiempresa;

import java.util.Collections;
import java.util.List;

public final class CatalogoMigraciones {

    private static final List<Migracion> MIGRACIONES = Collections.emptyList();

    private CatalogoMigraciones() {
    }

    public static List<Migracion> todas() {
        return MIGRACIONES;
    }
}
