# Transfer Idempotency State

```mermaid
stateDiagram-v2
    [*] --> NewRequest
    NewRequest --> MissingKey: no X-Idempotency-Key
    MissingKey --> Rejected
    NewRequest --> ExistingKey: key found
    ExistingKey --> ReplayedResponse
    NewRequest --> Processing: key not found
    Processing --> ValidationRejected: invalid amount, ownership, status, or funds
    Processing --> LedgerCommitted: balances and ledger rows committed
    LedgerCommitted --> KeyStored: response persisted in idempotency_log
    KeyStored --> Completed
    ReplayedResponse --> Completed
    ValidationRejected --> Rejected
    Completed --> [*]
    Rejected --> [*]
```

| State | Meaning | Current Implementation |
|---|---|---|
| `MissingKey` | Transfer request does not provide the required header | Controller rejects missing required header |
| `ExistingKey` | Idempotency key already exists | Service replays stored response |
| `Processing` | New transfer is validated and executed | Service locks both accounts deterministically |
| `LedgerCommitted` | Debit and credit ledger rows are created | Implemented |
| `KeyStored` | Original response is persisted for replay | Implemented |
| `ValidationRejected` | Business rule prevents transfer | Implemented for core rules |
