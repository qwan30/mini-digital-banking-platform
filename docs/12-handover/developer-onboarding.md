# Developer Onboarding

## Prerequisites

- Java 17 or compatible JDK for the Maven compiler target.
- Maven 3.9+ or wrapper support.
- Node.js 20+ for frontend tooling.
- Docker Desktop for PostgreSQL, Docker Compose, and Testcontainers.

## First Hour Reading Order

1. [../00-overview/project-context.md](../00-overview/project-context.md)
2. [../04-architecture/module-breakdown.md](../04-architecture/module-breakdown.md)
3. [../05-api/api-contract.md](../05-api/api-contract.md)
4. [../06-database/db-schema.md](../06-database/db-schema.md)
5. [../09-testing/test-plan.md](../09-testing/test-plan.md)

## First Commands

```bash
docker compose up -d postgres
cd app/backend
mvn test -pl domain,application,controller
```

```bash
cd app/frontend
npm ci
npm run lint
npm run test
```

## Contribution Rules

- Update docs when API, DB, flow, or test contracts change.
- Add tests for money movement, auth, ownership, and idempotency changes.
- Do not commit real secrets.
- Preserve module boundaries unless an architecture decision updates them.

