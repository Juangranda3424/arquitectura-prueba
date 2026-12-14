package com.banco.api.repository;

import com.banco.api.dto.CuotaDto;
import com.banco.api.model.Cliente;
import com.banco.api.model.Credito;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import jakarta.persistence.PersistenceContext;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@ApplicationScoped
public class CreditoRepository {

    private static final String DEL_CLIENTE = " FROM Movimiento m, Cuenta c WHERE m.cuentaNumero = c.numero"
            + " AND c.clienteId = :cliente AND m.tipo = :tipo AND m.fecha >= :desde";

    @PersistenceContext
    private EntityManager em;

    public Optional<Cliente> cliente(String cedula) {
        return em.createQuery("SELECT c FROM Cliente c WHERE c.cedula = :cedula", Cliente.class)
                .setParameter("cedula", cedula).getResultStream().findFirst();
    }

    /** Credit requests of the same customer run one at a time. */
    public void bloquear(Cliente cliente) {
        em.lock(cliente, LockModeType.PESSIMISTIC_WRITE);
    }

    public boolean tieneDepositoDesde(String cliente, LocalDateTime desde) {
        return em.createQuery("SELECT COUNT(m)" + DEL_CLIENTE, Long.class).setParameter("cliente", cliente)
                .setParameter("tipo", "DEPOSITO").setParameter("desde", desde).getSingleResult() > 0;
    }

    public BigDecimal promedio(String cliente, String tipo, LocalDateTime desde) {
        List<BigDecimal> montos = em.createQuery("SELECT m.monto" + DEL_CLIENTE, BigDecimal.class)
                .setParameter("cliente", cliente).setParameter("tipo", tipo).setParameter("desde", desde).getResultList();
        return montos.isEmpty() ? BigDecimal.ZERO : montos.stream().reduce(BigDecimal.ZERO, BigDecimal::add)
                .divide(BigDecimal.valueOf(montos.size()), java.math.MathContext.DECIMAL64);
    }

    public boolean tieneCreditoActivo(String cliente) {
        return em.createQuery("SELECT COUNT(c) FROM Credito c WHERE c.clienteId = :cliente AND c.estado = 'ACTIVO'", Long.class)
                .setParameter("cliente", cliente).getSingleResult() > 0;
    }

    public Optional<Credito> porReferencia(String referencia) {
        return em.createQuery("SELECT c FROM Credito c WHERE c.referencia = :referencia", Credito.class)
                .setParameter("referencia", referencia).getResultStream().findFirst();
    }

    public Credito buscar(int codigo) {
        return em.find(Credito.class, codigo);
    }

    public void guardar(Object entidad) {
        em.persist(entidad);
        em.flush();
    }

    public List<CuotaDto> cuotas(int credito) {
        return em.createQuery("SELECT NEW com.banco.api.dto.CuotaDto(c.numero, c.valorCuota, c.interesPagado,"
                + " c.capitalPagado, c.saldo, c.fechaPago) FROM CuotaCredito c WHERE c.creditoCodigo = :credito"
                + " ORDER BY c.numero", CuotaDto.class).setParameter("credito", credito).getResultList();
    }
}
