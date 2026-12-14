package com.ticketpremium.api.service;

import com.ticketpremium.api.error.ApiException;
import com.ticketpremium.api.repository.FacturaRepository;
import jakarta.ejb.Schedule;
import jakarta.ejb.Singleton;
import jakarta.ejb.TransactionAttribute;
import jakarta.ejb.TransactionAttributeType;
import jakarta.inject.Inject;
import java.time.LocalDateTime;
import java.util.logging.Level;
import java.util.logging.Logger;

/** Finishes the sales that were interrupted because FIFA or the bank did not answer. */
@Singleton
@TransactionAttribute(TransactionAttributeType.NOT_SUPPORTED)
public class ReintentoVentas {

    private static final Logger LOG = Logger.getLogger(ReintentoVentas.class.getName());

    @Inject
    private FacturaRepository facturas;
    @Inject
    private CompraService compras;

    @Schedule(hour = "*", minute = "*", second = "*/30", persistent = false)
    public void reintentar() {
        // One minute is longer than any request in progress.
        for (String numero : facturas.incompletasAntesDe(LocalDateTime.now().minusMinutes(1))) {
            try {
                compras.completar(numero);
            } catch (ApiException e) {
                LOG.log(Level.INFO, "Invoice {0} was voided: {1}", new Object[] {numero, e.getMessage()});
            } catch (RuntimeException e) {
                LOG.log(Level.SEVERE, "Could not finish invoice " + numero, e);
            }
        }
    }
}
