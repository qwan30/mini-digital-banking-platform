# Incomplete Or Divergent Areas

| Area | Current State | Required Follow-Up |
|---|---|---|
| Full backend test gate | `mvn test -B` fails in `start` module. `ContextLoadsTest` cannot load `AccountJpaRepository`. | Fix test profile or repository scanning/configuration in the start module. |
| Backend account type support | Docs target `CHECKING`, `SAVINGS`, `CURRENT`, but backend account model/request/schema do not store an account type. | Add account type to domain, DTO, migration, API, tests, and frontend contract. |
| Backend currency target | Docs target VND-only Phase 1, but `CurrencyCode` enum includes `VND`, `USD`, and `EUR`; migration has no VND-only check. | Decide whether to enforce VND-only in code/schema or adjust docs deliberately. |
| Refresh/logout/session lifecycle | Backend exposes register/login only; no refresh or logout endpoint exists. | Choose session model and implement API, storage, tests, and docs. |
| Admin/back-office implementation | Role enum reserves `ADMIN`, but admin endpoints, UI routes, and audit access are not implemented. | Implement admin API/UI slices after customer flow contract is stable. |
| Dedicated audit log | `audit_log` exists only as target docs; no Flyway migration or service exists. | Add migration, service, write points, and tests. |
| OpenAPI completeness | `openapi.yaml` lists core paths but has minimal schemas and no refresh/logout/admin/audit schemas. | Expand schemas, request bodies, errors, security responses, and target-only markers. |
| API/UI frontend alignment | Frontend types expect `accountType`, paginated transaction history, and auth response shapes that do not match backend envelopes. | Align frontend clients/types with backend or update backend to target contract. |
| Frontend lint gate | `npm run lint` fails with 28 errors and 9 warnings. | Fix `any` usage, unescaped text, React Compiler hook warnings/errors, and unused imports. |
| Frontend production build | `npm run build` compiles but fails TypeScript on `Button` missing `asChild` prop. | Update shared `Button` component typing/implementation or remove unsupported prop usage. |
| Mocked Playwright E2E | `npm run test:e2e` runs two mocked tests and both fail on missing expected UI text. | Update test routes/mocks/selectors to match current UI, then add real-stack E2E. |
| Docker Compose smoke | Compose config is valid, but full stack smoke was not run because backend full test and frontend build gates are not green. | Run smoke after build/test blockers are fixed. |
| CI integration gate | CI still uses `mvn verify -B -Pintegration-tests -q || true`, so integration failures are non-blocking. | Make the step blocking after local/CI integration stability is restored. |
