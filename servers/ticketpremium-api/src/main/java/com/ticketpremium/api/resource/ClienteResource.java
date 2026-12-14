package com.ticketpremium.api.resource;

import com.ticketpremium.api.dto.ClienteDto;
import com.ticketpremium.api.dto.SolicitudCliente;
import com.ticketpremium.api.security.Autenticado;
import com.ticketpremium.api.security.SoloAdmin;
import com.ticketpremium.api.service.ClienteService;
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

@Path("/admin/clientes")
@RequestScoped
@Autenticado
@SoloAdmin
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class ClienteResource {

    @Inject
    private ClienteService servicio;

    @GET
    public List<ClienteDto> listar() {
        return servicio.listar();
    }

    @GET
    @Path("/{cedula}")
    public ClienteDto consultar(@PathParam("cedula") String cedula) {
        return servicio.consultar(cedula);
    }

    @POST
    public Response crear(@NotNull @Valid SolicitudCliente solicitud) {
        return Response.status(201).entity(servicio.crear(solicitud, solicitud.rol == null ? "CLIENTE" : solicitud.rol)).build();
    }

    @PUT
    @Path("/{cedula}")
    public ClienteDto actualizar(@PathParam("cedula") String cedula, @NotNull @Valid SolicitudCliente solicitud) {
        return servicio.actualizar(cedula, solicitud);
    }

    @DELETE
    @Path("/{cedula}")
    public void eliminar(@PathParam("cedula") String cedula) {
        servicio.eliminar(cedula);
    }
}
