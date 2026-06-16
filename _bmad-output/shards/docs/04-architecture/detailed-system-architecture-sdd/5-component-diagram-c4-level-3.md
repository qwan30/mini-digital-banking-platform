# 5. Component Diagram — C4 Level 3

## 5.1 User Module Components

```
┌──────────────────────── controller/ ──────────────────────────┐
│  ┌──────────────────┐      REST Endpoints                     │
│  │  AuthController  │─────►  POST /auth/register              │
│  │                  │      POST /auth/login                   │
│  └────────┬─────────┘                                         │
└───────────┼──────────────────────────────────────────────────┘
            │ calls
┌───────────▼──────────── application/ ──────────────────────────┐
│  ┌──────────────────┐                                          │
│  │  AuthService     │  register(email, password, fullName)     │
│  │                  │  login(email, password)                  │
│  │  UserService     │  getUserProfile(userId)                  │
│  └────────┬─────────┘                                          │
└───────────┼──────────────────────────────────────────────────┘
            │ implements business logic using
┌───────────▼──────────── domain/ ──────────────────────────────┐
│  ┌──────────────────┐                                         │
│  │  User (Aggregate)│  userId, email, passwordHash, fullName  │
│  │  UserEvent       │  UserRegistered, UserLoggedIn           │
│  └────────────────────────────────────────────────────────────┘
└──────────────────────────────────────────────────────────────┘
            ↑ persisted by
┌───────────┴──────────── infrastructure/ ───────────────────────┐
│  ┌──────────────────┐                                         │
│  │  UserRepository  │  findByEmail(), save(), findById()      │
│  │  UserEntity      │  JPA mapping to `users` table           │
│  └────────┬─────────┘                                         │
└───────────┼──────────────────────────────────────────────────┘
            │ queries
┌───────────▼──────────────────────────────────────────────────┐
│  PostgreSQL Table: `users`                                   │
│  - id (UUID primary key)                                     │
│  - email (unique)                                            │
│  - password_hash (bcrypt)                                    │
│  - full_name                                                 │
│  - created_at, updated_at                                    │
└──────────────────────────────────────────────────────────────┘
```

## 5.2 Transaction Module Components (CORE)

```
┌──────────────────────── controller/ ──────────────────────────┐
│  ┌──────────────────┐                                         │
│  │TransferController│─────►  POST /api/transactions/transfer  │
│  └────────┬─────────┘                                         │
└───────────┼──────────────────────────────────────────────────┘
            │ calls
┌───────────▼──────────── application/ ──────────────────────────┐
│  ┌──────────────────────────────────────┐                     │
│  │    TransferService (Core Logic ⭐)   │                     │
│  │                                      │                     │
│  │  @Transactional(                     │                     │
│  │    isolation=SERIALIZABLE,           │                     │
│  │    propagation=REQUIRED              │                     │
│  │  )                                   │                     │
│  │  transfer(TransferCommand):          │                     │
│  │    1. Check idempotency log          │                     │
│  │    2. Lock both accounts (pessimistic)│                     │
│  │    3. Verify balance sufficiency     │                     │
│  │    4. Debit source, credit target    │                     │
│  │    5. Record in idempotency log      │                     │
│  │    6. Publish TransferCompleted event│                     │
│  │                                      │                     │
│  └────────┬─────────────────────────────┘                     │
└───────────┼──────────────────────────────────────────────────┘
            │ implements
┌───────────▼──────────── domain/ ──────────────────────────────┐
│  ┌──────────────────────────────────────┐                     │
│  │  Transfer (Aggregate Root)           │                     │
│  │  - transferId: UUID                  │                     │
│  │  - fromAccountId: UUID               │                     │
│  │  - toAccountId: UUID                 │                     │
│  │  - amount: BigDecimal                │                     │
│  │  - status: PENDING | SUCCESS | FAILED│                     │
│  │                                      │                     │
│  │  TransferCommand (Command)           │                     │
│  │  - fromAccountId, toAccountId, amount│                     │
│  │  - idempotencyKey: String            │                     │
│  │                                      │                     │
│  │  TransferCompleted (Domain Event)    │                     │
│  │  - transferId, fromId, toId, amount  │                     │
│  │  - completedAt: Instant              │                     │
│  │                                      │                     │
│  │  IdempotencyKey (Value Object)       │                     │
│  │  - ensures safe retries              │                     │
│  └──────────────────────────────────────┘                     │
└──────────────────────────────────────────────────────────────┘
            ↑ persisted by
┌───────────┴──────────── infrastructure/ ───────────────────────┐
│  ┌──────────────────────────────────────┐                     │
│  │  TransferRepository                  │                     │
│  │  - findByIdForUpdate() [pessimistic] │                     │
│  │  - save()                            │                     │
│  │                                      │                     │
│  │  IdempotencyLogRepository            │                     │
│  │  - findByKey()                       │                     │
│  │  - save()                            │                     │
│  │                                      │                     │
│  │  TransferEntity, IdempotencyLogEntity│                     │
│  │  - JPA mappings                      │                     │
│  │  - Database constraints              │                     │
│  │                                      │                     │
│  │  @Lock(LockModeType.PESSIMISTIC_WRITE)│                     │
│  │  - Acquired at repository level      │                     │
│  │                                      │                     │
│  └────────┬─────────────────────────────┘                     │
└───────────┼──────────────────────────────────────────────────┘
            │ queries with locking
┌───────────▼──────────────────────────────────────────────────┐
│  PostgreSQL Tables:                                          │
│  - accounts (with balance LOCKED during transfer)            │
│  - transactions (audit trail)                                │
│  - idempotency_log (duplicate detection)                     │
└──────────────────────────────────────────────────────────────┘
```

