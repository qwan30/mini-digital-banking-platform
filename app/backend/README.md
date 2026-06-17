# Mini Digital Banking Platform Backend

A modular monolith REST API for digital banking operations built with Spring Boot 3.3.5, Java 17, and PostgreSQL 15.

## Architecture

```text
controller -> application -> domain
infrastructure -> domain
start -> all modules
```

- `domain`: business entities, value objects, domain events, and repository ports
- `application`: use cases and services orchestrating domain behavior through ports
- `infrastructure`: JPA adapters, Flyway migrations, and persistence integration
- `controller`: REST controllers, security filter chain, API envelopes, and exception handling
- `start`: Spring Boot entry point, runtime configuration, and integration tests

## Prerequisites

- Java 17+
- Maven 3.9+
- Docker Desktop for PostgreSQL and Testcontainers-backed integration tests

## Quick Start

### Start PostgreSQL

```powershell
docker compose up -d postgres
```

### Run The Application

```powershell
cd app/backend
mvn spring-boot:run -pl start -Dspring-boot.run.profiles=dev
```

The API is available at `http://localhost:8080/api/v1`.

### API Documentation

- Swagger UI: `http://localhost:8080/swagger-ui.html`
- OpenAPI JSON: `http://localhost:8080/v3/api-docs`

## Running Tests

```powershell
# Unit/controller slice
cd app/backend
mvn test -pl domain,application,controller -q

# Full verification, including integration tests
cd app/backend
mvn verify -q
```

## Docker

```powershell
# From the repository root
docker compose up --build
```

## API Overview

| Method | Endpoint | Auth | Description |
|--------|----------|------|-------------|
| POST | `/api/v1/auth/register` | Public | Register a customer user |
| POST | `/api/v1/auth/login` | Public | Login and receive access/refresh tokens |
| POST | `/api/v1/auth/refresh` | Public refresh token | Rotate refresh token and receive a fresh token pair |
| POST | `/api/v1/auth/logout` | Public refresh token | Revoke submitted refresh token |
| GET | `/api/v1/users/me` | JWT | Get current user profile |
| POST | `/api/v1/accounts` | JWT | Create account |
| GET | `/api/v1/accounts` | JWT | List owned accounts |
| GET | `/api/v1/accounts/{id}` | JWT | Get owned account details |
| POST | `/api/v1/accounts/{id}/deposit` | JWT | Deposit funds |
| POST | `/api/v1/accounts/{id}/withdraw` | JWT | Withdraw funds |
| GET | `/api/v1/accounts/{id}/transactions` | JWT | Transaction history |
| POST | `/api/v1/transactions/transfer` | JWT + idempotency | Transfer funds |
| GET | `/api/v1/admin/users` | Admin JWT | List users |
| GET | `/api/v1/admin/accounts` | Admin JWT | List accounts |
| PATCH | `/api/v1/admin/accounts/{accountId}/status` | Admin JWT | Change account status with reason |

## Key Design Decisions

- BigDecimal money values avoid float/double rounding errors.
- Pessimistic locking serializes balance mutations.
- Deterministic lock ordering prevents common transfer deadlocks.
- Transfer operations use `X-Idempotency-Key` for retry-safe behavior.
- Transaction rows are append-only ledger evidence with before/after balances.
- Refresh tokens are stored server-side and rotate on refresh.
- Audit writes record auth/session, money movement, and admin account status actions.

## Current Boundaries

- Domain/application enforce VND-only account currency; a database check constraint remains optional hardening.
- Backend admin user/account/status endpoints exist.
- Dedicated audit writes exist; admin audit-log read endpoint remains planned.
- Frontend admin routes are not present in current source.
