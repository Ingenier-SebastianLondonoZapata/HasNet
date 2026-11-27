package Procesos.Compras.Servicio;

import Controlador.Alertas.ControladorAlertas;
import Dao.Productos.DaoProducto;
import Enums.TipoDocumento;
import Modelo.Inventario.DetalleProducto;
import Modelo.Inventario.MovimientoInventario;
import Modelo.Productos.ModeloProducto;
import Procesos.Inventario.Dao.DaoDetalleProducto;
import Procesos.Inventario.Dao.DaoPonderado;
import Procesos.Inventario.Servicio.ServicioInventario;
import Utilidades.Contactos.Bodegas;
import Utilidades.Utilidades;
import clases.Instancias;
import clases.big;
import clases.productos.ndIngreso;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

public class ServicioAnulacionCompras {

    private static final String TABLA_INGRESO = "bdIngreso";

    private final Instancias instancias;
    private final DaoProducto daoProducto = new DaoProducto();
    private final DaoPonderado daoPonderado = new DaoPonderado();

    public ServicioAnulacionCompras(Instancias instancias) {
        this.instancias = instancias;
    }

    public boolean estaAnulado(String consecutivo) {
        return instancias.getSql().getDocumentoAnulado(TABLA_INGRESO, "Where id='" + consecutivo + "' ");
    }

    public boolean anularCompra(String consecutivo) {
        if (instancias.getSql().getRegistrosPagos(consecutivo).length > 0) {
            ControladorAlertas.alertFail("Tiene abonos, no se puede anular");
            return false;
        }

        instancias.getSql().eliminarPonderadoIngreso(" bdPonderado ", consecutivo);

        Object[][] productos = instancias.getSql().getProductosCompra(consecutivo);
        for (Object[] producto : productos) {
            String idPonderado;
            try {
                idPonderado = daoPonderado.obtenerIdUltimoRegistroPonderado(producto[0].toString());
            } catch (SQLException ex) {
                System.out.println("Hubo un error al obtener el id del ultimo registro ponderado" + ex);
                return false;
            }

            if (idPonderado != null && !idPonderado.isEmpty()) {
                Object[] ponderados = instancias.getSql().getUltimoPonderado1(idPonderado);
                String ingreso = ponderados[9] != null ? ponderados[9].toString() : "";
                instancias.getSql().modificarPonderado(ponderados[8].toString(), producto[0].toString(),
                        big.getBigDecimal(ponderados[1].toString()), String.valueOf(ponderados[2]), ponderados[3].toString(),
                        big.getBigDecimal(ponderados[4]), String.valueOf(ponderados[5]), instancias.getUsuario(),
                        big.getBigDecimal(ponderados[7]), ingreso);
            }
        }

        devolverCantidadesDocumento(consecutivo, TipoDocumento.ANULAR_COMPRA);

        String egreso = "";
        try {
            egreso = instancias.getSql().idEgresoIngresoAsociado(consecutivo);
        } catch (Exception e) {
        }

        if (!egreso.isEmpty()) {
            boolean egresoAnulado = instancias.getSql().getDocumentoAnulado("bdEgreso", "Where id='" + egreso + "' ");
            if (egresoAnulado) {
                ControladorAlertas.alert("Este egreso ya se encuentra anulado");
                return false;
            }

            if (!instancias.getSql().anularDocumento(egreso, "bdEgreso")) {
                ControladorAlertas.alertFail("Hubo un problema al anular el egreso");
                return false;
            }
        }

        if (!instancias.getSql().anularDocumento(consecutivo, TABLA_INGRESO)) {
            ControladorAlertas.alertFail("Hubo un problema al anular la compra");
            return false;
        }

        try {
            new DaoDetalleProducto().anularDetallesDisponibles(consecutivo);
        } catch (SQLException ex) {
            Logger.getLogger(ServicioAnulacionCompras.class.getName()).log(Level.SEVERE, null, ex);
            ControladorAlertas.alertFail("La compra se anuló, pero no se pudo anular su inventario detallado");
            return false;
        }

        if (!instancias.getSql().modificarRegistroCxp(consecutivo, "ANULADA")) {
            ControladorAlertas.alertFail("Hubo un problema al anular la Cxp");
            return false;
        }

        ControladorAlertas.alertSuccess(egreso.isEmpty() ? "Compra anulada con éxito" : "Compra y egreso anulados con éxito");
        return true;
    }

    public boolean anularOrdenCompra(String consecutivo) {
        ndIngreso nodo = instancias.getSql().getDatosIngreso(consecutivo);
        if ("REALIZADO".equals(nodo.getEstado())) {
            ControladorAlertas.alert("La orden de compra ya fue procesada");
            return false;
        }

        if (!instancias.getSql().anularDocumento(consecutivo, TABLA_INGRESO)) {
            ControladorAlertas.alertFail("Hubo un problema al anular la orden de compra");
            return false;
        }

        devolverCantidadesDocumento(consecutivo, TipoDocumento.ANULAR_ORDEN_COMPRA);
        try {
            new DaoDetalleProducto().anularDetallesEnTransito(consecutivo);
        } catch (SQLException ex) {
            Logger.getLogger(ServicioAnulacionCompras.class.getName()).log(Level.SEVERE, null, ex);
        }
        ControladorAlertas.alertSuccess("Orden de compra anulada con éxito");
        return true;
    }

    public void devolverCantidadesDocumento(String idDocumento, TipoDocumento tipoAnulacion) {
        String idBodega = Bodegas.predeterminada();
        Object[][] productos = instancias.getSql().getProductosCargarCompra(idDocumento);
        List<MovimientoInventario> productosARevertir = new ArrayList<>();
        for (Object[] reg : productos) {
            ModeloProducto prodRevertir = daoProducto.obtenerDatosProducto(reg[0].toString(), idBodega);
            BigDecimal cantRevertir = Utilidades.convertirBigDecimal(reg[1].toString());
            productosARevertir.add(new MovimientoInventario(prodRevertir, cantRevertir, BigDecimal.ZERO, ""));
        }

        ServicioInventario servicioRevertir = new ServicioInventario(
                productosARevertir, new ArrayList<DetalleProducto>(), tipoAnulacion,
                idDocumento, idBodega, instancias.getUsuario(), null);
        try {
            servicioRevertir.procesarMovimiento();
        } catch (SQLException ex) {
            Logger.getLogger(ServicioAnulacionCompras.class.getName()).log(Level.SEVERE, null, ex);
        }
    }
}
