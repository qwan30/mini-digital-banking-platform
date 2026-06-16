# Gap Remediation Roadmap

| Field | Value |
|---|---|
| Project | Mini Digital Banking Platform |
| Status | Draft for planning |
| Last updated | 2026-05-22 |
| Source | Docs gap review and stakeholder clarification |

## Positioning Decision

This project is an interview demo and local learning project focused on banking business flow, transaction correctness, API discipline, frontend integration, and maintainable architecture. It is not positioned as a public production banking release. Documentation is the target source of truth for implementation, review, interview explanation, and handover.

The documentation should still describe the full A-Z roadmap, including modular monolith, microservices, Kafka, VPS/AWS, CI/CD, operations, and security maturity. Execution must be milestone-based: prove the Phase 1 modular monolith first, then proceed to microservices and higher deployment maturity.

## Execution Principles

- Phase 1 must make the modular monolith robust before any microservice split.
- Docs should be complete from A-Z, then decomposed into smaller implementation stories and tasks.
- Implementation should conform to the agreed docs; divergence must be recorded and resolved deliberately.
- Advanced roadmap items may stay in docs, but must be labeled as later milestones when not implemented.
- Release readiness requires current evidence, not only intended commands.
- API, UI specs, tests, and docs must converge on the same contract.
- Security should be stable for local/interview demo use: JWT, password hashing, ownership checks, safe secrets, validation, rate-limit-ready design, and audit-friendly records.
- Docker Compose is the first release target. VPS/AWS are later milestones.

## Milestone Map

| Milestone | Name | Goal | Exit Evidence |
|---|---|---|---|
| M0 | Planning and documentation alignment | Make docs reflect current scope, roadmap, and known gaps clearly | Gap roadmap linked from docs, open questions consolidated |
| M1 | Modular monolith release evidence | Prove backend/frontend quality gates and make CI meaningful | Backend, frontend, and integration results recorded; CI no longer hides critical failures |
| M2 | API/UI contract reconciliation | Make backend API, OpenAPI, Postman, UI integration docs, and frontend code agree | Contract diff resolved and UI specs updated |
| M3 | Banking flow hardening | Strengthen money movement, idempotency, ownership, ledger, and concurrency behavior | Passing tests for deposit, withdraw, transfer, replay, and forbidden access |
| M4 | Admin/back-office framework | Add Phase 1 requirements, API contract, and UI/wireframe framework for operational account/user management | Role/scope docs, API decision, UI spec, and implementation stories defined |
| M5 | Frontend release quality | Cover accessibility, responsive behavior, and E2E business flows | Playwright/manual evidence and frontend test summary updated |
| M6 | Docker Compose demo release | Make one-command local demo reliable | Docker Compose smoke test and demo runbook pass |
| M7 | Demo security and operations baseline | Avoid production claims while making the demo safe and maintainable | Security checklist, refresh/session decision, audit log design, env handling, logging, backup notes, and known limits documented |
| M8 | Microservices/Kafka readiness | Prepare the future split without weakening Phase 1 | Readiness checklist, ADRs, boundaries, measurable Kafka goals, events, and outbox roadmap ready |
| M9 | VPS/AWS roadmap | Keep deployment growth path documented at high level but explicitly future scope | VPS/AWS plan separated from Phase 1 release criteria |

## Epic and Story Plan

### Epic 1: Documentation Truth and Planning Control

**Goal:** Keep the docs comprehensive while removing ambiguity between current implementation, Phase 1 execution, and future roadmap.

#### Story 1.1: Consolidate open questions and decisions

As a maintainer, I want open questions gathered into one decision log so that execution does not depend on scattered assumptions.

**Tasks**

- Create or update a decision log under `docs/00-overview/`.
- Link open questions from product, architecture, API, database, security, testing, deployment, and handover docs.
- Mark each item as `Decision`, `Open`, `Deferred`, or `Future Roadmap`.
- Record the decision that the project is an interview/local demo, not a public production release.

