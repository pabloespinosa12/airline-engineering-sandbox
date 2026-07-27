package org.acme.api;

import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.core.Response;
import org.acme.dto.request.FlightRequest;
import org.acme.dto.response.FlightResponse;
import org.acme.service.FlightService;

@Path("airline-engineering-sandbox/flight")
public class FlightApi {
    private final FlightService flightService;

    @Inject
    public FlightApi(FlightService flightService) {
        this.flightService = flightService;
    }

    @GET
    @Path("/{id}")
    public Response getFlight(@PathParam("id") String id) {
        FlightResponse flightResponse = flightService.getFlightById(id);

        return Response.status(Response.Status.OK)
                .entity(flightResponse)
                .build();
    }

    @POST
    public Response createFlight(@Valid FlightRequest flightRequest) {
        FlightResponse flightResponse = flightService.createFlight(flightRequest);

        return Response.status(Response.Status.CREATED)
                .entity(flightResponse)
                .build();
    }

    @PUT
    @Path("/{id}")
    public Response updateFlight(@PathParam("id") String id, @Valid FlightRequest flightRequest) {
        FlightResponse flightResponse = flightService.updateFlight(id, flightRequest);

        return Response.status(Response.Status.OK)
                .entity(flightResponse)
                .build();
    }

    @DELETE
    @Path("/{id}")
    public Response deleteFlight(@PathParam("id") String id) {
        flightService.deleteFlight(id);

        return Response.status(Response.Status.NO_CONTENT).build();
    }
}

