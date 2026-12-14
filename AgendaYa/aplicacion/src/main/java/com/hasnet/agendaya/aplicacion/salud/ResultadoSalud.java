package com.hasnet.agendaya.aplicacion.salud;

import java.time.Instant;

public record ResultadoSalud(boolean baseDatosDisponible, Instant fecha) {

    public boolean disponible() {
        return baseDatosDisponible;
    }
}
