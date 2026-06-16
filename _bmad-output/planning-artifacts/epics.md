---
stepsCompleted: [1]
inputDocuments:
  - docs/00-overview/project-context.md
  - docs/00-overview/gap-remediation-roadmap.md
  - docs/01-business/brd.md
  - docs/02-product/prd.md
  - docs/03-requirements/srs.md
  - docs/04-architecture/architecture.md
  - docs/05-api/api-contract.md
  - docs/08-ui-ux/screen-list.md
  - docs/09-testing/test-plan.md
  - docs/12-handover/known-issues.md
---

# mini-digital-banking-platform - Epic Breakdown

> Updated execution view: use [micro-execution-backlog.md](micro-execution-backlog.md) for smaller story/task slices, and use [../execution-slices/index.md](../execution-slices/index.md) for the sharded per-slice files.

## Overview

This document decomposes the current documentation gaps into implementable epics and stories. It follows the project decision that documentation remains A-Z and roadmap-complete, while execution first proves the Phase 1 modular monolith before microservices, Kafka, VPS, or AWS work.

## Requirements Inventory

### Functional Requirements

FR1: Register users with email, password, and profile data.
FR2: Authenticate users and return JWT access tokens.
FR3: Return the authenticated user's profile.
FR4: Create accounts for authenticated users.
FR5: List accounts owned by the authenticated user.
FR6: Return one owned account and reject foreign account access.
FR7: Deposit a positive amount into an owned active account.
FR8: Withdraw a positive amount when funds are sufficient.
FR9: Reject withdrawals and transfers that would create invalid balance state.
FR10: Transfer a positive amount between accounts with idempotency protection.
FR11: Return transaction history with filters and a final agreed pagination shape.
FR12: Support frontend register, login, account, money movement, profile, and dashboard flows.
FR13: Provide Docker Compose based local startup.
FR14: Define Phase 1 admin/back-office framework requirements.

### NonFunctional Requirements

NFR1: Balance mutation operations must be atomic.
NFR2: Money values must use decimal types and avoid floating point precision.
NFR3: Protected API endpoints require JWT authentication.
NFR4: Users must only access their own accounts and transactions.
NFR5: Requests should be traceable by correlation IDs.
NFR6: Local runtime should start through Docker Compose.
NFR7: Domain logic should remain framework-independent.
NFR8: Business logic should be testable without a running database.
NFR9: Frontend release quality should include accessibility, responsive behavior, and E2E evidence.
NFR10: Security baseline should be stable for local/interview demo use without claiming production banking readiness.

### Additional Requirements

- Keep the modular monolith as the first execution milestone.
- Keep microservices, Kafka, VPS, and AWS in the roadmap docs, but do not let them block Phase 1.
- Replace `TBD` release readiness with actual evidence.
- Resolve CI behavior where backend integration failures are currently hidden.
- Reconcile API docs, OpenAPI, Postman, frontend API clients, and UI specs.
- Make Docker Compose the first release target.
- Keep future hosted backup, restore, secrets, and production hardening documented as roadmap work.

### UX Design Requirements

UX-DR1: Every critical screen must document route, data dependencies, loading state, empty state, error state, and success state.
UX-DR2: Money movement forms must validate input before API submission.
UX-DR3: Transaction history UI must match the final backend response shape for filters and pagination.
UX-DR4: Critical flows must be checked for accessibility: labels, focus order, keyboard path, error association, and contrast.
UX-DR5: Critical flows must be checked on desktop and mobile viewport sizes.
UX-DR6: E2E coverage must distinguish mocked UI tests from real-stack Docker Compose tests.

### FR Coverage Map

| Epic | Covered Requirements |
|---|---|
| Epic 1 | FR12, FR13, FR14, NFR6, NFR10 |
| Epic 2 | FR1-FR13, NFR1-NFR9 |
| Epic 3 | FR10-FR12, UX-DR1, UX-DR3 |
| Epic 4 | FR6-FR11, NFR1, NFR2, NFR4 |
| Epic 5 | FR14, NFR3, NFR4, NFR10 |
| Epic 6 | FR12, UX-DR1-UX-DR6 |
| Epic 7 | FR13, NFR6 |
| Epic 8 | NFR3-NFR6, NFR10 |
| Epic 9 | Roadmap requirements |

