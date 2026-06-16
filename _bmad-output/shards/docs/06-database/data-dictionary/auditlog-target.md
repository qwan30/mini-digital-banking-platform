# `audit_log` Target

| Column | Type | Notes |
|---|---|---|
| `id` | UUID | Primary key |
| `actor_id` | UUID | User/admin who performed the action when known |
| `actor_role` | VARCHAR(30) | Customer, admin, system, or anonymous context |
| `action` | VARCHAR(80) | Audit action code |
| `resource_type` | VARCHAR(50) | User, account, transaction, session, or system resource |
| `resource_id` | UUID | Resource identifier when available |
| `reason` | VARCHAR(255) | Required for admin status actions |
| `correlation_id` | VARCHAR(64) | Links API request and logs |
| `metadata` | JSONB | Non-sensitive structured details |
| `created_at` | TIMESTAMPTZ | Audit timestamp |
