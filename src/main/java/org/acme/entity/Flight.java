package org.acme.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import java.time.LocalDateTime;
import java.util.List;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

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

    @OneToMany(mappedBy = "flight")
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private List<Booking> bookings;
}

