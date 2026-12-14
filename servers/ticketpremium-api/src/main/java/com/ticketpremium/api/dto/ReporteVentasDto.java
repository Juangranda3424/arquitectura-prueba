package com.ticketpremium.api.dto;

import java.time.LocalDateTime;
import java.util.List;

/** totalRecaudado is the sum of seat prices, before the cash discount and VAT. */
public record ReporteVentasDto(String partido, LocalDateTime fecha, List<VentaLocalidadDto> localidades) {
}
