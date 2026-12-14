package com.ticketpremium.api.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

@Entity
@Table(name = "Estadios")
public class Estadio {

    @Id
    @Column(name = "Codigo")
    @NotNull
    @Pattern(regexp = "[A-Z0-9-]{2,10}")
    private String codigo;

    @Column(name = "Nombre")
    @NotBlank
    @Size(max = 100)
    private String nombre;

    @Column(name = "Ciudad")
    @Size(max = 100)
    private String ciudad;

    @Column(name = "CapacidadTotal")
    @Min(1)
    private int capacidadTotal;

    @Column(name = "PaisCodigo")
    @NotBlank
    @Size(max = 10)
    private String paisCodigo;

    @DecimalMin("-90")
    @DecimalMax("90")
    @Column(name = "Latitud")
    private BigDecimal latitud;

    @DecimalMin("-180")
    @DecimalMax("180")
    @Column(name = "Longitud")
    private BigDecimal longitud;

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getCiudad() {
        return ciudad;
    }

    public void setCiudad(String ciudad) {
        this.ciudad = ciudad;
    }

    public int getCapacidadTotal() {
        return capacidadTotal;
    }

    public void setCapacidadTotal(int capacidadTotal) {
        this.capacidadTotal = capacidadTotal;
    }

    public String getPaisCodigo() {
        return paisCodigo;
    }

    public void setPaisCodigo(String paisCodigo) {
        this.paisCodigo = paisCodigo;
    }

    public BigDecimal getLatitud() {
        return latitud;
    }

    public void setLatitud(BigDecimal latitud) {
        this.latitud = latitud;
    }

    public BigDecimal getLongitud() {
        return longitud;
    }

    public void setLongitud(BigDecimal longitud) {
        this.longitud = longitud;
    }
}
