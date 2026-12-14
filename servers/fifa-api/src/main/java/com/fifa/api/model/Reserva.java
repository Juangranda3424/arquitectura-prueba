package com.fifa.api.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDateTime;

/** Estado is ACTIVA, CONFIRMADA or LIBERADA. */
@Entity
@Table(name = "Reservas")
public class Reserva {

    @Id
    @Column(name = "Id")
    private String id;

    @Column(name = "Estado")
    private String estado;

    @Column(name = "Cantidad")
    private int cantidad;

    @Column(name = "CreadaEn")
    private LocalDateTime creadaEn;

    @Column(name = "ExpiraEn")
    private LocalDateTime expiraEn;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public int getCantidad() {
        return cantidad;
    }

    public void setCantidad(int cantidad) {
        this.cantidad = cantidad;
    }

    public LocalDateTime getCreadaEn() {
        return creadaEn;
    }

    public void setCreadaEn(LocalDateTime creadaEn) {
        this.creadaEn = creadaEn;
    }

    public LocalDateTime getExpiraEn() {
        return expiraEn;
    }

    public void setExpiraEn(LocalDateTime expiraEn) {
        this.expiraEn = expiraEn;
    }
}
