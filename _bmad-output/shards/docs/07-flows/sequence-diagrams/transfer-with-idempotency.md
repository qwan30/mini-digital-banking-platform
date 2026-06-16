# Transfer With Idempotency

```mermaid
sequenceDiagram
    actor Customer
    participant FE as Frontend
    participant API as TransferController
    participant Transfer as TransferService
    participant Idem as IdempotencyLogRepository
    participant Accounts as AccountRepository
    participant TxRepo as TransactionRepository
    participant DB as PostgreSQL

    Customer->>FE: Confirm transfer
    FE->>API: POST /api/v1/transactions/transfer with X-Idempotency-Key
    API->>Transfer: transfer(command)
    Transfer->>Idem: findByKey(idempotencyKey)
    alt Existing key found
        Idem-->>Transfer: Stored response
        Transfer-->>API: Replay response
        API-->>FE: ApiResponse<TransferResponse>
    else New key
        Transfer->>Accounts: find source and destination FOR UPDATE
        Accounts->>DB: Lock accounts in deterministic order
        Transfer->>Transfer: Validate ownership, active status, amount, balance
        Transfer->>Accounts: save updated balances
        Accounts->>DB: UPDATE accounts
        Transfer->>TxRepo: save debit and credit ledger rows
        TxRepo->>DB: INSERT transactions
        Transfer->>Idem: save idempotency response
        Idem->>DB: INSERT idempotency_log
        Transfer-->>API: New transfer response
        API-->>FE: 201 ApiResponse<TransferResponse>
    end
```
