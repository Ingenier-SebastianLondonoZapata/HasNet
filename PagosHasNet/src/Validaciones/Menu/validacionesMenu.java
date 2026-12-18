package Validaciones.Menu;

import Controlador.Alertas.controladorAlertas;
import Modelos.Clientes.ModalidadFacturacion;
import Modelos.JSONCreacion.modeloCreacion;
import java.util.ArrayList;
import java.util.List;

public class validacionesMenu {

    private static final int LONGITUD_NOMBRE_CLIENTE = 50;

    controladorAlertas alertas = new controladorAlertas();

    public boolean validaciones(modeloCreacion modelo, String nombreCompleto, ModalidadFacturacion modalidad) {

        List<Object> errores_validacion = new ArrayList<>();

        if (vacio(modelo.getIdentificacion())) {
            errores_validacion.add("Debe ingresar la identificación");
        }

        if (vacio(modelo.getNombres())) {
            errores_validacion.add("Debe ingresar el nombre o razón social");
        }

        if (nombreCompleto.length() > LONGITUD_NOMBRE_CLIENTE) {
            errores_validacion.add("El nombre completo no puede superar " + LONGITUD_NOMBRE_CLIENTE + " caracteres");
        }

        if (vacio(modelo.getTelefono())) {
            errores_validacion.add("Debe ingresar el celular");
        }

        if (modalidad.isFacturaElectronica()) {
            validarFacturacionElectronica(modelo, modalidad, errores_validacion);
        }

        if (errores_validacion.size() > 0) {
            alertas.alertaGrandeListado("Se presentaron los siguientes errores...", errores_validacion);
            return false;
        }

        return true;
    }

    private void validarFacturacionElectronica(modeloCreacion modelo, ModalidadFacturacion modalidad, List<Object> errores_validacion) {
        if ("NATURAL".equals(modelo.getTipoPersona()) && vacio(modelo.getPrimerApellido())) {
            errores_validacion.add("Para una persona natural escriba nombre y apellido en Nombre o razón social");
        }

        if (vacio(modelo.getDireccion())) {
            errores_validacion.add("Debe ingresar la dirección");
        }

        if (vacio(modelo.getCdDaneCiudad())) {
            errores_validacion.add("Debe seleccionar la ciudad");
        }

        if (vacio(modelo.getCodigoPostal())) {
            errores_validacion.add("Debe seleccionar el código postal");
        }

        if (vacio(modelo.getCodigoCIIU())) {
            errores_validacion.add("Debe ingresar el código CIIU");
        }

        if (vacio(modelo.getEmail())) {
            errores_validacion.add("Debe ingresar el email que recibirá los errores");
        }

        if (vacio(modelo.getEmailRemitente())) {
            errores_validacion.add("Debe ingresar el email desde donde se enviarán los correos");
        }

        if (vacio(modelo.getEmailDefecto())) {
            errores_validacion.add("Debe ingresar el email por si rebota algún correo de un cliente");
        }

        if (vacio(modelo.getImagenHeaderIzquierda())) {
            errores_validacion.add("Debe ingresar el logo en base64");
        }

        if (modalidad.isPruebas() && vacio(modelo.getIdentificadorPruebasDIAN())) {
            errores_validacion.add("Debe ingresar el identificador de pruebas DIAN (set de pruebas de habilitación)");
        }
    }

    private static boolean vacio(String valor) {
        return valor == null || valor.trim().isEmpty();
    }
}
