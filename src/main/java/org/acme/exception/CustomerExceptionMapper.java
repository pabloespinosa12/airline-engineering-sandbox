package org.acme.exception;

import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.Response.Status;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

@Provider
public class CustomerExceptionMapper implements ExceptionMapper<CustomerException> {
    @Override
    public Response toResponse(CustomerException e) {

        ErrorResponse errorResponse = new ErrorResponse();
        errorResponse.setStatusCode(e.getStatus());

        // Use standard HTTP reason phrase (e.g., 404 -> "Not Found") when available.
        Status status = Status.fromStatusCode(e.getStatus());
        errorResponse.setTitle(status != null
                ? status.getReasonPhrase() :
                "HTTP " + e.getStatus());
        errorResponse.setDetail(e.getDescription());

        return Response.status(e.getStatus()).entity(errorResponse).build();
    }
}
