# Current Implementation Evidence

| Concern | Evidence |
|---|---|
| Backend modules | `domain`, `application`, `infrastructure`, `controller`, `start` Maven modules |
| Database migrations | `V1__create_users.sql` through `V4__create_idempotency_log.sql` |
| REST controllers | Auth, user, account, transaction, and transfer controllers under `app/backend/controller` |
| Frontend screens | Next.js routes under `app/frontend/src/app` |
| CI | `.github/workflows/ci.yml`, `.github/workflows/frontend-ci.yml`, `.github/workflows/docker.yml` |
| Docker | Root `docker-compose.yml` starts PostgreSQL, backend, and frontend |
