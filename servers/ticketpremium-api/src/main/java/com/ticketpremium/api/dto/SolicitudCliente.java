package com.ticketpremium.api.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

public class SolicitudCliente {

    @NotNull
    @Pattern(regexp = "\\d{10}", message = "debe tener 10 dígitos")
    public String cedula;
    @NotBlank
    @Size(max = 100)
    public String nombre;
    @NotBlank
    @Size(max = 100)
    public String apellido;
    @NotNull
    @Past
    public LocalDate fechaNacimiento;
    @Pattern(regexp = "MASCULINO|FEMENINO|OTRO")
    public String genero;
    @Size(max = 20)
    public String telefono;
    @Email
    @Size(max = 200)
    public String email;
    /** Required when the customer is created; BCrypt uses at most 72 bytes. */
    @Size(min = 8, max = 72)
    public String clave;
    /** Ignored in the public registration. */
    @Pattern(regexp = "ADMIN|CLIENTE")
    public String rol;
}
