# Mini Digital Banking Platform - Micro Execution Backlog

Generated on: 2026-05-22

This backlog converts the A-Z documentation into small BMAD execution slices. It is derived from the current `docs/` source of truth and the clarified project direction: Phase 1 proves a stable modular monolith, Docker Compose local demo, real-stack tests, aligned API/UI contracts, and a practical security baseline before microservices work begins.

## Slice 01 - Documentation Control And Reading Path

Status: Completed

Goal: Make the documentation usable as the project control center.

Source docs:
- [Master Roadmap](../../docs/00-overview/master-roadmap.md)
- [Documentation Index](../../docs/00-overview/documentation-index.md)
- [Diagram Index](../../docs/00-overview/diagram-index.md)
- [Decision Log](../../docs/00-overview/decision-log.md)
- [Docs README](../../docs/README.md)

Execution tasks:
- [x] Confirm `docs/README.md` points to the required A-Z reading order.
- [x] Confirm every major source doc is represented in `_bmad-output/shards/docs/`.
- [x] Keep open decisions in one place and avoid scattered `TBD` items.
- [x] Mark generated shards as execution views, not canonical sources.
- [x] Add Mermaid diagram index and coverage for use case, class, state, sequence, activity, ERD, user flow, and architecture diagrams.

Done evidence:
- Link checker passes for `docs/` and `_bmad-output/`.
- The next implementer can find roadmap, gaps, API/UI contracts, tests, and handover docs in under five minutes.
- Current evidence: [Current Implementation Status](../../docs/00-overview/current-implementation-status.md), [Diagram Index](../../docs/00-overview/diagram-index.md), and [Shard Output Index](../shards/README.md).

## Slice 02 - Business Domain And Account Lifecycle

Status: In Progress

Goal: Lock the Phase 1 banking domain rules before implementation changes.

Source docs:
- [BRD](../../docs/01-business/brd.md)
- [Business Rules](../../docs/01-business/business-rules.md)
- [Use Cases](../../docs/03-requirements/use-cases.md)
- [Use Case Diagram](../../docs/03-requirements/use-case-diagram.md)
- [State Machine](../../docs/07-flows/state-machine.md)

Execution tasks:
- [ ] Confirm account types are `CHECKING`, `SAVINGS`, and `CURRENT`.
- [ ] Confirm Phase 1 currency behavior is VND-only while future multi-currency remains roadmap.
- [x] Confirm account lifecycle states and transitions are documented for customer and admin actors.
- [ ] Add missing examples for account creation, activation, suspension, closure, and rejection.

Done evidence:
- Business rules and state-machine docs agree.
- Test cases can be written directly from the documented lifecycle.
- Current repo gap: backend does not store account type and does not enforce VND-only schema/code behavior.
- Diagram evidence: use case, activity, and state machine diagrams cover customer and target admin lifecycle.

## Slice 03 - Ledger And Money Invariants

Status: In Progress

Goal: Make transaction history an immutable ledger with clear balance invariants.

Source docs:
- [Business Rules](../../docs/01-business/business-rules.md)
- [End-To-End Business Flow](../../docs/07-flows/end-to-end-business-flow.md)
- [Sequence Diagrams](../../docs/07-flows/sequence-diagrams.md)
- [Activity Diagrams](../../docs/07-flows/activity-diagrams.md)
- [DB Schema](../../docs/06-database/db-schema.md)
- [Detailed Test Plan](../../docs/09-testing/detailed-test-plan.md)

Execution tasks:
- [x] Document ledger entries for deposit, withdraw, transfer debit, and transfer credit.
- [x] Confirm balances are derived from controlled money movement only.
- [x] Prohibit manual balance edits in docs and admin scope.
- [x] Add test expectations for insufficient funds, failed transfer, replay, and concurrency.

Done evidence:
- Ledger rules, database schema, API contract, and tests describe the same behavior.
- Current repo evidence: `transactions` ledger migration and backend domain/application/controller tests exist; full backend gate remains red in `start`.
- Diagram evidence: domain class, ERD, sequence, and activity diagrams cover ledger and money movement.

