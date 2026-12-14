package com.ticketpremium.it;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import jakarta.json.JsonObject;
import jakarta.json.JsonValue;
import java.util.Arrays;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Test;

class TicketTest {

    private static Api admin() {
        return Api.sesion("monster@ticketpremium.com", "Admin2026!");
    }

    private static Api cliente(String cedula) {
        return Api.sesion(cedula, "Cliente2026!");
    }

    private static String reservar(Api api, String... asientos) {
        var r = api.post("/reservas", FifaTest.reserva(asientos));
        assertEquals(201, r.status(), r.texto());
        return r.objeto().getString("id");
    }

    private static String factura(String reserva, String pago, String... asientos) {
        String ocupantes = Arrays.stream(asientos)
                .map(a -> "{\"asiento\":\"%s\",\"cedula\":\"0102030405\",\"nombre\":\"Ocupante %s\"}".formatted(a, a))
                .collect(Collectors.joining(","));
        return "{\"reservaId\":\"%s\",%s,\"ocupantes\":[%s]}".formatted(reserva, pago, ocupantes);
    }

    private static final String EFECTIVO = "\"metodoPago\":\"EFECTIVO\"";

    private static String credito(int plazo) {
        return "\"metodoPago\":\"CREDITO_DIRECTO\",\"plazoMeses\":" + plazo;
    }

    @Test
    void protegeLasOperacionesSegunElRol() {
        assertEquals(401, Api.TICKET.post("/auth/login", "{\"usuario\":\"1712345683\",\"clave\":\"mala\"}").status());
        assertEquals(401, Api.TICKET.get("/mis-compras").status());
        assertEquals(401, Api.TICKET.con("inventado").get("/mis-compras").status());
        assertEquals(403, cliente("1712345683").get("/admin/clientes").status());
        var clientes = admin().get("/admin/clientes");
        assertEquals(200, clientes.status());
        assertFalse(clientes.texto().toLowerCase().contains("hash"));
        Api sesion = cliente("1712345683");
        assertEquals(204, sesion.delete("/auth/sesion").status());
        assertEquals(401, sesion.get("/mis-compras").status());
    }

    @Test
    void registraClientesSinPermitirElegirElRol() {
        String alta = "{\"cedula\":\"1700000001\",\"nombre\":\"Nuevo\",\"apellido\":\"Cliente\",\"fechaNacimiento\":\"1990-05-01\","
                + "\"genero\":\"FEMENINO\",\"email\":\"nuevo@example.com\",\"clave\":\"Secreta2026\",\"rol\":\"ADMIN\"}";
        assertEquals(201, Api.TICKET.post("/auth/registro", alta).status());
        assertEquals(409, Api.TICKET.post("/auth/registro", alta).status());
        assertEquals(403, Api.sesion("nuevo@example.com", "Secreta2026").get("/admin/clientes").status());
    }

    @Test
    void elCatalogoMuestraLosPartidosDeFifaConSuEstadio() {
        JsonObject partido = Api.TICKET.get("/partidos").lista().getJsonObject(0);
        assertEquals("PAR-033", partido.getString("codigo"));
        assertEquals("NRG Stadium", partido.getString("estadio"));
        assertEquals("2026-12-26T12:00:00", admin().get("/admin/partidos/PAR-033").objeto().getString("fechaHora"));
        assertEquals("2027-01-24T20:00:00", admin().get("/admin/partidos/PAR-104").objeto().getString("fechaHora"));
        assertEquals(5, Api.TICKET.get("/partidos/PAR-045/localidades").lista().size());
        assertEquals(230, Api.TICKET.get("/partidos/PAR-045/asientos").lista().size());
    }

    @Test
    void mantieneLosCatalogos() {
        Api admin = admin();
        assertEquals(201, admin.post("/admin/paises", "{\"codigo\":\"ECU\",\"nombre\":\"Ecuador\",\"continente\":\"América\"}").status());
        assertEquals(409, admin.post("/admin/paises", "{\"codigo\":\"ECU\",\"nombre\":\"Otro\"}").status());
        assertEquals(400, admin.post("/admin/paises", "{\"codigo\":\"X\"}").status());
        assertEquals(200, admin.put("/admin/paises/ECU", "{\"codigo\":\"ECU\",\"nombre\":\"República del Ecuador\"}").status());
        assertEquals("República del Ecuador", admin.get("/admin/paises/ECU").objeto().getString("nombre"));
        assertEquals(201, admin.post("/admin/estadios",
                "{\"codigo\":\"EST-900\",\"nombre\":\"Prueba\",\"ciudad\":\"Quito\",\"capacidadTotal\":1000,\"paisCodigo\":\"ECU\"}").status());
        assertEquals(409, admin.delete("/admin/paises/ECU").status());
        assertEquals(201, admin.post("/admin/localidades",
                "{\"codigo\":\"L-900-1\",\"descripcion\":\"General\",\"capacidad\":500,\"precioBase\":20.00,\"estadioCodigo\":\"EST-900\"}").status());

        String partido = "{\"codigo\":\"PAR-900\",\"equipoLocal\":\"A\",\"equipoVisitante\":\"%s\",\"fechaHora\":\"2027-03-01T18:00:00\",\"estadioCodigo\":\"EST-900\"}";
        var alta = admin.post("/admin/partidos", partido.formatted("B"));
        assertEquals(201, alta.status(), alta.texto());
        assertEquals(70, Api.FIFA.get("/partidos/PAR-900/asientos").lista().size());
        assertEquals(200, admin.put("/admin/partidos/PAR-900", partido.formatted("C")).status());
        assertTrue(Api.FIFA.get("/partidos/disponibles").texto().contains("\"equipoVisitante\":\"C\""));
        assertEquals(204, admin.delete("/admin/partidos/PAR-900").status());
        assertEquals(404, Api.FIFA.get("/partidos/PAR-900/asientos").status());

        assertEquals(204, admin.delete("/admin/localidades/L-900-1").status());
        assertEquals(204, admin.delete("/admin/estadios/EST-900").status());
        assertEquals(204, admin.delete("/admin/paises/ECU").status());
        assertEquals(404, admin.get("/admin/paises/ECU").status());
    }

