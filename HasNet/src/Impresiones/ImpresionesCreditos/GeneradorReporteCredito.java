package Impresiones.ImpresionesCreditos;

import Impresiones.GeneradorReporteBase;
import clases.Instancias;
import java.util.HashMap;
import java.util.Map;

public class GeneradorReporteCredito extends GeneradorReporteBase {

    public GeneradorReporteCredito(Instancias instancias) {
        super(instancias);
    }

    public void verCredito(String contrato, boolean cartaCompleta) {
        String nombreReporte = cartaCompleta ? "credito" : "creditoMediaCarta";

        Map<String, Object> parametros = new HashMap<>();
        parametros.put("id", contrato);
        parametros.put("info", instancias.getInformacionEmpresa());
        parametros.put("urlImagen", logo());
        parametros.put("informacionLegalHasNet", instancias.getReporte().getInformacionLegalHasNet());
        ejecutar(nombreReporte, parametros);
    }
}
