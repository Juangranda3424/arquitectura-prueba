package com.ticketpremium.it;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.zxing.BinaryBitmap;
import com.google.zxing.MultiFormatReader;
import com.google.zxing.client.j2se.BufferedImageLuminanceSource;
import com.google.zxing.common.HybridBinarizer;
import jakarta.json.JsonObject;
import java.io.ByteArrayInputStream;
import javax.imageio.ImageIO;
import org.junit.jupiter.api.Test;

/** The currency test needs Internet access: it calls the Frankfurter API. */
class MashupTest {

    @Test
    void losEstadiosTienenCoordenadasParaElMapa() {
        var estadios = Api.TICKET.get("/estadios").lista().getValuesAs(JsonObject.class);
        assertEquals(16, estadios.stream().filter(e -> e.containsKey("latitud") && e.containsKey("longitud")).count());
        JsonObject azteca = estadios.stream().filter(e -> e.getString("codigo").equals("EST-012")).findFirst().orElseThrow();
        assertEquals(19.3029, azteca.getJsonNumber("latitud").doubleValue(), 0.01);
    }

    @Test
    void convierteElImporteConUnServicioExterno() {
        JsonObject c = Api.TICKET.get("/conversion?importe=202.40&origen=USD&destino=MXN").objeto();
        double esperado = 202.40 * c.getJsonNumber("tasa").doubleValue();
        assertEquals(esperado, c.getJsonNumber("resultado").doubleValue(), 0.01);
        assertTrue(c.getJsonNumber("resultado").doubleValue() > 202.40);
        assertEquals("50.00", Api.TICKET.get("/conversion?importe=50&origen=USD&destino=USD").objeto().getJsonNumber("resultado").toString());
        assertEquals("DATOS_INVALIDOS", Api.TICKET.get("/conversion?importe=-1&origen=USD&destino=MXN").codigo());
        assertEquals("DATOS_INVALIDOS", Api.TICKET.get("/conversion?importe=1&origen=USD&destino=../x").codigo());
        assertEquals("DATOS_INVALIDOS", Api.TICKET.get("/conversion").codigo());
    }

    @Test
    void elQrDeLaEntradaIdentificaAlOcupante() throws Exception {
        Api ana = Api.sesion("1712345683", "Cliente2026!");
        String asiento = "AS-L-PAR-070-4-A1";
        String reserva = ana.post("/reservas", FifaTest.reserva(asiento)).objeto().getString("id");
        String factura = ana.post("/facturas", ("{\"reservaId\":\"%s\",\"metodoPago\":\"EFECTIVO\",\"ocupantes\":[{\"asiento\":\"%s\","
                + "\"cedula\":\"0102030405\",\"nombre\":\"Luisa\"}]}").formatted(reserva, asiento)).objeto().getString("numero");
        String ruta = "/facturas/" + factura + "/entradas/" + asiento + "/qr";

        var imagen = ImageIO.read(new ByteArrayInputStream(ana.bytes(ruta)));
        String codigo = new MultiFormatReader().decode(new BinaryBitmap(new HybridBinarizer(new BufferedImageLuminanceSource(imagen)))).getText();
        Api admin = Api.sesion("monster@ticketpremium.com", "Admin2026!");
        JsonObject entrada = admin.get("/admin/entradas/" + codigo).objeto();
        assertEquals(asiento, entrada.getString("asiento"));
        assertEquals(factura, entrada.getString("factura"));
        assertEquals("Luisa", entrada.getString("ocupanteNombre"));

        assertEquals(403, ana.get("/admin/entradas/" + codigo).status());
        assertEquals(404, admin.get("/admin/entradas/" + asiento).status(), "a seat code is not a ticket");
        assertEquals(404, Api.sesion("1712345691", "Cliente2026!").get(ruta).status(), "someone else's ticket");
        assertEquals(401, Api.TICKET.get(ruta).status());
    }
}
