package com.ticketpremium.api.client;

import com.ticketpremium.api.error.ApiException;
import jakarta.json.JsonObject;
import jakarta.json.JsonStructure;
import jakarta.json.JsonValue;
import jakarta.ws.rs.ProcessingException;
import jakarta.ws.rs.client.Client;
import jakarta.ws.rs.client.ClientBuilder;
import jakarta.ws.rs.client.Entity;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.logging.Level;
import java.util.logging.Logger;

/** Calls another system's REST API and translates its errors. */
class ServicioRemoto {

    private static final Logger LOG = Logger.getLogger(ServicioRemoto.class.getName());

    private final Client http = ClientBuilder.newBuilder()
            .connectTimeout(3, TimeUnit.SECONDS).readTimeout(10, TimeUnit.SECONDS).build();
    private final String nombre;
    private final String base;

    ServicioRemoto(String nombre, String variable) {
        this.nombre = nombre;
        this.base = System.getenv(variable);
    }

    /** Returns null when the answer has no body. */
    JsonStructure llamar(String metodo, String ruta, JsonObject cuerpo) {
        try (Response r = enviar(metodo, ruta, cuerpo)) {
            if (r.getStatus() >= 500) {
                LOG.log(Level.WARNING, "{0} answered {1} to {2} {3}", new Object[] {nombre, r.getStatus(), metodo, ruta});
                throw new ServicioNoDisponible(nombre);
            }
            if (r.getStatus() >= 400) {
                JsonObject error = r.readEntity(JsonObject.class);
                List<String> detalles = error.getJsonArray("detalles").getValuesAs(v -> ((jakarta.json.JsonString) v).getString());
                throw new ApiException(r.getStatus(), error.getString("codigo"), error.getString("mensaje"), detalles);
            }
            return r.getStatus() == 204 ? null : r.readEntity(JsonStructure.class);
        } catch (ProcessingException e) {
            LOG.log(Level.WARNING, nombre + " is not reachable", e);
            throw new ServicioNoDisponible(nombre);
        }
    }

    private Response enviar(String metodo, String ruta, JsonObject cuerpo) {
        var solicitud = http.target(base + ruta).request(MediaType.APPLICATION_JSON);
        return cuerpo == null ? solicitud.method(metodo) : solicitud.method(metodo, Entity.json((JsonValue) cuerpo));
    }
}
