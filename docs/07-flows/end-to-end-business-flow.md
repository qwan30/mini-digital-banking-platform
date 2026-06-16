# End-to-End Business Flow

For detailed flow-specific diagrams, see [sequence-diagrams.md](sequence-diagrams.md) and [activity-diagrams.md](activity-diagrams.md).

## BF-001: Customer Onboarding to First Transfer

```mermaid
sequenceDiagram
    participant C as Customer
    participant FE as Frontend
    participant API as Backend API
    participant DB as PostgreSQL

    C->>FE: Register
    FE->>API: POST /auth/register
    API->>DB: Insert user
    C->>FE: Login
    FE->>API: POST /auth/login
    API-->>FE: JWT
    C->>FE: Create account
    FE->>API: POST /accounts
    API->>DB: Insert account
    C->>FE: Deposit
    FE->>API: POST /accounts/{id}/deposit
    API->>DB: Update balance and insert ledger row
    C->>FE: Transfer
    FE->>API: POST /transactions/transfer with idempotency key
    API->>DB: Lock accounts, update balances, insert debit and credit rows
    API-->>FE: Transfer response
```

## Business Rules Covered

| Rule | Covered By |
|---|---|
| BRULE-001 | Login and protected account operations |
| BRULE-002 | Account ownership checks |
| BRULE-003 | Withdraw/transfer guard |
| BRULE-006 | Transfer idempotency |
| BRULE-007 | Transfer ledger entries |
