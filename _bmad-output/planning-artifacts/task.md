# TDD Execution - Task Tracker

## Phase 1 - Domain Foundation (Slices 02, 03) COMPLETE

### Wave 1.1 - Account Type & VND Currency
- [x] RED/GREEN/REFACTOR: AccountType enum, Account record, Entity, Command/Response, Service, Controller, V5 migration

### Wave 1.2 - Account Lifecycle State Machine
- [x] RED/GREEN/REFACTOR: freeze(), activate(), close() + INVALID_STATE_TRANSITION ErrorCode (8 tests)

### Wave 1.3 - Ledger Invariants
- [x] RED/GREEN/REFACTOR: Balance consistency, BigDecimal precision, immutability, null rejection (5 tests)

---

## Phase 2 - Core Money Movement (Slices 05, 06, 07, 08) COMPLETE

### Wave 2.1 - Account API with Type Support
- [x] RED/GREEN: 3 controller tests: SAVINGS create, default CHECKING, accountType in list response

### Wave 2.2 - Deposit & Withdraw Reliability
- [x] RED/GREEN: Frozen receiver rejection test added to TransferServiceImplTest

### Wave 2.3 - Transfer Safety & Idempotency
- [x] RED/GREEN: Idempotency conflict test documents current replay behavior for same key and different payload

### Wave 2.4 - Transaction History as Ledger List
- [x] Existing TransactionHistoryIT covers pagination, type filter, date range, transfer entries

### Verification
- [x] `mvn test -B -q` from `app/backend` passed on 2026-05-22: 185 tests, 0 failures, 0 errors
- [x] `mvn test -pl domain,application,controller -q` from `app/backend` passed on 2026-05-22

### Review Gate 1+2
- [x] `/java-reviewer` pass: local Java review checklist plus `mvn verify -q` from `app/backend` passed on 2026-05-23 with 215 tests, 0 failures, 0 errors
- [x] `/bmad-code-review` pass: local BMAD review pass found Phase 3 audit coverage and backend integration/schema drift gaps; critical/high findings were fixed before moving forward

---

## Phase 3 - Security & Auth (Slices 04, 09, 10)

### Wave 3.1 - Refresh Token & Session Lifecycle (Slice 04)
- [x] RED: AuthServiceImplTest/AuthControllerTest/SecurityConfigTest cover refresh rotation, invalid refresh/logout 401, logout revocation, and public refresh/logout routes
- [x] GREEN: Implemented rotating DB-backed RefreshToken repository, V6 refresh_tokens migration, login real refresh token, refresh revoke/replace, logout revoke
- [x] VERIFY: `mvn test -B -q` from `app/backend` passed; migration proof `mvn test -pl infrastructure -am "-Dtest=MigrationSmokeIT" "-Dsurefire.failIfNoSpecifiedTests=false" -q` passed; full backend `mvn verify -q` passed on 2026-05-23 with Flyway V1-V7 and start-module integration tests

### Wave 3.2 - Admin Framework (Slice 09)
- [x] RED: AdminServiceImplTest/AdminControllerTest/SecurityConfigTest cover admin user/account lists, admin-only route access, account status changes, and required reason validation
- [x] GREEN: Implemented `/api/v1/admin/users`, `/api/v1/admin/accounts`, `/api/v1/admin/accounts/{accountId}/status`, admin service, admin DTOs, list-all repository ports, and `/api/v1/admin/**` `ROLE_ADMIN` restriction
- [x] VERIFY: `mvn test -pl domain,application,controller -q` passed on 2026-05-23: 197 tests, 0 failures, 0 errors after Phase 3.3 wiring; `mvn test -pl infrastructure -am -q` passed; `mvn verify -q` passed: 215 tests, 0 failures, 0 errors

