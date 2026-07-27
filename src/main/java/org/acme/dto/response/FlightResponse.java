package org.acme.dto.response;

import java.time.LocalDateTime;
import lombok.Data;

@Data
public class FlightResponse {
    private Long id;
    private String flightNumber;
    private String offpoint;
    private String boardpoint;
    private LocalDateTime departureDate;
    private Integer durationMinutes;
    private String airlineCode;
    private Integer capacity;
    private Integer availableSeats;
}

