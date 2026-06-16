# Summary

| Suite | Passed | Failed | Blocked | Not Run | Notes |
|---|---:|---:|---:|---:|---|
| Backend domain/application/controller | 128 | 0 | 0 | 0 | `mvn test -B -pl domain,application,controller` passed |
| Backend full Maven test | 128 | 1 | 0 | 0 | `mvn test -B` fails in `start` module: `ContextLoadsTest` cannot load `AccountJpaRepository` |
| Backend integration | 0 | 0 | 1 | 0 | Not accepted as green while full backend test and CI integration stability are unresolved |
| Frontend unit | 59 | 0 | 0 | 0 | `npm test -- --run` passed: 8 files, 59 tests |
| Frontend lint | 0 | 28 | 0 | 0 | `npm run lint` fails with 28 errors and 9 warnings |
| Frontend production build | 0 | 1 | 0 | 0 | `npm run build` fails TypeScript on `Button` missing `asChild` prop |
| Frontend mocked E2E | 0 | 2 | 0 | 0 | `npm run test:e2e` runs 2 tests; deposit and transfer flows fail on expected UI text |
| Docker Compose config | 1 | 0 | 0 | 0 | `docker compose config --quiet` exits 0 with obsolete `version` warning |
| Docker Compose smoke | 0 | 0 | 1 | 0 | Full smoke is blocked until frontend build and backend full test gates are fixed |
