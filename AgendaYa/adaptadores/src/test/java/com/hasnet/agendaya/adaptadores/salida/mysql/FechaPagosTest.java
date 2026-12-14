package com.hasnet.agendaya.adaptadores.salida.mysql;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalDate;
import org.junit.jupiter.api.Test;

class FechaPagosTest {

    @Test
    void leeElFormatoDeBdPagos() {
        assertEquals(LocalDate.of(2026, 12, 5), FechaPagos.leer("05/12/2026"));
        assertEquals(LocalDate.of(2026, 1, 5), FechaPagos.leer("5/1/2026"));
    }

    @Test
    void rechazaFechasInvalidas() {
        assertThrows(IllegalStateException.class, () -> FechaPagos.leer("31/02/2026"));
        assertThrows(IllegalStateException.class, () -> FechaPagos.leer("2026-12-05"));
        assertThrows(IllegalStateException.class, () -> FechaPagos.leer(" "));
    }
}
