# Test Summary Report

| Field | Value |
|---|---|
| Report Date | 2026-05-25 |
| Status | Current evidence recorded from live repo and Docker Compose stack |

## Summary

| Suite | Passed | Failed | Blocked | Not Run | Notes |
|---|---:|---:|---:|---:|---|
| Backend domain/application/controller | 197 | 0 | 0 | 0 | `mvn test -pl domain,application,controller -q` passed |
| Backend full Maven verify | 224 | 0 | 0 | 0 | `mvn verify -q` passed with Testcontainers integration tests |
| Frontend unit | 69 | 0 | 0 | 0 | `npm.cmd test -- --run` passed: 13 files, 69 tests |
| Frontend lint/type/build | 3 | 0 | 0 | 0 | `npm.cmd run lint`, `npx.cmd tsc --noEmit`, and `npm.cmd run build` passed |
| Frontend mocked E2E | 9 | 0 | 0 | 0 | `npm.cmd run test:e2e` passed 9 mocked Chromium tests |
| Real-stack E2E | 1 | 0 | 0 | 0 | `npm.cmd run test:e2e:real` passed against Docker Compose backend/database |
| Docker Compose smoke | 1 | 0 | 0 | 0 | Compose services were healthy and `scripts/smoke-test.sh` passed the business flow |

## Notes

This report records the current repository state after Phase 6 verification. Hosted GitHub Actions evidence is still pending, but local backend, frontend, Docker smoke, and real-stack gates are green.

## Command Evidence

| Date | Command | Result |
|---|---|---|
| 2026-05-25 | `mvn test -pl domain,application,controller -q` from `app/backend` | Passed: 197 tests, 0 failures, 0 errors |
| 2026-05-25 | `mvn verify -q` from `app/backend` | Passed: 224 tests, 0 failures, 0 errors |
| 2026-05-25 | `npm.cmd run lint` from `app/frontend` | Passed |
| 2026-05-25 | `npx.cmd tsc --noEmit` from `app/frontend` | Passed |
| 2026-05-25 | `npm.cmd test -- --run` from `app/frontend` | Passed: 13 files, 69 tests |
| 2026-05-25 | `npm.cmd run build` from `app/frontend` | Passed |
| 2026-05-25 | `npm.cmd run test:e2e` from `app/frontend` | Passed: 9 mocked Chromium tests |
| 2026-05-25 | `docker compose -p minibankphase6 up --build -d` from repo root | Passed; PostgreSQL, backend, and frontend healthy |
| 2026-05-25 | `docker run --rm --network minibankphase6_default ... sh /scripts/smoke-test.sh` from repo root | Passed backend health, frontend HTML, auth, accounts, deposit, withdraw, transfer, and history |
| 2026-05-25 | `RUN_REAL_STACK_E2E=1 REAL_FRONTEND_BASE_URL=http://127.0.0.1:13000 REAL_API_BASE_URL=http://127.0.0.1:18080/api/v1 npm.cmd run test:e2e:real` from `app/frontend` | Passed: 1 real-stack Chromium test |

## Evidence Update Policy

Update this report after every meaningful implementation or verification pass. Use `Not Run` only before a suite has been attempted. Use `Blocked` only when the exact blocker and next action are recorded.

## Required Phase 1 Evidence

| Evidence ID | Evidence | Current Status |
|---|---|---|
| EV-001 | Backend unit/controller tests | Completed |
| EV-002 | Backend integration tests with real PostgreSQL/Testcontainers | Completed |
| EV-003 | Frontend lint/type/build/unit tests | Completed |
| EV-004 | Real-stack E2E against backend and database | Completed |
| EV-005 | Docker Compose container health | Completed |
| EV-006 | Docker Compose API health | Completed |
| EV-007 | Docker Compose full business flow | Completed |
| EV-008 | Accessibility and responsive checks | Completed |
| EV-009 | Security checklist review | Completed for Phase 3 backend scope; production hardening remains future work |
