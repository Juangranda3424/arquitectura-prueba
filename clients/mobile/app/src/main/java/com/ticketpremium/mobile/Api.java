package com.ticketpremium.mobile;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.json.JSONTokener;

/** Calls the TicketPremium REST API. Must not be used from the interface thread. */
final class Api {

    static final class ErrorApi extends Exception {
        ErrorApi(String mensaje) {
            super(mensaje);
        }
    }

    private final String base;
    private final String token;

    Api(String base, String token) {
        this.base = base;
        this.token = token;
    }

    JSONArray lista(String ruta) throws ErrorApi {
        return (JSONArray) llamar("GET", ruta, null);
    }

    JSONObject enviar(String ruta, JSONObject cuerpo) throws ErrorApi {
        return (JSONObject) llamar("POST", ruta, cuerpo);
    }

    void eliminar(String ruta) throws ErrorApi {
        llamar("DELETE", ruta, null);
    }

    private Object llamar(String metodo, String ruta, JSONObject cuerpo) throws ErrorApi {
        HttpURLConnection c = null;
        try {
            c = (HttpURLConnection) new URL(base + ruta).openConnection();
            c.setRequestMethod(metodo);
            c.setConnectTimeout(5_000);
            c.setReadTimeout(40_000);
            c.setRequestProperty("Content-Type", "application/json");
            if (token != null) {
                c.setRequestProperty("Authorization", "Bearer " + token);
            }
            if (cuerpo != null) {
                c.setDoOutput(true);
                c.getOutputStream().write(cuerpo.toString().getBytes(StandardCharsets.UTF_8));
            }
            boolean correcto = c.getResponseCode() < 400;
            String texto = leer(correcto ? c.getInputStream() : c.getErrorStream());
            if (correcto) {
                return texto.isEmpty() ? null : new JSONTokener(texto).nextValue();
            }
            JSONObject error = new JSONObject(texto);
            StringBuilder mensaje = new StringBuilder(error.getString("mensaje"));
            JSONArray detalles = error.getJSONArray("detalles");
            for (int i = 0; i < detalles.length(); i++) {
                mensaje.append("\n• ").append(detalles.getString(i));
            }
            throw new ErrorApi(mensaje.toString());
        } catch (IOException | JSONException | IllegalArgumentException e) {
            throw new ErrorApi("No se pudo conectar con el servidor " + base);
        } finally {
            if (c != null) {
                c.disconnect();
            }
        }
    }

    private static String leer(InputStream entrada) throws IOException {
        if (entrada == null) {
            return "";
        }
        try (entrada) {
            ByteArrayOutputStream salida = new ByteArrayOutputStream();
            byte[] bloque = new byte[8192];
            for (int n = entrada.read(bloque); n >= 0; n = entrada.read(bloque)) {
                salida.write(bloque, 0, n);
            }
            return salida.toString("UTF-8");
        }
    }
}
