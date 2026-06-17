# Current Implementation Status

| Field | Value |
|---|---|
| Project | Mini Digital Banking Platform |
| Scan date | 2026-05-25 |
| Source/docs refresh | 2026-06-17 |
| Scan source | Live repository code, config, tests, and generated reports |
| Scope | `app/backend`, `app/frontend`, `.github/workflows/ci.yml`, `docker-compose.yml`, `docs/` |

## Completed Areas

| Area | Current State | Evidence |
|---|---|---|
| Documentation control | Structured docs, master roadmap, decision log, shard output, and micro execution slices exist. | `docs/`, `_bmad-output/shards/`, `_bmad-output/execution-slices/`; relative link check passes. |
| Source-derived reference evidence | GitNexus and source metrics are recorded in a dedicated reference lane without replacing the roadmap/status/test-matrix hierarchy. | `docs/reference/`, `npx.cmd gitnexus status`, `mcp__gitnexus.list_repos`, source inventory commands run on 2026-06-17. |
| Diagram coverage | Mermaid diagrams exist for use cases, domain classes, ERD, state machines, sequences, activities, user flow, and architecture flow. | [diagram-index.md](diagram-index.md) |
| Backend modular monolith shape | Backend is split into `domain`, `application`, `infrastructure`, `controller`, and `start` Maven modules. | `app/backend/pom.xml` module list. |
| Auth basics | Register/login endpoints exist; passwords are BCrypt hashed; JWT access tokens are issued. Login now returns a real refresh token. | `AuthController`, `AuthServiceImpl`, `SecurityConfig`, auth tests. |
| Refresh/logout session lifecycle | `POST /api/v1/auth/refresh` rotates DB-backed refresh tokens and returns a fresh access/refresh pair; `POST /api/v1/auth/logout` revokes the submitted refresh token. | `AuthServiceImpl`, `AuthController`, `SecurityConfig`, `V6__create_refresh_tokens.sql`, `RefreshTokenRepositoryAdapterTest`, `MigrationSmokeIT`. |
| Customer account basics | Create/list/detail account endpoints exist and enforce owner access on detail. | `AccountController`, `AccountServiceImpl`, account controller/application tests. |
| Money movement basics | Deposit, withdraw, and transfer services exist with positive-amount validation and balance checks. | `TransactionServiceImpl`, `TransferServiceImpl`, transaction/transfer tests. |
| Immutable ledger implementation | `transactions` table and domain model store append-only ledger entries with before/after balances. | `V3__create_transactions.sql`, `Transaction` domain model. |
| Transfer idempotency | `POST /transactions/transfer` requires `X-Idempotency-Key`; successful transfer responses are replayed for duplicate keys. | `TransferController`, `TransferServiceImpl`, `V4__create_idempotency_log.sql`, transfer tests. |
| Admin/back-office API framework | Admin endpoints list users/accounts and change account status with required reason; `/api/v1/admin/**` requires `ROLE_ADMIN`. | `AdminController`, `AdminServiceImpl`, `SecurityConfig`, admin service/controller/security tests. |
| Dedicated audit logging | Auth success/failure, refresh rotation success/failure, deposit, withdraw, transfer, and admin account-status actions write dedicated audit entries with actor, target, action, result, correlation id, reason, and timestamp. | `AuditLog`, `AuditServiceImpl`, `AuditLogRepositoryAdapter`, `V7__create_audit_log.sql`, audit tests. |
| Backend core test modules | Domain, application, and controller test modules pass together. | `mvn test -pl domain,application,controller -q`: 197 tests passed. |
| Full backend verify gate | Domain, application, infrastructure, controller, and start module tests and integration tests pass together with Docker/Testcontainers. | `mvn verify -q` passed on 2026-05-25 with 224 tests, 0 failures, 0 errors. |
| API contract artifacts | Generated OpenAPI has implemented auth/account/transaction/transfer/admin paths and shared envelope/error schemas; static OpenAPI and Postman collection align to refresh/logout, account type, transfer idempotency, admin account management, and list-envelope history. | `OpenApiContractTest`, `docs/05-api/openapi.yaml`, `docs/05-api/postman/MiniBank.postman_collection.json`, Postman JSON parse. |
| API/UI frontend contract alignment | Frontend auth/account/transaction clients unwrap backend `ApiResponse<T>` envelopes, use `TokenResponse`, send `accountType`, consume transaction history as a list envelope, and send transfer requests without frontend-only `reference`. | `app/frontend/src/__tests__/api-contract.test.ts`, `npm.cmd test -- --run`: 63 tests passed. |
| Frontend lint/type/build gates | Frontend lint, TypeScript, and production build pass. | `npm.cmd run lint`, `npx.cmd tsc --noEmit`, `npm.cmd run build` passed on 2026-05-25. |
| Frontend unit tests | Vitest unit/component tests pass, including Phase 5 UI behavior coverage plus Phase 6 auth-cookie rehydration and transfer cache invalidation. | `npm.cmd test -- --run`: 13 files, 69 tests passed. |
| Mocked Playwright E2E | Mocked browser deposit, transfer, withdraw over-balance, login accessibility, and responsive dashboard shell flows pass against current UI and API envelopes. | `npm.cmd run test:e2e`: 9 tests passed. |
| Accessibility and responsive evidence | Dedicated Playwright coverage verifies login label/error/focus basics plus desktop/mobile/tablet dashboard shell behavior. | `accessibility.spec.ts`, `responsive.spec.ts`, `npm.cmd run test:e2e`: 9 tests passed. |
| Real-stack E2E proof | A dedicated real-stack Playwright config and spec exercise register, login, account creation, deposit, withdraw, transfer, and transaction history against the Docker Compose backend/database. | `RUN_REAL_STACK_E2E=1 REAL_FRONTEND_BASE_URL=http://127.0.0.1:13000 REAL_API_BASE_URL=http://127.0.0.1:18080/api/v1 npm.cmd run test:e2e:real` passed on 2026-05-25. |
| Docker Compose smoke proof | Compose uses configurable host ports, frontend build/runtime API base URL wiring, healthy frontend/backend checks, backend health dependency, and a smoke script for auth/accounts/money-movement/history checks. | `docker compose -p minibankphase6 up --build -d` passed; `docker compose -p minibankphase6 ps` showed PostgreSQL, backend, and frontend healthy; smoke script passed on 2026-05-25. |
| CI quality gates | CI has blocking backend unit/verify gates, frontend lint/type/unit/build/mocked Playwright gates, and a Docker smoke job that also runs real-stack Playwright against the composed stack. | `.github/workflows/ci.yml`; local equivalents pass; hosted GitHub Actions run not observed from this workspace. |

