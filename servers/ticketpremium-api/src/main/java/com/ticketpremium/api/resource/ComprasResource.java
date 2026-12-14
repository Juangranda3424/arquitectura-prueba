package com.ticketpremium.api.resource;

import com.ticketpremium.api.dto.FacturaDto;
import com.ticketpremium.api.repository.FacturaRepository;
import com.ticketpremium.api.security.Autenticado;
import com.ticketpremium.api.security.SesionActual;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import java.util.List;

@Path("/mis-compras")
@RequestScoped
@Autenticado
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class ComprasResource {

    @Inject
    private FacturaRepository facturas;
    @Inject
    private SesionActual actual;

    @GET
    public List<FacturaDto> listar() {
        return facturas.delCliente(actual.getCliente().getCedula());
    }
}
