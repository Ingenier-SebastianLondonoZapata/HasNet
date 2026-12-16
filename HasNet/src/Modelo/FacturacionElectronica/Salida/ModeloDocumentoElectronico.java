package Modelo.FacturacionElectronica.Salida;

public class ModeloDocumentoElectronico {

    public static final String FACTURA = "FACTURA";
    public static final String NOTA_DEBITO = "NOTA_DEBITO";
    public static final String NOTA_CREDITO = "NOTA_CREDITO";
    public static final String DOCUMENTO_SOPORTE = "DOCUMENTO_SOPORTE";

    private String documento;
    private String tipo;
    private String prefijo;
    private String numero;
    private String cufe;
    private byte[] pdf;

    public String getDocumento() {
        return documento;
    }

    public void setDocumento(String documento) {
        this.documento = documento;
    }

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    public String getPrefijo() {
        return prefijo;
    }

    public void setPrefijo(String prefijo) {
        this.prefijo = prefijo;
    }

    public String getNumero() {
        return numero;
    }

    public void setNumero(String numero) {
        this.numero = numero;
    }

    public String getCufe() {
        return cufe;
    }

    public void setCufe(String cufe) {
        this.cufe = cufe;
    }

    public byte[] getPdf() {
        return pdf;
    }

    public void setPdf(byte[] pdf) {
        this.pdf = pdf;
    }

    public boolean tienePdf() {
        return pdf != null && pdf.length > 0;
    }
}
