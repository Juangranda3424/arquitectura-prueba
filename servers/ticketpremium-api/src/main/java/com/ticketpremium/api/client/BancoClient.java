package com.ticketpremium.api.client;

import com.ticketpremium.api.model.Factura;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.json.Json;
import jakarta.json.JsonArray;

@ApplicationScoped
public class BancoClient {

    private final ServicioRemoto banco = new ServicioRemoto("Banco", "BANCO_API_URL");

    /** The invoice number identifies the request, so it can be repeated after a timeout. */
    public int solicitarCredito(Factura f) {
        return banco.llamar("POST", "/creditos", Json.createObjectBuilder().add("referencia", f.getNumero())
                .add("cedula", f.getClienteCedula()).add("monto", f.getTotal()).add("plazoMeses", f.getPlazoMeses()).build())
                .asJsonObject().getInt("codigo");
    }

    public void anularCredito(String factura) {
        banco.llamar("POST", "/creditos/anulaciones", Json.createObjectBuilder().add("referencia", factura).build());
    }

    public JsonArray amortizacion(int credito) {
        return banco.llamar("GET", "/creditos/" + credito + "/amortizacion", null).asJsonArray();
    }
}
