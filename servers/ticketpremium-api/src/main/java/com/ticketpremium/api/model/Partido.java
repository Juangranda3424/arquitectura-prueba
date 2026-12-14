package com.ticketpremium.api.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDateTime;

@Entity
@Table(name = "Partidos")
public class Partido {

    @Id
    @Column(name = "Codigo")
    private String codigo;

    @Column(name = "EquipoLocal")
    private String equipoLocal;

    @Column(name = "EquipoVisitante")
    private String equipoVisitante;

    @Column(name = "FechaHora")
    private LocalDateTime fechaHora;

    @Column(name = "EstadioCodigo")
    private String estadioCodigo;

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }

    public String getEquipoLocal() {
        return equipoLocal;
    }

    public void setEquipoLocal(String equipoLocal) {
        this.equipoLocal = equipoLocal;
    }

    public String getEquipoVisitante() {
        return equipoVisitante;
    }

    public void setEquipoVisitante(String equipoVisitante) {
        this.equipoVisitante = equipoVisitante;
    }

    public LocalDateTime getFechaHora() {
        return fechaHora;
    }

    public void setFechaHora(LocalDateTime fechaHora) {
        this.fechaHora = fechaHora;
    }

    public String getEstadioCodigo() {
        return estadioCodigo;
    }

    public void setEstadioCodigo(String estadioCodigo) {
        this.estadioCodigo = estadioCodigo;
    }
}
