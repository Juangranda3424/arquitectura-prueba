package com.ticketpremium.api.resource;

import com.ticketpremium.api.dto.SolicitudPartido;
import com.ticketpremium.api.model.Partido;
import com.ticketpremium.api.security.Autenticado;
import com.ticketpremium.api.security.SoloAdmin;
import com.ticketpremium.api.service.PartidoService;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.util.List;

@Path("/admin/partidos")
@RequestScoped
@Autenticado
@SoloAdmin
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class PartidoAdminResource {

    @Inject
    private PartidoService servicio;

    @GET
    public List<Partido> listar() {
        return servicio.listar();
    }

    @GET
    @Path("/{codigo}")
    public Partido consultar(@PathParam("codigo") String codigo) {
        return servicio.consultar(codigo);
    }

    @POST
    public Response crear(@NotNull @Valid SolicitudPartido solicitud) {
        return Response.status(201).entity(servicio.crear(solicitud)).build();
    }

    @PUT
    @Path("/{codigo}")
    public Partido actualizar(@PathParam("codigo") String codigo, @NotNull @Valid SolicitudPartido solicitud) {
        return servicio.actualizar(codigo, solicitud);
    }

    @DELETE
    @Path("/{codigo}")
    public void eliminar(@PathParam("codigo") String codigo) {
        servicio.eliminar(codigo);
    }
}