**Acceptance Criteria**

- All known open questions have an owner or default decision.
- Phase 1, Phase 2, and Phase 3 language is consistent across docs.
- Docs no longer imply production readiness for Phase 1.

#### Story 1.2: Separate current release criteria from roadmap content

As a developer, I want docs to show what is required now and what is future scope so that implementation can be planned correctly.

**Tasks**

- Update PRD release criteria to distinguish Phase 1 Docker Compose release from later VPS/AWS goals.
- Keep Kafka/AWS/microservices sections, but label them as roadmap unless implemented.
- Update `docs/12-handover/known-issues.md` with accepted limits and active blockers.

**Acceptance Criteria**

- Phase 1 exit criteria are clear and measurable.
- Future roadmap items stay visible without blocking the modular monolith milestone.

### Epic 2: Release Evidence and CI Gates

**Goal:** Replace `TBD` release readiness with actual command results and make CI failures meaningful.

#### Story 2.1: Run and record quality gates

As a reviewer, I want current backend/frontend test evidence so that release readiness is based on facts.

**Tasks**

- Run backend unit/controller tests from `app/backend`.
- Run backend integration tests or record the exact blocker if Docker/Testcontainers is unavailable.
- Run frontend lint, type check, build, unit tests, and E2E where possible.
- Update `docs/09-testing/test-summary-report.md` and PRD release criteria statuses.

**Acceptance Criteria**

- Test summary includes pass/fail/blocked counts and command evidence.
- Any blocked suite has a concrete blocker and next action.
- PRD `RC-001`, `RC-002`, and `RC-003` no longer remain generic `TBD`.

#### Story 2.2: Make CI integration failures visible

As a maintainer, I want CI to show real integration-test failures so that broken behavior is not hidden.

**Tasks**

- Review `.github/workflows/ci.yml` integration step using `|| true`.
- Decide whether integration tests are blocking now or reported as an allowed non-blocking matrix job.
- Update docs and CI workflow consistently.

**Acceptance Criteria**

- CI behavior is explicit: blocking, non-blocking with artifact, or skipped with reason.
- `docs/12-handover/known-issues.md` reflects the final choice.

### Epic 3: API and UI Contract Alignment

**Goal:** Make backend controllers, OpenAPI, Postman, UI specs, frontend API clients, and tests agree.

#### Story 3.1: Reconcile response envelopes and pagination

As a frontend developer, I want transaction history response shape to match UI table needs so that pagination and filters work reliably.

**Tasks**

- Compare `docs/05-api/api-contract.md`, `docs/05-api/openapi.yaml`, `docs/05-api/detailed-api-contract.md`, and frontend API types.
- Decide whether transaction history returns only a list or includes pagination metadata.
- Update backend service/controller if metadata is required.
- Update UI specs and tests to match the final response shape.

**Acceptance Criteria**

- API docs, OpenAPI, frontend integration docs, and code agree on transaction history shape.
- UI table behavior is testable with the documented contract.

#### Story 3.2: Align Postman and OpenAPI with current controllers

As a reviewer, I want executable API artifacts so that contract review is fast.

**Tasks**

- Validate Postman collection routes against controllers.
- Expand OpenAPI beyond summary-only paths with schemas, headers, errors, and examples.
- Include idempotency headers for all endpoints that require them.

**Acceptance Criteria**

- Postman collection can run against local Docker Compose or documents any setup requirement.
- OpenAPI includes request/response schema coverage for core banking endpoints.

### Epic 4: Banking Flow and Idempotency Hardening

**Goal:** Strengthen the core banking behavior before microservices work begins.

#### Story 4.1: Harden money movement idempotency

As a customer, I want repeated money-movement requests to avoid accidental duplicate effects so that retries are safe.

**Tasks**

- Keep transfer idempotency as mandatory.
- Decide and implement whether deposit and withdraw also require `X-Idempotency-Key`.
- Align migration comments, API docs, backend behavior, frontend hooks, and tests.
- Add tests for same-key replay and same-key-different-payload conflict.

