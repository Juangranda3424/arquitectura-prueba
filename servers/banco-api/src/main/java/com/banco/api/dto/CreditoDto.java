package com.banco.api.dto;

import com.banco.api.model.Credito;
import java.math.BigDecimal;

public record CreditoDto(int codigo, String referencia, BigDecimal monto, int plazoMeses, BigDecimal tasaAnual,
        String estado) {

    public static CreditoDto de(Credito c) {
        return new CreditoDto(c.getCodigo(), c.getReferencia(), c.getMonto(), c.getPlazoMeses(), c.getTasaAnual(),
                c.getEstado());
    }
}
