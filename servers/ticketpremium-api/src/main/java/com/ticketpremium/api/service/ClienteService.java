package com.ticketpremium.api.service;

import com.ticketpremium.api.dto.ClienteDto;
import com.ticketpremium.api.dto.SolicitudCliente;
import com.ticketpremium.api.error.ApiException;
import com.ticketpremium.api.model.Cliente;
import com.ticketpremium.api.model.Sesion;
import com.ticketpremium.api.repository.Datos;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import java.util.List;
import org.mindrot.jbcrypt.BCrypt;

@ApplicationScoped
@Transactional
public class ClienteService {

    @Inject
    private Datos datos;

    public List<ClienteDto> listar() {
        return datos.listar(Cliente.class, "apellido").stream().map(ClienteDto::de).toList();
    }

    public ClienteDto consultar(String cedula) {
        return ClienteDto.de(datos.exigir(Cliente.class, cedula));
    }

    public ClienteDto crear(SolicitudCliente solicitud, String rol) {
        if (solicitud.clave == null) {
            throw new ApiException(400, "DATOS_INVALIDOS", "La clave es obligatoria");
        }
        Cliente cliente = new Cliente();
        cliente.setCedula(solicitud.cedula);
        cliente.setRol(rol);
        copiar(solicitud, cliente);
        datos.crear(cliente, solicitud.cedula);
        return ClienteDto.de(cliente);
    }

    public ClienteDto actualizar(String cedula, SolicitudCliente solicitud) {
        Cliente cliente = datos.exigir(Cliente.class, cedula);
        copiar(solicitud, cliente);
        if (solicitud.rol != null) {
            cliente.setRol(solicitud.rol);
        }
        if (solicitud.clave != null) {
            datos.eliminarDonde(Sesion.class, "clienteCedula", cedula);
        }
        return ClienteDto.de(datos.actualizar(cliente));
    }

    public void eliminar(String cedula) {
        datos.eliminar(datos.exigir(Cliente.class, cedula));
    }

    private static void copiar(SolicitudCliente origen, Cliente destino) {
        destino.setNombre(origen.nombre);
        destino.setApellido(origen.apellido);
        destino.setFechaNacimiento(origen.fechaNacimiento.atStartOfDay());
        destino.setGenero(origen.genero);
        destino.setTelefono(origen.telefono);
        destino.setEmail(origen.email == null || origen.email.isBlank() ? null : origen.email);
        if (origen.clave != null) {
            destino.setPasswordHash(BCrypt.hashpw(origen.clave, BCrypt.gensalt(11)));
        }
    }
}
