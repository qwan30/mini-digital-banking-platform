# `idempotency_log`

| Column | Type | Notes |
|---|---|---|
| `key` | VARCHAR(64) | Primary key, client-supplied |
| `user_id` | UUID | User who submitted the operation |
| `operation` | VARCHAR(30) | Operation name |
| `transaction_id` | UUID | Optional link to transaction row |
| `response_payload` | JSONB | Original response for replay |
| `response_status` | INTEGER | Original HTTP status |
| `created_at` | TIMESTAMPTZ | Insert time |
