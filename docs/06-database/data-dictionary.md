# Data Dictionary

## `users`

| Column | Type | Notes |
|---|---|---|
| `id` | UUID | Primary key |
| `email` | VARCHAR(255) | Unique login identifier |
| `password_hash` | VARCHAR(72) | Sensitive, never returned |
| `full_name` | VARCHAR(100) | Optional display name |
| `status` | VARCHAR(20) | `ACTIVE`, `SUSPENDED` |
| `created_at`, `updated_at` | TIMESTAMPTZ | Audit timestamps |

## `accounts`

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

## `transactions`

| Column | Type | Notes |
|---|---|---|
| `id` | UUID | Primary key |
| `account_id` | UUID | Account for this ledger row |
| `type` | VARCHAR(20) | `DEPOSIT`, `WITHDRAW`, `TRANSFER_DEBIT`, `TRANSFER_CREDIT` |
| `amount` | DECIMAL(19,4) | Positive amount |
| `balance_before` | DECIMAL(19,4) | Snapshot before mutation |
| `balance_after` | DECIMAL(19,4) | Snapshot after mutation |
| `counterpart_account_id` | UUID | Other account for transfer rows |
| `correlation_group_id` | UUID | Links debit and credit rows |
| `idempotency_key` | VARCHAR(64) | Optional client retry key |
| `description` | VARCHAR(255) | Human-readable description |
| `created_at` | TIMESTAMPTZ | Ledger timestamp |

## `idempotency_log`

| Column | Type | Notes |
|---|---|---|
| `key` | VARCHAR(64) | Primary key, client-supplied |
| `user_id` | UUID | User who submitted the operation |
| `operation` | VARCHAR(30) | Operation name |
| `transaction_id` | UUID | Optional link to transaction row |
| `response_payload` | JSONB | Original response for replay |
| `response_status` | INTEGER | Original HTTP status |
| `created_at` | TIMESTAMPTZ | Insert time |

## `audit_log` Target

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
