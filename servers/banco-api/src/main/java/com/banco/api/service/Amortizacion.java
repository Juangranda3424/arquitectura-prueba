package com.banco.api.service;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

/** Fixed-instalment schedule: instalment = amount / ((1 - (1 + i)^-n) / i), with i = yearly rate / 12. */
public final class Amortizacion {

    private static final MathContext MC = MathContext.DECIMAL64;

    private Amortizacion() {
    }

    public static List<Cuota> calcular(BigDecimal monto, int plazo, BigDecimal tasaAnual) {
        BigDecimal tasa = tasaAnual.divide(BigDecimal.valueOf(1200), MC);
        BigDecimal factor = BigDecimal.ONE.subtract(BigDecimal.ONE.divide(BigDecimal.ONE.add(tasa).pow(plazo, MC), MC));
        BigDecimal cuota = centavos(monto.multiply(tasa).divide(factor, MC));
        BigDecimal saldo = centavos(monto);
        List<Cuota> tabla = new ArrayList<>();
        for (int n = 1; n <= plazo; n++) {
            BigDecimal interes = centavos(saldo.multiply(tasa));
            // The last instalment pays whatever is left, so rounding never leaves a balance.
            BigDecimal capital = n == plazo ? saldo : cuota.subtract(interes);
            saldo = saldo.subtract(capital);
            tabla.add(new Cuota(n, capital.add(interes), interes, capital, saldo));
        }
        return tabla;
    }

    private static BigDecimal centavos(BigDecimal valor) {
        return valor.setScale(2, RoundingMode.HALF_UP);
    }
}
