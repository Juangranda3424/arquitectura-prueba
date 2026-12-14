package com.fifa.api.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;

@Entity
@Table(name = "LocalidadesPartido")
public class Localidad {

    @Id
    @Column(name = "Codigo")
    private String codigo;

    @Column(name = "Descripcion")
    private String descripcion;

    @Column(name = "PartidoCodigo")
    private String partidoCodigo;

    @Column(name = "Capacidad")
    private int capacidad;

    @Column(name = "PrecioBase")
    private BigDecimal precioBase;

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

    public String getPartidoCodigo() {
        return partidoCodigo;
    }

    public void setPartidoCodigo(String partidoCodigo) {
        this.partidoCodigo = partidoCodigo;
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
}
