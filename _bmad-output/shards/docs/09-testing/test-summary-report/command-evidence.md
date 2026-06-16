# Command Evidence

| Date | Command | Result |
|---|---|---|
| 2026-05-22 | `mvn test -B -pl domain,application,controller` from `app/backend` | Passed: 128 tests, 0 failures, 0 errors |
| 2026-05-22 | `mvn test -B` from `app/backend` | Failed: `start` module `ContextLoadsTest` has 1 error |
| 2026-05-22 | `npm run lint` from `app/frontend` | Failed: 28 errors, 9 warnings |
| 2026-05-22 | `npm test -- --run` from `app/frontend` | Passed: 8 files, 59 tests |
| 2026-05-22 | `npm run build` from `app/frontend` | Failed: TypeScript error on `Button` `asChild` prop |
| 2026-05-22 | `npm run test:e2e` from `app/frontend` | Failed: 2 mocked Playwright tests failed |
| 2026-05-22 | `docker compose config --quiet` from repo root | Passed with obsolete `version` warning |
