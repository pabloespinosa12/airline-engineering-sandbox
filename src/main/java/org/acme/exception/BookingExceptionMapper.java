package org.acme.exception;

import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.Response.Status;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

@Provider
public class BookingExceptionMapper implements ExceptionMapper<BookingException> {
    @Override
    public Response toResponse(BookingException e) {
        ErrorResponse errorResponse = new ErrorResponse();
        errorResponse.setStatusCode(e.getStatus());

        Status status = Status.fromStatusCode(e.getStatus());
        errorResponse.setTitle(status != null ? status.getReasonPhrase() : "HTTP " + e.getStatus());
        errorResponse.setDetail(e.getDescription());

        return Response.status(e.getStatus()).entity(errorResponse).build();
    }
}

