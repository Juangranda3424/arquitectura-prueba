package com.banco.api.dto;

import java.util.List;

public record ElegibilidadDto(String cedula, boolean sujetoDeCredito, List<String> motivos) {
}