**Acceptance Criteria**

- All implemented idempotent endpoints have consistent API, code, and test behavior.
- Duplicate safe retry does not create duplicate ledger effects.
- Conflicting retry payloads return the documented error.

#### Story 4.2: Verify ownership, ledger, and concurrency rules

As a backend reviewer, I want core financial invariants proven so that the monolith is credible before service splitting.

**Tasks**

- Ensure account ownership checks cover read and write paths.
- Ensure transfer, deposit, and withdraw create correct immutable transaction records.
- Run or add integration tests for insufficient funds, self-transfer, replay, and concurrent transfer attempts.

**Acceptance Criteria**

- No test permits foreign account access.
- No transfer can create partial debit/credit state.
- Concurrent transfer behavior is documented and tested.

### Epic 5: Admin and Back-office Framework

**Goal:** Include admin/back-office in Phase 1 as a framework without overbuilding a full operations portal.

#### Story 5.1: Define admin scope and roles

As a product owner, I want admin/back-office scope defined so that operational features do not remain vague.

**Tasks**

- Add admin actor, permissions, and use cases to requirements docs.
- Define Phase 1 minimum: view users/accounts, suspend/reactivate/freeze account, inspect transactions, no manual balance edit.
- Update state-machine docs to show which transitions require admin authority.

**Acceptance Criteria**

- Admin/back-office is no longer just a known issue.
- Phase 1 admin requirements are explicit and bounded.

#### Story 5.2: Prepare implementation stories for admin API/UI

As a developer, I want admin work split into small stories so that it can be implemented safely later.

**Tasks**

- Define admin API contracts and frontend screen specs.
- Add authorization rules and test cases.
- Decide whether admin UI is required before the first Docker Compose demo.

**Acceptance Criteria**

- Admin framework can be implemented without redesigning auth or account state rules.

### Epic 6: Frontend Quality, Accessibility, and E2E

**Goal:** Make the frontend match banking workflows, contracts, accessibility expectations, and responsive behavior.

#### Story 6.1: Update UI specs to match final API contract

As a frontend reviewer, I want screen specs to reflect the real API so that future implementation does not guess.

**Tasks**

- Update `docs/08-ui-ux/frontend-specs/FE-04_API_Integration_Guide.md`.
- Update screen specs for dashboard, account detail, deposit, withdraw, transfer, profile, and admin framework screens.
- Add loading, empty, error, success, and validation states.

**Acceptance Criteria**

- Every protected screen has route, data dependencies, validation, error state, and test expectation.

#### Story 6.2: Add accessibility and responsive evidence

As a user, I want the app to work on common desktop and mobile sizes with accessible controls.

**Tasks**

- Run manual or automated accessibility checks for labels, focus order, keyboard path, error association, and contrast.
- Run responsive checks for key routes.
- Update `docs/08-ui-ux/accessibility.md` and test summary.

**Acceptance Criteria**

- Accessibility checklist no longer stays entirely `TBD`.
- Critical flows are checked on desktop and mobile viewport sizes.

#### Story 6.3: Strengthen E2E from mocked flow to real stack flow

As a reviewer, I want E2E to prove the real Docker Compose stack, not only mocked browser routes.

**Tasks**

- Keep unit-level mocked browser tests where useful.
- Add real-stack Playwright path for register, login, create account, deposit, withdraw, transfer, and transaction history.
- Define test data setup and cleanup strategy.

**Acceptance Criteria**

- E2E evidence distinguishes mocked UI tests from real backend-integrated tests.
- Docker Compose demo flow can be verified by script or documented manual run.

### Epic 7: Docker Compose Demo Release

**Goal:** Make Docker Compose the first reliable release target.

#### Story 7.1: Prove one-command local startup

As a reviewer, I want one command to start the stack so that the demo is easy to evaluate.

**Tasks**

