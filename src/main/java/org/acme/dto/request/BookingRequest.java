package org.acme.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.time.LocalDateTime;
import lombok.Data;

@Data
public class BookingRequest {
    @NotNull
    @Positive
    private Long customerId;

    @NotNull
    @Positive
    private Long flightId;

    @NotNull
    private LocalDateTime bookingDate;
}

