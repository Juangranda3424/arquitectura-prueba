package com.ticketpremium.api.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/** Estado is PENDIENTE, EMITIDA, POR_ANULAR or ANULADA. */
@Entity
@Table(name = "Facturas")
public class Factura {

    @Id
    @Column(name = "Numero")
    private String numero;

    @Column(name = "Fecha")
    private LocalDateTime fecha;

    @Column(name = "Subtotal")
    private BigDecimal subtotal;

    @Column(name = "Descuento")
    private BigDecimal descuento;

    @Column(name = "Iva")
    private BigDecimal iva;

    @Column(name = "Total")
    private BigDecimal total;

    @Column(name = "MetodoPago")
    private String metodoPago;

    @Column(name = "ClienteCedula")
    private String clienteCedula;

    @Column(name = "Estado")
    private String estado;

    @Column(name = "ReservaId")
    private String reservaId;

    @Column(name = "PlazoMeses")
    private Integer plazoMeses;

    @Column(name = "CreditoCodigo")
    private Integer creditoCodigo;

    public String getNumero() {
        return numero;
    }

    public void setNumero(String numero) {
        this.numero = numero;
    }

    public LocalDateTime getFecha() {
        return fecha;
    }

    public void setFecha(LocalDateTime fecha) {
        this.fecha = fecha;
    }

    public BigDecimal getSubtotal() {
        return subtotal;
    }

    public void setSubtotal(BigDecimal subtotal) {
        this.subtotal = subtotal;
    }

    public BigDecimal getDescuento() {
        return descuento;
    }

    public void setDescuento(BigDecimal descuento) {
        this.descuento = descuento;
    }

    public BigDecimal getIva() {
        return iva;
    }

    public void setIva(BigDecimal iva) {
        this.iva = iva;
    }

    public BigDecimal getTotal() {
        return total;
    }

    public void setTotal(BigDecimal total) {
        this.total = total;
    }

    public String getMetodoPago() {
        return metodoPago;
    }

    public void setMetodoPago(String metodoPago) {
        this.metodoPago = metodoPago;
    }

    public String getClienteCedula() {
        return clienteCedula;
    }

    public void setClienteCedula(String clienteCedula) {
        this.clienteCedula = clienteCedula;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public String getReservaId() {
        return reservaId;
    }

    public void setReservaId(String reservaId) {
        this.reservaId = reservaId;
    }

    public Integer getPlazoMeses() {
        return plazoMeses;
    }

    public void setPlazoMeses(Integer plazoMeses) {
        this.plazoMeses = plazoMeses;
    }

    public Integer getCreditoCodigo() {
        return creditoCodigo;
    }

    public void setCreditoCodigo(Integer creditoCodigo) {
        this.creditoCodigo = creditoCodigo;
    }
}
