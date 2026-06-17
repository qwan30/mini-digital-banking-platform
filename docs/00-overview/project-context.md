# Project Context

| Field | Value |
|---|---|
| Project | Mini Digital Banking Platform |
| Product Type | Digital banking portfolio and learning platform |
| Runtime | Spring Boot modular monolith API plus Next.js frontend |
| Current Phase | Phase 1, local/development release |
| Main Code Paths | `app/backend`, `app/frontend` |
| Documentation Model | Docs are source of truth for target implementation and handover |

## Summary

Mini Digital Banking Platform is a compact banking system for demonstrating transaction correctness, banking business flow, API contract discipline, modular backend architecture, and frontend integration. The target Phase 1 system is a robust modular monolith before any microservice split. The backend covers user registration/login, refresh/logout session lifecycle, account management, deposits, withdrawals, immutable transaction history, idempotent transfers, admin account status controls, and audit writes. The frontend covers login/register, account pages, transfer, deposit, withdraw, profile, and dashboard customer workflows. Admin/back-office frontend screens remain planned.

Docs are intentionally fuller than current code in some areas. They describe the target implementation and handover path from business rules through deployment evidence. Code should be updated to conform to the agreed docs, and any divergence should be recorded in the decision log or known issues.

## Actors

| Actor ID | Actor | Description |
|---|---|---|
| ACT-001 | Guest | Unauthenticated visitor who can register or log in |
| ACT-002 | Customer | Authenticated user who owns accounts and performs money movement |
| ACT-003 | Admin / Back-office User | Reviews users/accounts, account states, transactions, and operational risk actions |
| ACT-004 | Developer | Maintains backend, frontend, tests, and deployment configuration |
| ACT-005 | Reviewer | Reviews correctness, security, documentation, and release readiness |
| ACT-006 | Maintainer / Handover Reader | Uses the docs to understand, operate, and extend the project |

## Current Implementation Evidence

| Concern | Evidence |
|---|---|
| Backend modules | `domain`, `application`, `infrastructure`, `controller`, `start` Maven modules |
| Database migrations | `V1__create_users.sql` through `V7__create_audit_log.sql` |
| REST controllers | Auth, user, account, transaction, transfer, and admin controllers under `app/backend/controller` |
| Frontend screens | Next.js customer routes under `app/frontend/src/app`; no admin route group is present in current source |
| CI | `.github/workflows/ci.yml`, `.github/workflows/frontend-ci.yml`, `.github/workflows/docker.yml` |
| Docker | Root `docker-compose.yml` starts PostgreSQL, backend, and frontend |

## Assumptions

| ID | Assumption |
|---|---|
| A-001 | This is a learning/portfolio banking platform, not a licensed production banking system. |
| A-002 | Phase 1 uses a modular monolith and PostgreSQL. Microservices, Kafka-first orchestration, and cloud deployment are future scope unless implemented later. |
| A-003 | Phase 1 supports `VND` only. Multi-currency remains future roadmap unless explicitly promoted. |
| A-004 | Phase 1 account types are `CHECKING`, `SAVINGS`, and `CURRENT`. |
| A-005 | Transaction history is treated as an immutable ledger for audit and review. |

## Open Questions

| ID | Question | Owner |
|---|---|---|
| OQ-001 | What exact rate limit threshold should be enforced for login/register in Phase 1? | Tech Lead |
| OQ-002 | What refresh-token/session lifecycle shape should Phase 1 use? | Tech Lead |
| OQ-003 | What exact non-functional targets should be enforced for latency, throughput, and availability? | Tech Lead |
