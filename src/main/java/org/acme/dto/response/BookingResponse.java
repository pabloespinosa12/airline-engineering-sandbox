package org.acme.dto.response;

import java.time.LocalDateTime;
import lombok.Data;
import org.acme.entity.BookingStatus;

@Data
public class BookingResponse {
    private Long id;
    private Long customerId;
    private Long flightId;
    private LocalDateTime bookingDate;
    private BookingStatus status;
}

