# Core Technology Stack

## 1. Programming Language & Application Framework

### Java
The primary programming language used to develop the system, implementing business logic, transaction processing, service orchestration, and core application components.

### Spring Boot
The primary application framework used to build and configure individual microservices, providing dependency injection, application configuration, component management, and integration with the Spring ecosystem.

---

## 2. Reactive & Non-Blocking Processing

### Spring WebFlux
The reactive web framework used to implement non-blocking HTTP endpoints and asynchronous request processing across services.

### Project Reactor
The reactive programming foundation powering the application's asynchronous processing model.

---

## 3. Database & Data Access

### MySQL
The default relational database used for straightforward database operations and general purpose persistence.

### Spring Data R2DBC
The primary reactive database access abstraction, providing reactive repositories and database interaction through R2DBC drivers.

### R2DBC Core APIs
Used when lower level database interaction is required beyond repository abstractions, including direct SQL execution, connection management, and advanced reactive database operations.

---

## 4. Caching & Distributed State

### Reactive Redis
Used for distributed caching and shared state management across microservices, supporting the system's non-blocking architecture.

### Caffeine
An in memory caching library used for local caching and fallback scenarios where maintaining data locally is appropriate.

---

## 5. Messaging & Event-Driven Communication

### Spring for Apache Kafka
Used for asynchronous event messaging and communication between independently deployed services.

---

## 6. Rate Limiting

### Bucket4j
Used to implement token bucket based rate limiting, controlling request frequency and helping protect application endpoints and resources from excessive traffic.

---

## 7. Fault Tolerance & Resilience

### Resilience4j Reactor
Used to introduce reactive fault tolerance flows into asynchronous processing pipelines.

---

## 8. API Gateway & Service Routing

### Spring Cloud Gateway (WebFlux)
Provides the reactive API gateway responsible for incoming request routing and cross cutting gateway concerns.

### Netflix Eureka (Spring Cloud Netflix Eureka)
Used as a service discovery and registration across the microservice architecture.

---

## 9. Authorization

### JSON Web Token (JWT)
Used for stateless authentication and identity propagation, allowing services to validate authenticated requests and establish security contexts without relying on server side HTTP sessions.

---

> **[To Table of Contents](../../README.md)**