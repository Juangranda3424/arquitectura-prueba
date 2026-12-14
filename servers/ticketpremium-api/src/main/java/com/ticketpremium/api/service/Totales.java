package com.ticketpremium.api.service;

import java.math.BigDecimal;
import java.math.RoundingMode;

public record Totales(BigDecimal subtotal, BigDecimal descuento, BigDecimal iva, BigDecimal total) {

    private static final BigDecimal DESCUENTO_EFECTIVO = new BigDecimal("0.12");
    private static final BigDecimal IVA = new BigDecimal("0.15");

    public static Totales calcular(BigDecimal precios, boolean efectivo) {
        BigDecimal subtotal = centavos(precios);
        BigDecimal descuento = centavos(efectivo ? subtotal.multiply(DESCUENTO_EFECTIVO) : BigDecimal.ZERO);
        BigDecimal base = subtotal.subtract(descuento);
        BigDecimal iva = centavos(base.multiply(IVA));
        return new Totales(subtotal, descuento, iva, base.add(iva));
    }

    private static BigDecimal centavos(BigDecimal valor) {
        return valor.setScale(2, RoundingMode.HALF_UP);
    }
}
