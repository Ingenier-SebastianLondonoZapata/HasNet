package Vista.Cartera;

import Controlador.Alertas.ControladorAlertas;
import Enums.TipoDocumento;
import Modelo.FacturacionMasiva.ResultadoFacturacion;
import Procesos.Facturacion.Vista.SelectorComprobanteFacturacion;
import Procesos.Facturacion.Servicio.ServicioFacturacionDocumentos;
import Impresiones.ImpresionesAbonos.DatosCredito;
import Impresiones.ImpresionesAbonos.GeneradorReporteAbono;
import Utilidades.DatosMaestra;
import clases.Instancias;
import clases.Ventas.ndGarantia;
import clases.big;
import clases.cambiarColorTabla;
import clases.credito.ndCuota;
import clases.credito.ndPrestamo;
import clases.metodosGenerales;
import Dao.Cartera.DaoCartera;
import Modelo.Cartera.AbonoCuenta;
import Modelo.Cartera.CuentaPendiente;
import Modelo.Cartera.MediosPagoAbono;
import Modelo.Contactos.ModeloContacto;
import java.awt.Dimension;
import java.awt.event.KeyEvent;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.swing.JComponent;
import javax.swing.JTextField;
import javax.swing.RowFilter;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;

public class VistaAbonos extends javax.swing.JInternalFrame {

    DefaultTableModel modeloPro;
    DefaultTableModel modelo;
    DefaultTableModel modeloPrestamo;
    metodosGenerales metodos = new metodosGenerales();
    Instancias instancias;
    TableRowSorter modeloOrdenado;
    ndGarantia nodo1;
    String tipoProceso, simbolo = "";
    Boolean credito = false, saltarPasos = false;

    //Barra de titulo
    private JComponent Barra = ((javax.swing.plaf.basic.BasicInternalFrameUI) getUI()).getNorthPane();
    private Dimension dimBarra = null;

    private String factura;
    BigDecimal NC = null;
    private String nitNotaCredito;
    FuncionalidadAbonos funcionalidadAbonos;
    FuncionalidadPagos funcionalidadPagos;
    public static final String TIPO_CARTERA = "CUENTAS POR COBRAR";
    public static final String TIPO_DOMICILIOS = "DOMICILIOS POR COBRAR";
    public static final String TIPO_CUENTAS_POR_PAGAR = "CUENTAS POR PAGAR";
    private boolean modoPagos;
    private boolean cargandoTipos;

    //Columnas de tblCartera
    private static final int COL_FACTURA = 0;
    private static final int COL_VALOR = 3;
    private static final int COL_SALDO = 4;
    private static final int COL_FACTURA_INTERNA = 7;
    private static final int COL_SELECCION = 8;
    private static final int COL_ABONADO = 9;
    private static final int COL_RESTANTE = 10;
    private static final int COL_ABONADO_ANTERIOR = 11;
    private static final String[] COLUMNAS_CARTERA = {
        "Factura", "Fecha Factura", "Fecha Vencimiento", "Valor", "Saldo", "Edad Cartera", "Estado", "Factura Interna", "Seleccionar",
        "Abonado", "Restante", "AbonadoAnterior"
    };
    private static final String[] COLUMNAS_CARTERA_PAGOS = {
        "Ingreso", "Fecha Factura", "Fecha Vencimiento", "Valor", "Saldo", "Edad Cartera", "Estado", "Factura Proveedor", "Seleccionar",
        "Abonado", "Restante", "AbonadoAnterior"
    };
    private static final String[] COLUMNAS_REGISTROS_PAGOS = {
        "Ingreso", "NIT Proveedor", "Nombre Proveedor", "Fecha Factura", "Fecha Vencimiento", "Valor", "Saldo", "Edad Cartera", "Estado",
        "Factura Proveedor", "cuotas", "Otro Consecutivo", "Vendedor", "Placa"
    };
    private static final DateTimeFormatter FORMATO_FECHA_CARTERA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final DaoCartera daoCartera = new DaoCartera();
    private final java.util.Set<String> facturasPreferidas = new java.util.LinkedHashSet<>();
    private final java.util.Set<String> facturasExcluidas = new java.util.LinkedHashSet<>();
    private BigDecimal[] mediosMora;

    public VistaAbonos() {

        initComponents();

        Vista.Estilos.TotalEnLetras.aplicar(txtTotalAbonos, txtTotalizado);
        configurarColoresRegistros();
        configurarTablaCuotas();
        tblCartera.setDefaultRenderer(Object.class, new cambiarColorTabla(10, 0));

        instancias = Instancias.getInstancias();
        funcionalidadAbonos = new FuncionalidadAbonos(instancias);
        funcionalidadPagos = new FuncionalidadPagos(instancias);
        aplicarPermisosTipoCartera();

        this.simbolo = instancias.getSimbolo();

        consultarMaestros();
//        cargarTabla();

        if (DatosMaestra.isConsecutivoAdicional()) {
            txtConseManual.setVisible(true);
            lbNit7.setVisible(true);
        } else {
            txtConseManual.setVisible(false);
            lbNit7.setVisible(false);
        }

        if (!instancias.getConfiguraciones().isParqueadero()) {
            txtPlaca.setVisible(false);
            lbPlaca.setVisible(false);
        }

        txtMes.setVisible(false);
        lbMes.setVisible(false);

        Barra = ((javax.swing.plaf.basic.BasicInternalFrameUI) getUI()).getNorthPane();
        dimBarra = Barra.getPreferredSize();
        Barra.setSize(0, 0);
        Barra.setPreferredSize(new Dimension(0, 0));
        setBorder(null);
        repaint();

//        tblRegistros.setAutoCreateRowSorter(true);
//
//        modeloOrdenado = new TableRowSorter<>(modelo);
//        tblRegistros.setRowSorter(modeloOrdenado);
        btnActualizar.setText("VER DATOS");

        jTabbedPane1.setSelectedIndex(1);
        jTabbedPane1.setEnabledAt(0, false);
        jTabbedPane1.setEnabledAt(1, false);
        jTabbedPane1.setEnabledAt(2, false);

        actualizarConsecutivo();

        modeloPrestamo = (DefaultTableModel) tblCuotas.getModel();

        pnlInvisible.setVisible(false);
        btnFacturar.setVisible(false);
        aplicarTipoAbono();

        jScrollPane1.getViewport().addComponentListener(new java.awt.event.ComponentAdapter() {
            @Override
            public void componentResized(java.awt.event.ComponentEvent e) {
                ajustarModoTabla();
            }
        });

        addInternalFrameListener(new javax.swing.event.InternalFrameAdapter() {
            @Override
            public void internalFrameActivated(javax.swing.event.InternalFrameEvent e) {
                if (jTabbedPane1.getSelectedIndex() == 1) {
                    cargarTabla();
                    aplicarFiltroActivo();
                }
            }
        });
    }

    private static final int COL_CUOTA_SITUACION = 4;
    private static final int COL_CUOTA_ESTADO = 9;
    private static final int COL_CUOTA_MORA = 5;
    private static final int COL_CUOTA_SALDO_ATRASADO = 7;
    private static final int COL_CUOTA_SALDO_MORA = 8;

    private void actualizarColumnaMora() {
        boolean hayMora = false;
        for (int i = 0; i < tblCuotas.getRowCount() && !hayMora; i++) {
            hayMora = valorCuota(i, COL_CUOTA_MORA).signum() > 0;
        }
        javax.swing.table.TableColumn columna = tblCuotas.getColumnModel().getColumn(COL_CUOTA_MORA);
        if (hayMora) {
            columna.setMaxWidth(Integer.MAX_VALUE);
            columna.setMinWidth(75);
            columna.setPreferredWidth(90);
        } else {
            columna.setMinWidth(0);
            columna.setPreferredWidth(0);
            columna.setMaxWidth(0);
        }
    }
    private static final java.awt.Color FONDO_CUOTA_SALDADA = new java.awt.Color(161, 243, 158);
    private static final java.awt.Color TEXTO_CUOTA_SALDADA = new java.awt.Color(40, 95, 30);
    private static final java.awt.Color FONDO_CUOTA_PENDIENTE = new java.awt.Color(251, 238, 152);
    private static final java.awt.Color TEXTO_CUOTA_PENDIENTE = new java.awt.Color(110, 100, 40);

    private void configurarTablaCuotas() {
        tblCuotas.setDefaultRenderer(Object.class, new javax.swing.table.DefaultTableCellRenderer() {
            @Override
            public java.awt.Component getTableCellRendererComponent(javax.swing.JTable tabla, Object valor, boolean seleccionada,
                    boolean foco, int fila, int columna) {
                super.getTableCellRendererComponent(tabla, valor, seleccionada, foco, fila, columna);
                setOpaque(true);
                if (!seleccionada) {
                    Object situacion = tabla.getModel().getValueAt(tabla.convertRowIndexToModel(fila), COL_CUOTA_SITUACION);
                    boolean saldada = situacion != null && situacion.toString().startsWith("SALDADA");
                    setBackground(saldada ? FONDO_CUOTA_SALDADA : FONDO_CUOTA_PENDIENTE);
                    setForeground(saldada ? TEXTO_CUOTA_SALDADA : TEXTO_CUOTA_PENDIENTE);
                }
                return this;
            }
        });

        javax.swing.table.TableColumnModel columnas = tblCuotas.getColumnModel();
        int[][] anchos = {{0, 55, 60}, {1, 95, 105}, {2, 90, 110}, {3, 95, 105}, {5, 75, 90}, {6, 90, 110}, {7, 100, 115}, {8, 100, 115}, {10, 90, 110}};
        for (int[] ancho : anchos) {
            if (ancho[0] < columnas.getColumnCount()) {
                columnas.getColumn(ancho[0]).setMaxWidth(Integer.MAX_VALUE);
                columnas.getColumn(ancho[0]).setMinWidth(ancho[1]);
                columnas.getColumn(ancho[0]).setPreferredWidth(ancho[2]);
            }
        }
        for (int oculta : new int[]{COL_CUOTA_SITUACION, COL_CUOTA_ESTADO, COL_CUOTA_SALDO_ATRASADO, COL_CUOTA_SALDO_MORA}) {
            if (oculta < columnas.getColumnCount()) {
                columnas.getColumn(oculta).setMinWidth(0);
                columnas.getColumn(oculta).setMaxWidth(0);
                columnas.getColumn(oculta).setPreferredWidth(0);
            }
        }

        jScrollPane2.getViewport().addComponentListener(new java.awt.event.ComponentAdapter() {
            @Override
            public void componentResized(java.awt.event.ComponentEvent e) {
                ajustarModoTablaCuotas();
            }
        });
    }

    private void ajustarModoTablaCuotas() {
        int minimo = 0;
        for (int i = 0; i < tblCuotas.getColumnModel().getColumnCount(); i++) {
            minimo += tblCuotas.getColumnModel().getColumn(i).getMinWidth();
        }
        int disponible = jScrollPane2.getViewport().getWidth();
        tblCuotas.setAutoResizeMode(disponible > 0 && disponible < minimo
                ? javax.swing.JTable.AUTO_RESIZE_OFF : javax.swing.JTable.AUTO_RESIZE_SUBSEQUENT_COLUMNS);
    }

    private static final int COL_REGISTRO_ESTADO = 8;
    private static final int COL_REGISTRO_OTRO_CONSECUTIVO = 11;
    private boolean mostrarOtroConsecutivo;

    private void configurarColoresRegistros() {
        tblRegistros.setDefaultRenderer(Object.class, new javax.swing.table.DefaultTableCellRenderer() {
            @Override
            public java.awt.Component getTableCellRendererComponent(javax.swing.JTable tabla, Object valor, boolean seleccionada,
                    boolean foco, int fila, int columna) {
                super.getTableCellRendererComponent(tabla, valor, seleccionada, foco, fila, columna);
                setOpaque(true);
                if (tabla.convertColumnIndexToModel(columna) == 0) {
                    setText(numeroConOtroConsecutivo(tabla, fila, valor));
                }
                if (!seleccionada) {
                    java.awt.Color[] colores = coloresEstadoRegistro(tabla, fila);
                    setBackground(colores[0]);
                    setForeground(colores[1]);
                }
                return this;
            }
        });

        javax.swing.JCheckBox casilla = new javax.swing.JCheckBox();
        casilla.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        casilla.setBorderPainted(false);
        casilla.setOpaque(true);
        tblRegistros.setDefaultRenderer(Boolean.class, (tabla, valor, seleccionada, foco, fila, columna) -> {
            casilla.setSelected(Boolean.TRUE.equals(valor));
            if (seleccionada) {
                casilla.setBackground(tabla.getSelectionBackground());
                casilla.setForeground(tabla.getSelectionForeground());
            } else {
                java.awt.Color[] colores = coloresEstadoRegistro(tabla, fila);
                casilla.setBackground(colores[0]);
                casilla.setForeground(colores[1]);
            }
            return casilla;
        });
    }

    private String numeroConOtroConsecutivo(javax.swing.JTable tabla, int fila, Object valor) {
        String numero = valor == null ? "" : valor.toString();
        if (!mostrarOtroConsecutivo || tabla.getModel().getColumnCount() <= COL_REGISTRO_OTRO_CONSECUTIVO) {
            return numero;
        }
        Object otro = tabla.getModel().getValueAt(tabla.convertRowIndexToModel(fila), COL_REGISTRO_OTRO_CONSECUTIVO);
        String texto = otro == null ? "" : otro.toString().trim();
        return texto.isEmpty() || texto.equals("0") ? numero : numero + " (" + texto + ")";
    }

    private java.awt.Color[] coloresEstadoRegistro(javax.swing.JTable tabla, int fila) {
        String estado = "";
        if (tabla.getModel().getColumnCount() > COL_REGISTRO_ESTADO) {
            Object dato = tabla.getModel().getValueAt(tabla.convertRowIndexToModel(fila), COL_REGISTRO_ESTADO);
            estado = dato == null ? "" : dato.toString().trim().toUpperCase();
        }
        switch (estado) {
            case "VENCIDA":
                return new java.awt.Color[]{new java.awt.Color(255, 199, 206), new java.awt.Color(156, 0, 6)};
            case "ALERTA":
                return new java.awt.Color[]{new java.awt.Color(251, 238, 152), new java.awt.Color(110, 100, 40)};
            case "OK":
                return new java.awt.Color[]{new java.awt.Color(161, 243, 158), new java.awt.Color(40, 95, 30)};
            default:
                return new java.awt.Color[]{java.awt.Color.WHITE, java.awt.Color.BLACK};
        }
    }

    private void ajustarModoTabla() {
        int minimo = 0;
        for (int i = 0; i < tblRegistros.getColumnModel().getColumnCount(); i++) {
            minimo += tblRegistros.getColumnModel().getColumn(i).getMinWidth();
        }
        int disponible = jScrollPane1.getViewport().getWidth();
        tblRegistros.setAutoResizeMode(disponible > 0 && disponible < minimo
                ? javax.swing.JTable.AUTO_RESIZE_OFF : javax.swing.JTable.AUTO_RESIZE_SUBSEQUENT_COLUMNS);
    }

