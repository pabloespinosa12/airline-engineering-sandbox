package org.acme.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import java.time.LocalDateTime;
import lombok.Data;

@Entity
@Data
public class Flight {
    @Id
    @GeneratedValue
    private Long id;
    private String flightNumber;
    private String offpoint;
    private String boardpoint;
    private LocalDateTime departureDate;
    private Integer durationMinutes;
    private String airlineCode;
    private Integer capacity;
    private Integer availableSeats;

    // add oneToMany relationship to bookings
}

