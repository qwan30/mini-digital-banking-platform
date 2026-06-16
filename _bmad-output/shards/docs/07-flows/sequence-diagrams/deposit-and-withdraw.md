# Deposit And Withdraw

```mermaid
sequenceDiagram
    actor Customer
    participant FE as Frontend
    participant API as TransactionController
    participant TxSvc as TransactionService
    participant Accounts as AccountRepository
    participant TxRepo as TransactionRepository
    participant DB as PostgreSQL

    Customer->>FE: Submit deposit or withdraw
    FE->>API: POST /api/v1/accounts/{id}/deposit or /withdraw
    API->>TxSvc: deposit(command) or withdraw(command)
    TxSvc->>Accounts: findByIdForUpdate(accountId)
    Accounts->>DB: SELECT account FOR UPDATE
    TxSvc->>TxSvc: Validate ownership, active status, amount, balance
    TxSvc->>Accounts: save(updated account)
    Accounts->>DB: UPDATE accounts
    TxSvc->>TxRepo: save(ledger transaction)
    TxRepo->>DB: INSERT transactions
    API-->>FE: 200 ApiResponse<TransactionResponse>
```
