# Docker Compose Smoke Runbook

| Field | Value |
|---|---|
| Project | Mini Digital Banking Platform |
| Status | Verified local Docker Compose smoke path |
| Last updated | 2026-05-25 |

## Purpose

Docker Compose is the first release target. A smoke test is only accepted when it proves container health, API health, and at least one full banking business flow against the real backend and database.

## Current Compose Status

`docker compose -p minibankphase6 up --build -d` passed on 2026-05-25 with PostgreSQL, backend, and frontend all healthy. The smoke script passed against the Compose network and the real-stack Playwright flow passed against host ports `13000` and `18080`.

## Start Stack

```bash
docker compose up --build
```

To avoid collisions with local services, the verified evidence run used explicit host ports:

```powershell
$env:POSTGRES_PORT='15432'
$env:BACKEND_PORT='18080'
$env:FRONTEND_PORT='13000'
$env:NEXT_PUBLIC_API_BASE_URL='http://localhost:18080/api/v1'
docker compose -p minibankphase6 up --build -d
```

Expected services:

| Service | Expected |
|---|---|
| PostgreSQL | Container healthy |
| Backend API | `http://localhost:8080/actuator/health` returns healthy status, or `http://localhost:18080/actuator/health` with the verified port override |
| Frontend | `http://localhost:3000` loads, or `http://localhost:13000` with the verified port override |

## Smoke Flow

| Step | Action | Expected Result |
|---|---|---|
| 1 | Register reviewer/demo user | User created and password not exposed |
| 2 | Login | JWT/session returned according to security contract |
| 3 | Create `CHECKING` account in `VND` | Account created with zero balance |
| 4 | Create `SAVINGS` or `CURRENT` account in `VND` | Second account available for transfer |
| 5 | Deposit to first account | Balance increases and ledger entry is created |
| 6 | Withdraw valid amount | Balance decreases and ledger entry is created |
| 7 | Transfer between accounts | Source debit and destination credit are recorded |
| 8 | Retry transfer with same idempotency key | No duplicate debit occurs |
| 9 | View transaction history | Immutable ledger list shows expected entries |
| 10 | Access another user's account if test data exists | API returns forbidden |

## Evidence to Record

Update [../09-testing/test-summary-report.md](../09-testing/test-summary-report.md) after each smoke run:

- Date/time.
- Command used.
- Docker status.
- API health result.
- Frontend URL result.
- Business-flow pass/fail.
- Blockers and next action.

Latest accepted evidence on 2026-05-25:

- `docker compose -p minibankphase6 ps`: PostgreSQL, backend, and frontend healthy.
- `docker run --rm --network minibankphase6_default ... sh /scripts/smoke-test.sh`: passed backend health, frontend HTML, auth, accounts, deposit, withdraw, transfer, and history.
- `RUN_REAL_STACK_E2E=1 REAL_FRONTEND_BASE_URL=http://127.0.0.1:13000 REAL_API_BASE_URL=http://127.0.0.1:18080/api/v1 npm.cmd run test:e2e:real`: passed one real-stack Chromium flow.

## Demo Data Strategy

Phase 1 requires a fast reviewer setup path. Acceptable options:

- Seed script that creates demo users/accounts.
- Postman collection flow using [../05-api/postman/](../05-api/postman/).
- Manual runbook with exact API/UI steps.

The chosen path must clearly distinguish sample/demo data from production-like data.
