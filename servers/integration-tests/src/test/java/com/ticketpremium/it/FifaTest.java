package com.ticketpremium.it;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import jakarta.json.JsonObject;
import jakarta.json.JsonValue;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import org.junit.jupiter.api.Test;

/** The stack runs with APP_REFERENCE_DATE=2026-12-26. Each test uses its own match. */
class FifaTest {

    static String reserva(String... asientos) {
        return "{\"asientos\":[" + List.of(asientos).stream().map(a -> '"' + a + '"').collect(Collectors.joining(",")) + "]}";
    }

    private static int disponibilidad(String partido, String localidad) {
        return Api.FIFA.get("/partidos/" + partido + "/localidades").lista().stream().map(JsonValue::asJsonObject)
                .filter(l -> l.getString("codigo").equals(localidad)).mapToInt(l -> l.getInt("disponibilidad")).sum();
    }

    private static String estado(String partido, String asiento) {
        return Api.FIFA.get("/partidos/" + partido + "/asientos").lista().stream().map(JsonValue::asJsonObject)
                .filter(a -> a.getString("codigo").equals(asiento)).findFirst().orElseThrow().getString("estado");
    }

    @Test
    void soloListaPartidosDesdeLaFechaActual() {
        var partidos = Api.FIFA.get("/partidos/disponibles").lista().getValuesAs(JsonObject.class);
        assertTrue(partidos.stream().allMatch(p -> p.getString("fechaHora").compareTo("2026-12-26") >= 0));
        assertEquals("PAR-033", partidos.get(0).getString("codigo"));
        assertEquals("2026-12-26T12:00:00", partidos.get(0).getString("fechaHora"));
        assertTrue(partidos.stream().anyMatch(p -> p.getString("equipoLocal").equals("Panamá")));
    }

    @Test
    void ocultaLasLocalidadesAgotadas() {
        var localidades = Api.FIFA.get("/partidos/PAR-040/localidades").lista();
        assertEquals(5, localidades.size());
        assertEquals(450, localidades.getJsonObject(0).getInt("precio"));
        assertEquals(10, localidades.getJsonObject(0).getInt("disponibilidad"));
        String[] palco = IntStream.rangeClosed(1, 10).mapToObj(n -> "AS-L-PAR-040-1-A" + n).toArray(String[]::new);
        assertEquals(201, Api.FIFA.post("/reservas", reserva(palco)).status());
        assertEquals(4, Api.FIFA.get("/partidos/PAR-040/localidades").lista().size());
        assertEquals(404, Api.FIFA.get("/partidos/PAR-999/localidades").status());
    }

    @Test
    void confirmarLaReservaDisminuyeLaDisponibilidad() {
        var r = Api.FIFA.post("/reservas", reserva("AS-L-PAR-041-3-A1", "AS-L-PAR-041-3-A2"));
        assertEquals(201, r.status());
        String id = r.objeto().getString("id");
        assertEquals("RESERVADO", estado("PAR-041", "AS-L-PAR-041-3-A1"));
        assertEquals("CONFIRMADA", Api.FIFA.post("/reservas/" + id + "/confirmacion", null).objeto().getString("estado"));
        assertEquals(200, Api.FIFA.post("/reservas/" + id + "/confirmacion", null).status());
        assertEquals("VENDIDO", estado("PAR-041", "AS-L-PAR-041-3-A1"));
        assertEquals(68, disponibilidad("PAR-041", "L-PAR-041-3"));
        assertEquals(409, Api.FIFA.delete("/reservas/" + id).status());
    }

    @Test
    void reservaTodosLosAsientosONinguno() {
        Api.FIFA.post("/reservas", reserva("AS-L-PAR-042-3-A1"));
        var r = Api.FIFA.post("/reservas", reserva("AS-L-PAR-042-3-A1", "AS-L-PAR-042-3-A2"));
        assertEquals(409, r.status());
        assertEquals("ASIENTO_OCUPADO", r.codigo());
        assertEquals("LIBRE", estado("PAR-042", "AS-L-PAR-042-3-A2"));
    }

    @Test
    void liberarDevuelveElAsiento() {
        String id = Api.FIFA.post("/reservas", reserva("AS-L-PAR-043-3-A1")).objeto().getString("id");
        assertEquals(204, Api.FIFA.delete("/reservas/" + id).status());
        assertEquals("LIBRE", estado("PAR-043", "AS-L-PAR-043-3-A1"));
        assertEquals(409, Api.FIFA.post("/reservas/" + id + "/confirmacion", null).status());
    }

    @Test
    void variosCompradoresSimultaneosUnSoloGanador() {
        var estados = IntStream.range(0, 12).parallel()
                .mapToObj(i -> Api.FIFA.post("/reservas", reserva("AS-L-PAR-044-3-A1", "AS-L-PAR-044-3-A2")).status())
                .sorted().toList();
        assertEquals(201, estados.get(0));
        assertTrue(estados.stream().skip(1).allMatch(s -> s == 409), estados.toString());
    }

    @Test
    void rechazaReservasInvalidas() {
        assertEquals(404, Api.FIFA.post("/reservas", reserva("AS-L-PAR-001-3-A1")).status(), "match already played");
        assertEquals(404, Api.FIFA.post("/reservas", reserva("NO-EXISTE")).status());
        assertEquals(400, Api.FIFA.post("/reservas", "{\"asientos\":[]}").status());
        assertEquals(400, Api.FIFA.post("/reservas", "{mal").status());
    }
}
