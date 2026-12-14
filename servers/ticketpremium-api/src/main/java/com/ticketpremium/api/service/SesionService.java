package com.ticketpremium.api.service;

import com.ticketpremium.api.dto.ClienteDto;
import com.ticketpremium.api.dto.SesionDto;
import com.ticketpremium.api.error.ApiException;
import com.ticketpremium.api.model.Cliente;
import com.ticketpremium.api.model.Sesion;
import com.ticketpremium.api.repository.Datos;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.HexFormat;
import java.util.Optional;
import org.mindrot.jbcrypt.BCrypt;

/** Opaque session tokens. Only their hash is stored. */
@ApplicationScoped
@Transactional
public class SesionService {

    private static final int HORAS = 8;
    private static final SecureRandom AZAR = new SecureRandom();
    /** Checked when the user does not exist, so both failures take the same time. */
    private static final String HASH_FALSO = BCrypt.hashpw("-", BCrypt.gensalt(11));

    @Inject
    private Datos datos;

    public SesionDto iniciar(String usuario, String clave) {
        Cliente cliente = Optional.ofNullable(datos.buscar(Cliente.class, usuario))
                .or(() -> datos.listar(Cliente.class, "email", usuario, "cedula").stream().findFirst()).orElse(null);
        boolean valida = BCrypt.checkpw(clave, cliente == null ? HASH_FALSO : cliente.getPasswordHash());
        if (cliente == null || !valida) {
            throw new ApiException(401, "CREDENCIALES_INVALIDAS", "Usuario o clave incorrectos");
        }
        byte[] aleatorio = new byte[32];
        AZAR.nextBytes(aleatorio);
        String token = Base64.getUrlEncoder().withoutPadding().encodeToString(aleatorio);
        Sesion sesion = new Sesion();
        sesion.setTokenHash(hash(token));
        sesion.setClienteCedula(cliente.getCedula());
        sesion.setExpiraEn(LocalDateTime.now().plusHours(HORAS));
        datos.crear(sesion, sesion.getTokenHash());
        return new SesionDto(token, sesion.getExpiraEn(), ClienteDto.de(cliente));
    }

    public Optional<Cliente> cliente(String token) {
        return Optional.ofNullable(datos.buscar(Sesion.class, hash(token)))
                .filter(s -> s.getExpiraEn().isAfter(LocalDateTime.now()))
                .map(s -> datos.buscar(Cliente.class, s.getClienteCedula()));
    }

    public void cerrar(String token) {
        datos.eliminarDonde(Sesion.class, "tokenHash", hash(token));
    }

    private static String hash(String token) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(token.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}
