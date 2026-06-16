# User Flow

For business activity diagrams, see [activity-diagrams.md](activity-diagrams.md).

```mermaid
flowchart TD
    Start["Open app"] --> AuthChoice{"Has account?"}
    AuthChoice -->|No| Register["Register"]
    AuthChoice -->|Yes| Login["Login"]
    Register --> Login
    Login --> Dashboard["Dashboard"]
    Dashboard --> Accounts["Accounts"]
    Accounts --> AccountDetail["Account detail"]
    AccountDetail --> Deposit["Deposit"]
    AccountDetail --> Withdraw["Withdraw"]
    Dashboard --> Transfer["Transfer"]
    Dashboard --> Profile["Profile"]
    Deposit --> AccountDetail
    Withdraw --> AccountDetail
    Transfer --> Dashboard
```

## Screen IDs

| Screen ID | Route |
|---|---|
| SCR-001 | `/` |
| SCR-002 | `/login` |
| SCR-003 | `/register` |
| SCR-004 | `/dashboard` |
| SCR-005 | `/accounts` |
| SCR-006 | `/accounts/new` |
| SCR-007 | `/accounts/[accountId]` |
| SCR-008 | `/deposit/[accountId]` |
| SCR-009 | `/withdraw/[accountId]` |
| SCR-010 | `/transfer` |
| SCR-011 | `/profile` |
