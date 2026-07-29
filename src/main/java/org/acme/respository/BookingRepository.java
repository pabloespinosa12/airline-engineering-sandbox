package org.acme.respository;

import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;
import org.acme.entity.Booking;
import org.acme.entity.BookingStatus;

@ApplicationScoped
public class BookingRepository implements PanacheRepository<Booking> {
	public boolean hasActiveBookingsForCustomer(Long customerId) {
		return count("customer.id = ?1 and status <> ?2", customerId, BookingStatus.CANCELLED) > 0;
	}

	public boolean hasActiveBookingsForFlight(Long flightId) {
		return count("flight.id = ?1 and status <> ?2", flightId, BookingStatus.CANCELLED) > 0;
	}
}

