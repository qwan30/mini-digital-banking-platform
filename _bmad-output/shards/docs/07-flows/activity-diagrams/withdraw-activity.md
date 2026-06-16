# Withdraw Activity

```mermaid
flowchart TD
    Start(["Start"]) --> ValidateJwt{"JWT valid?"}
    ValidateJwt -->|No| Unauthorized["Return unauthorized"]
    ValidateJwt -->|Yes| LoadAccount["Load account FOR UPDATE"]
    LoadAccount --> Owns{"Caller owns account?"}
    Owns -->|No| Forbidden["Return forbidden"]
    Owns -->|Yes| Active{"Account active?"}
    Active -->|No| NotActive["Return account not active"]
    Active -->|Yes| Positive{"Amount positive?"}
    Positive -->|No| ValidationError["Return validation error"]
    Positive -->|Yes| EnoughFunds{"Balance sufficient?"}
    EnoughFunds -->|No| Insufficient["Return insufficient balance"]
    EnoughFunds -->|Yes| DecreaseBalance["Decrease balance"]
    DecreaseBalance --> InsertLedger["Insert WITHDRAW ledger row"]
    InsertLedger --> ReturnTx["Return transaction response"]
    ReturnTx --> End(["End"])
```
