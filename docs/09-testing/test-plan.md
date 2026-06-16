# Test Plan

| Field | Value |
|---|---|
| Project | Mini Digital Banking Platform |
| Status | In Review |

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
| Backend unit/controller | `app/backend` | `mvn test -pl domain,application,controller` |
| Backend integration | `app/backend/start/src/test` | `mvn verify` |
| Frontend unit | `app/frontend` | `npm run test` |
| Frontend lint/type/build | `app/frontend` | `npm run lint`, `npx tsc --noEmit`, `npm run build` |
| Frontend E2E | `app/frontend/e2e` | `npm run test:e2e` |
| Docker Compose smoke | repository root | `docker compose up --build`, then health and business-flow checks |
| Accessibility/responsive | `app/frontend` | Playwright/manual checklist against key routes |

## Release Gate

All Must Have test cases in [test-cases.md](test-cases.md) should pass or have an accepted exception in [known-issues.md](../12-handover/known-issues.md).

## Evidence Rules

- Test results should be updated after each meaningful execution, not only at final release.
- Mocked frontend tests must be labeled separately from real-stack E2E.
- Release E2E must use real backend and database.
- CI integration tests should fail the build once stable. Temporary non-blocking behavior must be listed in known issues with a removal plan.
- Docker Compose smoke evidence must cover container health, API health, and at least one full business flow.