    private void aplicarFiltroActivo() {
        Object[][] filtros = {
            {txtConsecutivo, 0}, {txtDocumentoFiltro, 1}, {txtNombreFiltro, 2}, {txtConseManual, 11},
            {txtVendedorFiltro, 12}, {txtPlaca, 13}, {txtMes, 11}
        };
        for (Object[] filtro : filtros) {
            String texto = ((javax.swing.text.JTextComponent) filtro[0]).getText();
            if (texto != null && !texto.isEmpty()) {
                modeloOrdenado.setRowFilter(RowFilter.regexFilter("(?i)" + texto, (Integer) filtro[1]));
                return;
            }
        }
        Object estado = jComboBox1.getSelectedItem();
        if (estado != null && !"TODAS".equals(estado.toString())) {
            modeloOrdenado.setRowFilter(RowFilter.regexFilter("(?i)" + estado, 8));
        }
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        java.awt.GridBagConstraints gridBagConstraints;

        grupoAbono = new javax.swing.ButtonGroup();
        jTabbedPane1 = new javax.swing.JTabbedPane();
        scrFormulario = new javax.swing.JScrollPane();
        pnlFormulario = new javax.swing.JPanel();
        pnlDatos = new Vista.Estilos.Componentes.PanelTarjeta();
        lbNit = new Vista.Estilos.Componentes.Etiqueta();
        txtNit = new Vista.Estilos.Componentes.CampoTexto();
        lbNombre = new Vista.Estilos.Componentes.Etiqueta();
        txtNombre = new Vista.Estilos.Componentes.CampoTexto();
        lbValor = new Vista.Estilos.Componentes.Etiqueta();
        txtValor = new Vista.Estilos.Componentes.CampoTexto();
        pnlAbonos = new Vista.Estilos.Componentes.PanelTarjeta();
        jSeparator1 = new javax.swing.JSeparator();
        jPanel7 = new javax.swing.JPanel();
        rdAbonoFactura = new javax.swing.JRadioButton();
        rdAbonoGeneral = new javax.swing.JRadioButton();
        jPanel9 = new javax.swing.JPanel();
        lbTituloMediosPago = new Vista.Estilos.Componentes.Etiqueta();
        lbTituloDeducciones = new Vista.Estilos.Componentes.Etiqueta();
        lbEfectivo = new Vista.Estilos.Componentes.Etiqueta();
        txtEfectivo = new Vista.Estilos.Componentes.CampoTexto();
        lbEfectivo1 = new Vista.Estilos.Componentes.Etiqueta();
        txtIva = new Vista.Estilos.Componentes.CampoTexto();
        txtIca = new Vista.Estilos.Componentes.CampoTexto();
        lbCheque1 = new Vista.Estilos.Componentes.Etiqueta();
        txtCheque = new Vista.Estilos.Componentes.CampoTexto();
        lbCheque = new Vista.Estilos.Componentes.Etiqueta();
        lbTargeta = new Vista.Estilos.Componentes.Etiqueta();
        txtTargeta = new Vista.Estilos.Componentes.CampoTexto();
        lbTransferencia = new Vista.Estilos.Componentes.Etiqueta();
        txtTransferencia = new Vista.Estilos.Componentes.CampoTexto();
        lbTargeta1 = new Vista.Estilos.Componentes.Etiqueta();
        txtFuente = new Vista.Estilos.Componentes.CampoTexto();
        txtOtro = new Vista.Estilos.Componentes.CampoTexto();
        lbNC1 = new Vista.Estilos.Componentes.Etiqueta();
        txtNC = new Vista.Estilos.Componentes.CampoTexto();
        lbNC = new Vista.Estilos.Componentes.Etiqueta();
        txtDescuentos = new Vista.Estilos.Componentes.CampoTexto();
        lbNC2 = new Vista.Estilos.Componentes.Etiqueta();
        lbComprobante = new Vista.Estilos.Componentes.Etiqueta();
        txtComprobante = new Vista.Estilos.Componentes.CampoTexto();
        pnlSaldo = new Vista.Estilos.Componentes.PanelTarjeta();
        txtSaldo = new Vista.Estilos.Componentes.CampoTexto();
        lbNit24 = new Vista.Estilos.Componentes.Etiqueta();
        lbNit25 = new Vista.Estilos.Componentes.Etiqueta();
        txtSaldoTotal = new Vista.Estilos.Componentes.CampoTexto();
        lbNit26 = new Vista.Estilos.Componentes.Etiqueta();
        txtSaldoCuentas = new Vista.Estilos.Componentes.CampoTexto();
        jPanel11 = new javax.swing.JPanel();
        btnGuardarAbono = new Vista.Estilos.Componentes.BotonAccion();
        btnVolver = new Vista.Estilos.Componentes.BotonAccion();
        txtAbonado = new Vista.Estilos.Componentes.CampoTexto();
        lbAbonado = new Vista.Estilos.Componentes.Etiqueta();
        lbPendiente = new Vista.Estilos.Componentes.Etiqueta();
        txtPendiente = new Vista.Estilos.Componentes.CampoTexto();
        lbNit27 = new Vista.Estilos.Componentes.Etiqueta();
        txtTotalAbonos = new Vista.Estilos.Componentes.CampoTexto();
        jScrollPane3 = new javax.swing.JScrollPane();
        tblCartera = new Vista.Estilos.Componentes.TablaEstilo();
        lbAbono = new Vista.Estilos.Componentes.Etiqueta();
        txtNoAbono = new Vista.Estilos.Componentes.Etiqueta();
        jPanel2 = new javax.swing.JPanel();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblRegistros = new Vista.Estilos.Componentes.TablaEstilo();
        btnActualizar = new Vista.Estilos.Componentes.BotonAccion();
        btnBuscarCuentaPendiente = new Vista.Estilos.Componentes.BotonAccion();
        lbNit6 = new Vista.Estilos.Componentes.Etiqueta();
        cmbTipo = new Vista.Estilos.Componentes.CampoLista();
        jPanel1 = new Vista.Estilos.Componentes.PanelTarjeta();
        jPanel12 = new javax.swing.JPanel();
        lbNit4 = new Vista.Estilos.Componentes.Etiqueta();
        lbVendedor = new Vista.Estilos.Componentes.Etiqueta();
        txtNombreFiltro = new Vista.Estilos.Componentes.CampoTexto();
        txtVendedorFiltro = new Vista.Estilos.Componentes.CampoTexto();
        lbNit3 = new Vista.Estilos.Componentes.Etiqueta();
        lbNit2 = new Vista.Estilos.Componentes.Etiqueta();
        txtConsecutivo = new Vista.Estilos.Componentes.CampoTexto();
        txtDocumentoFiltro = new Vista.Estilos.Componentes.CampoTexto();
        lbNit5 = new Vista.Estilos.Componentes.Etiqueta();
        lbNit7 = new Vista.Estilos.Componentes.Etiqueta();
        txtConseManual = new Vista.Estilos.Componentes.CampoTexto();
        jComboBox1 = new Vista.Estilos.Componentes.CampoLista();
        lbMes = new Vista.Estilos.Componentes.Etiqueta();
        txtMes = new Vista.Estilos.Componentes.CampoTexto();
        lbPlaca = new Vista.Estilos.Componentes.Etiqueta();
        txtPlaca = new Vista.Estilos.Componentes.CampoTexto();
        btnFacturar = new Vista.Estilos.Componentes.BotonAccion();
        txtTotalizado = new Vista.Estilos.Componentes.Etiqueta();
        pnlFormulario1 = new javax.swing.JPanel();
        jPanel6 = new Vista.Estilos.Componentes.PanelTarjeta();
        txtCelular = new Vista.Estilos.Componentes.CampoTexto();
        txtTelefono = new Vista.Estilos.Componentes.CampoTexto();
        lbTelefono = new Vista.Estilos.Componentes.Etiqueta();
        lbCelular = new Vista.Estilos.Componentes.Etiqueta();
        lbRazon = new Vista.Estilos.Componentes.Etiqueta();
        txtDireccion = new Vista.Estilos.Componentes.CampoTexto();
        lbDireccion = new Vista.Estilos.Componentes.Etiqueta();
        lbNit1 = new Vista.Estilos.Componentes.Etiqueta();
        txtNombre1 = new Vista.Estilos.Componentes.CampoTexto();
        txtNumeroDocumento = new Vista.Estilos.Componentes.CampoTexto();
        txtTipo = new Vista.Estilos.Componentes.CampoTexto();
        jPanel4 = new Vista.Estilos.Componentes.PanelTarjeta();
        lbCelular1 = new Vista.Estilos.Componentes.Etiqueta();
        lbRazon1 = new Vista.Estilos.Componentes.Etiqueta();
        txtValorAprovado = new Vista.Estilos.Componentes.CampoTexto();
        lbTelefono3 = new Vista.Estilos.Componentes.Etiqueta();
        txtCuotas = new Vista.Estilos.Componentes.CampoTexto();
        lbDireccion3 = new Vista.Estilos.Componentes.Etiqueta();
        txtInteres = new Vista.Estilos.Componentes.CampoTexto();
        txtFechaDesenvolso = new Vista.Estilos.Componentes.CampoTexto();
        lbTelefono5 = new Vista.Estilos.Componentes.Etiqueta();
        txtCuotas1 = new Vista.Estilos.Componentes.CampoTexto();
        lbNit12 = new Vista.Estilos.Componentes.Etiqueta();
        txtContrato = new Vista.Estilos.Componentes.CampoTexto();
        lbRazon2 = new Vista.Estilos.Componentes.Etiqueta();
        txtVendedor = new Vista.Estilos.Componentes.CampoTexto();
        jScrollPane2 = new javax.swing.JScrollPane();
        tblCuotas = new Vista.Estilos.Componentes.TablaEstilo();
        pnlResumenCredito = new Vista.Estilos.Componentes.PanelTarjeta();
        lbDireccion4 = new Vista.Estilos.Componentes.Etiqueta();
        txtTotalIntereses = new Vista.Estilos.Componentes.CampoTexto();
        lbTelefono4 = new Vista.Estilos.Componentes.Etiqueta();
        txtAbonar = new Vista.Estilos.Componentes.CampoTexto();
        btnBuscTerceros2 = new Vista.Estilos.Componentes.BotonAccion();
        btnGuardarAbonoCredito = new Vista.Estilos.Componentes.BotonAccion();
        btnGenerarCertificado = new Vista.Estilos.Componentes.BotonAccion();
        btnGenerarEstadoCuenta = new Vista.Estilos.Componentes.BotonAccion();
        jPanel8 = new Vista.Estilos.Componentes.PanelTarjeta();
        lbCreditoEfectivo = new Vista.Estilos.Componentes.Etiqueta();
        txtCreditoEfectivo = new Vista.Estilos.Componentes.CampoTexto();
        lbCreditoTarjeta = new Vista.Estilos.Componentes.Etiqueta();
        txtCreditoTarjeta = new Vista.Estilos.Componentes.CampoTexto();
        lbCreditoCheque = new Vista.Estilos.Componentes.Etiqueta();
        txtCreditoCheque = new Vista.Estilos.Componentes.CampoTexto();
        lbCreditoNC = new Vista.Estilos.Componentes.Etiqueta();
        txtCreditoNC = new Vista.Estilos.Componentes.CampoTexto();
        lbCreditoTransferencia = new Vista.Estilos.Componentes.Etiqueta();
        txtCreditoTransferencia = new Vista.Estilos.Componentes.CampoTexto();
        pnlInvisible = new javax.swing.JPanel();
        txtFactura = new Vista.Estilos.Componentes.CampoTexto();
        cmbListas = new Vista.Estilos.Componentes.CampoLista();
        txtBodega = new Vista.Estilos.Componentes.CampoTexto();

        setResizable(true);
        setTitle("Abono");

        scrFormulario.setBorder(null);

        pnlFormulario.setBackground(new java.awt.Color(255, 255, 255));

        pnlDatos.setTitulo("Datos factura");

        lbNit.setText("CC/NIT");
        lbNit.setFont(new java.awt.Font("Arial", 1, 12)); // NOI18N

        txtNit.setEditable(false);
        txtNit.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        txtNit.setName("CC/NIT"); // NOI18N
        txtNit.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtNitKeyReleased(evt);
            }
            public void keyTyped(java.awt.event.KeyEvent evt) {
                txtNitKeyTyped(evt);
            }
        });

        lbNombre.setText("Nombre");
        lbNombre.setFont(new java.awt.Font("Arial", 1, 12)); // NOI18N

        txtNombre.setEditable(false);
        txtNombre.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        txtNombre.setName("CC/NIT"); // NOI18N
        txtNombre.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtNombreActionPerformed(evt);
            }
        });
        txtNombre.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtNombreKeyReleased(evt);
            }
            public void keyTyped(java.awt.event.KeyEvent evt) {
                txtNombreKeyTyped(evt);
            }
        });

        lbValor.setText("Valor factura");
        lbValor.setFont(new java.awt.Font("Arial", 1, 12)); // NOI18N

        txtValor.setEditable(false);
        txtValor.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        txtValor.setName("CC/NIT"); // NOI18N
        txtValor.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtValorKeyReleased(evt);
            }
            public void keyTyped(java.awt.event.KeyEvent evt) {
                txtValorKeyTyped(evt);
            }
        });

        javax.swing.GroupLayout pnlDatosLayout = new javax.swing.GroupLayout(pnlDatos);
        pnlDatos.setLayout(pnlDatosLayout);
        pnlDatosLayout.setHorizontalGroup(
            pnlDatosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlDatosLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(pnlDatosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lbNit, 140, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(txtNit, 140, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(12, 12, 12)
                .addGroup(pnlDatosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lbNombre, 200, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(txtNombre, 200, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(12, 12, 12)
                .addGroup(pnlDatosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lbValor, 140, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(txtValor, 140, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap())
        );
        pnlDatosLayout.setVerticalGroup(
            pnlDatosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlDatosLayout.createSequentialGroup()
                .addGap(4, 4, 4)
                .addGroup(pnlDatosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lbNit, javax.swing.GroupLayout.PREFERRED_SIZE, 18, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lbNombre, javax.swing.GroupLayout.PREFERRED_SIZE, 18, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lbValor, javax.swing.GroupLayout.PREFERRED_SIZE, 18, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(2, 2, 2)
                .addGroup(pnlDatosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(txtNit, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtNombre, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtValor, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(8, 8, 8))
        );

        pnlAbonos.setTitulo("Forma de pago");

        jSeparator1.setForeground(new java.awt.Color(221, 226, 232));

        jPanel7.setBackground(new java.awt.Color(255, 255, 255));

        rdAbonoFactura.setBackground(new java.awt.Color(255, 255, 255));
        grupoAbono.add(rdAbonoFactura);
        rdAbonoFactura.setFont(new java.awt.Font("Arial", 1, 14)); // NOI18N
        rdAbonoFactura.setSelected(true);
        rdAbonoFactura.setText("Abono única factura");
        rdAbonoFactura.addItemListener(new java.awt.event.ItemListener() {
            public void itemStateChanged(java.awt.event.ItemEvent evt) {
                rdAbonoFacturaItemStateChanged(evt);
            }
        });
        rdAbonoFactura.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                rdAbonoFacturaActionPerformed(evt);
            }
        });

        rdAbonoGeneral.setBackground(new java.awt.Color(255, 255, 255));
        grupoAbono.add(rdAbonoGeneral);
        rdAbonoGeneral.setFont(new java.awt.Font("Arial", 1, 14)); // NOI18N
        rdAbonoGeneral.setText("Abono múltiples facturas");
        rdAbonoGeneral.addItemListener(new java.awt.event.ItemListener() {
            public void itemStateChanged(java.awt.event.ItemEvent evt) {
                rdAbonoGeneralItemStateChanged(evt);
            }
        });
        rdAbonoGeneral.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                rdAbonoGeneralActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel7Layout = new javax.swing.GroupLayout(jPanel7);
        jPanel7.setLayout(jPanel7Layout);
        jPanel7Layout.setHorizontalGroup(
            jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel7Layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(rdAbonoFactura)
                .addGap(12, 12, 12)
                .addComponent(rdAbonoGeneral)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel7Layout.setVerticalGroup(
            jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel7Layout.createSequentialGroup()
                .addGap(5, 5, 5)
                .addGroup(jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(rdAbonoFactura)
                    .addComponent(rdAbonoGeneral))
                .addGap(5, 5, 5))
        );

        jPanel9.setBackground(new java.awt.Color(255, 255, 255));
        jPanel9.setLayout(new java.awt.GridBagLayout());

        lbTituloMediosPago.setForeground(new java.awt.Color(120, 130, 140));
        lbTituloMediosPago.setText("MEDIOS DE PAGO");
        lbTituloMediosPago.setFont(new java.awt.Font("Arial", 1, 11)); // NOI18N
        lbTituloMediosPago.setPreferredSize(new java.awt.Dimension(10, 18));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.gridwidth = 4;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets = new java.awt.Insets(4, 10, 0, 10);
        jPanel9.add(lbTituloMediosPago, gridBagConstraints);

        lbTituloDeducciones.setForeground(new java.awt.Color(120, 130, 140));
        lbTituloDeducciones.setText("RETENCIONES, DESCUENTOS Y NÚMERO DE COMPROBANTE");
        lbTituloDeducciones.setFont(new java.awt.Font("Arial", 1, 11)); // NOI18N
        lbTituloDeducciones.setPreferredSize(new java.awt.Dimension(10, 18));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 3;
        gridBagConstraints.gridwidth = 4;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 0, 10);
        jPanel9.add(lbTituloDeducciones, gridBagConstraints);

        lbEfectivo.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        lbEfectivo.setText("Efectivo");
        lbEfectivo.setFont(new java.awt.Font("Arial", 1, 12)); // NOI18N
        lbEfectivo.setPreferredSize(new java.awt.Dimension(100, 18));
        lbEfectivo.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                lbEfectivoKeyReleased(evt);
            }
        });
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(2, 10, 0, 8);
        jPanel9.add(lbEfectivo, gridBagConstraints);

        txtEfectivo.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        txtEfectivo.setName("Efectivo"); // NOI18N
        txtEfectivo.setPreferredSize(new java.awt.Dimension(100, 28));
        txtEfectivo.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusGained(java.awt.event.FocusEvent evt) {
                txtEfectivoFocusGained(evt);
            }
        });
        txtEfectivo.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyTyped(java.awt.event.KeyEvent evt) {
                txtEfectivoKeyTyped(evt);
            }
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtEfectivoKeyReleased(evt);
            }
        });
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(2, 10, 0, 8);
        jPanel9.add(txtEfectivo, gridBagConstraints);

        lbEfectivo1.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        lbEfectivo1.setText("Retención IVA");
        lbEfectivo1.setFont(new java.awt.Font("Arial", 1, 12)); // NOI18N
        lbEfectivo1.setPreferredSize(new java.awt.Dimension(100, 18));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 4;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(2, 10, 0, 8);
        jPanel9.add(lbEfectivo1, gridBagConstraints);

        txtIva.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        txtIva.setName("Efectivo"); // NOI18N
        txtIva.setPreferredSize(new java.awt.Dimension(100, 28));
        txtIva.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusGained(java.awt.event.FocusEvent evt) {
                txtIvaFocusGained(evt);
            }
        });
        txtIva.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyTyped(java.awt.event.KeyEvent evt) {
                txtIvaKeyTyped(evt);
            }
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtIvaKeyReleased(evt);
            }
        });
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 5;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(2, 10, 0, 8);
        jPanel9.add(txtIva, gridBagConstraints);

        txtIca.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        txtIca.setName("Cheque"); // NOI18N
        txtIca.setPreferredSize(new java.awt.Dimension(100, 28));
        txtIca.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyTyped(java.awt.event.KeyEvent evt) {
                txtIcaKeyTyped(evt);
            }
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtIcaKeyReleased(evt);
            }
        });
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 5;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(2, 0, 0, 8);
        jPanel9.add(txtIca, gridBagConstraints);

        lbCheque1.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        lbCheque1.setText("Retención ICA");
        lbCheque1.setFont(new java.awt.Font("Arial", 1, 12)); // NOI18N
        lbCheque1.setPreferredSize(new java.awt.Dimension(100, 18));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 4;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(2, 0, 0, 8);
        jPanel9.add(lbCheque1, gridBagConstraints);

        txtCheque.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        txtCheque.setName("Cheque"); // NOI18N
        txtCheque.setPreferredSize(new java.awt.Dimension(100, 28));
        txtCheque.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyTyped(java.awt.event.KeyEvent evt) {
                txtChequeKeyTyped(evt);
            }
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtChequeKeyReleased(evt);
            }
        });
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 2;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(2, 0, 0, 8);
        jPanel9.add(txtCheque, gridBagConstraints);

        lbCheque.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        lbCheque.setText("Cheque");
        lbCheque.setFont(new java.awt.Font("Arial", 1, 12)); // NOI18N
        lbCheque.setPreferredSize(new java.awt.Dimension(100, 18));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 2;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(2, 0, 0, 8);
        jPanel9.add(lbCheque, gridBagConstraints);

        lbTargeta.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        lbTargeta.setText("Tarjeta");
        lbTargeta.setFont(new java.awt.Font("Arial", 1, 12)); // NOI18N
        lbTargeta.setPreferredSize(new java.awt.Dimension(100, 18));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(2, 0, 0, 8);
        jPanel9.add(lbTargeta, gridBagConstraints);

        txtTargeta.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        txtTargeta.setName("Tarjeta"); // NOI18N
        txtTargeta.setPreferredSize(new java.awt.Dimension(100, 28));
        txtTargeta.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyTyped(java.awt.event.KeyEvent evt) {
                txtTargetaKeyTyped(evt);
            }
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtTargetaKeyReleased(evt);
            }
        });
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(2, 0, 0, 8);
        jPanel9.add(txtTargeta, gridBagConstraints);

        lbTransferencia.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        lbTransferencia.setText("Transferencia");
        lbTransferencia.setFont(new java.awt.Font("Arial", 1, 12)); // NOI18N
        lbTransferencia.setPreferredSize(new java.awt.Dimension(100, 18));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 3;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(2, 0, 0, 10);
        jPanel9.add(lbTransferencia, gridBagConstraints);

        txtTransferencia.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        txtTransferencia.setName("Transferencia"); // NOI18N
        txtTransferencia.setPreferredSize(new java.awt.Dimension(100, 28));
        txtTransferencia.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyTyped(java.awt.event.KeyEvent evt) {
                txtTransferenciaKeyTyped(evt);
            }
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtTransferenciaKeyReleased(evt);
            }
        });
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 3;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(2, 0, 0, 10);
        jPanel9.add(txtTransferencia, gridBagConstraints);

        lbTargeta1.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        lbTargeta1.setText("Retención fuente");
        lbTargeta1.setFont(new java.awt.Font("Arial", 1, 12)); // NOI18N
        lbTargeta1.setPreferredSize(new java.awt.Dimension(100, 18));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 2;
        gridBagConstraints.gridy = 4;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(2, 0, 0, 8);
        jPanel9.add(lbTargeta1, gridBagConstraints);

        txtFuente.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        txtFuente.setName("Tarjeta"); // NOI18N
        txtFuente.setPreferredSize(new java.awt.Dimension(100, 28));
        txtFuente.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyTyped(java.awt.event.KeyEvent evt) {
                txtFuenteKeyTyped(evt);
            }
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtFuenteKeyReleased(evt);
            }
        });
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 2;
        gridBagConstraints.gridy = 5;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(2, 0, 0, 8);
        jPanel9.add(txtFuente, gridBagConstraints);

        txtOtro.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        txtOtro.setName("Nota credito"); // NOI18N
        txtOtro.setPreferredSize(new java.awt.Dimension(100, 28));
        txtOtro.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyTyped(java.awt.event.KeyEvent evt) {
                txtOtroKeyTyped(evt);
            }
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtOtroKeyReleased(evt);
            }
        });
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 3;
        gridBagConstraints.gridy = 5;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(2, 0, 0, 10);
        jPanel9.add(txtOtro, gridBagConstraints);

        lbNC1.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        lbNC1.setText("Otros");
        lbNC1.setFont(new java.awt.Font("Arial", 1, 12)); // NOI18N
        lbNC1.setPreferredSize(new java.awt.Dimension(100, 18));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 3;
        gridBagConstraints.gridy = 4;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(2, 0, 0, 10);
        jPanel9.add(lbNC1, gridBagConstraints);

        txtNC.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        txtNC.setName("Nota credito"); // NOI18N
        txtNC.setPreferredSize(new java.awt.Dimension(100, 28));
        txtNC.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyTyped(java.awt.event.KeyEvent evt) {
                txtNCKeyTyped(evt);
            }
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtNCKeyReleased(evt);
            }
        });
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 3;
        gridBagConstraints.gridy = 7;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(2, 0, 6, 8);
        jPanel9.add(txtNC, gridBagConstraints);

        lbNC.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        lbNC.setText("Nota crédito");
        lbNC.setFont(new java.awt.Font("Arial", 1, 12)); // NOI18N
        lbNC.setPreferredSize(new java.awt.Dimension(100, 18));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 3;
        gridBagConstraints.gridy = 6;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 0, 0, 8);
        jPanel9.add(lbNC, gridBagConstraints);

        txtDescuentos.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        txtDescuentos.setName("Nota credito"); // NOI18N
        txtDescuentos.setPreferredSize(new java.awt.Dimension(100, 28));
        txtDescuentos.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyTyped(java.awt.event.KeyEvent evt) {
                txtDescuentosKeyTyped(evt);
            }
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtDescuentosKeyReleased(evt);
            }
        });
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 7;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(2, 10, 6, 8);
        jPanel9.add(txtDescuentos, gridBagConstraints);

        lbNC2.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        lbNC2.setText("Descuentos");
        lbNC2.setFont(new java.awt.Font("Arial", 1, 12)); // NOI18N
        lbNC2.setPreferredSize(new java.awt.Dimension(100, 18));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 6;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 0, 8);
        jPanel9.add(lbNC2, gridBagConstraints);

        lbComprobante.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        lbComprobante.setText("Número de comprobante");
        lbComprobante.setFont(new java.awt.Font("Arial", 1, 12)); // NOI18N
        lbComprobante.setPreferredSize(new java.awt.Dimension(10, 18));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 6;
        gridBagConstraints.gridwidth = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets = new java.awt.Insets(10, 0, 0, 8);
        jPanel9.add(lbComprobante, gridBagConstraints);

        txtComprobante.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        txtComprobante.setName("Comprobante"); // NOI18N
        txtComprobante.setPreferredSize(new java.awt.Dimension(10, 28));
        txtComprobante.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyTyped(java.awt.event.KeyEvent evt) {
                txtComprobanteKeyTyped(evt);
            }
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtComprobanteKeyReleased(evt);
            }
        });
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 7;
        gridBagConstraints.gridwidth = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets = new java.awt.Insets(2, 0, 6, 8);
        jPanel9.add(txtComprobante, gridBagConstraints);

        javax.swing.GroupLayout pnlAbonosLayout = new javax.swing.GroupLayout(pnlAbonos);
        pnlAbonos.setLayout(pnlAbonosLayout);
        pnlAbonosLayout.setHorizontalGroup(
            pnlAbonosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlAbonosLayout.createSequentialGroup()
                .addGap(4, 4, 4)
                .addGroup(pnlAbonosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jPanel7, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jSeparator1)
                    .addComponent(jPanel9, javax.swing.GroupLayout.DEFAULT_SIZE, 471, Short.MAX_VALUE))
                .addContainerGap())
        );
        pnlAbonosLayout.setVerticalGroup(
            pnlAbonosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlAbonosLayout.createSequentialGroup()
                .addComponent(jPanel7, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(4, 4, 4)
                .addComponent(jSeparator1, javax.swing.GroupLayout.PREFERRED_SIZE, 5, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, 0)
                .addComponent(jPanel9, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(10, 10, 10))
        );

        pnlSaldo.setTitulo("Resumen del abono");

        txtSaldo.setEditable(false);
        txtSaldo.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        txtSaldo.setFont(new java.awt.Font("Arial", 0, 24)); // NOI18N
        txtSaldo.setName("CC/NIT"); // NOI18N
        txtSaldo.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyTyped(java.awt.event.KeyEvent evt) {
                txtSaldoKeyTyped(evt);
            }
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtSaldoKeyReleased(evt);
            }
        });

        lbNit24.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        lbNit24.setText("Saldo después del abono");
        lbNit24.setFont(new java.awt.Font("Arial", 1, 12)); // NOI18N

        lbNit25.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        lbNit25.setText("Saldo actual");
        lbNit25.setFont(new java.awt.Font("Arial", 1, 12)); // NOI18N

        txtSaldoTotal.setEditable(false);
        txtSaldoTotal.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        txtSaldoTotal.setFont(new java.awt.Font("Arial", 0, 24)); // NOI18N
        txtSaldoTotal.setName("CC/NIT"); // NOI18N
        txtSaldoTotal.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyTyped(java.awt.event.KeyEvent evt) {
                txtSaldoTotalKeyTyped(evt);
            }
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtSaldoTotalKeyReleased(evt);
            }
        });

        lbNit26.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        lbNit26.setText("Saldo cuentas seleccionadas");
        lbNit26.setFont(new java.awt.Font("Arial", 1, 12)); // NOI18N

        txtSaldoCuentas.setEditable(false);
        txtSaldoCuentas.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        txtSaldoCuentas.setText("0");
        txtSaldoCuentas.setFont(new java.awt.Font("Arial", 0, 24)); // NOI18N
        txtSaldoCuentas.setName("CC/NIT"); // NOI18N
        txtSaldoCuentas.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyTyped(java.awt.event.KeyEvent evt) {
                txtSaldoCuentasKeyTyped(evt);
            }
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtSaldoCuentasKeyReleased(evt);
            }
        });

        jPanel11.setBackground(new java.awt.Color(255, 255, 255));

        btnGuardarAbono.setText("GUARDAR  ");
        btnGuardarAbono.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnGuardarAbonoActionPerformed(evt);
            }
        });

        btnVolver.setText("VOLVER");
        btnVolver.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnVolverActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel11Layout = new javax.swing.GroupLayout(jPanel11);
        jPanel11.setLayout(jPanel11Layout);
        jPanel11Layout.setHorizontalGroup(
            jPanel11Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel11Layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(btnVolver, javax.swing.GroupLayout.PREFERRED_SIZE, 132, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(8, 8, 8)
                .addComponent(btnGuardarAbono, javax.swing.GroupLayout.PREFERRED_SIZE, 154, javax.swing.GroupLayout.PREFERRED_SIZE))
        );
        jPanel11Layout.setVerticalGroup(
            jPanel11Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel11Layout.createSequentialGroup()
                .addGap(3, 3, 3)
                .addGroup(jPanel11Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(btnVolver, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(btnGuardarAbono, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(5, 5, 5))
        );

        txtAbonado.setEditable(false);
        txtAbonado.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        txtAbonado.setName("CC/NIT"); // NOI18N
        txtAbonado.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyTyped(java.awt.event.KeyEvent evt) {
                txtAbonadoKeyTyped(evt);
            }
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtAbonadoKeyReleased(evt);
            }
        });

        lbAbonado.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        lbAbonado.setText("Abonado");
        lbAbonado.setFont(new java.awt.Font("Arial", 1, 12)); // NOI18N

        lbPendiente.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        lbPendiente.setText("Pendiente");
        lbPendiente.setFont(new java.awt.Font("Arial", 1, 12)); // NOI18N

        txtPendiente.setEditable(false);
        txtPendiente.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        txtPendiente.setName("CC/NIT"); // NOI18N
        txtPendiente.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyTyped(java.awt.event.KeyEvent evt) {
                txtPendienteKeyTyped(evt);
            }
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtPendienteKeyReleased(evt);
            }
        });

        lbNit27.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        lbNit27.setText("Total abonado con este pago");
        lbNit27.setFont(new java.awt.Font("Arial", 1, 12)); // NOI18N

        txtTotalAbonos.setEditable(false);
        txtTotalAbonos.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        txtTotalAbonos.setFont(new java.awt.Font("Arial", 0, 24)); // NOI18N
        txtTotalAbonos.setName("CC/NIT"); // NOI18N
        txtTotalAbonos.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyTyped(java.awt.event.KeyEvent evt) {
                txtTotalAbonosKeyTyped(evt);
            }
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtTotalAbonosKeyReleased(evt);
            }
        });

        javax.swing.GroupLayout pnlSaldoLayout = new javax.swing.GroupLayout(pnlSaldo);
        pnlSaldo.setLayout(pnlSaldoLayout);
        pnlSaldoLayout.setHorizontalGroup(
            pnlSaldoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlSaldoLayout.createSequentialGroup()
                .addGap(8, 8, 8)
                .addGroup(pnlSaldoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(pnlSaldoLayout.createSequentialGroup()
                        .addGroup(pnlSaldoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(lbAbonado, 120, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(txtAbonado, 120, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(lbNit25, 120, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(txtSaldoTotal, 120, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(lbNit24, 120, 198, Short.MAX_VALUE)
                            .addComponent(txtSaldo, 120, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                        .addGap(10, 10, 10)
                        .addGroup(pnlSaldoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(lbPendiente, 120, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(txtPendiente, 120, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(lbNit27, 120, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(txtTotalAbonos, 120, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(lbNit26, 120, 222, Short.MAX_VALUE)
                            .addComponent(txtSaldoCuentas, 120, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
                    .addComponent(jPanel11, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(8, 8, 8))
        );
        pnlSaldoLayout.setVerticalGroup(
            pnlSaldoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlSaldoLayout.createSequentialGroup()
                .addGap(4, 4, 4)
                .addGroup(pnlSaldoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lbAbonado, javax.swing.GroupLayout.PREFERRED_SIZE, 18, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lbPendiente, javax.swing.GroupLayout.PREFERRED_SIZE, 18, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(2, 2, 2)
                .addGroup(pnlSaldoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(txtAbonado, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtPendiente, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(10, 10, 10)
                .addGroup(pnlSaldoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lbNit25, javax.swing.GroupLayout.PREFERRED_SIZE, 18, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lbNit27, javax.swing.GroupLayout.PREFERRED_SIZE, 18, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(2, 2, 2)
                .addGroup(pnlSaldoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(txtSaldoTotal, javax.swing.GroupLayout.PREFERRED_SIZE, 44, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtTotalAbonos, javax.swing.GroupLayout.PREFERRED_SIZE, 44, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(10, 10, 10)
                .addGroup(pnlSaldoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lbNit24, javax.swing.GroupLayout.PREFERRED_SIZE, 18, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lbNit26, javax.swing.GroupLayout.PREFERRED_SIZE, 18, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(2, 2, 2)
                .addGroup(pnlSaldoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(txtSaldo, javax.swing.GroupLayout.PREFERRED_SIZE, 44, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtSaldoCuentas, javax.swing.GroupLayout.PREFERRED_SIZE, 44, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(12, 12, 12)
                .addComponent(jPanel11, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(6, 6, 6))
        );

        tblCartera.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {},
                {},
                {},
                {}
            },
            new String [] {

            }
        ));
        tblCartera.setFont(new java.awt.Font("Arial", 0, 18)); // NOI18N
        tblCartera.setRowHeight(24);
        tblCartera.getTableHeader().setReorderingAllowed(false);
        tblCartera.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tblCarteraMouseClicked(evt);
            }
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                tblCarteraMouseEntered(evt);
            }
            public void mousePressed(java.awt.event.MouseEvent evt) {
                tblCarteraMousePressed(evt);
            }
        });
        jScrollPane3.setViewportView(tblCartera);

        lbAbono.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lbAbono.setText("Abono No.");
        lbAbono.setFont(new java.awt.Font("Arial", 1, 16)); // NOI18N

        txtNoAbono.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));
        txtNoAbono.setForeground(new java.awt.Color(255, 0, 0));
        txtNoAbono.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        txtNoAbono.setText("3");
        txtNoAbono.setFont(new java.awt.Font("Arial", 1, 20)); // NOI18N

        javax.swing.GroupLayout pnlFormularioLayout = new javax.swing.GroupLayout(pnlFormulario);
        pnlFormulario.setLayout(pnlFormularioLayout);
        pnlFormularioLayout.setHorizontalGroup(
            pnlFormularioLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlFormularioLayout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addGroup(pnlFormularioLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jScrollPane3)
                    .addGroup(pnlFormularioLayout.createSequentialGroup()
                        .addComponent(pnlDatos, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addGroup(pnlFormularioLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(lbAbono, javax.swing.GroupLayout.PREFERRED_SIZE, 130, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(txtNoAbono, javax.swing.GroupLayout.PREFERRED_SIZE, 130, javax.swing.GroupLayout.PREFERRED_SIZE)))
                    .addGroup(pnlFormularioLayout.createSequentialGroup()
                        .addComponent(pnlAbonos, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(pnlSaldo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap())
        );
        pnlFormularioLayout.setVerticalGroup(
            pnlFormularioLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlFormularioLayout.createSequentialGroup()
                .addGap(10, 10, 10)
                .addGroup(pnlFormularioLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(pnlFormularioLayout.createSequentialGroup()
                        .addComponent(lbAbono, javax.swing.GroupLayout.PREFERRED_SIZE, 24, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(2, 2, 2)
                        .addComponent(txtNoAbono, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(pnlDatos, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(pnlFormularioLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(pnlSaldo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(pnlAbonos, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(12, 12, 12)
                .addComponent(jScrollPane3, javax.swing.GroupLayout.DEFAULT_SIZE, 193, Short.MAX_VALUE)
                .addContainerGap())
        );

        scrFormulario.setViewportView(pnlFormulario);

        jTabbedPane1.addTab("Generar abono", scrFormulario);

        jPanel2.setBackground(new java.awt.Color(255, 255, 255));

        tblRegistros.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "NUMERO", "FECHA", "NIT CLIENTE", "VENDEDOR", "ESTADO", "ID", "TERMINAL", "CUOTAS", "Saldo"
            }
        ) {
            Class[] types = new Class [] {
                java.lang.Object.class, java.lang.Object.class, java.lang.Object.class, java.lang.Object.class, java.lang.Object.class, java.lang.Object.class, java.lang.Object.class, java.lang.Boolean.class, java.lang.Object.class
            };
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false, false, true, false
            };

            public Class getColumnClass(int columnIndex) {
                return types [columnIndex];
            }

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tblRegistros.setFont(new java.awt.Font("Arial", 0, 17)); // NOI18N
        tblRegistros.setRowHeight(24);
        tblRegistros.getTableHeader().setReorderingAllowed(false);
        tblRegistros.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tblRegistrosMouseClicked(evt);
            }
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                tblRegistrosMouseEntered(evt);
            }
            public void mousePressed(java.awt.event.MouseEvent evt) {
                tblRegistrosMousePressed(evt);
            }
            public void mouseReleased(java.awt.event.MouseEvent evt) {
                tblRegistrosMouseReleased(evt);
            }
        });
        jScrollPane1.setViewportView(tblRegistros);
        if (tblRegistros.getColumnModel().getColumnCount() > 0) {
            tblRegistros.getColumnModel().getColumn(0).setMinWidth(100);
            tblRegistros.getColumnModel().getColumn(0).setPreferredWidth(100);
            tblRegistros.getColumnModel().getColumn(0).setMaxWidth(100);
            tblRegistros.getColumnModel().getColumn(5).setMinWidth(0);
            tblRegistros.getColumnModel().getColumn(5).setPreferredWidth(0);
            tblRegistros.getColumnModel().getColumn(5).setMaxWidth(0);
            tblRegistros.getColumnModel().getColumn(7).setMinWidth(0);
            tblRegistros.getColumnModel().getColumn(7).setPreferredWidth(0);
            tblRegistros.getColumnModel().getColumn(7).setMaxWidth(0);
        }

        btnActualizar.setText("Actualizar");
        btnActualizar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnActualizarActionPerformed(evt);
            }
        });

        btnBuscarCuentaPendiente.setText("Abonar");
        btnBuscarCuentaPendiente.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnBuscarCuentaPendienteActionPerformed(evt);
            }
        });

        lbNit6.setText("Tipo de cartera");
        lbNit6.setFont(new java.awt.Font("Arial", 1, 13)); // NOI18N

        cmbTipo.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "CUENTAS POR COBRAR", "DOMICILIOS POR COBRAR", "CUENTAS POR PAGAR" }));
        cmbTipo.setFont(new java.awt.Font("Arial", 1, 14)); // NOI18N
        cmbTipo.addItemListener(new java.awt.event.ItemListener() {
            public void itemStateChanged(java.awt.event.ItemEvent evt) {
                cmbTipoItemStateChanged(evt);
            }
        });

        jPanel1.setTitulo("Filtros");

        jPanel12.setBackground(new java.awt.Color(255, 255, 255));

        lbNit4.setText("Cliente");
        lbNit4.setFont(new java.awt.Font("Arial", 1, 12)); // NOI18N

        lbVendedor.setText("Vendedor");
        lbVendedor.setFont(new java.awt.Font("Arial", 1, 12)); // NOI18N

        txtNombreFiltro.setFont(new java.awt.Font("Arial", 0, 12)); // NOI18N
        txtNombreFiltro.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtNombreFiltroActionPerformed(evt);
            }
        });
        txtNombreFiltro.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtNombreFiltroKeyReleased(evt);
            }
        });

        txtVendedorFiltro.setFont(new java.awt.Font("Arial", 0, 12)); // NOI18N
        txtVendedorFiltro.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtVendedorFiltroKeyReleased(evt);
            }
            public void keyTyped(java.awt.event.KeyEvent evt) {
                txtVendedorFiltroKeyTyped(evt);
            }
        });

        lbNit3.setText("NIT cliente");
        lbNit3.setFont(new java.awt.Font("Arial", 1, 12)); // NOI18N

        lbNit2.setText("Número factura");
        lbNit2.setFont(new java.awt.Font("Arial", 1, 12)); // NOI18N

        txtConsecutivo.setFont(new java.awt.Font("Arial", 0, 12)); // NOI18N
        txtConsecutivo.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtConsecutivoKeyReleased(evt);
            }
        });

        txtDocumentoFiltro.setFont(new java.awt.Font("Arial", 0, 12)); // NOI18N
        txtDocumentoFiltro.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtDocumentoFiltroKeyReleased(evt);
            }
        });

        lbNit5.setText("Estado");
        lbNit5.setFont(new java.awt.Font("Arial", 1, 12)); // NOI18N

        lbNit7.setText("Otro consecutivo");
        lbNit7.setFont(new java.awt.Font("Arial", 1, 12)); // NOI18N

        txtConseManual.setFont(new java.awt.Font("Arial", 0, 12)); // NOI18N
        txtConseManual.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtConseManualKeyReleased(evt);
            }
        });

        jComboBox1.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "TODAS", "VENCIDA", "ALERTA", "OK" }));
        jComboBox1.setFont(new java.awt.Font("Arial", 0, 12)); // NOI18N
        jComboBox1.addItemListener(new java.awt.event.ItemListener() {
            public void itemStateChanged(java.awt.event.ItemEvent evt) {
                jComboBox1ItemStateChanged(evt);
            }
        });

        lbMes.setText("Mes");
        lbMes.setFont(new java.awt.Font("Arial", 1, 12)); // NOI18N

        txtMes.setFont(new java.awt.Font("Arial", 0, 12)); // NOI18N
        txtMes.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtMesKeyReleased(evt);
            }
        });

        lbPlaca.setText("Placa");
        lbPlaca.setFont(new java.awt.Font("Arial", 1, 12)); // NOI18N

        txtPlaca.setFont(new java.awt.Font("Arial", 0, 12)); // NOI18N
        txtPlaca.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtPlacaKeyReleased(evt);
            }
        });

        javax.swing.GroupLayout jPanel12Layout = new javax.swing.GroupLayout(jPanel12);
        jPanel12.setLayout(jPanel12Layout);
        jPanel12Layout.setHorizontalGroup(
            jPanel12Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel12Layout.createSequentialGroup()
                .addGroup(jPanel12Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lbNit4, 90, 221, Short.MAX_VALUE)
                    .addComponent(txtNombreFiltro, 90, 221, Short.MAX_VALUE)
                    .addComponent(lbVendedor, 90, 221, Short.MAX_VALUE)
                    .addComponent(txtVendedorFiltro, 90, 221, Short.MAX_VALUE))
                .addGap(14, 14, 14)
                .addGroup(jPanel12Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lbNit3, 90, 221, Short.MAX_VALUE)
                    .addComponent(txtDocumentoFiltro, 90, 221, Short.MAX_VALUE)
                    .addComponent(lbNit7, 90, 221, Short.MAX_VALUE)
                    .addComponent(txtConseManual, 90, 221, Short.MAX_VALUE))
                .addGap(14, 14, 14)
                .addGroup(jPanel12Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lbNit2, 90, 221, Short.MAX_VALUE)
                    .addComponent(txtConsecutivo, 90, 221, Short.MAX_VALUE)
                    .addComponent(lbPlaca, 90, 221, Short.MAX_VALUE)
                    .addComponent(txtPlaca, 90, 221, Short.MAX_VALUE))
                .addGap(14, 14, 14)
                .addGroup(jPanel12Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lbNit5, 90, 220, Short.MAX_VALUE)
                    .addComponent(jComboBox1, 90, 220, Short.MAX_VALUE)
                    .addComponent(lbMes, 90, 220, Short.MAX_VALUE)
                    .addComponent(txtMes, 90, 220, Short.MAX_VALUE)))
        );
        jPanel12Layout.setVerticalGroup(
            jPanel12Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel12Layout.createSequentialGroup()
                .addGap(4, 4, 4)
                .addGroup(jPanel12Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lbNit4, javax.swing.GroupLayout.PREFERRED_SIZE, 18, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lbNit3, javax.swing.GroupLayout.PREFERRED_SIZE, 18, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lbNit2, javax.swing.GroupLayout.PREFERRED_SIZE, 18, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lbNit5, javax.swing.GroupLayout.PREFERRED_SIZE, 18, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(2, 2, 2)
                .addGroup(jPanel12Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(txtNombreFiltro, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtDocumentoFiltro, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtConsecutivo, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jComboBox1, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(6, 6, 6)
                .addGroup(jPanel12Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lbVendedor, javax.swing.GroupLayout.PREFERRED_SIZE, 18, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lbNit7, javax.swing.GroupLayout.PREFERRED_SIZE, 18, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lbPlaca, javax.swing.GroupLayout.PREFERRED_SIZE, 18, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lbMes, javax.swing.GroupLayout.PREFERRED_SIZE, 18, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(2, 2, 2)
                .addGroup(jPanel12Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(txtVendedorFiltro, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtConseManual, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtPlaca, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtMes, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(4, 4, 4))
        );

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jPanel12, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addComponent(jPanel12, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(10, 10, 10))
        );

        btnFacturar.setText("Facturar");
        btnFacturar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnFacturarActionPerformed(evt);
            }
        });

        txtTotalizado.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        txtTotalizado.setText("TOTALIZADO DOMICILIOS: 0");
        txtTotalizado.setFont(new java.awt.Font("Arial", 1, 18)); // NOI18N

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addComponent(lbNit6, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(8, 8, 8)
                        .addComponent(cmbTipo, javax.swing.GroupLayout.PREFERRED_SIZE, 260, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 450, Short.MAX_VALUE)
                        .addComponent(btnActualizar, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jScrollPane1)
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 295, Short.MAX_VALUE)
                        .addComponent(txtTotalizado, 0, 360, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(12, 12, 12)
                        .addComponent(btnBuscarCuentaPendiente, javax.swing.GroupLayout.PREFERRED_SIZE, 140, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(8, 8, 8)
                        .addComponent(btnFacturar, javax.swing.GroupLayout.PREFERRED_SIZE, 140, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(12, 12, 12))
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGap(10, 10, 10)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                    .addComponent(lbNit6, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(cmbTipo, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnActualizar, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(8, 8, 8)
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(10, 10, 10)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 337, Short.MAX_VALUE)
                .addGap(10, 10, 10)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                    .addComponent(btnBuscarCuentaPendiente, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnFacturar, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtTotalizado, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, 39, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(12, 12, 12))
        );

        jTabbedPane1.addTab("Lista cuentas pendientes", jPanel2);

        pnlFormulario1.setBackground(new java.awt.Color(255, 255, 255));

        jPanel6.setTitulo("Datos personales");

        txtCelular.setEditable(false);
        txtCelular.setName("Celular"); // NOI18N

        txtTelefono.setEditable(false);
        txtTelefono.setName("Teléfono"); // NOI18N

        lbTelefono.setText("Teléfono");
        lbTelefono.setFont(new java.awt.Font("Arial", 1, 12)); // NOI18N

        lbCelular.setText("Celular");
        lbCelular.setFont(new java.awt.Font("Arial", 1, 12)); // NOI18N

        lbRazon.setText("Nombre");
        lbRazon.setFont(new java.awt.Font("Arial", 1, 12)); // NOI18N

        txtDireccion.setEditable(false);
        txtDireccion.setName("Dirección"); // NOI18N

        lbDireccion.setText("Dirección");
        lbDireccion.setFont(new java.awt.Font("Arial", 1, 12)); // NOI18N

        lbNit1.setText("Documento");
        lbNit1.setFont(new java.awt.Font("Arial", 1, 12)); // NOI18N

        txtNombre1.setEditable(false);
        txtNombre1.setName("Razón social"); // NOI18N

        txtNumeroDocumento.setEditable(false);
        txtNumeroDocumento.setName("CC/NIT"); // NOI18N
        txtNumeroDocumento.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtNumeroDocumentoKeyReleased(evt);
            }
        });

        txtTipo.setEditable(false);

        javax.swing.GroupLayout jPanel6Layout = new javax.swing.GroupLayout(jPanel6);
        jPanel6.setLayout(jPanel6Layout);
        jPanel6Layout.setHorizontalGroup(
            jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel6Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel6Layout.createSequentialGroup()
                        .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(lbNit1, 70, 90, 90)
                            .addComponent(txtTipo, 70, 90, 90))
                        .addGap(4, 4, 4)
                        .addComponent(txtNumeroDocumento, 120, 287, Short.MAX_VALUE)
                        .addGap(12, 12, 12)
                        .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(lbRazon, 200, 532, Short.MAX_VALUE)
                            .addComponent(txtNombre1, 200, 532, Short.MAX_VALUE)))
                    .addGroup(jPanel6Layout.createSequentialGroup()
                        .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(lbTelefono, 120, 217, Short.MAX_VALUE)
                            .addComponent(txtTelefono, 120, 217, Short.MAX_VALUE))
                        .addGap(12, 12, 12)
                        .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(lbCelular, 120, 218, Short.MAX_VALUE)
                            .addComponent(txtCelular, 120, 218, Short.MAX_VALUE))
                        .addGap(12, 12, 12)
                        .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(lbDireccion, 200, 466, Short.MAX_VALUE)
                            .addComponent(txtDireccion, 200, 466, Short.MAX_VALUE))))
                .addContainerGap())
        );
        jPanel6Layout.setVerticalGroup(
            jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel6Layout.createSequentialGroup()
                .addGap(4, 4, 4)
                .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lbNit1, javax.swing.GroupLayout.PREFERRED_SIZE, 18, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lbRazon, javax.swing.GroupLayout.PREFERRED_SIZE, 18, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(2, 2, 2)
                .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(txtTipo, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtNumeroDocumento, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtNombre1, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(8, 8, 8)
                .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lbTelefono, javax.swing.GroupLayout.PREFERRED_SIZE, 18, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lbCelular, javax.swing.GroupLayout.PREFERRED_SIZE, 18, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lbDireccion, javax.swing.GroupLayout.PREFERRED_SIZE, 18, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(2, 2, 2)
                .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(txtTelefono, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtCelular, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtDireccion, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(6, 6, 6))
        );

        jPanel4.setTitulo("Datos del crédito");

        lbCelular1.setText("Fecha primer pago");
        lbCelular1.setFont(new java.awt.Font("Arial", 1, 12)); // NOI18N

        lbRazon1.setText("Valor financiado");
        lbRazon1.setFont(new java.awt.Font("Arial", 1, 12)); // NOI18N

        txtValorAprovado.setEditable(false);
        txtValorAprovado.setName("Razón social"); // NOI18N
        txtValorAprovado.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtValorAprovadoKeyReleased(evt);
            }
            public void keyTyped(java.awt.event.KeyEvent evt) {
                txtValorAprovadoKeyTyped(evt);
            }
        });

        lbTelefono3.setText("Número de cuotas");
        lbTelefono3.setFont(new java.awt.Font("Arial", 1, 12)); // NOI18N

        txtCuotas.setEditable(false);
        txtCuotas.setText("0");

        lbDireccion3.setText("Interés por cuota (%)");
        lbDireccion3.setFont(new java.awt.Font("Arial", 1, 12)); // NOI18N

        txtInteres.setEditable(false);
        txtInteres.setText("0");

        txtFechaDesenvolso.setEditable(false);
        txtFechaDesenvolso.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtFechaDesenvolsoKeyReleased(evt);
            }
            public void keyTyped(java.awt.event.KeyEvent evt) {
                txtFechaDesenvolsoKeyTyped(evt);
            }
        });

        lbTelefono5.setText("Cuotas pagadas");
        lbTelefono5.setFont(new java.awt.Font("Arial", 1, 12)); // NOI18N

        txtCuotas1.setEditable(false);
        txtCuotas1.setText("0");

        lbNit12.setText("No. crédito");
        lbNit12.setFont(new java.awt.Font("Arial", 1, 12)); // NOI18N

        txtContrato.setEditable(false);
        txtContrato.setName("Empresa"); // NOI18N

        lbRazon2.setText("Vendedor");
        lbRazon2.setFont(new java.awt.Font("Arial", 1, 12)); // NOI18N

        txtVendedor.setEditable(false);
        txtVendedor.setName("Razón social"); // NOI18N

        javax.swing.GroupLayout jPanel4Layout = new javax.swing.GroupLayout(jPanel4);
        jPanel4.setLayout(jPanel4Layout);
        jPanel4Layout.setHorizontalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel4Layout.createSequentialGroup()
                        .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(lbNit12, 120, 254, Short.MAX_VALUE)
                            .addComponent(txtContrato, 120, 254, Short.MAX_VALUE))
                        .addGap(12, 12, 12)
                        .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(lbRazon2, 160, 393, Short.MAX_VALUE)
                            .addComponent(txtVendedor, 160, 393, Short.MAX_VALUE))
                        .addGap(12, 12, 12)
                        .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(lbCelular1, 120, 254, Short.MAX_VALUE)
                            .addComponent(txtFechaDesenvolso, 120, 254, Short.MAX_VALUE)))
                    .addGroup(jPanel4Layout.createSequentialGroup()
                        .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(lbRazon1, 120, 235, Short.MAX_VALUE)
                            .addComponent(txtValorAprovado, 120, 235, Short.MAX_VALUE))
                        .addGap(12, 12, 12)
                        .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(lbTelefono3, 100, 208, Short.MAX_VALUE)
                            .addComponent(txtCuotas, 100, 208, Short.MAX_VALUE))
                        .addGap(12, 12, 12)
                        .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(lbTelefono5, 100, 210, Short.MAX_VALUE)
                            .addComponent(txtCuotas1, 100, 210, Short.MAX_VALUE))
                        .addGap(12, 12, 12)
                        .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(lbDireccion3, 120, 236, Short.MAX_VALUE)
                            .addComponent(txtInteres, 120, 236, Short.MAX_VALUE))))
                .addContainerGap())
        );
        jPanel4Layout.setVerticalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addGap(4, 4, 4)
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lbNit12, javax.swing.GroupLayout.PREFERRED_SIZE, 18, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lbRazon2, javax.swing.GroupLayout.PREFERRED_SIZE, 18, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lbCelular1, javax.swing.GroupLayout.PREFERRED_SIZE, 18, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(2, 2, 2)
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(txtContrato, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtVendedor, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtFechaDesenvolso, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(8, 8, 8)
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lbRazon1, javax.swing.GroupLayout.PREFERRED_SIZE, 18, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lbTelefono3, javax.swing.GroupLayout.PREFERRED_SIZE, 18, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lbTelefono5, javax.swing.GroupLayout.PREFERRED_SIZE, 18, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lbDireccion3, javax.swing.GroupLayout.PREFERRED_SIZE, 18, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(2, 2, 2)
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(txtValorAprovado, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtCuotas, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtCuotas1, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtInteres, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(5, 5, 5))
        );

        tblCuotas.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Cuota", "Fecha de pago", "Valor cuota", "Fecha abono", "Situación", "Mora", "Pendiente", "Saldo atrasado", "Saldo en mora", "Estado", "Este abono"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, true, false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tblCuotas.setFont(new java.awt.Font("Arial", 0, 15)); // NOI18N
        tblCuotas.setRowHeight(24);
        tblCuotas.getTableHeader().setReorderingAllowed(false);
        tblCuotas.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                tblCuotasKeyReleased(evt);
            }
        });
        jScrollPane2.setViewportView(tblCuotas);
        if (tblCuotas.getColumnModel().getColumnCount() > 0) {
            tblCuotas.getColumnModel().getColumn(0).setMinWidth(70);
            tblCuotas.getColumnModel().getColumn(0).setPreferredWidth(70);
            tblCuotas.getColumnModel().getColumn(0).setMaxWidth(70);
            tblCuotas.getColumnModel().getColumn(1).setMinWidth(100);
            tblCuotas.getColumnModel().getColumn(1).setPreferredWidth(100);
            tblCuotas.getColumnModel().getColumn(1).setMaxWidth(100);
        }

        pnlResumenCredito.setTitulo("Resumen del abono");

        lbDireccion4.setText("Saldo del crédito");
        lbDireccion4.setFont(new java.awt.Font("Arial", 1, 13)); // NOI18N

        txtTotalIntereses.setEditable(false);
        txtTotalIntereses.setFont(new java.awt.Font("Arial", 0, 22)); // NOI18N
        txtTotalIntereses.setName("Dirección"); // NOI18N
        txtTotalIntereses.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtTotalInteresesKeyReleased(evt);
            }
        });

        lbTelefono4.setText("Valor a abonar");
        lbTelefono4.setFont(new java.awt.Font("Arial", 1, 13)); // NOI18N
        lbTelefono4.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                lbTelefono4KeyReleased(evt);
            }
        });

        txtAbonar.setEditable(false);
        txtAbonar.setText("0");
        txtAbonar.setFont(new java.awt.Font("Arial", 0, 22)); // NOI18N
        txtAbonar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtAbonarActionPerformed(evt);
            }
        });
        txtAbonar.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtAbonarKeyReleased(evt);
            }
        });

        btnBuscTerceros2.setText("VOLVER");
        btnBuscTerceros2.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnBuscTerceros2ActionPerformed(evt);
            }
        });

        btnGuardarAbonoCredito.setText("GUARDAR ABONO");
        btnGuardarAbonoCredito.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnGuardarAbonoCreditoActionPerformed(evt);
            }
        });

        btnGenerarCertificado.setText("CERTIFICADO");
        btnGenerarCertificado.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnGenerarCertificadoActionPerformed(evt);
            }
        });

        btnGenerarEstadoCuenta.setText("ESTADO CUENTA");
        btnGenerarEstadoCuenta.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnGenerarEstadoCuentaActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout pnlResumenCreditoLayout = new javax.swing.GroupLayout(pnlResumenCredito);
        pnlResumenCredito.setLayout(pnlResumenCreditoLayout);
        pnlResumenCreditoLayout.setHorizontalGroup(
            pnlResumenCreditoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlResumenCreditoLayout.createSequentialGroup()
                .addGap(6, 6, 6)
                .addGroup(pnlResumenCreditoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lbDireccion4, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(txtTotalIntereses, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(lbTelefono4, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(txtAbonar, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(pnlResumenCreditoLayout.createSequentialGroup()
                        .addComponent(btnBuscTerceros2, 100, 140, Short.MAX_VALUE)
                        .addGap(8, 8, 8)
                        .addComponent(btnGuardarAbonoCredito, 100, 140, Short.MAX_VALUE))
                    .addGroup(pnlResumenCreditoLayout.createSequentialGroup()
                        .addComponent(btnGenerarCertificado, 100, 140, Short.MAX_VALUE)
                        .addGap(8, 8, 8)
                        .addComponent(btnGenerarEstadoCuenta, 100, 140, Short.MAX_VALUE)))
                .addGap(6, 6, 6))
        );
        pnlResumenCreditoLayout.setVerticalGroup(
            pnlResumenCreditoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlResumenCreditoLayout.createSequentialGroup()
                .addGap(4, 4, 4)
                .addComponent(lbDireccion4, javax.swing.GroupLayout.PREFERRED_SIZE, 18, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(2, 2, 2)
                .addComponent(txtTotalIntereses, javax.swing.GroupLayout.PREFERRED_SIZE, 44, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(8, 8, 8)
                .addComponent(lbTelefono4, javax.swing.GroupLayout.PREFERRED_SIZE, 18, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(2, 2, 2)
                .addComponent(txtAbonar, javax.swing.GroupLayout.PREFERRED_SIZE, 44, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(12, 12, 12)
                .addGroup(pnlResumenCreditoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(btnBuscTerceros2, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnGuardarAbonoCredito, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(3, 3, 3)
                .addGroup(pnlResumenCreditoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(btnGenerarCertificado, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnGenerarEstadoCuenta, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(4, 4, 4))
        );

        jPanel8.setTitulo("Medios de pago");

        lbCreditoEfectivo.setText("Efectivo");
        lbCreditoEfectivo.setFont(new java.awt.Font("Arial", 1, 12)); // NOI18N

        txtCreditoEfectivo.setText("$ 0");
        txtCreditoEfectivo.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        txtCreditoEfectivo.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtMedioCreditoKeyReleased(evt);
            }
            public void keyTyped(java.awt.event.KeyEvent evt) {
                txtMedioCreditoKeyTyped(evt);
            }
        });

        lbCreditoTarjeta.setText("Tarjeta");
        lbCreditoTarjeta.setFont(new java.awt.Font("Arial", 1, 12)); // NOI18N

        txtCreditoTarjeta.setText("$ 0");
        txtCreditoTarjeta.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        txtCreditoTarjeta.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtMedioCreditoKeyReleased(evt);
            }
            public void keyTyped(java.awt.event.KeyEvent evt) {
                txtMedioCreditoKeyTyped(evt);
            }
        });

        lbCreditoCheque.setText("Cheque");
        lbCreditoCheque.setFont(new java.awt.Font("Arial", 1, 12)); // NOI18N

        txtCreditoCheque.setText("$ 0");
        txtCreditoCheque.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        txtCreditoCheque.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtMedioCreditoKeyReleased(evt);
            }
            public void keyTyped(java.awt.event.KeyEvent evt) {
                txtMedioCreditoKeyTyped(evt);
            }
        });

        lbCreditoNC.setText("Nota crédito");
        lbCreditoNC.setFont(new java.awt.Font("Arial", 1, 12)); // NOI18N

        txtCreditoNC.setText("$ 0");
        txtCreditoNC.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        txtCreditoNC.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtMedioCreditoKeyReleased(evt);
            }
            public void keyTyped(java.awt.event.KeyEvent evt) {
                txtMedioCreditoKeyTyped(evt);
            }
        });

        lbCreditoTransferencia.setText("Transferencia");
        lbCreditoTransferencia.setFont(new java.awt.Font("Arial", 1, 12)); // NOI18N

        txtCreditoTransferencia.setText("$ 0");
        txtCreditoTransferencia.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        txtCreditoTransferencia.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtMedioCreditoKeyReleased(evt);
            }
            public void keyTyped(java.awt.event.KeyEvent evt) {
                txtMedioCreditoKeyTyped(evt);
            }
        });

        javax.swing.GroupLayout jPanel8Layout = new javax.swing.GroupLayout(jPanel8);
        jPanel8.setLayout(jPanel8Layout);
        jPanel8Layout.setHorizontalGroup(
            jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel8Layout.createSequentialGroup()
                .addGap(6, 6, 6)
                .addGroup(jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lbCreditoEfectivo, 90, 149, Short.MAX_VALUE)
                    .addComponent(txtCreditoEfectivo, 90, 149, Short.MAX_VALUE))
                .addGap(8, 8, 8)
                .addGroup(jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lbCreditoTarjeta, 90, 149, Short.MAX_VALUE)
                    .addComponent(txtCreditoTarjeta, 90, 149, Short.MAX_VALUE))
                .addGap(8, 8, 8)
                .addGroup(jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lbCreditoCheque, 90, 149, Short.MAX_VALUE)
                    .addComponent(txtCreditoCheque, 90, 149, Short.MAX_VALUE))
                .addGap(8, 8, 8)
                .addGroup(jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lbCreditoTransferencia, 90, 150, Short.MAX_VALUE)
                    .addComponent(txtCreditoTransferencia, 90, 150, Short.MAX_VALUE))
                .addGap(8, 8, 8)
                .addGroup(jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lbCreditoNC, 90, 150, Short.MAX_VALUE)
                    .addComponent(txtCreditoNC, 90, 150, Short.MAX_VALUE))
                .addGap(6, 6, 6))
        );
        jPanel8Layout.setVerticalGroup(
            jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel8Layout.createSequentialGroup()
                .addGroup(jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lbCreditoEfectivo, javax.swing.GroupLayout.PREFERRED_SIZE, 18, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lbCreditoTarjeta, javax.swing.GroupLayout.PREFERRED_SIZE, 18, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lbCreditoCheque, javax.swing.GroupLayout.PREFERRED_SIZE, 18, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lbCreditoTransferencia, javax.swing.GroupLayout.PREFERRED_SIZE, 18, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lbCreditoNC, javax.swing.GroupLayout.PREFERRED_SIZE, 18, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(2, 2, 2)
                .addGroup(jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(txtCreditoEfectivo, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtCreditoTarjeta, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtCreditoCheque, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtCreditoTransferencia, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtCreditoNC, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(6, 6, 6))
        );

        javax.swing.GroupLayout pnlFormulario1Layout = new javax.swing.GroupLayout(pnlFormulario1);
        pnlFormulario1.setLayout(pnlFormulario1Layout);
        pnlFormulario1Layout.setHorizontalGroup(
            pnlFormulario1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlFormulario1Layout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addGroup(pnlFormulario1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jPanel6, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jPanel4, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(pnlFormulario1Layout.createSequentialGroup()
                        .addGroup(pnlFormulario1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jPanel8, 520, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(jScrollPane2, 520, 643, Short.MAX_VALUE))
                        .addGap(12, 12, 12)
                        .addComponent(pnlResumenCredito, 300, javax.swing.GroupLayout.DEFAULT_SIZE, 520)))
                .addGap(12, 12, 12))
        );
        pnlFormulario1Layout.setVerticalGroup(
            pnlFormulario1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlFormulario1Layout.createSequentialGroup()
                .addGap(10, 10, 10)
                .addComponent(jPanel6, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(8, 8, 8)
                .addComponent(jPanel4, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(10, 10, 10)
                .addGroup(pnlFormulario1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(pnlFormulario1Layout.createSequentialGroup()
                        .addComponent(jPanel8, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(10, 10, 10)
                        .addComponent(jScrollPane2, javax.swing.GroupLayout.DEFAULT_SIZE, 208, Short.MAX_VALUE))
                    .addGroup(pnlFormulario1Layout.createSequentialGroup()
                        .addComponent(pnlResumenCredito, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(0, 0, Short.MAX_VALUE)))
                .addGap(8, 8, 8))
        );

        jTabbedPane1.addTab("Abonos a crédito", pnlFormulario1);

        pnlInvisible.setBackground(new java.awt.Color(251, 252, 253));

        txtFactura.setEditable(false);
        txtFactura.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        txtFactura.setName("CC/NIT"); // NOI18N
        txtFactura.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtFacturaKeyReleased(evt);
            }
            public void keyTyped(java.awt.event.KeyEvent evt) {
                txtFacturaKeyTyped(evt);
            }
        });

        cmbListas.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "L1", "L2", "L3", "L4" }));
        cmbListas.addItemListener(new java.awt.event.ItemListener() {
            public void itemStateChanged(java.awt.event.ItemEvent evt) {
                cmbListasItemStateChanged(evt);
            }
        });
        cmbListas.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cmbListasActionPerformed(evt);
            }
        });

        txtBodega.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        txtBodega.setName("CC/NIT"); // NOI18N
        txtBodega.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtBodegaKeyReleased(evt);
            }
            public void keyTyped(java.awt.event.KeyEvent evt) {
                txtBodegaKeyTyped(evt);
            }
        });

        javax.swing.GroupLayout pnlInvisibleLayout = new javax.swing.GroupLayout(pnlInvisible);
        pnlInvisible.setLayout(pnlInvisibleLayout);
        pnlInvisibleLayout.setHorizontalGroup(
            pnlInvisibleLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlInvisibleLayout.createSequentialGroup()
                .addGap(163, 163, 163)
                .addComponent(txtFactura, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(cmbListas, javax.swing.GroupLayout.PREFERRED_SIZE, 219, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(53, 53, 53)
                .addComponent(txtBodega, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(327, 327, 327))
        );
        pnlInvisibleLayout.setVerticalGroup(
            pnlInvisibleLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlInvisibleLayout.createSequentialGroup()
                .addGap(2, 2, 2)
                .addGroup(pnlInvisibleLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txtFactura, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(cmbListas, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtBodega, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(10, 10, 10))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jTabbedPane1)
                    .addComponent(pnlInvisible, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(0, 0, 0))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(jTabbedPane1)
                .addGap(0, 0, 0)
                .addComponent(pnlInvisible, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, 0))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void jComboBox1ItemStateChanged(java.awt.event.ItemEvent evt) {//GEN-FIRST:event_jComboBox1ItemStateChanged
        modelo = (DefaultTableModel) tblRegistros.getModel();
        modeloOrdenado = new TableRowSorter<>(modelo);
        tblRegistros.setRowSorter(modeloOrdenado);

        String opc = jComboBox1.getSelectedItem().toString();
        if (opc.equals("TODAS")) {
            opc = "";
        }
        modeloOrdenado.setRowFilter(RowFilter.regexFilter("(?i)" + opc, 8));
    }//GEN-LAST:event_jComboBox1ItemStateChanged

    private void btnBuscarCuentaPendienteActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBuscarCuentaPendienteActionPerformed
        buscarCuentaPendiente();
    }//GEN-LAST:event_btnBuscarCuentaPendienteActionPerformed

    private void btnActualizarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnActualizarActionPerformed
        cargarTabla();
    }//GEN-LAST:event_btnActualizarActionPerformed

    private void txtDocumentoFiltroKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtDocumentoFiltroKeyReleased
        modeloOrdenado.setRowFilter(RowFilter.regexFilter("(?i)" + txtDocumentoFiltro.getText(), 1));
        txtVendedorFiltro.setText("");
        txtConsecutivo.setText("");
        txtConseManual.setText("");
        txtPlaca.setText("");
        txtNombreFiltro.setText("");
        txtMes.setText("");
    }//GEN-LAST:event_txtDocumentoFiltroKeyReleased

    private void txtNombreFiltroKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtNombreFiltroKeyReleased
        modeloOrdenado.setRowFilter(RowFilter.regexFilter("(?i)" + txtNombreFiltro.getText(), 2));
        txtDocumentoFiltro.setText("");
        txtVendedorFiltro.setText("");
        txtConsecutivo.setText("");
        txtConseManual.setText("");
        txtPlaca.setText("");
        txtMes.setText("");
    }//GEN-LAST:event_txtNombreFiltroKeyReleased

    private void tblRegistrosMouseReleased(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tblRegistrosMouseReleased
        calcularDomicilios();
        seleccionarTipoDeFila(tblRegistros.getSelectedRow());
        txtConsecutivo.setText(consecutivoSinPrefijo(valorRegistro(tblRegistros.getSelectedRow(), 0)));
    }//GEN-LAST:event_tblRegistrosMouseReleased

    private void tblRegistrosMousePressed(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tblRegistrosMousePressed
        calcularDomicilios();
    }//GEN-LAST:event_tblRegistrosMousePressed

    private void tblRegistrosMouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tblRegistrosMouseEntered
        calcularDomicilios();
    }//GEN-LAST:event_tblRegistrosMouseEntered

    private void tblRegistrosMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tblRegistrosMouseClicked
        seleccionarTipoDeFila(tblRegistros.getSelectedRow());
        txtConsecutivo.setText(consecutivoSinPrefijo(valorRegistro(tblRegistros.getSelectedRow(), 0)));

        int columna = tblRegistros.columnAtPoint(evt.getPoint());
        boolean clicEnSeleccion = esDomicilios() && columna >= 0
                && tblRegistros.convertColumnIndexToModel(columna) == COL_REGISTRO_SELECCION_DOMICILIO;
        if (evt.getClickCount() == 2 && !clicEnSeleccion) {
            buscarCuentaPendiente();
        }

        calcularDomicilios();
    }//GEN-LAST:event_tblRegistrosMouseClicked

    private static final int COL_REGISTRO_SELECCION_DOMICILIO = 13;

    private void btnGuardarAbonoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnGuardarAbonoActionPerformed
        if (modoPagos) {
            if (rdAbonoFactura.isSelected()) {
                guardarPago();
            } else if (rdAbonoGeneral.isSelected()) {
                guardarPagoGeneral();
            }
            return;
        }
        if (rdAbonoFactura.isSelected()) {
            guardar();
        } else if (rdAbonoGeneral.isSelected()) {
            guardarGeneral();
        }
    }//GEN-LAST:event_btnGuardarAbonoActionPerformed

    private void txtSaldoKeyTyped(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtSaldoKeyTyped
        // TODO add your handling code here:
    }//GEN-LAST:event_txtSaldoKeyTyped

    private void txtSaldoKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtSaldoKeyReleased
        // TODO add your handling code here:
    }//GEN-LAST:event_txtSaldoKeyReleased

    private void txtOtroKeyTyped(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtOtroKeyTyped
        metodos.soloNum(evt);
    }//GEN-LAST:event_txtOtroKeyTyped

    private void txtOtroKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtOtroKeyReleased
        if (txtOtro.getText().equals("") || txtOtro.getText().equals(this.simbolo) || txtOtro.getText().equals(this.simbolo + " ")) {
            txtOtro.setText("0");
        }

        if (evt.getKeyCode() == KeyEvent.VK_ENTER) {
            txtOtro.requestFocus();
        } else {
            txtOtro.setText(big.setMoneda(big.getMoneda(txtOtro.getText())));
            calcularSaldo(txtOtro);
        }
    }//GEN-LAST:event_txtOtroKeyReleased

    private void txtIcaKeyTyped(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtIcaKeyTyped
        metodos.soloNum(evt);
    }//GEN-LAST:event_txtIcaKeyTyped

    private void txtIcaKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtIcaKeyReleased
        if (txtIca.getText().equals("") || txtIca.getText().equals(this.simbolo) || txtIca.getText().equals(this.simbolo + " ")) {
            txtIca.setText("0");
        }

        if (evt.getKeyCode() == KeyEvent.VK_ENTER) {
            txtFuente.requestFocus();
        } else {
            txtIca.setText(big.setMoneda(big.getMoneda(txtIca.getText())));
            calcularSaldo(txtIca);
        }
    }//GEN-LAST:event_txtIcaKeyReleased

    private void txtIvaKeyTyped(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtIvaKeyTyped
        metodos.soloNum(evt);
    }//GEN-LAST:event_txtIvaKeyTyped

    private void txtIvaKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtIvaKeyReleased
        if (txtIva.getText().equals("") || txtIva.getText().equals(this.simbolo) || txtIva.getText().equals(this.simbolo + " ")) {
            txtIva.setText("0");
        }

        if (evt.getKeyCode() == KeyEvent.VK_ENTER) {
            txtIca.requestFocus();
        } else {
            txtIva.setText(big.setMoneda(big.getMoneda(txtIva.getText())));
            calcularSaldo(txtIva);
        }
    }//GEN-LAST:event_txtIvaKeyReleased

    private void txtIvaFocusGained(java.awt.event.FocusEvent evt) {//GEN-FIRST:event_txtIvaFocusGained
        // TODO add your handling code here:
    }//GEN-LAST:event_txtIvaFocusGained

    private void txtFuenteKeyTyped(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtFuenteKeyTyped
        metodos.soloNum(evt);
    }//GEN-LAST:event_txtFuenteKeyTyped

    private void txtFuenteKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtFuenteKeyReleased
        if (txtFuente.getText().equals("") || txtFuente.getText().equals(this.simbolo) || txtFuente.getText().equals(this.simbolo + " ")) {
            txtFuente.setText("0");
        }

        if (evt.getKeyCode() == KeyEvent.VK_ENTER) {
            txtOtro.requestFocus();
        } else {
            txtFuente.setText(big.setMoneda(big.getMoneda(txtFuente.getText())));
            calcularSaldo(txtFuente);
        }
    }//GEN-LAST:event_txtFuenteKeyReleased

    private void txtComprobanteKeyTyped(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtComprobanteKeyTyped
        // TODO add your handling code here:
    }//GEN-LAST:event_txtComprobanteKeyTyped

    private void txtComprobanteKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtComprobanteKeyReleased
        // TODO add your handling code here:
    }//GEN-LAST:event_txtComprobanteKeyReleased

    private void txtTotalAbonosKeyTyped(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtTotalAbonosKeyTyped
        // TODO add your handling code here:
    }//GEN-LAST:event_txtTotalAbonosKeyTyped

    private void txtTotalAbonosKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtTotalAbonosKeyReleased
        // TODO add your handling code here:
    }//GEN-LAST:event_txtTotalAbonosKeyReleased

    private void txtNCKeyTyped(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtNCKeyTyped
        metodos.soloNum(evt);
    }//GEN-LAST:event_txtNCKeyTyped

    private void txtNCKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtNCKeyReleased
        if (txtNC.getText().equals("") || txtNC.getText().equals(this.simbolo) || txtNC.getText().equals(this.simbolo + " ")) {
            txtNC.setText("0");
        }

        if (evt.getKeyCode() == KeyEvent.VK_ENTER) {
            txtComprobante.requestFocus();
        } else {
            BigDecimal disponibleNc = notaCreditoDisponible();
            if (disponibleNc.signum() > 0) {
                if (disponibleNc.compareTo(big.getMoneda(txtNC.getText())) < 0) {
                    txtNC.setText(this.simbolo + " 0");
                    ControladorAlertas.alert("Valor no valido, el cliente solo cuenta con " + big.setMoneda(disponibleNc) + " en notas crédito");
                    calcularSaldo(txtNC);
                    return;
                }

                if (txtNC.getText().equals("") || txtNC.getText().equals(this.simbolo) || txtNC.getText().equals(this.simbolo + " ")) {
                    txtNC.setText(this.simbolo + " 0");
                }

                txtNC.setText(big.setMoneda(big.getMoneda(txtNC.getText())));

            } else {
                if (big.getMoneda(txtNC.getText()).signum() > 0) {
                    ControladorAlertas.alert("El cliente no tiene saldo disponible en notas crédito");
                }
                txtNC.setText(this.simbolo + " 0");
            }

            txtNC.setText(big.setMoneda(big.getMoneda(txtNC.getText())));
            calcularSaldo(txtNC);
        }
    }//GEN-LAST:event_txtNCKeyReleased

    private void txtTargetaKeyTyped(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtTargetaKeyTyped
        metodos.soloNum(evt);
    }//GEN-LAST:event_txtTargetaKeyTyped

    private void txtTargetaKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtTargetaKeyReleased
        if (txtTargeta.getText().equals("") || txtTargeta.getText().equals(this.simbolo) || txtTargeta.getText().equals(this.simbolo + " ")) {
            txtTargeta.setText("0");
        }

        if (evt.getKeyCode() == KeyEvent.VK_ENTER) {
            txtTransferencia.requestFocus();
        } else {
            txtTargeta.setText(big.setMoneda(big.getMoneda(txtTargeta.getText())));
            calcularSaldo(txtTargeta);
        }
    }//GEN-LAST:event_txtTargetaKeyReleased

    private void txtTransferenciaKeyTyped(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtTransferenciaKeyTyped
        metodos.soloNum(evt);
    }//GEN-LAST:event_txtTransferenciaKeyTyped

    private void txtTransferenciaKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtTransferenciaKeyReleased
        if (txtTransferencia.getText().equals("") || txtTransferencia.getText().equals(this.simbolo) || txtTransferencia.getText().equals(this.simbolo + " ")) {
            txtTransferencia.setText("0");
        }

        if (evt.getKeyCode() == KeyEvent.VK_ENTER) {
            txtComprobante.requestFocus();
        } else {
            txtTransferencia.setText(big.setMoneda(big.getMoneda(txtTransferencia.getText())));
            calcularSaldo(txtTransferencia);
        }
    }//GEN-LAST:event_txtTransferenciaKeyReleased

    private void txtChequeKeyTyped(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtChequeKeyTyped
        metodos.soloNum(evt);
    }//GEN-LAST:event_txtChequeKeyTyped

    private void txtChequeKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtChequeKeyReleased
        if (txtCheque.getText().equals("") || txtCheque.getText().equals(this.simbolo) || txtCheque.getText().equals(this.simbolo + " ")) {
            txtCheque.setText("0");
        }

        if (evt.getKeyCode() == KeyEvent.VK_ENTER) {
            txtTargeta.requestFocus();
        } else {
            txtCheque.setText(big.setMoneda(big.getMoneda(txtCheque.getText())));
            calcularSaldo(txtCheque);
        }
    }//GEN-LAST:event_txtChequeKeyReleased

    private void txtEfectivoKeyTyped(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtEfectivoKeyTyped
        metodos.soloNum(evt);
    }//GEN-LAST:event_txtEfectivoKeyTyped

    private void txtEfectivoKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtEfectivoKeyReleased
        if (txtEfectivo.getText().equals("") || txtEfectivo.getText().equals(this.simbolo) || txtEfectivo.getText().equals(this.simbolo + " ")) {
            txtEfectivo.setText(this.simbolo + " 0");
        }

        if (evt.getKeyCode() == KeyEvent.VK_ENTER) {
            txtCheque.requestFocus();
        } else {
            txtEfectivo.setText(big.setMoneda(big.getMoneda(txtEfectivo.getText())));
            calcularSaldo(txtEfectivo);
        }
    }//GEN-LAST:event_txtEfectivoKeyReleased

    private void txtEfectivoFocusGained(java.awt.event.FocusEvent evt) {//GEN-FIRST:event_txtEfectivoFocusGained

    }//GEN-LAST:event_txtEfectivoFocusGained

    private void txtPendienteKeyTyped(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtPendienteKeyTyped
        // TODO add your handling code here:
    }//GEN-LAST:event_txtPendienteKeyTyped

    private void txtPendienteKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtPendienteKeyReleased
        // TODO add your handling code here:
    }//GEN-LAST:event_txtPendienteKeyReleased

    private void txtAbonadoKeyTyped(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtAbonadoKeyTyped
        // TODO add your handling code here:
    }//GEN-LAST:event_txtAbonadoKeyTyped

    private void txtAbonadoKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtAbonadoKeyReleased
        // TODO add your handling code here:
    }//GEN-LAST:event_txtAbonadoKeyReleased

    private void txtValorKeyTyped(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtValorKeyTyped
        metodos.soloNum(evt);
    }//GEN-LAST:event_txtValorKeyTyped

    private void txtValorKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtValorKeyReleased
        // TODO add your handling code here:
    }//GEN-LAST:event_txtValorKeyReleased

    private void txtNombreKeyTyped(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtNombreKeyTyped

    }//GEN-LAST:event_txtNombreKeyTyped

    private void txtNombreKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtNombreKeyReleased
        // TODO add your handling code here:
    }//GEN-LAST:event_txtNombreKeyReleased

    private void txtNombreActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtNombreActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtNombreActionPerformed

    private void txtNitKeyTyped(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtNitKeyTyped

    }//GEN-LAST:event_txtNitKeyTyped

    private void txtNitKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtNitKeyReleased
        txtFactura.setText(txtNit.getText() + "-" + (int) (Math.random() * 100 + 1));
    }//GEN-LAST:event_txtNitKeyReleased

    private void txtFacturaKeyTyped(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtFacturaKeyTyped
        // TODO add your handling code here:
    }//GEN-LAST:event_txtFacturaKeyTyped

    private void txtFacturaKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtFacturaKeyReleased
        // TODO add your handling code here:
    }//GEN-LAST:event_txtFacturaKeyReleased

    private void cmbListasActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbListasActionPerformed

    }//GEN-LAST:event_cmbListasActionPerformed

    private void cmbListasItemStateChanged(java.awt.event.ItemEvent evt) {//GEN-FIRST:event_cmbListasItemStateChanged

    }//GEN-LAST:event_cmbListasItemStateChanged

    private void txtConsecutivoKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtConsecutivoKeyReleased
        modeloOrdenado.setRowFilter(RowFilter.regexFilter("(?i)" + txtConsecutivo.getText(), 0));
        txtDocumentoFiltro.setText("");
        txtVendedorFiltro.setText("");
        txtConseManual.setText("");
        txtPlaca.setText("");
        txtNombreFiltro.setText("");
        txtMes.setText("");
    }//GEN-LAST:event_txtConsecutivoKeyReleased

    private void txtNumeroDocumentoKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtNumeroDocumentoKeyReleased

    }//GEN-LAST:event_txtNumeroDocumentoKeyReleased

    private void txtValorAprovadoKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtValorAprovadoKeyReleased

    }//GEN-LAST:event_txtValorAprovadoKeyReleased

    private void txtValorAprovadoKeyTyped(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtValorAprovadoKeyTyped
        metodos.soloNum(evt);
    }//GEN-LAST:event_txtValorAprovadoKeyTyped

    private void txtFechaDesenvolsoKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtFechaDesenvolsoKeyReleased
        // TODO add your handling code here:
    }//GEN-LAST:event_txtFechaDesenvolsoKeyReleased

    private void txtFechaDesenvolsoKeyTyped(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtFechaDesenvolsoKeyTyped
        // TODO add your handling code here:
    }//GEN-LAST:event_txtFechaDesenvolsoKeyTyped

    private void txtTotalInteresesKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtTotalInteresesKeyReleased
        // TODO add your handling code here:
    }//GEN-LAST:event_txtTotalInteresesKeyReleased

    private void btnGenerarEstadoCuentaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnGenerarEstadoCuentaActionPerformed
        if (!hayCreditoCargado("el estado de cuenta")) {
            return;
        }
        new GeneradorReporteAbono(instancias).verEstadoCuenta(datosCredito());
    }//GEN-LAST:event_btnGenerarEstadoCuentaActionPerformed

    private void btnGenerarCertificadoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnGenerarCertificadoActionPerformed
        if (!hayCreditoCargado("el certificado")) {
            return;
        }
        String dirigidoA = VistaDirigidoCertificado.pedir(instancias.getMenu());
        if (dirigidoA == null) {
            return;
        }
        DatosCredito datos = datosCredito();
        datos.setDirigidoA(dirigidoA);
        new GeneradorReporteAbono(instancias).verCertificadoDeuda(datos);
    }//GEN-LAST:event_btnGenerarCertificadoActionPerformed

    private boolean hayCreditoCargado(String documento) {
        if (txtContrato.getText().trim().isEmpty() || tblCuotas.getRowCount() == 0) {
            ControladorAlertas.alertFail("Seleccione un crédito para generar " + documento);
            return false;
        }
        return true;
    }

    private DatosCredito datosCredito() {
        ModeloContacto contacto = instancias.getSql().getDatosTercero(txtNumeroDocumento.getText());
        DatosCredito datos = new DatosCredito();
        datos.setCliente(txtNombre.getText());
        datos.setTipoIdentificacion(contacto == null ? "" : contacto.getTipo());
        datos.setDocumento(txtNumeroDocumento.getText());
        datos.setTelefono(txtTelefono.getText());
        datos.setCelular(txtCelular.getText());
        datos.setDireccion(txtDireccion.getText());
        datos.setContrato(txtContrato.getText());
        datos.setVendedor(txtVendedor.getText());
        datos.setFechaPrimerPago(txtFechaDesenvolso.getText());
        datos.setValorFinanciado(txtValorAprovado.getText());
        datos.setInteres(txtInteres.getText());
        datos.setTotalCuotas(txtCuotas.getText());
        datos.setCuotasPagadas(txtCuotas1.getText());
        for (int i = 0; i < tblCuotas.getRowCount(); i++) {
            BigDecimal valor = valorCuota(i, 2);
            BigDecimal mora = valorCuota(i, COL_CUOTA_MORA);
            BigDecimal pendiente = valorCuota(i, COL_CUOTA_PENDIENTE);
            BigDecimal abonado = valor.add(mora).subtract(pendiente).max(BigDecimal.ZERO);
            datos.agregarCuota(texto(tblCuotas.getValueAt(i, 0)), texto(tblCuotas.getValueAt(i, 1)), valor,
                    texto(tblCuotas.getValueAt(i, 3)), abonado, mora, pendiente, texto(tblCuotas.getValueAt(i, COL_CUOTA_SITUACION)));
        }
        return datos;
    }

    private static String texto(Object valor) {
        return valor == null ? "" : valor.toString();
    }

    private void txtAbonarKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtAbonarKeyReleased
        if (evt.getKeyCode() == KeyEvent.VK_ENTER) {
            btnGuardarAbonoCreditoActionPerformed(null);
        } else {
            if (txtAbonar.getText().equals("") || txtAbonar.getText().equals(this.simbolo) || txtAbonar.getText().equals(this.simbolo + " ")) {
                txtAbonar.setText("0");
            }
//            calcularSaldo(txtAbonar);
            txtAbonar.setText(big.setMoneda(big.getMoneda(txtAbonar.getText())));
        }
    }//GEN-LAST:event_txtAbonarKeyReleased

    private void txtMedioCreditoKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtMedioCreditoKeyReleased
        actualizarMedioCredito((javax.swing.JTextField) evt.getSource());
    }//GEN-LAST:event_txtMedioCreditoKeyReleased

    private void txtMedioCreditoKeyTyped(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtMedioCreditoKeyTyped
        metodos.soloNum(evt);
    }//GEN-LAST:event_txtMedioCreditoKeyTyped

    private void btnGuardarAbonoCreditoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnGuardarAbonoCreditoActionPerformed
        BigDecimal saldoAbono;
        BigDecimal abonoTotal = BigDecimal.ZERO, abonoTotalMora = BigDecimal.ZERO;
        BigDecimal[] medios = valoresMediosCredito();
        BigDecimal abonar = BigDecimal.ZERO;
        for (BigDecimal medio : medios) {
            abonar = abonar.add(medio);
        }

        if (abonar.signum() <= 0) {
            ControladorAlertas.alert("Ingrese el valor a abonar en al menos un medio de pago");
            return;
        }
        if (abonar.compareTo(big.getMoneda(txtTotalIntereses.getText())) > 0) {
            ControladorAlertas.alert("El valor a abonar supera el saldo del crédito");
            return;
        }
        if (!validarNotaCredito(medios[3])) {
            return;
        }

        saldoAbono = abonar;
        int fila = 0;

        for (int i = 0; i < tblCuotas.getRowCount(); i++) {
            if (tblCuotas.getValueAt(i, 6).toString().equals(this.simbolo + " 0")) {
                fila++;
            } else {
                break;
            }
        }

        while (saldoAbono.compareTo(BigDecimal.ZERO) != 0) {
            if (!(big.getMoneda(tblCuotas.getValueAt(fila, 5).toString()).toString()).equals("0")) {

                BigDecimal abonoMora;
                abonoMora = saldoAbono;
                saldoAbono = saldoAbono.subtract(big.getMoneda(tblCuotas.getValueAt(fila, 5).toString()));

                if (saldoAbono.compareTo(BigDecimal.ZERO) == -1 || saldoAbono.compareTo(BigDecimal.ZERO) == 0) {
                    saldoAbono = BigDecimal.ZERO;
                    abonoTotalMora = abonoTotalMora.add(abonoMora);
                } else {
                    abonoTotalMora = abonoTotalMora.add(big.getMoneda(tblCuotas.getValueAt(fila, 5).toString()));
                }
            }

            if (saldoAbono.compareTo(BigDecimal.ZERO) > 0) {
                if (saldoAbono.compareTo(big.getMoneda(tblCuotas.getValueAt(fila, 6).toString()).subtract(big.getMoneda(tblCuotas.getValueAt(fila, 5).toString()))) == -1) {
                    abonoTotal = abonoTotal.add(saldoAbono);
                    saldoAbono = BigDecimal.ZERO;
                } else {
                    abonoTotal = abonoTotal.add(big.getMoneda(tblCuotas.getValueAt(fila, 6).toString()).subtract(big.getMoneda(tblCuotas.getValueAt(fila, 5).toString())));
                    saldoAbono = saldoAbono.subtract(big.getMoneda(tblCuotas.getValueAt(fila, 6).toString()).subtract(big.getMoneda(tblCuotas.getValueAt(fila, 5).toString())));
                }
                fila++;
            }
        }

        if (abonoTotalMora.compareTo(BigDecimal.ZERO) > 0 && !instancias.getFactura().validarVigenciaComprobante()) {
            return;
        }

        saldoAbono = abonar;

        mediosMora = repartirMedios(medios, abonoTotalMora);
        reiniciarMediosPago();
        txtEfectivo.setText(big.setMoneda(medios[0].subtract(mediosMora[0])));
        txtTargeta.setText(big.setMoneda(medios[1].subtract(mediosMora[1])));
        txtCheque.setText(big.setMoneda(medios[2].subtract(mediosMora[2])));
        txtNC.setText(big.setMoneda(medios[3].subtract(mediosMora[3])));
        txtTransferencia.setText(big.setMoneda(medios[4].subtract(mediosMora[4])));
        calcularSaldo(txtEfectivo);

        String facturaMora = "";
        String documentoAbonoMora = "";
        String abono = "ABONO-" + (String) instancias.getSql().getNumConsecutivo("ABONO")[0];

        if (abonoTotalMora.compareTo(BigDecimal.ZERO) > 0) {

            System.out.println("valor mora: " + abonoTotalMora);
            Object[][] productoInteresMora = {
                new Object[]{"INT.MORA", abonoTotalMora}
            };

            facturaMora = instancias.getFactura().generarFacturaExterior(
                    txtNumeroDocumento.getText(),
                    productoInteresMora,
                    "1",
                    false,
                    "",
                    "");
            documentoAbonoMora = guardarAbonoMora(facturaMora, abonoTotalMora);
        }

        fila = 0;

        for (int i = 0; i < tblCuotas.getRowCount(); i++) {
            if (tblCuotas.getValueAt(i, 6).toString().equals(this.simbolo + " 0")) {
                fila++;
            } else {
                break;
            }
        }

        while (saldoAbono.compareTo(BigDecimal.ZERO) != 0) {
            ndCuota nodo = instancias.getSql().getDatosCuota(txtContrato.getText() + "-" + modeloPrestamo.getValueAt(fila, 0));
            nodo.setUsuario(instancias.getUsuario());
            nodo.setFechaAbono(metodos.fechaConsulta(metodosGenerales.fecha()));

            if (!big.getMoneda(tblCuotas.getValueAt(fila, 5).toString()).equals("0")) {
                BigDecimal abonoMora;
                abonoMora = saldoAbono;
                saldoAbono = saldoAbono.subtract(big.getMoneda(tblCuotas.getValueAt(fila, 5).toString()));

                if (saldoAbono.compareTo(BigDecimal.ZERO) == -1 || saldoAbono.compareTo(BigDecimal.ZERO) == 0) {
                    saldoAbono = BigDecimal.ZERO;
                    nodo.setSaldoMora(big.getBigDecimal(big.getBigDecimal(nodo.getSaldoMora()).add(abonoMora)).toString());

                    try {
                        if (nodo.getDocumentoMora().equals("")) {
                            nodo.setDocumentoMora(facturaMora);
                        } else {
                            nodo.setDocumentoMora(nodo.getDocumentoMora() + ";" + facturaMora);
                        }
                    } catch (Exception e) {
                        nodo.setDocumentoMora(facturaMora);
                    }

                    try {
                        if (nodo.getDocumentoAbonoMora().equals("")) {
                            nodo.setDocumentoAbonoMora(documentoAbonoMora);
                        } else {
                            nodo.setDocumentoAbonoMora(nodo.getDocumentoAbonoMora() + ";" + documentoAbonoMora);
                        }
                    } catch (Exception e) {
                        nodo.setDocumentoAbonoMora(documentoAbonoMora);
                    }

                } else {
                    nodo.setSaldoMora(big.getBigDecimal(big.getBigDecimal(nodo.getSaldoMora()).add(big.getMoneda(tblCuotas.getValueAt(fila, 5).toString()))).toString());

                    try {
                        if (nodo.getDocumentoMora().equals("")) {
                            nodo.setDocumentoMora(facturaMora);
                        } else {
                            nodo.setDocumentoMora(nodo.getDocumentoMora() + ";" + facturaMora);
                        }
                    } catch (Exception e) {
                        nodo.setDocumentoMora(facturaMora);
                    }

                    try {
                        if (nodo.getDocumentoAbonoMora().equals("")) {
                            nodo.setDocumentoAbonoMora(documentoAbonoMora);
                        } else {
                            nodo.setDocumentoAbonoMora(nodo.getDocumentoAbonoMora() + ";" + documentoAbonoMora);
                        }
                    } catch (Exception e) {
                        nodo.setDocumentoAbonoMora(documentoAbonoMora);
                    }
                }
            }

            if (saldoAbono.compareTo(BigDecimal.ZERO) > 0) {
                abonoTotal = abonoTotal.add(saldoAbono);

                try {
                    if (nodo.getDocumentoAbono().equals("")) {
                        nodo.setDocumentoAbono(abono);
                    } else {
                        nodo.setDocumentoAbono(nodo.getDocumentoAbono() + ";" + abono);
                    }
                } catch (Exception e) {
                    nodo.setDocumentoAbono(abono);
                }

                if (saldoAbono.compareTo(big.getMoneda(tblCuotas.getValueAt(fila, 6).toString()).subtract(big.getMoneda(tblCuotas.getValueAt(fila, 5).toString()))) == -1) {
                    nodo.setTotalAbono(saldoAbono.add(big.getBigDecimal(nodo.getTotalAbono())).toString());
                    saldoAbono = BigDecimal.ZERO;
                } else {
                    nodo.setTotalAbono((big.getMoneda(tblCuotas.getValueAt(fila, 6).toString()).subtract(big.getMoneda(tblCuotas.getValueAt(fila, 5).toString())).add(big.getBigDecimal(nodo.getTotalAbono()))).toString());
                    saldoAbono = saldoAbono.subtract(big.getMoneda(tblCuotas.getValueAt(fila, 6).toString())).add(big.getMoneda(tblCuotas.getValueAt(fila, 5).toString()));
                }
            }

            if (tblCuotas.getValueAt(fila, 4).equals("ATRASADA")) {
                nodo.setMora((big.getMoneda(tblCuotas.getValueAt(fila, 5).toString()).add(big.getMoneda(tblCuotas.getValueAt(fila, 8).toString()))).toString());
                if (big.getMoneda(nodo.getSaldoAtrasado()).toString().equals("0")) {
                    nodo.setSaldoAtrasado((big.getMoneda(tblCuotas.getValueAt(fila, 6).toString()).subtract(big.getMoneda(tblCuotas.getValueAt(fila, 5).toString()))).toString());
                }
            }

            instancias.getSql().modificarCuota(nodo);

            fila++;

        }

        if (abonoTotal.compareTo(BigDecimal.ZERO) > 0) {
            credito = true;
            abono = guardar();
        }

        btnActualizarActionPerformed(null);
        jTabbedPane1.setSelectedIndex(1);

        actualizarConsecutivo();
        limpiarMediosCredito();

