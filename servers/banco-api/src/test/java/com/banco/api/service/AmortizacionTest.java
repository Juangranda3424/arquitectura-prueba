package com.banco.api.service;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.Test;

class AmortizacionTest {

    private static BigDecimal v(String valor) {
        return new BigDecimal(valor);
    }

    @Test
    void reproduceElEjemploDelEnunciado() {
        List<Cuota> tabla = Amortizacion.calcular(v("450.00"), 6, v("16.50"));
        assertEquals(6, tabla.size());
        assertEquals(new Cuota(1, v("78.65"), v("6.19"), v("72.46"), v("377.54")), tabla.get(0));
        assertEquals(new Cuota(5, v("78.65"), v("2.12"), v("76.53"), v("77.59")), tabla.get(4));
        // The last instalment absorbs the rounding cent.
        assertEquals(new Cuota(6, v("78.66"), v("1.07"), v("77.59"), v("0.00")), tabla.get(5));
    }

    @Test
    void elCapitalPagadoSumaElPrestamoEnTodosLosPlazos() {
        for (int plazo = 3; plazo <= 18; plazo++) {
            List<Cuota> tabla = Amortizacion.calcular(v("1234.56"), plazo, v("16.50"));
            assertEquals(v("1234.56"), tabla.stream().map(Cuota::capital).reduce(BigDecimal.ZERO, BigDecimal::add));
            assertEquals(v("0.00"), tabla.get(plazo - 1).saldo());
        }
    }
}
