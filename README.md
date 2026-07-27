# TaskFlow API

A task management REST API built with **Spring Boot 3** and **Java 17**, demonstrating a JWT-secured backend with a PostgreSQL persistence layer, containerized for deployment.

## Features

- **JWT authentication** — stateless register/login flow using `jjwt`, with a custom `OncePerRequestFilter` validating tokens on every request.
- **Owner-scoped REST API** — full CRUD on tasks, where every query is scoped to the authenticated user (no user can read or modify another user's tasks).
- **Spring Data JPA / PostgreSQL** — entity relationships (`User` 1—N `Task`), pagination, and filtering by task status.
- **Layered architecture** — controller → service → repository, with DTOs (Java records) separating the API contract from persistence entities.
- **Centralized error handling** — `@RestControllerAdvice` returning consistent JSON error bodies with proper HTTP status codes.
- **Observability** — Spring Boot Actuator health endpoint exposed for container/orchestration health checks.
- **Containerized** — multi-stage `Dockerfile` (Maven build → slim JRE runtime) plus `docker-compose.yml` wiring the API to a Postgres container.
- **Tested** — unit tests for the JWT service and task service (JUnit 5, Mockito, AssertJ), using H2 in-memory DB for the test profile.

## Tech stack

Java 17 · Spring Boot 3 (Web, Security, Data JPA, Validation, Actuator) · PostgreSQL · JWT (jjwt) · Maven · Docker & Docker Compose · JUnit 5 / Mockito

## Running locally with Docker Compose

```bash
docker compose up --build
```

The API will be available at `http://localhost:8080`.

## API overview

| Method | Endpoint             | Auth required | Description                 |
|--------|-----------------------|:---:|------------------------------|
| POST   | `/api/auth/register`  | No  | Create an account, returns a JWT |
| POST   | `/api/auth/login`     | No  | Authenticate, returns a JWT |
| POST   | `/api/tasks`           | Yes | Create a task |
| GET    | `/api/tasks?status=TODO&page=0&size=10` | Yes | List the current user's tasks, paginated, optional status filter |
| GET    | `/api/tasks/{id}`      | Yes | Get one task (must be owned by caller) |
| PATCH  | `/api/tasks/{id}`      | Yes | Partially update a task |
| DELETE | `/api/tasks/{id}`      | Yes | Delete a task |

Authenticated requests must include `Authorization: Bearer <token>`.

### Example

```bash
# Register
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{"fullName":"Mohamed Ibrahim","email":"mohamed@example.com","password":"strongpassword123"}'

# Create a task (use the token returned above)
curl -X POST http://localhost:8080/api/tasks \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer <TOKEN>" \
  -d '{"title":"Finish CV","description":"Update with new project"}'
```

## Running tests

```bash
mvn test
```

## Project structure

```
src/main/java/com/mohamed/taskflow/
├── config/         # SecurityConfig
├── controller/      # AuthController, TaskController
├── dto/             # Request/response records
├── entity/          # User, Task, Role, TaskStatus
├── exception/        # Custom exceptions + global handler
├── repository/       # Spring Data JPA repositories
├── security/          # JwtService, JwtAuthFilter, UserDetailsServiceImpl
└── service/           # AuthService, TaskService
```

## What this project was built to demonstrate

This project was built specifically to practice the backend patterns used in production Spring Boot services: stateless JWT auth, layered architecture, owner-scoped data access, centralized error handling, and containerized deployment. Message queues (Kafka/RabbitMQ) and cloud deployment (AWS/GCP/K8s) are natural next steps for extending it.
