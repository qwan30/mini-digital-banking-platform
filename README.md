# Mini Digital Banking Platform

Mini Digital Banking Platform is a source-backed fintech portfolio project built with a Spring Boot modular monolith, PostgreSQL/Flyway, and a Next.js customer frontend. It focuses on the parts that are easy to underbuild in demo banking systems: decimal money handling, immutable transaction evidence, retry-safe transfers, ownership boundaries, refresh-token lifecycle, admin status controls, audit writes, and handover-ready validation evidence.

> **Status as of 2026-06-16**
>
> Phase 1 local verification is complete with documented follow-ups.
>
> The latest recorded full local pass is dated 2026-05-25: backend `mvn verify`, frontend lint/type/unit/build, mocked Playwright, Docker Compose smoke, and real-stack Playwright passed. Hosted GitHub Actions run evidence and external usage are not claimed from this workspace.
>
> [Documentation Index](docs/README.md) | [Current Status](docs/00-overview/current-implementation-status.md) | [API Contract](docs/05-api/api-contract.md) | [GitNexus Scan](docs/reference/gitnexus-codebase-scan.md)

## Why This Project Exists

This project demonstrates a compact banking workflow with explicit engineering evidence. It is a local, reviewable engineering project, not a licensed banking service, payment processor, compliance-certified platform, or live customer system.

## Key Architecture Decisions

| Decision | Rationale | Evidence |
| --- | --- | --- |
| Modular monolith | Keeps deployment simple while preserving domain/application/infrastructure/controller boundaries. | [Architecture](docs/04-architecture/architecture.md) |
| PostgreSQL + Flyway | Gives durable relational storage and repeatable schema evolution for users, accounts, ledger rows, idempotency, refresh tokens, and audit logs. | [Database Schema](docs/06-database/db-schema.md) |
| BigDecimal money values | Avoids floating-point rounding errors in balances and transaction rows. | `Account`, `Transaction`, service tests |
| Pessimistic locking | Serializes balance mutations for withdraw and transfer paths. | `AccountJpaRepository.findByIdForUpdate` |
| Transfer idempotency key | Replays successful transfer responses for duplicate retry keys. | `TransferController`, `TransferServiceImpl`, `V4__create_idempotency_log.sql` |
| Standard API envelopes | Gives frontend clients predictable `ApiResponse<T>` behavior. | [API Contract](docs/05-api/api-contract.md) |

## Technical Challenges Solved

| Challenge | Solution | Implementation |
| --- | --- | --- |
| Duplicate transfer retries | Required `X-Idempotency-Key` on transfer and persisted idempotency log. | `TransferController`, `TransferServiceImpl` |
| Concurrent balance mutation | Pessimistic row locking and deterministic transfer lock behavior. | `AccountJpaRepository`, `TransactionConcurrencyIT`, `TransferConcurrencyIT` |
| Ownership and role boundaries | JWT-derived user identity for customer resources; admin endpoints require `ROLE_ADMIN`. | `SecurityConfig`, account/admin tests |
| Immutable transaction history | Append-only transaction rows store before/after balances and transaction type. | `V3__create_transactions.sql`, `Transaction` |
| Session lifecycle | DB-backed refresh tokens rotate on refresh and revoke on logout. | `AuthServiceImpl`, `V6__create_refresh_tokens.sql` |
| Auditability | Dedicated audit log captures auth/session, money movement, and admin status actions. | `AuditServiceImpl`, `V7__create_audit_log.sql` |

## System Architecture

```mermaid
graph TB
    Browser["Next.js 16 / React 19 frontend"] --> API["Spring Boot REST API"]
    API --> Controller["controller module"]
    Controller --> Application["application module"]
    Application --> Domain["domain module"]
    Application --> Infrastructure["infrastructure adapters"]
    Infrastructure --> DB[("PostgreSQL 15")]
    Controller --> Security["Spring Security + JWT"]
    Application --> Audit["Audit service"]
```

## Banking Workflow

```mermaid
graph LR
    Register["Register / Login"] --> Account["Create VND account"]
    Account --> Deposit["Deposit"]
    Deposit --> Withdraw["Withdraw"]
    Deposit --> Transfer["Transfer with idempotency key"]
    Transfer --> History["Immutable transaction history"]
    Transfer --> Audit["Audit log entry"]
    Admin["Admin account status action"] --> Audit
```

## Key Features And Business Value

| Domain | Technical implementation | Review value |
| --- | --- | --- |
| Authentication | Register/login, JWT access token, rotating refresh token, logout revocation | Shows session lifecycle and safe API security basics |
| Accounts | Customer-owned accounts with account types and VND-only domain/API enforcement | Shows ownership boundaries and product rules |
| Money movement | Deposit, withdraw, transfer, balance checks, locking | Shows financial correctness focus |
| Ledger | Immutable transaction rows with before/after balances | Shows audit-friendly history |
| Idempotency | Transfer idempotency log and replay behavior | Shows retry-safe API design |
| Admin framework | Backend admin list users/accounts and account status change with required reason | Shows role-based operations baseline |
| Audit logging | Dedicated audit table and writes for security and money actions | Shows traceability |
| Validation evidence | Backend, frontend, Playwright, Docker smoke, real-stack E2E evidence recorded | Shows handover discipline |

## Verified Project Metrics