### Wave 3.3 - Audit Log Table & Events (Slice 10)
- [x] RED: AuditLogTest, AuditServiceImplTest, AuditLogRepositoryIT, and service wiring tests covered audit model validation, persistence, auth failure/success, refresh rotation failure/success, money movement, and admin status-change events
- [x] GREEN: Implemented audit domain model/repository port, AuditService, JPA audit_log adapter, V7 audit_log migration, and application write points for auth, refresh/session security failure, deposit, withdraw, transfer, and admin account status changes
- [x] VERIFY: `mvn test -pl domain,application,infrastructure -am "-Dtest=AuditLogTest,AuditServiceImplTest,AuditLogRepositoryIT,MigrationSmokeIT" "-Dsurefire.failIfNoSpecifiedTests=false" -q` passed; `mvn test -pl domain,application,controller -q` passed on 2026-05-23: 197 tests, 0 failures, 0 errors; `mvn verify -q` passed: 215 tests, 0 failures, 0 errors

### Review Gate 3
- [x] `/java-reviewer` pass: `mvn verify -q` from `app/backend` passed on 2026-05-23 with 215 tests, 0 failures, 0 errors after schema, repository scan, and start integration fixes
- [x] `/bmad-code-review` pass: Phase 3 review findings for refresh/session audit writes, migration/JPA type drift, start app repository scanning, start IT user setup, and idempotency payload schema drift were fixed

---

## Phase 4 - API Contract & Documentation (Slices 11, 12)
- [x] Wave 4.1 - OpenAPI & Postman Contract
  - [x] RED: `OpenApiContractTest` proved generated `/v3/api-docs` had implemented paths but lacked reusable envelope/error schemas
  - [x] GREEN: `OpenApiConfig` adds reusable `ApiResponse`, `ApiError`, `FieldViolation`, `ApiMeta`, and `Pagination` schemas; static `docs/05-api/openapi.yaml` and Postman collection cover refresh/logout, admin account management, account type, list-envelope history, and transfer idempotency
  - [x] VERIFY: `mvn test -pl start -am "-Dtest=OpenApiContractTest" "-Dsurefire.failIfNoSpecifiedTests=false" -q` passed on 2026-05-23; Postman JSON parsed with `ConvertFrom-Json`
- [x] Wave 4.2 - API/UI Contract Matrix & Frontend Types
  - [x] RED: `api-contract.test.ts` captured frontend divergence for login envelope unwrapping, create-account request body, transaction history list envelope, and transfer request/response shape
  - [x] GREEN: Frontend auth/account/transaction clients and shared types now align with backend envelopes; transfer client strips frontend-only `reference`; transaction table consumes list-envelope history without pagination controls
  - [x] VERIFY: `npm.cmd test -- --run` passed on 2026-05-23 with 9 files and 63 tests; `npx.cmd tsc --noEmit` passed; `npm.cmd run lint` passed; `npm.cmd run build` passed

## Phase 5 - Frontend Alignment (Slices 13, 14) COMPLETE
- [x] Wave 5.1 - UI Screen Specs & Behavior
  - [x] RED: `account-card.test.tsx`, `transfer-form.test.tsx`, `transactions-table.test.tsx`, `dashboard-layout.test.tsx`, and mocked Playwright money-movement/responsive specs captured account type badge, transfer inline validation, list-envelope history without pagination controls, implemented navigation routes, dashboard quick-action route, deposit success, transfer review/result, and withdraw over-balance behavior
  - [x] GREEN: Account cards render account type as a badge; transfer Review now triggers inline validation before advancing; dashboard navigation/quick action links use implemented `/accounts`, `/transfer`, and `/profile` routes; mocked withdraw over-balance behavior is covered
  - [x] VERIFY: `npm.cmd test -- --run` passed on 2026-05-23 with 12 files and 67 tests; `npm.cmd run test:e2e` passed 9 mocked Chromium tests
- [x] Wave 5.2 - Accessibility & Responsive Quality
  - [x] RED: `accessibility.spec.ts` and `responsive.spec.ts` initially failed on missing password label association, missing accessible nav/button names, stale route expectations, and server-port reuse
  - [x] GREEN: Playwright uses deterministic `127.0.0.1:3100` test server without arbitrary reuse; login/register password controls bind labels to inputs; dashboard shell exposes named navigation regions and icon buttons; responsive desktop/mobile/tablet shell checks pass
  - [x] VERIFY: `npm.cmd run test:e2e -- e2e/accessibility.spec.ts e2e/responsive.spec.ts` passed 6 tests; full `npm.cmd run test:e2e` passed 9 tests; `npx.cmd tsc --noEmit`, `npm.cmd run lint`, and `npm.cmd run build` passed

