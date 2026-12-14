package com.fifa.api.repository;

import com.fifa.api.dto.AsientoDto;
import com.fifa.api.dto.LocalidadDto;
import com.fifa.api.model.Partido;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.time.LocalDateTime;
import java.util.List;

@ApplicationScoped
public class PartidoRepository {

    /** A seat can be sold when it is free or its reservation has expired. */
    static final String VENDIBLE = "(a.estado = 'LIBRE' OR (a.estado = 'RESERVADO' AND a.reservadoEn < :limite))";

    @PersistenceContext
    private EntityManager em;

    public Partido buscar(String codigo) {
        return em.find(Partido.class, codigo);
    }

    public List<Partido> desde(LocalDateTime fecha) {
        return em.createQuery("SELECT p FROM Partido p WHERE p.fechaHora >= :fecha ORDER BY p.fechaHora, p.codigo",
                Partido.class).setParameter("fecha", fecha).getResultList();
    }

    public List<LocalidadDto> localidadesDisponibles(String partido, LocalDateTime limite) {
        return em.createQuery("SELECT NEW com.fifa.api.dto.LocalidadDto(l.codigo, l.descripcion, l.precioBase, COUNT(a))"
                + " FROM Localidad l, Asiento a WHERE a.localidadCodigo = l.codigo AND l.partidoCodigo = :partido AND "
                + VENDIBLE + " GROUP BY l.codigo, l.descripcion, l.precioBase ORDER BY l.codigo", LocalidadDto.class)
                .setParameter("partido", partido).setParameter("limite", limite).getResultList();
    }

    /** Expired reservations are reported as LIBRE. */
    public List<AsientoDto> asientos(String partido, LocalDateTime limite) {
        return em.createQuery("SELECT NEW com.fifa.api.dto.AsientoDto(a.codigo, a.fila, a.numero, CASE WHEN " + VENDIBLE
                + " THEN 'LIBRE' ELSE a.estado END, l.codigo, l.descripcion, l.precioBase, l.partidoCodigo)"
                + " FROM Localidad l, Asiento a WHERE a.localidadCodigo = l.codigo AND l.partidoCodigo = :partido"
                + " ORDER BY l.codigo, a.fila, a.numero", AsientoDto.class)
                .setParameter("partido", partido).setParameter("limite", limite).getResultList();
    }

    public long asientosOcupados(String partido, LocalDateTime limite) {
        return em.createQuery("SELECT COUNT(a) FROM Localidad l, Asiento a WHERE a.localidadCodigo = l.codigo"
                + " AND l.partidoCodigo = :partido AND NOT " + VENDIBLE, Long.class)
                .setParameter("partido", partido).setParameter("limite", limite).getSingleResult();
    }

    public void guardar(Object entidad) {
        em.persist(entidad);
    }

    /** Writes a parent row before its children are saved; JPA does not know about the foreign keys. */
    public void sincronizar() {
        em.flush();
    }

    public void eliminar(Partido partido) {
        em.remove(partido); // localities and seats go with it (ON DELETE CASCADE)
    }
}
