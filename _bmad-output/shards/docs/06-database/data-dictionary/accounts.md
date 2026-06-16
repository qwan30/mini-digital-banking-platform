# `accounts`

| Column | Type | Notes |
|---|---|---|
| `id` | UUID | Primary key |
| `user_id` | UUID | FK to `users.id` |
| `account_number` | VARCHAR(20) | Unique account number |
| `type` | VARCHAR(20) | Target Phase 1: `CHECKING`, `SAVINGS`, `CURRENT` |
| `balance` | DECIMAL(19,4) | Non-negative monetary balance |
| `currency` | CHAR(3) | Phase 1 supports `VND` only |
| `status` | VARCHAR(20) | `ACTIVE`, `FROZEN`, `CLOSED` |
| `created_at`, `updated_at` | TIMESTAMPTZ | Audit timestamps |
