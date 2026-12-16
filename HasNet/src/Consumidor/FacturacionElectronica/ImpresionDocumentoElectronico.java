package Consumidor.FacturacionElectronica;

import Controlador.Alertas.ControladorAlertas;
import Controlador.ConsumirServicio.ControladorConsumirServicioREST;
import Dao.Documentos.DaoDocumentosElectronicos;
import Modelo.ConsumirServicio.RespuestaServicio;
import Modelo.FacturacionElectronica.Salida.ModeloDocumentoElectronico;
import clases.Instancias;
import enviroments.enviroments;
import formularios.esperandoRespuesta;
import java.awt.Desktop;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

public class ImpresionDocumentoElectronico {

    private static final Logger LOGGER = Logger.getLogger(ImpresionDocumentoElectronico.class.getName());
    private static final int TIEMPO_CONEXION = 10000;
    private static final int TIEMPO_LECTURA = 60000;
    private static final int TAMANO_MAXIMO_PDF = 15 * 1024 * 1024;

    private final Instancias instancias = Instancias.getInstancias();
    private final DaoDocumentosElectronicos dao = new DaoDocumentosElectronicos();
    private final ControladorConsumirServicioREST servicio = new ControladorConsumirServicioREST();

    public static void registrarEnvio(String documento, String tipo, String prefijo, String numero) {
        if (documento == null || documento.trim().isEmpty() || numero == null || numero.trim().isEmpty()) {
            return;
        }
        try {
            new DaoDocumentosElectronicos().registrar(documento.trim(), tipo, prefijo == null ? "" : prefijo.trim(), numero.trim());
        } catch (RuntimeException ex) {
            LOGGER.log(Level.WARNING, "No se pudo registrar el documento electrónico " + documento, ex);
        }
    }

    public ModeloDocumentoElectronico buscar(String documento) {
        return documento == null ? null : dao.obtener(documento);
    }

    public boolean imprimir(ModeloDocumentoElectronico identidad) {
        if (identidad == null || identidad.getNumero() == null || !identidad.getNumero().matches("[0-9]+")) {
            ControladorAlertas.alertFail("No se pudo identificar el número electrónico del documento");
            return false;
        }

        ModeloDocumentoElectronico guardado = dao.obtener(identidad.getDocumento());
        if (guardado != null && guardado.tienePdf()) {
            return abrir(guardado);
        }
        ModeloDocumentoElectronico documento = guardado != null ? guardado : identidad;

        Resultado resultado;
        try {
            resultado = esperandoRespuesta.ejecutar("CONSULTANDO DOCUMENTO ELECTRÓNICO", () -> descargar(documento));
        } catch (Exception ex) {
            LOGGER.log(Level.SEVERE, "Error consultando el documento electrónico " + documento.getDocumento(), ex);
            ControladorAlertas.alertFail("No se pudo consultar el documento electrónico: " + ex.getMessage());
            return false;
        }

        if (resultado.error != null) {
            ControladorAlertas.alertFail(resultado.error);
            return false;
        }

        documento.setCufe(resultado.cufe);
        documento.setPdf(resultado.pdf);
        if (!dao.guardarPdf(documento)) {
            ControladorAlertas.alert("El documento se mostrará, pero no se pudo guardar para próximas impresiones");
        }
        return abrir(documento);
    }

    private Resultado descargar(ModeloDocumentoElectronico documento) throws JSONException {
        enviroments entorno = new enviroments();
        entorno.generarEnviroments(instancias.getNitEmisor(), instancias);

        if (instancias.getTokenEmisor() == null || instancias.getTokenEmisor().isEmpty()) {
            if (!renovarToken(entorno)) {
                return Resultado.conError("No se pudo autenticar con el proveedor de facturación electrónica");
            }
        }

        String cuerpo = crearConsulta(documento).toString();
        RespuestaServicio respuesta = servicio.ejecutarPost(entorno.urlConsultarFactura, cuerpo);
        if (respuesta.getCodigoHttp() == 401 || respuesta.getCodigoHttp() == 403) {
            if (!renovarToken(entorno)) {
                return Resultado.conError("No se pudo autenticar con el proveedor de facturación electrónica");
            }
            respuesta = servicio.ejecutarPost(entorno.urlConsultarFactura, cuerpo);
        }

        if (respuesta.huboErrorDeConexion()) {
            return Resultado.conError("No hay conexión con el proveedor de facturación electrónica. Verifique internet e intente de nuevo");
        }
        if (!respuesta.isExitosa()) {
            return Resultado.conError("El proveedor respondió con error " + respuesta.getCodigoHttp() + " al consultar " + documento.getDocumento());
        }

        JSONObject datos = primerDocumento(respuesta.getCuerpo());
        if (datos == null) {
            return Resultado.conError("El proveedor no devolvió información de " + documento.getDocumento());
        }

        JSONObject estado = datos.optJSONObject("estado");
        String codigo = estado == null ? "" : estado.optString("codigoestado", "");
        if (codigo.isEmpty() && estado != null) {
            codigo = estado.optString("codigo", "");
        }
        if (!"EXITOSO".equalsIgnoreCase(codigo)) {
            return Resultado.conError("El documento " + documento.getDocumento() + " no está disponible en el proveedor"
                    + detalleEstado(estado));
        }

        String urlPdf = datos.optString("PDF", "").trim();
        if (urlPdf.isEmpty()) {
            return Resultado.conError("El proveedor aún no tiene el PDF de " + documento.getDocumento() + ". Intente de nuevo en unos minutos");
        }

        byte[] pdf;
        try {
            pdf = descargarPdf(urlPdf);
        } catch (IOException ex) {
            LOGGER.log(Level.WARNING, "No se pudo descargar el PDF de " + documento.getDocumento(), ex);
            return Resultado.conError("No se pudo descargar el PDF de " + documento.getDocumento() + ": " + ex.getMessage());
        }

        Resultado resultado = new Resultado();
        resultado.pdf = pdf;
        resultado.cufe = datos.optString("cufe", "");
        return resultado;
    }

