package com.banco.api.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record CuotaDto(int numero, BigDecimal valorCuota, BigDecimal interesPagado, BigDecimal capitalPagado,
        BigDecimal saldo, LocalDateTime fechaPago) {
}