## 5.3 Module Dependency Graph

| Component          | Interface            | Responsibility                                      | Dependencies                   |
|--------------------|----------------------|-----------------------------------------------------|--------------------------------|
| `AuthController`   | REST (`/auth/*`)     | Parse request, delegate to service                 | `AuthService`                  |
| `AuthService`      | Java interface       | Register, login, validate, issue JWT                | `UserRepository`, `JwtProvider`|
| `User` (Domain)    | Aggregate Root       | User identity, password hash                        | None                           |
| `UserRepository`   | Spring Data JPA      | CRUD operations on users                            | `UserEntity`, PostgreSQL       |
| **TransferController** | REST (`/transfer`) | **Parse transfer request, call service**            | **TransferService**            |
| **TransferService** | Java interface       | **Orchestrate transfer with locking + idempotency** | **TransferRepository, IdempotencyLogRepository** |
| **Transfer** (Domain) | Aggregate Root     | **Transfer state, amount, accounts**                | None                           |
| **TransferRepository** | Spring Data JPA  | **Find accounts for update (pessimistic lock)**     | **AccountEntity, PostgreSQL**   |
| **IdempotencyLogRepository** | Spring Data JPA | **Check/record idempotency keys**                   | **IdempotencyLogEntity**        |
| `UserRepository`   | JPA interface        | DB CRUD for `users` table                           | PostgreSQL                     |

---

## 4.2 Account Module

| Component             | Interface          | Responsibility                                         | Dependencies                      |
|-----------------------|--------------------|--------------------------------------------------------|-----------------------------------|
| `AccountController`   | REST (`/accounts`) | Create account, list accounts, get balance             | `AccountService`                  |
| `AccountService`      | Java interface     | Business logic: create, validate ownership, get balance | `AccountRepository`              |
| `AccountRepository`   | JPA interface      | DB CRUD + `findByUserId()` for `accounts` table        | PostgreSQL                        |
| `AccountNumberGen`    | Java component     | Generate unique `ACC-{8char}` account numbers          | `UUID`                            |

---

## 4.3 Transaction Module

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

## 4.4 Shared / Infrastructure Layer

| Component              | Responsibility                                                               |
|------------------------|------------------------------------------------------------------------------|
| `JwtAuthFilter`        | Intercepts every request; extracts + validates JWT; sets SecurityContext     |
| `GlobalExceptionHandler` | `@ControllerAdvice`; maps all exceptions → standard error response JSON    |
| `CorrelationIdFilter`  | Generates or reads `X-Correlation-Id`; writes to MDC for log propagation    |
| `RequestLoggingFilter` | Logs method, path, status, duration on every request completion             |
| `SecurityConfig`       | Defines public vs protected route rules; disables CSRF; stateless session   |
| `AuditInterceptor`     | Stamps `createdAt` / `updatedAt` on all JPA entities via `@EntityListeners` |

---

## 4.3 Why This Structure?

| Benefit | Rationale |
|---------|----------|
| **Single Responsibility** | Each module has one clear purpose |
| **Testability** | Domain layer testable without DB; service layer testable with mocks |
| **Reusability** | Infrastructure can be swapped (e.g., JPA → MongoDB) |
| **Microservice Ready** | Phase 2 split: each service inherits same structure |
| **Parallel Development** | Teams can work on different modules independently |

---
