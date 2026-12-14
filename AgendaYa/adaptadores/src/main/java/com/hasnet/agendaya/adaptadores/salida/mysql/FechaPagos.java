package com.hasnet.agendaya.adaptadores.salida.mysql;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;

final class FechaPagos {

    private static final DateTimeFormatter FORMATO = DateTimeFormatter.ofPattern("d/M/uuuu")
            .withResolverStyle(ResolverStyle.STRICT);

    private FechaPagos() {
    }

    static LocalDate leer(String texto) {
        if (texto == null || texto.isBlank()) {
            throw new IllegalStateException("La fecha límite de pago está vacía");
        }
        try {
            return LocalDate.parse(texto.trim(), FORMATO);
        } catch (DateTimeParseException e) {
            throw new IllegalStateException("La fecha límite de pago no tiene el formato dd/MM/yyyy: " + texto, e);
        }
    }
}
