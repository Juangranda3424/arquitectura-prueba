package com.ticketpremium.api.security;

import com.ticketpremium.api.error.ApiException;
import com.ticketpremium.api.model.Cliente;
import com.ticketpremium.api.service.SesionService;
import jakarta.annotation.Priority;
import jakarta.inject.Inject;
import jakarta.ws.rs.Priorities;
import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.container.ContainerRequestFilter;
import jakarta.ws.rs.ext.Provider;

@Provider
@Autenticado
@Priority(Priorities.AUTHENTICATION)
public class FiltroSesion implements ContainerRequestFilter {

    private static final String PREFIJO = "Bearer ";

    @Inject
    private SesionService sesiones;
    @Inject
    private SesionActual actual;

    @Override
    public void filter(ContainerRequestContext solicitud) {
        String cabecera = solicitud.getHeaderString("Authorization");
        String token = cabecera != null && cabecera.startsWith(PREFIJO) ? cabecera.substring(PREFIJO.length()) : "";
        Cliente cliente = sesiones.cliente(token)
                .orElseThrow(() -> new ApiException(401, "SESION_INVALIDA", "Debe iniciar sesión"));
        actual.iniciar(cliente, token);
    }
}
