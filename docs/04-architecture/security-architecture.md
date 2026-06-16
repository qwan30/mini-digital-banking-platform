# Security Architecture

## Authentication

- Public endpoints: `POST /api/v1/auth/register`, `POST /api/v1/auth/login`.
- Protected endpoints require `Authorization: Bearer <jwt>`.
- JWT principal stores the user UUID used by controller methods through `Authentication.getName()`.
- Phase 1 refresh/session lifecycle uses rotating DB-backed opaque refresh tokens.

## Authorization

| Resource | Rule |
|---|---|
| Profile | Caller can access only `/users/me` for the JWT subject |
| Accounts | Caller can list/create/get only own accounts |
| Deposit/Withdraw | Caller must own the target account |
| Transfer | Caller must own the source account |
| Transaction history | Caller must own the account |
| Admin/back-office | Caller must have admin authority |

## Sensitive Data

| Data | Handling |
|---|---|
| Password | Stored as `password_hash`; never returned in API responses |
| JWT secret | Supplied through `APP_JWT_SECRET`; do not commit real secrets |
| Account balance | Stored in PostgreSQL decimal column; visible only to owner |
| Refresh token/session handle | Stored in `refresh_tokens`; transmitted in `/api/v1/auth/refresh` and `/api/v1/auth/logout` request bodies |
| Audit log | Stored separately from application logs for security and operational review |

## Phase 1 Security Baseline

| Control | Target |
|---|---|
| Password storage | Strong password hashing; plaintext password never persisted or returned |
| Authentication | JWT access token plus rotating DB-backed refresh-token lifecycle |
| Authorization | Server-side ownership checks and admin role checks |
| Validation | Request payload, path, query, and amount validation before mutation |
| Secrets | Environment variables or local `.env` placeholders only; no real secrets in git |
| Rate limiting | Required for login/register; exact threshold TBD |
| Audit | Dedicated audit log for auth success/failure, refresh-token rotation/failure, money movement, and admin account-status actions |
| Traceability | Correlation ID propagated through API responses/logs |

## Local Demo CORS

For the Phase 1 local/demo runtime, the backend allows split frontend/backend
origins on `http://localhost:*` and `http://127.0.0.1:*`. Hosted deployments
must narrow allowed origins to explicit production domains before release.

## Non-Goals for Phase 1

- No claim of licensed production banking compliance.
- No public production hosting requirement.
- No WAF, full SIEM, or managed secret store requirement before VPS/AWS roadmap.
- No distributed audit pipeline before microservices/Kafka roadmap.

## Open Security Questions

| ID | Question |
|---|---|
| SEC-OQ-002 | What exact rate limit threshold should be enforced on login/register? |
| SEC-OQ-003 | Resolved for Phase 3: first audit implementation records auth success/failure, refresh-token rotation/failure, deposit, withdraw, transfer, and admin account-status changes. |

## References

- [security-checklist.md](security-checklist.md)
