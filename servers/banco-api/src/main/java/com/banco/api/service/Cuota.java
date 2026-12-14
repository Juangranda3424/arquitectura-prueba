package com.banco.api.service;

import java.math.BigDecimal;

public record Cuota(int numero, BigDecimal valor, BigDecimal interes, BigDecimal capital, BigDecimal saldo) {
}