    @Test
    void administraClientes() {
        Api admin = admin();
        String datos = "{\"cedula\":\"1700000002\",\"nombre\":\"%s\",\"apellido\":\"Dos\",\"fechaNacimiento\":\"1990-05-01\",\"rol\":\"CLIENTE\"%s}";
        assertEquals(201, admin.post("/admin/clientes", datos.formatted("Uno", ",\"clave\":\"Secreta2026\"")).status());
        assertEquals("Tres", admin.put("/admin/clientes/1700000002", datos.formatted("Tres", "")).objeto().getString("nombre"));
        assertEquals(200, Api.TICKET.post("/auth/login", "{\"usuario\":\"1700000002\",\"clave\":\"Secreta2026\"}").status());
        assertEquals(204, admin.delete("/admin/clientes/1700000002").status());
    }

    @Test
    void compraEnEfectivoVariosPartidosYConsultaElReporte() {
        Api ana = cliente("1712345683");
        String[] asientos = {"AS-L-PAR-046-4-A1", "AS-L-PAR-047-4-A1"};
        String reserva = reservar(ana, asientos);
        assertEquals(404, cliente("1712345691").post("/facturas", factura(reserva, EFECTIVO, asientos)).status(), "someone else's reservation");
        assertEquals(400, ana.post("/facturas", factura(reserva, EFECTIVO, asientos[0])).status(), "missing occupant");
        var r = ana.post("/facturas", factura(reserva, EFECTIVO, asientos));
        assertEquals(201, r.status(), r.texto());
        JsonObject f = r.objeto();
        assertEquals("EMITIDA", f.getString("estado"));
        assertEquals("24.00", f.getJsonNumber("descuento").toString());
        assertEquals("202.40", f.getJsonNumber("total").toString());
        assertEquals(2, f.getJsonArray("detalles").size());
        assertEquals(409, ana.post("/facturas", factura(reserva, EFECTIVO, asientos)).status());

        String numero = f.getString("numero");
        assertTrue(ana.get("/mis-compras").texto().contains(numero));
        assertEquals(404, cliente("1712345691").get("/facturas/" + numero).status());
        assertEquals(409, admin().delete("/admin/clientes/1712345683").status());
        assertEquals(409, admin().delete("/admin/partidos/PAR-046").status());

        assertEquals(403, ana.get("/admin/asientos/" + asientos[0]).status());
        JsonObject puesto = admin().get("/admin/asientos/" + asientos[0]).objeto();
        assertEquals(numero, puesto.getString("factura"));
        assertEquals("1712345683", puesto.getString("clienteCedula"));
        assertEquals("Ocupante " + asientos[0], puesto.getString("ocupanteNombre"));

        JsonObject reporte = admin().get("/admin/reportes/ventas/PAR-046").objeto();
        assertEquals("Inglaterra vs Ghana", reporte.getString("partido"));
        JsonObject fila = reporte.getJsonArray("localidades").getJsonObject(0);
        assertEquals("General Cabecera Norte", fila.getString("localidad"));
        assertEquals(1, fila.getInt("vendidos"));
        assertEquals(100, fila.getInt("totalRecaudado"));
    }

    @Test
    void compraConCreditoYConsultaLaAmortizacion() {
        Api carlos = cliente("1709876542");
        String[] primero = {"AS-L-PAR-048-3-A1"};
        var r = carlos.post("/facturas", factura(reservar(carlos, primero), credito(6), primero));
        assertEquals(201, r.status(), r.texto());
        assertEquals("287.50", r.objeto().getJsonNumber("total").toString());
        assertEquals(6, carlos.get("/facturas/" + r.objeto().getString("numero") + "/amortizacion").lista().size());

        // A second credit is refused, and the same reservation can still be paid in cash.
        String[] segundo = {"AS-L-PAR-048-3-A2"};
        String reserva = reservar(carlos, segundo);
        var rechazo = carlos.post("/facturas", factura(reserva, credito(6), segundo));
        assertEquals(422, rechazo.status(), rechazo.texto());
        assertTrue(rechazo.texto().contains("crédito activo"));
        assertEquals(201, carlos.post("/facturas", factura(reserva, EFECTIVO, segundo)).status());
    }

    @Test
    void siFifaRechazaLaVentaSeAnulaElCredito() {
        Api maria = cliente("1712345683");
        String[] asiento = {"AS-L-PAR-049-3-A1"};
        String reserva = reservar(maria, asiento);
        assertEquals(204, Api.FIFA.delete("/reservas/" + reserva).status());
        assertEquals(409, maria.post("/facturas", factura(reserva, credito(3), asiento)).status());
        assertTrue(Api.BANCO.get("/clientes/1712345683/elegibilidad").objeto().getBoolean("sujetoDeCredito"));
        assertTrue(maria.get("/mis-compras").lista().stream().map(JsonValue::asJsonObject)
                .noneMatch(f -> f.toString().contains(asiento[0])));
    }
}
