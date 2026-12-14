package com.hasnet.agendaya.aplicacion.salud;

import com.hasnet.agendaya.aplicacion.salud.puertos.entrada.ConsultarSalud;
import com.hasnet.agendaya.aplicacion.salud.puertos.salida.EstadoBaseDatos;
import java.time.Clock;
import java.util.Objects;

public class ConsultarSaludServicio implements ConsultarSalud {

    private final EstadoBaseDatos baseDatos;
    private final Clock reloj;

    public ConsultarSaludServicio(EstadoBaseDatos baseDatos, Clock reloj) {
        this.baseDatos = Objects.requireNonNull(baseDatos);
        this.reloj = Objects.requireNonNull(reloj);
    }

    @Override
    public ResultadoSalud consultar() {
        return new ResultadoSalud(baseDatos.disponible(), reloj.instant());
    }
}
