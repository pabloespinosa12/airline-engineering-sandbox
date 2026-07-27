package org.acme.api;

import jakarta.ws.rs.core.Response;
import java.time.LocalDateTime;
import org.acme.dto.request.FlightRequest;
import org.acme.dto.response.FlightResponse;
import org.acme.service.FlightService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FlightApiTest {

    @Mock
    FlightService flightService;

    @InjectMocks
    FlightApi flightApi;

    @Test
    void getFlightShouldReturnOkWithFlightResponse() {
        FlightResponse expectedResponse = flightResponse();

        when(flightService.getFlightById("1")).thenReturn(expectedResponse);

        try (Response response = flightApi.getFlight("1")) {
            assertEquals(Response.Status.OK.getStatusCode(), response.getStatus());
            assertSame(expectedResponse, response.getEntity());
        }

        verify(flightService).getFlightById("1");
    }

    @Test
    void createFlightShouldReturnCreatedWithFlightResponse() {
        FlightRequest request = flightRequest();
        FlightResponse expectedResponse = flightResponse();

        when(flightService.createFlight(request)).thenReturn(expectedResponse);

        try (Response response = flightApi.createFlight(request)) {
            assertEquals(Response.Status.CREATED.getStatusCode(), response.getStatus());
            assertSame(expectedResponse, response.getEntity());
        }

        verify(flightService).createFlight(request);
    }

    @Test
    void updateFlightShouldReturnOkWithUpdatedFlightResponse() {
        FlightRequest request = flightRequest();
        FlightResponse expectedResponse = flightResponse();

        when(flightService.updateFlight("1", request)).thenReturn(expectedResponse);

        try (Response response = flightApi.updateFlight("1", request)) {
            assertEquals(Response.Status.OK.getStatusCode(), response.getStatus());
            assertSame(expectedResponse, response.getEntity());
        }

        verify(flightService).updateFlight("1", request);
    }

    @Test
    void deleteFlightShouldReturnNoContent() {
        try (Response response = flightApi.deleteFlight("1")) {
            assertEquals(Response.Status.NO_CONTENT.getStatusCode(), response.getStatus());
        }

        verify(flightService).deleteFlight("1");
    }

    private FlightRequest flightRequest() {
        FlightRequest request = new FlightRequest();
        request.setFlightNumber("AP101");
        request.setOffpoint("Madrid");
        request.setBoardpoint("Barcelona");
        request.setDepartureDate(LocalDateTime.of(2026, 7, 10, 8, 30));
        request.setDurationMinutes(95);
        request.setAirlineCode("AP");
        request.setCapacity(180);
        return request;
    }

    private FlightResponse flightResponse() {
        FlightResponse response = new FlightResponse();
        response.setId(1L);
        response.setFlightNumber("AP101");
        response.setOffpoint("Madrid");
        response.setBoardpoint("Barcelona");
        response.setDepartureDate(LocalDateTime.of(2026, 7, 10, 8, 30));
        response.setDurationMinutes(95);
        response.setAirlineCode("AP");
        response.setCapacity(180);
        response.setAvailableSeats(172);
        return response;
    }
}

