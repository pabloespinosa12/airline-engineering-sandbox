package org.acme.mapper;

import org.acme.dto.request.CustomerRequest;
import org.acme.dto.response.CustomerResponse;
import org.acme.entity.Customer;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "cdi")
public interface CustomerMapper {
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "bookings", ignore = true)
    Customer map(CustomerRequest customerRequest);

    CustomerResponse map(Customer customer);

    // Updates an existing managed entity in place — Hibernate tracks the changes automatically
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "bookings", ignore = true)
    void update(@MappingTarget Customer customer, CustomerRequest customerRequest);
}
