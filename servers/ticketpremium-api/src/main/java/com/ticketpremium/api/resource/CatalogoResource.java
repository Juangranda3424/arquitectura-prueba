package com.ticketpremium.api.resource;

import com.ticketpremium.api.client.FifaClient;
import com.ticketpremium.api.service.PartidoService;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.json.JsonArray;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

@Path("/partidos")
@RequestScoped
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class CatalogoResource {

    @Inject
    private PartidoService partidos;
    @Inject
    private FifaClient fifa;

    @GET
    public JsonArray partidos() {
        return partidos.catalogo();
    }

    @GET
    @Path("/{codigo}/localidades")
    public JsonArray localidades(@PathParam("codigo") String codigo) {
        return fifa.localidades(codigo);
    }

    /** Seat status only; buyers and occupants are visible to administrators in /admin/asientos. */
    @GET
    @Path("/{codigo}/asientos")
    public JsonArray asientos(@PathParam("codigo") String codigo) {
        return fifa.asientos(codigo);
    }
}