## Incomplete Or Divergent Areas

| Area | Current State | Required Follow-Up |
|---|---|---|
| Backend currency hardening | Domain/application account creation enforces VND-only, but the database schema has no currency check constraint. | Decide whether to add a schema check or keep domain/API enforcement as Phase 1 scope. |
| Admin/back-office UI and audit access | Backend admin user/account/status endpoints and audit writes exist; frontend admin screens and dedicated audit-log read endpoint remain incomplete. | Implement frontend admin alignment and admin audit-log endpoint after API contract is expanded. |
| GitHub CI run evidence | CI workflow is implemented with blocking gates, but no hosted GitHub Actions run was observed from this workspace. | Check the next PR/push run and archive the result if required for release evidence. |
| Frontend refresh/logout client coverage | Backend refresh/logout endpoints exist; current frontend auth API client exports login/register. | Add frontend refresh/logout client coverage if session renewal/logout UI behavior becomes a release requirement. |

## Verification Commands

| Command | Result |
|---|---|
| `mvn test -pl domain,application,controller -q` from `app/backend` | Passed on 2026-05-25: 197 tests, 0 failures, 0 errors. |
| `mvn test -pl infrastructure -am "-Dtest=MigrationSmokeIT" "-Dsurefire.failIfNoSpecifiedTests=false" -q` from `app/backend` | Passed: Flyway validated and applied 7 migrations through `V7__create_audit_log.sql`. |
| `mvn test -pl infrastructure -am -q` from `app/backend` | Passed: 5 infrastructure tests, 0 failures, 0 errors. |
| `mvn test -B -q` from `app/backend` | Passed on 2026-05-25: 203 tests, 0 failures, 0 errors. |
| `mvn verify -q` from `app/backend` | Passed on 2026-05-25: 224 tests, 0 failures, 0 errors, including Testcontainers integration tests. |
| `mvn test -pl start -am "-Dtest=OpenApiContractTest" "-Dsurefire.failIfNoSpecifiedTests=false" -q` from `app/backend` | Passed: generated OpenAPI includes implemented auth/account/transaction/transfer/admin paths and reusable response/error schemas. |
| `npm.cmd run lint` from `app/frontend` | Passed on 2026-05-25. |
| `npx.cmd tsc --noEmit` from `app/frontend` | Passed on 2026-05-25. |
| `npm.cmd test -- --run` from `app/frontend` | Passed on 2026-05-25: 13 test files, 69 tests. |
| `npm.cmd run build` from `app/frontend` | Passed on 2026-05-25 with local/system font stack; no remote Google Fonts fetch required. |
| `npm.cmd run test:e2e` from `app/frontend` | Passed on 2026-05-25: 9 mocked Playwright tests. Playwright uses deterministic `127.0.0.1:3100` test server to avoid stale port 3000 reuse. |
| `RUN_REAL_STACK_E2E=1 REAL_FRONTEND_BASE_URL=http://127.0.0.1:13000 REAL_API_BASE_URL=http://127.0.0.1:18080/api/v1 npm.cmd run test:e2e:real` from `app/frontend` | Passed on 2026-05-25: 1 real-stack Chromium test. Chromium launch required elevated execution on this workstation. |
| `docker compose -p minibankphase6 up --build -d` from repo root | Passed on 2026-05-25 with `POSTGRES_PORT=15432`, `BACKEND_PORT=18080`, `FRONTEND_PORT=13000`, and `NEXT_PUBLIC_API_BASE_URL=http://localhost:18080/api/v1`; all services healthy. |
| `docker run --rm --network minibankphase6_default ... sh /scripts/smoke-test.sh` from repo root | Passed on 2026-05-25: backend health, frontend HTML, auth, account creation, deposit, withdraw, transfer, and history. |
| `git diff --check` from repo root | Passed on 2026-05-25; only line-ending warnings were reported. |
| `npx.cmd gitnexus status` from repo root | Passed on 2026-06-17 after index-only refresh: repository `mini-digital-banking-platform` was up to date at the current docs refresh branch head. |

