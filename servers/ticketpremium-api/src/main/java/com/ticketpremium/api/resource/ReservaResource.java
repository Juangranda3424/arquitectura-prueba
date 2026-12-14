package com.ticketpremium.api.resource;

import com.ticketpremium.api.dto.SolicitudReserva;
import com.ticketpremium.api.security.Autenticado;
import com.ticketpremium.api.security.SesionActual;
import com.ticketpremium.api.service.CompraService;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/reservas")
@RequestScoped
@Autenticado
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class ReservaResource {

    @Inject
    private CompraService compras;
    @Inject
    private SesionActual actual;

    @POST
    public Response reservar(@NotNull @Valid SolicitudReserva solicitud) {
        return Response.status(201).entity(compras.reservar(actual.getCliente().getCedula(), solicitud.asientos)).build();
    }

    @DELETE
    @Path("/{id}")
    public void liberar(@PathParam("id") String id) {
        compras.liberar(actual.getCliente().getCedula(), id);
    }
}
