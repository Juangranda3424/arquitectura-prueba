package com.ticketpremium.api.dto;

import java.math.BigDecimal;

public record ConversionDto(BigDecimal importe, String origen, String destino, BigDecimal tasa, BigDecimal resultado) {
}
