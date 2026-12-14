package com.ticketpremium.api.resource;

import com.ticketpremium.api.client.BancoClient;
import com.ticketpremium.api.dto.FacturaDto;
import com.ticketpremium.api.dto.SolicitudFactura;
import com.ticketpremium.api.error.ApiException;
import com.ticketpremium.api.repository.FacturaRepository;
import com.ticketpremium.api.security.Autenticado;
import com.ticketpremium.api.security.SesionActual;
import com.ticketpremium.api.service.CompraService;
import com.ticketpremium.api.service.GeneradorQr;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.json.JsonArray;
import jakarta.json.JsonValue;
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

@Path("/facturas")
@RequestScoped
@Autenticado
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class FacturaResource {

    @Inject
    private CompraService compras;
    @Inject
    private FacturaRepository facturas;
    @Inject
    private BancoClient banco;
    @Inject
    private SesionActual actual;

    /** 201 when the sale is complete; 202 when another system did not answer and the sale will be retried. */
    @POST
    public Response facturar(@NotNull @Valid SolicitudFactura solicitud) {
        FacturaDto factura = compras.facturar(actual.getCliente(), solicitud);
        return Response.status(factura.estado().equals("EMITIDA") ? 201 : 202).entity(factura).build();
    }

    @GET
    @Path("/{numero}")
    public FacturaDto consultar(@PathParam("numero") String numero) {
        FacturaDto factura = facturas.consultar(numero);
        boolean visible = factura != null && (actual.getCliente().getRol().equals("ADMIN")
                || factura.clienteCedula().equals(actual.getCliente().getCedula()));
        if (!visible) {
            throw ApiException.noEncontrado("No existe la factura " + numero);
        }
        return factura;
    }

    /** The ticket of one seat. Administrators read the code with GET /admin/entradas/{codigo}. */
    @GET
    @Path("/{numero}/entradas/{asiento}/qr")
    @Produces({"image/png", MediaType.APPLICATION_JSON})
    public Response qr(@PathParam("numero") String numero, @PathParam("asiento") String asiento) {
        consultar(numero);
        String codigo = facturas.codigoQr(numero, asiento)
                .orElseThrow(() -> ApiException.noEncontrado("La factura no tiene una entrada emitida para ese asiento"));
        return Response.ok(GeneradorQr.png(codigo), "image/png").header("Cache-Control", "no-store").build();
    }

    @GET
    @Path("/{numero}/amortizacion")
    public JsonArray amortizacion(@PathParam("numero") String numero) {
        Integer credito = consultar(numero).creditoCodigo();
        return credito == null ? JsonValue.EMPTY_JSON_ARRAY : banco.amortizacion(credito);
    }
}
