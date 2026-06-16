# Microservices Readiness Checklist

| Field | Value |
|---|---|
| Project | Mini Digital Banking Platform |
| Status | Future roadmap gate |
| Last updated | 2026-05-22 |

## Decision

Microservices, Kafka, and cloud deployment remain in the A-Z roadmap, but implementation must not start until the modular monolith is stable. The goal is to avoid premature distributed complexity and to make the later split measurable.

## Entry Gates

| Gate ID | Gate | Required Evidence |
|---|---|---|
| MSG-001 | Backend monolith business flow is stable | Auth, accounts, ledger, deposit, withdraw, transfer, and admin framework pass tests |
| MSG-002 | API contract is stable | OpenAPI, Postman, API docs, UI matrix, and frontend clients agree |
| MSG-003 | Docker Compose demo passes | Containers healthy, API healthy, and full business flow succeeds |
| MSG-004 | Real-stack E2E passes | Browser flow runs against backend and database |
| MSG-005 | Security baseline is green | Security checklist complete or exceptions accepted |
| MSG-006 | Handover docs are current | Master roadmap, known issues, release evidence, and onboarding docs updated |

## Future Service Boundaries

| Service | Responsibility | Split Trigger |
|---|---|---|
| user-service | Registration, login/session lifecycle, user profile | Auth/session logic is stable and tested |
| account-service | Account lifecycle, account status, ownership | Account/admin framework is stable |
| transaction-service | Deposit, withdraw, transfer, ledger, idempotency | Financial invariants are proven under concurrency |
| notification-service | Async notification consumption | Kafka roadmap moves from concept to implementation |
| audit-service or audit module | Audit log access and retention | Audit volume or separation requirement appears |

## Kafka Roadmap Intent

Kafka should be introduced to demonstrate measurable event-driven behavior, not just to add a tool. The future Kafka milestone should define:

- Event model, starting with `TransferCompletedEvent`.
- Producer/consumer ownership.
- Outbox strategy for reliable delivery.
- Retry, duplicate, and poison-message behavior.
- Metrics before and after the event-driven split, such as request latency, decoupled notification reliability, throughput under load, or recovery behavior.

## Do Not Start Microservices If

- Integration tests are hidden or non-blocking without an accepted exception.
- Docker Compose demo cannot complete a real business flow.
- API and UI contracts disagree.
- Ledger/idempotency behavior is not proven.
- Security/session/audit baseline is not documented.
