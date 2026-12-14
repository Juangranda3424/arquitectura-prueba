package com.ticketpremium.api.dto;

import com.ticketpremium.api.model.Factura;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record FacturaDto(String numero, LocalDateTime fecha, String estado, String clienteCedula, String metodoPago,
        Integer plazoMeses, Integer creditoCodigo, BigDecimal subtotal, BigDecimal descuento, BigDecimal iva,
        BigDecimal total, List<DetalleDto> detalles) {

    public static FacturaDto de(Factura f, List<DetalleDto> detalles) {
        return new FacturaDto(f.getNumero(), f.getFecha(), f.getEstado(), f.getClienteCedula(), f.getMetodoPago(),
                f.getPlazoMeses(), f.getCreditoCodigo(), f.getSubtotal(), f.getDescuento(), f.getIva(), f.getTotal(), detalles);
    }
}
