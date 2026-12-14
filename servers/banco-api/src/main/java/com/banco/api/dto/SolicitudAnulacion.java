package com.banco.api.dto;

import jakarta.validation.constraints.NotBlank;

public class SolicitudAnulacion {

    @NotBlank
    public String referencia;
}
