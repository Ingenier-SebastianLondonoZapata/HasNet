package com.hasnet.agendaya.adaptadores.entrada.rest;

import com.hasnet.agendaya.aplicacion.salud.ResultadoSalud;
import com.hasnet.agendaya.aplicacion.salud.puertos.entrada.ConsultarSalud;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class SaludControlador {

    private final ConsultarSalud consultarSalud;

    public SaludControlador(ConsultarSalud consultarSalud) {
        this.consultarSalud = consultarSalud;
    }

    @GetMapping("/api/salud")
    public ResponseEntity<ResultadoSalud> salud() {
        ResultadoSalud resultado = consultarSalud.consultar();
        HttpStatus estado = resultado.disponible() ? HttpStatus.OK : HttpStatus.SERVICE_UNAVAILABLE;
        return ResponseEntity.status(estado).body(resultado);
    }
}
