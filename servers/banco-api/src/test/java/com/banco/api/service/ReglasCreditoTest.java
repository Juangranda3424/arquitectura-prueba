package com.banco.api.service;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;

class ReglasCreditoTest {

    private static final LocalDate HOY = LocalDate.of(2026, 12, 14);

    private static List<String> evaluar(boolean activo, String genero, LocalDate nacimiento, boolean deposito, boolean credito) {
        return ReglasCredito.motivosDeRechazo(activo, genero, nacimiento, deposito, credito, HOY);
    }

    @Test
    void aceptaAQuienCumpleTodo() {
        assertEquals(List.of(), evaluar(true, "MASCULINO", LocalDate.of(1990, 1, 1), true, false));
    }

    @Test
    void elHombreDebeTenerVeinticincoAnios() {
        assertEquals(List.of(), evaluar(true, "MASCULINO", LocalDate.of(2001, 12, 14), true, false));
        assertEquals(List.of(ReglasCredito.MENOR_DE_25), evaluar(true, "MASCULINO", LocalDate.of(2001, 12, 15), true, false));
        assertEquals(List.of(), evaluar(true, "FEMENINO", LocalDate.of(2005, 1, 1), true, false));
    }

    @Test
    void informaCadaMotivo() {
        assertEquals(List.of(ReglasCredito.INACTIVO, ReglasCredito.SIN_DEPOSITO, ReglasCredito.CREDITO_ACTIVO),
                evaluar(false, "FEMENINO", LocalDate.of(1990, 1, 1), false, true));
    }

    @Test
    void calculaElMontoMaximoConLaFormula() {
        assertEquals(new BigDecimal("2160.00"),
                ReglasCredito.montoMaximo(new BigDecimal("1500"), new BigDecimal("300"), new BigDecimal("30")));
        assertEquals(new BigDecimal("0.00"),
                ReglasCredito.montoMaximo(new BigDecimal("100"), new BigDecimal("300"), new BigDecimal("30")));
    }
}
