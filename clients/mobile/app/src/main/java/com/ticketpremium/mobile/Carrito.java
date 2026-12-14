package com.ticketpremium.mobile;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Chosen seats, from one or several matches. */
public final class Carrito {

    static final int MAXIMO = 20;

    private final Map<String, Asiento> asientos = new LinkedHashMap<>();

    public boolean contiene(String codigo) {
        return asientos.containsKey(codigo);
    }

    /** Adds the seat, or removes it when it was already chosen. Returns false when the cart is full. */
    public boolean alternar(Asiento asiento) {
        if (asientos.remove(asiento.codigo()) != null) {
            return true;
        }
        if (asientos.size() >= MAXIMO) {
            return false;
        }
        asientos.put(asiento.codigo(), asiento);
        return true;
    }

    public List<Asiento> lista() {
        return new ArrayList<>(asientos.values());
    }

    public void vaciar() {
        asientos.clear();
    }

    /** Preview of the invoice, in cents: subtotal, discount, VAT and total. The server makes the real calculation. */
    public long[] totales(boolean efectivo) {
        long subtotal = asientos.values().stream().mapToLong(Asiento::precio).sum();
        long descuento = efectivo ? Math.round(subtotal * 0.12) : 0;
        long iva = Math.round((subtotal - descuento) * 0.15);
        return new long[] {subtotal, descuento, iva, subtotal - descuento + iva};
    }
}
