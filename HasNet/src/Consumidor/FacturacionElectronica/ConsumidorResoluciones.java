package Consumidor.FacturacionElectronica;

import Controlador.ConsumirServicio.ControladorConsumirServicioREST;
import Controlador.FacturacionElectronica.ControladorFacturacionElectronica;
import Modelo.ConsumirServicio.RespuestaServicio;
import Modelo.FacturacionElectronica.Salida.ModeloResolucionDian;
import clases.Instancias;
import enviroments.enviroments;
import formularios.esperandoRespuesta;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

public class ConsumidorResoluciones {

    private static final Logger LOGGER = Logger.getLogger(ConsumidorResoluciones.class.getName());

    private final Instancias instancias = Instancias.getInstancias();

    public Resultado consultarYRegistrar() {
        if (instancias.getConfiguraciones() == null || !instancias.getConfiguraciones().isFacturaElectronica()) {
            return Resultado.error("La facturación electrónica no está activa para esta empresa");
        }
        String nitEmisor = instancias.getNitEmisor();
        if (nitEmisor == null || nitEmisor.trim().isEmpty()) {
            return Resultado.error("No hay un NIT de emisor configurado para la facturación electrónica");
        }

        if ((instancias.getTokenEmisor() == null || instancias.getTokenEmisor().isEmpty())
                && !new ControladorFacturacionElectronica().generarToken(nitEmisor, instancias.getTipoDocumentoEmisor())) {
            return Resultado.error("No fue posible generar el token del emisor para el servicio de facturación electrónica");
        }

        RespuestaServicio respuesta;
        try {
            respuesta = esperandoRespuesta.ejecutar("CONSULTANDO RESOLUCIONES EN LA DIAN", () -> {
                enviroments entorno = new enviroments();
                entorno.generarEnviroments(nitEmisor, instancias);
                return new ControladorConsumirServicioREST().ejecutarPost(entorno.urlRegistrarResolucion, "");
            });
        } catch (Exception ex) {
            LOGGER.log(Level.SEVERE, "Error al consultar las resoluciones del emisor", ex);
            return Resultado.error("No fue posible consultar las resoluciones: " + ex.getMessage());
        }
        return interpretar(respuesta);
    }

    private Resultado interpretar(RespuestaServicio respuesta) {
        if (respuesta == null || respuesta.huboErrorDeConexion()) {
            return Resultado.error("No fue posible conectarse con el servicio de facturación electrónica"
                    + (respuesta == null || respuesta.getMensajeError() == null ? "" : ": " + respuesta.getMensajeError()));
        }
        switch (respuesta.getCodigoHttp()) {
            case 403:
                return Resultado.error("El token del emisor no es válido. Cierre sesión e ingrese de nuevo; si persiste, verifique el emisor con Domina");
            case 404:
                return Resultado.error("El emisor no tiene resoluciones asociadas en la DIAN");
            case 500:
                return Resultado.error("El servicio no pudo configurar las resoluciones o el NIT del emisor es incorrecto");
            default:
                break;
        }
        if (!respuesta.isExitosa()) {
            return Resultado.error("El servicio respondió con el código " + respuesta.getCodigoHttp());
        }

        String cuerpo = respuesta.getCuerpo() == null ? "" : respuesta.getCuerpo().trim();
        try {
            JSONObject json = new JSONObject(cuerpo);
            if (json.has("estado") && !json.has("resoluciones")) {
                JSONObject estado = json.getJSONObject("estado");
                return Resultado.error(estado.optString("descripcion", estado.optString("codigo", "Respuesta sin resoluciones")));
            }
            List<ModeloResolucionDian> resoluciones = new ArrayList<>();
            JSONArray arreglo = json.optJSONArray("resoluciones");
            if (arreglo != null) {
                for (int i = 0; i < arreglo.length(); i++) {
                    resoluciones.add(new ModeloResolucionDian(arreglo.getJSONObject(i)));
                }
            }
            return new Resultado(true, json.optString("resultado", ""), resoluciones);
        } catch (JSONException ex) {
            LOGGER.log(Level.WARNING, "Respuesta no reconocida del servicio de resoluciones: {0}", cuerpo);
            return Resultado.error("El servicio devolvió una respuesta que no se pudo leer");
        }
    }

    public static final class Resultado {

        private final boolean exitoso;
        private final String mensaje;
        private final List<ModeloResolucionDian> resoluciones;

        private Resultado(boolean exitoso, String mensaje, List<ModeloResolucionDian> resoluciones) {
            this.exitoso = exitoso;
            this.mensaje = mensaje;
            this.resoluciones = Collections.unmodifiableList(resoluciones);
        }

        private static Resultado error(String mensaje) {
            return new Resultado(false, mensaje, new ArrayList<>());
        }

        public boolean isExitoso() {
            return exitoso;
        }

        public String getMensaje() {
            return mensaje;
        }

        public List<ModeloResolucionDian> getResoluciones() {
            return resoluciones;
        }
    }
}
