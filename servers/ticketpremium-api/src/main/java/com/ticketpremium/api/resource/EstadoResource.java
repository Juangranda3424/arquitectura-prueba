package com.ticketpremium.api.resource;

import jakarta.enterprise.context.RequestScoped;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

/** Health check: answers only when the database is reachable. */
@Path("/estado")
@RequestScoped
@Produces(MediaType.APPLICATION_JSON)
public class EstadoResource {

    public record Estado(String sistema, String estado) {
    }

    @PersistenceContext
    private EntityManager em;

    @GET
    public Estado consultar() {
        em.createNativeQuery("SELECT 1").getSingleResult();
        return new Estado("ticketpremium-api", "OK");
    }
}