//        }

    }//GEN-LAST:event_btnGuardarAbonoCreditoActionPerformed

    private void tblCuotasKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_tblCuotasKeyReleased

        int fila = tblCuotas.getSelectedRow();
        if (tblCuotas.getValueAt(fila, 4).equals("SALDADA") || tblCuotas.getValueAt(fila, 5).toString().equals(this.simbolo + " 0")) {
            return;
        }

        if (evt.getKeyCode() == KeyEvent.VK_ENTER) {

            if (tblCuotas.getSelectedColumn() == 0) {

                try {
                    int r = tblCuotas.getSelectedRow();
                    tblCuotas.changeSelection(r, 0, false, false);
                    tblCuotas.removeEditor();

                    tblCuotas.editCellAt(r, 5);
                    tblCuotas.setColumnSelectionInterval(5, 5);
                    tblCuotas.transferFocus();
                } catch (Exception e) {
                }

            }

            try {
                tblCuotas.setValueAt(big.setMoneda(big.getMoneda(tblCuotas.getValueAt(fila, 5).toString())), fila, 5);
                tblCuotas.setValueAt(big.setMoneda(big.getMoneda(tblCuotas.getValueAt(fila, 5).toString()).add(big.getMoneda(tblCuotas.getValueAt(fila, 7).toString()))), fila, 6);
            } catch (Exception e) {
                tblCuotas.setValueAt(big.setMoneda(big.getBigDecimal("0")), fila, 5);
            }

            txtAbonar.requestFocus();

        }

    }//GEN-LAST:event_tblCuotasKeyReleased

    private void cmbTipoItemStateChanged(java.awt.event.ItemEvent evt) {//GEN-FIRST:event_cmbTipoItemStateChanged
        if (evt.getStateChange() == java.awt.event.ItemEvent.SELECTED && !cargandoTipos) {
            tipoCarteraCambiado();
        }
    }//GEN-LAST:event_cmbTipoItemStateChanged

    private void txtSaldoTotalKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtSaldoTotalKeyReleased
        // TODO add your handling code here:
    }//GEN-LAST:event_txtSaldoTotalKeyReleased

    private void txtSaldoTotalKeyTyped(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtSaldoTotalKeyTyped
        // TODO add your handling code here:
    }//GEN-LAST:event_txtSaldoTotalKeyTyped

    private void lbTelefono4KeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_lbTelefono4KeyReleased
        if (evt.getKeyCode() == KeyEvent.VK_ENTER) {
            txtAbonar.requestFocus();
        }
    }//GEN-LAST:event_lbTelefono4KeyReleased

    private void rdAbonoFacturaItemStateChanged(java.awt.event.ItemEvent evt) {//GEN-FIRST:event_rdAbonoFacturaItemStateChanged
        seleccionarRadio();
    }//GEN-LAST:event_rdAbonoFacturaItemStateChanged

    private void rdAbonoGeneralItemStateChanged(java.awt.event.ItemEvent evt) {//GEN-FIRST:event_rdAbonoGeneralItemStateChanged
        seleccionarRadio();
    }//GEN-LAST:event_rdAbonoGeneralItemStateChanged

    private void lbEfectivoKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_lbEfectivoKeyReleased
        if (evt.getKeyCode() == KeyEvent.VK_ENTER) {
            txtEfectivo.requestFocus();
        }
    }//GEN-LAST:event_lbEfectivoKeyReleased

    private void rdAbonoFacturaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_rdAbonoFacturaActionPerformed
        if (rdAbonoFactura.isSelected()) {
            for (int i = 0; i < tblCartera.getRowCount(); i++) {
                tblCartera.setValueAt(false, i, COL_SELECCION);
            }
            limpiarDistribucion();
            txtSaldoCuentas.setText(big.setMoneda(BigDecimal.ZERO));
        }
        aplicarTipoAbono();
    }//GEN-LAST:event_rdAbonoFacturaActionPerformed

    private void tblCarteraMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tblCarteraMouseClicked
        int columna = tblCartera.columnAtPoint(evt.getPoint());
        if (rdAbonoFactura.isSelected() && columna >= 0 && tblCartera.convertColumnIndexToModel(columna) == COL_SELECCION) {
            return;
        }
        actualizarSaldoCuentasSeleccionadas();
    }//GEN-LAST:event_tblCarteraMouseClicked

    private void tblCarteraMouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tblCarteraMouseEntered
    }//GEN-LAST:event_tblCarteraMouseEntered

    private void tblCarteraMousePressed(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tblCarteraMousePressed
    }//GEN-LAST:event_tblCarteraMousePressed

    private void rdAbonoGeneralActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_rdAbonoGeneralActionPerformed
        aplicarTipoAbono();
        if (rdAbonoGeneral.isSelected() && carteraCargada()) {
            calcularSaldo(txtEfectivo);
        }
    }//GEN-LAST:event_rdAbonoGeneralActionPerformed

    private void aplicarTipoAbono() {
        boolean general = rdAbonoGeneral.isSelected();
        facturasPreferidas.clear();
        facturasExcluidas.clear();
        lbNit26.setVisible(general);
        txtSaldoCuentas.setVisible(general);
        if (tblCartera.isEditing()) {
            tblCartera.getCellEditor().stopCellEditing();
        }
        mostrarColumnaSeleccion(general);
        tblCartera.repaint();
        pnlSaldo.revalidate();
    }

