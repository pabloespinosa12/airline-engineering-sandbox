package org.acme.service;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.PersistenceException;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.core.Response;
import org.acme.dto.request.FlightRequest;
import org.acme.dto.response.FlightResponse;
import org.acme.entity.Flight;
import org.acme.exception.FlightException;
import org.acme.mapper.FlightMapper;
import org.acme.respository.BookingRepository;
import org.acme.respository.FlightRepository;
import org.hibernate.exception.ConstraintViolationException;

@ApplicationScoped
public class FlightService {

    private final FlightRepository flightRepository;
    private final FlightMapper flightMapper;
    private final BookingRepository bookingRepository;

    @Inject
    public FlightService(FlightRepository flightRepository,
                         FlightMapper flightMapper,
                         BookingRepository bookingRepository) {
        this.flightRepository = flightRepository;
        this.flightMapper = flightMapper;
        this.bookingRepository = bookingRepository;
    }

    public FlightResponse getFlightById(String id) {
        try {
            Flight flight = flightRepository.findById(Long.valueOf(id));

            if (flight == null) {
                throw new FlightException(Response.Status.NOT_FOUND.getStatusCode(),
                        "Flight with id " + id + " was not found");
            }

            return flightMapper.map(flight);
        } catch (NumberFormatException e) {
            throw new FlightException(Response.Status.BAD_REQUEST.getStatusCode(),
                    "Id " + id + " is not a number");
        }
    }

    @Transactional
    public FlightResponse createFlight(FlightRequest flightRequest) {
        Flight flight = flightMapper.map(flightRequest);
        flight.setAvailableSeats(flightRequest.getCapacity());

        try {
            flightRepository.persistAndFlush(flight);
            return flightMapper.map(flight);
        } catch (PersistenceException e) {
            throw mapPersistenceException(e, "creating");
        }
    }

    @Transactional
    public FlightResponse updateFlight(String id, FlightRequest flightRequest) {
        Flight flight;

        try {
            flight = flightRepository.findById(Long.valueOf(id));
        } catch (NumberFormatException e) {
            throw new FlightException(Response.Status.BAD_REQUEST.getStatusCode(),
                    "Id " + id + " is not a number");
        }

        if (flight == null) {
            throw new FlightException(Response.Status.NOT_FOUND.getStatusCode(),
                    "Flight with id " + id + " was not found");
        }

        flightMapper.update(flight, flightRequest);

        try {
            flightRepository.flush();
            return flightMapper.map(flight);
        } catch (PersistenceException e) {
            throw mapPersistenceException(e, "updating");
        }
    }

    @Transactional
    public void deleteFlight(String id) {
        Flight flight;

        try {
            flight = flightRepository.findById(Long.valueOf(id));
        } catch (NumberFormatException e) {
            throw new FlightException(Response.Status.BAD_REQUEST.getStatusCode(),
                    "Id " + id + " is not a number");
        }

        if (flight == null) {
            throw new FlightException(Response.Status.NOT_FOUND.getStatusCode(),
                    "Flight with id " + id + " was not found");
        }

        if (bookingRepository.hasActiveBookingsForFlight(flight.getId())) {
            throw new FlightException(Response.Status.CONFLICT.getStatusCode(),
                    "Flight with id " + id + " has active bookings");
        }

        flightRepository.delete(flight);
    }


    private FlightException mapPersistenceException(PersistenceException e, String operation) {
        ConstraintViolationException constraintViolation = findConstraintViolationCause(e);

        if (constraintViolation == null) {
            return new FlightException(Response.Status.INTERNAL_SERVER_ERROR.getStatusCode(),
                    "Unexpected persistence error while " + operation + " flight", e);
        }

        String sqlState = constraintViolation.getSQLState();

        if ("23502".equals(sqlState)) {
            return new FlightException(Response.Status.BAD_REQUEST.getStatusCode(),
                    "Flight payload is missing required fields", e);
        }

        if ("23505".equals(sqlState)) {
            return new FlightException(Response.Status.CONFLICT.getStatusCode(),
                    "Flight already exists with the same flight number", e);
        }

        return new FlightException(Response.Status.BAD_REQUEST.getStatusCode(),
                "Flight payload violates database constraints", e);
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

