package com.ticketpremium.api.service;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

class TotalesTest {

    private static BigDecimal v(String valor) {
        return new BigDecimal(valor);
    }

    @Test
    void elEfectivoTieneDescuentoDelDocePorCiento() {
        assertEquals(new Totales(v("200.00"), v("24.00"), v("26.40"), v("202.40")), Totales.calcular(v("200"), true));
    }

    @Test
    void elCreditoNoTieneDescuento() {
        assertEquals(new Totales(v("200.00"), v("0.00"), v("30.00"), v("230.00")), Totales.calcular(v("200"), false));
    }
}
