package com.ticketpremium.api.dto;

import com.ticketpremium.api.model.Cliente;
import java.time.LocalDate;

/** Never carries the password hash. */
public record ClienteDto(String cedula, String nombre, String apellido, LocalDate fechaNacimiento, String genero,
        String telefono, String email, String rol) {

    public static ClienteDto de(Cliente c) {
        return new ClienteDto(c.getCedula(), c.getNombre(), c.getApellido(), c.getFechaNacimiento().toLocalDate(),
                c.getGenero(), c.getTelefono(), c.getEmail(), c.getRol());
    }
}
