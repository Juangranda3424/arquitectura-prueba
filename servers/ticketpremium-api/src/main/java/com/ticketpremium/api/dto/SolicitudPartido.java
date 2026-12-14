package com.ticketpremium.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;

public class SolicitudPartido {

    @NotNull
    @Pattern(regexp = "PAR-\\d{3}")
    public String codigo;
    @NotBlank
    @Size(max = 100)
    public String equipoLocal;
    @NotBlank
    @Size(max = 100)
    public String equipoVisitante;
    @NotNull
    public LocalDateTime fechaHora;
    @NotBlank
    @Size(max = 10)
    public String estadioCodigo;
}
