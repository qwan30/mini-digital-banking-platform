# Test Matrix

This file maps product behavior to proof. Detailed testing strategy remains in
`docs/09-testing/test-plan.md`; current pass/fail evidence remains in
`docs/00-overview/current-implementation-status.md`.

Source-derived metric and GitNexus evidence for the 2026-06-16 documentation
refresh is recorded in `docs/reference/`. It proves current source shape, not a
fresh rerun of the 2026-05-25 validation gates.

## Status Values

| Status | Meaning |
| --- | --- |
| planned | Accepted as intended behavior, not implemented |
| in_progress | Actively being built or evidence is incomplete |
| implemented | Implemented and at least one proof path exists |
| verified | Required proof path is passing and recorded |
| blocked | Implementation or validation exists but the gate is failing |
| changed | Contract changed after earlier implementation |
| retired | No longer part of the product contract |

## Matrix

| Behavior | Contract | Unit | Integration | E2E | Platform | Status | Evidence |
| --- | --- | --- | --- | --- | --- | --- | --- |
| Documentation control and handover path | `docs/README.md`, `docs/00-overview/master-roadmap.md` | n/a | n/a | n/a | yes | verified | Structured docs and roadmap exist; current status records link-check evidence. |
| Source-derived reference evidence | `docs/reference/README.md` | n/a | n/a | n/a | yes | verified | GitNexus/source metrics were refreshed on 2026-06-16 for repository status, engineering metrics, and code-scan anchors. |
| Auth register/login/refresh/logout | `docs/05-api/api-contract.md`, `docs/03-requirements/srs.md` | yes | yes | no | no | verified | Auth service/controller/security tests cover real refresh token issuance, rotation, invalid-token 401, and logout revocation; `MigrationSmokeIT` proves `refresh_tokens`. |
| Account create/list/detail with ownership | `docs/05-api/api-contract.md`, `docs/01-business/business-rules.md` | yes | partial | mocked | no | verified | Backend account controller/application tests and frontend API contract tests cover account type create/list alignment; mocked E2E uses current account envelopes. |
| Deposit and withdraw | `docs/07-flows/end-to-end-business-flow.md`, `docs/05-api/api-contract.md` | yes | partial | mocked + real-stack | yes | verified | Transaction domain/application tests, mocked Playwright deposit/withdraw checks, Docker smoke, and real-stack Playwright money movement pass. |
| Transfer with idempotency | `docs/07-flows/end-to-end-business-flow.md`, `docs/05-api/api-contract.md` | yes | yes | mocked + real-stack | yes | verified | Transfer service tests, idempotency log migration, start-module transfer/idempotency integration tests, frontend transfer contract test, mocked Playwright transfer flow, Docker smoke, and real-stack transfer/history proof pass. |
| Immutable ledger storage | `docs/06-database/db-schema.md`, `docs/01-business/business-rules.md` | yes | partial | no | no | implemented | Transaction model and Flyway ledger migration exist. |
| Admin user/account/status framework | `docs/05-api/api-contract.md`, `docs/01-business/business-rules.md` | yes | partial | no | no | verified | Admin service/controller/security tests prove list users, list accounts, required status-change reason, and customer 403/admin 200 route enforcement. |
| Dedicated audit logging | `docs/04-architecture/security-architecture.md`, `docs/06-database/db-schema.md` | yes | yes | no | no | verified | Audit domain/application/infrastructure tests cover validation, persistence, Flyway V7, auth success/failure, refresh rotation success/failure, money movement, and admin status-change audit writes. |
| Full backend verify gate | `docs/09-testing/test-plan.md` | yes | yes | n/a | yes | verified | `mvn verify -q` from `app/backend` passed on 2026-05-25: 224 tests, 0 failures, 0 errors, including Testcontainers integration tests. |
| OpenAPI and Postman contract | `docs/05-api/openapi.yaml`, `docs/05-api/postman/MiniBank.postman_collection.json` | n/a | yes | n/a | yes | verified | `OpenApiContractTest` passes for generated paths/schemas; static OpenAPI/Postman were updated for refresh/logout, admin, account type, list-envelope history, and transfer idempotency; Postman JSON parses. |
| API/UI frontend type alignment | `docs/05-api/api-ui-contract-matrix.md` | yes | n/a | mocked | no | verified | `api-contract.test.ts` passes for auth envelope unwrapping, create account body, history list envelope, and transfer request/response shape. |
| Frontend unit/component behavior | `docs/08-ui-ux/`, `docs/09-testing/test-plan.md` | yes | n/a | mocked | no | verified | `npm.cmd test -- --run` passes: 13 files, 69 tests covering API contract, account card type badge, transfer inline validation, auth cookie rehydration, transfer cache invalidation, transaction table list envelope/no pagination, and dashboard navigation routes. |
| Frontend lint/type/build gate | `docs/09-testing/test-plan.md` | yes | n/a | n/a | yes | verified | `npm.cmd run lint`, `npx.cmd tsc --noEmit`, and `npm.cmd run build` pass. |
| Mocked Playwright E2E | `docs/09-testing/test-plan.md` | n/a | n/a | yes | partial | verified | `npm.cmd run test:e2e` passes: 9 mocked Chromium tests covering deposit, transfer, withdraw over-balance, login accessibility, and responsive dashboard shell. |
| Accessibility and responsive browser evidence | `docs/08-ui-ux/`, `docs/09-testing/test-plan.md` | n/a | n/a | mocked | no | verified | `accessibility.spec.ts` and `responsive.spec.ts` pass: login labels/error association/focus order plus desktop/mobile/tablet dashboard shell and implemented quick-action route. |
| Real-stack browser E2E | `docs/09-testing/test-plan.md`, `docs/10-deployment/deployment-guide.md` | n/a | n/a | yes | yes | verified | `RUN_REAL_STACK_E2E=1 REAL_FRONTEND_BASE_URL=http://127.0.0.1:13000 REAL_API_BASE_URL=http://127.0.0.1:18080/api/v1 npm.cmd run test:e2e:real` passed on 2026-05-25: register, login, account creation, deposit, withdraw, transfer, and history against Docker Compose. |
| Docker Compose smoke | `docs/10-deployment/deployment-guide.md` | n/a | n/a | yes | yes | verified | `docker compose -p minibankphase6 up --build -d` produced healthy PostgreSQL, backend, and frontend services; `docker run --rm --network minibankphase6_default ... sh /scripts/smoke-test.sh` passed auth, accounts, deposit, withdraw, transfer, and history on 2026-05-25. |
| CI quality gates | `.github/workflows/ci.yml`, `docs/09-testing/test-plan.md` | yes | yes | yes | yes | implemented | CI now runs blocking backend `mvn test` and `mvn verify`, frontend lint/type/unit/build/mocked Playwright, Docker Compose smoke, and real-stack Playwright against the composed stack. Local equivalents pass; hosted GitHub workflow execution has not been observed in this workspace. |

## Evidence Rules

- Unit proof covers pure domain, application, and component behavior.
- Integration proof covers backend enforcement, data integrity, provider
  behavior, jobs, or service contracts.
- E2E proof covers user-visible browser flows.
- Platform proof covers shell, deployment, container, or runtime behavior that
  cannot be proven in lower layers.
- A behavior can be implemented without every proof column only when the linked
  story, roadmap, or status document explains why.
- Dated test evidence must not be relabeled as freshly passed unless the command
  was rerun in the current workspace.
