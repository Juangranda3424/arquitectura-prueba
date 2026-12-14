package com.ticketpremium.api.security;

import com.ticketpremium.api.model.Cliente;
import jakarta.enterprise.context.RequestScoped;

/** The authenticated customer of the current request. */
@RequestScoped
public class SesionActual {

    private Cliente cliente;
    private String token;

    void iniciar(Cliente nuevoCliente, String nuevoToken) {
        this.cliente = nuevoCliente;
        this.token = nuevoToken;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public String getToken() {
        return token;
    }
}
