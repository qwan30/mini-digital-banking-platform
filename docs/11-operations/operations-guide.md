# Operations Guide

## Health Checks

| Endpoint | Purpose |
|---|---|
| `/actuator/health` | Overall health |
| `/actuator/info` | Application info if configured |

## Logs

Backend logging is configured through `logback-spring.xml` and Spring logging properties. Correlation/request IDs should be used when investigating API failures.

## Common Operations

| Operation | Command |
|---|---|
| Start stack | `docker compose up --build` |
| Stop stack | `docker compose down` |
| Reset local DB | `docker compose down -v` then `docker compose up -d postgres` |
| Backend tests | `cd app/backend && mvn verify` |
| Frontend tests | `cd app/frontend && npm run test` |

## Support Severity

| Severity | Example | Response |
|---|---|---|
| Sev 1 | Data corruption or double debit | Stop release, preserve logs/DB, investigate immediately |
| Sev 2 | Auth or ownership bypass | Stop release, patch before demo |
| Sev 3 | Broken non-critical UI state | Track and patch |
| Sev 4 | Documentation typo | Fix in next docs update |

