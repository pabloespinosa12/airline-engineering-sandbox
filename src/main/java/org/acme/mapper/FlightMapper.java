package org.acme.mapper;

import org.acme.dto.request.FlightRequest;
import org.acme.dto.response.FlightResponse;
import org.acme.entity.Flight;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "cdi")
public interface FlightMapper {
    Flight map(FlightRequest flightRequest);
    FlightResponse map(Flight flight);

    void update(@MappingTarget Flight flight, FlightRequest flightRequest);
}

