package com.ticketpremium.api.client;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.json.JsonObject;
import jakarta.ws.rs.ProcessingException;
import jakarta.ws.rs.client.Client;
import jakarta.ws.rs.client.ClientBuilder;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.math.BigDecimal;
import java.util.concurrent.TimeUnit;
import java.util.logging.Level;
import java.util.logging.Logger;

/** Public exchange rates: https://frankfurter.dev */
@ApplicationScoped
public class FrankfurterClient {

    private static final Logger LOG = Logger.getLogger(FrankfurterClient.class.getName());

    private final Client http = ClientBuilder.newBuilder()
            .connectTimeout(3, TimeUnit.SECONDS).readTimeout(10, TimeUnit.SECONDS).build();

    public BigDecimal tasa(String origen, String destino) {
        try (Response r = http.target("https://api.frankfurter.dev/v2/rate").path(origen).path(destino)
                .request(MediaType.APPLICATION_JSON).get()) {
            if (r.getStatus() == 200) {
                return r.readEntity(JsonObject.class).getJsonNumber("rate").bigDecimalValue();
            }
            LOG.log(Level.WARNING, "Frankfurter answered {0}", r.getStatus());
        } catch (ProcessingException e) {
            LOG.log(Level.WARNING, "Frankfurter is not reachable", e);
        }
        throw new ServicioNoDisponible("de tasas de cambio");
    }
}
