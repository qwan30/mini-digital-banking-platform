# Sequence Diagrams

| Field | Value |
|---|---|
| Scope | Phase 1 customer banking flows and target admin framework |
| Diagram Type | Mermaid `sequenceDiagram` |
| Related Docs | [end-to-end-business-flow.md](end-to-end-business-flow.md), [../05-api/api-contract.md](../05-api/api-contract.md), [../09-testing/test-plan.md](../09-testing/test-plan.md) |

## Register And Login

```mermaid
sequenceDiagram
    actor Guest
    participant FE as Next.js Frontend
    participant API as AuthController
    participant Auth as AuthService
    participant Users as UserRepository
    participant DB as PostgreSQL

    Guest->>FE: Submit registration form
    FE->>API: POST /api/v1/auth/register
    API->>Auth: register(request)
    Auth->>Users: existsByEmail(email)
    Users->>DB: Query users by email
    DB-->>Users: Not found
    Auth->>Auth: Hash password with BCrypt
    Auth->>Users: save(new user)
    Users->>DB: INSERT users
    API-->>FE: 201 ApiResponse<UserResponse>
    Guest->>FE: Submit login form
    FE->>API: POST /api/v1/auth/login
    API->>Auth: login(request)
    Auth->>Users: findByEmail(email)
    Users->>DB: SELECT user
    Auth->>Auth: Verify password and issue JWT
    API-->>FE: 200 ApiResponse<TokenResponse>
```

## Create Account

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

## Deposit And Withdraw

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

## Transfer With Idempotency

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

## Transaction History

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

## Target Admin Account Status Change

```mermaid
sequenceDiagram
    actor Admin
    participant FE as Admin UI
    participant API as AdminController Target
    participant AdminSvc as AdminAccountService Target
    participant Accounts as AccountRepository
    participant Audit as AuditLogService Target
    participant DB as PostgreSQL

    Admin->>FE: Submit account status change with reason
    FE->>API: PATCH /api/v1/admin/accounts/{id}/status
    API->>API: Verify ADMIN authority
    API->>AdminSvc: changeStatus(accountId, status, reason)
    AdminSvc->>Accounts: findByIdForUpdate(accountId)
    Accounts->>DB: SELECT account FOR UPDATE
    AdminSvc->>Accounts: save(updated status)
    Accounts->>DB: UPDATE accounts
    AdminSvc->>Audit: record admin action
    Audit->>DB: INSERT audit_log
    API-->>FE: 200 ApiResponse<AccountResponse>
```
