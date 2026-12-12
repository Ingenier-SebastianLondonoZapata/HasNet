package Procesos.Tesoreria.Servicio;

import Procesos.Compras.Servicio.ServicioAnulacionCompras;
import clases.Instancias;

public class ServicioAnulacionEgresos {

    private final Instancias instancias;

    public ServicioAnulacionEgresos(Instancias instancias) {
        this.instancias = instancias;
    }

    public boolean estaAnulado(String egreso) {
        return instancias.getSql().getDocumentoAnulado("bdEgreso", "Where egreso = '" + egreso.replace("'", "''") + "' ");
    }

    public String obtenerPagoAsociado(String egreso) {
        String pago = instancias.getSql().getIngresoAsociado(egreso.replace("'", "''"));
        return pago == null ? "" : pago.trim();
    }

    public boolean anular(String egreso) {
        String pago = obtenerPagoAsociado(egreso);

        if (pago.contains("PAGO")) {
            String idCuenta = instancias.getSql().getIdCxp("Where recibo ='" + pago.replace("'", "''") + "' ");
            String estadoCuenta = instancias.getSql().getEstadoPago("Where ingreso = '" + idCuenta + "' and tipo <> 'PAGO' ");

            if (!"PEND".equals(estadoCuenta)) {
                instancias.getSql().modificarRegistroCxp(" where ingreso = '" + idCuenta + "' and tipo <> 'PAGO' ");
            }

            instancias.getSql().modificarRegistroCxp1(pago, "ANULADO");
        } else if (!pago.isEmpty()) {
            new ServicioAnulacionCompras(instancias).anularCompra(pago);
        }

        return instancias.getSql().anularEgreso(egreso.replace("'", "''"));
    }
}
