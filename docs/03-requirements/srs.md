# Software Requirements Specification

| Field | Value |
|---|---|
| Project | Mini Digital Banking Platform |
| Status | In Review |

## System Boundary

The system consists of:

- Spring Boot backend API under `app/backend`.
- PostgreSQL database managed by Flyway migrations.
- Next.js frontend under `app/frontend`.
- Docker Compose local runtime at repository root.

## Functional Requirements Summary

| Module | Requirements |
|---|---|
| Auth | FR-001 to FR-003 |
| Accounts | FR-004 to FR-007 |
| Money Movement | FR-008 to FR-013 |
| Frontend | FR-014 to FR-018 |
| Platform | FR-019 to FR-023, FR-028 to FR-030 |
| Admin/Back-office | FR-024 to FR-025 |
| Audit/Security | FR-026 to FR-027 |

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