## BMAD Slice Status

| Slice | Status | Reason |
|---|---|---|
| Slice 01 - Documentation Control And Reading Path | Completed | Docs, index, shards, execution slices, and link validation are in place. |
| Slice 02 - Business Domain And Account Lifecycle | Completed | Account type, VND domain enforcement, and account lifecycle statuses exist with backend tests. |
| Slice 03 - Ledger And Money Invariants | Completed | Ledger and money invariants exist in backend and the full backend gate is green. |
| Slice 04 - Auth, Refresh Session, And Security Baseline | In Progress | JWT/password/ownership basics, rotating refresh/logout, admin route checks, and dedicated audit writes are implemented; rate limiting remains incomplete. |
| Slice 05 - Account API And Ownership Rules | Completed | Account endpoints, ownership, account type, VND API/domain enforcement, and frontend create-account contract are aligned. |
| Slice 06 - Deposit And Withdraw Flow | In Progress | Backend services/tests and mocked frontend deposit flow are green; deposit/withdraw idempotency remains deferred by locked decision. |
| Slice 07 - Transfer And Idempotency | In Progress | Transfer idempotency, start-module integration evidence, frontend transfer client alignment, and mocked transfer flow are green; same-key different-payload remains current replay behavior. |
| Slice 08 - Transaction History API And Ledger UI | Completed | Backend returns list envelope and frontend now consumes `ApiResponse<Transaction[]>` without pagination metadata. |
| Slice 09 - Admin And Back-Office Framework | In Progress | Backend admin user/account/status endpoints and role checks exist; frontend admin screens and audit-log read view remain pending. |
| Slice 10 - Audit Log Table And Events | Completed | Audit domain/service/repository, Flyway V7 table, and write points for auth, refresh/session security failure, money movement, and admin status changes are implemented and tested. |
| Slice 11 - OpenAPI, Swagger, And Postman Contract | Completed | Generated OpenAPI contract test passes and static OpenAPI/Postman artifacts cover implemented Phase 4 contract. |
| Slice 12 - API/UI Contract Matrix And Frontend Types | Completed | Frontend clients/types align with backend envelopes for auth, accounts, transaction history, and transfer. |
| Slice 13 - UI Screen Specs, Wireframes, And Behavior | Completed | Account type badge, transfer inline validation, transaction table list-envelope/no-pagination, implemented dashboard navigation routes, deposit success, transfer review/result, and withdraw over-balance behavior are covered by unit/component and mocked Playwright tests. |
| Slice 14 - Accessibility And Responsive Quality | Completed | Login label/error/focus checks and desktop/mobile/tablet dashboard shell checks pass in Playwright. |
| Slice 15 - Real Backend And Database E2E | Completed | Real-stack browser spec passed against Docker Compose backend/database on 2026-05-25. |
| Slice 16 - Docker Compose Smoke Demo | Completed | Compose build/start, service health, and smoke business flow passed on 2026-05-25. |
| Slice 17 - CI Gates And Release Evidence | Completed | CI uses blocking backend verify, frontend lint/type/unit/build/mocked Playwright, Docker smoke, and real-stack Playwright; local equivalents pass, hosted run evidence remains pending. |
| Slice 18 - Operations And Handover | In Progress | Handover docs exist and known issues are current. |
| Slice 19 - Microservices Entry Gate | Completed | Gate is documented and advanced work remains deferred until monolith evidence is green. |
| Slice 20 - Kafka, VPS, And AWS Roadmap | Completed | Roadmap placement is documented without blocking Phase 1. |
