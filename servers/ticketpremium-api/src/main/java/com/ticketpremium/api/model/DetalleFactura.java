package com.ticketpremium.api.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;

@Entity
@Table(name = "DetallesFactura")
public class DetalleFactura {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "Id")
    private Integer id;

    @Column(name = "FacturaNumero")
    private String facturaNumero;

    @Column(name = "AsientoCodigo")
    private String asientoCodigo;

    @Column(name = "PrecioUnitario")
    private BigDecimal precioUnitario;

    @Column(name = "OcupanteCedula")
    private String ocupanteCedula;

    @Column(name = "OcupanteNombre")
    private String ocupanteNombre;

    @Column(name = "Vigente")
    private boolean vigente;

    @Column(name = "CodigoQr")
    private String codigoQr;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getFacturaNumero() {
        return facturaNumero;
    }

    public void setFacturaNumero(String facturaNumero) {
        this.facturaNumero = facturaNumero;
    }

    public String getAsientoCodigo() {
        return asientoCodigo;
    }

    public void setAsientoCodigo(String asientoCodigo) {
        this.asientoCodigo = asientoCodigo;
    }

    public BigDecimal getPrecioUnitario() {
        return precioUnitario;
    }

    public void setPrecioUnitario(BigDecimal precioUnitario) {
        this.precioUnitario = precioUnitario;
    }

    public String getOcupanteCedula() {
        return ocupanteCedula;
    }

    public void setOcupanteCedula(String ocupanteCedula) {
        this.ocupanteCedula = ocupanteCedula;
    }

    public String getOcupanteNombre() {
        return ocupanteNombre;
    }

    public void setOcupanteNombre(String ocupanteNombre) {
        this.ocupanteNombre = ocupanteNombre;
    }

    public boolean isVigente() {
        return vigente;
    }

    public void setVigente(boolean vigente) {
        this.vigente = vigente;
    }

    public String getCodigoQr() {
        return codigoQr;
    }

    public void setCodigoQr(String codigoQr) {
        this.codigoQr = codigoQr;
    }
}
