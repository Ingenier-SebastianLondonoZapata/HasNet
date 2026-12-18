package Vistas.Estilos;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;
import javax.swing.AbstractButton;
import javax.swing.Icon;
import javax.swing.ImageIcon;

public final class CatalogoAcciones {

    public static final class Accion {

        private final IconoAccion.Tipo icono;
        private final EstiloFormulario.Variante variante;

        private Accion(IconoAccion.Tipo icono, EstiloFormulario.Variante variante) {
            this.icono = icono;
            this.variante = variante;
        }

        public IconoAccion.Tipo getIcono() {
            return icono;
        }

        public EstiloFormulario.Variante getVariante() {
            return variante;
        }
    }

    private static final class Regla {

        private final Pattern patron;
        private final Accion accion;

        private Regla(String palabras, IconoAccion.Tipo icono, EstiloFormulario.Variante variante) {
            this.patron = Pattern.compile("\\b(" + palabras + ")");
            this.accion = new Accion(icono, variante);
        }
    }

    private static final List<Regla> REGLAS_TEXTO = construirReglasTexto();
    private static final List<Regla> REGLAS_ICONO = construirReglasIcono();

    private CatalogoAcciones() {
    }

    private static List<Regla> construirReglasTexto() {
        List<Regla> reglas = new ArrayList<>();
        reglas.add(new Regla("NO\\s+\\w", null, EstiloFormulario.Variante.SECUNDARIO));
        reglas.add(new Regla("ANULAR|ELIMINAR|BORRAR|QUITAR|REMOVER", IconoAccion.Tipo.LIMPIAR, EstiloFormulario.Variante.PELIGRO));
        reglas.add(new Regla("INACTIVAR|DESACTIVAR|BLOQUEAR", IconoAccion.Tipo.BLOQUEAR, EstiloFormulario.Variante.PELIGRO));
        reglas.add(new Regla("ACTIVAR|HABILITAR|DESBLOQUEAR", IconoAccion.Tipo.GUARDAR, EstiloFormulario.Variante.PRIMARIO));
        reglas.add(new Regla("REIMPRIMIR|IMPRIMIR", IconoAccion.Tipo.IMPRIMIR, EstiloFormulario.Variante.CONTORNO));
        reglas.add(new Regla("MODIFICAR|EDITAR|ACTUALIZAR", IconoAccion.Tipo.EDITAR, EstiloFormulario.Variante.CONTORNO));
        reglas.add(new Regla("CARGAR PLANTILLA|IMPORTAR", IconoAccion.Tipo.IMPORTAR, EstiloFormulario.Variante.DESTACADO));
        reglas.add(new Regla("PLANTILLA|EXPORTAR|EXCEL|DESCARGAR|PDF", IconoAccion.Tipo.DESCARGAR, EstiloFormulario.Variante.CONTORNO));
        reglas.add(new Regla("SUBIR|RELACIONAR|CARGAR IMAGEN", IconoAccion.Tipo.IMPORTAR, EstiloFormulario.Variante.CONTORNO));
        reglas.add(new Regla("GUARDAR|FACTURAR|GENERAR|REGISTRAR|CREAR|ACEPTAR|CONFIRMAR|PAGAR|ABONAR|PROCESAR|FINALIZAR|APLICAR|PASAR A|SELECCIONAR|OK\\b",
                IconoAccion.Tipo.GUARDAR, EstiloFormulario.Variante.PRIMARIO));
        reglas.add(new Regla("NUEVO\\s+\\w", IconoAccion.Tipo.AGREGAR, EstiloFormulario.Variante.CONTORNO));
        reglas.add(new Regla("LIMPIAR|NUEVO", IconoAccion.Tipo.LIMPIAR, EstiloFormulario.Variante.SECUNDARIO));
        reglas.add(new Regla("LISTADO|LISTA\\b|HISTORIAL", IconoAccion.Tipo.LISTA, EstiloFormulario.Variante.CONTORNO));
        reglas.add(new Regla("BUSCAR|CONSULTAR|FILTRAR", IconoAccion.Tipo.BUSCAR, EstiloFormulario.Variante.CONTORNO));
        reglas.add(new Regla("INFORMACION|DETALLE|REPORTE|CERTIFICADO|ESTADO (DE )?CUENTA|MERCANTIL|VER\\b", IconoAccion.Tipo.DOCUMENTO, EstiloFormulario.Variante.CONTORNO));
        reglas.add(new Regla("AGREGAR|ANADIR", IconoAccion.Tipo.AGREGAR, EstiloFormulario.Variante.CONTORNO));
        reglas.add(new Regla("REGRESAR|VOLVER", IconoAccion.Tipo.ANTERIOR, EstiloFormulario.Variante.SECUNDARIO));
        reglas.add(new Regla("CANCELAR|CERRAR|SALIR", null, EstiloFormulario.Variante.SECUNDARIO));
        return Collections.unmodifiableList(reglas);
    }