## Slice 04 - Auth, Refresh Session, And Security Baseline

Status: In Progress

Goal: Reach a stable local/interview demo security baseline without production overclaiming.

Source docs:
- [Security Architecture](../../docs/04-architecture/security-architecture.md)
- [Security Checklist](../../docs/04-architecture/security-checklist.md)
- [API Contract](../../docs/05-api/api-contract.md)
- [Permissions Matrix](../../docs/03-requirements/permissions-matrix.md)

Execution tasks:
- [x] Confirm password hashing, JWT access token, validation, and ownership checks.
- [ ] Finalize refresh token/session lifecycle for Phase 1.
- [ ] Add logout/session invalidation expectations.
- [x] Keep production-grade items clearly deferred.

Done evidence:
- Security checklist has status for every Phase 1 item.
- Auth/session endpoints are reflected in API docs and tests.
- Current repo evidence: JWT/password/ownership/error/correlation controls are implemented; refresh/logout/admin/audit/rate-limit controls remain open.

## Slice 05 - Account API And Ownership Rules

Status: In Progress

Goal: Make account endpoints safe, documented, and testable.

Source docs:
- [API Contract](../../docs/05-api/api-contract.md)
- [Detailed API Contract](../../docs/05-api/detailed-api-contract.md)
- [Permissions Matrix](../../docs/03-requirements/permissions-matrix.md)
- [RTM](../../docs/09-testing/rtm.md)

Execution tasks:
- [ ] Align account creation payload with account type and VND currency rules.
- [x] Confirm account list/detail endpoints reject foreign account access.
- [x] Document account status constraints and allowed actions.
- [x] Update tests for success, validation failure, and ownership failure.

Done evidence:
- Controller behavior, API contract, and UI data dependencies match.
- Current repo gap: backend account API lacks account type support and frontend account types diverge from backend response.

## Slice 06 - Deposit And Withdraw Flow

Status: In Progress

Goal: Make basic money movement reliable before transfer complexity.

Source docs:
- [API Contract](../../docs/05-api/api-contract.md)
- [Business Rules](../../docs/01-business/business-rules.md)
- [Detailed Test Plan](../../docs/09-testing/detailed-test-plan.md)
- [Wireframe Spec](../../docs/08-ui-ux/wireframe-spec.md)

Execution tasks:
- [x] Confirm deposit and withdraw request/response shapes.
- [ ] Decide whether deposit and withdraw require idempotency keys in Phase 1.
- [x] Confirm validation for positive amount, active account, and sufficient funds.
- [ ] Align UI forms, API docs, and test cases.

Done evidence:
- Deposit and withdraw pass backend tests and are represented in UI/API docs.
- Current repo evidence: backend service/controller tests exist; frontend lint/build/E2E gates are not green.

## Slice 07 - Transfer And Idempotency

Status: In Progress

Goal: Make transfer safe, replay-resistant, and ledger-consistent.

Source docs:
- [API Contract](../../docs/05-api/api-contract.md)
- [Business Rules](../../docs/01-business/business-rules.md)
- [End-To-End Business Flow](../../docs/07-flows/end-to-end-business-flow.md)
- [Detailed Test Plan](../../docs/09-testing/detailed-test-plan.md)

Execution tasks:
- [x] Keep transfer idempotency mandatory.
- [x] Document same-key same-payload replay behavior.
- [ ] Document same-key different-payload conflict behavior.
- [x] Verify debit and credit ledger entries are atomic.

Done evidence:
- Transfer tests cover success, insufficient funds, ownership, replay, conflict, and self-transfer.
- Current repo gap: duplicate-key replay exists; same-key different-payload conflict behavior is not implemented.

## Slice 08 - Transaction History API And Ledger UI

Status: In Progress

Goal: Align transaction history as a ledger list, not an unproven paginated contract.

