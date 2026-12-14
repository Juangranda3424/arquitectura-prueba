package com.ticketpremium.api.resource;

import com.ticketpremium.api.dto.SesionDto;
import com.ticketpremium.api.dto.SolicitudCliente;
import com.ticketpremium.api.dto.SolicitudLogin;
import com.ticketpremium.api.security.Autenticado;
import com.ticketpremium.api.security.SesionActual;
import com.ticketpremium.api.service.ClienteService;
import com.ticketpremium.api.service.SesionService;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/auth")
@RequestScoped
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class AuthResource {

    @Inject
    private SesionService sesiones;
    @Inject
    private ClienteService clientes;
    @Inject
    private SesionActual actual;

    @POST
    @Path("/login")
    public SesionDto login(@NotNull @Valid SolicitudLogin solicitud) {
        return sesiones.iniciar(solicitud.usuario, solicitud.clave);
    }

    @POST
    @Path("/registro")
    public Response registrar(@NotNull @Valid SolicitudCliente solicitud) {
        return Response.status(201).entity(clientes.crear(solicitud, "CLIENTE")).build();
    }

    @DELETE
    @Path("/sesion")
    @Autenticado
    public void cerrar() {
        sesiones.cerrar(actual.getToken());
    }
}
