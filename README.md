# airline-engineering-sandbox

Incremental backend lab to benchmark and compare design decisions in an airline booking domain (monolith, performance tuning, and future service decomposition).

## Purpose

This repository is an engineering sandbox, not a production system.

- Start with a clean monolith in Quarkus (REST, SQL, transactions, validation, testing).
- Introduce complexity gradually and measure trade-offs.
- Evolve the same domain over time (including future Spring experiments).

For the detailed learning context and roadmap, see:

- `src/main/docs/context.md`
- `src/main/docs/phase-1.md`
- `src/main/docs/roadmap.md`

## Tech stack (current phase)

- Java 21
- Quarkus
- Hibernate ORM with Panache
- PostgreSQL
- Docker / Docker Compose
- JUnit + Mockito

## Run locally

Start infrastructure (PostgreSQL + pgAdmin) from `src/main/docker`:

```zsh
cd src/main/docker
docker compose up -d
```

Run the app in dev mode:

```zsh
./mvnw quarkus:dev
```

Dev UI is available at `http://localhost:8080/q/dev/`.

## Build and test

Run tests:

```zsh
./mvnw test
```

Package the application:

```zsh
./mvnw package
```

Run packaged app:

```zsh
java -jar target/quarkus-app/quarkus-run.jar
```

## Native build

Build native executable:

```zsh
./mvnw package -Dnative
```

Or build native in container:

```zsh
./mvnw package -Dnative -Dquarkus.native.container-build=true
```

Run native executable:

```zsh
./target/airline-engineering-sandbox-1.0.0-SNAPSHOT-runner
```

## Docker image examples

JVM image:

```zsh
docker build -f src/main/docker/Dockerfile.jvm -t quarkus/airline-engineering-sandbox-jvm .
docker run -i --rm -p 8080:8080 quarkus/airline-engineering-sandbox-jvm
```

Native image:

```zsh
docker build -f src/main/docker/Dockerfile.native -t quarkus/airline-engineering-sandbox .
docker run -i --rm -p 8080:8080 quarkus/airline-engineering-sandbox
```
