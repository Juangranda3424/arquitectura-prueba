package com.ticketpremium.api.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

@Entity
@Table(name = "Paises")
public class Pais {

    @Id
    @Column(name = "Codigo")
    @NotNull
    @Pattern(regexp = "[A-Z0-9-]{2,10}")
    private String codigo;

    @Column(name = "Nombre")
    @NotBlank
    @Size(max = 100)
    private String nombre;

    @Column(name = "Continente")
    @Size(max = 50)
    private String continente;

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

    public String getContinente() {
        return continente;
    }

    public void setContinente(String continente) {
        this.continente = continente;
    }
}
