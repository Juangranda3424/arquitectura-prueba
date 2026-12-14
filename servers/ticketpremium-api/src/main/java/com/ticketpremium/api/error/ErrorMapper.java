package com.ticketpremium.api.error;

import jakarta.json.JsonException;
import jakarta.json.bind.JsonbException;
import jakarta.validation.ConstraintViolationException;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import java.sql.SQLException;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/** Turns every failure into the common JSON error body. */
@Provider
public class ErrorMapper implements ExceptionMapper<Throwable> {

    private static final Logger LOG = Logger.getLogger(ErrorMapper.class.getName());

    @Override
    public Response toResponse(Throwable error) {
        for (Throwable e = error; e != null; e = e.getCause() == e ? null : e.getCause()) {
            if (e instanceof ApiException api) {
                return respuesta(api.getStatus(), api.getCodigo(), api.getMessage(), api.getDetalles());
            }
            if (e instanceof ConstraintViolationException v) {
                List<String> detalles = v.getConstraintViolations().stream()
                        .map(c -> campo(c.getPropertyPath().toString()) + ": " + c.getMessage()).sorted().toList();
                return respuesta(400, "DATOS_INVALIDOS", "Los datos enviados no son válidos", detalles);
            }
            if (e instanceof JsonbException || e instanceof JsonException) {
                return respuesta(400, "JSON_INVALIDO", "El cuerpo de la solicitud no es un JSON válido", List.of());
            }
            if (e instanceof WebApplicationException web && web.getResponse().getStatus() < 500) {
                int status = web.getResponse().getStatus();
                return respuesta(status, "HTTP_" + status, "La solicitud no se puede atender", List.of());
            }
            // SQL Server: 547 foreign key, 2601 and 2627 unique key
            if (e instanceof SQLException sql && (sql.getErrorCode() == 547 || sql.getErrorCode() == 2601 || sql.getErrorCode() == 2627)) {
                return respuesta(409, "CONFLICTO_DE_DATOS",
                        sql.getErrorCode() == 547 ? "El registro está relacionado con otros datos"
                                : "Ya existe un registro con esos datos", List.of());
            }
        }
        LOG.log(Level.SEVERE, "Unexpected error", error);
        return respuesta(500, "ERROR_INTERNO", "Ocurrió un error inesperado", List.of());
    }

    /** Drops the Java method and argument names from a validation path. */
    private static String campo(String ruta) {
        String[] partes = ruta.split("\\.", 3);
        return partes[partes.length - 1];
    }

    private static Response respuesta(int status, String codigo, String mensaje, List<String> detalles) {
        return Response.status(status).type(MediaType.APPLICATION_JSON)
                .entity(new ErrorDto(codigo, mensaje, detalles)).build();
    }
}