- Validate `docker compose up --build`.
- Confirm frontend can reach backend correctly from browser and container context.
- Add health checks or smoke checks where missing.
- Update deployment guide with exact verification steps.

**Acceptance Criteria**

- Docker Compose smoke test has recorded evidence.
- Known failures are documented with fixes or accepted blockers.

#### Story 7.2: Add demo runbook and optional seed strategy

As a reviewer, I want a fast path to evaluate the project without manual guesswork.

**Tasks**

- Decide whether seeded demo users/accounts are needed before first review.
- If seed data is deferred, provide a manual setup script or Postman flow.
- Update handover and README links.

**Acceptance Criteria**

- Reviewer can complete a demo using documented commands and sample requests.

### Epic 8: Demo Security and Operations Baseline

**Goal:** Reach a stable local/interview security baseline without claiming production banking maturity.

#### Story 8.1: Clarify security baseline and non-goals

As a maintainer, I want security docs to state what is implemented and what is intentionally deferred.

**Tasks**

- Document demo security baseline: password hashing, JWT auth, server-side ownership checks, validation, safe env secrets, correlation IDs.
- Document deferred production items: refresh-token rotation, full revocation, WAF, full audit warehouse, production secret manager.
- Decide whether login/register rate limiting is needed for Phase 1.

**Acceptance Criteria**

- Security docs no longer overclaim production readiness.
- Deferred security items have a roadmap placement.

#### Story 8.2: Align operations docs with Docker Compose target

As a maintainer, I want operations docs to fit the first release target.

**Tasks**

- Update backup/restore docs for local PostgreSQL and future hosted targets.
- Define RPO/RTO as not applicable for local demo, with future hosted target TBD.
- Update incident/troubleshooting docs around local Docker Compose.

**Acceptance Criteria**

- Operations docs are useful for local demo and honest about production gaps.

### Epic 9: Microservices, Kafka, VPS, and AWS Roadmap

**Goal:** Keep advanced roadmap content available while preventing it from blocking Phase 1.

#### Story 9.1: Prepare microservice split readiness notes

As a developer, I want clear future boundaries so that the monolith can evolve without premature splitting.

**Tasks**

- Keep service boundary notes for user, account, transaction, and notification.
- Define events and outbox pattern as future implementation.
- Add criteria for when microservices work may begin.

**Acceptance Criteria**

- Microservices work is gated by monolith evidence, not by calendar date.

#### Story 9.2: Separate VPS/AWS roadmap from Phase 1 release

As a maintainer, I want deployment roadmap clarity so that Docker Compose remains the first target.

**Tasks**

- Label VPS/AWS deployment docs as later milestones.
- Keep cost, security group, secret, backup, and rollback notes as future scope.
- Define minimum evidence required before moving beyond Docker Compose.

**Acceptance Criteria**

- Docker Compose release can be completed without AWS/VPS setup.
- Future deployment docs remain discoverable and consistent.

## Recommended Implementation Order

1. Epic 1 - documentation decisions and roadmap control.
2. Epic 2 - release evidence and CI visibility.
3. Epic 3 - API/UI contract reconciliation.
4. Epic 4 - banking flow and idempotency hardening.
5. Epic 7 - Docker Compose demo proof.
6. Epic 6 - frontend accessibility, responsive, and E2E quality.
7. Epic 8 - demo security and operations baseline.
8. Epic 5 - admin/back-office framework.
9. Epic 9 - microservices/Kafka/VPS/AWS roadmap readiness.

## Immediate Next Slice

The next practical slice should be Epic 2 plus the contract-check part of Epic 3:

- Run backend/frontend quality gates.
- Remove or justify non-blocking CI integration behavior.
- Update test summary and release criteria.
- Compare API docs/OpenAPI/Postman/frontend types against controllers and frontend API clients.
- Decide transaction history pagination shape.

This slice creates evidence before deeper implementation work and prevents the plan from depending on stale documentation.
