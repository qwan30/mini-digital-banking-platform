# Master Roadmap

| Field | Value |
| --- | --- |
| Project | Mini Digital Banking Platform |
| Status | Source-of-truth roadmap with current implementation status |
| Last updated | 2026-06-17 |
| Audience | Product, developer, reviewer, maintainer, handover reader |

## Purpose

This roadmap is the main navigation document for turning the docs into implementation work. The docs are the target source of truth, but the current codebase and executable evidence must be used to correct stale documentation. When code and docs diverge, record the divergence, decide the target behavior, then update code or docs deliberately.

## Current Phase Label

**Phase 1 local verification complete with documented follow-ups.**

The latest full local validation pass is recorded on 2026-05-25 in [current-implementation-status.md](current-implementation-status.md). The 2026-06-17 refresh verified GitNexus/source shape and refreshed documentation claims without rerunning the full backend, frontend, Docker, or browser gates.

## Completion Model

| Status | Meaning |
| --- | --- |
| Planned | Target behavior is documented but not started |
| In Progress | Work has started but evidence is incomplete or failing |
| Implemented | Code or artifact exists but verification is incomplete |
| Verified | Tests, smoke checks, or review evidence are recorded and passing |
| Completed | Documentation/work item is complete for its current scope |
| Deferred | Intentionally moved to a later milestone |

## A-Z Handover Path

| Step | Reader Question | Primary Docs | Expected Output |
| --- | --- | --- | --- |
| A | What is this project and who is it for? | [project-context.md](project-context.md), [../01-business/brd.md](../01-business/brd.md) | Clear product/business context |
| B | What decisions govern the project? | [decision-log.md](decision-log.md) | Stable decisions and remaining open decisions |
| C | What must the system do? | [../03-requirements/srs.md](../03-requirements/srs.md), [../03-requirements/functional-requirements.md](../03-requirements/functional-requirements.md), [../03-requirements/use-case-diagram.md](../03-requirements/use-case-diagram.md) | Functional and non-functional target spec plus actor/use-case diagram |
| D | What banking rules matter? | [../01-business/business-rules.md](../01-business/business-rules.md), [../07-flows/end-to-end-business-flow.md](../07-flows/end-to-end-business-flow.md) | Account, ledger, money movement, and admin rules |
| E | How should the system be built? | [../04-architecture/architecture.md](../04-architecture/architecture.md), [../04-architecture/domain-class-diagram.md](../04-architecture/domain-class-diagram.md), [../04-architecture/security-architecture.md](../04-architecture/security-architecture.md) | Module, class, security, and future architecture guidance |
| F | What API should the frontend and tests use? | [../05-api/api-contract.md](../05-api/api-contract.md), [../05-api/api-ui-contract-matrix.md](../05-api/api-ui-contract-matrix.md), [../05-api/openapi.yaml](../05-api/openapi.yaml) | Executable API contract |
| G | What UI should exist? | [../08-ui-ux/screen-list.md](../08-ui-ux/screen-list.md), [../08-ui-ux/wireframe-spec.md](../08-ui-ux/wireframe-spec.md) | Screen inventory and detailed UI behavior |
| H | How do we prove quality? | [../09-testing/test-plan.md](../09-testing/test-plan.md), [../09-testing/test-summary-report.md](../09-testing/test-summary-report.md), [../TEST_MATRIX.md](../TEST_MATRIX.md) | Test commands and evidence |
| I | How does the reviewer run it? | [../10-deployment/deployment-guide.md](../10-deployment/deployment-guide.md), [../12-handover/developer-onboarding.md](../12-handover/developer-onboarding.md) | Docker Compose demo path |
| J | What diagrams support review? | [diagram-index.md](diagram-index.md), [../07-flows/sequence-diagrams.md](../07-flows/sequence-diagrams.md), [../07-flows/activity-diagrams.md](../07-flows/activity-diagrams.md) | Complete Mermaid diagram map |
| K | What remains for future phases? | [gap-remediation-roadmap.md](gap-remediation-roadmap.md), [../12-handover/future-improvements.md](../12-handover/future-improvements.md), [../reference/repository-status.md](../reference/repository-status.md) | Roadmap beyond Phase 1 and current follow-ups |

