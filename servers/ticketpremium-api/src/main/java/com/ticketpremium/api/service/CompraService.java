package com.ticketpremium.api.service;

import com.ticketpremium.api.client.BancoClient;
import com.ticketpremium.api.client.FifaClient;
import com.ticketpremium.api.client.ServicioNoDisponible;
import com.ticketpremium.api.dto.FacturaDto;
import com.ticketpremium.api.dto.SolicitudFactura;
import com.ticketpremium.api.error.ApiException;
import com.ticketpremium.api.model.Cliente;
import com.ticketpremium.api.model.DetalleFactura;
import com.ticketpremium.api.model.Factura;
import com.ticketpremium.api.model.Reserva;
import com.ticketpremium.api.repository.Datos;
import com.ticketpremium.api.repository.FacturaRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.json.JsonObject;
import jakarta.transaction.Transactional;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Coordinates the purchase between the three systems. There is no shared transaction: the invoice is saved as
 * PENDIENTE first and every later step can be repeated, so ReintentoVentas can finish an interrupted sale.
 */
@ApplicationScoped
public class CompraService {

    private static final DateTimeFormatter SELLO = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");

    @Inject
    private Datos datos;
    @Inject
    private FacturaRepository facturas;
    @Inject
    private FifaClient fifa;
    @Inject
    private BancoClient banco;

    @Transactional
    public JsonObject reservar(String usuario, List<String> asientos) {
        JsonObject respuesta = fifa.reservar(asientos);
        Reserva reserva = new Reserva();
        reserva.setId(respuesta.getString("id"));
        reserva.setClienteCedula(usuario);
        reserva.setCreadaEn(LocalDateTime.now());
        datos.crear(reserva, reserva.getId());
        return respuesta;
    }

    public void liberar(String usuario, String reserva) {
        exigirReserva(usuario, reserva);
        if (facturas.reservaFacturada(reserva)) {
            throw ApiException.conflicto("RESERVA_FACTURADA", "La reserva ya tiene una factura");
        }
        fifa.liberar(reserva);
    }

    public FacturaDto facturar(Cliente usuario, SolicitudFactura solicitud) {
        boolean efectivo = solicitud.metodoPago.equals("EFECTIVO");
        if (efectivo != (solicitud.plazoMeses == null)) {
            throw new ApiException(400, "DATOS_INVALIDOS", "El plazo es obligatorio para crédito directo y no aplica en efectivo");
        }
        exigirReserva(usuario.getCedula(), solicitud.reservaId);
        if (facturas.reservaFacturada(solicitud.reservaId)) {
            throw ApiException.conflicto("RESERVA_FACTURADA", "La reserva ya tiene una factura");
        }
        JsonObject reserva = fifa.reserva(solicitud.reservaId);
        if (!reserva.getString("estado").equals("ACTIVA")) {
            throw ApiException.conflicto("RESERVA_EXPIRADA", "La reserva ya no está activa; seleccione los asientos otra vez");
        }
        Factura factura = new Factura();
        LocalDateTime ahora = LocalDateTime.now();
        factura.setNumero("FAC-" + SELLO.format(ahora) + "-" + UUID.randomUUID().toString().substring(0, 4).toUpperCase());
        factura.setFecha(ahora);
        factura.setClienteCedula(comprador(usuario, solicitud.clienteCedula));
        factura.setMetodoPago(solicitud.metodoPago);
        factura.setPlazoMeses(solicitud.plazoMeses);
        factura.setReservaId(solicitud.reservaId);
        factura.setEstado("PENDIENTE");
        List<DetalleFactura> detalles = detalles(factura.getNumero(), reserva, solicitud.ocupantes);
        Totales totales = Totales.calcular(detalles.stream().map(DetalleFactura::getPrecioUnitario)
                .reduce(BigDecimal.ZERO, BigDecimal::add), efectivo);
        factura.setSubtotal(totales.subtotal());
        factura.setDescuento(totales.descuento());
        factura.setIva(totales.iva());
        factura.setTotal(totales.total());
        facturas.guardar(factura, detalles);
        completar(factura.getNumero());
        return facturas.consultar(factura.getNumero());
    }

    private String comprador(Cliente usuario, String cedula) {
        if (cedula == null || cedula.equals(usuario.getCedula())) {
            return usuario.getCedula();
        }
        if (!usuario.getRol().equals("ADMIN")) {
            throw new ApiException(403, "ACCESO_DENEGADO", "Solo un administrador puede vender a nombre de otro cliente");
        }
        return datos.exigir(Cliente.class, cedula).getCedula();
    }

    /** Prices come from FIFA, never from the request. */
    private static List<DetalleFactura> detalles(String factura, JsonObject reserva, List<SolicitudFactura.Ocupante> ocupantes) {
        Map<String, SolicitudFactura.Ocupante> porAsiento = new HashMap<>();
        ocupantes.forEach(o -> porAsiento.put(o.asiento, o));
        List<JsonObject> asientos = reserva.getJsonArray("asientos").getValuesAs(JsonObject.class);
        if (ocupantes.size() != asientos.size() || asientos.stream().anyMatch(a -> !porAsiento.containsKey(a.getString("codigo")))) {
            throw new ApiException(400, "DATOS_INVALIDOS", "Debe indicar un ocupante por cada asiento reservado");
        }
        return asientos.stream().map(a -> {
            SolicitudFactura.Ocupante ocupante = porAsiento.get(a.getString("codigo"));
            DetalleFactura d = new DetalleFactura();
            d.setFacturaNumero(factura);
            d.setAsientoCodigo(ocupante.asiento);
            d.setPrecioUnitario(a.getJsonNumber("precio").bigDecimalValue());
            d.setOcupanteCedula(ocupante.cedula);
            d.setOcupanteNombre(ocupante.nombre);
            d.setVigente(true);
            d.setCodigoQr(UUID.randomUUID().toString());
            return d;
        }).toList();
    }

    /**
     * Moves the invoice to EMITIDA or ANULADA. When another system does not answer, it keeps its state and the
     * call returns normally; a definite refusal voids the invoice and is reported to the caller.
     */
    public void completar(String numero) {
        Factura f = facturas.buscar(numero);
        ApiException rechazo = null;
        try {
            if (f.getEstado().equals("PENDIENTE")) {
                try {
                    if (f.getPlazoMeses() != null && f.getCreditoCodigo() == null) {
                        facturas.registrarCredito(numero, banco.solicitarCredito(f));
                    }
                    fifa.confirmar(f.getReservaId());
                    facturas.emitir(numero);
                    return;
                } catch (ServicioNoDisponible e) {
                    throw e;
                } catch (ApiException e) {
                    rechazo = e;
                    facturas.marcarPorAnular(numero);
                }
            }
            if (f.getPlazoMeses() != null) {
                banco.anularCredito(numero);
            }
            facturas.anular(numero);
        } catch (ServicioNoDisponible e) {
            if (rechazo == null) {
                return;
            }
        }
        if (rechazo != null) {
            // "Not a bank customer" is a refused credit, not a missing page.
            throw rechazo.getStatus() == 404 ? new ApiException(422, "CREDITO_RECHAZADO", "El crédito no fue aprobado",
                    List.of(rechazo.getMessage())) : rechazo;
        }
    }

    private void exigirReserva(String usuario, String id) {
        Reserva reserva = datos.buscar(Reserva.class, id);
        if (reserva == null || !reserva.getClienteCedula().equals(usuario)) {
            throw ApiException.noEncontrado("No existe la reserva");
        }
    }
}
