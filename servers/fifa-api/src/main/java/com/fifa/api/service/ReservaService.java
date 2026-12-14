package com.fifa.api.service;

import com.fifa.api.dto.ReservaDto;
import com.fifa.api.error.ApiException;
import com.fifa.api.model.Reserva;
import com.fifa.api.repository.ReservaRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@ApplicationScoped
@Transactional
public class ReservaService {

    @Inject
    private ReservaRepository reservas;
    @Inject
    private Calendario calendario;

    /** Takes every requested seat or none of them. */
    public ReservaDto reservar(List<String> solicitados) {
        List<String> asientos = solicitados.stream().distinct().sorted().toList();
        if (reservas.contarDesde(asientos, calendario.hoy()) != asientos.size()) {
            throw ApiException.noEncontrado("Algún asiento no existe o su partido ya se jugó");
        }
        LocalDateTime ahora = calendario.ahora();
        Reserva reserva = new Reserva();
        reserva.setId(UUID.randomUUID().toString());
        reserva.setEstado("ACTIVA");
        reserva.setCantidad(asientos.size());
        reserva.setCreadaEn(ahora);
        reserva.setExpiraEn(ahora.plusMinutes(Calendario.MINUTOS_RESERVA));
        reservas.guardar(reserva);
        if (reservas.tomar(reserva.getId(), asientos, ahora, calendario.limiteReserva()) != asientos.size()) {
            throw ApiException.conflicto("ASIENTO_OCUPADO", "Alguno de los asientos ya no está disponible");
        }
        return dto(reserva);
    }

    public ReservaDto consultar(String id) {
        return dto(exigir(reservas.buscar(id)));
    }

    /** Sells the seats, which lowers the availability for good. Repeating the call has no further effect. */
    public ReservaDto confirmar(String id) {
        Reserva reserva = exigir(reservas.bloquear(id));
        if (reserva.getEstado().equals("ACTIVA")) {
            // An expired reservation is still honoured while nobody else has taken its seats.
            if (reservas.vender(id) != reserva.getCantidad()) {
                throw ApiException.conflicto("RESERVA_EXPIRADA", "La reserva expiró y sus asientos ya no están disponibles");
            }
            reserva.setEstado("CONFIRMADA");
        } else if (reserva.getEstado().equals("LIBERADA")) {
            throw ApiException.conflicto("RESERVA_LIBERADA", "La reserva ya fue liberada");
        }
        return dto(reserva);
    }

    public void liberar(String id) {
        Reserva reserva = exigir(reservas.bloquear(id));
        if (reserva.getEstado().equals("CONFIRMADA")) {
            throw ApiException.conflicto("RESERVA_CONFIRMADA", "Los asientos de la reserva ya fueron vendidos");
        }
        reservas.liberar(id);
        reserva.setEstado("LIBERADA");
    }

    private ReservaDto dto(Reserva r) {
        boolean vencida = r.getEstado().equals("ACTIVA") && r.getExpiraEn().isBefore(calendario.ahora());
        return new ReservaDto(r.getId(), vencida ? "EXPIRADA" : r.getEstado(), r.getExpiraEn(), reservas.asientos(r.getId()));
    }

    private static Reserva exigir(Reserva reserva) {
        if (reserva == null) {
            throw ApiException.noEncontrado("No existe la reserva");
        }
        return reserva;
    }
}