Source docs:
- [Pagination, Filtering, Sorting](../../docs/05-api/pagination-filtering-sorting.md)
- [API Contract](../../docs/05-api/api-contract.md)
- [API/UI Contract Matrix](../../docs/05-api/api-ui-contract-matrix.md)
- [Frontend UI Requirements](../../docs/08-ui-ux/frontend-specs/FE-01_UI_Requirements.md)

Execution tasks:
- [x] Use `ApiResponse<List<TransactionResponse>>` for Phase 1 transaction history.
- [ ] Remove conflicting server total-count expectations from UI and tests.
- [x] Keep local UI sorting/filtering expectations explicit.
- [x] Document future pagination as roadmap only.

Done evidence:
- Backend, API docs, UI docs, frontend types, and tests agree on transaction history shape.
- Current repo gap: backend returns a list envelope, but frontend `transaction.api.ts` still expects `PaginatedResponse<Transaction>`.

## Slice 09 - Admin And Back-Office Framework

Status: In Progress

Goal: Include admin/back-office in Phase 1 as a bounded framework.

Source docs:
- [Permissions Matrix](../../docs/03-requirements/permissions-matrix.md)
- [API/UI Contract Matrix](../../docs/05-api/api-ui-contract-matrix.md)
- [Screen List](../../docs/08-ui-ux/screen-list.md)
- [Wireframe Spec](../../docs/08-ui-ux/wireframe-spec.md)

Execution tasks:
- [x] Confirm admin roles, permissions, and access rules.
- [x] Define admin user/account list endpoints and actions.
- [x] Require reason fields for admin audit-significant actions.
- [x] Document admin screens enough for later implementation.

Done evidence:
- Admin API, UI, permissions, and audit requirements can be implemented without guessing.
- Current repo gap: admin endpoints, admin UI routes, and audit access implementation are absent.
- Diagram evidence: target admin use case, activity, and sequence diagrams exist.

## Slice 10 - Audit Log Table And Events

Status: Planned

Goal: Make audit logging explicit and separate from user transaction history.

Source docs:
- [DB Schema](../../docs/06-database/db-schema.md)
- [Data Dictionary](../../docs/06-database/data-dictionary.md)
- [Security Checklist](../../docs/04-architecture/security-checklist.md)
- [Operations Guide](../../docs/11-operations/operations-guide.md)

Execution tasks:
- [ ] Confirm dedicated `audit_log` table fields.
- [ ] Define audit-significant actions for auth, money movement, admin actions, and security failures.
- [ ] Document actor, target, action, result, correlation id, and timestamp expectations.
- [ ] Add audit test cases or blockers.

Done evidence:
- Audit log schema and checklist match implementation target.
- Current repo gap: `audit_log` is target design only; no migration/service/tests exist.

## Slice 11 - OpenAPI, Swagger, And Postman Contract

Status: In Progress

Goal: Make executable API artifacts match the intended Phase 1 contract.

Source docs:
- [API Contract](../../docs/05-api/api-contract.md)
- [Detailed API Contract](../../docs/05-api/detailed-api-contract.md)
- [Postman Collection Notes](../../docs/05-api/postman-collection-notes.md)
- [Docker Compose Smoke Runbook](../../docs/10-deployment/docker-compose-smoke-runbook.md)

Execution tasks:
- [ ] Expand OpenAPI for auth, session, account, transaction, transfer, and admin endpoints.
- [ ] Include response envelopes, validation errors, auth errors, and ownership errors.
- [x] Distinguish mock examples from real API behavior.
- [ ] Validate Postman flow against Docker Compose backend.

Done evidence:
- Swagger/OpenAPI and Postman can be used for review without route guessing.
- Current repo gap: `openapi.yaml` has core paths but minimal schemas and no refresh/logout/admin/audit schemas.

## Slice 12 - API/UI Contract Matrix And Frontend Types

Status: In Progress

Goal: Make each screen map to real endpoints and stable response shapes.

Source docs:
- [API/UI Contract Matrix](../../docs/05-api/api-ui-contract-matrix.md)
- [Frontend API Integration Guide](../../docs/08-ui-ux/frontend-specs/FE-04_API_Integration_Guide.md)
- [Screen Specs](../../docs/08-ui-ux/frontend-specs/FE-03_Screen_Specs.md)
- [Screen List](../../docs/08-ui-ux/screen-list.md)

