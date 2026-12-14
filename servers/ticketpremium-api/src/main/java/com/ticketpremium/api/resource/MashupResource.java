package com.ticketpremium.api.resource;

import com.ticketpremium.api.dto.ConversionDto;
import com.ticketpremium.api.model.Estadio;
import com.ticketpremium.api.repository.Datos;
import com.ticketpremium.api.service.ConversionService;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import java.math.BigDecimal;
import java.util.List;

/** Public data that the web client combines with external services. */
@Path("/")
@RequestScoped
@Produces(MediaType.APPLICATION_JSON)
public class MashupResource {

    private static final String MONEDA = "[A-Z]{3}";

    @Inject
    private Datos datos;
    @Inject
    private ConversionService conversion;

    /** Stadiums with their coordinates, for the map and the routes. */
    @GET
    @Path("/estadios")
    public List<Estadio> estadios() {
        return datos.listar(Estadio.class, "codigo");
    }

    @GET
    @Path("/conversion")
    public ConversionDto convertir(
            @QueryParam("importe") @NotNull @DecimalMin("0") @Digits(integer = 12, fraction = 2) BigDecimal importe,
            @QueryParam("origen") @NotNull @Pattern(regexp = MONEDA) String origen,
            @QueryParam("destino") @NotNull @Pattern(regexp = MONEDA) String destino) {
        return conversion.convertir(importe, origen, destino);
    }
}
