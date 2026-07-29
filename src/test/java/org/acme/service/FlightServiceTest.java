package org.acme.service;

import java.time.LocalDateTime;
import org.acme.dto.request.FlightRequest;
import org.acme.dto.response.FlightResponse;
import org.acme.entity.Flight;
import org.acme.exception.FlightException;
import org.acme.mapper.FlightMapper;
import org.acme.respository.BookingRepository;
import org.acme.respository.FlightRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FlightServiceTest {

    @Mock
    FlightRepository flightRepository;

    @Mock
    FlightMapper flightMapper;

    @Mock
    BookingRepository bookingRepository;

    @InjectMocks
    FlightService flightService;

    @Test
    void getFlightByIdShouldReturnMappedFlightWhenFlightExists() {
        Flight flight = flight();
        FlightResponse expectedResponse = flightResponse();

        when(flightRepository.findById(1L)).thenReturn(flight);
        when(flightMapper.map(flight)).thenReturn(expectedResponse);

        FlightResponse result = flightService.getFlightById("1");

        assertSame(expectedResponse, result);
        verify(flightRepository).findById(1L);
        verify(flightMapper).map(flight);
    }

    @Test
    void getFlightByIdShouldThrowBadRequestWhenIdIsNotNumeric() {
        FlightException exception = assertThrows(FlightException.class,
                () -> flightService.getFlightById("abc"));

        assertEquals(400, exception.getStatus());
        assertEquals("Id abc is not a number", exception.getDescription());
    }

    @Test
    void getFlightByIdShouldThrowNotFoundWhenFlightDoesNotExist() {
        when(flightRepository.findById(99L)).thenReturn(null);

        FlightException exception = assertThrows(FlightException.class,
                () -> flightService.getFlightById("99"));

        assertEquals(404, exception.getStatus());
        assertEquals("Flight with id 99 was not found", exception.getDescription());
    }

    @Test
    void createFlightShouldPersistAndReturnMappedResponse() {
        FlightRequest request = flightRequest();
        Flight mappedFlight = flight();
        FlightResponse expectedResponse = flightResponse();

        when(flightMapper.map(request)).thenReturn(mappedFlight);
        when(flightMapper.map(mappedFlight)).thenReturn(expectedResponse);

        FlightResponse result = flightService.createFlight(request);

        assertSame(expectedResponse, result);
        assertEquals(request.getCapacity(), mappedFlight.getAvailableSeats());
        verify(flightMapper).map(request);
        verify(flightRepository).persistAndFlush(mappedFlight);
        verify(flightMapper).map(mappedFlight);
    }

    @Test
    void updateFlightShouldUpdateManagedEntityAndReturnMappedResponse() {
        FlightRequest request = updatedFlightRequest();
        Flight managedFlight = flight();
        FlightResponse expectedResponse = updatedFlightResponse();

        when(flightRepository.findById(1L)).thenReturn(managedFlight);
        when(flightMapper.map(managedFlight)).thenReturn(expectedResponse);

        FlightResponse result = flightService.updateFlight("1", request);

        assertSame(expectedResponse, result);
        verify(flightRepository).findById(1L);
        verify(flightMapper).update(managedFlight, request);
        verify(flightRepository).flush();
        verify(flightMapper).map(managedFlight);
    }

    @Test
    void updateFlightShouldThrowBadRequestWhenIdIsNotNumeric() {
        FlightRequest request = flightRequest();

        FlightException exception = assertThrows(FlightException.class,
                () -> flightService.updateFlight("abc", request));

        assertEquals(400, exception.getStatus());
        assertEquals("Id abc is not a number", exception.getDescription());
    }

    @Test
    void updateFlightShouldThrowNotFoundWhenFlightDoesNotExist() {
        FlightRequest request = flightRequest();
        when(flightRepository.findById(77L)).thenReturn(null);

        FlightException exception = assertThrows(FlightException.class,
                () -> flightService.updateFlight("77", request));

        assertEquals(404, exception.getStatus());
        assertEquals("Flight with id 77 was not found", exception.getDescription());
    }

    @Test
    void deleteFlightShouldDeleteWhenFlightExists() {
        Flight managedFlight = flight();
        when(flightRepository.findById(1L)).thenReturn(managedFlight);
        when(bookingRepository.hasActiveBookingsForFlight(1L)).thenReturn(false);

        flightService.deleteFlight("1");

        verify(flightRepository).findById(1L);
        verify(bookingRepository).hasActiveBookingsForFlight(1L);
        verify(flightRepository).delete(managedFlight);
    }

    @Test
    void deleteFlightShouldThrowConflictWhenFlightHasActiveBookings() {
        Flight managedFlight = flight();
        when(flightRepository.findById(1L)).thenReturn(managedFlight);
        when(bookingRepository.hasActiveBookingsForFlight(1L)).thenReturn(true);

        FlightException exception = assertThrows(FlightException.class,
                () -> flightService.deleteFlight("1"));

        assertEquals(409, exception.getStatus());
        assertEquals("Flight with id 1 has active bookings", exception.getDescription());
        verify(flightRepository).findById(1L);
        verify(bookingRepository).hasActiveBookingsForFlight(1L);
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

    private FlightRequest updatedFlightRequest() {
        FlightRequest request = new FlightRequest();
        request.setFlightNumber("AP101");
        request.setOffpoint("Madrid");
        request.setBoardpoint("Paris");
        request.setDepartureDate(LocalDateTime.of(2026, 7, 11, 8, 30));
        request.setDurationMinutes(120);
        request.setAirlineCode("AP");
        request.setCapacity(180);
        return request;
    }

    private Flight flight() {
        Flight flight = new Flight();
        flight.setId(1L);
        flight.setFlightNumber("AP101");
        flight.setOffpoint("Madrid");
        flight.setBoardpoint("Barcelona");
        flight.setDepartureDate(LocalDateTime.of(2026, 7, 10, 8, 30));
        flight.setDurationMinutes(95);
        flight.setAirlineCode("AP");
        flight.setCapacity(180);
        flight.setAvailableSeats(172);
        return flight;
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

    private FlightResponse updatedFlightResponse() {
        FlightResponse response = new FlightResponse();
        response.setId(1L);
        response.setFlightNumber("AP101");
        response.setOffpoint("Madrid");
        response.setBoardpoint("Paris");
        response.setDepartureDate(LocalDateTime.of(2026, 7, 11, 8, 30));
        response.setDurationMinutes(120);
        response.setAirlineCode("AP");
        response.setCapacity(180);
        response.setAvailableSeats(170);
        return response;
    }
}

