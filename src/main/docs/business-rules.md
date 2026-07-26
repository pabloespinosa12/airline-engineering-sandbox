Customer

- Email unique
- Cannot delete if active booking exists

Flight

- Capacity > 0
- Available seats >= 0
- Cannot delete if active bookings exist

Booking

- Flight must have enough seats
- Booking creates passengers
- Seat count decreases
- Cancellation restores seats

Passenger

- Passport unique inside booking