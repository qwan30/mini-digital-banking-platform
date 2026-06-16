# `users`

| Column | Type | Notes |
|---|---|---|
| `id` | UUID | Primary key |
| `email` | VARCHAR(255) | Unique login identifier |
| `password_hash` | VARCHAR(72) | Sensitive, never returned |
| `full_name` | VARCHAR(100) | Optional display name |
| `status` | VARCHAR(20) | `ACTIVE`, `SUSPENDED` |
| `created_at`, `updated_at` | TIMESTAMPTZ | Audit timestamps |
