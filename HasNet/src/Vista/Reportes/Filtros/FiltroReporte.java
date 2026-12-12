package Vista.Reportes.Filtros;

import Modelo.Reportes.OpcionFiltro;
import Modelo.Reportes.SeleccionReporte;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.function.Supplier;
import javax.swing.JComponent;

public abstract class FiltroReporte {

    private final String id;
    private final String etiqueta;
    private BooleanSupplier visible = () -> true;
    private Supplier<List<OpcionFiltro>> valoresSiOculto = Collections::emptyList;
    private String dependeDe;
    private List<String> valoresActivadores = Collections.emptyList();
    private boolean activo = true;
    private final List<Runnable> cambios = new ArrayList<>();

    protected FiltroReporte(String id, String etiqueta) {
        this.id = id;
        this.etiqueta = etiqueta;
    }

    public String getId() {
        return id;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    public FiltroReporte visibleSi(BooleanSupplier condicion) {
        this.visible = condicion;
        return this;
    }

    public FiltroReporte siOculto(Supplier<List<OpcionFiltro>> valores) {
        this.valoresSiOculto = valores;
        return this;
    }

    public boolean esVisible() {
        return visible.getAsBoolean();
    }

    public FiltroReporte visibleCuando(String idFiltro, String... valores) {
        this.dependeDe = idFiltro;
        this.valoresActivadores = Arrays.asList(valores);
        return this;
    }

    public String getDependeDe() {
        return dependeDe;
    }

    public boolean activaCon(String valor) {
        return valoresActivadores.contains(valor);
    }

    public boolean isActivo() {
        return activo;
    }

    public void setActivo(boolean activo) {
        this.activo = activo;
    }

    public String valorActual() {
        return null;
    }

    public void alCambiar(Runnable accion) {
        cambios.add(accion);
    }

    protected void notificarCambio() {
        for (Runnable accion : cambios) {
            accion.run();
        }
    }

    public abstract JComponent crearComponente();

    public String validar() {
        return null;
    }

    public void aplicar(SeleccionReporte seleccion) {
        if (esVisible() && activo) {
            aplicarVisible(seleccion);
        } else {
            seleccion.agregar(id, etiqueta, valoresSiOculto.get());
        }
    }

    protected abstract void aplicarVisible(SeleccionReporte seleccion);
}
