package com.ticketpremium.api.dto;

public record OcupacionDto(String asiento, String factura, String clienteCedula, String clienteNombre,
        String clienteApellido, String ocupanteCedula, String ocupanteNombre) {
}
