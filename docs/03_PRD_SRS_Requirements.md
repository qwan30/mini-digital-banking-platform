# Software Requirements Specification (SRS)
## Mini Digital Banking Platform

---

| Field       | Value                                |
|-------------|--------------------------------------|
| Project     | Mini Digital Banking Platform        |
| Version     | 1.0                                  |
| Status      | Draft Done                           |
| Author      | [Author Name]                          |
| Reviewer    | —                                    |
| Date        | 2026-05-01                           |

---

## Document Control

| Version | Date       | Author      | Changes                          |
|---------|------------|-------------|----------------------------------|
| 0.1     | 2026-05-01 | [Author Name] | Initial draft                    |
| 1.0     | 2026-05-01 | [Author Name] | Full SRS — all sections complete |

---

## Table of Contents

1. [Product / System Overview](#1-product--system-overview)
2. [Persona & User Needs](#2-persona--user-needs)
3. [Functional Requirements (FR)](#3-functional-requirements)
4. [Non-Functional Requirements (NFR)](#4-non-functional-requirements)
5. [Business Rules](#5-business-rules)
6. [Data Requirements](#6-data-requirements)
7. [Integration Requirements](#7-integration-requirements)
8. [Constraints & Assumptions](#8-constraints--assumptions)
9. [Open Questions / Deferred Requirements](#9-open-questions--deferred-requirements)

---

## 1. Product / System Overview

### 1.1 Problem Statement

Traditional banking infrastructure is slow, fragmented, and inaccessible for many users in emerging markets. Existing systems tightly couple business logic, making it hard to iterate quickly, ensure consistency in financial transactions, or scale to millions of users. There is a clear need for a **clean, modular banking core** that enforces transactional integrity while remaining extensible to a microservice architecture.

### 1.2 Product Vision

> Build a **production-minded mini digital banking platform** that demonstrates mastery of financial transaction consistency, event-driven design, CI/CD discipline, and clean REST API design — serving as both a working product and a living portfolio of fintech engineering best practices.

The platform operates in two phases:

- **Phase 1 (MVP — Modular Monolith):** Full banking core (user, account, transaction) deployed as a single Spring Boot application with clean module separation.
- **Phase 2 (Extension — Microservices):** Split services over REST + Kafka, with async notification.

### 1.3 Target Users

| Role             | Description                                                        |
|------------------|--------------------------------------------------------------------|
| **End User**     | Individual who registers, owns accounts, deposits/withdraws/transfers money |
| **System Admin** | Operator who monitors transactions, manages users (Phase 2+)       |
| **Notification Consumer** | Downstream service that receives and processes transfer events |

### 1.4 Release Scope

| Phase   | Scope                                                              | Target  |
|---------|--------------------------------------------------------------------|---------|
| Phase 1 | User auth, account management, deposit/withdraw/transfer, logging  | MVP     |
| Phase 2 | Microservice split, Kafka notification, Docker, GitHub Actions CI  | Bonus   |
| Phase 3 | AWS deploy (EC2 + RDS), Redis cache, rate limiting, Swagger        | Stretch |

---

## 2. Persona & User Needs

| Persona          | Core Need                                          | Pain Point (Today)                              | Success Signal                                       |
|------------------|----------------------------------------------------|-------------------------------------------------|------------------------------------------------------|
| **Alex — End User** | Send money instantly and know it arrived safely | Worried about double-charges or failed transfers | Transfer completes atomically; notification received |
| **Alex — End User** | Check account balance at any time               | Inconsistent data across channels               | Balance always reflects latest committed state       |
| **Sam — Developer** | Understand API contract to integrate downstream | Undocumented APIs; no error standards           | OpenAPI spec + consistent error response format      |
| **Jordan — Ops**  | Trace any transaction from log alone             | No request IDs; no structured logs              | Structured log with correlationId on every request   |

---

## 3. Functional Requirements

Priority legend: **Must** = P0 / **Should** = P1 / **Could** = P2 / **Won't** = out of scope for this phase.

### 3.1 Module: User Management

| FR ID  | Module | Requirement                                                              | Priority | Acceptance Criteria                                                                 | Owner    |
|--------|--------|--------------------------------------------------------------------------|----------|-------------------------------------------------------------------------------------|----------|
| FR-001 | User   | User can register with email, password, and full name                    | Must     | Registration returns 201 with userId; duplicate email returns 409                   | Backend  |
| FR-002 | User   | Password must be stored hashed (BCrypt, min cost 10)                     | Must     | Plain-text password never persisted; DB column shows hash                           | Backend  |
| FR-003 | User   | User can log in with email/password and receive a JWT access token       | Must     | Valid credentials return 200 + `accessToken`; invalid return 401                   | Backend  |
| FR-004 | User   | JWT token expires in 1 hour; token contains userId and role claims       | Must     | Token decoded shows `sub`, `role`, `exp`; expired token returns 401                | Backend  |
| FR-005 | User   | User can view their own profile (email, name, createdAt)                 | Should   | GET /users/me returns 200 with profile; no other user's data exposed               | Backend  |
| FR-006 | User   | User cannot access another user's data via profile endpoint              | Must     | Attempting GET /users/{otherId} returns 403                                         | Backend  |

---

### 3.2 Module: Account Management

| FR ID  | Module  | Requirement                                                              | Priority | Acceptance Criteria                                                                 | Owner    |
|--------|---------|--------------------------------------------------------------------------|----------|-------------------------------------------------------------------------------------|----------|
| FR-010 | Account | Authenticated user can create a new account (wallet)                     | Must     | Returns 201 with accountId, accountNumber, balance=0.00, currency                  | Backend  |
| FR-011 | Account | Each user may hold multiple accounts                                      | Should   | Second POST /accounts succeeds and creates independent account                      | Backend  |
| FR-012 | Account | Account number is system-generated, unique, non-guessable                | Must     | Format: `ACC-{UUID truncated}`; uniqueness enforced at DB level                    | Backend  |
| FR-013 | Account | User can retrieve their account list and balance                          | Must     | GET /accounts returns only accounts owned by caller; balance is accurate            | Backend  |
| FR-014 | Account | Account has status: ACTIVE / SUSPENDED / CLOSED                          | Should   | Default status on creation = ACTIVE; transactions rejected if not ACTIVE            | Backend  |

---

### 3.3 Module: Transaction

| FR ID  | Module      | Requirement                                                                        | Priority | Acceptance Criteria                                                                                         | Owner   |
|--------|-------------|------------------------------------------------------------------------------------|----------|-------------------------------------------------------------------------------------------------------------|---------|
| FR-020 | Transaction | User can deposit an amount into their own account                                   | Must     | POST /accounts/{id}/deposit with amount; balance increases by amount; transaction log created               | Backend |
| FR-021 | Transaction | Deposit amount must be > 0 and have max 2 decimal places                            | Must     | Amount ≤ 0 returns 400; more than 2dp returns 400                                                           | Backend |
| FR-022 | Transaction | User can withdraw an amount from their own account                                  | Must     | POST /accounts/{id}/withdraw; balance decreases; transaction log created                                    | Backend |
| FR-023 | Transaction | Withdraw is rejected if balance insufficient                                        | Must     | Returns 422 with `INSUFFICIENT_BALANCE` error code; balance unchanged                                      | Backend |
| FR-024 | Transaction | User can transfer money from one account to another                                 | Must     | POST /transactions/transfer; sender balance decreases, receiver increases atomically                        | Backend |
| FR-025 | Transaction | Transfer is atomic — both debit and credit either fully succeed or fully roll back  | Must     | Kill process mid-transfer in test; on recovery, neither balance is partially changed                        | Backend |
| FR-026 | Transaction | Transfer is idempotent via client-supplied `idempotencyKey`                         | Must     | Duplicate request with same key returns 200 with original response; no double charge                        | Backend |
| FR-027 | Transaction | Transfer fails if sender's account is not ACTIVE                                    | Must     | Returns 422 with `ACCOUNT_NOT_ACTIVE` error code                                                            | Backend |
| FR-028 | Transaction | Transfer fails if sender and receiver are the same account                          | Must     | Returns 400 with `SELF_TRANSFER_NOT_ALLOWED`                                                                | Backend |
| FR-029 | Transaction | All transactions (deposit/withdraw/transfer) are persisted with timestamp and type  | Must     | Transaction record exists with: txId, accountId, type, amount, balanceBefore, balanceAfter, createdAt      | Backend |
| FR-030 | Transaction | User can retrieve their transaction history for an account                          | Should   | GET /accounts/{id}/transactions; paginated; only accessible by account owner                                | Backend |

---

### 3.4 Module: Notification (Phase 2 / Async)

| FR ID  | Module       | Requirement                                                                    | Priority | Acceptance Criteria                                                          | Owner   |
|--------|--------------|--------------------------------------------------------------------------------|----------|------------------------------------------------------------------------------|---------|
| FR-040 | Notification | On successful transfer, a `TransferCompletedEvent` is published to Kafka       | Should   | Event contains: txId, senderId, receiverId, amount, timestamp                | Backend |
| FR-041 | Notification | Notification-service consumes the event and logs it (simulating email send)    | Should   | Log line visible: "NOTIFICATION: Transfer TX-{id} of {amount} processed"    | Backend |
| FR-042 | Notification | If Kafka is unavailable, transfer still completes (non-blocking publish)       | Should   | Transfer API returns 200 even when Kafka broker is down                      | Backend |

---

### 3.5 Cross-Cutting: API & Error Handling

| FR ID  | Module  | Requirement                                                                     | Priority | Acceptance Criteria                                                          | Owner   |
|--------|---------|---------------------------------------------------------------------------------|----------|------------------------------------------------------------------------------|---------|
| FR-050 | API     | All error responses follow a standard structure                                  | Must     | Every 4xx/5xx response includes: `timestamp`, `status`, `errorCode`, `message` | Backend |
| FR-051 | API     | All API inputs are validated before processing                                  | Must     | Missing required fields return 400 with field-level error details            | Backend |
| FR-052 | API     | All requests are logged with correlationId, method, path, status, duration      | Must     | Log line visible on every API call; correlationId traceable across log lines | Backend |
| FR-053 | API     | API documentation is available via Swagger/OpenAPI at `/api-docs`               | Could    | Accessible endpoint; all endpoints described with request/response schema    | Backend |

---

## 4. Non-Functional Requirements

| NFR ID  | Category      | Requirement                                                                       | Target / Metric                                              | Verification                               |
|---------|---------------|-----------------------------------------------------------------------------------|--------------------------------------------------------------|--------------------------------------------|
| NFR-001 | Performance   | Transfer API p99 latency under normal load                                         | < 500ms for p99 at 50 concurrent users                       | JMeter / k6 load test                      |
| NFR-002 | Performance   | Deposit/Withdraw p99 latency                                                       | < 300ms at 50 concurrent users                               | Load test                                  |
| NFR-003 | Availability  | API uptime (single-node, non-HA for portfolio)                                     | 99% in demo environment                                      | UptimeRobot or AWS CloudWatch              |
| NFR-004 | Security      | Passwords are never stored in plaintext                                            | BCrypt hash with cost ≥ 10                                    | Code review + DB inspection                |
| NFR-005 | Security      | JWT is required for all protected endpoints                                        | 401 returned without valid Bearer token                      | Integration test                           |
| NFR-006 | Security      | SQL injection attempts on any input field are rejected                             | No raw SQL concatenation; JPA parameterized queries only     | Code review + OWASP ZAP scan               |
| NFR-007 | Security      | Sensitive fields (password) are never returned in any API response                 | No `password` field in any response body                     | Response inspection in tests               |
| NFR-008 | Scalability   | Application is stateless — no session stored in-process                            | JWT-only auth; no HttpSession                                | Code review                                |
| NFR-009 | Scalability   | Transfer logic handles concurrent requests without race condition                  | `@Transactional` + DB-level row locking; no lost update       | Concurrent load test with assertion on final balance |
| NFR-010 | Observability | Structured JSON logging for all key events                                         | Logback/SLF4J; format includes: timestamp, level, correlationId, message | Log output inspection        |
| NFR-011 | Observability | Application exposes health check endpoint                                          | GET /actuator/health returns 200 with `{"status":"UP"}`      | Integration test                           |
| NFR-012 | Maintainability | Code coverage on service layer ≥ 80%                                            | JaCoCo report in CI shows ≥ 80%                              | CI pipeline gate                           |
| NFR-013 | Compliance    | All financial amounts stored as DECIMAL(19,4) — no floating point                 | Schema uses `DECIMAL(19,4)` for all monetary columns          | DB schema review                           |
| NFR-014 | Compliance    | Transaction records are immutable — no UPDATE/DELETE on transaction table         | No delete/update endpoint; DB audit log if possible           | Code review                                |
| NFR-015 | Usability     | API error messages are human-readable and actionable                               | Error message indicates what went wrong and how to fix        | Manual review of error catalog             |

---

## 5. Business Rules

| Rule ID | Rule                                                                                       | Applies To       | Exception                                        |
|---------|--------------------------------------------------------------------------------------------|------------------|--------------------------------------------------|
| BR-001  | A user must be authenticated to perform any account or transaction operation               | All modules      | Registration and Login endpoints are public       |
| BR-002  | A user may only access or transact on accounts they own                                    | Account, Txn     | None                                             |
| BR-003  | Account balance must never go below zero                                                   | Withdraw, Transfer | None                                            |
| BR-004  | Monetary amounts must be positive and have at most 2 decimal places                        | Deposit, Withdraw, Transfer | None                                  |
| BR-005  | A transfer between accounts requires both accounts to be ACTIVE                            | Transfer         | None                                             |
| BR-006  | An account cannot transfer money to itself                                                 | Transfer         | None                                             |
| BR-007  | Duplicate transfer requests with the same `idempotencyKey` within 24h return original result | Transfer      | If 24h has elapsed, treated as new request       |
| BR-008  | Transaction records are append-only; no modification after creation                       | Transaction      | None                                             |
| BR-009  | System-assigned account numbers must be unique across all users                            | Account creation | None                                             |
| BR-010  | JWT tokens expire in 3600 seconds; expired tokens are rejected                            | Auth             | Token refresh endpoint (Phase 2)                 |

---

## 6. Data Requirements

| Data Object     | Key Fields                                                                    | Source               | Retention / Privacy                                   |
|-----------------|-------------------------------------------------------------------------------|----------------------|-------------------------------------------------------|
| **User**        | id (UUID), email, passwordHash, fullName, createdAt, status                  | Self-registration    | Email is PII — no external exposure; passwordHash never returned |
| **Account**     | id (UUID), userId (FK), accountNumber, balance (DECIMAL 19,4), currency, status, createdAt | System-generated | Balance is financial data — owner-scoped only   |
| **Transaction** | id (UUID), accountId (FK), type (DEPOSIT/WITHDRAW/TRANSFER_DEBIT/TRANSFER_CREDIT), amount, balanceBefore, balanceAfter, counterpartAccountId, idempotencyKey, createdAt | System-generated | Immutable append-only; retain indefinitely    |
| **IdempotencyLog** | key (VARCHAR), txId (FK), createdAt                                     | System-generated    | Retain for 24h minimum for deduplication              |
| **NotificationEvent** | txId, senderId, receiverId, amount, eventType, publishedAt          | Transaction service  | Kafka topic retention: 7 days                         |

---

## 7. Integration Requirements

| System               | Direction       | Protocol       | Data                                     | Frequency         |
|----------------------|-----------------|----------------|------------------------------------------|-------------------|
| PostgreSQL / MySQL   | Read / Write    | JDBC (JPA)     | All domain entities                      | Per request       |
| Kafka (Phase 2)      | Outbound publish | Kafka producer | `TransferCompletedEvent` (JSON)          | Per transfer      |
| Kafka (Phase 2)      | Inbound consume | Kafka consumer | `TransferCompletedEvent` (JSON)          | Event-driven      |
| Docker Registry      | CI push         | Docker daemon  | Application image                        | Per CI build      |
| GitHub Actions       | CI trigger      | GitHub webhook | Source code → build → test → image push  | Per git push/PR   |
| AWS EC2 (Phase 3)    | Outbound deploy | SSH / Docker   | Application container                    | Per release       |
| AWS RDS (Phase 3)    | Read / Write    | JDBC           | Production database                      | Per request       |
| Swagger / OpenAPI    | Inbound read    | HTTP           | API documentation                        | On-demand         |

---

## 8. Constraints & Assumptions

### Constraints

| ID   | Constraint                                                                                |
|------|-------------------------------------------------------------------------------------------|
| C-01 | Implementation language is Java 17+ with Spring Boot 3.x                                |
| C-02 | Database must be relational (PostgreSQL preferred; MySQL acceptable)                      |
| C-03 | Authentication is JWT-based; no OAuth2 / SSO required in Phase 1                         |
| C-04 | No frontend UI required — API-first, tested via Postman / integration tests              |
| C-05 | Phase 1 must run as a single deployable JAR; no Kubernetes required                      |
| C-06 | All monetary arithmetic must use `BigDecimal` — `double`/`float` forbidden               |
| C-07 | Open-source libraries only; no paid SaaS dependencies in Phase 1                         |

### Assumptions

| ID   | Assumption                                                                                |
|------|-------------------------------------------------------------------------------------------|
| A-01 | Currency is single (e.g., VND or USD) — multi-currency FX not in scope for Phase 1       |
| A-02 | User roles are: `USER` and `ADMIN`; role-based features are minimal in Phase 1            |
| A-03 | Demo environment is non-HA (single node) — SLA targets are for functional correctness    |
| A-04 | Kafka is optional for Phase 1; the app must function correctly without it                 |
| A-05 | No regulatory compliance (PCI-DSS, SBV) required — this is a portfolio project           |
| A-06 | Rate limiting (Phase 3) is implemented at the application level via a filter or library  |

---

## 9. Open Questions / Deferred Requirements

### 9.1 Deferred Requirements

| ID   | Requirement                                       | Reason Deferred                                  | Target Phase |
|------|---------------------------------------------------|--------------------------------------------------|--------------|
| DFR-01 | Token refresh endpoint                          | JWT expiry sufficient for demo; auth is not core focus | Phase 2  |
| DFR-02 | Admin panel / backoffice API                    | No admin user stories in Phase 1                  | Phase 2+   |
| DFR-03 | Multi-currency support and FX conversion        | Adds significant domain complexity; not in JD scope | Phase 3  |
| DFR-04 | Rate limiting (per user, per endpoint)          | Nice-to-have for GoTymeX; complex to tune well    | Phase 3    |
| DFR-05 | Transactional outbox pattern for Kafka publish  | Strong bonus; depends on Phase 2 Kafka baseline   | Phase 2    |
| DFR-06 | Redis cache for balance reads                   | Adds consistency complexity; defer until load is proven | Phase 3 |
| DFR-07 | Soft-delete and GDPR data erasure               | Not required for portfolio scope                   | Phase 3    |

### 9.2 Open Questions

| ID   | Question                                                              | Owner       | Target Date | Status  |
|------|-----------------------------------------------------------------------|-------------|-------------|---------|
| OQ-01 | Should account numbers follow a specific format (e.g. country prefix)? | You / Mentor | Before Phase 1 code | Open |
| OQ-02 | Is concurrent multi-account ownership per user needed in Phase 1?    | You         | Before FR-011 impl  | Open    |
| OQ-03 | Which Kafka topic naming convention to use?                           | You         | Phase 2 start       | Open    |
| OQ-04 | What AWS region for Phase 3 deployment?                               | You         | Phase 3 start       | Open    |

---

## Appendix A — Functional Requirement → Use Case Traceability

| FR ID  | Requirement Summary          | Related Use Case       | Test IDs (to be linked in Test Plan) |
|--------|------------------------------|------------------------|--------------------------------------|
| FR-001 | User registration            | UC-01 Register User    | TC-001, TC-002, TC-003               |
| FR-003 | User login                   | UC-02 Login            | TC-010, TC-011                       |
| FR-010 | Create account               | UC-03 Create Account   | TC-020, TC-021                       |
| FR-020 | Deposit                      | UC-04 Deposit          | TC-030, TC-031                       |
| FR-022 | Withdraw                     | UC-05 Withdraw         | TC-040, TC-041, TC-042               |
| FR-024 | Transfer                     | UC-06 Transfer Money   | TC-050–TC-058                        |
| FR-026 | Idempotent transfer          | UC-06 Transfer Money   | TC-055, TC-056                       |
| FR-040 | Publish transfer event       | UC-07 Notify Transfer  | TC-060, TC-061                       |

---

## Appendix B — Error Code Catalog

| Error Code                  | HTTP Status | Trigger                                               |
|-----------------------------|-------------|-------------------------------------------------------|
| `VALIDATION_ERROR`          | 400         | Missing or invalid request field                      |
| `DUPLICATE_EMAIL`           | 409         | Email already registered                              |
| `INVALID_CREDENTIALS`       | 401         | Wrong email/password on login                         |
| `UNAUTHORIZED`              | 401         | Missing or expired JWT                                |
| `FORBIDDEN`                 | 403         | Accessing another user's resource                     |
| `ACCOUNT_NOT_FOUND`         | 404         | Account ID does not exist                             |
| `ACCOUNT_NOT_ACTIVE`        | 422         | Transaction on suspended/closed account               |
| `INSUFFICIENT_BALANCE`      | 422         | Withdraw or transfer amount exceeds available balance |
| `SELF_TRANSFER_NOT_ALLOWED` | 400         | Sender and receiver account are the same              |
| `IDEMPOTENCY_CONFLICT`      | 200         | Duplicate request with same idempotency key           |
| `INTERNAL_ERROR`            | 500         | Unhandled server error                                |

---

*SRS v1.0 — Mini Digital Banking Platform — GoTymeX Internship Portfolio*
