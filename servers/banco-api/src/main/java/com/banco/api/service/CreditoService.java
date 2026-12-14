package com.banco.api.service;

import com.banco.api.dto.CreditoDto;
import com.banco.api.dto.CuotaDto;
import com.banco.api.dto.ElegibilidadDto;
import com.banco.api.dto.MontoMaximoDto;
import com.banco.api.dto.SolicitudCredito;
import com.banco.api.error.ApiException;
import com.banco.api.model.Cliente;
import com.banco.api.model.Credito;
import com.banco.api.model.CuotaCredito;
import com.banco.api.repository.CreditoRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@ApplicationScoped
@Transactional
public class CreditoService {

    private static final BigDecimal TASA_ANUAL = new BigDecimal("16.50");
    /** The brief says 35% in the text and 30% in the formula; the formula is the default. */
    private static final BigDecimal PORCENTAJE =
            new BigDecimal(Optional.ofNullable(System.getenv("CREDITO_PORCENTAJE")).orElse("30"));

    @Inject
    private CreditoRepository creditos;

    public ElegibilidadDto elegibilidad(String cedula) {
        List<String> motivos = motivos(exigir(cedula));
        return new ElegibilidadDto(cedula, motivos.isEmpty(), motivos);
    }

    public MontoMaximoDto montoMaximo(String cedula) {
        String cliente = exigir(cedula).getId();
        LocalDateTime desde = LocalDateTime.now().minusMonths(3);
        BigDecimal depositos = creditos.promedio(cliente, "DEPOSITO", desde);
        BigDecimal retiros = creditos.promedio(cliente, "RETIRO", desde);
        return new MontoMaximoDto(cedula, depositos.setScale(2, RoundingMode.HALF_UP),
                retiros.setScale(2, RoundingMode.HALF_UP), ReglasCredito.montoMaximo(depositos, retiros, PORCENTAJE));
    }

    public CreditoDto solicitar(SolicitudCredito solicitud) {
        Cliente cliente = exigir(solicitud.cedula);
        creditos.bloquear(cliente);
        Optional<Credito> previo = creditos.porReferencia(solicitud.referencia);
        if (previo.isPresent()) {
            return repetida(previo.get(), cliente, solicitud);
        }
        List<String> motivos = new ArrayList<>(motivos(cliente));
        BigDecimal maximo = montoMaximo(solicitud.cedula).montoMaximo();
        if (solicitud.monto.compareTo(maximo) > 0) {
            motivos.add("El valor supera el monto máximo autorizado de " + maximo);
        }
        if (!motivos.isEmpty()) {
            throw new ApiException(422, "CREDITO_RECHAZADO", "El crédito no fue aprobado", motivos);
        }
        return CreditoDto.de(otorgar(cliente, solicitud));
    }

    private static CreditoDto repetida(Credito previo, Cliente cliente, SolicitudCredito solicitud) {
        boolean igual = previo.getEstado().equals("ACTIVO") && previo.getClienteId().equals(cliente.getId())
                && previo.getMonto().compareTo(solicitud.monto) == 0 && previo.getPlazoMeses() == solicitud.plazoMeses;
        if (!igual) {
            throw ApiException.conflicto("REFERENCIA_USADA", "La referencia ya pertenece a otro crédito");
        }
        return CreditoDto.de(previo);
    }

    private Credito otorgar(Cliente cliente, SolicitudCredito solicitud) {
        LocalDateTime ahora = LocalDateTime.now();
        Credito credito = new Credito();
        credito.setClienteId(cliente.getId());
        credito.setMonto(solicitud.monto);
        credito.setPlazoMeses(solicitud.plazoMeses);
        credito.setTasaAnual(TASA_ANUAL);
        credito.setFechaAprobacion(ahora);
        credito.setEstado("ACTIVO");
        credito.setReferencia(solicitud.referencia);
        creditos.guardar(credito);
        for (Cuota c : Amortizacion.calcular(solicitud.monto, solicitud.plazoMeses, TASA_ANUAL)) {
            CuotaCredito cuota = new CuotaCredito();
            cuota.setCreditoCodigo(credito.getCodigo());
            cuota.setNumero(c.numero());
            cuota.setValorCuota(c.valor());
            cuota.setInteresPagado(c.interes());
            cuota.setCapitalPagado(c.capital());
            cuota.setSaldo(c.saldo());
            cuota.setFechaPago(ahora.plusMonths(c.numero()));
            creditos.guardar(cuota);
        }
        return credito;
    }

    public List<CuotaDto> amortizacion(int codigo) {
        if (creditos.buscar(codigo) == null) {
            throw ApiException.noEncontrado("No existe el crédito " + codigo);
        }
        return creditos.cuotas(codigo);
    }

    /** Safe to repeat, and to call for a reference that never became a credit. */
    public void anular(String referencia) {
        creditos.porReferencia(referencia).ifPresent(c -> c.setEstado("ANULADO"));
    }

    private List<String> motivos(Cliente c) {
        return ReglasCredito.motivosDeRechazo(c.getEstado().equals("ACTIVO"), c.getGenero(),
                c.getFechaNacimiento().toLocalDate(), creditos.tieneDepositoDesde(c.getId(), LocalDateTime.now().minusMonths(1)),
                creditos.tieneCreditoActivo(c.getId()), LocalDate.now());
    }

    private Cliente exigir(String cedula) {
        return creditos.cliente(cedula).orElseThrow(() -> ApiException.noEncontrado("La persona no es cliente del banco"));
    }
}
