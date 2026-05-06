# Mini Digital Banking Platform — Backend

A modular monolith REST API for digital banking operations built with Spring Boot 3, Java 21, and PostgreSQL 15.

## Architecture

```
controller  →  application  →  domain
infrastructure  →  domain
start  →  all modules
```

- **domain** — Pure business logic: entities, value objects, domain events, repository ports
- **application** — Use cases/services orchestrating domain through ports
- **infrastructure** — JPA adapters, Flyway migrations, Spring event publisher
- **controller** — REST controllers, security filter chain, global exception handler
- **start** — Spring Boot entry point, configuration, and integration tests

## Prerequisites

- Java 21+
- Docker (for PostgreSQL and Testcontainers)
- Maven 3.9+ (or use the included wrapper `./mvnw`)

## Quick Start

### 1. Start PostgreSQL

```bash
docker compose up -d postgres
```

### 2. Run the application

```bash
cd app/backend
./mvnw spring-boot:run -pl start -Dspring-boot.run.profiles=dev
```

The API will be available at `http://localhost:8080`.

### 3. Access API Documentation

- **Swagger UI**: http://localhost:8080/swagger-ui.html
- **OpenAPI Spec**: http://localhost:8080/v3/api-docs

## Running Tests

### Unit tests only
```bash
cd app/backend
./mvnw test -pl domain,application,controller
```

### All tests including integration tests (requires Docker)
```bash
cd app/backend
./mvnw verify
```

### Coverage report
```bash
cd app/backend
./mvnw verify
# Reports at: application/target/site/jacoco/index.html
```

## Docker

### Build and run everything
```bash
docker compose up --build
```

### Build image only
```bash
docker build -t minibank:latest .
```

## API Overview

| Method | Endpoint | Auth | Description |
|--------|----------|------|-------------|
| POST | `/api/v1/auth/register` | No | Register new user |
| POST | `/api/v1/auth/login` | No | Login, get JWT |
| GET | `/api/v1/users/me` | JWT | Get current user profile |
| POST | `/api/v1/accounts` | JWT | Create account |
| GET | `/api/v1/accounts` | JWT | List user's accounts |
| GET | `/api/v1/accounts/{id}` | JWT | Get account details |
| POST | `/api/v1/accounts/{id}/deposit` | JWT | Deposit funds |
| POST | `/api/v1/accounts/{id}/withdraw` | JWT | Withdraw funds |
| GET | `/api/v1/accounts/{id}/history` | JWT | Transaction history |
| POST | `/api/v1/transactions/transfer` | JWT + Idempotency | Transfer funds |

## Key Design Decisions

- **BigDecimal everywhere** — No `float`/`double` for monetary values
- **Pessimistic locking** — `SELECT ... FOR UPDATE` serializes balance mutations
- **Deterministic lock ordering** — UUID-sorted lock acquisition prevents deadlocks
- **Idempotency** — Transfer operations use `X-Idempotency-Key` for exactly-once semantics
- **Constructor injection** — No field `@Autowired`
- **Immutable ledger** — Transaction rows record balance-before/after snapshots

## Troubleshooting

### Port 8080 already in use
```bash
# Windows
netstat -ano | findstr :8080
# Linux/Mac
lsof -i :8080
```

### Database connection refused
Ensure PostgreSQL is running:
```bash
docker compose ps
```

### Tests fail with "Could not connect to Docker"
Ensure Docker Desktop is running for Testcontainers.

### Flyway migration errors
Reset the database:
```bash
docker compose down -v
docker compose up -d postgres
```
