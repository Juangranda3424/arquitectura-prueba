package com.ticketpremium.api.dto;

import jakarta.validation.constraints.NotBlank;

public class SolicitudLogin {

    /** Identity card number or email. */
    @NotBlank
    public String usuario;
    @NotBlank
    public String clave;
}