Execution tasks:
- [x] Map every Phase 1 screen to endpoint, auth state, loading state, empty state, error state, and success state.
- [ ] Align frontend TypeScript types with documented response envelopes.
- [x] Mark mock-only data clearly and remove fake production assumptions.
- [x] Add missing contract rows for admin screens.

Done evidence:
- A frontend developer can implement screens from the matrix without inventing API behavior.
- Current repo gap: frontend auth/account/transaction clients diverge from backend envelopes and account model.

## Slice 13 - UI Screen Specs, Wireframes, And Behavior

Status: In Progress

Goal: Make UI docs detailed enough for implementation and review.

Source docs:
- [Wireframe Spec](../../docs/08-ui-ux/wireframe-spec.md)
- [Screen List](../../docs/08-ui-ux/screen-list.md)
- [Screen Specs](../../docs/08-ui-ux/frontend-specs/FE-03_Screen_Specs.md)
- [Design System](../../docs/08-ui-ux/design-system.md)

Execution tasks:
- [x] Confirm route list and screen ownership.
- [x] Document component behavior for forms, tables, filters, dialogs, and navigation.
- [x] Document validation, disabled states, optimistic behavior, and success feedback.
- [x] Keep animation behavior subtle and tied to component state.

Done evidence:
- UI spec has enough screen detail to hand over implementation.
- Current repo gap: UI implementation exists but lint, build, and mocked E2E gates are failing.

## Slice 14 - Accessibility And Responsive Quality

Status: Planned

Goal: Make frontend quality measurable beyond visual completeness.

Source docs:
- [Accessibility](../../docs/08-ui-ux/accessibility.md)
- [Test Plan](../../docs/09-testing/test-plan.md)
- [Test Summary Report](../../docs/09-testing/test-summary-report.md)
- [Frontend UI Requirements](../../docs/08-ui-ux/frontend-specs/FE-01_UI_Requirements.md)

Execution tasks:
- [ ] Define checks for labels, focus order, keyboard path, error association, and contrast.
- [ ] Define desktop and mobile viewport evidence.
- [ ] Add accessibility/responsive acceptance criteria to critical screens.
- [ ] Record pass/fail/blocker evidence after each run.

Done evidence:
- Accessibility and responsive results are recorded in the test summary.
- Current repo gap: no completed accessibility or responsive evidence is recorded.

## Slice 15 - Real Backend And Database E2E

Status: Planned

Goal: Ensure E2E tests prove the real stack, not only mocked UI behavior.

Source docs:
- [Test Plan](../../docs/09-testing/test-plan.md)
- [Detailed Test Plan](../../docs/09-testing/detailed-test-plan.md)
- [End-To-End Business Flow](../../docs/07-flows/end-to-end-business-flow.md)
- [Docker Compose Smoke Runbook](../../docs/10-deployment/docker-compose-smoke-runbook.md)

Execution tasks:
- [ ] Define real-stack E2E setup using backend and database.
- [ ] Cover register, login, create account, deposit, withdraw, transfer, and ledger history.
- [ ] Define test data setup and cleanup.
- [ ] Separate mocked E2E from real-stack E2E in docs.

Done evidence:
- Test summary records real backend/database E2E pass/fail/blockers.
- Current repo gap: current Playwright suite is mocked and failing; real-stack E2E is not implemented.

## Slice 16 - Docker Compose Smoke Demo

Status: In Progress

Goal: Make Docker Compose the first reliable release target.

Source docs:
- [Docker Compose Smoke Runbook](../../docs/10-deployment/docker-compose-smoke-runbook.md)
- [Deployment Guide](../../docs/10-deployment/deployment-guide.md)
- [Environment Variables](../../docs/10-deployment/env-variables.md)
- [Handover Document](../../docs/12-handover/handover-document.md)

