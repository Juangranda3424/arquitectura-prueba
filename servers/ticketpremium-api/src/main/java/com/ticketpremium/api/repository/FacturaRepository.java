package com.ticketpremium.api.repository;

import com.ticketpremium.api.dto.DetalleDto;
import com.ticketpremium.api.dto.FacturaDto;
import com.ticketpremium.api.dto.OcupacionDto;
import com.ticketpremium.api.dto.VentaLocalidadDto;
import com.ticketpremium.api.model.DetalleFactura;
import com.ticketpremium.api.model.Factura;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/** Every state change of an invoice is its own short transaction. */
@ApplicationScoped
@Transactional
public class FacturaRepository {

    private static final String DETALLE = "SELECT NEW com.ticketpremium.api.dto.DetalleDto(d.facturaNumero, a.codigo, a.fila,"
            + " a.numero, l.descripcion, p.codigo, p.equipoLocal, p.equipoVisitante, p.fechaHora, e.nombre, d.precioUnitario,"
            + " d.ocupanteCedula, d.ocupanteNombre) FROM DetalleFactura d, Asiento a, Localidad l, Partido p, Estadio e"
            + " WHERE d.asientoCodigo = a.codigo AND a.localidadCodigo = l.codigo AND a.partidoCodigo = p.codigo"
            + " AND p.estadioCodigo = e.codigo AND d.facturaNumero IN :facturas ORDER BY d.id";

    @PersistenceContext
    private EntityManager em;

    public void guardar(Factura factura, List<DetalleFactura> detalles) {
        em.persist(factura);
        em.flush();
        detalles.forEach(em::persist);
        em.flush();
    }

    public Factura buscar(String numero) {
        return em.find(Factura.class, numero);
    }

    public boolean reservaFacturada(String reserva) {
        return em.createQuery("SELECT COUNT(f) FROM Factura f WHERE f.reservaId = :reserva AND f.estado <> 'ANULADA'", Long.class)
                .setParameter("reserva", reserva).getSingleResult() > 0;
    }

    public void registrarCredito(String numero, int credito) {
        em.createQuery("UPDATE Factura f SET f.creditoCodigo = :credito WHERE f.numero = :numero")
                .setParameter("credito", credito).setParameter("numero", numero).executeUpdate();
    }

    public void emitir(String numero) {
        if (cambiarEstado(numero, "PENDIENTE", "EMITIDA")) {
            em.createQuery("UPDATE Asiento a SET a.estado = 'VENDIDO' WHERE a.codigo IN"
                    + " (SELECT d.asientoCodigo FROM DetalleFactura d WHERE d.facturaNumero = :numero)")
                    .setParameter("numero", numero).executeUpdate();
        }
    }

    public void marcarPorAnular(String numero) {
        cambiarEstado(numero, "PENDIENTE", "POR_ANULAR");
    }

    public void anular(String numero) {
        if (cambiarEstado(numero, "POR_ANULAR", "ANULADA")) {
            em.createQuery("UPDATE DetalleFactura d SET d.vigente = FALSE WHERE d.facturaNumero = :numero")
                    .setParameter("numero", numero).executeUpdate();
        }
    }

    private boolean cambiarEstado(String numero, String de, String a) {
        return em.createQuery("UPDATE Factura f SET f.estado = :a WHERE f.numero = :numero AND f.estado = :de")
                .setParameter("a", a).setParameter("numero", numero).setParameter("de", de).executeUpdate() == 1;
    }

    public List<String> incompletasAntesDe(LocalDateTime fecha) {
        return em.createQuery("SELECT f.numero FROM Factura f WHERE f.estado IN ('PENDIENTE', 'POR_ANULAR') AND f.fecha < :fecha",
                String.class).setParameter("fecha", fecha).getResultList();
    }

    public FacturaDto consultar(String numero) {
        Factura f = buscar(numero);
        return f == null ? null : FacturaDto.de(f, detalles(List.of(numero)));
    }

    public List<FacturaDto> delCliente(String cedula) {
        List<Factura> facturas = em.createQuery("SELECT f FROM Factura f WHERE f.clienteCedula = :cedula"
                + " AND f.estado IN ('EMITIDA', 'PENDIENTE') ORDER BY f.fecha DESC", Factura.class)
                .setParameter("cedula", cedula).getResultList();
        if (facturas.isEmpty()) {
            return List.of();
        }
        Map<String, List<DetalleDto>> detalles = detalles(facturas.stream().map(Factura::getNumero).toList()).stream()
                .collect(Collectors.groupingBy(DetalleDto::factura));
        return facturas.stream().map(f -> FacturaDto.de(f, detalles.getOrDefault(f.getNumero(), List.of()))).toList();
    }

    private List<DetalleDto> detalles(List<String> facturas) {
        return em.createQuery(DETALLE, DetalleDto.class).setParameter("facturas", facturas).getResultList();
    }

    public long ventasDelPartido(String partido) {
        return em.createQuery("SELECT COUNT(d) FROM DetalleFactura d, Asiento a WHERE d.asientoCodigo = a.codigo"
                + " AND a.partidoCodigo = :partido", Long.class).setParameter("partido", partido).getSingleResult();
    }

    public List<VentaLocalidadDto> resumen(String partido) {
        return em.createQuery("SELECT NEW com.ticketpremium.api.dto.VentaLocalidadDto(l.descripcion, COUNT(d), SUM(d.precioUnitario))"
                + " FROM DetalleFactura d, Factura f, Asiento a, Localidad l WHERE d.facturaNumero = f.numero"
                + " AND d.asientoCodigo = a.codigo AND a.localidadCodigo = l.codigo AND f.estado = 'EMITIDA'"
                + " AND a.partidoCodigo = :partido GROUP BY l.descripcion ORDER BY l.descripcion", VentaLocalidadDto.class)
                .setParameter("partido", partido).getResultList();
    }

    public Optional<OcupacionDto> ocupacion(String asiento) {
        return ocupacion("d.asientoCodigo", asiento);
    }

    public Optional<OcupacionDto> ocupacionPorQr(String codigo) {
        return ocupacion("d.codigoQr", codigo);
    }

    public Optional<String> codigoQr(String factura, String asiento) {
        return em.createQuery("SELECT d.codigoQr FROM DetalleFactura d, Factura f WHERE d.facturaNumero = f.numero"
                + " AND f.estado = 'EMITIDA' AND f.numero = :factura AND d.asientoCodigo = :asiento", String.class)
                .setParameter("factura", factura).setParameter("asiento", asiento).getResultStream().findFirst();
    }

    private Optional<OcupacionDto> ocupacion(String campo, String valor) {
        return em.createQuery("SELECT NEW com.ticketpremium.api.dto.OcupacionDto(d.asientoCodigo, f.numero, c.cedula, c.nombre,"
                + " c.apellido, d.ocupanteCedula, d.ocupanteNombre) FROM DetalleFactura d, Factura f, Cliente c"
                + " WHERE d.facturaNumero = f.numero AND f.clienteCedula = c.cedula AND f.estado = 'EMITIDA'"
                + " AND " + campo + " = :valor", OcupacionDto.class).setParameter("valor", valor).getResultStream().findFirst();
    }
}
