package com.banco.api.dto;

import java.math.BigDecimal;

public record MontoMaximoDto(String cedula, BigDecimal promedioDepositos, BigDecimal promedioRetiros,
        BigDecimal montoMaximo) {
}
