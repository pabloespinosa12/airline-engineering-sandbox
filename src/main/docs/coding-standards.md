# Coding Standards

- Java 21
- Quarkus
- Hibernate Panache
- Repository Pattern
- DTOs
- RESTEasy Reactive
- Jakarta Validation

Naming Convention using Customer as an example:

CustomerRepository

CustomerService

CustomerApi

CustomerMapper

CreateCustomerRequest

CustomerResponse

Rules

No business logic in controllers.

No EntityManager in services.

Repositories return entities.

Api return DTOs.