# Airline Platform Roadmap

## Project Vision

The goal of this project is **not** to build a production-ready airline booking platform.

The goal is to build an engineering sandbox that starts as a simple application and progressively evolves through multiple phases. Each phase introduces new technologies, architectural patterns, or engineering practices while measuring their impact on performance, scalability, reliability, and operational complexity.

Inspired by my experience working on airline software at Amadeus, I chose an airline booking platform because it is complex enough to naturally justify many backend engineering concepts such as transactions, caching, messaging, distributed systems, observability, and cloud-native deployments.

Rather than learning technologies independently, every new tool should solve an actual problem that appears as the application grows.

The objective is to answer engineering questions such as:

- Is Redis worth introducing for this workload?
- Which database indexes provide measurable improvements?
- When does a monolith become difficult enough to justify microservices?
- What are the trade-offs of introducing Kafka?
- Which scaling strategy provides the best throughput?
- Which optimizations actually improve performance, and which only add complexity?

Every architectural decision should be supported by measurements rather than assumptions.

---

# Learning Objectives

Through this project I aim to gain hands-on experience with:

- Java & Quarkus
- Spring Boot
- PostgreSQL
- SQL optimization
- Hibernate & JPA
- Docker
- Kubernetes
- Helm
- Redis
- Kafka
- REST APIs
- Event-driven architecture
- Distributed systems
- System Design
- CI/CD
- Observability
- Performance engineering
- Scalability
- Cloud-native development

---

# Engineering Principles

Throughout the project I will:

- Build the application incrementally.
- Introduce one major concept at a time.
- Measure every optimization before and after.
- Understand trade-offs instead of blindly applying best practices.
- Document architectural decisions.
- Continuously refactor as complexity grows.
- Treat the application as if it were a production system.

---

# Roadmap

## Phase 1 — Monolithic Foundation

### Goal

Build a clean and maintainable airline booking platform while mastering backend fundamentals.

### Technologies

- Quarkus
- PostgreSQL
- Hibernate ORM Panache
- Docker
- Flyway
- JUnit
- REST APIs

### Topics

- Database design
- SQL
- Repository Pattern
- DTOs
- Transactions
- Validation
- Exception handling
- Logging
- Clean Architecture

### Planned Experiments

#### 1.1 Build the baseline application

Implement:

- Customer Management
- Flight Management
- Booking Management
- Passenger Management

#### 1.2 Database Design

- Relationships
- Constraints
- Foreign Keys
- Normalization

#### 1.3 SQL Reporting

Implement reporting queries.

Examples:

- Bookings per customer
- Passengers per flight
- Top destinations
- Monthly bookings

#### 1.4 Transactions

Study:

- Transaction boundaries
- Rollbacks
- Business consistency

#### 1.5 Database Indexes

Questions

- Which columns should be indexed?
- Why?

Measure:

- Query execution time
- Explain plans

#### 1.6 Load Testing

Create a Gatling benchmark.

Measure:

- Throughput
- Latency
- CPU
- Memory

This becomes the baseline for future comparisons.

---

## Phase 2 — Performance Optimization

### Goal

Optimize the monolith and evaluate different techniques for improving performance.

### Technologies

- Redis
- Grafana
- Prometheus
- Gatling

### Planned Experiments

#### 2.1 Redis Cache

Questions

- Which endpoints benefit from caching?
- Which should never be cached?

Measure:

- Latency
- Cache hit ratio
- Database load

#### 2.2 Cache Strategies

Compare:

- Cache Aside
- Read Through
- Write Through
- Write Behind

#### 2.3 Pagination

Compare:

- Offset pagination
- Cursor pagination

Measure:

- Query time
- Scalability

#### 2.4 Connection Pool Tuning

Experiment with:

- Pool size
- Timeouts

Measure:

- Throughput
- Response time

#### 2.5 JVM Tuning

Measure:

- Heap usage
- GC behaviour
- CPU

---

## Phase 3 — Distributed Architecture

### Goal

Split the monolith into independent services and understand the trade-offs.

### Technologies

- Spring Boot
- Docker Compose

### Planned Experiments

#### 3.1 Service Decomposition

Split into:

- Flight Service
- Booking Service
- Customer Service

#### 3.2 REST Communication

Evaluate:

- Service-to-service communication
- Error handling
- Timeouts

#### 3.3 API Gateway

Evaluate:

- Routing
- Authentication
- Aggregation

#### 3.4 Distributed Transactions

Study:

- Saga Pattern
- Compensation

---

## Phase 4 — Event-Driven Architecture

### Goal

Reduce coupling through asynchronous communication.

### Technologies

- Kafka

### Planned Experiments

#### 4.1 Booking Events

Publish events such as:

- Booking Created
- Booking Cancelled

#### 4.2 Consumers

Implement:

- Notification Service
- Analytics Service

#### 4.3 Delivery Guarantees

Study:

- At-most-once
- At-least-once
- Exactly-once

#### 4.4 Partitioning

Experiment with:

- Hash partitioning
- Key selection

Measure:

- Ordering
- Throughput

---

## Phase 5 — Cloud Native

### Goal

Deploy and scale the platform using Kubernetes.

### Technologies

- Kubernetes
- Helm
- ArgoCD

### Planned Experiments

#### 5.1 Kubernetes Deployment

Deploy every service.

#### 5.2 Horizontal Scaling

Experiment with:

- Multiple replicas
- Load balancing

Measure:

- Throughput
- CPU
- Memory

#### 5.3 Autoscaling

Experiment with:

- HPA
- Resource limits

#### 5.4 Rolling Deployments

Study:

- Rolling updates
- Rollbacks

---

## Phase 6 — Reliability & Production Engineering

### Goal

Improve resilience and production readiness.

### Planned Experiments

#### 6.1 Rate Limiting

Compare:

- Token Bucket
- Sliding Window
- Fixed Window

#### 6.2 Circuit Breakers

Evaluate:

- Failure handling
- Recovery

#### 6.3 Retry Policies

Experiment with:

- Exponential backoff
- Dead Letter Queues

#### 6.4 Observability

Build dashboards.

Collect:

- Metrics
- Logs
- Traces

---

# Success Criteria

Each experiment should answer three questions:

1. What problem am I trying to solve?
2. How did I implement the solution?
3. What measurable impact did it have?

Every optimization should be supported by benchmarks and metrics rather than intuition.

The final outcome should not only be a functional application, but also a documented collection of engineering experiments that demonstrate practical knowledge of modern backend development and cloud-native systems.