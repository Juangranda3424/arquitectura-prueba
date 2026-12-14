package com.ticketpremium.api.resource;

import com.ticketpremium.api.dto.OcupacionDto;
import com.ticketpremium.api.dto.ReporteVentasDto;
import com.ticketpremium.api.error.ApiException;
import com.ticketpremium.api.model.Partido;
import com.ticketpremium.api.repository.Datos;
import com.ticketpremium.api.repository.FacturaRepository;
import com.ticketpremium.api.security.Autenticado;
import com.ticketpremium.api.security.SoloAdmin;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

@Path("/admin")
@RequestScoped
@Autenticado
@SoloAdmin
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class ConsultaAdminResource {

    @Inject
    private Datos datos;
    @Inject
    private FacturaRepository facturas;

    @GET
    @Path("/reportes/ventas/{partido}")
    public ReporteVentasDto ventas(@PathParam("partido") String codigo) {
        Partido p = datos.exigir(Partido.class, codigo);
        return new ReporteVentasDto(p.getEquipoLocal() + " vs " + p.getEquipoVisitante(), p.getFechaHora(),
                facturas.resumen(codigo));
    }

    /** Which invoice sold the seat, to whom, and who sits in it. */
    @GET
    @Path("/asientos/{codigo}")
    public OcupacionDto ocupacion(@PathParam("codigo") String codigo) {
        return facturas.ocupacion(codigo).orElseThrow(() -> ApiException.noEncontrado("El asiento no ha sido vendido"));
    }

    /** Reads the QR of a ticket. */
    @GET
    @Path("/entradas/{codigo}")
    public OcupacionDto entrada(@PathParam("codigo") String codigo) {
        return facturas.ocupacionPorQr(codigo).orElseThrow(() -> ApiException.noEncontrado("La entrada no es válida"));
    }
}
