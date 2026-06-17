# Software Requirements Specification

| Field | Value |
|---|---|
| Project | Mini Digital Banking Platform |
| Status | In Review |
| Last updated | 2026-06-16 |

## System Boundary

The system consists of:

- Spring Boot backend API under `app/backend`.
- PostgreSQL database managed by Flyway migrations.
- Next.js frontend under `app/frontend`.
- Docker Compose local runtime at repository root.

## Functional Requirements Summary

| Module | Requirements | Current implementation stance |
|---|---|---|
| Auth | FR-001 to FR-003 | Register/login, JWT access tokens, DB-backed refresh rotation, and logout revocation exist. Current frontend auth client covers login/register. |
| Accounts | FR-004 to FR-007 | Create/list/detail, ownership checks, account type, and VND-only domain/API behavior exist. |
| Money Movement | FR-008 to FR-013 | Deposit, withdraw, transaction history, transfer, transfer idempotency, and ledger rows exist. |
| Frontend | FR-014 to FR-018 | Customer-facing routes exist for auth, dashboard, accounts, deposit, withdraw, transfer, profile, and account history. |
| Platform | FR-019 to FR-023, FR-028 to FR-030 | Docker Compose, GitHub workflow files, OpenAPI/Postman artifacts, and validation docs exist; hosted CI status is not claimed. |
| Admin/Back-office | FR-024 to FR-025 | Backend user/account/status APIs exist; frontend admin screens remain planned. |
| Audit/Security | FR-026 to FR-027 | Audit writes exist for auth/session, money movement, and admin account status actions; admin audit-log read endpoint remains planned. |

## Non-Functional Requirements Summary

| Category | Requirements |
|---|---|
| Correctness | NFR-001, NFR-002 |
| Security | NFR-003, NFR-004 |
| Observability | NFR-005 |
| Deployability | NFR-006 |
| Maintainability | NFR-007 |
| Testability | NFR-008 |
| Handover | NFR-009 |
| Accessibility/Responsiveness | NFR-010, NFR-011 |
| Security/Audit | NFR-012, NFR-013 |
| CI Reliability | NFR-014 |

## Traceability

Detailed requirement tables are split across:

- [functional-requirements.md](functional-requirements.md)
- [non-functional-requirements.md](non-functional-requirements.md)
- [permissions-matrix.md](permissions-matrix.md)
- [use-cases.md](use-cases.md)
- [use-case-diagram.md](use-case-diagram.md)
- [user-stories.md](user-stories.md)

## Current Evidence Pointers

- Current status: [../00-overview/current-implementation-status.md](../00-overview/current-implementation-status.md)
- Test matrix: [../TEST_MATRIX.md](../TEST_MATRIX.md)
- Source-derived metrics: [../reference/engineering-metrics.md](../reference/engineering-metrics.md)
- GitNexus scan: [../reference/gitnexus-codebase-scan.md](../reference/gitnexus-codebase-scan.md)
