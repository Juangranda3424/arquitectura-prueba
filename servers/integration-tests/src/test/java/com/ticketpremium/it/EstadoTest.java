package com.ticketpremium.it;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class EstadoTest {

    @Test
    void cadaSistemaRespondeConSuPropiaBase() {
        assertEquals("fifa-api", Api.FIFA.get("/estado").objeto().getString("sistema"));
        assertEquals("banco-api", Api.BANCO.get("/estado").objeto().getString("sistema"));
        assertEquals("ticketpremium-api", Api.TICKET.get("/estado").objeto().getString("sistema"));
    }
}
