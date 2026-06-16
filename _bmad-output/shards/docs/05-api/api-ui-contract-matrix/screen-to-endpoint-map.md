# Screen to Endpoint Map

| Screen ID | Screen | Endpoints | Mock OK | Real API Required | Required States |
|---|---|---|---:|---:|---|
| SCR-001 | Landing/root | None or `GET /actuator/health` for status badge if implemented | Yes | No | Default, unavailable API if status shown |
| SCR-002 | Login | `POST /auth/login`, future `POST /auth/refresh` | Yes | Yes | Empty, validation error, invalid credentials, loading, success |
| SCR-003 | Register | `POST /auth/register` | Yes | Yes | Empty, validation error, duplicate email, loading, success |
| SCR-004 | Dashboard | `GET /users/me`, `GET /accounts`, optional recent `GET /accounts/{id}/transactions` | Yes | Yes | Loading, no accounts, account summary, API error |
| SCR-005 | Account list | `GET /accounts` | Yes | Yes | Loading, empty, account cards/table, forbidden/unauthorized |
| SCR-006 | New account | `POST /accounts` | Yes | Yes | Type selection, VND-only currency, validation, loading, success |
| SCR-007 | Account detail and ledger | `GET /accounts/{id}`, `GET /accounts/{id}/transactions` | Yes | Yes | Loading, not found, forbidden, ledger list, filtered list, empty ledger |
| SCR-008 | Deposit | `GET /accounts/{id}`, `POST /accounts/{id}/deposit` | Yes | Yes | Amount validation, loading, success, insufficient/invalid account state |
| SCR-009 | Withdraw | `GET /accounts/{id}`, `POST /accounts/{id}/withdraw` | Yes | Yes | Amount validation, loading, success, insufficient balance, invalid account state |
| SCR-010 | Transfer | `GET /accounts`, `POST /transactions/transfer` with `X-Idempotency-Key` | Yes | Yes | Source selection, destination entry, review, confirm, success, idempotent replay/conflict |
| SCR-011 | Profile | `GET /users/me` | Yes | Yes | Loading, profile display, unauthorized |
| SCR-012 | Admin dashboard | `GET /admin/users`, `GET /admin/accounts`, `GET /admin/audit-log` | Yes | Yes before admin release | Unauthorized customer, admin summary, empty states |
| SCR-013 | Admin account review | `GET /admin/accounts`, `PATCH /admin/accounts/{id}/status` | Yes | Yes before admin release | Filter, account detail, status change reason, success, forbidden |
| SCR-014 | Audit log | `GET /admin/audit-log` | Yes | Yes before admin release | Loading, filtered log list, empty, forbidden |
