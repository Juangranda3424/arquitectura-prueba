package com.fifa.api.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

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
    /** Only used when the match is created. */
    @Valid
    @Size(max = 9)
    public List<@NotNull Localidad> localidades;

    public static class Localidad {
        @NotBlank
        @Size(max = 100)
        public String descripcion;
        @Min(1)
        public int capacidad;
        @NotNull
        @DecimalMin("0.01")
        public BigDecimal precio;
        @Min(1)
        @Max(26)
        public int filas;
        @Min(1)
        @Max(50)
        public int asientosPorFila;
    }
}
