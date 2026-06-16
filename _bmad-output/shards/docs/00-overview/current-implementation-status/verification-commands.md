# Verification Commands

| Command | Result |
|---|---|
| `mvn test -B -pl domain,application,controller` from `app/backend` | Passed: 128 tests, 0 failures, 0 errors. |
| `mvn test -B` from `app/backend` | Failed: `start` module `ContextLoadsTest` has 1 error. |
| `npm run lint` from `app/frontend` | Failed: 28 errors, 9 warnings. |
| `npm test -- --run` from `app/frontend` | Passed: 8 test files, 59 tests. |
| `npm run build` from `app/frontend` | Failed: TypeScript error on `Button` `asChild` prop. |
| `npm run test:e2e` from `app/frontend` | Failed: 2 mocked Playwright tests failed. |
| `docker compose config --quiet` from repo root | Passed with obsolete `version` warning. |
