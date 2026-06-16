# Activity Diagrams

| Field | Value |
|---|---|
| Scope | Phase 1 customer banking activities and target admin framework |
| Diagram Type | Mermaid flowcharts used as UML-style activity diagrams |
| Related Docs | [state-machine.md](state-machine.md), [sequence-diagrams.md](sequence-diagrams.md), [../03-requirements/use-case-diagram.md](../03-requirements/use-case-diagram.md) |

## Register And Login Activity

```mermaid
flowchart TD
    Start(["Start"]) --> EnterRegistration["Enter registration data"]
    EnterRegistration --> ValidateRegistration{"Registration valid?"}
    ValidateRegistration -->|No| ShowRegistrationError["Show validation error"]
    ShowRegistrationError --> EnterRegistration
    ValidateRegistration -->|Yes| CreateUser["Create user with hashed password"]
    CreateUser --> EnterLogin["Enter login credentials"]
    EnterLogin --> ValidateLogin{"Credentials valid?"}
    ValidateLogin -->|No| ShowLoginError["Show invalid credentials"]
    ShowLoginError --> EnterLogin
    ValidateLogin -->|Yes| IssueJwt["Issue JWT access token"]
    IssueJwt --> Dashboard["Open dashboard"]
    Dashboard --> End(["End"])
```

## Create Account Activity

```mermaid
flowchart TD
    Start(["Start"]) --> Authenticated{"JWT valid?"}
    Authenticated -->|No| LoginRequired["Return unauthorized"]
    Authenticated -->|Yes| SelectType["Select target account type"]
    SelectType --> ValidateTarget{"Type and currency allowed?"}
    ValidateTarget -->|No| ValidationError["Return validation error"]
    ValidateTarget -->|Yes| GenerateNumber["Generate unique account number"]
    GenerateNumber --> Duplicate{"Number already exists?"}
    Duplicate -->|Yes| GenerateNumber
    Duplicate -->|No| CreateAccount["Create active account with zero balance"]
    CreateAccount --> ReturnAccount["Return account response"]
    ReturnAccount --> End(["End"])
```

## Deposit Activity

```mermaid
flowchart TD
    Start(["Start"]) --> ValidateJwt{"JWT valid?"}
    ValidateJwt -->|No| Unauthorized["Return unauthorized"]
    ValidateJwt -->|Yes| LoadAccount["Load account FOR UPDATE"]
    LoadAccount --> Exists{"Account exists?"}
    Exists -->|No| NotFound["Return not found"]
    Exists -->|Yes| Owns{"Caller owns account?"}
    Owns -->|No| Forbidden["Return forbidden"]
    Owns -->|Yes| Active{"Account active?"}
    Active -->|No| NotActive["Return account not active"]
    Active -->|Yes| Positive{"Amount positive?"}
    Positive -->|No| ValidationError["Return validation error"]
    Positive -->|Yes| IncreaseBalance["Increase balance"]
    IncreaseBalance --> InsertLedger["Insert DEPOSIT ledger row"]
    InsertLedger --> ReturnTx["Return transaction response"]
    ReturnTx --> End(["End"])
```

## Withdraw Activity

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

## Transfer Activity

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

## Target Admin Account Status Activity

```mermaid
flowchart TD
    Start(["Start"]) --> VerifyAdmin{"ADMIN authority?"}
    VerifyAdmin -->|No| Forbidden["Return forbidden"]
    VerifyAdmin -->|Yes| HasReason{"Reason provided?"}
    HasReason -->|No| ValidationError["Return validation error"]
    HasReason -->|Yes| LoadAccount["Load account FOR UPDATE"]
    LoadAccount --> AllowedTransition{"Transition allowed?"}
    AllowedTransition -->|No| Conflict["Return business conflict"]
    AllowedTransition -->|Yes| UpdateStatus["Update account status"]
    UpdateStatus --> WriteAudit["Write audit_log row"]
    WriteAudit --> ReturnAccount["Return account response"]
    ReturnAccount --> End(["End"])
```