Execution tasks:
- [ ] Verify `docker compose up --build` starts PostgreSQL, backend, and frontend.
- [ ] Check container health, API health, and frontend reachability.
- [ ] Execute full business smoke flow.
- [x] Record evidence and blockers.

Done evidence:
- A reviewer can run the local demo from docs and complete the banking flow.
- Current repo evidence: `docker compose config --quiet` passes; full smoke is blocked by backend/frontend quality gates.

## Slice 17 - CI Gates And Release Evidence

Status: In Progress

Goal: Replace readiness claims with command evidence and blocking quality gates.

Source docs:
- [Test Summary Report](../../docs/09-testing/test-summary-report.md)
- [CI/CD](../../docs/10-deployment/ci-cd.md)
- [Known Issues](../../docs/12-handover/known-issues.md)
- [Branch Protection](../../docs/10-deployment/branch-protection.md)

Execution tasks:
- [x] Run backend tests and record command output summary.
- [x] Run frontend lint, type check, build, and tests.
- [ ] Make integration failures blocking once stable or document blocker clearly.
- [x] Update release readiness evidence after each meaningful run.

Done evidence:
- Test summary has dated evidence and CI behavior is honest.
- Current repo evidence: test summary is refreshed; backend full test, frontend lint/build/E2E, and CI integration gate remain unresolved.

## Slice 18 - Operations And Handover

Status: In Progress

Goal: Make the project easy to review, run, maintain, and continue.

Source docs:
- [Developer Onboarding](../../docs/12-handover/developer-onboarding.md)
- [Repository Guide](../../docs/12-handover/repository-guide.md)
- [Operations Guide](../../docs/11-operations/operations-guide.md)
- [Troubleshooting](../../docs/11-operations/troubleshooting.md)

Execution tasks:
- [x] Update local setup and reviewer reading order.
- [x] Keep known issues current and specific.
- [x] Add recovery/troubleshooting steps for Docker Compose.
- [x] Link evidence docs from handover.

Done evidence:
- A new maintainer can continue work from docs and current blockers.
- Current repo evidence: known issues and current implementation status are updated from live scan.

## Slice 19 - Microservices Entry Gate

Status: Completed

Goal: Prevent premature microservices work before the monolith is stable.

Source docs:
- [Master Roadmap](../../docs/00-overview/master-roadmap.md)
- [Microservices Readiness Checklist](../../docs/04-architecture/microservices-readiness-checklist.md)
- [Architecture](../../docs/04-architecture/architecture.md)
- [Module Breakdown](../../docs/04-architecture/module-breakdown.md)

Execution tasks:
- [x] Define green checklist for monolith stability, API contract, tests, Docker demo, and evidence.
- [x] Keep service boundary notes as future architecture only.
- [x] Confirm no Phase 1 task depends on Kafka or distributed deployment.
- [x] Add measurable criteria before starting service split.

Done evidence:
- Microservices work has an explicit entry gate and cannot bypass Phase 1 quality.
- Current repo evidence: microservices readiness is documented as gated and deferred until monolith evidence is green.

## Slice 20 - Kafka, VPS, And AWS Roadmap

Status: Completed

Goal: Preserve advanced roadmap content while keeping Phase 1 focused.

Source docs:
- [Scalability](../../docs/04-architecture/scalability.md)
- [Microservices Readiness Checklist](../../docs/04-architecture/microservices-readiness-checklist.md)
- [Detailed Deployment CI/CD](../../docs/10-deployment/detailed-deployment-cicd.md)
- [Future Improvements](../../docs/12-handover/future-improvements.md)

Execution tasks:
- [x] Describe Kafka as a measurable future improvement, not decoration.
- [x] Define target metrics Kafka or microservices should improve.
- [x] Keep VPS/AWS at two-level roadmap detail for now.
- [x] Link future hosted deployment to security, backup, rollback, and observability prerequisites.

Done evidence:
- Roadmap remains complete from A-Z, while Phase 1 remains Docker Compose and modular monolith.
- Current repo evidence: advanced deployment and Kafka content is roadmap-only and does not block Phase 1.