| Metric | Value | Source |
| --- | ---: | --- |
| Backend Maven modules | 5 | `app/backend/pom.xml` |
| Controller Java files | 20 | `app/backend/controller/src/main/java` |
| Method-level API mappings | 15 | Controller mapping scan |
| Flyway migrations | 7 | `app/backend/infrastructure/src/main/resources/db/migration` |
| Frontend pages | 11 | `app/frontend/src/app` |
| Backend test files | 45 | Source inventory |
| Frontend unit/component tests | 13 files | Source inventory |
| Playwright specs | 4 | `app/frontend/e2e` |
| GitNexus graph | 7,319 nodes / 11,674 edges / 225 flows | [GitNexus Scan](docs/reference/gitnexus-codebase-scan.md) |

## Project Structure

```text
app/
  backend/
    domain/          domain model, value objects, repository ports
    application/     use cases and service orchestration
    infrastructure/  JPA adapters and Flyway migrations
    controller/      REST controllers, API envelopes, security config
    start/           Spring Boot entry point and integration tests
  frontend/
    src/app/         Next.js App Router routes
    src/api/         typed API clients
    src/components/  UI and banking workflow components
    e2e/             Playwright specs
docs/                source-of-truth docs, validation docs, and reference evidence
scripts/             smoke and utility scripts
```

## Quick Start

### Prerequisites

- Java 17+
- Maven 3.9+
- Node.js 20+
- Docker Desktop

### Backend

```powershell
cd app/backend
mvn spring-boot:run -pl start -Dspring-boot.run.profiles=dev
```

API base URL: `http://localhost:8080/api/v1`

Swagger UI: `http://localhost:8080/swagger-ui.html`

### Frontend

```powershell
cd app/frontend
npm install
npm run dev
```

Frontend URL: `http://localhost:3000`

### Full Stack

```powershell
docker compose up --build
```

This starts PostgreSQL, the Spring Boot API, and the Next.js frontend.

## Testing And Quality

```powershell
# Backend unit/controller slice
cd app/backend
mvn test -pl domain,application,controller -q

# Backend full verify gate, including integration tests
cd app/backend
mvn verify -q

# Frontend lint, type, unit, and build
cd app/frontend
npm.cmd run lint
npx.cmd tsc --noEmit
npm.cmd test -- --run
npm.cmd run build

# Mocked browser flows
cd app/frontend
npm.cmd run test:e2e
```

Current dated evidence is recorded in [Current Implementation Status](docs/00-overview/current-implementation-status.md) and [Test Matrix](docs/TEST_MATRIX.md).

## Documentation

| Section | Content | Primary doc |
| --- | --- | --- |
| Overview | Roadmap, current status, diagrams, decisions | [docs/00-overview/master-roadmap.md](docs/00-overview/master-roadmap.md) |
| Business | Business rules, objectives, glossary | [docs/01-business/brd.md](docs/01-business/brd.md) |
| Product | PRD, feature list, release criteria | [docs/02-product/prd.md](docs/02-product/prd.md) |
| Requirements | Functional and non-functional requirements | [docs/03-requirements/srs.md](docs/03-requirements/srs.md) |
| Architecture | Modular monolith and security architecture | [docs/04-architecture/architecture.md](docs/04-architecture/architecture.md) |
| API | REST contract, OpenAPI, API/UI matrix | [docs/05-api/api-contract.md](docs/05-api/api-contract.md) |
| Database | Flyway schema and data dictionary | [docs/06-database/db-schema.md](docs/06-database/db-schema.md) |
| Flows | Customer and money movement flows | [docs/07-flows/end-to-end-business-flow.md](docs/07-flows/end-to-end-business-flow.md) |
| UI/UX | Screen inventory and frontend behavior | [docs/08-ui-ux/screen-list.md](docs/08-ui-ux/screen-list.md) |
| Testing | Test strategy, cases, matrix, evidence | [docs/09-testing/test-plan.md](docs/09-testing/test-plan.md) |
| Deployment | Docker Compose and CI/CD guidance | [docs/10-deployment/deployment-guide.md](docs/10-deployment/deployment-guide.md) |
| Operations | Troubleshooting and operations guide | [docs/11-operations/operations-guide.md](docs/11-operations/operations-guide.md) |
| Handover | Onboarding, deliverables, known issues | [docs/12-handover/handover-document.md](docs/12-handover/handover-document.md) |
| Reference | GitNexus scan, metrics, repository status | [docs/reference/README.md](docs/reference/README.md) |

## Security And Correctness Notes

- Passwords are BCrypt hashed.
- Access tokens are JWT-based.
- Refresh tokens are DB-backed and rotate on refresh.
- Logout revokes the submitted refresh token.
- Customer resources derive identity from the JWT subject, not from request bodies.
- `/api/v1/admin/**` requires `ROLE_ADMIN`.
- Transfers require `X-Idempotency-Key`.
- Money values use decimal types.
- Transaction rows store before/after balances.
- Audit writes exist for auth/session, money movement, and admin account status actions.

## Current Follow-Ups

| Area | Status |
| --- | --- |
| Database currency check | Domain/API enforce VND; schema check constraint remains optional hardening. |
| Admin frontend | Backend admin framework exists; frontend admin pages are not present. |
| Audit-log read endpoint | Audit writes exist; admin read API remains planned. |
| Frontend refresh/logout client | Backend supports refresh/logout; current frontend auth client exposes login/register. |
| Hosted CI evidence | Workflow files exist; hosted run status has not been verified from this workspace. |
