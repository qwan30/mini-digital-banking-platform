# Deployment Guide

## Local Full Stack

From the repository root:

```bash
docker compose up --build
```

When default ports are already in use, use the verified override pattern:

```powershell
$env:POSTGRES_PORT='15432'
$env:BACKEND_PORT='18080'
$env:FRONTEND_PORT='13000'
$env:NEXT_PUBLIC_API_BASE_URL='http://localhost:18080/api/v1'
docker compose -p minibankphase6 up --build -d
```

Expected services:

| Service | URL / Port |
|---|---|
| Frontend | `http://localhost:3000` |
| Backend API | `http://localhost:8080` |
| PostgreSQL | `localhost:5432` |
| Swagger UI | `http://localhost:8080/swagger-ui.html` |

The verified Phase 6 run used `http://localhost:13000` for the frontend and `http://localhost:18080` for the backend.

## Backend Local Development

```bash
cd app/backend
mvn spring-boot:run -pl start -Dspring-boot.run.profiles=dev
```

## Frontend Local Development

```bash
cd app/frontend
npm ci
npm run dev
```

## Release Checklist

| ID | Check |
|---|---|
| REL-001 | Backend tests pass |
| REL-002 | Frontend lint, type check, build, and tests pass |
| REL-003 | Docker Compose smoke test passes container health, API health, and full business flow |
| REL-004 | No real secrets committed |
| REL-005 | Docs open questions and known issues reviewed |
| REL-006 | Real-stack E2E evidence is recorded or an accepted blocker is documented |
| REL-007 | Security checklist is reviewed |

## Smoke Runbook

Use [docker-compose-smoke-runbook.md](docker-compose-smoke-runbook.md) for the accepted Phase 1 demo verification path.

Latest accepted local evidence on 2026-05-25:

- `mvn verify -q` from `app/backend`: passed 224 tests.
- `npm.cmd run lint`, `npx.cmd tsc --noEmit`, `npm.cmd test -- --run`, `npm.cmd run build`, and `npm.cmd run test:e2e` from `app/frontend`: passed.
- Docker Compose stack on project `minibankphase6`: PostgreSQL, backend, and frontend healthy.
- `scripts/smoke-test.sh` via an Alpine container on the Compose network: passed.
- Real-stack Playwright against the Compose stack: passed.
