package com.ticketpremium.api.error;

import java.util.List;

public record ErrorDto(String codigo, String mensaje, List<String> detalles) {
}
