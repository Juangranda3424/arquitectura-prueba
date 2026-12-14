package com.banco.api.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

public class SolicitudCredito {

    /** Invoice number. The same reference always returns the same credit. */
    @NotBlank
    @Size(max = 50)
    public String referencia;
    @NotBlank
    public String cedula;
    @NotNull
    @DecimalMin("0.01")
    @Digits(integer = 16, fraction = 2)
    public BigDecimal monto;
    @Min(3)
    @Max(18)
    public int plazoMeses;
}
