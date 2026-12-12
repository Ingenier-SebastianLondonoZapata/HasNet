package Impresiones.ImpresionesAbonos;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class DatosCredito {

    private String dirigidoA = "";
    private String cliente = "";
    private String tipoIdentificacion = "";
    private String documento = "";
    private String telefono = "";
    private String celular = "";
    private String direccion = "";
    private String contrato = "";
    private String vendedor = "";
    private String fechaPrimerPago = "";
    private String valorFinanciado = "";
    private String interes = "";
    private String totalCuotas = "";
    private String cuotasPagadas = "";
    private BigDecimal totalCredito = BigDecimal.ZERO;
    private BigDecimal totalAbonado = BigDecimal.ZERO;
    private BigDecimal totalMora = BigDecimal.ZERO;
    private BigDecimal saldo = BigDecimal.ZERO;
    private final List<Map<String, ?>> cuotas = new ArrayList<>();
    private final List<Map<String, ?>> cuotasPendientes = new ArrayList<>();

    public void agregarCuota(String cuota, String fechaPago, BigDecimal valorCuota, String fechaAbono,
            BigDecimal abonado, BigDecimal mora, BigDecimal pendiente, String estado) {
        Map<String, Object> fila = new HashMap<>();
        fila.put("cuota", cuota);
        fila.put("fechaPago", fechaPago);
        fila.put("valorCuota", valorCuota);
        fila.put("fechaAbono", fechaAbono);
        fila.put("abonado", abonado);
        fila.put("mora", mora);
        fila.put("pendiente", pendiente);
        fila.put("estado", estado);
        cuotas.add(fila);
        totalCredito = totalCredito.add(valorCuota);
        totalAbonado = totalAbonado.add(abonado);
        totalMora = totalMora.add(mora);
        if (pendiente.signum() > 0) {
            saldo = saldo.add(pendiente);
            cuotasPendientes.add(fila);
        }
    }

    public List<Map<String, ?>> getCuotas() {
        return cuotas;
    }

    public List<Map<String, ?>> getCuotasPendientes() {
        return cuotasPendientes;
    }

    public BigDecimal getTotalCredito() {
        return totalCredito;
    }

    public BigDecimal getTotalAbonado() {
        return totalAbonado;
    }

    public BigDecimal getTotalMora() {
        return totalMora;
    }

    public BigDecimal getSaldo() {
        return saldo;
    }

    public String getDirigidoA() {
        return dirigidoA;
    }

    public void setDirigidoA(String dirigidoA) {
        this.dirigidoA = texto(dirigidoA);
    }

    public String getCliente() {
        return cliente;
    }

    public void setCliente(String cliente) {
        this.cliente = texto(cliente);
    }

    public String getTipoIdentificacion() {
        return tipoIdentificacion;
    }

    public void setTipoIdentificacion(String tipoIdentificacion) {
        this.tipoIdentificacion = texto(tipoIdentificacion);
    }

    public String getDocumento() {
        return documento;
    }

    public void setDocumento(String documento) {
        this.documento = texto(documento);
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = texto(telefono);
    }

    public String getCelular() {
        return celular;
    }

    public void setCelular(String celular) {
        this.celular = texto(celular);
    }

    public String getDireccion() {
        return direccion;
    }

    public void setDireccion(String direccion) {
        this.direccion = texto(direccion);
    }

    public String getContrato() {
        return contrato;
    }

    public void setContrato(String contrato) {
        this.contrato = texto(contrato);
    }

    public String getVendedor() {
        return vendedor;
    }

    public void setVendedor(String vendedor) {
        this.vendedor = texto(vendedor);
    }

    public String getFechaPrimerPago() {
        return fechaPrimerPago;
    }

    public void setFechaPrimerPago(String fechaPrimerPago) {
        this.fechaPrimerPago = texto(fechaPrimerPago);
    }

    public String getValorFinanciado() {
        return valorFinanciado;
    }

    public void setValorFinanciado(String valorFinanciado) {
        this.valorFinanciado = texto(valorFinanciado);
    }

    public String getInteres() {
        return interes;
    }

    public void setInteres(String interes) {
        this.interes = texto(interes);
    }

    public String getTotalCuotas() {
        return totalCuotas;
    }

    public void setTotalCuotas(String totalCuotas) {
        this.totalCuotas = texto(totalCuotas);
    }

    public String getCuotasPagadas() {
        return cuotasPagadas;
    }

    public void setCuotasPagadas(String cuotasPagadas) {
        this.cuotasPagadas = texto(cuotasPagadas);
    }

    private static String texto(String valor) {
        return valor == null ? "" : valor.trim();
    }
}
