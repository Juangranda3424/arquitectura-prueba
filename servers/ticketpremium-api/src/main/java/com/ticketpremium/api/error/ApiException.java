package com.ticketpremium.api.error;

import java.util.List;

/** A business error with the HTTP status and stable code the caller will receive. */
public class ApiException extends RuntimeException {

    private final int status;
    private final String codigo;
    private final List<String> detalles;

    public ApiException(int status, String codigo, String mensaje, List<String> detalles) {
        super(mensaje);
        this.status = status;
        this.codigo = codigo;
        this.detalles = List.copyOf(detalles);
    }

    public ApiException(int status, String codigo, String mensaje) {
        this(status, codigo, mensaje, List.of());
    }

    public static ApiException noEncontrado(String mensaje) {
        return new ApiException(404, "NO_ENCONTRADO", mensaje);
    }

    public static ApiException conflicto(String codigo, String mensaje) {
        return new ApiException(409, codigo, mensaje);
    }

    public int getStatus() {
        return status;
    }

    public String getCodigo() {
        return codigo;
    }

    public List<String> getDetalles() {
        return detalles;
    }
}
