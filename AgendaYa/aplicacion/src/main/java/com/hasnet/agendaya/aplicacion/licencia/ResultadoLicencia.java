package com.hasnet.agendaya.aplicacion.licencia;

import com.hasnet.agendaya.dominio.licencia.EstadoLicencia;
import java.time.LocalDate;

public record ResultadoLicencia(
        String idCliente,
        String nombreEmpresa,
        EstadoLicencia estado,
        boolean permiteOperar,
        LocalDate fechaLimite,
        LocalDate fechaBloqueo,
        long diasParaVencer,
        boolean moduloRestaurante,
        boolean moduloAgenda) {
}
