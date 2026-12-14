package com.fifa.api.dto;

import java.time.LocalDateTime;
import java.util.List;

public record ReservaDto(String id, String estado, LocalDateTime expiraEn, List<AsientoDto> asientos) {
}
