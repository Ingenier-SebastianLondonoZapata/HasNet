package Vistas.Estilos.Componentes;

import Vistas.Estilos.CatalogoAcciones;
import Vistas.Estilos.EstiloFormulario;
import Vistas.Estilos.IconoAccion;
import java.beans.PropertyChangeEvent;
import javax.swing.ImageIcon;
import javax.swing.JButton;

public class BotonAccion extends JButton {

    public static final String AUTOMATICA = "AUTOMATICA";

    private String variante = AUTOMATICA;
    private int altoFijo;
    private boolean aplicando;

    public BotonAccion() {
        this("");
    }

    public BotonAccion(String texto) {
        super(texto);
        addPropertyChangeListener(this::alCambiarPropiedad);
        aplicarEstilo();
    }

    public String getVariante() {
        return variante;
    }

    public void setVariante(String variante) {
        this.variante = variante == null || variante.trim().isEmpty() ? AUTOMATICA : variante.trim().toUpperCase();
        aplicarEstilo();
    }

    public int getAltoFijo() {
        return altoFijo;
    }

    public void setAltoFijo(int altoFijo) {
        this.altoFijo = Math.max(0, altoFijo);
        aplicarEstilo();
    }

    private void alCambiarPropiedad(PropertyChangeEvent evento) {
        String propiedad = evento.getPropertyName();
        boolean cambioTexto = "text".equals(propiedad);
        boolean iconoExterno = "icon".equals(propiedad) && evento.getNewValue() instanceof ImageIcon;
        if (cambioTexto || iconoExterno) {
            aplicarEstilo();
        }
    }

    public final void aplicarEstilo() {
        if (aplicando) {
            return;
        }
        aplicando = true;
        try {
            CatalogoAcciones.Accion accion = CatalogoAcciones.clasificar(this);
            IconoAccion.Tipo icono = accion == null ? null : accion.getIcono();
            EstiloFormulario.botonCompacto(this, icono, resolverVariante(accion), 13);
            if (esSoloIcono()) {
                Object borde = getClientProperty("hasnet.boton.borde");
                setBorder(javax.swing.BorderFactory.createLineBorder(AUTOMATICA.equals(variante) || !(borde instanceof java.awt.Color)
                        ? Vistas.Estilos.EstiloModal.BORDE : (java.awt.Color) borde));
            }
            if (altoFijo > 0) {
                EstiloFormulario.fijarAltoBoton(this, altoFijo);
            } else if (!esSoloIcono()) {
                EstiloFormulario.asegurarAltoMinimo(this);
            } else {
                setPreferredSize(null);
                setMinimumSize(null);
            }
        } finally {
            aplicando = false;
        }
    }

    private EstiloFormulario.Variante resolverVariante(CatalogoAcciones.Accion accion) {
        if (!AUTOMATICA.equals(variante)) {
            try {
                return EstiloFormulario.Variante.valueOf(variante);
            } catch (IllegalArgumentException e) {
                return EstiloFormulario.Variante.CONTORNO;
            }
        }
        return accion == null ? EstiloFormulario.Variante.CONTORNO : accion.getVariante();
    }

    private boolean esSoloIcono() {
        return getText() == null || getText().trim().isEmpty();
    }
}
