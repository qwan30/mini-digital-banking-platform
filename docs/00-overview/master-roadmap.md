# Master Roadmap

| Field | Value |
|---|---|
| Project | Mini Digital Banking Platform |
| Status | Source-of-truth roadmap with live implementation status |
| Last updated | 2026-05-22 |
| Audience | Product, developer, reviewer, maintainer, handover reader |

## Purpose

This roadmap is the main navigation document for turning the docs into implementation work. The docs are the target source of truth: implementation should conform to the agreed docs, not the other way around. When code and docs diverge, record the divergence, decide the target behavior, then update code or docs deliberately.

## Completion Model

| Status | Meaning |
|---|---|
| Planned | Target behavior is documented but not started |
| In Progress | Work has started but evidence is incomplete or failing |
| Implemented | Code or artifact exists but verification is incomplete |
| Verified | Tests, smoke checks, or review evidence are recorded and passing |
| Completed | Documentation/work item is complete for its current scope |
| Deferred | Intentionally moved to a later milestone |

## A-Z Handover Path

| Step | Reader Question | Primary Docs | Expected Output |
|---|---|---|---|
| A | What is this project and who is it for? | [project-context.md](project-context.md), [../01-business/brd.md](../01-business/brd.md) | Clear product/business context |
| B | What decisions govern the project? | [decision-log.md](decision-log.md) | Stable decisions and remaining open decisions |
| C | What must the system do? | [../03-requirements/srs.md](../03-requirements/srs.md), [../03-requirements/functional-requirements.md](../03-requirements/functional-requirements.md), [../03-requirements/use-case-diagram.md](../03-requirements/use-case-diagram.md) | Functional and non-functional target spec plus actor/use-case diagram |
| D | What banking rules matter? | [../01-business/business-rules.md](../01-business/business-rules.md), [../07-flows/end-to-end-business-flow.md](../07-flows/end-to-end-business-flow.md) | Account, ledger, money movement, and admin rules |
| E | How should the system be built? | [../04-architecture/architecture.md](../04-architecture/architecture.md), [../04-architecture/domain-class-diagram.md](../04-architecture/domain-class-diagram.md), [../04-architecture/security-architecture.md](../04-architecture/security-architecture.md) | Module, class, security, and future architecture guidance |
| F | What API should the frontend and tests use? | [../05-api/api-contract.md](../05-api/api-contract.md), [../05-api/api-ui-contract-matrix.md](../05-api/api-ui-contract-matrix.md), [../05-api/openapi.yaml](../05-api/openapi.yaml) | Executable API contract |
| G | What UI should exist? | [../08-ui-ux/screen-list.md](../08-ui-ux/screen-list.md), [../08-ui-ux/wireframe-spec.md](../08-ui-ux/wireframe-spec.md) | Screen inventory and detailed UI behavior |
| H | How do we prove quality? | [../09-testing/test-plan.md](../09-testing/test-plan.md), [../09-testing/test-summary-report.md](../09-testing/test-summary-report.md) | Test commands and evidence |
| I | How does the reviewer run it? | [../10-deployment/deployment-guide.md](../10-deployment/deployment-guide.md), [../12-handover/developer-onboarding.md](../12-handover/developer-onboarding.md) | Docker Compose demo path |
| J | What diagrams support review? | [diagram-index.md](diagram-index.md), [../07-flows/sequence-diagrams.md](../07-flows/sequence-diagrams.md), [../07-flows/activity-diagrams.md](../07-flows/activity-diagrams.md) | Complete Mermaid diagram map |
| K | What remains for future phases? | [gap-remediation-roadmap.md](gap-remediation-roadmap.md), [../12-handover/future-improvements.md](../12-handover/future-improvements.md) | Roadmap beyond Phase 1 |

## Milestones

| Milestone | Scope | Target Status | Exit Criteria |
|---|---|---|---|
| M0 | Documentation source-of-truth setup | Completed | Master roadmap, decision log, gap roadmap, contract matrices, shard output, and micro execution slices exist |
| M1 | Modular monolith business core | In Progress | Auth, accounts, ledger, deposit, withdraw, transfer, and ownership exist; account type support, full backend start test, and VND-only enforcement remain incomplete |
| M2 | API/UI contract completion | In Progress | Core API docs, OpenAPI, Postman, and frontend clients exist; response shapes and frontend types still diverge |
| M3 | Admin/back-office framework | In Progress | Admin docs, API contracts, UI wireframes, permissions, and state transitions are specified; implementation is absent |
| M4 | Security baseline | In Progress | Password hashing, JWT, ownership, validation, safe errors, and correlation IDs have code/tests; refresh/logout, admin role enforcement, audit log, and rate limiting remain incomplete |
| M5 | Frontend quality | In Progress | Frontend routes, components, and unit tests exist; lint, build, mocked E2E, accessibility, responsive, and real-stack E2E evidence are not green |
| M6 | Docker Compose demo release | In Progress | Compose config is valid; full container health/API/full-flow smoke is not verified |
| M7 | Microservices readiness | Deferred | Monolith stable, tests pass, Docker demo passes, API contract stable, and readiness checklist is green |
| M8 | Kafka roadmap | Deferred | Kafka value, metrics, event model, and outbox plan are documented |
| M9 | VPS/AWS roadmap | Deferred | High-level deploy path, costs, secrets, backup, and rollback are documented without blocking Phase 1 |

## Phase 1 Definition of Done

- Docs describe the target behavior from business rules through handover.
- Backend modular monolith implements the documented Phase 1 banking flow.
- Account types include `CHECKING`, `SAVINGS`, and `CURRENT`.
- Phase 1 currency behavior is `VND` only; multi-currency remains future roadmap.
- Transaction history is treated as an immutable ledger.
- Admin/back-office has documented API/UI framework and permissions.
- Swagger/OpenAPI is complete enough for review and frontend integration.
- API/UI contract matrix maps each screen to endpoints and states.
- Mocked UI checks and real API behavior are clearly separated.
- Tests and release evidence are recorded after execution.
- CI integration tests are blocking once stable, or explicitly documented as temporary non-blocking.
- Docker Compose smoke test verifies containers, API health, and full business flow.
- Real-stack E2E runs against backend and database.
- Security checklist covers JWT, refresh/session lifecycle, password hashing, ownership, validation, secrets, rate limiting, and audit logs.

## Microservices Entry Gate

Microservices work must not begin until all conditions are met:

| Gate | Required Evidence |
|---|---|
| Monolith stability | Core business flow works reliably |
| Test confidence | Backend, frontend, integration, and real-stack E2E suites pass or have approved exceptions |
| Docker demo | Docker Compose business-flow smoke test passes |
| API stability | OpenAPI, Postman, UI contract matrix, and frontend clients agree |
| Operational clarity | Security baseline, audit, logs, and handover docs are current |

## Working Rule

Each implementation story should trace back to this roadmap. After a story is implemented, update the relevant docs and evidence status instead of leaving docs as a one-time planning artifact.
