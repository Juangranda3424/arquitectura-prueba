package com.ticketpremium.api.service;

import com.ticketpremium.api.client.FrankfurterClient;
import com.ticketpremium.api.dto.ConversionDto;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import java.math.BigDecimal;
import java.math.RoundingMode;

@ApplicationScoped
public class ConversionService {

    @Inject
    private FrankfurterClient tasas;

    public ConversionDto convertir(BigDecimal importe, String origen, String destino) {
        BigDecimal tasa = origen.equals(destino) ? BigDecimal.ONE : tasas.tasa(origen, destino);
        return new ConversionDto(importe, origen, destino, tasa, importe.multiply(tasa).setScale(2, RoundingMode.HALF_UP));
    }
}
