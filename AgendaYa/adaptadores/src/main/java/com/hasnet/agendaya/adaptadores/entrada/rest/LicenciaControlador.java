package com.hasnet.agendaya.adaptadores.entrada.rest;

import com.hasnet.agendaya.aplicacion.licencia.ResultadoLicencia;
import com.hasnet.agendaya.aplicacion.licencia.puertos.entrada.ConsultarLicencia;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class LicenciaControlador {

    private final ConsultarLicencia consultarLicencia;

    public LicenciaControlador(ConsultarLicencia consultarLicencia) {
        this.consultarLicencia = consultarLicencia;
    }

    @GetMapping("/api/interno/licencias/{idCliente}")
    public ResultadoLicencia consultar(@PathVariable String idCliente) {
        return consultarLicencia.consultar(idCliente);
    }
}
