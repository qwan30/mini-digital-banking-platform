# Entity Relationship Diagram

```mermaid
erDiagram
    users ||--o{ accounts : owns
    users ||--o{ refresh_tokens : sessions
    accounts ||--o{ transactions : records
    accounts ||--o{ transactions : counterpart
    transactions ||--o{ idempotency_log : references

    users {
      uuid id PK
      varchar email UK
      varchar password_hash
      varchar full_name
      varchar status
      timestamptz created_at
      timestamptz updated_at
    }

    accounts {
      uuid id PK
      uuid user_id FK
      varchar account_number UK
      varchar account_type
      decimal balance
      varchar currency
      varchar status
      timestamptz created_at
      timestamptz updated_at
    }

    transactions {
      uuid id PK
      uuid account_id FK
      varchar type
      decimal amount
      decimal balance_before
      decimal balance_after
      uuid counterpart_account_id FK
      uuid correlation_group_id
      varchar idempotency_key
      varchar description
      timestamptz created_at
    }

    idempotency_log {
      varchar key PK
      uuid user_id
      varchar operation
      uuid transaction_id FK
      text response_payload
      integer response_status
      timestamptz created_at
    }

    refresh_tokens {
      uuid id PK
      uuid user_id FK
      varchar token UK
      timestamptz expires_at
      boolean revoked
      timestamptz created_at
    }

    audit_log {
      uuid id PK
      varchar actor
      varchar target
      varchar action
      varchar result
      varchar correlation_id
      varchar reason
      timestamptz created_at
    }
```

## Current vs Target Notes

- `users`, `accounts`, `transactions`, `idempotency_log`, `refresh_tokens`, and `audit_log` are backed by current Flyway migrations.
- `accounts.account_type` is implemented by `V5__add_account_type.sql`; valid values are `CHECKING`, `SAVINGS`, and `CURRENT`.
- `audit_log` is implemented by `V7__create_audit_log.sql`; actor, target, and correlation id are stored as application audit strings, not foreign keys.
