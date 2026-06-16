# Create Account

```mermaid
sequenceDiagram
    actor Customer
    participant FE as Frontend
    participant API as AccountController
    participant Accounts as AccountService
    participant Repo as AccountRepository
    participant DB as PostgreSQL

    Customer->>FE: Create account
    FE->>API: POST /api/v1/accounts with Bearer JWT
    API->>API: Extract userId from JWT subject
    API->>Accounts: createAccount(command)
    Accounts->>Repo: existsByAccountNumber(number)
    Repo->>DB: Check unique account number
    Accounts->>Repo: save(Account)
    Repo->>DB: INSERT accounts
    API-->>FE: 201 ApiResponse<AccountResponse>
```
