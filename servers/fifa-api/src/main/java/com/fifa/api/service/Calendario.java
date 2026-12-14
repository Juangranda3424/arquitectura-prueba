package com.fifa.api.service;

import jakarta.enterprise.context.ApplicationScoped;
import java.time.LocalDate;
import java.time.LocalDateTime;

/** Dates used by the business rules. */
@ApplicationScoped
public class Calendario {

    static final int MINUTOS_RESERVA = 10;

    /** Start of "today". APP_REFERENCE_DATE replaces the real date so that past matches can be demonstrated. */
    public LocalDateTime hoy() {
        String referencia = System.getenv("APP_REFERENCE_DATE");
        return (referencia == null || referencia.isBlank() ? LocalDate.now() : LocalDate.parse(referencia)).atStartOfDay();
    }

    public LocalDateTime ahora() {
        return LocalDateTime.now();
    }

    /** Reservations made before this moment have expired. */
    public LocalDateTime limiteReserva() {
        return ahora().minusMinutes(MINUTOS_RESERVA);
    }
}
