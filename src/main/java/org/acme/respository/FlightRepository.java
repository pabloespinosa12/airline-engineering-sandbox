package org.acme.respository;

import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;
import org.acme.entity.Flight;

@ApplicationScoped
public class FlightRepository implements PanacheRepository<Flight> {
}

