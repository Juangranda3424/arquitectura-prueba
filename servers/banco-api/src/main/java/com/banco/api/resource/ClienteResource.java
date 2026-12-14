package com.banco.api.resource;

import com.banco.api.dto.ElegibilidadDto;
import com.banco.api.dto.MontoMaximoDto;
import com.banco.api.service.CreditoService;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

@Path("/clientes/{cedula}")
@RequestScoped
@Produces(MediaType.APPLICATION_JSON)
public class ClienteResource {

    @Inject
    private CreditoService servicio;

    @GET
    @Path("/elegibilidad")
    public ElegibilidadDto elegibilidad(@PathParam("cedula") String cedula) {
        return servicio.elegibilidad(cedula);
    }

    @GET
    @Path("/monto-maximo")
    public MontoMaximoDto montoMaximo(@PathParam("cedula") String cedula) {
        return servicio.montoMaximo(cedula);
    }
}