## Epic List

| Epic | Title | Primary Outcome |
|---|---|---|
| 1 | Documentation Truth and Planning Control | Scope, roadmap, and decisions are clear |
| 2 | Release Evidence and CI Gates | Release readiness has current evidence |
| 3 | API and UI Contract Alignment | API, OpenAPI, Postman, UI specs, and frontend agree |
| 4 | Banking Flow and Idempotency Hardening | Core financial invariants are proven |
| 5 | Admin and Back-office Framework | Phase 1 admin scope is explicit and bounded |
| 6 | Frontend Quality, Accessibility, and E2E | UI quality is testable and documented |
| 7 | Docker Compose Demo Release | One-command local demo is reliable |
| 8 | Demo Security and Operations Baseline | Security/ops are honest and usable for demo |
| 9 | Microservices, Kafka, VPS, and AWS Roadmap | Advanced roadmap is preserved but gated |

## Epic 1: Documentation Truth and Planning Control

Goal: Keep docs comprehensive while removing ambiguity between current implementation, Phase 1 execution, and future roadmap.

### Story 1.1: Consolidate open questions and decisions

As a maintainer,
I want open questions gathered into one decision log,
So that execution does not depend on scattered assumptions.

**Acceptance Criteria:**

Given the current docs contain scattered open questions,
When the decision log is updated,
Then each question has a status of `Decision`, `Open`, `Deferred`, or `Future Roadmap`.

Given the project is an interview/local demo,
When release docs are reviewed,
Then they do not claim public production readiness.

**Tasks:**

- Create or update a decision log under `docs/00-overview/`.
- Link open questions from product, architecture, API, database, security, testing, deployment, and handover docs.
- Record the execution decision: modular monolith first, microservices later.

### Story 1.2: Separate current release criteria from roadmap content

As a developer,
I want docs to show what is required now and what is future scope,
So that implementation can be planned correctly.

**Acceptance Criteria:**

Given Phase 2/3 docs mention Kafka, VPS, and AWS,
When Phase 1 release criteria are read,
Then Docker Compose and modular monolith evidence are the only release blockers.

**Tasks:**

- Update PRD release criteria to distinguish Phase 1 Docker Compose from later deployment maturity.
- Keep Kafka/AWS/microservices content but label it as roadmap where not implemented.
- Update known issues with accepted limits and active blockers.

## Epic 2: Release Evidence and CI Gates

Goal: Replace `TBD` readiness with command evidence and make CI failures visible.

### Story 2.1: Run and record quality gates

As a reviewer,
I want current backend/frontend test evidence,
So that release readiness is based on facts.

**Acceptance Criteria:**

Given backend and frontend checks are run,
When `docs/09-testing/test-summary-report.md` is updated,
Then it includes pass/fail/blocked counts, command names, and notes.

Given a suite is blocked,
When the report is reviewed,
Then the blocker and next action are explicit.

**Tasks:**

- Run backend unit/controller tests.
- Run backend integration tests or record Docker/Testcontainers blocker.
- Run frontend lint, type check, build, unit tests, and E2E where possible.
- Update PRD release criteria statuses.

### Story 2.2: Make CI integration failures visible

As a maintainer,
I want integration-test CI behavior to be explicit,
So that broken behavior is not hidden.

**Acceptance Criteria:**

Given `.github/workflows/ci.yml` has an integration step,
When CI is updated,
Then integration failures are either blocking or clearly reported as accepted non-blocking evidence.

**Tasks:**

- Review and update the integration test step currently using `|| true`.
- Update known issues with the final decision.
- Preserve artifacts for failed test reports.

## Epic 3: API and UI Contract Alignment

Goal: Make backend controllers, OpenAPI, Postman, UI specs, frontend API clients, and tests agree.

### Story 3.1: Reconcile response envelopes and pagination

As a frontend developer,
I want transaction history response shape to match UI needs,
So that pagination and filters work reliably.

**Acceptance Criteria:**

Given the UI expects transaction table pagination,
When the API contract is finalized,
Then backend, OpenAPI, UI docs, frontend types, and tests agree on list versus pagination metadata.

