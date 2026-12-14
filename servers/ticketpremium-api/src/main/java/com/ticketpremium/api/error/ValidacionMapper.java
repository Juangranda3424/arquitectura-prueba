package com.ticketpremium.api.error;

import jakarta.validation.ConstraintViolationException;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

/** Jersey has its own mapper for validation errors; a more specific one is needed to return the common JSON body. */
@Provider
public class ValidacionMapper implements ExceptionMapper<ConstraintViolationException> {

    @Override
    public Response toResponse(ConstraintViolationException error) {
        return new ErrorMapper().toResponse(error);
    }
}
