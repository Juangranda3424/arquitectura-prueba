package com.ticketpremium.it;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.stream.IntStream;
import org.junit.jupiter.api.Test;

/** Each test that grants a credit uses its own customer. */
class BancoTest {

    private static String credito(String referencia, String cedula, String monto, int plazo) {
        return "{\"referencia\":\"%s\",\"cedula\":\"%s\",\"monto\":%s,\"plazoMeses\":%d}"
                .formatted(referencia, cedula, monto, plazo);
    }

    private static void rechazado(String cedula, String motivo) {
        var r = Api.BANCO.get("/clientes/" + cedula + "/elegibilidad").objeto();
        assertFalse(r.getBoolean("sujetoDeCredito"));
        assertTrue(r.getJsonArray("motivos").toString().contains(motivo), r.toString());
        var alta = Api.BANCO.post("/creditos", credito("IT-NO-" + cedula, cedula, "100", 3));
        assertEquals(422, alta.status());
        assertEquals("CREDITO_RECHAZADO", alta.codigo());
    }

    @Test
    void evaluaLasReglasDeElegibilidad() {
        assertTrue(Api.BANCO.get("/clientes/1712345679/elegibilidad").objeto().getBoolean("sujetoDeCredito"));
        rechazado("1712345680", "25 años");
        rechazado("1712345681", "activo");
        rechazado("1712345682", "depósito");
        assertEquals(404, Api.BANCO.get("/clientes/0000000000/elegibilidad").status());
        assertEquals(2160, Api.BANCO.get("/clientes/1712345679/monto-maximo").objeto().getInt("montoMaximo"));
    }

    @Test
    void apruebaGuardaLaTablaYNoDuplicaLaReferencia() {
        String cuerpo = credito("IT-1", "1712345678", "450.00", 6);
        var r = Api.BANCO.post("/creditos", cuerpo);
        assertEquals(201, r.status(), r.texto());
        int codigo = r.objeto().getInt("codigo");
        assertEquals(codigo, Api.BANCO.post("/creditos", cuerpo).objeto().getInt("codigo"));
        var tabla = Api.BANCO.get("/creditos/" + codigo + "/amortizacion").lista();
        assertEquals(6, tabla.size());
        assertEquals("78.65", tabla.getJsonObject(0).getJsonNumber("valorCuota").toString());
        assertEquals(0, tabla.getJsonObject(5).getJsonNumber("saldo").bigDecimalValue().signum());
        rechazado("1712345678", "crédito activo");
        assertEquals(204, Api.BANCO.post("/creditos/anulaciones", "{\"referencia\":\"IT-1\"}").status());
        assertEquals(204, Api.BANCO.post("/creditos/anulaciones", "{\"referencia\":\"IT-1\"}").status());
        assertTrue(Api.BANCO.get("/clientes/1712345678/elegibilidad").objeto().getBoolean("sujetoDeCredito"));
    }

    @Test
    void validaMontoYPlazo() {
        var r = Api.BANCO.post("/creditos", credito("IT-2", "1712345679", "2160.01", 6));
        assertEquals(422, r.status());
        assertTrue(r.texto().contains("monto máximo"));
        assertEquals(400, Api.BANCO.post("/creditos", credito("IT-3", "1712345679", "100", 2)).status());
        assertEquals(400, Api.BANCO.post("/creditos", credito("IT-3", "1712345679", "100", 19)).status());
        assertEquals(400, Api.BANCO.post("/creditos", credito("IT-3", "1712345679", "-1", 3)).status());
    }

    @Test
    void solicitudesSimultaneasOtorganUnSoloCredito() {
        long aprobados = IntStream.range(0, 8).parallel()
                .filter(i -> Api.BANCO.post("/creditos", credito("IT-C" + i, "1718765439", "100", 3)).status() == 201).count();
        assertEquals(1, aprobados);
        IntStream.range(0, 8).forEach(i -> Api.BANCO.post("/creditos/anulaciones", "{\"referencia\":\"IT-C" + i + "\"}"));
    }
}
