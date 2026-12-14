package com.ticketpremium.api.dto;

import java.math.BigDecimal;

public record VentaLocalidadDto(String localidad, long vendidos, BigDecimal totalRecaudado) {
}
