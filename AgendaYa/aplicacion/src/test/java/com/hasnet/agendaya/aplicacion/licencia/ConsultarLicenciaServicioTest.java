package com.hasnet.agendaya.aplicacion.licencia;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.hasnet.agendaya.dominio.licencia.EstadoLicencia;
import com.hasnet.agendaya.dominio.licencia.Licencia;
import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class ConsultarLicenciaServicioTest {

    private static final ZoneId BOGOTA = ZoneId.of("America/Bogota");
    private static final Clock RELOJ = Clock.fixed(
            LocalDate.of(2026, 12, 25).atStartOfDay(BOGOTA).toInstant(), BOGOTA);

    @Test
    void calculaElEstadoConLaFechaDelReloj() {
        Licencia licencia = new Licencia("7", "Barbería", LocalDate.of(2026, 12, 20), 5, 3, false, true);
        ConsultarLicenciaServicio servicio = new ConsultarLicenciaServicio(id -> Optional.of(licencia), RELOJ);

        ResultadoLicencia resultado = servicio.consultar("7");

        assertEquals(EstadoLicencia.BLOQUEADA, resultado.estado());
        assertFalse(resultado.permiteOperar());
        assertEquals(-5, resultado.diasParaVencer());
    }

    @Test
    void fallaSiNoHayRegistroDePago() {
        ConsultarLicenciaServicio servicio = new ConsultarLicenciaServicio(id -> Optional.empty(), RELOJ);

        assertThrows(LicenciaNoEncontrada.class, () -> servicio.consultar("99"));
    }
}
