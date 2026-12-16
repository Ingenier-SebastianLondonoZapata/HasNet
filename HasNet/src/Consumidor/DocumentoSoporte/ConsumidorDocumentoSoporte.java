package Consumidor.DocumentoSoporte;

import Consumidor.FacturacionElectronica.ImpresionDocumentoElectronico;
import Controlador.DocumentoSoporte.*;
import Modelo.FacturacionElectronica.Salida.ModeloDocumentoElectronico;
import Controlador.ConsumirServicio.ControladorConsumirServicioREST;
import Controlador.Alertas.ControladorAlertas;
import Modelo.DocumentoSoporte.Entrada.ModeloDocumentoSoporte;
import Utilidades.BaseDatos.DescuentosDocumentosElectronicos;
import Validaciones.DocumentosElectronicos.squemaDocumentosElectronicos;
import clases.Instancias;
import clases.metodosGenerales;
import enviroments.enviroments;
import formularios.esperandoRespuesta;
import org.json.JSONException;
import org.json.JSONObject;

public class ConsumidorDocumentoSoporte {

    Instancias instancias = Instancias.getInstancias();
    metodosGenerales metodos = new metodosGenerales();

    enviroments variablesEntorno = new enviroments();
    ControladorAlertas alertas = new ControladorAlertas();
    ControladorConsumirServicioREST consumirServicio = new ControladorConsumirServicioREST();
    squemaDocumentosElectronicos validacionesDocumentosElectronicos = new squemaDocumentosElectronicos();
    controladorCrearJSON controladorCrearJSON = new controladorCrearJSON();

    public boolean generarDocumentoSoporte(ModeloDocumentoSoporte modeloDocumentoSoporte, boolean esNotaCredito) throws Exception {
        return generarDocumentoSoporte(modeloDocumentoSoporte, esNotaCredito, null);
    }

    public boolean generarDocumentoSoporte(ModeloDocumentoSoporte modeloDocumentoSoporte, boolean esNotaCredito, String documentoInterno) throws Exception {
        if (modeloDocumentoSoporte == null) {
            return false;
        }

        JSONObject JSONCompleto = null;

        try {
            JSONCompleto = controladorCrearJSON.crearJSON(modeloDocumentoSoporte, esNotaCredito, instancias.getCanalFacturacion());
        } catch (JSONException ex) {
            System.err.println("Error al crear el JSON: " + ex);
        }

        System.out.println("JSONCompleto: " + JSONCompleto);
        String identificadorCompra = modeloDocumentoSoporte.getDsPrefijo() + "-" + modeloDocumentoSoporte.getDsNumeroFactura();
        boolean enviado = enviarJSONDocumentoSoporte(JSONCompleto, identificadorCompra);
        if (enviado && !esNotaCredito) {
            ImpresionDocumentoElectronico.registrarEnvio(documentoInterno, ModeloDocumentoElectronico.DOCUMENTO_SOPORTE,
                    modeloDocumentoSoporte.getDsPrefijo(), modeloDocumentoSoporte.getDsNumeroFactura());
        }
        return enviado;
    }

    private boolean enviarJSONDocumentoSoporte(JSONObject JSON, String identificadorFactura) throws Exception {
        variablesEntorno.generarEnviroments(instancias.getNitEmisor(), instancias);
        String cuerpo = JSON.toString();
        String respuesta = esperandoRespuesta.ejecutar("ENVIANDO DOCUMENTO SOPORTE",
                () -> consumirServicio.consumirServicioREST(variablesEntorno.urlDocumentoSoporte, cuerpo));
        Boolean datosCorrectos = validacionesDocumentosElectronicos.validaciones_respuesta(respuesta);

        if (datosCorrectos) {
            generarRegistro(identificadorFactura);
        }

        return datosCorrectos;
    }

    private void generarRegistro(String identificadorCompra) {
        DescuentosDocumentosElectronicos.registrarConsumo(identificadorCompra);
    }
}