### Review Gate 5
- [x] `/bmad-code-review` local pass: reviewed Phase 5 frontend diff against implementation plan and UI docs; fixed E2E custom-port cookie drift; reran lint sequentially after Playwright report cleanup race; no critical/high Phase 5 findings remain

## Phase 6 - DevOps & Quality Gates (Slices 15, 16, 17) COMPLETE
- [x] Wave 6.1 - Real Backend E2E
  - [x] RED: `npm.cmd run test:e2e:real` with `RUN_REAL_STACK_E2E=1` and `REAL_API_BASE_URL=http://127.0.0.1:18080/api/v1` launches the real-stack browser path and fails at register redirect when no backend is listening on port 18080
  - [x] GREEN: Added `playwright.config.real.ts`, `real-stack-e2e.spec.ts`, and `test:e2e:real` to exercise register, login, account creation, deposit, withdraw, transfer, and transaction history against a real backend/database
  - [x] REFACTOR/FIX: Added frontend auth cookie rehydration after full-page navigation, changed transfer result navigation to `router.push`, and invalidated source/target account detail plus transaction-history caches after transfer so live history refreshes
  - [x] VERIFY: `RUN_REAL_STACK_E2E=1 REAL_FRONTEND_BASE_URL=http://127.0.0.1:13000 REAL_API_BASE_URL=http://127.0.0.1:18080/api/v1 npm.cmd run test:e2e:real` passed on 2026-05-25: 1 real-stack Chromium test
- [x] Wave 6.2 - Docker Compose Smoke
  - [x] RED: Existing Compose used fixed host ports and a container-only frontend API URL that was not valid for host-browser use
  - [x] GREEN: Parameterized Compose host ports, wired frontend build/runtime `NEXT_PUBLIC_API_BASE_URL`, added frontend health check and backend health dependency, and added `scripts/smoke-test.sh` for backend health, frontend HTML, auth, accounts, deposit, withdraw, transfer, and transaction-history proof
  - [x] REFACTOR/FIX: Root and frontend `.dockerignore` files shrink Docker build contexts; frontend Docker runtime now binds Next standalone to `0.0.0.0` and health-checks `/login`
  - [x] VERIFY: `docker compose -p minibankphase6 up --build -d` with ports `15432/18080/13000` passed; `docker compose -p minibankphase6 ps` showed PostgreSQL, backend, and frontend healthy; `docker run --rm --network minibankphase6_default ... sh /scripts/smoke-test.sh` passed on 2026-05-25
- [x] Wave 6.3 - CI Gates & Release Evidence
  - [x] RED: CI previously had backend-only gates and non-blocking integration verification
  - [x] GREEN: CI now has blocking backend `mvn test` and `mvn verify`, frontend lint/type/unit/build/mocked Playwright gates, and a Docker smoke job that runs the smoke script plus real-stack Playwright against the composed stack
  - [x] VERIFY: Local equivalents passed on 2026-05-25: `mvn test -pl domain,application,controller -q`, `mvn verify -q` from `app/backend` with Docker/Testcontainers, `npm.cmd run lint`, `npx.cmd tsc --noEmit`, `npm.cmd test -- --run`, `npm.cmd run build`, `npm.cmd run test:e2e`, Docker Compose smoke, and real-stack Playwright

### Review Gate 6
- [x] `/bmad-code-review` local pass: reviewed Phase 6 diff against the execution plan and DevOps scope; fixed CI real-stack coverage, Docker build/runtime blockers, frontend auth/navigation/cache regressions found by real-stack E2E, and Failsafe classpath behavior after Spring Boot repackaging

## Phase 8 - Documentation Refresh COMPLETE
- [x] `/refresh-project-docs` execution: refreshed `_bmad-output/planning-artifacts/task.md`, `docs/TEST_MATRIX.md`, `docs/00-overview/current-implementation-status.md`, and deployment/testing evidence docs with Phase 6 verified Docker, backend, frontend, smoke, and real-stack evidence
