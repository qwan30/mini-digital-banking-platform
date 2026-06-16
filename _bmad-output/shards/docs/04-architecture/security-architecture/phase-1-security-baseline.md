# Phase 1 Security Baseline

| Control | Target |
|---|---|
| Password storage | Strong password hashing; plaintext password never persisted or returned |
| Authentication | JWT access token plus selected refresh/session lifecycle |
| Authorization | Server-side ownership checks and admin role checks |
| Validation | Request payload, path, query, and amount validation before mutation |
| Secrets | Environment variables or local `.env` placeholders only; no real secrets in git |
| Rate limiting | Required for login/register; exact threshold TBD |
| Audit | Dedicated audit log target for auth, money movement, and admin actions |
| Traceability | Correlation ID propagated through API responses/logs |
