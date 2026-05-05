# Product Requirements Document (PRD)
## Mini Digital Banking Platform

---

| Field       | Value                                        |
|-------------|----------------------------------------------|
| Project     | Mini Digital Banking Platform                |
| Version     | 1.0                                          |
| Status      | Draft Done                                   |
| Author      | [Author Name]                                  |
| Reviewer    | —                                            |
| Date        | 2026-05-01                                   |

---

## Document Control

| Version | Date       | Author      | Changes                          |
|---------|------------|-------------|----------------------------------|
| 0.1     | 2026-05-01 | [Author Name] | Initial draft                    |
| 1.0     | 2026-05-01 | [Author Name] | Full PRD — all sections complete |

---

## Table of Contents

1. [Executive Summary](#1-executive-summary)
2. [Problem Statement](#2-problem-statement)
3. [Product Vision & Goals](#3-product-vision--goals)
4. [Target Users & Personas](#4-target-users--personas)
5. [User Stories & Acceptance Criteria](#5-user-stories--acceptance-criteria)
6. [Feature Roadmap](#6-feature-roadmap)
7. [Success Metrics](#7-success-metrics)
8. [Out of Scope](#8-out-of-scope)
9. [Risks & Mitigations](#9-risks--mitigations)
10. [Dependencies](#10-dependencies)

---

## 1. Executive Summary

**Mini Digital Banking Platform** is a production-minded backend system that simulates the core of a digital bank — user onboarding, multi-account management, and reliable money movement (deposit, withdraw, transfer) — built with the engineering standards expected at modern fintech companies.

This product demonstrates:
- **Financial transaction integrity** via atomic DB operations, idempotency, and explicit rollback handling
- **Event-driven architecture** through async Kafka-based notification on completed transfers
- **Engineering discipline** through CI/CD pipelines, structured logging, input validation, and test coverage
- **Extensibility** from a clean modular monolith toward a microservice split

The primary audience for this product is **GoTymeX internship evaluators** and **backend engineering interviewers** — every design decision is justified with production rationale, not demo convenience.

---

## 2. Problem Statement

### 2.1 The real-world problem this models

Digital banks operating at scale face three consistent hard problems:

**Money movement correctness.** A transfer must debit one account and credit another atomically. Any partial failure — network drop, DB timeout, app crash mid-operation — must leave both balances unchanged. Without this, banks lose customer money or create phantom balances.

**Duplicate request safety.** Users retry failed requests. Payment gateways retry on timeout. Without idempotency controls, a retry turns into a double charge. At scale, this is both a customer trust problem and a regulatory problem.

**Async decoupling.** Sending notifications (email, push, webhook) synchronously in the transfer path adds latency and creates failure coupling. If the notification system is down, the transfer should still succeed. This requires event-driven design.

### 2.2 Why this matters for a portfolio project

Most backend portfolios show: `POST /todos`, `GET /users/{id}`. They demonstrate CRUD, not engineering judgment.

This platform is specifically designed to force decisions that reveal engineering maturity:
- How do you handle `INSUFFICIENT_BALANCE` vs a DB constraint violation — same or different?
- What isolation level do you use for a concurrent withdrawal?
- What happens if the Kafka broker is unreachable during a transfer?

These are exactly the questions GoTymeX and similar fintech companies ask in technical interviews. This project is the answer.

---

## 3. Product Vision & Goals

### 3.1 Vision Statement

> A minimal but production-honest banking core that any senior engineer would recognize as well-reasoned — not impressive because of features, but because of the decisions behind them.

### 3.2 Business Goals

| Goal ID | Goal                                                             | KPI                                                    | Target           |
|---------|------------------------------------------------------------------|--------------------------------------------------------|------------------|
| BG-01   | Demonstrate financial-grade transaction consistency              | Zero partial-state transfers under concurrent load test | 100% atomic       |
| BG-02   | Show mastery of REST API design standards                        | Error catalog coverage, idempotency compliance         | All P0 FRs pass  |
| BG-03   | Prove CI/CD and DevOps literacy                                  | Pipeline runs green on every PR merge                  | 0 broken builds  |
| BG-04   | Produce an interviewable codebase with depth                     | Interviewer can ask "why X?" on 5 decisions; all answered | 5/5 defensible |
| BG-05   | Cover all GoTymeX JD must-have requirements in one project       | JD requirement → implementation mapping documented     | 100% coverage    |

### 3.3 GoTymeX JD Requirement Coverage

| JD Requirement                                       | How This Project Covers It                                 |
|------------------------------------------------------|------------------------------------------------------------|
| Spring Boot patterns, REST API design                | Full REST API with controllers, services, exception handler |
| Professional SQL practices                           | JPA with proper schema, DECIMAL(19,4), constraints, indexes |
| Moving changes through SIT → UAT → Production       | GitHub Actions pipeline with env-based deployment stages   |
| Microservices, service boundaries, reliability       | Modular monolith Phase 1 → service split Phase 2           |
| Messaging concepts                                   | Kafka producer/consumer for notification events            |
| Git, PR reviews, CI/CD                               | GitHub workflow with branch protection + Actions           |
| AWS fundamentals                                     | EC2 + RDS deployment in Phase 3                            |
| Unit testing, logging, service metrics               | JUnit5 + JaCoCo + SLF4J + Actuator                        |
| Idempotency, error handling                          | Idempotency key on transfer, global exception handler      |
| Transactional outbox (nice-to-have)                 | Phase 2 bonus feature                                       |

---

## 4. Target Users & Personas

### 4.1 Persona 1 — Alex (End User)

| Attribute    | Detail                                                                      |
|--------------|-----------------------------------------------------------------------------|
| Who          | An individual banking customer using the platform via mobile/web client     |
| Goal         | Manage money: check balance, receive funds, send money to another user      |
| Pain today   | Afraid of double-charges; doesn't trust async systems                       |
| Expectation  | If I tap "Send", the money either moved or it didn't — never stuck in between |
| Tech fluency | Non-technical; interacts only through client app (API consumer)             |

**User needs:**
- Know my balance is always accurate, not cached
- Know a failed transfer means my money is safe
- Get notified when someone sends me money

---

### 4.2 Persona 2 — Sam (API Consumer / Frontend Developer)

| Attribute    | Detail                                                                      |
|--------------|-----------------------------------------------------------------------------|
| Who          | A frontend or mobile developer integrating against this API                 |
| Goal         | Build a reliable UI that handles all edge cases without guessing            |
| Pain today   | Backend returns `500` with no message; or `200` for a failed transfer       |
| Expectation  | Consistent, documented error codes; predictable response shapes             |
| Tech fluency | High — reads API specs, tests with Postman                                  |

**User needs:**
- Standard error response format on every failure
- Clear HTTP status codes (not 200-for-everything)
- OpenAPI/Swagger documentation

---

### 4.3 Persona 3 — Jordan (Ops / Interviewer)

| Attribute    | Detail                                                                        |
|--------------|-------------------------------------------------------------------------------|
| Who          | A senior engineer or ops person reviewing the codebase or investigating prod  |
| Goal         | Understand what happened in any transaction from logs alone                   |
| Pain today   | Logs say "Error" with no context; no request ID; can't trace a failed transfer |
| Expectation  | Every log line has: timestamp, correlationId, operation, outcome              |
| Tech fluency | Very high — reads code, schema, CI config                                     |

**User needs:**
- Structured JSON logs with correlationId threading
- Health endpoint for uptime monitoring
- CI pipeline that enforces test coverage gate

---

## 5. User Stories & Acceptance Criteria

> Format: `As a [persona], I want to [action] so that [benefit].`

---

### 5.1 Authentication

**US-001 — Register**
> As Alex, I want to create an account with my email and password so that I can access the banking platform.

Acceptance Criteria:
- Given valid email + password + name → 201 Created with `{ userId, email, createdAt }`
- Given duplicate email → 409 Conflict with `DUPLICATE_EMAIL` error code
- Given missing required field → 400 Bad Request with field-level validation errors
- Password is never returned in any response, ever

---

**US-002 — Login**
> As Alex, I want to log in and receive a token so that I can make authenticated API calls.

Acceptance Criteria:
- Given valid credentials → 200 OK with `{ accessToken, expiresIn: 3600 }`
- Given wrong password → 401 Unauthorized
- Given non-existent email → 401 Unauthorized (same error — no user enumeration)
- Token decodes to `{ sub: userId, role: "USER", exp: ... }`

---

### 5.2 Account Management

**US-003 — Create Account**
> As Alex, I want to open a wallet account so that I can store and move money.

Acceptance Criteria:
- Given authenticated user → 201 Created with `{ accountId, accountNumber, balance: 0.00, currency, status: "ACTIVE" }`
- Account number is system-generated, unique, format: `ACC-{8-char-uuid}`
- Unauthenticated request → 401

---

**US-004 — View Balances**
> As Alex, I want to see all my accounts and their balances so that I know my financial position.

Acceptance Criteria:
- GET /accounts returns only accounts belonging to the caller
- Balance reflects all committed transactions
- Response includes: accountId, accountNumber, balance, currency, status

---

### 5.3 Transactions

**US-005 — Deposit**
> As Alex, I want to deposit money into my account so that I can build my balance.

Acceptance Criteria:
- POST /accounts/{id}/deposit with `{ amount }` → 200 with updated balance
- Amount ≤ 0 → 400 `VALIDATION_ERROR`
- Amount with > 2 decimal places → 400 `VALIDATION_ERROR`
- Account not found → 404
- Account not ACTIVE → 422 `ACCOUNT_NOT_ACTIVE`
- A transaction record is persisted: type=DEPOSIT, balanceBefore, balanceAfter

---

**US-006 — Withdraw**
> As Alex, I want to withdraw money from my account so that I can use it outside the platform.

Acceptance Criteria:
- POST /accounts/{id}/withdraw with `{ amount }` → 200 with updated balance
- Insufficient balance → 422 `INSUFFICIENT_BALANCE`; balance unchanged
- Concurrently submitted withdrawals do not produce balance below zero

---

**US-007 — Transfer Money**
> As Alex, I want to transfer money to another user's account so that I can pay people.

Acceptance Criteria:
- POST /transactions/transfer with `{ fromAccountId, toAccountId, amount, idempotencyKey }` → 201
- Both accounts update atomically; no partial state on any failure
- Same `idempotencyKey` within 24h → 200 with original response (no double charge)
- Self-transfer → 400 `SELF_TRANSFER_NOT_ALLOWED`
- Sender balance insufficient → 422 `INSUFFICIENT_BALANCE`
- Either account not ACTIVE → 422 `ACCOUNT_NOT_ACTIVE`
- Two transfer records persisted: TRANSFER_DEBIT (sender), TRANSFER_CREDIT (receiver)

---

**US-008 — Transaction History**
> As Alex, I want to view the history of transactions on my account so that I can track my money.

Acceptance Criteria:
- GET /accounts/{id}/transactions → paginated list, default page size 20
- Only accessible by account owner → 403 if called by another user
- Each record shows: txId, type, amount, balanceBefore, balanceAfter, createdAt

---

### 5.4 Notification

**US-009 — Transfer Notification**
> As Alex (receiver), I want to be notified when someone sends me money so that I know immediately.

Acceptance Criteria:
- On successful transfer, a `TransferCompletedEvent` is published to Kafka topic `transfer-events`
- Notification-service consumes event and logs: `"NOTIFICATION: [receiver] received [amount] from [sender] — TX:[txId]"`
- Transfer API returns 201 even if Kafka is unreachable (non-blocking)

---

### 5.5 Observability

**US-010 — Request Tracing**
> As Jordan, I want every API call to produce a structured log line so that I can investigate any incident.

Acceptance Criteria:
- Every request logged with: timestamp, correlationId, method, path, status, durationMs
- CorrelationId is returned in response header `X-Correlation-Id`
- Errors logged with stack trace at ERROR level; normal calls at INFO

---

## 6. Feature Roadmap

### Phase 1 — Modular Monolith (MVP)

```
Week 1–2: Foundation
  ├── Project setup (Spring Boot 3, PostgreSQL, Flyway migrations)
  ├── User module: Register, Login, JWT
  └── Account module: Create account, View balance

Week 3–4: Transaction Core
  ├── Deposit & Withdraw with validation
  ├── Transfer with atomicity + idempotency
  └── Transaction history (paginated)

Week 5: Cross-cutting & Quality
  ├── Global exception handler + error catalog
  ├── Request logging + correlationId
  ├── Unit tests (service layer, ≥80% coverage)
  └── Integration tests (API layer, happy + error paths)

Week 6: DevOps
  ├── Dockerize application
  ├── GitHub Actions CI: test → build → image push
  └── README with architecture diagram + Postman collection
```

### Phase 2 — Microservice Split + Messaging

```
  ├── Extract user-service, account-service, transaction-service
  ├── Kafka producer in transaction-service
  ├── notification-service as Kafka consumer
  ├── Service-to-service REST calls (account-service ← transaction-service)
  └── Transactional outbox pattern (bonus)
```

### Phase 3 — Cloud + Hardening

```
  ├── AWS EC2 deployment + AWS RDS
  ├── Redis cache for balance reads
  ├── Rate limiting (Bucket4j or Spring filter)
  └── Swagger/OpenAPI documentation at /api-docs
```

---

## 7. Success Metrics

### Engineering Quality Metrics (measurable in CI)

| Metric                          | Target          | How Measured                        |
|---------------------------------|-----------------|-------------------------------------|
| Service layer test coverage     | ≥ 80%           | JaCoCo in GitHub Actions            |
| All P0 FR unit/integration tests pass | 100%      | `mvn test` exit 0                   |
| Transfer atomicity under concurrency | 0 partial states | JMeter concurrent test + balance assertion |
| Docker image builds cleanly     | 100% CI builds  | GitHub Actions green badge          |
| No `double` or `float` for money | 0 occurrences  | Code review / SpotBugs              |

### Interview Readiness Metrics (qualitative)

| Signal                                         | How You Demonstrate It                                 |
|------------------------------------------------|--------------------------------------------------------|
| Can explain transfer atomicity                 | Walk through `@Transactional` + DB isolation level     |
| Can explain idempotency implementation         | Show IdempotencyLog table + lookup-before-process flow |
| Can explain why modular monolith before microservice | "Proved domain boundaries first; split on seams"  |
| Can explain Kafka non-blocking publish         | "Try-catch on publish; business operation not coupled" |
| Can explain BigDecimal vs double for money     | "Floating point binary representation causes rounding errors in financial aggregation" |

---

## 8. Out of Scope

| Feature                        | Reason Excluded                                                         |
|--------------------------------|-------------------------------------------------------------------------|
| Frontend / Mobile UI           | API-first; UI is a separate concern and not tested in GoTymeX backend   |
| Multi-currency / FX conversion | Adds domain complexity without demonstrating new engineering skills      |
| OAuth2 / Social login          | JWT is sufficient to demonstrate auth; OAuth2 adds infra, not logic     |
| Loan / lending module          | Out of Phase 1–2 scope; domain is too complex for portfolio timeline     |
| Real email/SMS notification    | Fake log output demonstrates the pattern; real provider adds config cost |
| KYC / identity verification    | Compliance domain; not relevant for this portfolio purpose              |
| Admin backoffice UI            | No user story for admin in Phase 1; defer to Phase 2+                  |
| Automated UAT with Selenium    | API integration tests are sufficient; UI test automation is separate    |

---

## 9. Risks & Mitigations

| Risk ID | Risk                                                                       | Probability | Impact | Mitigation                                                               |
|---------|----------------------------------------------------------------------------|-------------|--------|--------------------------------------------------------------------------|
| R-01    | Race condition in concurrent transfers causes negative balance             | Medium      | High   | `SELECT FOR UPDATE` or `@Lock(PESSIMISTIC_WRITE)` on account balance; integration test with concurrent threads |
| R-02    | Idempotency key collision (two different operations, same key)              | Low         | High   | Key is scoped per user + operation type; document in API contract        |
| R-03    | Kafka broker down causes transfer failures                                 | Medium      | High   | Try-catch on publish; Kafka publish is fire-and-forget; transfer result not coupled to notification success |
| R-04    | BigDecimal rounding mode inconsistency across operations                   | Low         | Medium | Fix rounding mode globally: `HALF_EVEN`; enforce in service layer        |
| R-05    | JWT secret leaked in source code                                           | Medium      | High   | Read secret from environment variable / Docker secret; never hardcode    |
| R-06    | Test coverage drops below 80% as codebase grows                           | Medium      | Medium | JaCoCo minimum coverage gate in CI; build fails if threshold not met     |
| R-07    | Database migration scripts not idempotent, causing CI failures             | Low         | Medium | Use Flyway; all migrations are versioned and repeatable                  |

---

## 10. Dependencies

### Technical Dependencies

| Dependency         | Version      | Purpose                                | Risk if Unavailable               |
|--------------------|--------------|----------------------------------------|-----------------------------------|
| Java               | 17+          | Runtime language                       | Blocker                           |
| Spring Boot        | 3.x          | Application framework                  | Blocker                           |
| Spring Data JPA    | via Boot 3   | ORM layer                              | Blocker                           |
| PostgreSQL         | 15+          | Primary database                       | Blocker (MySQL is fallback)       |
| Flyway             | 9+           | DB migration management                | High — schema drift risk without  |
| Spring Security    | via Boot 3   | JWT auth                               | Blocker                           |
| jjwt               | 0.11+        | JWT library                            | High                              |
| Spring Kafka       | via Boot 3   | Kafka producer/consumer (Phase 2)      | Phase 2 only — not Phase 1 blocker |
| Docker             | 24+          | Containerization                       | Required for CI/CD phase          |
| GitHub Actions     | —            | CI/CD pipeline                         | Required for DevOps demo          |
| JUnit 5            | via Boot 3   | Unit + integration testing             | High — coverage gate depends on it |
| JaCoCo             | 0.8+         | Coverage reporting                     | Medium — CI gate depends on it    |
| Springdoc OpenAPI  | 2.x          | Swagger UI (Phase 3)                   | Phase 3 only                      |

### External Service Dependencies (Phase 3)

| Service    | Purpose              | Alternative               |
|------------|----------------------|---------------------------|
| AWS EC2    | Production compute   | Docker on any VPS         |
| AWS RDS    | Production database  | PostgreSQL on Docker       |

---

*PRD v1.0 — Mini Digital Banking Platform — GoTymeX Internship Portfolio*