**Tasks:**

- Compare controllers, API docs, OpenAPI, frontend API types, and UI specs.
- Decide transaction history response shape.
- Update backend/frontend/docs/tests to match the decision.

### Story 3.2: Align Postman and OpenAPI with controllers

As a reviewer,
I want executable API artifacts,
So that contract review is fast.

**Acceptance Criteria:**

Given local Docker Compose is running,
When Postman requests are executed,
Then core auth, account, transaction, and transfer requests use current routes and payloads.

**Tasks:**

- Validate Postman collection routes.
- Expand OpenAPI schemas and error responses.
- Include idempotency headers for required endpoints.

## Epic 4: Banking Flow and Idempotency Hardening

Goal: Strengthen core banking behavior before microservices work begins.

### Story 4.1: Harden money movement idempotency

As a customer,
I want repeated money-movement requests to avoid accidental duplicate effects,
So that retries are safe.

**Acceptance Criteria:**

Given a repeated request uses the same idempotency key and payload,
When the endpoint is called again,
Then no duplicate ledger effect is created.

Given a repeated request uses the same key with a different payload,
When the endpoint is called,
Then the documented conflict error is returned.

**Tasks:**

- Keep transfer idempotency mandatory.
- Decide and implement whether deposit and withdraw also require `X-Idempotency-Key`.
- Align migration comments, API docs, backend behavior, frontend hooks, and tests.

### Story 4.2: Verify ownership, ledger, and concurrency rules

As a backend reviewer,
I want core financial invariants proven,
So that the monolith is credible before service splitting.

**Acceptance Criteria:**

Given two users exist,
When one user accesses another user's account or transactions,
Then the API rejects the request.

Given concurrent transfer attempts run,
When balances are checked,
Then no account has a partial or invalid balance state.

**Tasks:**

- Verify ownership tests across read and write paths.
- Verify ledger records for deposit, withdraw, transfer debit, and transfer credit.
- Run or add integration tests for insufficient funds, self-transfer, replay, and concurrent transfers.

## Epic 5: Admin and Back-office Framework

Goal: Include admin/back-office in Phase 1 as a bounded framework.

### Story 5.1: Define admin scope and roles

As a product owner,
I want admin/back-office scope defined,
So that operational features do not remain vague.

**Acceptance Criteria:**

Given the docs mention account state transitions,
When admin requirements are reviewed,
Then each admin-only transition has a role and permission rule.

**Tasks:**

- Add admin actor, permissions, and use cases.
- Define Phase 1 minimum admin capability.
- Update state-machine docs.

### Story 5.2: Prepare admin API/UI implementation stories

As a developer,
I want admin work split into small stories,
So that it can be implemented safely later.

**Acceptance Criteria:**

Given admin framework is documented,
When implementation begins,
Then API contracts, UI screen specs, authorization rules, and test cases exist.

**Tasks:**

- Define admin API contracts and screen specs.
- Add test cases for admin authorization.
- Decide whether admin UI blocks the first Docker Compose demo.

## Epic 6: Frontend Quality, Accessibility, and E2E

Goal: Make frontend quality measurable through accessibility, responsive, and E2E evidence.

### Story 6.1: Update UI specs to match final API contract

As a frontend reviewer,
I want screen specs to reflect the real API,
So that future implementation does not guess.

**Acceptance Criteria:**

Given a protected screen is listed,
When its spec is reviewed,
Then it has route, data dependencies, validation, loading, empty, error, and success states.

**Tasks:**

- Update frontend API integration guide.
- Update screen specs for critical user flows and admin framework screens.
- Add expected test behavior per screen.

### Story 6.2: Add accessibility and responsive evidence

As a user,
I want the app to work on desktop and mobile with accessible controls,
So that the banking flow is usable.

**Acceptance Criteria:**

Given critical screens are tested,
When accessibility docs are updated,
Then labels, focus order, keyboard path, error association, and contrast have evidence or blockers.

**Tasks:**

- Run accessibility checks for core routes.
- Run responsive checks for desktop and mobile viewports.
- Update accessibility docs and test summary.

### Story 6.3: Strengthen E2E from mocked flow to real-stack flow

