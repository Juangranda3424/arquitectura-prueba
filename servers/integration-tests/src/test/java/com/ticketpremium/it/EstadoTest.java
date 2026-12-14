package com.ticketpremium.it;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class EstadoTest {

    @Test
    void cadaSistemaRespondeConSuPropiaBase() {
        assertEquals("fifa-api", Api.FIFA.get("/estado").objeto().getString("sistema"));
        assertEquals("banco-api", Api.BANCO.get("/estado").objeto().getString("sistema"));
        assertEquals("ticketpremium-api", Api.TICKET.get("/estado").objeto().getString("sistema"));
    }

    @Test
    void losErroresDeLosDatosLleganComoJson() {
        var registro = Api.TICKET.post("/auth/registro", "{\"cedula\":\"1\"}");
        assertEquals(400, registro.status());
        assertEquals("DATOS_INVALIDOS", registro.codigo());
        assertTrue(registro.texto().contains("cedula: debe tener 10 dígitos"), registro.texto());
        assertEquals("DATOS_INVALIDOS", Api.FIFA.post("/reservas", "{\"asientos\":[]}").codigo());
        assertEquals("DATOS_INVALIDOS", Api.BANCO.post("/creditos", "{}").codigo());
        assertEquals("JSON_INVALIDO", Api.FIFA.post("/reservas", "{mal").codigo());
        assertEquals("HTTP_404", Api.TICKET.get("/no-existe").codigo());
    }
}
