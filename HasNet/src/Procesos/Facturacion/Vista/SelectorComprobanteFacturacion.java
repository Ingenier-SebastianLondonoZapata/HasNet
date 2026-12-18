package Procesos.Facturacion.Vista;

import Procesos.Facturacion.Servicio.ServicioFacturacionDocumentos;

import Modelo.Maestra.ModeloResolucion;
import java.awt.Component;
import java.awt.Frame;
import java.awt.Window;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

public class SelectorComprobanteFacturacion {

    public static final class Seleccion {

        private final int indiceComprobante;
        private final String vendedor;
        private final boolean unificar;

        private Seleccion(int indiceComprobante, String vendedor, boolean unificar) {
            this.indiceComprobante = indiceComprobante;
            this.vendedor = vendedor == null ? "" : vendedor;
            this.unificar = unificar;
        }

        public boolean isUnificar() {
            return unificar;
        }

        public int getIndiceComprobante() {
            return indiceComprobante;
        }

        public String getVendedor() {
            return vendedor;
        }
    }

    private SelectorComprobanteFacturacion() {
    }

    public static Seleccion solicitar(Component padre, ServicioFacturacionDocumentos servicio, List<String> nitsClientes,
            String tipoDocumento, Collection<String> vendedoresDocumentos) {
        return solicitar(padre, servicio, nitsClientes, tipoDocumento, vendedoresDocumentos, false);
    }

    public static Seleccion solicitar(Component padre, ServicioFacturacionDocumentos servicio, List<String> nitsClientes,
            String tipoDocumento, Collection<String> vendedoresDocumentos, boolean permitirUnificar) {
        List<ModeloResolucion> resoluciones = servicio.obtenerComprobantes();

        if (resoluciones.isEmpty()) {
            JOptionPane.showMessageDialog(padre,
                    "No hay comprobantes de facturación configurados.",
                    "Sin comprobantes", JOptionPane.ERROR_MESSAGE);
            return null;
        }

        Window ventana = padre != null ? SwingUtilities.getWindowAncestor(padre) : null;
        Frame frame = ventana instanceof Frame ? (Frame) ventana : null;
        VistaSeleccionComprobante dialogo = new VistaSeleccionComprobante(frame, resoluciones,
                servicio.obtenerVendedores(tipoDocumento), vendedorComun(vendedoresDocumentos), permitirUnificar);
        dialogo.setVisible(true);

        if (!dialogo.isAceptado()) {
            return null;
        }

        int indexSeleccionado = dialogo.getIndiceComprobante();
        String error = servicio.validarComprobanteParaClientes(indexSeleccionado, nitsClientes);
        if (error != null) {
            JOptionPane.showMessageDialog(padre, error, "Comprobante no permitido", JOptionPane.WARNING_MESSAGE);
            return null;
        }

        return new Seleccion(indexSeleccionado, dialogo.getVendedor(), dialogo.isUnificar());
    }

    private static String vendedorComun(Collection<String> vendedores) {
        if (vendedores == null || vendedores.isEmpty()) {
            return "";
        }
        Set<String> distintos = new LinkedHashSet<>();
        for (String vendedor : vendedores) {
            distintos.add(vendedor == null ? "" : vendedor.trim().toUpperCase());
        }
        if (distintos.size() != 1) {
            return "";
        }
        String unico = vendedores.iterator().next();
        return unico == null ? "" : unico.trim();
    }
}
