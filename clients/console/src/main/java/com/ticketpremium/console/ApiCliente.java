package com.ticketpremium.console;

import jakarta.json.Json;
import jakarta.json.JsonObject;
import jakarta.json.JsonStructure;
import java.io.IOException;
import java.io.StringReader;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

/** Calls the TicketPremium REST API. */
class ApiCliente {

    static class ErrorApi extends RuntimeException {
        ErrorApi(String mensaje) {
            super(mensaje);
        }
    }

    private final HttpClient http = HttpClient.newHttpClient();
    private final String base;
    private String token;

    ApiCliente(String base) {
        this.base = base;
    }

    void login(String usuario, String clave) {
        token = llamar("POST", "/auth/login", Json.createObjectBuilder().add("usuario", usuario).add("clave", clave).build())
                .asJsonObject().getString("token");
    }

    boolean conSesion() {
        return token != null;
    }

    JsonStructure llamar(String metodo, String ruta, JsonObject cuerpo) {
        HttpRequest.Builder solicitud = HttpRequest.newBuilder(URI.create(base + ruta)).header("Content-Type", "application/json")
                .method(metodo, cuerpo == null ? HttpRequest.BodyPublishers.noBody()
                        : HttpRequest.BodyPublishers.ofString(cuerpo.toString()));
        if (token != null) {
            solicitud.header("Authorization", "Bearer " + token);
        }
        try {
            HttpResponse<String> r = http.send(solicitud.build(), HttpResponse.BodyHandlers.ofString());
            if (r.body().isBlank()) {
                return null;
            }
            try (var lector = Json.createReader(new StringReader(r.body()))) {
                JsonStructure datos = lector.read();
                if (r.statusCode() >= 400) {
                    JsonObject error = datos.asJsonObject();
                    throw new ErrorApi(error.getString("mensaje") + " " + error.getJsonArray("detalles"));
                }
                return datos;
            }
        } catch (IOException e) {
            throw new ErrorApi("No se pudo conectar con " + base);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new ErrorApi("Operación interrumpida");
        }
    }
}
