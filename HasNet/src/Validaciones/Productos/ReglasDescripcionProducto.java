package Validaciones.Productos;

import Modelo.Productos.ModeloListaPrecio;
import Utilidades.Constantes;
import clases.Instancias;
import java.util.ArrayList;
import java.util.List;

public final class ReglasDescripcionProducto {

    private ReglasDescripcionProducto() {
    }

    public static boolean aplica() {
        Instancias instancias = Instancias.getInstancias();
        return instancias.getConfiguraciones() != null && instancias.getConfiguraciones().isFacturaElectronica();
    }

    public static boolean esCorta(String descripcion) {
        return descripcion != null && !descripcion.trim().isEmpty()
                && descripcion.trim().length() < Constantes.LONGITUD_MINIMA_DESCRIPCION_PRODUCTOS;
    }

    public static String errorDescripcion(String descripcion) {
        if (!aplica() || !esCorta(descripcion)) {
            return null;
        }
        return "La descripción '" + descripcion.trim() + "' es muy corta: para facturación electrónica debe tener al menos "
                + Constantes.LONGITUD_MINIMA_DESCRIPCION_PRODUCTOS + " caracteres";
    }

    public static List<String> erroresListas(List<ModeloListaPrecio> listas) {
        List<String> errores = new ArrayList<>();
        if (!aplica() || listas == null) {
            return errores;
        }
        for (ModeloListaPrecio lista : listas) {
            if (lista == null || lista.esVacia() || lista.getNumeroLista() <= ModeloListaPrecio.LISTA_PRINCIPAL) {
                continue;
            }
            if (esCorta(lista.getDescripcion())) {
                errores.add("La descripción de la lista " + lista.getNumeroLista() + " ('" + lista.getDescripcion().trim()
                        + "') es muy corta: para facturación electrónica debe tener al menos "
                        + Constantes.LONGITUD_MINIMA_DESCRIPCION_PRODUCTOS + " caracteres");
            }
        }
        return errores;
    }
}