    private static List<Regla> construirReglasIcono() {
        List<Regla> reglas = new ArrayList<>();
        reglas.add(new Regla("ELIMINAR|BORRAR|CANCELAR", IconoAccion.Tipo.LIMPIAR, EstiloFormulario.Variante.PELIGRO));
        reglas.add(new Regla("BUSCAR|LUPA", IconoAccion.Tipo.BUSCAR, EstiloFormulario.Variante.CONTORNO));
        reglas.add(new Regla("GUARDAR", IconoAccion.Tipo.GUARDAR, EstiloFormulario.Variante.PRIMARIO));
        reglas.add(new Regla("LIMPIAR", IconoAccion.Tipo.LIMPIAR, EstiloFormulario.Variante.SECUNDARIO));
        reglas.add(new Regla("IMPRIMIR|IMPRESORA", IconoAccion.Tipo.IMPRIMIR, EstiloFormulario.Variante.CONTORNO));
        reglas.add(new Regla("ACTUALIZAR|EDITAR|MODIFICAR", IconoAccion.Tipo.EDITAR, EstiloFormulario.Variante.CONTORNO));
        reglas.add(new Regla("EXCEL|EXPORTAR|DESCARGAR", IconoAccion.Tipo.DESCARGAR, EstiloFormulario.Variante.CONTORNO));
        reglas.add(new Regla("SUMA|AGREGAR|MAS", IconoAccion.Tipo.AGREGAR, EstiloFormulario.Variante.CONTORNO));
        return Collections.unmodifiableList(reglas);
    }

    private static final Pattern ACCION_PRINCIPAL = Pattern.compile(
            "(NUEVO|LIMPIAR|GUARDAR|FACTURAR|MODIFICAR|ACTUALIZAR|LISTADO|INACTIVAR|ACTIVAR|ANULAR|ELIMINAR|REIMPRIMIR|IMPRIMIR|SELECCIONAR|REGISTRAR|ACEPTAR|CANCELAR)");

    private static final Pattern ACCION_VOLVER = Pattern.compile("(VOLVER|REGRESAR)");

    public static boolean esAccionVolver(AbstractButton boton) {
        return ACCION_VOLVER.matcher(normalizar(boton.getText())).matches();
    }

    public static boolean esAccionPrincipal(AbstractButton boton) {
        return ACCION_PRINCIPAL.matcher(normalizar(boton.getText())).matches();
    }

    public static Accion clasificar(AbstractButton boton) {
        String texto = normalizar(boton.getText());
        if (!texto.isEmpty()) {
            return buscar(REGLAS_TEXTO, texto);
        }
        return buscar(REGLAS_ICONO, normalizar(nombreIcono(boton.getIcon())));
    }

    private static Accion buscar(List<Regla> reglas, String texto) {
        if (texto.isEmpty()) {
            return null;
        }
        for (Regla regla : reglas) {
            if (regla.patron.matcher(texto).find()) {
                return regla.accion;
            }
        }
        return null;
    }

    private static String nombreIcono(Icon icono) {
        if (!(icono instanceof ImageIcon) || ((ImageIcon) icono).getDescription() == null) {
            return "";
        }
        String descripcion = ((ImageIcon) icono).getDescription();
        String archivo = descripcion.substring(descripcion.lastIndexOf('/') + 1);
        return archivo.replaceAll("[^A-Za-z]+", " ");
    }

    static String normalizar(String texto) {
        if (texto == null) {
            return "";
        }
        String sinHtml = texto.replaceAll("<[^>]*>", " ");
        String sinTildes = Normalizer.normalize(sinHtml, Normalizer.Form.NFD).replaceAll("\\p{M}", "");
        return sinTildes.toUpperCase(Locale.ROOT).trim();
    }
}
