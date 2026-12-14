package com.banco.api.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** Credit rules, free of database access. */
public final class ReglasCredito {

    static final String INACTIVO = "El cliente no está activo en el banco";
    static final String SIN_DEPOSITO = "No registra un depósito en el último mes";
    static final String MENOR_DE_25 = "Los clientes de género masculino deben tener al menos 25 años";
    static final String CREDITO_ACTIVO = "Ya tiene un crédito activo";

    private ReglasCredito() {
    }

    public static List<String> motivosDeRechazo(boolean activo, String genero, LocalDate nacimiento,
            boolean depositoUltimoMes, boolean creditoActivo, LocalDate hoy) {
        List<String> motivos = new ArrayList<>();
        if (!activo) {
            motivos.add(INACTIVO);
        }
        if (!depositoUltimoMes) {
            motivos.add(SIN_DEPOSITO);
        }
        if ("MASCULINO".equalsIgnoreCase(genero) && nacimiento.plusYears(25).isAfter(hoy)) {
            motivos.add(MENOR_DE_25);
        }
        if (creditoActivo) {
            motivos.add(CREDITO_ACTIVO);
        }
        return motivos;
    }

    /** ((average deposits - average withdrawals) * percentage) * 6, never negative. */
    public static BigDecimal montoMaximo(BigDecimal promedioDepositos, BigDecimal promedioRetiros, BigDecimal porcentaje) {
        return promedioDepositos.subtract(promedioRetiros).max(BigDecimal.ZERO).multiply(porcentaje)
                .multiply(BigDecimal.valueOf(6)).divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
    }
}
