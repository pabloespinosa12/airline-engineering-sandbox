# Architecture

Layered architecture

Controller
↓

Service
↓

Repository
↓

Database (PostgreSQL)

Rules

- Controllers never access repositories.
- Controllers use DTOs.
- Services contain business logic.
- Repositories only access the database.
- Entities are never exposed.
- Use PanacheRepository.
- Use constructor injection.
- Validate all inputs.