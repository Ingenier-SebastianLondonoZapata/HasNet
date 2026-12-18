package Vista.Documentos;

enum TitulosDocumento {

    FACTURA("FACTURA", "Fecha factura:", Participante.CLIENTE),
    NOTA_DEBITO("NOTA DÉBITO", "Fecha nota:", Participante.CLIENTE),
    COTIZACION("COTIZACIÓN", "Fecha cotización:", Participante.CLIENTE),
    PEDIDO("PEDIDO", "Fecha pedido:", Participante.CLIENTE),
    PLAN_SEPARE("PLAN SEPARE", "Fecha separe:", Participante.CLIENTE),
    ORDEN_SERVICIO("ORDEN DE SERVICIO", "Fecha orden:", Participante.CLIENTE),
    COMPRA("COMPRA", "Fecha compra:", Participante.PROVEEDOR),
    ORDEN_COMPRA("ORDEN DE COMPRA", "Fecha orden:", Participante.PROVEEDOR),
    AJUSTE("AJUSTE", "Fecha ajuste:", Participante.TIPO_AJUSTE),
    ARMADO("ARMADO", "Fecha armado:", Participante.PRODUCTO),
    EGRESO("GASTO", "Fecha gasto:", Participante.BENEFICIARIO),
    ABONO("ABONO", "Fecha abono:", Participante.CLIENTE_CARTERA),
    PAGO("PAGO", "Fecha pago:", Participante.PROVEEDOR),
    NOTA_CREDITO("NOTA CRÉDITO", "Fecha nota:", Participante.CLIENTE_CARTERA),
    CUADRE("CUADRE DE CAJA", "Fecha cuadre:", Participante.CUADRE);

    private enum Participante {
        CLIENTE("NIT CLIENTE", "CLIENTE", "Cédula o Nit:", "Nombre del cliente:", "Información del cliente"),
        PROVEEDOR("NIT PROVEEDOR", "PROVEEDOR", "Nit del proveedor:", "Nombre del proveedor:", "Información del proveedor"),
        TIPO_AJUSTE(null, "TIPO DE AJUSTE", null, "Tipo de ajuste:", "Información del responsable"),
        PRODUCTO("CÓDIGO", "PRODUCTO ARMADO", "Código del producto:", "Producto armado:", "Información del responsable"),
        CLIENTE_CARTERA("NIT CLIENTE", "CLIENTE", "Cédula o Nit:", "Nombre del cliente:", "Información del cliente"),
        BENEFICIARIO("NIT BENEFICIARIO", "BENEFICIARIO", "Nit del beneficiario:", "Nombre del beneficiario:", "Información del beneficiario"),
        CUADRE(null, "DETALLE", null, "Detalle:", "Información del cuadre");

        private final String columnaIdentificador;
        private final String columnaNombre;
        private final String filtroIdentificador;
        private final String filtroNombre;
        private final String tituloPanel;

        Participante(String columnaIdentificador, String columnaNombre, String filtroIdentificador, String filtroNombre, String tituloPanel) {
            this.columnaIdentificador = columnaIdentificador;
            this.columnaNombre = columnaNombre;
            this.filtroIdentificador = filtroIdentificador;
            this.filtroNombre = filtroNombre;
            this.tituloPanel = tituloPanel;
        }
    }

    private final String documento;
    private final String etiquetaFecha;
    private final Participante participante;

    TitulosDocumento(String documento, String etiquetaFecha, Participante participante) {
        this.documento = documento;
        this.etiquetaFecha = etiquetaFecha;
        this.participante = participante;
    }

    String columnaDocumento() {
        return documento;
    }

    String columnaIdentificador() {
        return participante.columnaIdentificador;
    }

    String columnaNombre() {
        return participante.columnaNombre;
    }

    String columnaResponsable() {
        return esVenta() ? "VENDEDOR" : "USUARIO";
    }

    String columnaTotal() {
        switch (this) {
            case AJUSTE:
                return "VALOR";
            case ARMADO:
                return "COSTO TOTAL";
            case CUADRE:
                return "TOTAL CONTADO";
            default:
                return "TOTAL";
        }
    }

    String filtroIdentificador() {
        return participante.filtroIdentificador;
    }

    String filtroNombre() {
        return participante.filtroNombre;
    }

    String tituloPanel() {
        return participante.tituloPanel;
    }

    String etiquetaResponsable() {
        return esVenta() ? "Vendedor:" : "Usuario:";
    }

    String etiquetaFecha() {
        return etiquetaFecha;
    }

    boolean admiteDocumentoSoporte() {
        return this == COMPRA || this == EGRESO;
    }

    boolean tieneFiltroElectronico() {
        return this == FACTURA || this == NOTA_DEBITO || this == NOTA_CREDITO || admiteDocumentoSoporte();
    }

    String textoFiltroElectronico() {
        return admiteDocumentoSoporte() ? "¿Solo doc. soporte?" : "¿Solo electrónicas?";
    }

    boolean tieneIdentificador() {
        return participante.columnaIdentificador != null;
    }

    boolean tieneTerminal() {
        return this != ARMADO;
    }

    boolean tieneConsecutivoManual() {
        return esVenta();
    }

    boolean tieneTercero() {
        return !esInventario() && this != CUADRE;
    }

    boolean tieneVencimiento() {
        return !esInventario() && this != EGRESO && this != CUADRE && !esCartera();
    }

    boolean esCartera() {
        return this == ABONO || this == PAGO || this == NOTA_CREDITO;
    }

    boolean esInventario() {
        return this == AJUSTE || this == ARMADO;
    }

    private boolean esVenta() {
        return participante == Participante.CLIENTE;
    }
}
