package org.acme.mapper;

import org.acme.dto.request.BookingRequest;
import org.acme.dto.response.BookingResponse;
import org.acme.entity.Booking;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "cdi")
public interface BookingMapper {
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "customer", ignore = true)
    @Mapping(target = "flight", ignore = true)
    @Mapping(target = "status", ignore = true)
    Booking map(BookingRequest bookingRequest);

    @Mapping(source = "customer.id", target = "customerId")
    @Mapping(source = "flight.id", target = "flightId")
    BookingResponse map(Booking booking);
}

