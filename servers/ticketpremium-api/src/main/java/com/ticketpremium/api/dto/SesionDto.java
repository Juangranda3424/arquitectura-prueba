package com.ticketpremium.api.dto;

import java.time.LocalDateTime;

public record SesionDto(String token, LocalDateTime expiraEn, ClienteDto cliente) {
}
