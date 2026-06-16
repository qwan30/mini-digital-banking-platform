# Transfer Activity

```mermaid
flowchart TD
    Start(["Start"]) --> ValidateJwt{"JWT valid?"}
    ValidateJwt -->|No| Unauthorized["Return unauthorized"]
    ValidateJwt -->|Yes| HasKey{"Idempotency key present?"}
    HasKey -->|No| ValidationError["Return validation error"]
    HasKey -->|Yes| ExistingKey{"Existing key found?"}
    ExistingKey -->|Yes| Replay["Replay stored response"]
    Replay --> End(["End"])
    ExistingKey -->|No| SameAccount{"Source equals destination?"}
    SameAccount -->|Yes| SelfTransferError["Return self-transfer error"]
    SameAccount -->|No| LockAccounts["Lock accounts in deterministic order"]
    LockAccounts --> OwnsSource{"Caller owns source?"}
    OwnsSource -->|No| Forbidden["Return forbidden"]
    OwnsSource -->|Yes| ActiveAccounts{"Both accounts active?"}
    ActiveAccounts -->|No| NotActive["Return account not active"]
    ActiveAccounts -->|Yes| EnoughFunds{"Source balance sufficient?"}
    EnoughFunds -->|No| Insufficient["Return insufficient balance"]
    EnoughFunds -->|Yes| UpdateBalances["Debit source and credit destination"]
    UpdateBalances --> InsertLedger["Insert debit and credit ledger rows"]
    InsertLedger --> StoreKey["Store idempotency response"]
    StoreKey --> ReturnTransfer["Return transfer response"]
    ReturnTransfer --> End
```
