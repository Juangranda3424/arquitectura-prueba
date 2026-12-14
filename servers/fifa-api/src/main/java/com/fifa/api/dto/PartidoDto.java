package com.fifa.api.dto;

import com.fifa.api.model.Partido;
import java.time.LocalDateTime;

public record PartidoDto(String codigo, String equipoLocal, String equipoVisitante, LocalDateTime fechaHora,
        String estadioCodigo) {

    public static PartidoDto de(Partido p) {
        return new PartidoDto(p.getCodigo(), p.getEquipoLocal(), p.getEquipoVisitante(), p.getFechaHora(),
                p.getEstadioCodigo());
    }
}
