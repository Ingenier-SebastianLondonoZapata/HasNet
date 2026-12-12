package Procesos.Cartera.Servicio;

import Dao.Ventas.DaoPlanSepare;
import clases.Cartera.ndCxc;
import clases.Instancias;
import clases.big;
import clases.credito.ndCuota;
import java.math.BigDecimal;

public class ServicioAnulacionCartera {

    private final Instancias instancias;

    public ServicioAnulacionCartera(Instancias instancias) {
        this.instancias = instancias;
    }

    public String validarAnulacionAbono(String abono) {
        DaoPlanSepare daoPlanSepare = new DaoPlanSepare();
        for (Object[] facturaAbono : instancias.getSql().getFacturasAbonos(abono)) {
            if (daoPlanSepare.estaFacturado(facturaAbono[0].toString())) {
                return "No se puede anular el abono porque el plan separe " + facturaAbono[0] + " ya está facturado";
            }
        }
        return null;
    }

    public String anularAbono(String abono) {
        if (!instancias.getSql().anularAbono(abono)) {
            return "Hubo un problema al anular el ingreso";
        }

        if (!instancias.getSql().modificarRegistroCxcAbono(abono, "ANULADA")) {
            return "Hubo un problema al anular la Cxc";
        }

        for (Object[] facturaAbono : instancias.getSql().getFacturasAbonos(abono)) {
            String factura = facturaAbono[0].toString();
            if (instancias.getSql().estadoCxcPro(factura).equalsIgnoreCase("CANCELADA")) {
                if (!instancias.getSql().modificarEstadoCxcFactura(factura, "PEND")) {
                    return "Error al cambiar el estado: " + factura;
                }
                if (!instancias.getSql().modificarEstadoCxcFacturaCanceladas(factura, "")) {
                    return "Error al cambiar el estado del abono";
                }
            }
        }

        ndCxc nodoCxc = instancias.getSql().getDatosCxcRecibo(abono);
        BigDecimal totalAbono = big.getBigDecimal(nodoCxc.getValor());
        for (Object[] dato : instancias.getSql().getAbonosCxcCuotas(abono)) {
            ndCuota cuota = instancias.getSql().getDatosCuota(dato[0].toString());
            totalAbono = totalAbono.subtract(big.getBigDecimal(cuota.getTotalAbono()));
            if (totalAbono.compareTo(BigDecimal.ZERO) > 0) {
                cuota.setTotalAbono("0");
            } else {
                cuota.setTotalAbono(totalAbono.negate().toString());
            }
            if (!instancias.getSql().modificarCuota(cuota)) {
                return "Se anuló el abono pero hubo un error al cambiar el estado de la cuota";
            }
        }
        return null;
    }

    public String obtenerEgresoPago(String pago) {
        try {
            String egreso = instancias.getSql().getIdEgreso("Where ingresoAsociado ='" + pago.replace("'", "''") + "' ");
            return egreso == null ? "" : egreso.trim();
        } catch (Exception e) {
            return "";
        }
    }

    public String anularPago(String pago, String egreso) {
        String recibo = pago.replace("'", "''");
        instancias.getSql().anularDocumento(recibo, "bdIngreso");

        String idCuenta = instancias.getSql().getIdCxp("Where recibo ='" + recibo + "' ");
        String estadoCuenta = instancias.getSql().getEstadoPago("Where ingreso = '" + idCuenta + "' and tipo <> 'PAGO' ");
        if (!"PEND".equals(estadoCuenta)) {
            instancias.getSql().modificarRegistroCxp(" where ingreso = '" + idCuenta + "' and tipo <> 'PAGO' ");
        }
        instancias.getSql().modificarRegistroCxp1(recibo, "ANULADO");

        if (!egreso.isEmpty() && !instancias.getSql().anularDocumento(egreso, "bdEgreso")) {
            return "Hubo un problema al anular el egreso";
        }
        return null;
    }
}
