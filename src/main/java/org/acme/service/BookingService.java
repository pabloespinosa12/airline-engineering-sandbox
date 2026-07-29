package org.acme.service;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.PersistenceException;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.core.Response;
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
import org.hibernate.exception.ConstraintViolationException;

@ApplicationScoped
public class BookingService {

    private final BookingRepository bookingRepository;
    private final CustomerRepository customerRepository;
    private final FlightRepository flightRepository;
    private final BookingMapper bookingMapper;

    @Inject
    public BookingService(BookingRepository bookingRepository,
                          CustomerRepository customerRepository,
                          FlightRepository flightRepository,
                          BookingMapper bookingMapper) {
        this.bookingRepository = bookingRepository;
        this.customerRepository = customerRepository;
        this.flightRepository = flightRepository;
        this.bookingMapper = bookingMapper;
    }

    public BookingResponse getBookingById(String id) {
        try {
            Booking booking = bookingRepository.findById(Long.valueOf(id));

            if (booking == null) {
                throw new BookingException(Response.Status.NOT_FOUND.getStatusCode(),
                        "Booking with id " + id + " was not found");
            }

            return bookingMapper.map(booking);
        } catch (NumberFormatException e) {
            throw new BookingException(Response.Status.BAD_REQUEST.getStatusCode(),
                    "Id " + id + " is not a number");
        }
    }

    @Transactional
    public BookingResponse createBooking(BookingRequest bookingRequest) {
        Customer customer = customerRepository.findById(bookingRequest.getCustomerId());
        if (customer == null) {
            throw new BookingException(Response.Status.NOT_FOUND.getStatusCode(),
                    "Customer with id " + bookingRequest.getCustomerId() + " was not found");
        }

        Flight flight = flightRepository.findById(bookingRequest.getFlightId());
        if (flight == null) {
            throw new BookingException(Response.Status.NOT_FOUND.getStatusCode(),
                    "Flight with id " + bookingRequest.getFlightId() + " was not found");
        }

        if (flight.getAvailableSeats() == null || flight.getAvailableSeats() <= 0) {
            throw new BookingException(Response.Status.CONFLICT.getStatusCode(),
                    "Flight with id " + bookingRequest.getFlightId() + " has no available seats");
        }

        Booking booking = bookingMapper.map(bookingRequest);
        booking.setCustomer(customer);
        booking.setFlight(flight);
        booking.setStatus(BookingStatus.CONFIRMED);
        // TODO right now this will cause concurrent issues, we need to fix it with pessimistic or
        // optimistic locking
        flight.setAvailableSeats(flight.getAvailableSeats() - 1);

        try {
            bookingRepository.persistAndFlush(booking);
            return bookingMapper.map(booking);
        } catch (PersistenceException e) {
            throw mapPersistenceException(e, "creating");
        }
    }

    @Transactional
    public void cancelBooking(String id) {
        Booking booking;

        try {
            booking = bookingRepository.findById(Long.valueOf(id));
        } catch (NumberFormatException e) {
            throw new BookingException(Response.Status.BAD_REQUEST.getStatusCode(),
                    "Id " + id + " is not a number");
        }

        if (booking == null) {
            throw new BookingException(Response.Status.NOT_FOUND.getStatusCode(),
                    "Booking with id " + id + " was not found");
        }

        if (BookingStatus.CANCELLED.equals(booking.getStatus())) {
            throw new BookingException(Response.Status.CONFLICT.getStatusCode(),
                    "Booking with id " + id + " is already cancelled");
        }

        booking.setStatus(BookingStatus.CANCELLED);

        Flight flight = booking.getFlight();
        if (flight != null) {
            int currentSeats = flight.getAvailableSeats() == null ? 0 : flight.getAvailableSeats();
            // TODO right now this will cause concurrent issues, we need to fix it with pessimistic or
            // optimistic locking
            flight.setAvailableSeats(currentSeats + 1);
        }

        try {
            bookingRepository.flush();
        } catch (PersistenceException e) {
            throw mapPersistenceException(e, "cancelling");
        }
    }

    private BookingException mapPersistenceException(PersistenceException e, String operation) {
        ConstraintViolationException constraintViolation = findConstraintViolationCause(e);

        if (constraintViolation == null) {
            return new BookingException(Response.Status.INTERNAL_SERVER_ERROR.getStatusCode(),
                    "Unexpected persistence error while " + operation + " booking", e);
        }

        String sqlState = constraintViolation.getSQLState();

        if ("23502".equals(sqlState)) {
            return new BookingException(Response.Status.BAD_REQUEST.getStatusCode(),
                    "Booking payload is missing required fields", e);
        }

        if ("23503".equals(sqlState)) {
            return new BookingException(Response.Status.BAD_REQUEST.getStatusCode(),
                    "Booking references unknown customer or flight", e);
        }

        if ("23505".equals(sqlState)) {
            return new BookingException(Response.Status.CONFLICT.getStatusCode(),
                    "Booking already exists", e);
        }

        return new BookingException(Response.Status.BAD_REQUEST.getStatusCode(),
                "Booking payload violates database constraints", e);
    }

    private ConstraintViolationException findConstraintViolationCause(Throwable throwable) {
        Throwable current = throwable;

        while (current != null) {
            if (current instanceof ConstraintViolationException) {
                return (ConstraintViolationException) current;
            }
            current = current.getCause();
        }

        return null;
    }
}

