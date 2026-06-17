# Test Plan

| Field | Value |
|---|---|
| Project | Mini Digital Banking Platform |
| Status | In Review |
| Last updated | 2026-06-16 |

## Test Objectives

| Objective ID | Objective |
|---|---|
| TO-001 | Prove domain money rules behave correctly |
| TO-002 | Prove API controllers use expected auth, validation, and response envelopes |
| TO-003 | Prove PostgreSQL persistence and Flyway migrations work |
| TO-004 | Prove frontend schemas, hooks, and critical screens behave correctly |
| TO-005 | Prove E2E money movement works against the running stack |
| TO-006 | Prove Docker Compose demo health and full business flow |
| TO-007 | Prove accessibility and responsive behavior for critical screens |
| TO-008 | Prove security baseline including auth, ownership, session lifecycle, and audit behavior |

## Test Levels

| Level | Location | Command |
|---|---|---|
| Backend unit/controller | `app/backend` | `mvn test -pl domain,application,controller -q` |
| Backend integration/full verify | `app/backend` | `mvn verify -q` |
| Frontend unit | `app/frontend` | `npm.cmd test -- --run` |
| Frontend lint/type/build | `app/frontend` | `npm.cmd run lint`, `npx.cmd tsc --noEmit`, `npm.cmd run build` |
| Frontend E2E | `app/frontend/e2e` | `npm.cmd run test:e2e` |
| Docker Compose smoke | repository root | `docker compose up --build`, then health and business-flow checks |
| Accessibility/responsive | `app/frontend` | Playwright/manual checklist against key routes |

## Release Gate

All Must Have test cases in [test-cases.md](test-cases.md) should pass or have an accepted exception in [known-issues.md](../12-handover/known-issues.md).

## Evidence Rules

- Test results should be updated after each meaningful execution, not only at final release.
- Preserve dated pass evidence. Only move a pass date forward after rerunning that command in the current workspace.
- Mocked frontend tests must be labeled separately from real-stack E2E.
- Release E2E must use real backend and database.
- CI integration tests should fail the build once stable. Temporary non-blocking behavior must be listed in known issues with a removal plan.
- Docker Compose smoke evidence must cover container health, API health, and at least one full business flow.
- Hosted GitHub Actions status must be checked on GitHub before claiming a remote green run.

## Current Evidence Pointers

| Evidence | Location |
| --- | --- |
| Latest full local pass evidence | [../00-overview/current-implementation-status.md](../00-overview/current-implementation-status.md) |
| Behavior-to-proof matrix | [../TEST_MATRIX.md](../TEST_MATRIX.md) |
| Source-derived metrics | [../reference/engineering-metrics.md](../reference/engineering-metrics.md) |
