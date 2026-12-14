package com.ticketpremium.api.resource;

import com.ticketpremium.api.model.Pais;
import com.ticketpremium.api.repository.Datos;
import com.ticketpremium.api.security.Autenticado;
import com.ticketpremium.api.security.SoloAdmin;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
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

@Path("/admin/paises")
@RequestScoped
@Autenticado
@SoloAdmin
@Transactional
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class PaisResource {

    @Inject
    private Datos datos;

    @GET
    public List<Pais> listar() {
        return datos.listar(Pais.class, "codigo");
    }

    @GET
    @Path("/{codigo}")
    public Pais consultar(@PathParam("codigo") String codigo) {
        return datos.exigir(Pais.class, codigo);
    }

    @POST
    public Response crear(@NotNull @Valid Pais nuevo) {
        datos.crear(nuevo, nuevo.getCodigo());
        return Response.status(201).entity(nuevo).build();
    }

    @PUT
    @Path("/{codigo}")
    public Pais actualizar(@PathParam("codigo") String codigo, @NotNull @Valid Pais cambios) {
        datos.exigir(Pais.class, codigo);
        cambios.setCodigo(codigo);
        return datos.actualizar(cambios);
    }

    @DELETE
    @Path("/{codigo}")
    public void eliminar(@PathParam("codigo") String codigo) {
        datos.eliminar(datos.exigir(Pais.class, codigo));
    }
}
