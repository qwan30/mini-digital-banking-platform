# Sensitive Data

| Data | Handling |
|---|---|
| Password | Stored as `password_hash`; never returned in API responses |
| JWT secret | Supplied through `APP_JWT_SECRET`; do not commit real secrets |
| Account balance | Stored in PostgreSQL decimal column; visible only to owner |
| Refresh token/session handle | Stored and transmitted according to the selected Phase 1 session model |
| Audit log | Stored separately from application logs for security and operational review |
