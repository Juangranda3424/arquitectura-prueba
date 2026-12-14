package com.ticketpremium.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import java.util.List;

public class SolicitudReserva {

    @NotEmpty
    @Size(max = 20)
    public List<@NotBlank String> asientos;
}
