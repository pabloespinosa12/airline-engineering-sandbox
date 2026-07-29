package org.acme.service;

import java.time.LocalDateTime;
import org.acme.dto.request.BookingRequest;
import org.acme.dto.response.BookingResponse;
import org.acme.entity.Booking;
import org.acme.entity.BookingStatus;
import org.acme.entity.Customer;
import org.acme.entity.Flight;
import org.acme.exception.BookingException;
import org.acme.mapper.BookingMapper;
import org.acme.respository.BookingRepository;
import org.acme.respository.CustomerRepository;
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
class BookingServiceTest {

    @Mock
    BookingRepository bookingRepository;

    @Mock
    CustomerRepository customerRepository;

    @Mock
    FlightRepository flightRepository;

    @Mock
    BookingMapper bookingMapper;

    @InjectMocks
    BookingService bookingService;

    @Test
    void getBookingByIdShouldReturnMappedBookingWhenBookingExists() {
        Booking booking = booking();
        BookingResponse expectedResponse = bookingResponse();

        when(bookingRepository.findById(1L)).thenReturn(booking);
        when(bookingMapper.map(booking)).thenReturn(expectedResponse);

        BookingResponse result = bookingService.getBookingById("1");

        assertSame(expectedResponse, result);
        verify(bookingRepository).findById(1L);
        verify(bookingMapper).map(booking);
    }

    @Test
    void getBookingByIdShouldThrowBadRequestWhenIdIsNotNumeric() {
        BookingException exception = assertThrows(BookingException.class,
                () -> bookingService.getBookingById("abc"));

        assertEquals(400, exception.getStatus());
        assertEquals("Id abc is not a number", exception.getDescription());
    }

    @Test
    void getBookingByIdShouldThrowNotFoundWhenBookingDoesNotExist() {
        when(bookingRepository.findById(99L)).thenReturn(null);

        BookingException exception = assertThrows(BookingException.class,
                () -> bookingService.getBookingById("99"));

        assertEquals(404, exception.getStatus());
        assertEquals("Booking with id 99 was not found", exception.getDescription());
    }

    @Test
    void createBookingShouldPersistAndReturnMappedResponseAndDecrementSeats() {
        BookingRequest request = bookingRequest();
        Booking mappedBooking = booking();
        Flight flight = flight();
        BookingResponse expectedResponse = bookingResponse();

        when(customerRepository.findById(1L)).thenReturn(customer());
        when(flightRepository.findById(1L)).thenReturn(flight);
        when(bookingMapper.map(request)).thenReturn(mappedBooking);
        when(bookingMapper.map(mappedBooking)).thenReturn(expectedResponse);

        BookingResponse result = bookingService.createBooking(request);

        assertSame(expectedResponse, result);
        assertEquals(4, flight.getAvailableSeats());
        assertEquals(BookingStatus.CONFIRMED, mappedBooking.getStatus());
        verify(bookingRepository).persistAndFlush(mappedBooking);
    }

    @Test
    void createBookingShouldThrowConflictWhenFlightHasNoSeats() {
        BookingRequest request = bookingRequest();
        Flight flight = flight();
        flight.setAvailableSeats(0);

        when(customerRepository.findById(1L)).thenReturn(customer());
        when(flightRepository.findById(1L)).thenReturn(flight);

        BookingException exception = assertThrows(BookingException.class,
                () -> bookingService.createBooking(request));

        assertEquals(409, exception.getStatus());
        assertEquals("Flight with id 1 has no available seats", exception.getDescription());
    }

    @Test
    void cancelBookingShouldSetCancelledAndIncreaseAvailableSeats() {
        Booking managedBooking = booking();
        managedBooking.setStatus(BookingStatus.CONFIRMED);
        managedBooking.setFlight(flight());

        when(bookingRepository.findById(1L)).thenReturn(managedBooking);

        bookingService.cancelBooking("1");

        assertEquals(BookingStatus.CANCELLED, managedBooking.getStatus());
        assertEquals(6, managedBooking.getFlight().getAvailableSeats());
        verify(bookingRepository).flush();
    }

    @Test
    void cancelBookingShouldThrowConflictWhenBookingAlreadyCancelled() {
        Booking managedBooking = booking();
        managedBooking.setStatus(BookingStatus.CANCELLED);

        when(bookingRepository.findById(1L)).thenReturn(managedBooking);

        BookingException exception = assertThrows(BookingException.class,
                () -> bookingService.cancelBooking("1"));

        assertEquals(409, exception.getStatus());
        assertEquals("Booking with id 1 is already cancelled", exception.getDescription());
    }

    private BookingRequest bookingRequest() {
        BookingRequest request = new BookingRequest();
        request.setCustomerId(1L);
        request.setFlightId(1L);
        request.setBookingDate(LocalDateTime.of(2026, 7, 29, 10, 15));
        return request;
    }

    private Booking booking() {
        Booking booking = new Booking();
        booking.setId(1L);
        booking.setBookingDate(LocalDateTime.of(2026, 7, 29, 10, 15));
        booking.setStatus(BookingStatus.CONFIRMED);
        booking.setCustomer(customer());
        booking.setFlight(flight());
        return booking;
    }

    private BookingResponse bookingResponse() {
        BookingResponse response = new BookingResponse();
        response.setId(1L);
        response.setCustomerId(1L);
        response.setFlightId(1L);
        response.setBookingDate(LocalDateTime.of(2026, 7, 29, 10, 15));
        response.setStatus(BookingStatus.CONFIRMED);
        return response;
    }

    private Customer customer() {
        Customer customer = new Customer();
        customer.setId(1L);
        customer.setName("Alice Johnson");
        return customer;
    }

    private Flight flight() {
        Flight flight = new Flight();
        flight.setId(1L);
        flight.setAvailableSeats(5);
        return flight;
    }
}

