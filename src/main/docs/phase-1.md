# Phase 1 — Monolithic Foundation

## Goal

Build a simplified airline booking platform that focuses on mastering backend development fundamentals before introducing distributed systems or advanced cloud-native concepts.

The objective of this phase is to build a clean, maintainable monolithic application while learning:

- Quarkus
- Hibernate ORM Panache
- PostgreSQL
- Docker
- REST API design
- SQL
- Transactions
- Business rules
- Database modelling
- Layered architecture
- DTOs
- Repository Pattern

At the end of this phase, the application should provide a complete CRUD API, support transactional booking creation, and expose several reporting queries that leverage SQL capabilities.

No payments, caching, event brokers or microservices will be introduced yet. Those concepts will be explored in later phases.

---

# Functional Requirements

The platform allows customers to reserve seats on flights.

The application must support:

- Flight management
- Customer management
- Booking management
- Passenger management
- Reporting queries

A booking reserves one or more seats on a flight.

Flights have limited capacity.

Cancelling a booking must release the reserved seats.

---

# Functionalities

## Flight Management

- Create Flight
- Retrieve Flight
- Update Flight
- Delete Flight (only if no active bookings exist)
- Search flights by:
    - Origin
    - Destination
    - Departure Date

---

## Customer Management

- Create Customer
- Retrieve Customer
- Update Customer
- Delete Customer (only if no active bookings exist)
- Retrieve all bookings of a customer

```
GET /customers/{customerId}/bookings
```

---

## Booking Management

- Create Booking
- Retrieve Booking
- Cancel Booking

A booking creation must:

- Validate seat availability
- Create the booking
- Create all passengers
- Reduce available seats

All those operations must happen inside a single database transaction.

Bookings are never physically deleted.

Cancellation changes the booking status to **CANCELLED** and restores the reserved seats.

---

## Reporting Queries

The system must expose endpoints capable of answering business questions such as:

- Show all bookings for Customer X
- Show all passengers travelling on Flight Y
- Count bookings per flight
- Top 10 destinations
- Bookings created during the last month

The objective of these queries is to practice SQL joins, grouping, aggregation and query optimization.

---

# Technology Stack

- Java 21
- Quarkus
- Hibernate ORM Panache
- PostgreSQL
- Docker
- Docker Compose

---

# Domain Model

## Customer

Represents the owner of one or more bookings.

Attributes

- id
- name
- email
- phone

Relationship

- One Customer → Many Bookings

---

## Flight

Represents a scheduled flight.

Attributes

- id
- flightNumber
- origin
- destination
- departureDate
- durationMinutes
- airlineCode
- capacity
- availableSeats

Relationship

- One Flight → Many Bookings

---

## Booking

Represents a reservation made by a customer for a specific flight.

Attributes

- id
- bookingReference
- status
- bookingDate

Relationship

- One Booking → One Customer
- One Booking → One Flight
- One Booking → Many Passengers

---

## Passenger

Represents a traveller associated with a booking.

For simplicity during Phase 1, passengers only exist within the context of a booking.

They are not shared across bookings.

Attributes

- id
- passportNumber
- firstName
- lastName

Relationship

- Many Passengers → One Booking

A passenger cannot exist without a booking.

To avoid duplicate passengers inside the same booking, the database should enforce a unique constraint on:

```
(booking_id, passport_number)
```

---

# Seat Management

Example:

```
Flight AF1234

Capacity = 100
Available = 100

↓

Customer creates a booking with 3 passengers

↓

Capacity = 100
Available = 97

↓

Booking is cancelled

↓

Capacity = 100
Available = 100
```

Concurrency and locking strategies will be intentionally simplified during this phase.

The current implementation validates seat availability before booking creation.

Handling concurrent booking requests safely (optimistic vs pessimistic locking) will be explored in Phase 2.

---

# Business Rules

## Flight

- Capacity cannot be negative.
- Available seats cannot be negative.
- Available seats cannot exceed capacity.
- Flights with active bookings cannot be deleted.

---

## Customer

- Email must be unique.
- Customers with active bookings cannot be deleted.

---

## Booking

- Cannot be created if enough seats are not available.
- Booking creation must be transactional.
- Bookings are cancelled instead of deleted.
- Cancelling a booking restores available seats.

---

## Passenger

- Cannot exist without a booking.
- Passport number must be unique within the same booking.

---

# Layer Responsibilities

## API Layer

Responsible for:

- Request validation
- DTO validation
- Request/Response mapping
- HTTP status codes
- Exception mapping

The API layer should not contain business logic.

---

## Service Layer

Responsible for business decisions.

Examples:

- Seat availability validation
- Booking creation workflow
- Booking cancellation workflow
- Customer deletion validation
- Flight deletion validation

The service layer represents the application's business logic.

---

## Database Layer

Acts as the final layer of defence to preserve data integrity.

Responsibilities include:

- Primary Keys
- Foreign Keys
- Unique Constraints
- CHECK Constraints
- NOT NULL Constraints

Business rules that should never be violated belong here, even if they are already validated in the service layer.

# Success Criteria

At the end of Phase 1 the application should:

- Provide a fully functional REST API.
- Persist data in PostgreSQL.
- Enforce business rules correctly.
- Handle booking creation transactionally.
- Support SQL reporting queries.
- Be fully containerized using Docker.
- Serve as the performance baseline for future experiments.