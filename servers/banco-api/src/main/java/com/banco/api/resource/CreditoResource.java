package com.banco.api.resource;

import com.banco.api.dto.CuotaDto;
import com.banco.api.dto.SolicitudAnulacion;
import com.banco.api.dto.SolicitudCredito;
import com.banco.api.service.CreditoService;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.util.List;

@Path("/creditos")
@RequestScoped
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class CreditoResource {

    @Inject
    private CreditoService servicio;

    @POST
    public Response solicitar(@NotNull @Valid SolicitudCredito solicitud) {
        return Response.status(201).entity(servicio.solicitar(solicitud)).build();
    }

    @GET
    @Path("/{codigo}/amortizacion")
    public List<CuotaDto> amortizacion(@PathParam("codigo") int codigo) {
        return servicio.amortizacion(codigo);
    }

    @POST
    @Path("/anulaciones")
    public void anular(@NotNull @Valid SolicitudAnulacion solicitud) {
        servicio.anular(solicitud.referencia);
    }
}