## Milestones

| Milestone | Scope | Target Status | Exit Criteria |
| --- | --- | --- | --- |
| M0 | Documentation source-of-truth setup | Completed | Master roadmap, decision log, gap roadmap, contract matrices, shard output, harness docs, and reference evidence lane exist |
| M1 | Modular monolith business core | Verified | Auth, accounts, ledger, deposit, withdraw, transfer, account types, VND domain/API enforcement, and ownership rules are implemented with recorded backend evidence |
| M2 | API/UI contract completion | Verified for customer flows | API docs, OpenAPI, Postman, frontend clients, response envelopes, account types, transfer idempotency, and transaction history list envelope are aligned for implemented customer flows |
| M3 | Admin/back-office framework | In Progress | Backend admin user/account/status endpoints and role checks are implemented; frontend admin routes and audit-log read endpoint remain planned |
| M4 | Security baseline | In Progress | Password hashing, JWT, ownership, validation, safe errors, rotating refresh/logout, admin role enforcement, and audit writes exist; rate limiting remains incomplete |
| M5 | Frontend quality | Verified for implemented customer UI | Customer routes, unit/component tests, lint/type/build, mocked Playwright, accessibility, responsive checks, and real-stack E2E evidence are recorded |
| M6 | Docker Compose demo release | Verified locally | Compose build/start, service health, smoke business flow, and real-stack Playwright passed locally on 2026-05-25 |
| M7 | Microservices readiness | Deferred | Monolith remains the Phase 1 target; microservices work waits for explicit future-phase entry |
| M8 | Kafka roadmap | Deferred | Kafka value, metrics, event model, and outbox plan are documented without blocking Phase 1 |
| M9 | VPS/AWS roadmap | Deferred | High-level deploy path, costs, secrets, backup, and rollback are documented without hosted production claims |

## Phase 1 Definition of Done

- Docs describe the target behavior from business rules through handover.
- Backend modular monolith implements the documented Phase 1 banking flow.
- Account types include `CHECKING`, `SAVINGS`, and `CURRENT`.
- Phase 1 currency behavior is `VND` only at the domain/API layer; a database check constraint remains optional hardening.
- Transaction history is treated as an immutable ledger.
- Backend admin/back-office user/account/status APIs and permissions exist.
- Frontend admin pages and admin audit-log read API remain documented follow-ups.
- Swagger/OpenAPI is complete enough for implemented Phase 1 backend/frontend review.
- API/UI contract matrix maps implemented and planned screens to endpoints and states.
- Mocked UI checks and real API behavior are clearly separated.
- Tests and release evidence are recorded after execution.
- CI workflow files exist; hosted CI run evidence is not claimed until observed.
- Docker Compose smoke test verifies containers, API health, and full business flow.
- Real-stack E2E runs against backend and database.
- Security checklist covers JWT, refresh/session lifecycle, password hashing, ownership, validation, secrets, rate limiting, and audit logs.

## Microservices Entry Gate

Microservices work must not begin until all conditions are met:

| Gate | Required Evidence |
| --- | --- |
| Monolith stability | Core business flow works reliably |
| Test confidence | Backend, frontend, integration, and real-stack E2E suites pass or have approved exceptions |
| Docker demo | Docker Compose business-flow smoke test passes |
| API stability | OpenAPI, Postman, UI contract matrix, and frontend clients agree |
| Operational clarity | Security baseline, audit, logs, and handover docs are current |

## Working Rule

Each implementation story should trace back to this roadmap. After a story is implemented, update the relevant docs and evidence status instead of leaving docs as a one-time planning artifact.
