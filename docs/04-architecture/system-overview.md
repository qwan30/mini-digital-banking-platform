# System Overview

## Context

```mermaid
flowchart LR
    Guest["Guest"] --> Frontend["Next.js app"]
    Customer["Authenticated customer"] --> Frontend
    Frontend --> API["MiniBank API"]
    API --> Postgres["PostgreSQL"]
    API --> Logs["Application logs"]
    CI["GitHub Actions"] --> Build["Build, test, Docker image"]
```

## Containers

| Container | Technology | Responsibility |
|---|---|---|
| Frontend | Next.js, React, TypeScript | Customer web experience |
| Backend API | Spring Boot | Auth, account, money movement, history |
| Database | PostgreSQL 15 | Users, accounts, transactions, idempotency log |
| CI | GitHub Actions | Backend tests, frontend lint/build/tests, Docker build/push |

## Deployment Shape

Local deployment uses root `docker-compose.yml` with:

- `postgres` on port `5432`.
- `minibank-api` on port `8080`.
- `minibank-frontend` on port `3000`.

