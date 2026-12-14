package com.ticketpremium.api.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record DetalleDto(String factura, String asiento, String fila, int numero, String localidad, String partidoCodigo,
        String equipoLocal, String equipoVisitante, LocalDateTime fechaHora, String estadio, BigDecimal precio,
        String ocupanteCedula, String ocupanteNombre) {
}
