package Utilidades;

import Controlador.Alertas.ControladorAlertas;
import Enums.enumTipoIdentificacion;
import Enums.enumTipoPersona;
import Modelo.DocumentosElectronicos.DatosClienteAsignable;
import Modelo.Contactos.ModeloContacto;
import clases.Instancias;
import javax.swing.JTable;

public class DocumentosElectronicos {

    private static final String PAIS_PREDETERMINADO = "Colombia";

    private final Instancias instancias = Instancias.getInstancias();

    public boolean construirDatosCliente(DatosClienteAsignable documento, ModeloContacto datosCliente) {
        String tipoIdentificacion = enumTipoIdentificacion.obtenerTipoIdentificacion(datosCliente.getTipo());
        if (tipoIdentificacion.isEmpty()) {
            ControladorAlertas.alertFail("El tipo de identificación del cliente (" + datosCliente.getTipo()
                    + ") no es válido para documentos electrónicos, modifíquelo en Contactos");
            return false;
        }

        documento.setEmailCliente(datosCliente.getEmail());
        documento.setTipoIdentificacionCliente(tipoIdentificacion);
        String[] identificacion = separarIdentificacion(datosCliente.getId());
        documento.setIdentificacionCliente(identificacion[0]);
        documento.setDigitoVerificacionCliente(identificacion[1]);
        documento.setCodigoPostalCliente(datosCliente.getCodigoPostal());
        documento.setTipoPersonaCliente(enumTipoPersona.obtenerTipoPersona(datosCliente.getNaturaleza()));
        documento.setRegimenCliente(Constantes.obtenerRegimen(datosCliente.isResponsableIva()));

        if (enumTipoIdentificacion.esNit(datosCliente.getTipo())) {
            documento.setNombresCliente(datosCliente.getNombre());
            documento.setPrimerApellido(datosCliente.getNombre());
        } else {
            documento.setNombresCliente(datosCliente.getpNombre());
            documento.setSegundoNombre(datosCliente.getsNombre());
            documento.setPrimerApellido(datosCliente.getpApellido());
            documento.setSegundoApellido(datosCliente.getsApellido());
        }

        documento.setDireccionCliente(datosCliente.getDireccion());
        documento.setClienteResponsable(datosCliente.isResponsableIva());
        documento.setTelefonoCliente(datosCliente.getTelefono());

        Object[][] datosDepartamentoYCiudad = instancias.getSql().getCodigoLugar(datosCliente.getDepartamento(), datosCliente.getCiudad());
        if (null != datosDepartamentoYCiudad[0][1]) {
            String cdDaneCiudad = datosDepartamentoYCiudad[0][1].toString();
            documento.setCdDaneCiudad(cdDaneCiudad.substring(2, cdDaneCiudad.length()));
            documento.setDsNombreCiudad(datosCliente.getCiudad());
            documento.setCdDaneDepartamento(datosDepartamentoYCiudad[0][0].toString());
            documento.setDsNombreDepartamento(datosCliente.getDepartamento());
            documento.setCdIsoPais("CO");
            documento.setDsNombrePais(nombrePais(datosCliente.getPais()));
        } else {
            ControladorAlertas.alertFail("Revisar la ciudad y departamento del cliente");
            return false;
        }

        documento.setResponsabilidadesFiscales(DatosMaestra.getResponsabilidadesFiscales());
        documento.setMoneda("COP");

        return true;
    }

    public static String nombrePais(String pais) {
        return pais == null || pais.trim().isEmpty() ? PAIS_PREDETERMINADO : pais.trim();
    }

    public static String[] separarIdentificacion(String id) {
        String valor = id == null ? "" : id.trim();
        int guion = valor.indexOf('-');
        String numero = (guion >= 0 ? valor.substring(0, guion) : valor).replaceAll("[\\s.]", "");
        String digito = guion >= 0 ? valor.substring(guion + 1).trim() : "";
        if (numero.matches("[0-9]+")) {
            digito = String.valueOf(digitoVerificacion(numero));
        }
        return new String[]{numero, digito};
    }

    static int digitoVerificacion(String numero) {
        int[] pesos = {3, 7, 13, 17, 19, 23, 29, 37, 41, 43, 47, 53, 59, 67, 71};
        int suma = 0;
        for (int i = 0; i < numero.length() && i < pesos.length; i++) {
            suma += Character.getNumericValue(numero.charAt(numero.length() - 1 - i)) * pesos[i];
        }
        int residuo = suma % 11;
        return residuo > 1 ? 11 - residuo : residuo;
    }

    public String obtenerResolucionDocumento(JTable tabla) {
        for (int i = 0; i < tabla.getRowCount(); i++) {
            if (Boolean.TRUE.equals(tabla.getValueAt(i, 2))) {
                Object resolucion = tabla.getValueAt(i, 3);
                return resolucion != null ? resolucion.toString() : "";
            }
        }

        return "";
    }
}
