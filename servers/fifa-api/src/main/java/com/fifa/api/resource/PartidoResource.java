package com.fifa.api.resource;

import com.fifa.api.dto.AsientoDto;
import com.fifa.api.dto.LocalidadDto;
import com.fifa.api.dto.PartidoDto;
import com.fifa.api.dto.SolicitudPartido;
import com.fifa.api.service.PartidoService;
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

@Path("/partidos")
@RequestScoped
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class PartidoResource {

    @Inject
    private PartidoService servicio;

    @GET
    @Path("/disponibles")
    public List<PartidoDto> disponibles() {
        return servicio.disponibles();
    }

    @GET
    @Path("/{codigo}/localidades")
    public List<LocalidadDto> localidades(@PathParam("codigo") String codigo) {
        return servicio.localidades(codigo);
    }

    @GET
    @Path("/{codigo}/asientos")
    public List<AsientoDto> asientos(@PathParam("codigo") String codigo) {
        return servicio.asientos(codigo);
    }

    /** Creates the match with its localities and returns the generated seats. */
    @POST
    public Response crear(@NotNull @Valid SolicitudPartido solicitud) {
        return Response.status(201).entity(servicio.crear(solicitud)).build();
    }

    @PUT
    @Path("/{codigo}")
    public PartidoDto actualizar(@PathParam("codigo") String codigo, @NotNull @Valid SolicitudPartido solicitud) {
        return servicio.actualizar(codigo, solicitud);
    }

    @DELETE
    @Path("/{codigo}")
    public void eliminar(@PathParam("codigo") String codigo) {
        servicio.eliminar(codigo);
    }
}
