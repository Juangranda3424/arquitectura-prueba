package com.ticketpremium.mobile;

/** A seat chosen by the user. Prices are in cents. */
public record Asiento(String codigo, String titulo, String localidad, String fila, int numero, long precio) {
}
