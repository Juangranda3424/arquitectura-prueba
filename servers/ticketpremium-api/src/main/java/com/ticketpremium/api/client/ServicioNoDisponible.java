package com.ticketpremium.api.client;

import com.ticketpremium.api.error.ApiException;

/** The other system failed or did not answer, so the outcome of the call is unknown. */
public class ServicioNoDisponible extends ApiException {

    public ServicioNoDisponible(String sistema) {
        super(503, "SERVICIO_NO_DISPONIBLE", "El sistema " + sistema + " no está disponible en este momento");
    }
}
