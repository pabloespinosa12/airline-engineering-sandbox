package org.acme.mapper;

import org.acme.dto.request.FlightRequest;
import org.acme.dto.response.FlightResponse;
import org.acme.entity.Flight;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "cdi")
public interface FlightMapper {
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "availableSeats", ignore = true)
    @Mapping(target = "bookings", ignore = true)
    Flight map(FlightRequest flightRequest);

    FlightResponse map(Flight flight);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "availableSeats", ignore = true)
    @Mapping(target = "bookings", ignore = true)
    void update(@MappingTarget Flight flight, FlightRequest flightRequest);
}

