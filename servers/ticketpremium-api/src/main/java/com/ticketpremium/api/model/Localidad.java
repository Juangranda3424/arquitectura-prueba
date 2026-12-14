package com.ticketpremium.api.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

@Entity
@Table(name = "Localidades")
public class Localidad {

    @Id
    @Column(name = "Codigo")
    @NotNull
    @Pattern(regexp = "[A-Z0-9-]{2,10}")
    private String codigo;

    @Column(name = "Descripcion")
    @NotBlank
    @Size(max = 100)
    private String descripcion;

    @Column(name = "Capacidad")
    @Min(1)
    private int capacidad;

    @Column(name = "PrecioBase")
    @NotNull
    @DecimalMin("0.01")
    @Digits(integer = 16, fraction = 2)
    private BigDecimal precioBase;

    @Column(name = "EstadioCodigo")
    @NotBlank
    @Size(max = 10)
    private String estadioCodigo;

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public int getCapacidad() {
        return capacidad;
    }

    public void setCapacidad(int capacidad) {
        this.capacidad = capacidad;
    }

    public BigDecimal getPrecioBase() {
        return precioBase;
    }

    public void setPrecioBase(BigDecimal precioBase) {
        this.precioBase = precioBase;
    }

    public String getEstadioCodigo() {
        return estadioCodigo;
    }

    public void setEstadioCodigo(String estadioCodigo) {
        this.estadioCodigo = estadioCodigo;
    }
}
