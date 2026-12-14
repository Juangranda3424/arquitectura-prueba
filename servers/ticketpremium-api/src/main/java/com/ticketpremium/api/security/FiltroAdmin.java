package com.ticketpremium.api.security;

import com.ticketpremium.api.error.ApiException;
import jakarta.annotation.Priority;
import jakarta.inject.Inject;
import jakarta.ws.rs.Priorities;
import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.container.ContainerRequestFilter;
import jakarta.ws.rs.ext.Provider;

@Provider
@SoloAdmin
@Priority(Priorities.AUTHORIZATION)
public class FiltroAdmin implements ContainerRequestFilter {

    @Inject
    private SesionActual actual;

    @Override
    public void filter(ContainerRequestContext solicitud) {
        if (actual.getCliente() == null || !"ADMIN".equals(actual.getCliente().getRol())) {
            throw new ApiException(403, "ACCESO_DENEGADO", "Esta operación es solo para administradores");
        }
    }
}
