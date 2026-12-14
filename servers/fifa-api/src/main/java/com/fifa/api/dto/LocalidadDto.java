package com.fifa.api.dto;

import java.math.BigDecimal;

public record LocalidadDto(String codigo, String descripcion, BigDecimal precio, long disponibilidad) {
}
