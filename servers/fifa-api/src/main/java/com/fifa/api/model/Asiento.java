package com.fifa.api.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDateTime;

/** Estado is LIBRE, RESERVADO or VENDIDO. */
@Entity
@Table(name = "Asientos")
public class Asiento {

    @Id
    @Column(name = "CodigoAsiento")
    private String codigo;

    @Column(name = "Fila")
    private String fila;

    @Column(name = "Numero")
    private int numero;

    @Column(name = "Estado")
    private String estado;

    @Column(name = "TimestampReserva")
    private LocalDateTime reservadoEn;

    @Column(name = "LocalidadPartidoCodigo")
    private String localidadCodigo;

    @Column(name = "ReservaId")
    private String reservaId;

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }

    public String getFila() {
        return fila;
    }

    public void setFila(String fila) {
        this.fila = fila;
    }

    public int getNumero() {
        return numero;
    }

    public void setNumero(int numero) {
        this.numero = numero;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public LocalDateTime getReservadoEn() {
        return reservadoEn;
    }

    public void setReservadoEn(LocalDateTime reservadoEn) {
        this.reservadoEn = reservadoEn;
    }

    public String getLocalidadCodigo() {
        return localidadCodigo;
    }

    public void setLocalidadCodigo(String localidadCodigo) {
        this.localidadCodigo = localidadCodigo;
    }

    public String getReservaId() {
        return reservaId;
    }

    public void setReservaId(String reservaId) {
        this.reservaId = reservaId;
    }
}
