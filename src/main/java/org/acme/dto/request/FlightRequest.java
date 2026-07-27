package org.acme.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.time.LocalDateTime;
import lombok.Data;

@Data
public class FlightRequest {
    @NotBlank
    private String flightNumber;

    @NotBlank
    private String offpoint;

    @NotBlank
    private String boardpoint;

    @NotNull
    private LocalDateTime departureDate;

    @NotNull
    @Positive
    private Integer durationMinutes;

    @NotBlank
    private String airlineCode;

    @NotNull
    @Positive
    private Integer capacity;
}

