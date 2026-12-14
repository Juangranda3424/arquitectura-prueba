package com.fifa.api.resource;

import com.fifa.api.dto.ReservaDto;
import com.fifa.api.dto.SolicitudReserva;
import com.fifa.api.service.ReservaService;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/reservas")
@RequestScoped
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class ReservaResource {

    @Inject
    private ReservaService servicio;

    @POST
    public Response reservar(@NotNull @Valid SolicitudReserva solicitud) {
        return Response.status(201).entity(servicio.reservar(solicitud.asientos)).build();
    }

    @GET
    @Path("/{id}")
    public ReservaDto consultar(@PathParam("id") String id) {
        return servicio.consultar(id);
    }

    @POST
    @Path("/{id}/confirmacion")
    @Consumes(MediaType.WILDCARD)
    public ReservaDto confirmar(@PathParam("id") String id) {
        return servicio.confirmar(id);
    }

    @DELETE
    @Path("/{id}")
    public void liberar(@PathParam("id") String id) {
        servicio.liberar(id);
    }
}
