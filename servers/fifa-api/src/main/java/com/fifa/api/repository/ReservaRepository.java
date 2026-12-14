package com.fifa.api.repository;

import com.fifa.api.dto.AsientoDto;
import com.fifa.api.model.Reserva;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import jakarta.persistence.PersistenceContext;
import java.time.LocalDateTime;
import java.util.List;

@ApplicationScoped
public class ReservaRepository {

    @PersistenceContext
    private EntityManager em;

    public Reserva buscar(String id) {
        return em.find(Reserva.class, id);
    }

    public Reserva bloquear(String id) {
        return em.find(Reserva.class, id, LockModeType.PESSIMISTIC_WRITE);
    }

    public void guardar(Reserva reserva) {
        em.persist(reserva);
        em.flush();
    }

    public long contarDesde(List<String> asientos, LocalDateTime fecha) {
        return em.createQuery("SELECT COUNT(a) FROM Asiento a, Localidad l, Partido p WHERE a.localidadCodigo = l.codigo"
                + " AND l.partidoCodigo = p.codigo AND p.fechaHora >= :fecha AND a.codigo IN :asientos", Long.class)
                .setParameter("fecha", fecha).setParameter("asientos", asientos).getSingleResult();
    }

    /** The state check and the change are one statement, so two buyers cannot take the same seat. */
    public int tomar(String reserva, List<String> asientos, LocalDateTime ahora, LocalDateTime limite) {
        return em.createQuery("UPDATE Asiento a SET a.estado = 'RESERVADO', a.reservadoEn = :ahora, a.reservaId = :reserva"
                + " WHERE a.codigo IN :asientos AND " + PartidoRepository.VENDIBLE)
                .setParameter("ahora", ahora).setParameter("reserva", reserva)
                .setParameter("asientos", asientos).setParameter("limite", limite).executeUpdate();
    }

    public int vender(String reserva) {
        return em.createQuery("UPDATE Asiento a SET a.estado = 'VENDIDO' WHERE a.reservaId = :reserva AND a.estado = 'RESERVADO'")
                .setParameter("reserva", reserva).executeUpdate();
    }

    public int liberar(String reserva) {
        return em.createQuery("UPDATE Asiento a SET a.estado = 'LIBRE', a.reservadoEn = NULL, a.reservaId = NULL"
                + " WHERE a.reservaId = :reserva AND a.estado = 'RESERVADO'")
                .setParameter("reserva", reserva).executeUpdate();
    }

    public List<AsientoDto> asientos(String reserva) {
        return em.createQuery("SELECT NEW com.fifa.api.dto.AsientoDto(a.codigo, a.fila, a.numero, a.estado, l.codigo,"
                + " l.descripcion, l.precioBase, l.partidoCodigo) FROM Localidad l, Asiento a"
                + " WHERE a.localidadCodigo = l.codigo AND a.reservaId = :reserva ORDER BY a.codigo", AsientoDto.class)
                .setParameter("reserva", reserva).getResultList();
    }
}
