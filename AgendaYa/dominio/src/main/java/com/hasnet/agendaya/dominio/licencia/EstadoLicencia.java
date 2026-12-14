package com.hasnet.agendaya.dominio.licencia;

public enum EstadoLicencia {
    ACTIVA(true),
    POR_VENCER(true),
    EN_GABELA(true),
    BLOQUEADA(false);

    private final boolean permiteOperar;

    EstadoLicencia(boolean permiteOperar) {
        this.permiteOperar = permiteOperar;
    }

    public boolean permiteOperar() {
        return permiteOperar;
    }
}
