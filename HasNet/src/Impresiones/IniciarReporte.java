package Impresiones;

import Controlador.BarraProceso.controladorBarraProceso;
import Controlador.BarraProceso.jcThread;
import Utilidades.BaseDatos.MySql_connection;
import clases.Instancias;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;
import net.sf.jasperreports.engine.JRDataSource;
import net.sf.jasperreports.engine.JREmptyDataSource;
import net.sf.jasperreports.engine.JRException;
import net.sf.jasperreports.engine.JRParameter;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperPrintManager;
import net.sf.jasperreports.engine.JasperReport;
import net.sf.jasperreports.view.JasperViewer;

public class IniciarReporte extends controladorBarraProceso {

    private final JasperReport reporte;
    private final Map parametros;
    private final boolean imprimir;
    private final boolean conBd;
    private final MySql_connection conexion;
    private final Instancias instancias;
    private final JRDataSource datos;
    private jcThread barra;

    public void setBarra(jcThread barra) {
        this.barra = barra;
    }

    public IniciarReporte(Map parametros, JasperReport reporte, boolean imprimir, boolean conBd, Instancias instancias) {
        this(parametros, reporte, imprimir, conBd, instancias, null);
    }

    public IniciarReporte(Map parametros, JasperReport reporte, boolean imprimir, JRDataSource datos, Instancias instancias) {
        this(parametros, reporte, imprimir, false, instancias, datos);
    }

    private IniciarReporte(Map parametros, JasperReport reporte, boolean imprimir, boolean conBd, Instancias instancias, JRDataSource datos) {
        this.parametros = parametros;
        this.reporte = reporte;
        this.imprimir = imprimir;
        this.conBd = conBd;
        this.conexion = instancias.getSql().getMysql();
        this.instancias = instancias;
        this.datos = datos;
    }

    @Override
    public void run() {
        try {
            boolean excel = !imprimir && instancias.getRutaAguardar() != null;
            if (excel) {
                parametros.put(JRParameter.IS_IGNORE_PAGINATION, Boolean.TRUE);
            }
            JasperPrint reporteGenerado = conBd
                    ? JasperFillManager.fillReport(reporte, parametros, conexion.getConnection())
                    : JasperFillManager.fillReport(reporte, parametros, datos != null ? datos : new JREmptyDataSource());

            if (imprimir) {
                JasperPrintManager.printReport(reporteGenerado, false);
            } else if (excel) {
                exportarExcel(reporteGenerado);
            } else {
                JasperViewer.viewReport(reporteGenerado, false);
            }

            barra.detener(true);
            instancias.setProgres(null);

        } catch (JRException ex) {
            Logger.getLogger(IniciarReporte.class.getName()).log(Level.SEVERE, null, ex);
        }
    }

    private void exportarExcel(JasperPrint jasperPrint) throws JRException {
        try (OutputStream outputfile = new FileOutputStream(new File(instancias.getRutaAguardar()))) {
            ExportadorExcel.exportar(jasperPrint, outputfile);
        } catch (IOException ex) {
            Logger.getLogger(IniciarReporte.class.getName()).log(Level.SEVERE, null, ex);
        } finally {
            instancias.setRutaAguardar(null);
        }
    }
}
