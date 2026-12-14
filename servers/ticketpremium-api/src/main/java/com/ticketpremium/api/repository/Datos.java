package com.ticketpremium.api.repository;

import com.ticketpremium.api.error.ApiException;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.util.List;

/** Basic operations shared by every table. */
@ApplicationScoped
public class Datos {

    @PersistenceContext
    private EntityManager em;

    public <T> List<T> listar(Class<T> tipo, String orden) {
        return em.createQuery("SELECT e FROM " + tipo.getSimpleName() + " e ORDER BY e." + orden, tipo).getResultList();
    }

    public <T> List<T> listar(Class<T> tipo, String campo, Object valor, String orden) {
        return em.createQuery("SELECT e FROM " + tipo.getSimpleName() + " e WHERE e." + campo + " = :valor ORDER BY e." + orden,
                tipo).setParameter("valor", valor).getResultList();
    }

    public <T> T buscar(Class<T> tipo, String clave) {
        return em.find(tipo, clave);
    }

    public <T> T exigir(Class<T> tipo, String clave) {
        T entidad = em.find(tipo, clave);
        if (entidad == null) {
            throw ApiException.noEncontrado("No existe el registro " + clave);
        }
        return entidad;
    }

    public void crear(Object entidad, String clave) {
        if (em.find(entidad.getClass(), clave) != null) {
            throw ApiException.conflicto("REGISTRO_EXISTENTE", "Ya existe un registro con la clave " + clave);
        }
        em.persist(entidad);
        em.flush();
    }

    public <T> T actualizar(T entidad) {
        T guardada = em.merge(entidad);
        em.flush();
        return guardada;
    }

    public void eliminar(Object entidad) {
        em.remove(entidad);
        em.flush();
    }

    public int eliminarDonde(Class<?> tipo, String campo, Object valor) {
        return em.createQuery("DELETE FROM " + tipo.getSimpleName() + " e WHERE e." + campo + " = :valor")
                .setParameter("valor", valor).executeUpdate();
    }
}
