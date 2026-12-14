package com.hasnet.agendaya.dominio.licencia;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import org.junit.jupiter.api.Test;

class LicenciaTest {

    private static final LocalDate LIMITE = LocalDate.of(2026, 12, 20);

    private final Licencia licencia = new Licencia("1", "Empresa", LIMITE, 5, 3, true, false);

    @Test
    void activaCuandoFaltanMasDiasQueLaAlerta() {
        assertEquals(EstadoLicencia.ACTIVA, licencia.evaluar(LIMITE.minusDays(6)));
    }

    @Test
    void porVencerDentroDeLosDiasDeAlerta() {
        assertEquals(EstadoLicencia.POR_VENCER, licencia.evaluar(LIMITE.minusDays(5)));
        assertEquals(EstadoLicencia.POR_VENCER, licencia.evaluar(LIMITE));
    }

    @Test
    void enGabelaHastaElUltimoDiaDeGabela() {
        assertEquals(EstadoLicencia.EN_GABELA, licencia.evaluar(LIMITE.plusDays(1)));
        assertEquals(EstadoLicencia.EN_GABELA, licencia.evaluar(LIMITE.plusDays(3)));
        assertTrue(licencia.evaluar(LIMITE.plusDays(3)).permiteOperar());
    }

    @Test
    void bloqueadaAlSuperarLaGabela() {
        EstadoLicencia estado = licencia.evaluar(LIMITE.plusDays(4));
        assertEquals(EstadoLicencia.BLOQUEADA, estado);
        assertFalse(estado.permiteOperar());
        assertEquals(LIMITE.plusDays(4), licencia.fechaBloqueo());
    }
}
