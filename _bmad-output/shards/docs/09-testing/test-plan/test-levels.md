# Test Levels

| Level | Location | Command |
|---|---|---|
| Backend unit/controller | `app/backend` | `mvn test -pl domain,application,controller` |
| Backend integration | `app/backend/start/src/test` | `mvn verify` |
| Frontend unit | `app/frontend` | `npm run test` |
| Frontend lint/type/build | `app/frontend` | `npm run lint`, `npx tsc --noEmit`, `npm run build` |
| Frontend E2E | `app/frontend/e2e` | `npm run test:e2e` |
| Docker Compose smoke | repository root | `docker compose up --build`, then health and business-flow checks |
| Accessibility/responsive | `app/frontend` | Playwright/manual checklist against key routes |