As a reviewer,
I want E2E to prove the real Docker Compose stack,
So that frontend confidence is not based only on mocked routes.

**Acceptance Criteria:**

Given Docker Compose is running,
When real-stack E2E runs,
Then register, login, create account, deposit, withdraw, transfer, and transaction history can be verified or blockers are recorded.

**Tasks:**

- Keep mocked tests where useful.
- Add real-stack Playwright flow.
- Define test data setup and cleanup.

## Epic 7: Docker Compose Demo Release

Goal: Make Docker Compose the first reliable release target.

### Story 7.1: Prove one-command local startup

As a reviewer,
I want one command to start the stack,
So that the demo is easy to evaluate.

**Acceptance Criteria:**

Given `docker compose up --build` is run,
When the stack is healthy,
Then frontend, backend, and PostgreSQL are reachable and documented.

**Tasks:**

- Validate Docker Compose startup.
- Confirm frontend can call backend.
- Add smoke checks where missing.

### Story 7.2: Add demo runbook and optional seed strategy

As a reviewer,
I want a fast path to evaluate the project,
So that business flow review does not require guesswork.

**Acceptance Criteria:**

Given a reviewer follows the runbook,
When they execute the demo flow,
Then they can complete the documented banking scenario.

**Tasks:**

- Decide whether seeded users/accounts are required before first review.
- Provide manual setup or Postman flow if seed data is deferred.
- Update handover and README links.

## Epic 8: Demo Security and Operations Baseline

Goal: Reach a stable local/interview security baseline without production overclaims.

### Story 8.1: Clarify security baseline and non-goals

As a maintainer,
I want security docs to state what is implemented and deferred,
So that the project is credible without overclaiming.

**Acceptance Criteria:**

Given security docs are read,
When Phase 1 claims are checked,
Then password hashing, JWT auth, ownership checks, validation, env secrets, and correlation IDs are documented as baseline, while production-grade items are deferred.

**Tasks:**

- Update security docs.
- Decide login/register rate limiting for Phase 1.
- Document deferred refresh-token rotation and full revocation.

### Story 8.2: Align operations docs with Docker Compose target

As a maintainer,
I want operations docs to fit the first release target,
So that local troubleshooting is useful.

**Acceptance Criteria:**

Given operations docs are reviewed,
When local demo is the target,
Then backup, restore, troubleshooting, and incident notes are useful for Docker Compose and clear about future hosted gaps.

**Tasks:**

- Update backup/restore and troubleshooting docs.
- Define RPO/RTO as future hosted target details.
- Update known issues.

## Epic 9: Microservices, Kafka, VPS, and AWS Roadmap

Goal: Preserve advanced roadmap content while gating it behind monolith evidence.

### Story 9.1: Prepare microservice split readiness notes

As a developer,
I want clear future boundaries,
So that the monolith can evolve without premature splitting.

**Acceptance Criteria:**

Given microservices work is proposed,
When readiness is checked,
Then modular monolith release evidence, contract stability, and test coverage must be complete first.

**Tasks:**

- Keep service boundary notes.
- Define events and outbox pattern as future implementation.
- Add criteria for when microservices may begin.

### Story 9.2: Separate VPS/AWS roadmap from Phase 1 release

As a maintainer,
I want deployment roadmap clarity,
So that Docker Compose remains the first target.

**Acceptance Criteria:**

Given VPS/AWS docs exist,
When Phase 1 release is reviewed,
Then Docker Compose can be completed without VPS/AWS setup.

**Tasks:**

- Label VPS/AWS as later milestones.
- Keep future cost, secret, security group, backup, and rollback notes.
- Define evidence required before moving beyond Docker Compose.

## Recommended Implementation Order

1. Epic 1: Documentation Truth and Planning Control.
2. Epic 2: Release Evidence and CI Gates.
3. Epic 3: API and UI Contract Alignment.
4. Epic 4: Banking Flow and Idempotency Hardening.
5. Epic 7: Docker Compose Demo Release.
6. Epic 6: Frontend Quality, Accessibility, and E2E.
7. Epic 8: Demo Security and Operations Baseline.
8. Epic 5: Admin and Back-office Framework.
9. Epic 9: Microservices, Kafka, VPS, and AWS Roadmap.
