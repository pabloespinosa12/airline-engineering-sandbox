package org.acme.exception;

import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.Response.Status;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

@Provider
public class FlightExceptionMapper implements ExceptionMapper<FlightException> {
    @Override
    public Response toResponse(FlightException e) {
        ErrorResponse errorResponse = new ErrorResponse();
        errorResponse.setStatusCode(e.getStatus());

        Status status = Status.fromStatusCode(e.getStatus());
        errorResponse.setTitle(status != null ? status.getReasonPhrase() : "HTTP " + e.getStatus());
        errorResponse.setDetail(e.getDescription());

        return Response.status(e.getStatus()).entity(errorResponse).build();
    }
}

