package org.acme.api;

import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.core.Response;
import org.acme.dto.request.BookingRequest;
import org.acme.dto.response.BookingResponse;
import org.acme.service.BookingService;

@Path("airline-engineering-sandbox/booking")
public class BookingApi {
    private final BookingService bookingService;

    @Inject
    public BookingApi(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    @GET
    @Path("/{id}")
    public Response getBooking(@PathParam("id") String id) {
        BookingResponse bookingResponse = bookingService.getBookingById(id);

        return Response.status(Response.Status.OK)
                .entity(bookingResponse)
                .build();
    }

    @POST
    public Response createBooking(@Valid BookingRequest bookingRequest) {
        BookingResponse bookingResponse = bookingService.createBooking(bookingRequest);

        return Response.status(Response.Status.CREATED)
                .entity(bookingResponse)
                .build();
    }

    @DELETE
    @Path("/{id}")
    public Response cancelBooking(@PathParam("id") String id) {
        bookingService.cancelBooking(id);

        return Response.status(Response.Status.NO_CONTENT).build();
    }
}

