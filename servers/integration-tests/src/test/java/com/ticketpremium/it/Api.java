package com.ticketpremium.it;

import jakarta.json.Json;
import jakarta.json.JsonArray;
import jakarta.json.JsonObject;
import jakarta.json.JsonValue;
import java.io.StringReader;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

/** Minimal HTTP client for the public interface of one API. */
record Api(String base, String token) {

    static final Api FIFA = new Api(System.getenv("FIFA_URL"), null);
    static final Api BANCO = new Api(System.getenv("BANCO_URL"), null);
    static final Api TICKET = new Api(System.getenv("TICKET_URL"), null);

    private static final HttpClient HTTP = HttpClient.newHttpClient();

    record Respuesta(int status, String texto) {
        JsonValue json() {
            try (var reader = Json.createReader(new StringReader(texto))) {
                return reader.readValue();
            }
        }

        JsonObject objeto() {
            return json().asJsonObject();
        }

        JsonArray lista() {
            return json().asJsonArray();
        }

        String codigo() {
            return objeto().getString("codigo");
        }
    }

    Api con(String nuevoToken) {
        return new Api(base, nuevoToken);
    }

    static Api sesion(String usuario, String clave) {
        Respuesta r = TICKET.post("/auth/login", "{\"usuario\":\"%s\",\"clave\":\"%s\"}".formatted(usuario, clave));
        if (r.status() != 200) {
            throw new IllegalStateException("Login failed: " + r);
        }
        return TICKET.con(r.objeto().getString("token"));
    }

    Respuesta get(String ruta) {
        return enviar("GET", ruta, null);
    }

    Respuesta post(String ruta, String json) {
        return enviar("POST", ruta, json);
    }

    Respuesta put(String ruta, String json) {
        return enviar("PUT", ruta, json);
    }

    Respuesta delete(String ruta) {
        return enviar("DELETE", ruta, null);
    }

    byte[] bytes(String ruta) {
        var solicitud = HttpRequest.newBuilder(URI.create(base + ruta)).header("Authorization", "Bearer " + token).build();
        try {
            return HTTP.send(solicitud, HttpResponse.BodyHandlers.ofByteArray()).body();
        } catch (Exception e) {
            throw new IllegalStateException(ruta, e);
        }
    }

    private Respuesta enviar(String metodo, String ruta, String json) {
        var solicitud = HttpRequest.newBuilder(URI.create(base + ruta)).header("Content-Type", "application/json")
                .method(metodo, json == null ? HttpRequest.BodyPublishers.noBody() : HttpRequest.BodyPublishers.ofString(json));
        if (token != null) {
            solicitud.header("Authorization", "Bearer " + token);
        }
        try {
            var r = HTTP.send(solicitud.build(), HttpResponse.BodyHandlers.ofString());
            return new Respuesta(r.statusCode(), r.body());
        } catch (Exception e) {
            throw new IllegalStateException(metodo + " " + ruta, e);
        }
    }
}
