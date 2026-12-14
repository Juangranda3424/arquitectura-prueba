package com.ticketpremium.api.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.util.List;

public class SolicitudFactura {

    @NotBlank
    public String reservaId;
    @NotNull
    @Pattern(regexp = "EFECTIVO|CREDITO_DIRECTO")
    public String metodoPago;
    /** Only for CREDITO_DIRECTO. */
    @Min(3)
    @Max(18)
    public Integer plazoMeses;
    /** Only administrators can sell on behalf of another customer. */
    public String clienteCedula;
    /** Who will sit in each reserved seat. */
    @NotEmpty
    @Valid
    public List<@NotNull Ocupante> ocupantes;

    public static class Ocupante {
        @NotBlank
        public String asiento;
        @NotBlank
        @Size(max = 20)
        public String cedula;
        @NotBlank
        @Size(max = 200)
        public String nombre;
    }
}
