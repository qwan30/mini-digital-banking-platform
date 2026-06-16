# Transaction History

```mermaid
sequenceDiagram
    actor Customer
    participant FE as Frontend
    participant API as TransactionController
    participant TxSvc as TransactionService
    participant Accounts as AccountRepository
    participant TxRepo as TransactionRepository
    participant DB as PostgreSQL

    Customer->>FE: Open account ledger
    FE->>API: GET /api/v1/accounts/{id}/transactions
    API->>TxSvc: history(accountId, callerId, filters)
    TxSvc->>Accounts: findById(accountId)
    Accounts->>DB: SELECT account
    TxSvc->>TxSvc: Verify ownership
    TxSvc->>TxRepo: findByAccountIdFiltered(...)
    TxRepo->>DB: SELECT transactions ORDER BY created_at DESC
    API-->>FE: 200 ApiResponse<List<TransactionResponse>>
```
