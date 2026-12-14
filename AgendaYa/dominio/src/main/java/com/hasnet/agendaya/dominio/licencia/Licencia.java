package com.hasnet.agendaya.dominio.licencia;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Objects;

public record Licencia(
        String idCliente,
        String nombreEmpresa,
        LocalDate fechaLimite,
        int diasAlerta,
        int diasGabela,
        boolean moduloRestaurante,
        boolean moduloAgenda) {

    public Licencia {
        Objects.requireNonNull(idCliente, "idCliente");
        Objects.requireNonNull(fechaLimite, "fechaLimite");
        if (diasAlerta < 0 || diasGabela < 0) {
            throw new IllegalArgumentException("Los días de alerta y de gabela no pueden ser negativos");
        }
    }

    public long diasParaVencer(LocalDate hoy) {
        return ChronoUnit.DAYS.between(hoy, fechaLimite);
    }

    public EstadoLicencia evaluar(LocalDate hoy) {
        long dias = diasParaVencer(hoy);
        if (dias < 0) {
            return -dias > diasGabela ? EstadoLicencia.BLOQUEADA : EstadoLicencia.EN_GABELA;
        }
        return dias <= diasAlerta ? EstadoLicencia.POR_VENCER : EstadoLicencia.ACTIVA;
    }

    public LocalDate fechaBloqueo() {
        return fechaLimite.plusDays(diasGabela + 1L);
    }
}
