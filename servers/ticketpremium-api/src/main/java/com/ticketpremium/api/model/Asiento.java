package com.ticketpremium.api.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** Local copy used by invoices; FIFA owns the live state. */
@Entity
@Table(name = "Asientos")
public class Asiento {

    @Id
    @Column(name = "Codigo")
    private String codigo;

    @Column(name = "Fila")
    private String fila;

    @Column(name = "Numero")
    private int numero;

    @Column(name = "Estado")
    private String estado;

    @Column(name = "LocalidadCodigo")
    private String localidadCodigo;

    @Column(name = "PartidoCodigo")
    private String partidoCodigo;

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

    public String getLocalidadCodigo() {
        return localidadCodigo;
    }

    public void setLocalidadCodigo(String localidadCodigo) {
        this.localidadCodigo = localidadCodigo;
    }

    public String getPartidoCodigo() {
        return partidoCodigo;
    }

    public void setPartidoCodigo(String partidoCodigo) {
        this.partidoCodigo = partidoCodigo;
    }
}
