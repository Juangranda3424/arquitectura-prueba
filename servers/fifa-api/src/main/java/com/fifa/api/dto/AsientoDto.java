package com.fifa.api.dto;

import java.math.BigDecimal;

public record AsientoDto(String codigo, String fila, int numero, String estado, String localidadCodigo,
        String localidad, BigDecimal precio, String partidoCodigo) {
}
