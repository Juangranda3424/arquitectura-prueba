package com.ticketpremium.mobile;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class CarritoTest {

    private final Carrito carrito = new Carrito();

    private static Asiento asiento(int numero) {
        return new Asiento("A" + numero, "A vs B", "General", "A", numero, 10_000);
    }

    @Test
    public void calculaLosTotalesDelEnunciado() {
        carrito.alternar(asiento(1));
        carrito.alternar(asiento(2));
        assertArrayEquals(new long[] {20_000, 2_400, 2_640, 20_240}, carrito.totales(true));
        assertArrayEquals(new long[] {20_000, 0, 3_000, 23_000}, carrito.totales(false));
    }

    @Test
    public void elegirOtraVezQuitaElAsiento() {
        carrito.alternar(asiento(1));
        carrito.alternar(asiento(1));
        assertFalse(carrito.contiene("A1"));
    }

    @Test
    public void admiteHastaVeinteAsientos() {
        for (int n = 1; n <= 20; n++) {
            assertTrue(carrito.alternar(asiento(n)));
        }
        assertFalse(carrito.alternar(asiento(21)));
    }
}