    private JSONObject crearConsulta(ModeloDocumentoElectronico documento) throws JSONException {
        JSONObject factura = new JSONObject();
        factura.put("prefijo", documento.getPrefijo() == null ? "" : documento.getPrefijo());
        factura.put("numero", documento.getNumero());

        JSONObject consulta = new JSONObject();
        consulta.put("tipoIdentificacion", instancias.getTipoDocumentoEmisor());
        consulta.put("identificacion", instancias.getNitEmisor());
        consulta.put("facturas", new JSONArray().put(factura));
        return consulta;
    }

    private boolean renovarToken(enviroments entorno) {
        instancias.setTokenEmisor(null);
        RespuestaServicio respuesta = servicio.ejecutarPost(entorno.urlGenerarToken, "");
        if (!respuesta.isExitosa()) {
            return false;
        }
        try {
            JSONObject datos = new JSONObject(respuesta.getCuerpo());
            String token = datos.optString("token", "");
            if ("ERROR".equals(datos.optString("codigo", "")) || token.isEmpty()) {
                return false;
            }
            instancias.setTokenEmisor(token);
            return true;
        } catch (JSONException ex) {
            LOGGER.log(Level.WARNING, "Respuesta inválida al generar el token", ex);
            return false;
        }
    }

    private static JSONObject primerDocumento(String cuerpo) {
        String texto = cuerpo == null ? "" : cuerpo.trim();
        try {
            if (texto.startsWith("[")) {
                JSONArray lista = new JSONArray(texto);
                return lista.length() == 0 ? null : lista.optJSONObject(0);
            }
            if (texto.startsWith("{")) {
                return new JSONObject(texto);
            }
        } catch (JSONException ex) {
            LOGGER.log(Level.WARNING, "Respuesta inválida al consultar el documento electrónico: " + texto, ex);
        }
        return null;
    }

    private static String detalleEstado(JSONObject estado) {
        if (estado == null) {
            return "";
        }
        List<String> detalles = new ArrayList<>();
        agregarDetalles(detalles, estado.opt("descripcion"));
        agregarDetalles(detalles, estado.opt("errores"));
        return detalles.isEmpty() ? "" : ": " + String.join(" | ", detalles);
    }

    private static void agregarDetalles(List<String> detalles, Object valor) {
        if (valor instanceof JSONArray) {
            JSONArray lista = (JSONArray) valor;
            for (int i = 0; i < lista.length(); i++) {
                agregarDetalles(detalles, lista.opt(i));
            }
        } else if (valor != null && valor != JSONObject.NULL) {
            String texto = valor.toString().trim();
            if (!texto.isEmpty() && !".".equals(texto)) {
                detalles.add(texto);
            }
        }
    }

    private static byte[] descargarPdf(String urlPdf) throws IOException {
        HttpURLConnection conexion = (HttpURLConnection) new URL(urlPdf).openConnection();
        try {
            conexion.setRequestMethod("GET");
            conexion.setConnectTimeout(TIEMPO_CONEXION);
            conexion.setReadTimeout(TIEMPO_LECTURA);
            conexion.setInstanceFollowRedirects(true);
            conexion.setUseCaches(false);
            int codigo = conexion.getResponseCode();
            if (codigo != HttpURLConnection.HTTP_OK) {
                throw new IOException("respuesta HTTP " + codigo);
            }
            try (InputStream entrada = conexion.getInputStream(); ByteArrayOutputStream salida = new ByteArrayOutputStream()) {
                byte[] bloque = new byte[8192];
                int leidos;
                while ((leidos = entrada.read(bloque)) != -1) {
                    salida.write(bloque, 0, leidos);
                    if (salida.size() > TAMANO_MAXIMO_PDF) {
                        throw new IOException("el archivo supera el tamaño permitido");
                    }
                }
                byte[] pdf = salida.toByteArray();
                if (pdf.length < 5 || pdf[0] != '%' || pdf[1] != 'P' || pdf[2] != 'D' || pdf[3] != 'F') {
                    throw new IOException("el archivo recibido no es un PDF");
                }
                return pdf;
            }
        } finally {
            conexion.disconnect();
        }
    }

    private static boolean abrir(ModeloDocumentoElectronico documento) {
        if (!Desktop.isDesktopSupported() || !Desktop.getDesktop().isSupported(Desktop.Action.OPEN)) {
            ControladorAlertas.alertFail("Este equipo no permite abrir archivos PDF");
            return false;
        }
        try {
            String nombre = documento.getDocumento().replaceAll("[^A-Za-z0-9-]", "_");
            File archivo = File.createTempFile("HasNet-" + nombre + "-", ".pdf");
            archivo.deleteOnExit();
            try (OutputStream salida = new FileOutputStream(archivo)) {
                salida.write(documento.getPdf());
            }
            Desktop.getDesktop().open(archivo);
            return true;
        } catch (IOException ex) {
            LOGGER.log(Level.SEVERE, "No se pudo abrir el PDF de " + documento.getDocumento(), ex);
            ControladorAlertas.alertFail("No se pudo abrir el PDF. Verifique que el equipo tenga un lector de PDF instalado");
            return false;
        }
    }

    private static final class Resultado {

        private byte[] pdf;
        private String cufe;
        private String error;

        private static Resultado conError(String error) {
            Resultado resultado = new Resultado();
            resultado.error = error;
            return resultado;
        }
    }
}
