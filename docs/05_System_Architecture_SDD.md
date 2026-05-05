# System Architecture & Software Design Document (SDD)
## Mini Digital Banking Platform

---

| Field     | Value                                      |
|-----------|--------------------------------------------|
| Project   | Mini Digital Banking Platform              |
| Version   | 1.0                                        |
| Status    | Draft Done                                 |
| Author    | [Your Name]                                |
| Date      | 2026-05-01                                 |

---

## Document Control

| Version | Date       | Author      | Changes                                    |
|---------|------------|-------------|--------------------------------------------|
| 0.1     | 2026-05-01 | [Your Name] | Initial draft                              |
| 1.0     | 2026-05-01 | [Your Name] | Full SDD — C4 model, flows, ADRs complete  |

---

## Table of Contents

1. [Architecture Goals & Constraints](#1-architecture-goals--constraints)
2. [System Context — C4 Level 1](#2-system-context--c4-level-1)
3. [Container Diagram — C4 Level 2](#3-container-diagram--c4-level-2)
4. [Component Diagram — C4 Level 3](#4-component-diagram--c4-level-3)
5. [Key Sequence Flows](#5-key-sequence-flows)
6. [State Machines](#6-state-machines)
7. [Technology Stack](#7-technology-stack)
8. [Database Design](#8-database-design)
9. [Security Architecture](#9-security-architecture)
10. [Scalability & Resilience](#10-scalability--resilience)
11. [Architecture Decision Records (ADR)](#11-architecture-decision-records)

---

## 1. Architecture Goals & Constraints

### 1.1 Quality Attributes

| Quality Attribute  | Requirement                                                        | Current Approach                                                       |
|--------------------|--------------------------------------------------------------------|------------------------------------------------------------------------|
| **Correctness**    | Transfer must be atomic — no partial state under any failure       | `@Transactional` + DB-level pessimistic row lock on account balance    |
| **Idempotency**    | Duplicate transfer requests must not double-charge                 | `IdempotencyLog` table; lookup before execute; same response replayed  |
| **Security**       | Only authenticated users access protected resources                | JWT Bearer; Spring Security filter chain; resource ownership check     |
| **Observability**  | Every request traceable from log alone                             | Structured SLF4J JSON logging; `correlationId` propagated via MDC      |
| **Testability**    | Service layer fully testable without a running DB                  | Dependency injection; repository interfaces; Mockito in unit tests     |
| **Maintainability**| Modules independent; changes to one don't cascade to others        | Package-by-module structure; no cross-module direct class references   |
| **Deployability**  | Single-command local startup; CI runs on every push                | Docker Compose locally; GitHub Actions on PR + merge                   |
| **Extensibility**  | Monolith splits into microservices without rewriting business logic | Module boundaries drawn on domain seams; interfaces not implementations |

### 1.2 Architecture Constraints

| ID    | Constraint                                                                 |
|-------|----------------------------------------------------------------------------|
| AC-01 | Java 17 + Spring Boot 3.x — no other JVM language                        |
| AC-02 | Relational DB only — PostgreSQL 15+ (MySQL as fallback)                   |
| AC-03 | No in-process state — stateless API, JWT-only auth                        |
| AC-04 | No `float` / `double` for monetary values — `BigDecimal` throughout        |
| AC-05 | Phase 1 ships as a single deployable JAR — no Kubernetes                  |
| AC-06 | Open-source dependencies only — no paid SaaS in Phase 1                   |
| AC-07 | Kafka is optional in Phase 1 — app must work without it                   |

---

## 2. System Context — C4 Level 1

```
╔══════════════════════════════════════════════════════════════════╗
║                         SYSTEM BOUNDARY                         ║
║                                                                  ║
║   ┌──────────┐   REST/HTTPS   ┌──────────────────────────────┐  ║
║   │  Client  │ ─────────────► │                              │  ║
║   │ (Postman │                │   Mini Digital Bank API      │  ║
║   │ /Mobile) │ ◄───────────── │       (Spring Boot)          │  ║
║   └──────────┘   JSON         │                              │  ║
║                               └──────────┬───────────────────┘  ║
║                                          │                       ║
║                          ┌───────────────┼────────────┐         ║
║                          │               │            │         ║
║                          ▼               ▼            ▼         ║
║                   ┌─────────┐    ┌──────────┐  ┌──────────┐    ║
║                   │  RDBMS  │    │  Kafka   │  │  Docker  │    ║
║                   │(PgSQL)  │    │ (Phase 2)│  │ Registry │    ║
║                   └─────────┘    └──────────┘  └──────────┘    ║
║                                                                  ║
╚══════════════════════════════════════════════════════════════════╝
```

### Actors & External Systems

| Actor / System        | Type     | Interaction                                                         |
|-----------------------|----------|---------------------------------------------------------------------|
| **End User / Client** | Person   | Calls REST API via Postman, mobile app, or web client              |
| **PostgreSQL**        | Database | Primary data store; all domain entities persisted here             |
| **Kafka**             | Messaging | Event bus for `TransferCompletedEvent`; Phase 2 only               |
| **GitHub Actions**    | CI/CD    | Triggers on push/PR; runs test → build → image push pipeline       |
| **Docker Registry**   | Infra    | Stores built application image; pulled by deployment target        |
| **AWS EC2 + RDS**     | Cloud    | Production runtime (Phase 3); replaces local Docker + local PgSQL  |

---

## 3. Container Diagram — C4 Level 2

### Phase 1 — Modular Monolith

```
┌───────────────────────────────────────────────────────────────┐
│                    mini-bank (Spring Boot JAR)                │
│                                                               │
│  ┌─────────────┐  ┌─────────────┐  ┌──────────────────────┐  │
│  │ user-module │  │account-mod  │  │  transaction-module  │  │
│  └─────────────┘  └─────────────┘  └──────────────────────┘  │
│                                                               │
│  ┌──────────────────────────────────────────────────────┐     │
│  │            shared / infrastructure layer             │     │
│  │  (security filter, exception handler, logging, MDC)  │     │
│  └──────────────────────────────────────────────────────┘     │
└────────────────────────────┬──────────────────────────────────┘
                             │ JDBC / JPA
                             ▼
                   ┌──────────────────┐
                   │   PostgreSQL 15  │
                   │  (local Docker   │
                   │   / AWS RDS)     │
                   └──────────────────┘
```

### Phase 2 — Microservice Split

```
┌────────────────┐    REST     ┌─────────────────┐
│  user-service  │ ◄─────────► │ account-service  │
│  :8081         │             │ :8082            │
└────────────────┘             └────────┬─────────┘
        ▲                               │ REST
        │ REST                          ▼
        │                    ┌──────────────────────┐
        └────────────────────│ transaction-service  │
                             │ :8083                │
                             └──────────┬───────────┘
                                        │ Kafka publish
                                        ▼
                             ┌──────────────────────┐
                             │ notification-service │
                             │ :8084 (consumer)     │
                             └──────────────────────┘
```

### Container Inventory

| Container               | Technology          | Responsibility                                             | Phase |
|-------------------------|---------------------|------------------------------------------------------------|-------|
| **mini-bank-api**       | Spring Boot 3 JAR   | Single app hosting all modules in Phase 1                  | 1     |
| **user-service**        | Spring Boot 3 JAR   | User registration, login, JWT issuance                     | 2     |
| **account-service**     | Spring Boot 3 JAR   | Account creation, balance reads/writes                     | 2     |
| **transaction-service** | Spring Boot 3 JAR   | Deposit, withdraw, transfer; Kafka publisher               | 2     |
| **notification-service**| Spring Boot 3 JAR   | Kafka consumer; logs / sends notification                  | 2     |
| **postgresql**          | PostgreSQL 15       | Relational data store; one DB per service in Phase 2       | 1+2   |
| **kafka + zookeeper**   | Apache Kafka 3.x    | Async event bus for `TransferCompletedEvent`               | 2     |
| **github-actions**      | GitHub-hosted runner| CI pipeline: test → build → Dockerize → push image         | 1+2   |

---

## 4. Component Diagram — C4 Level 3

### 4.1 User Module

```
┌────────────────────── user-module ───────────────────────────┐
│                                                               │
│  ┌──────────────────┐      ┌──────────────────────────────┐  │
│  │  AuthController  │─────►│      AuthService             │  │
│  │  POST /register  │      │  register(), login()         │  │
│  │  POST /login     │      └───────────┬──────────────────┘  │
│  └──────────────────┘                  │                      │
│                                        │                      │
│  ┌──────────────────┐      ┌───────────▼──────────────────┐  │
│  │  UserController  │─────►│      UserService             │  │
│  │  GET /users/me   │      │  findById(), getProfile()    │  │
│  └──────────────────┘      └───────────┬──────────────────┘  │
│                                        │                      │
│                             ┌──────────▼──────────────────┐  │
│                             │      UserRepository          │  │
│                             │  (JpaRepository<User, UUID>) │  │
│                             └─────────────────────────────-┘  │
└───────────────────────────────────────────────────────────────┘
```

| Component          | Interface            | Responsibility                                      | Dependencies                   |
|--------------------|----------------------|-----------------------------------------------------|--------------------------------|
| `AuthController`   | REST (`/auth/*`)     | Parse request, delegate to service, return response | `AuthService`                  |
| `UserController`   | REST (`/users/me`)   | Resolve caller identity, return profile             | `UserService`                  |
| `AuthService`      | Java interface       | Register user, validate credentials, issue JWT      | `UserRepository`, `JwtService`, `PasswordEncoder` |
| `UserService`      | Java interface       | Load user by ID, enforce ownership                  | `UserRepository`               |
| `JwtService`       | Java class           | Generate JWT, parse claims, validate expiry         | `jjwt` library                 |
| `UserRepository`   | JPA interface        | DB CRUD for `users` table                           | PostgreSQL                     |

---

### 4.2 Account Module

| Component             | Interface          | Responsibility                                         | Dependencies                      |
|-----------------------|--------------------|--------------------------------------------------------|-----------------------------------|
| `AccountController`   | REST (`/accounts`) | Create account, list accounts, get balance             | `AccountService`                  |
| `AccountService`      | Java interface     | Business logic: create, validate ownership, get balance | `AccountRepository`              |
| `AccountRepository`   | JPA interface      | DB CRUD + `findByUserId()` for `accounts` table        | PostgreSQL                        |
| `AccountNumberGen`    | Java component     | Generate unique `ACC-{8char}` account numbers          | `UUID`                            |

---

### 4.3 Transaction Module

```
┌─────────────────────────── transaction-module ────────────────────────────┐
│                                                                            │
│  ┌─────────────────────┐     ┌──────────────────────────────────────────┐ │
│  │ TransactionController│────►│         TransactionService               │ │
│  │ POST .../deposit     │     │ deposit(), withdraw(), transfer()        │ │
│  │ POST .../withdraw    │     └────┬──────────────────┬─────────────────┘ │
│  │ POST .../transfer    │          │                  │                   │
│  │ GET  .../history     │          ▼                  ▼                   │
│  └─────────────────────┘  ┌────────────────┐  ┌───────────────────────┐  │
│                            │AccountRepository│  │ TransactionRepository │  │
│                            │(locked balance) │  │  (append-only write)  │  │
│                            └────────────────┘  └───────────────────────┘  │
│                                                          │                 │
│                                               ┌──────────▼─────────────┐  │
│                                               │  IdempotencyService    │  │
│                                               │  check + store key     │  │
│                                               └────────────────────────┘  │
│                                                          │                 │
│                                               ┌──────────▼─────────────┐  │
│                                               │  EventPublisher        │  │
│                                               │  (Kafka, non-blocking) │  │
│                                               └────────────────────────┘  │
└────────────────────────────────────────────────────────────────────────────┘
```

| Component                 | Interface           | Responsibility                                                    | Dependencies                                  |
|---------------------------|---------------------|-------------------------------------------------------------------|-----------------------------------------------|
| `TransactionController`   | REST                | Route deposit/withdraw/transfer/history requests                  | `TransactionService`                          |
| `TransactionService`      | Java interface      | Core financial logic; orchestrate all sub-steps                   | `AccountRepository`, `TransactionRepository`, `IdempotencyService`, `EventPublisher` |
| `TransactionRepository`   | JPA interface       | Append transaction records; paginated history query               | PostgreSQL                                    |
| `IdempotencyService`      | Java component      | Check duplicate key before processing; store key after success    | `IdempotencyLogRepository`                    |
| `EventPublisher`          | Java interface      | Publish `TransferCompletedEvent` to Kafka; swallows publish errors | `KafkaTemplate` (optional)                   |
| `AccountRepository`       | JPA interface       | `findByIdWithLock()` — SELECT FOR UPDATE during transfer          | PostgreSQL                                    |

---

### 4.4 Shared / Infrastructure Layer

| Component              | Responsibility                                                               |
|------------------------|------------------------------------------------------------------------------|
| `JwtAuthFilter`        | Intercepts every request; extracts + validates JWT; sets SecurityContext     |
| `GlobalExceptionHandler` | `@ControllerAdvice`; maps all exceptions → standard error response JSON    |
| `CorrelationIdFilter`  | Generates or reads `X-Correlation-Id`; writes to MDC for log propagation    |
| `RequestLoggingFilter` | Logs method, path, status, duration on every request completion             |
| `SecurityConfig`       | Defines public vs protected route rules; disables CSRF; stateless session   |
| `AuditInterceptor`     | Stamps `createdAt` / `updatedAt` on all JPA entities via `@EntityListeners` |

---

## 5. Key Sequence Flows

### 5.1 User Registration

```
Client          AuthController      AuthService         UserRepository
  │                   │                  │                    │
  │ POST /register    │                  │                    │
  │──────────────────►│                  │                    │
  │                   │ register(req)    │                    │
  │                   │─────────────────►│                    │
  │                   │                  │ existsByEmail()    │
  │                   │                  │───────────────────►│
  │                   │                  │◄───────────────────│
  │                   │                  │ [if exists → 409]  │
  │                   │                  │                    │
  │                   │                  │ BCrypt.hash(pwd)   │
  │                   │                  │──────────────────  │
  │                   │                  │                    │
  │                   │                  │ save(user)         │
  │                   │                  │───────────────────►│
  │                   │                  │◄───────────────────│
  │                   │◄─────────────────│                    │
  │ 201 {userId}      │                  │                    │
  │◄──────────────────│                  │                    │
```

---

### 5.2 Money Transfer (Critical Path)

```
Client        TransactionController   TransactionService   IdempotencyService  AccountRepo(lock)  TxRepo  EventPublisher
  │                    │                     │                    │                  │              │          │
  │ POST /transfer     │                     │                    │                  │              │          │
  │ X-Idempotency-Key  │                     │                    │                  │              │          │
  │───────────────────►│                     │                    │                  │              │          │
  │                    │ transfer(cmd)        │                    │                  │              │          │
  │                    │────────────────────►│                    │                  │              │          │
  │                    │                     │ checkKey(key)      │                  │              │          │
  │                    │                     │───────────────────►│                  │              │          │
  │                    │                     │  [if found → 200 replay]              │              │          │
  │                    │                     │◄───────────────────│                  │              │          │
  │                    │                     │                    │                  │              │          │
  │                    │                     │  ╔═══════════════ @Transactional ════════════════╗  │          │
  │                    │                     │  ║                 │                  │           ║  │          │
  │                    │                     │  ║ lock(fromAccId) │                  │           ║  │          │
  │                    │                     │  ║─────────────────────────────────── SELECT FOR UPDATE        │
  │                    │                     │  ║ lock(toAccId)   │                  │           ║  │          │
  │                    │                     │  ║─────────────────────────────────── SELECT FOR UPDATE        │
  │                    │                     │  ║                 │                  │           ║  │          │
  │                    │                     │  ║ validate balance│                  │           ║  │          │
  │                    │                     │  ║ [if fail → 422 INSUFFICIENT_BALANCE]          ║  │          │
  │                    │                     │  ║                 │                  │           ║  │          │
  │                    │                     │  ║ deduct sender   │                  │           ║  │          │
  │                    │                     │  ║ add receiver    │                  │           ║  │          │
  │                    │                     │  ║─────────────────────────────────────────────────────────► save(tx_debit)
  │                    │                     │  ║─────────────────────────────────────────────────────────► save(tx_credit)
  │                    │                     │  ║ storeKey(key)   │                  │           ║  │          │
  │                    │                     │  ║───────────────►(idempotency_log)  │           ║  │          │
  │                    │                     │  ╚═══════════════ COMMIT ══════════════════════════╝  │          │
  │                    │                     │                    │                  │              │          │
  │                    │                     │ publishEvent()     │                  │              │          │
  │                    │                     │────────────────────────────────────────────────────────────────►│
  │                    │                     │  [try-catch: failure here does NOT rollback transfer]           │
  │                    │◄────────────────────│                    │                  │              │          │
  │ 201 {transferId}   │                     │                    │                  │              │          │
  │◄───────────────────│                     │                    │                  │              │          │
```

**Why this flow matters — interview talking points:**

- The `@Transactional` boundary wraps only the DB operations. Kafka publish is **outside** the transaction boundary on purpose — Kafka failure does not rollback the transfer.
- `SELECT FOR UPDATE` (pessimistic lock) on both accounts prevents race conditions where two concurrent transfers from the same account both read the same balance before either writes.
- Idempotency key is stored **inside** the transaction — if the transaction rolls back, the key is not stored, so the next retry is correctly treated as a new attempt.
- Lock ordering is always `min(accountId, otherAccountId)` first to prevent deadlock between two concurrent reverse transfers.

---

### 5.3 JWT Authentication Filter (Every Protected Request)

```
Client         JwtAuthFilter         JwtService        SecurityContext
  │                  │                    │                  │
  │ GET /accounts    │                    │                  │
  │ Authorization:   │                    │                  │
  │ Bearer <token>   │                    │                  │
  │─────────────────►│                    │                  │
  │                  │ extractToken()     │                  │
  │                  │───────────────────►│                  │
  │                  │ validateToken()    │                  │
  │                  │───────────────────►│                  │
  │                  │ [if invalid → 401 UNAUTHORIZED]       │
  │                  │                    │                  │
  │                  │ extractClaims()    │                  │
  │                  │ {userId, role}     │                  │
  │                  │───────────────────►│                  │
  │                  │◄───────────────────│                  │
  │                  │                    │                  │
  │                  │ setAuthentication({userId, role})     │
  │                  │──────────────────────────────────────►│
  │                  │                    │                  │
  │                  │ chain.doFilter()   │                  │
  │ → next handler   │                    │                  │
```

---

## 6. State Machines

### 6.1 Account Status

```
         ┌──────────────────────────────────────┐
         │                                      │
   POST /accounts                       Admin: suspend
         │                                      │
         ▼                                      │
    ┌─────────┐    Admin: suspend    ┌───────────────┐
    │ ACTIVE  │───────────────────► │  SUSPENDED    │
    │         │◄─────────────────── │               │
    └────┬────┘    Admin: reactivate └───────────────┘
         │
         │ Admin: close
         ▼
    ┌─────────┐
    │ CLOSED  │  (terminal — no transitions out)
    └─────────┘
```

| From        | To          | Trigger             | Guard                                 | Effect                                   |
|-------------|-------------|---------------------|---------------------------------------|------------------------------------------|
| —           | `ACTIVE`    | Account created     | User authenticated                    | Balance = 0; accountNumber assigned      |
| `ACTIVE`    | `SUSPENDED` | Admin suspend       | Account has no pending transactions   | All new transactions rejected with 422  |
| `SUSPENDED` | `ACTIVE`    | Admin reactivate    | —                                     | Transactions allowed again              |
| `ACTIVE`    | `CLOSED`    | Admin close         | Balance = 0                           | Terminal; no further state changes      |
| `SUSPENDED` | `CLOSED`    | Admin close         | Balance = 0                           | Terminal                                |

---

### 6.2 Transaction Lifecycle

```
    [Request received]
           │
           ▼
    ┌─────────────┐      Idempotency match     ┌────────────┐
    │  INITIATED  │────────────────────────────► REPLAYED   │ (200 returned)
    └──────┬──────┘                            └────────────┘
           │ Validation pass
           ▼
    ┌─────────────┐      Validation fail       ┌────────────┐
    │  VALIDATING │────────────────────────────► REJECTED   │ (422 returned)
    └──────┬──────┘                            └────────────┘
           │ DB transaction begin
           ▼
    ┌─────────────┐      DB error / exception  ┌────────────┐
    │  EXECUTING  │────────────────────────────► ROLLED_BACK│ (500 returned)
    └──────┬──────┘                            └────────────┘
           │ COMMIT
           ▼
    ┌─────────────┐
    │  COMPLETED  │  (immutable — record persisted)
    └─────────────┘
```

Transactions are **immutable** once `COMPLETED`. No UPDATE or DELETE is ever issued on the `transactions` table.

---

## 7. Technology Stack

| Layer                | Technology              | Version    | Rationale                                                          |
|----------------------|-------------------------|------------|--------------------------------------------------------------------|
| **Language**         | Java                    | 17 LTS     | Long-term support; records, sealed classes, text blocks            |
| **Framework**        | Spring Boot             | 3.2.x      | Production standard; auto-config; Actuator; native image ready     |
| **Security**         | Spring Security         | 6.x        | Filter chain; JWT integration; method-level `@PreAuthorize`        |
| **JWT**              | jjwt (io.jsonwebtoken)  | 0.12.x     | Widely used; clean builder API; HS256 signing                      |
| **ORM**              | Spring Data JPA + Hibernate | 6.x    | Repository abstraction; avoids raw SQL boilerplate; type-safe      |
| **DB Migration**     | Flyway                  | 10.x       | Versioned SQL scripts; reproducible schema; CI-safe                |
| **Database**         | PostgreSQL               | 15+        | ACID guarantees; `SELECT FOR UPDATE`; `DECIMAL` precision          |
| **Validation**       | Jakarta Validation (Bean Validation 3.0) | — | `@Valid`, `@NotBlank`, `@DecimalMin` on DTOs              |
| **Messaging**        | Apache Kafka            | 3.6.x      | Phase 2; high-throughput; durable; consumer group offset mgmt      |
| **Logging**          | SLF4J + Logback         | —          | MDC for correlationId; JSON appender for structured logs           |
| **Testing — Unit**   | JUnit 5 + Mockito       | —          | Standard Spring test stack; `@ExtendWith(MockitoExtension.class)` |
| **Testing — Integration** | Spring Boot Test + Testcontainers | — | Full Spring context; real PostgreSQL in Docker for integration tests |
| **Coverage**         | JaCoCo                  | 0.8.x      | CI gate; ≥80% instruction coverage on service layer                |
| **API Docs**         | Springdoc OpenAPI       | 2.x        | Phase 3; Swagger UI at `/swagger-ui.html`                          |
| **Containerization** | Docker + Docker Compose | 24+        | Dev parity; compose brings up app + PgSQL + Kafka locally          |
| **CI/CD**            | GitHub Actions          | —          | On push/PR: `test → build → dockerize → push image`               |
| **Cloud**            | AWS EC2 + RDS           | —          | Phase 3; EC2 for compute; RDS PostgreSQL for managed DB            |
| **Monitoring**       | Spring Actuator         | via Boot   | `/health`, `/info`, `/metrics`; ready for Prometheus scrape        |

---

## 8. Database Design

### 8.1 Entity Relationship Diagram

```
┌──────────────────────┐         ┌────────────────────────────┐
│        users         │         │         accounts           │
├──────────────────────┤         ├────────────────────────────┤
│ id          UUID PK  │────────►│ id            UUID PK      │
│ email       VARCHAR  │  1  N   │ user_id       UUID FK      │
│ password_hash VARCHAR│         │ account_number VARCHAR UNIQ│
│ full_name   VARCHAR  │         │ balance    DECIMAL(19,4)   │
│ status      VARCHAR  │         │ currency      VARCHAR(3)   │
│ created_at  TIMESTAMP│         │ status        VARCHAR      │
│ updated_at  TIMESTAMP│         │ created_at    TIMESTAMP    │
└──────────────────────┘         │ updated_at    TIMESTAMP    │
                                 └──────────────┬─────────────┘
                                                │
                                                │ 1
                                                │
                                                ▼ N
                                 ┌────────────────────────────┐
                                 │       transactions         │
                                 ├────────────────────────────┤
                                 │ id             UUID PK     │
                                 │ account_id     UUID FK     │
                                 │ type           VARCHAR     │
                                 │ amount      DECIMAL(19,4)  │
                                 │ balance_before DECIMAL(19,4│
                                 │ balance_after  DECIMAL(19,4│
                                 │ counterpart_id UUID NULL   │
                                 │ reference      VARCHAR     │
                                 │ created_at     TIMESTAMP   │
                                 └────────────────────────────┘

                   ┌─────────────────────────────────────────┐
                   │          idempotency_log                 │
                   ├─────────────────────────────────────────┤
                   │ idempotency_key   VARCHAR PK             │
                   │ transaction_id    UUID FK → transactions │
                   │ response_snapshot TEXT (JSON)           │
                   │ created_at        TIMESTAMP              │
                   └─────────────────────────────────────────┘
```

### 8.2 Key Design Decisions

| Decision                                       | Rationale                                                                |
|------------------------------------------------|--------------------------------------------------------------------------|
| `DECIMAL(19,4)` for all monetary columns       | No floating-point rounding; sufficient range for any practical currency  |
| `transactions` is append-only                  | Financial audit trail must be immutable; no UPDATE/DELETE ever issued    |
| `SELECT FOR UPDATE` on balance during transfer | Prevents lost update in concurrent transactions from same account        |
| `idempotency_log` stores response snapshot     | Replay returns byte-identical response without re-executing logic        |
| All IDs are UUID v4                            | No sequential ID guessing; distributed-safe if services split in Phase 2 |
| Flyway for migrations                          | Schema changes are versioned, reviewable, and CI-reproducible            |

### 8.3 Critical Indexes

| Table              | Index                                    | Type    | Reason                                    |
|--------------------|------------------------------------------|---------|-------------------------------------------|
| `users`            | `idx_users_email`                        | UNIQUE  | Login lookup + duplicate email check      |
| `accounts`         | `idx_accounts_user_id`                   | B-TREE  | List accounts by user                     |
| `accounts`         | `idx_accounts_account_number`            | UNIQUE  | Account number uniqueness                 |
| `transactions`     | `idx_transactions_account_id_created_at` | B-TREE  | Paginated history query sorted by time    |
| `idempotency_log`  | `idempotency_key` (PK)                   | UNIQUE  | O(1) duplicate key lookup                 |

---

## 9. Security Architecture

### 9.1 Authentication & Authorization Model

```
                    ┌───────────────────────────────┐
  Every request ───►│       JwtAuthFilter            │
                    │  1. Extract Bearer token       │
                    │  2. Validate signature + expiry │
                    │  3. Parse {userId, role}       │
                    │  4. Set SecurityContext        │
                    └───────────────┬───────────────┘
                                    │
                    ┌───────────────▼───────────────┐
                    │       Spring Security          │
                    │  Public routes: /auth/**, /actuator/health │
                    │  Protected routes: everything else         │
                    └───────────────┬───────────────┘
                                    │
                    ┌───────────────▼───────────────┐
                    │    Resource Ownership Check    │
                    │  In every service method:      │
                    │  caller.userId == resource.userId │
                    │  → 403 FORBIDDEN if mismatch  │
                    └───────────────────────────────┘
```

### 9.2 Security Controls

| Control                         | Implementation                                                              |
|---------------------------------|-----------------------------------------------------------------------------|
| **Password hashing**            | BCrypt cost factor 12; never stored or returned in plaintext               |
| **JWT signing**                 | HS256 with secret from environment variable; never hardcoded               |
| **Token expiry**                | 3600 seconds (1 hour); no refresh in Phase 1                               |
| **HTTPS**                       | TLS terminated at load balancer or reverse proxy (Phase 3)                 |
| **SQL injection prevention**    | JPA parameterized queries; no native SQL string concatenation              |
| **Input validation**            | `@Valid` on all request DTOs; `@DecimalMin`, `@NotBlank`, `@Email`          |
| **Sensitive field exclusion**   | `password_hash` never in any DTO or JSON serialization (`@JsonIgnore`)     |
| **No user enumeration**         | Login always returns `INVALID_CREDENTIALS` regardless of which field fails |
| **Secrets management**          | DB credentials, JWT secret read from env vars; Docker secrets in Phase 2  |
| **CSRF**                        | Disabled — stateless JWT API; no session cookies                           |
| **Rate limiting**               | Phase 3: `Bucket4j` per-user per-endpoint token bucket                     |

---

## 10. Scalability & Resilience

### 10.1 Stateless API Design

The API has no in-process session state. Every request carries its own identity via JWT. This means:
- Any number of instances can serve the same user — no sticky sessions needed
- Horizontal scaling is a `docker service scale` command, nothing more

### 10.2 Concurrency Safety

The most dangerous race condition is two concurrent withdrawals reading the same balance before either writes:

```
Thread A: read balance=1000, proceed (haven't written yet)
Thread B: read balance=1000, proceed (sees old value)
Thread A: write balance=900
Thread B: write balance=900  ← Lost update: should be 800
```

**Solution:** `@Lock(LockModeType.PESSIMISTIC_WRITE)` on the balance-read query inside the `@Transactional` method. This translates to `SELECT ... FOR UPDATE` at the DB level, serializing concurrent access to the same row.

**Lock ordering for deadlock prevention:** When transferring A→B, always lock the account with the lower UUID first. This ensures A→B and B→A concurrent transfers acquire locks in the same order, preventing circular wait.

### 10.3 Kafka Resilience (Phase 2)

| Scenario                         | Behavior                                                               |
|----------------------------------|------------------------------------------------------------------------|
| Kafka broker unavailable         | `EventPublisher` catches exception; logs warning; transfer returns 201 |
| Notification-service consumer down | Kafka retains message on topic (7-day retention); consumed on restart |
| Duplicate Kafka message delivery | Consumer is idempotent — logs notification, checks txId before acting  |
| Transactional outbox (Phase 2+)  | Write event to `outbox` table in same transaction; relay process polls and publishes |

### 10.4 Failure Modes & Recovery

| Failure                              | Impact                                  | Recovery                                           |
|--------------------------------------|-----------------------------------------|----------------------------------------------------|
| App crash mid-transfer (before COMMIT) | DB transaction auto-rolls back; no money moved | Client retries with same idempotencyKey          |
| App crash after COMMIT, before response | Transfer succeeded in DB               | Client retries → idempotency replay → 200 returned |
| DB connection timeout during transfer | Spring throws exception; `@Transactional` rolls back | Client retries with same key                 |
| RDS failover (Phase 3)               | ~30s downtime during failover           | Spring connection pool retries; app recovers automatically |

---

## 11. Architecture Decision Records

### ADR-001 — Modular Monolith before Microservices

| Field       | Detail                                                                                    |
|-------------|-------------------------------------------------------------------------------------------|
| **Status**  | Accepted                                                                                  |
| **Context** | Project starts as a portfolio piece for a fintech intern role. Microservices at day one would obscure domain logic behind network complexity, making the codebase harder to reason about and interview on. |
| **Decision** | Phase 1 ships as a modular monolith: one deployable JAR, three internal modules (user, account, transaction) with no cross-module direct class references — only via service interfaces. |
| **Consequences** | (+) Domain logic is clear and directly testable. (+) Module boundaries are proven before network is introduced. (+) Easier to run locally. (-) No distributed system experience until Phase 2. |
| **Phase 2 path** | Split on proven seams: user-service, account-service, transaction-service. The interfaces don't change — only the transport layer is added. |

---

### ADR-002 — Pessimistic Locking for Transfer Consistency

| Field       | Detail                                                                                    |
|-------------|-------------------------------------------------------------------------------------------|
| **Status**  | Accepted                                                                                  |
| **Context** | A transfer must debit sender and credit receiver atomically. Concurrent transfers from the same account can cause lost updates without coordination. Two strategies exist: optimistic locking (version column + retry) and pessimistic locking (SELECT FOR UPDATE). |
| **Decision** | Use pessimistic locking (`SELECT FOR UPDATE`) on account balance reads inside the transfer transaction. |
| **Rationale** | Optimistic locking requires retry logic and produces user-visible errors under contention. For a banking core where correctness is paramount and contention per-account is low (a single user rarely sends two transfers simultaneously), pessimistic locking is simpler, correct, and has negligible performance cost. |
| **Consequences** | (+) Zero risk of lost update. (+) No retry complexity in service code. (-) Slightly reduced throughput for high-contention accounts (acceptable at this scale). |

---

### ADR-003 — Idempotency Key in Idempotency Table (not Redis)

| Field       | Detail                                                                                    |
|-------------|-------------------------------------------------------------------------------------------|
| **Status**  | Accepted                                                                                  |
| **Context** | Transfer idempotency requires storing a key and checking it before each execution. Redis is the common choice for this. PostgreSQL is an alternative. |
| **Decision** | Store idempotency keys in the `idempotency_log` table in the same PostgreSQL database. The key check and the transfer are in the same DB transaction. |
| **Rationale** | Storing the key in Redis separate from the DB creates a distributed transaction problem: the DB transfer could succeed while the Redis write fails, making the key lookup unreliable. By storing the key in the same DB transaction, atomicity is guaranteed — if the transfer rolls back, the key is not stored; if it commits, the key is stored. Phase 3 can migrate to Redis if latency becomes a concern. |
| **Consequences** | (+) True atomicity between transfer and key storage. (+) No Redis dependency in Phase 1. (-) Table cleanup required (TTL via scheduled job). |

---

### ADR-004 — BigDecimal for All Monetary Values

| Field       | Detail                                                                                    |
|-------------|-------------------------------------------------------------------------------------------|
| **Status**  | Accepted                                                                                  |
| **Context** | Java offers `double`, `float`, and `BigDecimal` for numeric computation. |
| **Decision** | `BigDecimal` with `RoundingMode.HALF_EVEN` is used exclusively for all monetary values throughout the stack. `double` and `float` are forbidden. |
| **Rationale** | Binary floating-point cannot represent `0.1` exactly. Summing thousands of float transactions produces cumulative rounding errors — a catastrophic flaw in any financial system. `BigDecimal` provides arbitrary precision decimal arithmetic. `HALF_EVEN` (banker's rounding) minimizes statistical bias in rounding. |
| **Consequences** | (+) Correct arithmetic at all scales. (+) Matches `DECIMAL(19,4)` DB type exactly. (-) Slightly more verbose code; performance negligible at this scale. |

---

### ADR-005 — Kafka Publish Outside @Transactional Boundary

| Field       | Detail                                                                                    |
|-------------|-------------------------------------------------------------------------------------------|
| **Status**  | Accepted                                                                                  |
| **Context** | After a successful transfer, a `TransferCompletedEvent` must be published to Kafka for notification-service. The question is whether this publish should be inside or outside the `@Transactional` block. |
| **Decision** | The Kafka publish happens **after** the `@Transactional` method returns — outside the DB transaction boundary. Publish failures are caught and logged; they do not cause a transfer rollback. |
| **Rationale** | Including Kafka publish inside the DB transaction creates coupling between financial correctness (DB commit) and notification delivery (Kafka broker availability). If Kafka is down, transfers would fail — unacceptable. The transfer must succeed regardless of notification infrastructure. The tradeoff is at-most-once Kafka delivery. Phase 2 mitigates this with the Transactional Outbox pattern. |
| **Phase 2 upgrade** | Transactional Outbox: write event to `outbox` table in the same DB transaction; a relay process polls the table and publishes to Kafka, providing at-least-once guaranteed delivery. |

---

*System Architecture v1.0 — Mini Digital Banking Platform — GoTymeX Internship Portfolio*