private void mostrarColumnaSeleccion(boolean visible) {
        int[][] columnas = {{COL_SELECCION, 90, 110}, {COL_ABONADO, 100, 120}, {COL_RESTANTE, 100, 120}};
        for (int[] datos : columnas) {
            if (tblCartera.getColumnModel().getColumnCount() <= datos[0]) {
                continue;
            }
            javax.swing.table.TableColumn columna = tblCartera.getColumnModel().getColumn(datos[0]);
            if (visible) {
                columna.setMaxWidth(Integer.MAX_VALUE);
                columna.setMinWidth(datos[1]);
                columna.setPreferredWidth(datos[2]);
            } else {
                columna.setMinWidth(0);
                columna.setPreferredWidth(0);
                columna.setMaxWidth(0);
            }
        }
    }

    private void txtConseManualKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtConseManualKeyReleased
        modeloOrdenado.setRowFilter(RowFilter.regexFilter("(?i)" + txtConseManual.getText(), 11));
        txtDocumentoFiltro.setText("");
        txtVendedorFiltro.setText("");
        txtConsecutivo.setText("");
        txtPlaca.setText("");
        txtNombreFiltro.setText("");
        txtMes.setText("");
    }//GEN-LAST:event_txtConseManualKeyReleased

    private void txtVendedorFiltroKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtVendedorFiltroKeyReleased
        modeloOrdenado.setRowFilter(RowFilter.regexFilter("(?i)" + txtVendedorFiltro.getText(), 12));
        txtDocumentoFiltro.setText("");
        txtConsecutivo.setText("");
        txtConseManual.setText("");
        txtPlaca.setText("");
        txtNombreFiltro.setText("");
        txtMes.setText("");
    }//GEN-LAST:event_txtVendedorFiltroKeyReleased

    private void txtVendedorFiltroKeyTyped(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtVendedorFiltroKeyTyped
        // TODO add your handling code here:
    }//GEN-LAST:event_txtVendedorFiltroKeyTyped

    private void txtPlacaKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtPlacaKeyReleased
        modeloOrdenado.setRowFilter(RowFilter.regexFilter("(?i)" + txtPlaca.getText(), 13));
        txtDocumentoFiltro.setText("");
        txtVendedorFiltro.setText("");
        txtConsecutivo.setText("");
        txtConseManual.setText("");
        txtNombreFiltro.setText("");
        txtMes.setText("");
    }//GEN-LAST:event_txtPlacaKeyReleased

    private void txtSaldoCuentasKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtSaldoCuentasKeyReleased
        // TODO add your handling code here:
    }//GEN-LAST:event_txtSaldoCuentasKeyReleased

    private void txtSaldoCuentasKeyTyped(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtSaldoCuentasKeyTyped
        // TODO add your handling code here:
    }//GEN-LAST:event_txtSaldoCuentasKeyTyped

    private void txtMesKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtMesKeyReleased
        modeloOrdenado.setRowFilter(RowFilter.regexFilter("(?i)" + txtMes.getText(), 11));
        txtDocumentoFiltro.setText("");
        txtVendedorFiltro.setText("");
        txtConsecutivo.setText("");
        txtConseManual.setText("");
        txtNombreFiltro.setText("");
        txtPlaca.setText("");
    }//GEN-LAST:event_txtMesKeyReleased

    private void btnFacturarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnFacturarActionPerformed
        Boolean entro = false;
        for (int i = 0; i < tblRegistros.getRowCount(); i++) {
            if ((Boolean) tblRegistros.getValueAt(i, 13)) {
                entro = true;
            }
        }

        if (!entro) {
            ControladorAlertas.alertFail("Debe seleccionar un pedido");
            return;
        }

        for (int i = 0; i < tblRegistros.getRowCount(); i++) {
            if ((Boolean) tblRegistros.getValueAt(i, 13)) {
                txtConsecutivo.setText(consecutivoSinPrefijo(valorRegistro(i, 0)));

                buscarCuentaPendiente();
                txtEfectivo.setText(txtSaldoTotal.getText());
                calcularSaldo(txtEfectivo);
                saltarPasos = true;
                btnGuardarAbonoActionPerformed(evt);
            }
        }

        ControladorAlertas.alertSuccess("Domicilios facturados con exito");
        btnActualizarActionPerformed(evt);
    }//GEN-LAST:event_btnFacturarActionPerformed

    private void txtBodegaKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtBodegaKeyReleased
        // TODO add your handling code here:
    }//GEN-LAST:event_txtBodegaKeyReleased

    private void txtBodegaKeyTyped(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtBodegaKeyTyped
        // TODO add your handling code here:
    }//GEN-LAST:event_txtBodegaKeyTyped

    private void txtDescuentosKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtDescuentosKeyReleased
        if (txtDescuentos.getText().equals("") || txtDescuentos.getText().equals(this.simbolo) || txtDescuentos.getText().equals(this.simbolo + " ")) {
            txtDescuentos.setText("0");
        }

        if (evt.getKeyCode() == KeyEvent.VK_ENTER) {
            txtDescuentos.requestFocus();
        } else {
            txtDescuentos.setText(big.setMoneda(big.getMoneda(txtDescuentos.getText())));
            calcularSaldo(txtDescuentos);
        }
    }//GEN-LAST:event_txtDescuentosKeyReleased

    private void txtDescuentosKeyTyped(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtDescuentosKeyTyped
        metodos.soloNum(evt);
    }//GEN-LAST:event_txtDescuentosKeyTyped

    private void txtNombreFiltroActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtNombreFiltroActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtNombreFiltroActionPerformed

    private void txtAbonarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtAbonarActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtAbonarActionPerformed

    private void btnVolverActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnVolverActionPerformed
        jTabbedPane1.setSelectedIndex(1);
    }//GEN-LAST:event_btnVolverActionPerformed

    private void btnBuscTerceros2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBuscTerceros2ActionPerformed
        jTabbedPane1.setSelectedIndex(1);
    }//GEN-LAST:event_btnBuscTerceros2ActionPerformed

    public void seleccionarRadio() {
        if (!rdAbonoGeneral.isSelected() && !rdAbonoFactura.isSelected()) {
            return;
        }
        if (rdAbonoGeneral.isSelected()) {
            BigDecimal suma = big.getBigDecimal("0");
            if (carteraCargada()) {
                for (int i = 0; i < tblCartera.getRowCount(); i++) {
                    suma = suma.add(getValorCelda(i, COL_SALDO));
                }
            }
            txtSaldoTotal.setText(big.setMonedaExacta(suma));
            txtSaldo.setText(big.setMonedaExacta(suma));

        } else if (rdAbonoFactura.isSelected()) {
            txtSaldo.setText(txtPendiente.getText());
            txtSaldoTotal.setText(txtPendiente.getText());
        }

        BigDecimal limite = rdAbonoGeneral.isSelected() ? getValorCampo(txtSaldoTotal) : getValorCampo(txtPendiente);
        if (acumularValores().compareTo(limite) > 0) {
            limpiarValoresAbono();
        }

        actualizarConsecutivo();
        calcularSaldo(txtEfectivo);
    }

    private void limpiarValoresAbono() {
        for (JTextField campo : new JTextField[]{txtEfectivo, txtTargeta, txtCheque, txtNC, txtTransferencia, txtIva, txtIca, txtFuente, txtOtro, txtDescuentos}) {
            campo.setText(this.simbolo + " 0");
        }
    }

    public void cargarTabla() {
        btnActualizar.setText("Actualizar");

        boolean domicilios = esDomicilios();
        boolean pagos = esPagos();
        tipoProceso = domicilios ? "domicilio" : (pagos ? "pago" : "");
        lbVendedor.setText(domicilios ? "Domiciliario" : "Vendedor");
        aplicarTextosTipoCartera(pagos);
        btnFacturar.setVisible(false);
        btnBuscarCuentaPendiente.setVisible(true);
        txtTotalizado.setVisible(false);
        txtMes.setVisible(false);
        lbMes.setVisible(false);

        tblRegistros.setModel(domicilios ? instancias.getSql().getRegistrosDomicilios("factura") : (pagos ? modeloCuentasPorPagar() : modeloCartera()));
        tblRegistros.getModel().addTableModelListener(e -> calcularDomicilios());

        modelo = (DefaultTableModel) tblRegistros.getModel();
        modeloOrdenado = new TableRowSorter<>(modelo);
        tblRegistros.setRowSorter(modeloOrdenado);

        anchoColumnaRegistros(0, anchoTitulo(0, 100), 115, 160);
        anchoColumnaRegistros(1, anchoTitulo(1, 120), 130, 180);
        anchoColumnaRegistros(2, anchoTitulo(2, 160), 260, 2000);
        anchoColumnaRegistros(3, anchoTitulo(3, 95), 105, 130);
        anchoColumnaRegistros(4, anchoTitulo(4, 95), 120, 150);
        anchoColumnaRegistros(5, anchoTitulo(5, 90), 110, 150);
        anchoColumnaRegistros(6, anchoTitulo(6, 90), 110, 150);
        anchoColumnaRegistros(7, anchoTitulo(7, 70), 95, 120);
        ocultarColumnaRegistros(8);
        if (pagos) {
            anchoColumnaRegistros(9, anchoTitulo(9, 110), 140, 200);
        } else {
            ocultarColumnaRegistros(9);
        }
        ocultarColumnaRegistros(10);

        boolean domicilio = tipoProceso.equals("domicilio");
        if (domicilio) {
            ocultarColumnaRegistros(4);
            ocultarColumnaRegistros(7);
        }
        mostrarOtroConsecutivo = !domicilio && !pagos && DatosMaestra.isConsecutivoAdicional();
        if (mostrarOtroConsecutivo) {
            anchoColumnaRegistros(0, anchoTitulo(0, 120), 160, 220);
        }
        ocultarColumnaRegistros(COL_REGISTRO_OTRO_CONSECUTIVO);

        if (domicilio) {
            anchoColumnaRegistros(12, anchoTitulo(12, 110), 140, 220);
        } else {
            ocultarColumnaRegistros(12);
        }

        consultarMaestros();

        boolean consecutivoAdicional = DatosMaestra.isConsecutivoAdicional();
        txtConseManual.setVisible(consecutivoAdicional && !pagos);
        lbNit7.setVisible(consecutivoAdicional && !pagos);
        ajustarModoTabla();

        if (instancias.getConfiguraciones().isParqueadero() && !pagos) {
            txtPlaca.setVisible(true);
            lbPlaca.setVisible(true);
            maximoColumnaRegistros(13, 70);
        } else {
            txtPlaca.setVisible(false);
            lbPlaca.setVisible(false);

            if (tipoProceso.equals("domicilio")) {
                anchoColumnaRegistros(13, anchoTitulo(13, 70), 100, 130);
            } else {
                ocultarColumnaRegistros(13);
            }
        }

        for (int i = 0; i < tblRegistros.getRowCount(); i++) {
            tblRegistros.setValueAt(metodos.fecha((String) tblRegistros.getValueAt(i, 3)), i, 3);
            tblRegistros.setValueAt(metodos.fecha((String) tblRegistros.getValueAt(i, 4)), i, 4);
            tblRegistros.setValueAt(big.setMoneda(big.getBigDecimal((String) tblRegistros.getValueAt(i, 6))), i, 6);
            tblRegistros.setValueAt(big.setMoneda(big.getBigDecimal((String) tblRegistros.getValueAt(i, 5))), i, 5);

//            if (tipoProceso.equals("separe")) {
//                tblRegistros.setValueAt(((String) tblRegistros.getValueAt(i, 0)).replace("SEPARE-", ""), i, 0);
//            } else {
//                tblRegistros.setValueAt(((String) tblRegistros.getValueAt(i, 0)).replace("FACT-", ""), i, 0);
//            }
        }
    }

    public void consultarMaestros() {
    }

    private boolean existeColumnaRegistros(int columna) {
        return columna < tblRegistros.getColumnModel().getColumnCount();
    }

    private int anchoTitulo(int columna, int minimo) {
        if (!existeColumnaRegistros(columna)) {
            return minimo;
        }
        Object titulo = tblRegistros.getColumnModel().getColumn(columna).getHeaderValue();
        java.awt.FontMetrics metricas = tblRegistros.getTableHeader().getFontMetrics(tblRegistros.getTableHeader().getFont());
        return Math.max(minimo, metricas.stringWidth(String.valueOf(titulo)) + 28);
    }

    private void anchoColumnaRegistros(int columna, int minimo, int preferido, int maximo) {        if (!existeColumnaRegistros(columna)) {
            return;
        }
        tblRegistros.getColumnModel().getColumn(columna).setMinWidth(minimo);
        tblRegistros.getColumnModel().getColumn(columna).setMaxWidth(Math.max(maximo, minimo));
        tblRegistros.getColumnModel().getColumn(columna).setPreferredWidth(Math.max(preferido, minimo));
    }

    private void ocultarColumnaRegistros(int columna) {
        anchoColumnaRegistros(columna, 0, 0, 0);
    }

    private void maximoColumnaRegistros(int columna, int maximo) {
        if (existeColumnaRegistros(columna)) {
            tblRegistros.getColumnModel().getColumn(columna).setMaxWidth(maximo);
        }
    }

    private BigDecimal getValorCampo(JTextField campo) {
        try {
            return big.getMoneda(campo.getText());
        } catch (Exception e) {
            return BigDecimal.ZERO;
        }
    }

    private MediosPagoAbono getMediosPago() {
        return new MediosPagoAbono(getValorCampo(txtEfectivo), getValorCampo(txtCheque), getValorCampo(txtTargeta),
                getValorCampo(txtNC), getValorCampo(txtIva), getValorCampo(txtIca), getValorCampo(txtFuente),
                getValorCampo(txtOtro), getValorCampo(txtDescuentos), getValorCampo(txtTransferencia));
    }

    private boolean estaSeleccionada(int fila) {
        Object seleccion = tblCartera.getValueAt(fila, COL_SELECCION);
        return seleccion instanceof Boolean && (Boolean) seleccion;
    }

    private BigDecimal getValorCelda(int fila, int columna) {
        Object valor = tblCartera.getValueAt(fila, columna);

        if (valor == null || valor.toString().trim().isEmpty()) {
            return BigDecimal.ZERO;
        }

        try {
            return big.getMoneda(valor.toString());
        } catch (Exception e) {
            return BigDecimal.ZERO;
        }
    }

    private boolean haySeleccion() {
        for (int i = 0; i < tblCartera.getRowCount(); i++) {
            if (estaSeleccionada(i)) {
                return true;
            }
        }
        return false;
    }

    private boolean carteraCargada() {
        return tblCartera.getModel().getColumnCount() > COL_ABONADO_ANTERIOR;
    }

    private boolean tieneAbono(int fila) {
        return getValorCelda(fila, COL_ABONADO).compareTo(BigDecimal.ZERO) > 0;
    }

    private void limpiarDistribucion() {
        if (!carteraCargada()) {
            return;
        }

        for (int i = 0; i < tblCartera.getRowCount(); i++) {
            tblCartera.setValueAt("", i, COL_ABONADO);
            tblCartera.setValueAt("", i, COL_RESTANTE);
        }
    }

    public void actualizarSaldoCuentasSeleccionadas() {
        if (!carteraCargada()) {
            return;
        }

        BigDecimal total = BigDecimal.ZERO;

        for (int i = 0; i < tblCartera.getRowCount(); i++) {
            if (estaSeleccionada(i)) {
                total = total.add(getValorCelda(i, COL_SALDO));
            }
        }

        txtSaldoCuentas.setText(big.setMoneda(total));
    }

    private BigDecimal distribuirAbonoGeneral(BigDecimal dineroDisponible) {
        limpiarDistribucion();
        if (!carteraCargada()) {
            return dineroDisponible;
        }

        BigDecimal disponible = repartirDinero(dineroDisponible, fila -> facturasPreferidas.contains(facturaFila(fila)));
        disponible = repartirDinero(disponible, fila -> !facturasExcluidas.contains(facturaFila(fila)));
        disponible = repartirDinero(disponible, fila -> facturasExcluidas.contains(facturaFila(fila)));

        actualizandoSeleccion = true;
        try {
            for (int i = 0; i < tblCartera.getRowCount(); i++) {
                boolean seleccionada = tieneAbono(i);
                if (estaSeleccionada(i) != seleccionada) {
                    tblCartera.setValueAt(seleccionada, i, COL_SELECCION);
                }
            }
        } finally {
            actualizandoSeleccion = false;
        }
        actualizarSaldoCuentasSeleccionadas();

        return disponible;
    }

    private String facturaFila(int fila) {
        Object valor = tblCartera.getValueAt(fila, COL_FACTURA);
        return valor == null ? "" : valor.toString();
    }

    private boolean actualizandoSeleccion;

    private void seleccionCambiada(javax.swing.event.TableModelEvent evento) {
        if (actualizandoSeleccion || !rdAbonoGeneral.isSelected() || evento.getColumn() != COL_SELECCION
                || evento.getType() != javax.swing.event.TableModelEvent.UPDATE || evento.getFirstRow() < 0) {
            return;
        }
        int ultima = Math.min(evento.getLastRow(), tblCartera.getModel().getRowCount() - 1);
        for (int fila = evento.getFirstRow(); fila <= ultima; fila++) {
            registrarSeleccionManual(fila);
        }
        javax.swing.SwingUtilities.invokeLater(() -> calcularSaldo(txtEfectivo));
    }

    private void registrarSeleccionManual(int fila) {
        String factura = facturaFila(fila);
        if (estaSeleccionada(fila)) {
            facturasPreferidas.add(factura);
            facturasExcluidas.remove(factura);
        } else {
            facturasExcluidas.add(factura);
            facturasPreferidas.remove(factura);
        }
    }

    private BigDecimal repartirDinero(BigDecimal dineroDisponible, java.util.function.IntPredicate incluir) {
        BigDecimal disponible = dineroDisponible;

        for (int i = 0; i < tblCartera.getRowCount() && disponible.compareTo(BigDecimal.ZERO) > 0; i++) {
            if (!incluir.test(i) || tieneAbono(i)) {
                continue;
            }

            BigDecimal saldo = getValorCelda(i, COL_SALDO);

            if (saldo.compareTo(BigDecimal.ZERO) <= 0) {
                continue;
            }

            BigDecimal abono = disponible.min(saldo);

            tblCartera.setValueAt(big.setMonedaExacta(abono), i, COL_ABONADO);
            tblCartera.setValueAt(big.setMonedaExacta(saldo.subtract(abono)), i, COL_RESTANTE);

            disponible = disponible.subtract(abono);
        }

        return disponible;
    }

    private List<AbonoCuenta> getCuentasConAbono() {
        List<AbonoCuenta> cuentas = new ArrayList<>();

        for (int i = 0; i < tblCartera.getRowCount(); i++) {
            if (!tieneAbono(i)) {
                continue;
            }

            String facturaFila = tblCartera.getValueAt(i, COL_FACTURA).toString();

            cuentas.add(new AbonoCuenta(facturaFila, documentoCuenta(i, facturaFila),
                    getValorCelda(i, COL_VALOR),
                    getValorCelda(i, COL_ABONADO_ANTERIOR),
                    getValorCelda(i, COL_ABONADO),
                    getValorCelda(i, COL_RESTANTE)));
        }

        return cuentas;
    }

    public BigDecimal acumularValores() {
        return getMediosPago().getTotalAbono();
    }

    public void calcularSaldo(JTextField textbox) {
        BigDecimal dineroIngresado = acumularValores();

        if (rdAbonoFactura.isSelected()) {
            calcularSaldoFactura(textbox, dineroIngresado);
        } else {
            calcularSaldoGeneral(textbox, dineroIngresado);
        }
    }

    private void calcularSaldoFactura(JTextField textbox, BigDecimal dineroIngresado) {
        BigDecimal pendiente = big.getMoneda(txtPendiente.getText());

        if (big.getMoneda(textbox.getText()).compareTo(pendiente) > 0 || dineroIngresado.compareTo(pendiente) > 0) {
            ControladorAlertas.alert("La suma excede el valor del saldo");
            textbox.setText(this.simbolo + " 0");
            txtTotalAbonos.setText(txtAbonado.getText());
            textbox.requestFocus();
            return;
        }

        txtTotalAbonos.setText(big.setMoneda(big.getMoneda(txtAbonado.getText()).add(dineroIngresado)));
        txtSaldo.setText(big.setMonedaExacta(big.getMoneda(txtValor.getText()).subtract(big.getMoneda(txtTotalAbonos.getText()))));
    }

    private void calcularSaldoGeneral(JTextField textbox, BigDecimal dineroIngresado) {
        BigDecimal saldoTotalCuentas = getValorCampo(txtSaldoTotal);

        if (dineroIngresado.compareTo(saldoTotalCuentas) > 0) {
            lbEfectivo.requestFocus();
            ControladorAlertas.alert("La suma excede el valor del saldo");
            textbox.setText(this.simbolo + " 0");
            dineroIngresado = acumularValores();
            distribuirAbonoGeneral(dineroIngresado);
        } else {
            distribuirAbonoGeneral(dineroIngresado);
        }

        txtSaldo.setText(big.setMonedaExacta(saldoTotalCuentas.subtract(dineroIngresado)));
    }

    public void cargarCliente(String Id) {

        ModeloContacto nodo = instancias.getSql().getDatosTercero(Id);

        if (nodo.getId() != null) {
            txtNombre.setText(nodo.getNombre());
            txtNombre1.setText(nodo.getNombre());
            txtTelefono.setText(nodo.getTelefono());
            txtCelular.setText(nodo.getCelular());
            txtDireccion.setText(nodo.getDireccion());
            txtTipo.setText(nodo.getTipo());
            txtNombre.requestFocus();

            return;
        }
    }

    public void limpiar() {

        for (int x = 0; x < jPanel6.getComponentCount(); x++) {
            if (jPanel6.getComponent(x) instanceof JTextField) {
                JTextField textField = (JTextField) jPanel6.getComponent(x);
                textField.setText("");
            }
        }
        for (int x = 0; x < jPanel4.getComponentCount(); x++) {
            if (jPanel4.getComponent(x) instanceof JTextField) {
                JTextField textField = (JTextField) jPanel4.getComponent(x);
                textField.setText("");
            }
        }
        txtCuotas.setText("0");
        txtInteres.setText("0");
        txtContrato.setText("");
        int j = tblCuotas.getRowCount();

        for (int i = 0; i < j; i++) {
            modeloPrestamo.removeRow(0);
        }
    }

    public void calcularDomicilios() {
        boolean haySeleccion = false;
        if (esDomicilios()) {
            BigDecimal total = BigDecimal.ZERO;
            for (int i = 0; i < tblRegistros.getRowCount(); i++) {
                if (Boolean.TRUE.equals(tblRegistros.getValueAt(i, COL_REGISTRO_SELECCION_DOMICILIO))) {
                    haySeleccion = true;
                    total = total.add(big.getMoneda(tblRegistros.getValueAt(i, 6).toString()));
                }
            }
            txtTotalizado.setText("TOTALIZADO DOMICILIOS: " + big.setMoneda(total));
        }
        btnFacturar.setVisible(haySeleccion);
        txtTotalizado.setVisible(haySeleccion);
        btnBuscarCuentaPendiente.setVisible(!haySeleccion);
    }

    public String guardar() {
        if (txtAbonado.getText().equals(txtTotalAbonos.getText())) {
            ControladorAlertas.alert("No ha ingresado el metodo de pago");
            return "";
        }

        BigDecimal abonadoAnterior = big.getMoneda(txtAbonado.getText());
        BigDecimal valorAbono = big.getMoneda(txtTotalAbonos.getText()).subtract(abonadoAnterior);

        List<AbonoCuenta> cuentas = new ArrayList<>();
        cuentas.add(new AbonoCuenta(factura, txtFactura.getText(), big.getMoneda(txtValor.getText()),
                abonadoAnterior, valorAbono, big.getMoneda(txtSaldo.getText())));

        List<AbonoCuenta> separesSaldados = obtenerSeparesSaldados(cuentas);
        if (!separesSaldados.isEmpty() && !facturarSeparesQueSeSaldan(cuentas, separesSaldados)) {
            return "";
        }

        if (!validarNotaCredito(getMediosPago().getNotaCredito())) {
            return "";
        }

        String abono = funcionalidadAbonos.obtenerConsecutivoAbono();
        String referencia = funcionalidadAbonos.obtenerReferenciaAbono();
        ModeloContacto nodo = instancias.getSql().getDatosTercero(txtNit.getText());

        if (!funcionalidadAbonos.registrarAbono(abono, referencia, nodo.getIdSistema(), txtComprobante.getText(),
                cuentas, getMediosPago())) {
            avisarAbonoFallidoConSeparesFacturados(separesSaldados);
            return "";
        }

        avisarSeparesSaldados(separesSaldados);

        if (!saltarPasos) {
            ControladorAlertas.alertSuccess("Abono exitoso");
            imprimirAbono(referencia);
            credito = false;
        }

        funcionalidadAbonos.aumentarConsecutivo("ABONO");
        actualizarConsecutivo();

        if (!saltarPasos) {
            btnActualizarActionPerformed(null);
        }

        saltarPasos = false;
        jTabbedPane1.setSelectedIndex(1);

        return abono;
    }

    private List<AbonoCuenta> obtenerSeparesSaldados(List<AbonoCuenta> cuentas) {
        List<AbonoCuenta> saldadas = new ArrayList<>();

        if ("separe".equals(tipoProceso)) {
            for (AbonoCuenta cuenta : cuentas) {
                if (funcionalidadAbonos.quedaSaldada(cuenta)) {
                    saldadas.add(cuenta);
                }
            }
        }

        return saldadas;
    }

    private boolean facturarSeparesQueSeSaldan(List<AbonoCuenta> cuentas, List<AbonoCuenta> separesSaldados) {
        ServicioFacturacionDocumentos servicio = new ServicioFacturacionDocumentos(instancias);

        for (AbonoCuenta cuenta : separesSaldados) {
            String error = servicio.validarSepareAntesDeSaldar(cuenta.getIngreso());
            if (error != null) {
                ControladorAlertas.alert("No se puede generar la factura de " + cuenta.getIngreso()
                        + ": " + error + " El abono no fue guardado.");
                return false;
            }
        }

        List<String> nits = new ArrayList<>();
        nits.add(txtNit.getText());

        List<String> vendedoresSepares = new ArrayList<>();
        for (AbonoCuenta cuenta : separesSaldados) {
            vendedoresSepares.add(servicio.obtenerVendedorDocumento(TipoDocumento.PLAN_SEPARE.getValor(), cuenta.getIngreso()));
        }

        SelectorComprobanteFacturacion.Seleccion seleccion = SelectorComprobanteFacturacion.solicitar(this, servicio, nits,
                TipoDocumento.PLAN_SEPARE.getValor(), vendedoresSepares);
        if (seleccion == null) {
            ControladorAlertas.alert("El abono salda el plan separe y requiere generar la factura. "
                    + "Seleccione el tipo de comprobante para continuar; el abono no fue guardado.");
            return false;
        }

        boolean imprimir = ControladorAlertas.option("¿Desea imprimir la factura?");

        StringBuilder generadas = new StringBuilder();
        for (AbonoCuenta cuenta : separesSaldados) {
            ResultadoFacturacion resultado = servicio.facturarSepareQueSeSalda(cuenta.getIngreso(),
                    seleccion.getIndiceComprobante(), seleccion.getVendedor(), imprimir);

            if (!resultado.isFacturaGenerada()) {
                String yaGeneradas = generadas.length() == 0 ? ""
                        : "\nFacturas ya generadas: " + generadas;
                ControladorAlertas.alert(resultado.getMensajeErrores() + "\nEl abono no fue guardado." + yaGeneradas);
                return false;
            }

            generadas.append(generadas.length() == 0 ? "" : ", ").append(cuenta.getIngreso());
        }

        return true;
    }

    private void avisarSeparesSaldados(List<AbonoCuenta> separesSaldados) {
        if (!separesSaldados.isEmpty()) {
            ControladorAlertas.alertSuccess("Valor saldado");
        }
    }

    private void avisarAbonoFallidoConSeparesFacturados(List<AbonoCuenta> separesSaldados) {
        if (separesSaldados.isEmpty()) {
            return;
        }

        StringBuilder ids = new StringBuilder();
        for (AbonoCuenta cuenta : separesSaldados) {
            ids.append(ids.length() == 0 ? "" : ", ").append(cuenta.getIngreso());
        }

        ControladorAlertas.alert("El abono no se pudo guardar, pero ya se generó la factura de: " + ids
                + ". Revise el estado de la cuenta antes de volver a abonar.");
    }

    private void imprimirAbono(String referencia) {
        GeneradorReporteAbono generador = new GeneradorReporteAbono(instancias);
        new Impresiones.Documentos.ServicioImpresionDocumentos().imprimir(Impresiones.Documentos.TipoDocumentoImpresion.ABONO,
                (copia, imprimirDirecto) -> generador.imprimirAbono(referencia,
                        Impresiones.Documentos.ServicioImpresionDocumentos.etiquetaCopia(copia), imprimirDirecto));
    }

    public void actualizarConsecutivo() {
        if (modoPagos) {
            lbAbono.setText("Pago No.");
            txtNoAbono.setText((String) instancias.getSql().getNumConsecutivo("PAGO")[0]);
            return;
        }
        lbAbono.setText("Abono No.");
        txtNoAbono.setText(funcionalidadAbonos.obtenerConsecutivoMostrado());
    }

    public String guardarGeneral() {

        if (!haySeleccion()) {
            ControladorAlertas.alert("Seleccione una factura para pagar");
            return null;
        }

        BigDecimal dineroDisponible = acumularValores();

        if (dineroDisponible.compareTo(BigDecimal.ZERO) <= 0) {
            ControladorAlertas.alert("No ha añadido ningún valor al abono");
            return "";
        }

        //Se recalcula la distribución para que los abonos que se guardan sean
        //exactamente los que muestra la tabla.
        BigDecimal sinAplicar = distribuirAbonoGeneral(dineroDisponible);
        actualizarSaldoCuentasSeleccionadas();

        if (sinAplicar.compareTo(BigDecimal.ZERO) > 0) {
            ControladorAlertas.alertFail("El valor del abono supera el saldo de las facturas disponibles. Seleccione más facturas o reduzca el valor.");
            return "";
        }

        List<AbonoCuenta> cuentas = getCuentasConAbono();

        if (cuentas.isEmpty()) {
            ControladorAlertas.alertFail("No se pudo distribuir el valor");
            return "";
        }

        List<AbonoCuenta> separesSaldados = obtenerSeparesSaldados(cuentas);
        if (!separesSaldados.isEmpty() && !facturarSeparesQueSeSaldan(cuentas, separesSaldados)) {
            return "";
        }

        if (!validarNotaCredito(getMediosPago().getNotaCredito())) {
            return "";
        }

        String abono = funcionalidadAbonos.obtenerConsecutivoAbono();
        String referencia = funcionalidadAbonos.obtenerReferenciaAbono();
        ModeloContacto nodo = instancias.getSql().getDatosTercero(txtNit.getText());

        if (!funcionalidadAbonos.registrarAbono(abono, referencia, nodo.getIdSistema(), txtComprobante.getText(),
                cuentas, getMediosPago())) {
            avisarAbonoFallidoConSeparesFacturados(separesSaldados);
            return "";
        }

        avisarSeparesSaldados(separesSaldados);
        imprimirAbono(referencia);

        funcionalidadAbonos.aumentarConsecutivo("ABONOGENERAL");
        funcionalidadAbonos.aumentarConsecutivo("ABONO");
        actualizarConsecutivo();

        btnActualizarActionPerformed(null);
        jTabbedPane1.setSelectedIndex(1);

        return "";
    }

    public String guardarAbonoMora(String factura, BigDecimal valorMora) {

        String abono = funcionalidadAbonos.obtenerConsecutivoAbono();
        String referencia = funcionalidadAbonos.obtenerReferenciaAbono();
        ModeloContacto nodo = instancias.getSql().getDatosTercero(txtNit.getText());

        AbonoCuenta cuenta = new AbonoCuenta(factura, factura, valorMora, BigDecimal.ZERO, valorMora, BigDecimal.ZERO);

        if (!funcionalidadAbonos.registrarAbonoMora(abono, referencia, nodo.getIdSistema(),
                txtComprobante.getText(), cuenta, getMediosPagoMora(valorMora))) {
            return null;
        }

        funcionalidadAbonos.aumentarConsecutivo("ABONO");
        actualizarConsecutivo();

        return abono;
    }

    private MediosPagoAbono getMediosPagoMora(BigDecimal valor) {
        BigDecimal[] mora = mediosMora != null ? mediosMora : new BigDecimal[]{valor, BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO};
        return new MediosPagoAbono(mora[0], mora[2], mora[1], mora[3], BigDecimal.ZERO, BigDecimal.ZERO,
                BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO, mora[4]);
    }

    private javax.swing.JTextField[] camposMediosCredito() {
        return new javax.swing.JTextField[]{txtCreditoEfectivo, txtCreditoTarjeta, txtCreditoCheque, txtCreditoNC, txtCreditoTransferencia};
    }

    private BigDecimal[] valoresMediosCredito() {
        javax.swing.JTextField[] campos = camposMediosCredito();
        BigDecimal[] valores = new BigDecimal[campos.length];
        for (int i = 0; i < campos.length; i++) {
            valores[i] = getValorCampo(campos[i]);
        }
        return valores;
    }

    private BigDecimal[] repartirMedios(BigDecimal[] medios, BigDecimal valor) {
        BigDecimal[] asignado = new BigDecimal[medios.length];
        BigDecimal pendiente = valor;
        for (int i = 0; i < medios.length; i++) {
            asignado[i] = medios[i].min(pendiente.max(BigDecimal.ZERO));
            pendiente = pendiente.subtract(asignado[i]);
        }
        return asignado;
    }

    private void actualizarMedioCredito(javax.swing.JTextField campo) {
        String texto = campo.getText().trim();
        if (texto.isEmpty() || texto.equals(this.simbolo)) {
            campo.setText(this.simbolo + " 0");
        } else {
            campo.setText(big.setMoneda(getValorCampo(campo)));
        }

        BigDecimal total = BigDecimal.ZERO;
        for (BigDecimal valor : valoresMediosCredito()) {
            total = total.add(valor);
        }

        if (campo == txtCreditoNC && getValorCampo(campo).signum() > 0) {
            BigDecimal disponibleNc = notaCreditoDisponible();
            if (getValorCampo(campo).compareTo(disponibleNc) > 0) {
                ControladorAlertas.alert(disponibleNc.signum() > 0
                        ? "Valor no valido, el cliente solo cuenta con " + big.setMoneda(disponibleNc) + " en notas crédito"
                        : "El cliente no tiene saldo disponible en notas crédito");
                total = total.subtract(getValorCampo(campo));
                campo.setText(this.simbolo + " 0");
                campo.requestFocus();
            }
        }

        BigDecimal saldo = getValorCampo(txtTotalIntereses);
        if (total.compareTo(saldo) > 0) {
            ControladorAlertas.alert("La suma de los medios de pago supera el saldo del crédito");
            total = total.subtract(getValorCampo(campo));
            campo.setText(this.simbolo + " 0");
            campo.requestFocus();
        }

        txtAbonar.setText(big.setMoneda(total));
        previsualizarAbonoCredito(total);
    }

    private static final int COL_CUOTA_PENDIENTE = 6;
    private static final int COL_CUOTA_ESTE_ABONO = 10;

    private void previsualizarAbonoCredito(BigDecimal total) {
        if (tblCuotas.getColumnCount() <= COL_CUOTA_ESTE_ABONO) {
            return;
        }
        tblCuotas.clearSelection();
        BigDecimal disponible = total == null ? BigDecimal.ZERO : total;
        int primera = -1;
        for (int i = 0; i < tblCuotas.getRowCount(); i++) {
            BigDecimal pendiente = valorCuota(i, COL_CUOTA_PENDIENTE);
            BigDecimal asignado = disponible.min(pendiente).max(BigDecimal.ZERO);
            if (pendiente.signum() <= 0 || asignado.signum() <= 0) {
                tblCuotas.setValueAt("", i, COL_CUOTA_ESTE_ABONO);
                continue;
            }
            tblCuotas.setValueAt(big.setMonedaExacta(asignado), i, COL_CUOTA_ESTE_ABONO);
            tblCuotas.addRowSelectionInterval(i, i);
            if (primera < 0) {
                primera = i;
            }
            disponible = disponible.subtract(asignado);
        }
        if (primera >= 0) {
            tblCuotas.scrollRectToVisible(tblCuotas.getCellRect(primera, 0, true));
        }
    }

    private BigDecimal valorCuota(int fila, int columna) {
        Object valor = tblCuotas.getValueAt(fila, columna);
        String texto = valor == null ? "" : valor.toString().trim();
        if (texto.isEmpty() || texto.equals(this.simbolo)) {
            return BigDecimal.ZERO;
        }
        try {
            return big.getMoneda(texto);
        } catch (RuntimeException e) {
            return BigDecimal.ZERO;
        }
    }

    private void limpiarMediosCredito() {
        for (javax.swing.JTextField campo : camposMediosCredito()) {
            campo.setText(this.simbolo + " 0");
        }
        txtAbonar.setText(this.simbolo + " 0");
        mediosMora = null;
        previsualizarAbonoCredito(BigDecimal.ZERO);
        actualizarColumnaMora();
    }

    public void cargarPrestamo(String Contrato) {

        limpiar();
        limpiarMediosCredito();

        ndPrestamo nodo = instancias.getSql().getDatosPrestamo(Contrato);

        if (nodo.getContrato() != null) {
            ModeloContacto datosCliente = instancias.getSql().getDatosTercero(nodo.getCliente());
            txtNumeroDocumento.setText(datosCliente.getId());

            txtFactura.setText(nodo.getFactura());
            txtInteres.setText(nodo.getInteres());
            txtFechaDesenvolso.setText(metodos.fecha(nodo.getFechaDesenvolso()));
            txtValorAprovado.setText(big.setMoneda(big.getBigDecimal(nodo.getValorAprovado())));
            txtCuotas.setText(big.setMoneda(big.getBigDecimal(nodo.getCuotas())));

            ndGarantia nodo2 = instancias.getSql().getDatosAbonos(nodo.getFactura());
            txtVendedor.setText(nodo2.getVendedor());
            BigDecimal saldo = big.getBigDecimal(nodo.getTotal());
            txtContrato.setText(nodo.getContrato());
            cargarCliente(txtNumeroDocumento.getText());
            Object[][] datos = instancias.getSql().getCuotasPrestamo(nodo.getContrato());
            int abonos = 0, cont = 0;
            for (Object[] dato : datos) {
                String miFecha = metodosGenerales.fecha();
                dato[1] = metodos.fecha(dato[1].toString());
                dato[2] = big.setMonedaExacta(big.getBigDecimal(dato[2]));
                dato[3] = metodos.fecha(dato[3].toString());
                dato[7] = big.setMonedaExacta(big.getBigDecimal(dato[7]));
                dato[5] = big.setMonedaExacta(big.getBigDecimal(dato[5].toString()));
                dato[8] = big.setMoneda(big.getBigDecimal(dato[8].toString()));
                saldo = saldo.subtract(big.getBigDecimal(dato[6].toString()));

                dato[6] = big.setMonedaExacta(big.getMoneda(dato[2].toString()).subtract(big.getBigDecimal(dato[6].toString())));

                long fecha;
                long diasMora, diasMora2;

                fecha = metodos.restarFecha(metodosGenerales.fecha(), dato[1].toString());

                if (fecha < 0) {

                    if (big.getMoneda(dato[7].toString()).toString().equals("0")) {
                        dato[7] = big.setMonedaExacta(big.getMoneda(dato[6].toString()));
                    } else {
                        dato[7] = big.setMonedaExacta(big.getMoneda(dato[7].toString()));
                    }

                    if (dato[9].toString().equals("PENDIENTE") || dato[9].toString().equals("VENCIDA")) {
//                        if (dato[3].toString().equals(metodos.fecha(nodo.getFecha()))) {
                        int j = 0;
                        fecha = fecha * -1;
                        diasMora = fecha;
                        diasMora2 = fecha;
                        while (diasMora > Long.valueOf(DatosMaestra.getDiasCobrarMora())) {
                            miFecha = metodos.sumarMeses(miFecha, -1);
                            fecha = metodos.restarFecha(miFecha, metodosGenerales.fecha());
                            diasMora = diasMora2 - fecha;
                            j++;
                        }
                        BigDecimal moraGenerada = big.getMoneda(dato[6].toString())
                                .multiply(big.getBigDecimal(DatosMaestra.getPorcentajeMora()))
                                .multiply(BigDecimal.valueOf(j))
                                .divide(BigDecimal.valueOf(100));
                        dato[5] = big.setMonedaExacta(moraGenerada.subtract(big.getMoneda(dato[8].toString())).max(BigDecimal.ZERO));
                    } else {
                        dato[5] = big.setMonedaExacta(big.getMoneda(dato[5].toString()).subtract(big.getMoneda(dato[8].toString())));
                    }
                    dato[6] = big.setMonedaExacta(big.getMoneda(dato[6].toString()).add(big.getMoneda(dato[5].toString())));
                    saldo = saldo.add(big.getMoneda(dato[5].toString()));
                }

                if (!dato[6].toString().equals(this.simbolo + " 0")) {
                    dato[3] = "";
                    fecha = metodos.restarFecha(metodosGenerales.fecha(), dato[1].toString());
                    if (fecha >= 0) {
                        dato[4] = "PENDIENTE";
                    } else {
                        dato[4] = "ATRASADA";
                    }
                    abonos++;
                } else {
                    fecha = metodos.restarFecha(dato[3].toString(), dato[1].toString());
                    if (fecha >= 0) {
                        dato[4] = "SALDADA";
                        dato[5] = this.simbolo + " 0";
                    } else {
                        dato[4] = "SALDADA-ATRASADA";
                        dato[5] = this.simbolo + " 0";
                    }
                    cont++;
                }
                modeloPrestamo.addRow(dato);
            }

            txtCuotas1.setText(cont + "");
            txtCuotas.setText(modeloPrestamo.getValueAt(modeloPrestamo.getRowCount() - 1, 0).toString());
            txtTotalIntereses.setText(big.setMoneda(saldo));

            tblRegistros.setToolTipText(abonos + "");
            actualizarColumnaMora();

            for (int i = 0; i < tblCuotas.getRowCount(); i++) {
                if (!tblCuotas.getValueAt(i, 7).toString().equals(this.simbolo + " 0")) {
                    ndCuota nodoCuota = instancias.getSql().getDatosCuota(txtContrato.getText() + "-" + modeloPrestamo.getValueAt(i, 0));
                    nodoCuota.setMora((big.getMoneda(tblCuotas.getValueAt(i, 5).toString()).add(big.getMoneda(tblCuotas.getValueAt(i, 8).toString()))).toString());
                    instancias.getSql().modificarCuota(nodoCuota);
                }
            }
            calcularSaldo(txtAbonar);
        }
    }

    private void buscarCuentaPendiente() {
        if (esPagos()) {
            buscarCuentaPorPagar();
            return;
        }
        String consecutivo = prefijoDocumento() + txtConsecutivo.getText();
        factura = "";

        int fila = buscarFilaDocumento(consecutivo);
        if (fila < 0 && !esDomicilios()) {
            for (String tipo : new String[]{"", "separe", "notadebito"}) {
                tipoProceso = tipo;
                consecutivo = prefijoDocumento() + txtConsecutivo.getText();
                fila = buscarFilaDocumento(consecutivo);
                if (fila >= 0) {
                    break;
                }
            }
        }
        if (fila < 0) {
            ControladorAlertas.alert("Factura no valida");
            return;
        }

        factura = valorRegistro(fila, 0);
        aplicarModoPago(false);

        txtFactura.setText(consecutivo);
        txtNit.setText(valorRegistro(fila, 1));
        txtNombre.setText(valorRegistro(fila, 2));
        txtNombre1.setText(valorRegistro(fila, 2));
        txtValor.setText(valorRegistro(fila, 5));

        NC = sumarNotasCredito(txtNit.getText());
        nitNotaCredito = txtNit.getText().trim();
        cargarSaldosDocumento();
        reiniciarMediosPago();

        calcularSaldo(txtAbonar);
        boolean conSaldo = !txtTotalIntereses.getText().equals(this.simbolo + " 0");
        for (javax.swing.JTextField campo : camposMediosCredito()) {
            campo.setEditable(conSaldo);
        }

        if ("1".equals(valorRegistro(fila, 10))) {
            cargarPrestamo("FACT-" + txtConsecutivo.getText());
            jTabbedPane1.setSelectedIndex(2);
        } else {
            jTabbedPane1.setSelectedIndex(0);
            mostrarCarteraDelCliente(fila);
        }
    }

    private boolean esDomicilios() {
        return TIPO_DOMICILIOS.equals(cmbTipo.getSelectedItem());
    }

    private DefaultTableModel modeloCartera() {
        DefaultTableModel cartera = instancias.getSql().getRegistrosCxc("FACT");
        agregarFilas(cartera, instancias.getSql().getRegistrosCxc("NOTADEBITO"));
        agregarFilas(cartera, instancias.getSql().getRegistrosCxcSepare("factura"));
        return cartera;
    }

    private void agregarFilas(DefaultTableModel destino, DefaultTableModel origen) {
        int columnas = Math.min(destino.getColumnCount(), origen.getColumnCount());
        for (int i = 0; i < origen.getRowCount(); i++) {
            Object[] fila = new Object[destino.getColumnCount()];
            for (int c = 0; c < columnas; c++) {
                fila[c] = origen.getValueAt(i, c);
            }
            destino.addRow(fila);
        }
    }

    private void seleccionarTipoDeFila(int fila) {
        if (fila < 0 || esDomicilios() || esPagos()) {
            return;
        }
        String documento = valorRegistro(fila, 0);
        if (documento.startsWith("SEPARE-")) {
            tipoProceso = "separe";
        } else if (documento.startsWith("ND-")) {
            tipoProceso = "notadebito";
        } else {
            tipoProceso = "";
        }
    }

    private String prefijoDocumento() {
        switch (tipoProceso) {
            case "separe":
                return "SEPARE-";
            case "cuentaCobro":
                return "CCOBRO-";
            case "notadebito":
                return "ND-";
            case "pago":
                return "ING-";
            default:
                return "FACT-";
        }
    }

    private String consecutivoSinPrefijo(String idDocumento) {
        String prefijo = prefijoDocumento();
        return idDocumento.startsWith(prefijo) ? idDocumento.substring(prefijo.length()) : idDocumento;
    }

    private int buscarFilaDocumento(String consecutivo) {
        for (int i = 0; i < tblRegistros.getRowCount(); i++) {
            if (consecutivo.equals(valorRegistro(i, 0))) {
                return i;
            }
        }
        return -1;
    }

    private String valorRegistro(int fila, int columna) {
        Object valor = tblRegistros.getValueAt(fila, columna);
        return valor == null ? "" : valor.toString();
    }

    private BigDecimal notaCreditoDisponible() {
        String nit = txtNit.getText().trim();
        if (esPagos() || nit.isEmpty()) {
            return BigDecimal.ZERO;
        }
        if (NC == null || !nit.equals(nitNotaCredito)) {
            NC = sumarNotasCredito(nit);
            nitNotaCredito = nit;
        }
        return NC;
    }

    private boolean validarNotaCredito(BigDecimal valorNotaCredito) {
        if (valorNotaCredito == null || valorNotaCredito.signum() <= 0) {
            return true;
        }
        NC = null;
        BigDecimal disponible = notaCreditoDisponible();
        if (valorNotaCredito.compareTo(disponible) > 0) {
            ControladorAlertas.alertFail("El valor en nota crédito (" + big.setMoneda(valorNotaCredito)
                    + ") supera el saldo disponible del cliente (" + big.setMoneda(disponible) + ")");
            return false;
        }
        return true;
    }

    private BigDecimal sumarNotasCredito(String nit) {
        ModeloContacto tercero = instancias.getSql().getDatosTercero(nit);
        BigDecimal total = BigDecimal.ZERO;
        if (tercero == null || tercero.getIdSistema() == null) {
            return total;
        }

        for (Object[] nota : instancias.getSql().getNcCliente(tercero.getIdSistema())) {
            total = total.add(big.getBigDecimal(nota[0].toString()));
        }

        return total;
    }

    private void cargarSaldosDocumento() {
        BigDecimal totalAbonos = BigDecimal.ZERO;

        for (Object[] abono : instancias.getSql().getRegistrosAbonos(factura)) {
            totalAbonos = totalAbonos.add(big.getBigDecimal(abono[2]));
        }

        txtAbonado.setText(big.setMoneda(totalAbonos));

        BigDecimal saldoPendiente = big.getMoneda(txtValor.getText()).subtract(totalAbonos);
        txtPendiente.setText(big.setMonedaExacta(saldoPendiente));
        txtSaldo.setText(big.setMonedaExacta(saldoPendiente));
        txtSaldoTotal.setText(big.setMonedaExacta(saldoPendiente));
    }

    private void reiniciarMediosPago() {
        String cero = this.simbolo + " 0";

        txtTotalAbonos.setText(cero);
        txtEfectivo.setText(cero);
        txtCheque.setText(cero);
        txtTargeta.setText(cero);
        txtTransferencia.setText(cero);
        txtNC.setText(cero);
        txtIca.setText(cero);
        txtIva.setText(cero);
        txtFuente.setText(cero);
        txtOtro.setText(cero);
        txtDescuentos.setText(cero);
        txtSaldoCuentas.setText(cero);
        txtComprobante.setText("");
    }

    private void mostrarCarteraDelCliente(int fila) {
        if (!tipoProceso.equals("domicilio") && !tipoProceso.equals("")) {
            ocultarCarteraDelCliente();
            return;
        }

        boolean domicilios = esDomicilios();

        String nit = valorRegistro(fila, 1);
        List<CuentaPendiente> cuentas;
        try {
            cuentas = domicilios
                    ? daoCartera.cuentasPendientesDomicilioPorCliente(nit)
                    : daoCartera.cuentasPendientesPorCliente(nit);
        } catch (SQLException ex) {
            Logger.getLogger(VistaAbonos.class.getName()).log(Level.SEVERE, null, ex);
            ControladorAlertas.alertFail("No se pudo consultar la cartera del cliente: " + ex.getMessage());
            ocultarCarteraDelCliente();
            return;
        }

        tblCartera.setModel(crearModeloCartera(cuentas));
        tblCartera.getModel().addTableModelListener(this::seleccionCambiada);
        ocultarColumnaCartera(COL_FACTURA_INTERNA);
        ocultarColumnaCartera(COL_ABONADO_ANTERIOR);

        rdAbonoFactura.setSelected(true);
        rdAbonoFactura.setEnabled(true);
        rdAbonoGeneral.setEnabled(true);
        jScrollPane3.setVisible(true);
        tblCartera.setVisible(true);
        aplicarTipoAbono();
    }

    private DefaultTableModel crearModeloCartera(List<CuentaPendiente> cuentas) {
        DefaultTableModel modelo = modeloCarteraVacio(COLUMNAS_CARTERA);
        for (CuentaPendiente cuenta : cuentas) {
            modelo.addRow(new Object[]{
                cuenta.getFactura(),
                formatearFechaCartera(cuenta.getFechaFactura()),
                formatearFechaCartera(cuenta.getFechaVencimiento()),
                big.setMonedaExacta(cuenta.getValor()),
                big.setMonedaExacta(cuenta.getSaldo()),
                cuenta.getEdadCartera(),
                cuenta.getEstadoVencimiento(),
                cuenta.getFacturaInterna(),
                false,
                "",
                "",
                big.setMonedaExacta(cuenta.getAbonadoAnterior())
            });
        }
        return modelo;
    }

    private static String formatearFechaCartera(LocalDate fecha) {
        return fecha == null ? "" : fecha.format(FORMATO_FECHA_CARTERA);
    }

    private void ocultarColumnaCartera(int columna) {
        tblCartera.getColumnModel().getColumn(columna).setMinWidth(0);
        tblCartera.getColumnModel().getColumn(columna).setPreferredWidth(0);
        tblCartera.getColumnModel().getColumn(columna).setMaxWidth(0);
    }

    private void ocultarCarteraDelCliente() {
        DefaultTableModel modeloCartera = (DefaultTableModel) tblCartera.getModel();
        while (modeloCartera.getRowCount() > 0) {
            modeloCartera.removeRow(0);
        }

        rdAbonoFactura.setSelected(true);
        rdAbonoFactura.setEnabled(false);
        rdAbonoGeneral.setEnabled(false);
        jScrollPane3.setVisible(false);
        tblCartera.setVisible(false);
        aplicarTipoAbono();
    }

    private boolean esPagos() {
        return TIPO_CUENTAS_POR_PAGAR.equals(cmbTipo.getSelectedItem());
    }

    private void aplicarPermisosTipoCartera() {
        Modelo.Usuarios.ModeloUsuarioSesion usuario = instancias.getUsuarioLog();
        if (usuario == null) {
            return;
        }
        cargandoTipos = true;
        try {
            if (!usuario.isAbonosCxC()) {
                cmbTipo.removeItem(TIPO_CARTERA);
                cmbTipo.removeItem(TIPO_DOMICILIOS);
            }
            if (!usuario.isAbonosCxP()) {
                cmbTipo.removeItem(TIPO_CUENTAS_POR_PAGAR);
            }
        } finally {
            cargandoTipos = false;
        }
    }

    private void tipoCarteraCambiado() {
        limpiarFiltros();
        cargarTabla();
        actualizarTitulo();
    }

    public void actualizarTitulo() {
        if (instancias.getMenu() == null || !isSelected()) {
            return;
        }
        Object tipo = cmbTipo.getSelectedItem();
        String titulo = tipo == null ? "ABONOS Y PAGOS" : (esPagos() ? "PAGOS " : "ABONOS ") + tipo;
        instancias.getMenu().cambiarTitulo(titulo);
    }

    private void limpiarFiltros() {
        for (javax.swing.text.JTextComponent campo : new javax.swing.text.JTextComponent[]{txtConsecutivo, txtDocumentoFiltro,
            txtNombreFiltro, txtConseManual, txtVendedorFiltro, txtPlaca, txtMes}) {
            campo.setText("");
        }
        if (jComboBox1.getItemCount() > 0) {
            jComboBox1.setSelectedIndex(0);
        }
    }

    private void aplicarTextosTipoCartera(boolean pagos) {
        lbNit4.setText(pagos ? "Proveedor" : "Cliente");
        lbNit3.setText(pagos ? "NIT proveedor" : "NIT cliente");
        lbNit2.setText(pagos ? "Número ingreso" : "Número factura");
        lbVendedor.setVisible(!pagos);
        txtVendedorFiltro.setVisible(!pagos);
        btnBuscarCuentaPendiente.setText(pagos ? "Pagar" : "Abonar");
    }

    private void aplicarModoPago(boolean pagos) {
        modoPagos = pagos;
        jTabbedPane1.setTitleAt(0, pagos ? "Generar pago" : "Generar abono");
        pnlSaldo.setTitulo(pagos ? "Resumen del pago" : "Resumen del abono");
        lbAbonado.setText(pagos ? "Pagado" : "Abonado");
        lbNit26.setText(pagos ? "Saldo compras seleccionadas" : "Saldo cuentas seleccionadas");
        rdAbonoFactura.setText(pagos ? "Pago única factura" : "Abono única factura");
        rdAbonoGeneral.setText(pagos ? "Pago múltiples facturas" : "Abono múltiples facturas");
        lbNit27.setText(pagos ? "Total pagado con este pago" : "Total abonado con este pago");
        lbNit24.setText(pagos ? "Saldo después del pago" : "Saldo después del abono");
        pnlSaldo.repaint();
        lbNC.setVisible(!pagos);
        txtNC.setVisible(!pagos);
        actualizarConsecutivo();
    }

    private static String textoCelda(DefaultTableModel origen, int fila, int columna) {
        Object valor = origen.getValueAt(fila, columna);
        return valor == null ? "" : valor.toString();
    }

    private String fechaCuenta(String fecha) {
        return fecha.trim().isEmpty() ? "" : metodos.fecha(fecha);
    }

    private DefaultTableModel modeloCuentasPorPagar() {
        DefaultTableModel origen = instancias.getSql().getRegistrosCxp();
        DefaultTableModel registros = new DefaultTableModel(COLUMNAS_REGISTROS_PAGOS, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        for (int i = 0; i < origen.getRowCount(); i++) {
            registros.addRow(new Object[]{
                textoCelda(origen, i, 0), textoCelda(origen, i, 2), textoCelda(origen, i, 3), textoCelda(origen, i, 4),
                textoCelda(origen, i, 5), textoCelda(origen, i, 6), textoCelda(origen, i, 7), textoCelda(origen, i, 8),
                textoCelda(origen, i, 9), textoCelda(origen, i, 1), "0", "", "", ""
            });
        }
        return registros;
    }

    private DefaultTableModel modeloCarteraVacio(String[] columnas) {
        return new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == COL_SELECCION && rdAbonoGeneral.isSelected();
            }

            @Override
            public Class<?> getColumnClass(int columnIndex) {
                return columnIndex == COL_SELECCION ? Boolean.class : Object.class;
            }
        };
    }

    private String documentoCuenta(int fila, String facturaFila) {
        if (!modoPagos) {
            return facturaFila;
        }
        Object documento = tblCartera.getValueAt(fila, COL_FACTURA_INTERNA);
        return documento == null ? "" : documento.toString();
    }

    private void buscarCuentaPorPagar() {
        tipoProceso = "pago";
        int fila = buscarFilaDocumento(prefijoDocumento() + txtConsecutivo.getText());
        if (fila < 0) {
            ControladorAlertas.alert("Factura no valida");
            return;
        }

        aplicarModoPago(true);
        factura = valorRegistro(fila, 0);
        txtFactura.setText(valorRegistro(fila, 9));
        txtNit.setText(valorRegistro(fila, 1));
        txtNombre.setText(valorRegistro(fila, 2));
        txtNombre1.setText(valorRegistro(fila, 2));
        txtValor.setText(valorRegistro(fila, 5));
        NC = null;

        BigDecimal totalPagos = BigDecimal.ZERO;
        for (Object[] pago : instancias.getSql().getRegistrosPagos(factura)) {
            totalPagos = totalPagos.add(big.getBigDecimal(pago[2]));
        }
        BigDecimal pendiente = big.getMoneda(txtValor.getText()).subtract(totalPagos);
        txtAbonado.setText(big.setMoneda(totalPagos));
        txtPendiente.setText(big.setMonedaExacta(pendiente));
        txtSaldo.setText(big.setMonedaExacta(pendiente));
        txtSaldoTotal.setText(big.setMonedaExacta(pendiente));
        reiniciarMediosPago();

        jTabbedPane1.setSelectedIndex(0);
        mostrarCuentasPorPagarDelProveedor(valorRegistro(fila, 1));
        calcularSaldo(txtEfectivo);
    }

    private void mostrarCuentasPorPagarDelProveedor(String nit) {
        DefaultTableModel origen = instancias.getSql().getRegistrosCxpPorProveedor(nit);
        DefaultTableModel cuentas = modeloCarteraVacio(COLUMNAS_CARTERA_PAGOS);
        for (int i = 0; i < origen.getRowCount(); i++) {
            BigDecimal valor = big.getBigDecimal(textoCelda(origen, i, 6));
            BigDecimal saldo = big.getBigDecimal(textoCelda(origen, i, 7));
            cuentas.addRow(new Object[]{
                textoCelda(origen, i, 0),
                fechaCuenta(textoCelda(origen, i, 4)),
                fechaCuenta(textoCelda(origen, i, 5)),
                big.setMonedaExacta(valor),
                big.setMonedaExacta(saldo),
                textoCelda(origen, i, 8),
                textoCelda(origen, i, 9),
                textoCelda(origen, i, 1),
                false,
                "",
                "",
                big.setMonedaExacta(valor.subtract(saldo))
            });
        }

        tblCartera.setModel(cuentas);
        tblCartera.getModel().addTableModelListener(this::seleccionCambiada);
        ocultarColumnaCartera(COL_ABONADO_ANTERIOR);

        rdAbonoFactura.setSelected(true);
        rdAbonoFactura.setEnabled(true);
        rdAbonoGeneral.setEnabled(true);
        jScrollPane3.setVisible(true);
        tblCartera.setVisible(true);
        aplicarTipoAbono();
    }

    private String comprobantePago() {
        String comprobante = txtComprobante.getText().trim();
        return comprobante.isEmpty() ? "0" : comprobante;
    }

    private void finalizarPago(String mensaje, String pago) {
        ControladorAlertas.alertSuccess(mensaje);
        imprimirPago(pago);
        actualizarConsecutivo();
        jTabbedPane1.setSelectedIndex(1);
        btnActualizarActionPerformed(null);
    }

    private void imprimirPago(String pago) {
        GeneradorReporteAbono generador = new GeneradorReporteAbono(instancias);
        new Impresiones.Documentos.ServicioImpresionDocumentos().imprimir(Impresiones.Documentos.TipoDocumentoImpresion.ABONO,
                (copia, imprimirDirecto) -> generador.imprimirPago(pago,
                        Impresiones.Documentos.ServicioImpresionDocumentos.etiquetaCopia(copia), imprimirDirecto));
    }

    private void guardarPago() {
        if (txtAbonado.getText().equals(txtTotalAbonos.getText())) {
            ControladorAlertas.alert("Ingrese el método de pago");
            return;
        }

        MediosPagoAbono medios = getMediosPago();
        BigDecimal abonadoAnterior = big.getMoneda(txtAbonado.getText());
        BigDecimal valorAbono = big.getMoneda(txtTotalAbonos.getText()).subtract(abonadoAnterior);
        BigDecimal saldoRestante = big.getMoneda(txtSaldo.getText());

        List<AbonoCuenta> cuentas = new ArrayList<>();
        cuentas.add(new AbonoCuenta(factura, txtFactura.getText(), big.getMoneda(txtValor.getText()),
                abonadoAnterior, valorAbono, saldoRestante));

        String pago = funcionalidadPagos.obtenerConsecutivoPago();

        if (!instancias.getGastos().validarVigenciaComprobante()) {
            return;
        }

        funcionalidadPagos.registrarEgreso(txtNit.getText(), medios.getTotalEgreso(false),
                funcionalidadPagos.unirDocumentos(cuentas), funcionalidadPagos.obtenerConcepto(saldoRestante), pago, medios);

        ModeloContacto nodo = instancias.getSql().getDatosTercero(txtNit.getText());
        if (!funcionalidadPagos.registrarPago(pago, nodo.getIdSistema(), comprobantePago(), cuentas, medios, factura)) {
            return;
        }

        funcionalidadPagos.aumentarConsecutivo("PAGO");
        finalizarPago("Pago exitoso", pago);
    }

    private void guardarPagoGeneral() {
        if (!haySeleccion()) {
            ControladorAlertas.alert("Seleccione una factura para pagar");
            return;
        }

        BigDecimal dineroDisponible = acumularValores();
        if (dineroDisponible.compareTo(BigDecimal.ZERO) <= 0) {
            ControladorAlertas.alert("Ingrese el método de pago");
            return;
        }

        BigDecimal sinAplicar = distribuirAbonoGeneral(dineroDisponible);
        actualizarSaldoCuentasSeleccionadas();
        if (sinAplicar.compareTo(BigDecimal.ZERO) > 0) {
            ControladorAlertas.alertFail("No se puede superar el saldo pendiente");
            return;
        }

        List<AbonoCuenta> cuentas = getCuentasConAbono();
        if (cuentas.isEmpty()) {
            ControladorAlertas.alertFail("No se pudo distribuir el valor");
            return;
        }

        MediosPagoAbono medios = getMediosPago();
        String pago = funcionalidadPagos.obtenerConsecutivoPago();
        ModeloContacto nodo = instancias.getSql().getDatosTercero(txtNit.getText());

        if (!instancias.getGastos().validarVigenciaComprobante()) {
            return;
        }

        funcionalidadPagos.registrarEgreso(nodo.getIdSistema(), medios.getTotalEgreso(true),
                funcionalidadPagos.unirDocumentos(cuentas),
                funcionalidadPagos.obtenerConcepto(big.getMoneda(txtSaldo.getText())), pago, medios);

        if (!funcionalidadPagos.registrarPago(pago, nodo.getIdSistema(), comprobantePago(), cuentas, medios, factura)) {
            return;
        }

        funcionalidadPagos.aumentarConsecutivo("PAGO");
        funcionalidadPagos.aumentarConsecutivo("ABONOGENERAL");
        finalizarPago("Pago exitoso", pago);
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private Vista.Estilos.Componentes.BotonAccion btnActualizar;
    private Vista.Estilos.Componentes.BotonAccion btnBuscTerceros2;
    private Vista.Estilos.Componentes.BotonAccion btnBuscarCuentaPendiente;
    private Vista.Estilos.Componentes.BotonAccion btnFacturar;
    private Vista.Estilos.Componentes.BotonAccion btnGenerarCertificado;
    private Vista.Estilos.Componentes.BotonAccion btnGenerarEstadoCuenta;
    private Vista.Estilos.Componentes.BotonAccion btnGuardarAbono;
    private Vista.Estilos.Componentes.BotonAccion btnGuardarAbonoCredito;
    private Vista.Estilos.Componentes.BotonAccion btnVolver;
    private Vista.Estilos.Componentes.CampoLista cmbListas;
    private Vista.Estilos.Componentes.CampoLista cmbTipo;
    private javax.swing.ButtonGroup grupoAbono;
    private Vista.Estilos.Componentes.CampoLista jComboBox1;
    private Vista.Estilos.Componentes.PanelTarjeta jPanel1;
    private javax.swing.JPanel jPanel11;
    private javax.swing.JPanel jPanel12;
    private javax.swing.JPanel jPanel2;
    private Vista.Estilos.Componentes.PanelTarjeta jPanel4;
    private Vista.Estilos.Componentes.PanelTarjeta jPanel6;
    private javax.swing.JPanel jPanel7;
    private Vista.Estilos.Componentes.PanelTarjeta jPanel8;
    private javax.swing.JPanel jPanel9;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JScrollPane jScrollPane3;
    private javax.swing.JSeparator jSeparator1;
    private javax.swing.JTabbedPane jTabbedPane1;
    private Vista.Estilos.Componentes.Etiqueta lbAbonado;
    private Vista.Estilos.Componentes.Etiqueta lbAbono;
    private Vista.Estilos.Componentes.Etiqueta lbCelular;
    private Vista.Estilos.Componentes.Etiqueta lbCelular1;
    private Vista.Estilos.Componentes.Etiqueta lbCheque;
    private Vista.Estilos.Componentes.Etiqueta lbCheque1;
    private Vista.Estilos.Componentes.Etiqueta lbComprobante;
    private Vista.Estilos.Componentes.Etiqueta lbCreditoCheque;
    private Vista.Estilos.Componentes.Etiqueta lbCreditoEfectivo;
    private Vista.Estilos.Componentes.Etiqueta lbCreditoNC;
    private Vista.Estilos.Componentes.Etiqueta lbCreditoTarjeta;
    private Vista.Estilos.Componentes.Etiqueta lbDireccion;
    private Vista.Estilos.Componentes.Etiqueta lbDireccion3;
    private Vista.Estilos.Componentes.Etiqueta lbDireccion4;
    private Vista.Estilos.Componentes.Etiqueta lbEfectivo;
    private Vista.Estilos.Componentes.Etiqueta lbEfectivo1;
    private Vista.Estilos.Componentes.Etiqueta lbMes;
    private Vista.Estilos.Componentes.Etiqueta lbNC;
    private Vista.Estilos.Componentes.Etiqueta lbNC1;
    private Vista.Estilos.Componentes.Etiqueta lbNC2;
    private Vista.Estilos.Componentes.Etiqueta lbNit;
    private Vista.Estilos.Componentes.Etiqueta lbNit1;
    private Vista.Estilos.Componentes.Etiqueta lbNit12;
    private Vista.Estilos.Componentes.Etiqueta lbNit2;
    private Vista.Estilos.Componentes.Etiqueta lbNit24;
    private Vista.Estilos.Componentes.Etiqueta lbNit25;
    private Vista.Estilos.Componentes.Etiqueta lbNit26;
    private Vista.Estilos.Componentes.Etiqueta lbNit27;
    private Vista.Estilos.Componentes.Etiqueta lbNit3;
    private Vista.Estilos.Componentes.Etiqueta lbNit4;
    private Vista.Estilos.Componentes.Etiqueta lbNit5;
    private Vista.Estilos.Componentes.Etiqueta lbNit6;
    private Vista.Estilos.Componentes.Etiqueta lbNit7;
    private Vista.Estilos.Componentes.Etiqueta lbNombre;
    private Vista.Estilos.Componentes.Etiqueta lbPendiente;
    private Vista.Estilos.Componentes.Etiqueta lbPlaca;
    private Vista.Estilos.Componentes.Etiqueta lbRazon;
    private Vista.Estilos.Componentes.Etiqueta lbRazon1;
    private Vista.Estilos.Componentes.Etiqueta lbRazon2;
    private Vista.Estilos.Componentes.Etiqueta lbTargeta;
    private Vista.Estilos.Componentes.Etiqueta lbTargeta1;
    private Vista.Estilos.Componentes.Etiqueta lbTelefono;
    private Vista.Estilos.Componentes.Etiqueta lbTelefono3;
    private Vista.Estilos.Componentes.Etiqueta lbTelefono4;
    private Vista.Estilos.Componentes.Etiqueta lbTelefono5;
    private Vista.Estilos.Componentes.Etiqueta lbTituloDeducciones;
    private Vista.Estilos.Componentes.Etiqueta lbTituloMediosPago;
    private Vista.Estilos.Componentes.Etiqueta lbValor;
    private Vista.Estilos.Componentes.Etiqueta lbVendedor;
    private Vista.Estilos.Componentes.PanelTarjeta pnlAbonos;
    private Vista.Estilos.Componentes.PanelTarjeta pnlDatos;
    private javax.swing.JPanel pnlFormulario;
    private javax.swing.JPanel pnlFormulario1;
    private javax.swing.JPanel pnlInvisible;
    private Vista.Estilos.Componentes.PanelTarjeta pnlResumenCredito;
    private Vista.Estilos.Componentes.PanelTarjeta pnlSaldo;
    private javax.swing.JRadioButton rdAbonoFactura;
    private javax.swing.JRadioButton rdAbonoGeneral;
    private javax.swing.JScrollPane scrFormulario;
    private Vista.Estilos.Componentes.TablaEstilo tblCartera;
    private Vista.Estilos.Componentes.TablaEstilo tblCuotas;
    private Vista.Estilos.Componentes.TablaEstilo tblRegistros;
    private Vista.Estilos.Componentes.CampoTexto txtAbonado;
    private Vista.Estilos.Componentes.CampoTexto txtAbonar;
    private Vista.Estilos.Componentes.CampoTexto txtBodega;
    private Vista.Estilos.Componentes.CampoTexto txtCelular;
    private Vista.Estilos.Componentes.CampoTexto txtCheque;
    private Vista.Estilos.Componentes.CampoTexto txtComprobante;
    private Vista.Estilos.Componentes.CampoTexto txtConseManual;
    private Vista.Estilos.Componentes.CampoTexto txtConsecutivo;
    private Vista.Estilos.Componentes.CampoTexto txtContrato;
    private Vista.Estilos.Componentes.CampoTexto txtCreditoCheque;
    private Vista.Estilos.Componentes.CampoTexto txtCreditoEfectivo;
    private Vista.Estilos.Componentes.CampoTexto txtCreditoNC;
    private Vista.Estilos.Componentes.CampoTexto txtCreditoTarjeta;
    private Vista.Estilos.Componentes.CampoTexto txtCreditoTransferencia;
    private Vista.Estilos.Componentes.Etiqueta lbCreditoTransferencia;
    private Vista.Estilos.Componentes.CampoTexto txtCuotas;
    private Vista.Estilos.Componentes.CampoTexto txtCuotas1;
    private Vista.Estilos.Componentes.CampoTexto txtDescuentos;
    private Vista.Estilos.Componentes.CampoTexto txtDireccion;
    private Vista.Estilos.Componentes.CampoTexto txtDocumentoFiltro;
    private Vista.Estilos.Componentes.CampoTexto txtEfectivo;
    private Vista.Estilos.Componentes.CampoTexto txtFactura;
    private Vista.Estilos.Componentes.CampoTexto txtFechaDesenvolso;
    private Vista.Estilos.Componentes.CampoTexto txtFuente;
    private Vista.Estilos.Componentes.CampoTexto txtIca;
    private Vista.Estilos.Componentes.CampoTexto txtInteres;
    private Vista.Estilos.Componentes.CampoTexto txtIva;
    private Vista.Estilos.Componentes.CampoTexto txtMes;
    private Vista.Estilos.Componentes.CampoTexto txtNC;
    private Vista.Estilos.Componentes.CampoTexto txtNit;
    private Vista.Estilos.Componentes.Etiqueta txtNoAbono;
    private Vista.Estilos.Componentes.CampoTexto txtNombre;
    private Vista.Estilos.Componentes.CampoTexto txtNombre1;
    private Vista.Estilos.Componentes.CampoTexto txtNombreFiltro;
    private Vista.Estilos.Componentes.CampoTexto txtNumeroDocumento;
    private Vista.Estilos.Componentes.CampoTexto txtOtro;
    private Vista.Estilos.Componentes.CampoTexto txtPendiente;
    private Vista.Estilos.Componentes.CampoTexto txtPlaca;
    private Vista.Estilos.Componentes.CampoTexto txtSaldo;
    private Vista.Estilos.Componentes.CampoTexto txtSaldoCuentas;
    private Vista.Estilos.Componentes.CampoTexto txtSaldoTotal;
    private Vista.Estilos.Componentes.CampoTexto txtTargeta;
    private Vista.Estilos.Componentes.CampoTexto txtTransferencia;
    private Vista.Estilos.Componentes.Etiqueta lbTransferencia;
    private Vista.Estilos.Componentes.CampoTexto txtTelefono;
    private Vista.Estilos.Componentes.CampoTexto txtTipo;
    private Vista.Estilos.Componentes.CampoTexto txtTotalAbonos;
    private Vista.Estilos.Componentes.CampoTexto txtTotalIntereses;
    private Vista.Estilos.Componentes.Etiqueta txtTotalizado;
    private Vista.Estilos.Componentes.CampoTexto txtValor;
    private Vista.Estilos.Componentes.CampoTexto txtValorAprovado;
    private Vista.Estilos.Componentes.CampoTexto txtVendedor;
    private Vista.Estilos.Componentes.CampoTexto txtVendedorFiltro;
    // End of variables declaration//GEN-END:variables
}
