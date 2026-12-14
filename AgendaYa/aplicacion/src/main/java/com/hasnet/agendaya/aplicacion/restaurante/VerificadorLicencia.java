package com.hasnet.agendaya.aplicacion.restaurante;

import com.hasnet.agendaya.aplicacion.comun.AccesoDenegado;
import com.hasnet.agendaya.aplicacion.licencia.LicenciaNoEncontrada;
import com.hasnet.agendaya.aplicacion.licencia.ResultadoLicencia;
import com.hasnet.agendaya.aplicacion.licencia.puertos.entrada.ConsultarLicencia;
import java.util.Objects;

public class VerificadorLicencia {

    private final ConsultarLicencia consultarLicencia;

    public VerificadorLicencia(ConsultarLicencia consultarLicencia) {
        this.consultarLicencia = Objects.requireNonNull(consultarLicencia);
    }

    public void exigirRestaurante(String idCliente) {
        ResultadoLicencia licencia;
        try {
            licencia = consultarLicencia.consultar(idCliente);
        } catch (LicenciaNoEncontrada e) {
            throw new AccesoDenegado("La empresa no tiene una licencia registrada");
        }
        if (!licencia.permiteOperar()) {
            throw new AccesoDenegado("La licencia de la empresa está bloqueada por falta de pago");
        }
        if (!licencia.moduloRestaurante()) {
            throw new AccesoDenegado("La empresa no tiene activo el módulo de restaurante");
        }
    }
}
