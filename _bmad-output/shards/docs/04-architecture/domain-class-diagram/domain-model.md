# Domain Model

```mermaid
classDiagram
    class User {
        +UUID id
        +String email
        +String passwordHash
        +String fullName
        +UserStatus status
        +Instant createdAt
        +Instant updatedAt
        +newUser()
    }

    class Account {
        +UUID id
        +UUID userId
        +String accountNumber
        +BigDecimal balance
        +CurrencyCode currency
        +AccountStatus status
        +Instant createdAt
        +Instant updatedAt
        +create()
        +isActive()
    }

    class Transaction {
        +UUID id
        +UUID accountId
        +TransactionType type
        +BigDecimal amount
        +BigDecimal balanceBefore
        +BigDecimal balanceAfter
        +UUID counterpartAccountId
        +UUID correlationGroupId
        +String idempotencyKey
        +String description
        +Instant createdAt
        +deposit()
        +withdraw()
    }

    class IdempotencyLog {
        +String key
        +UUID userId
        +String operation
        +UUID transactionId
        +String responsePayload
        +int responseStatus
        +Instant createdAt
    }

    class AccountStatus {
        <<enumeration>>
        ACTIVE
        FROZEN
        CLOSED
    }

    class CurrencyCode {
        <<enumeration>>
        VND
        USD
        EUR
    }

    class TransactionType {
        <<enumeration>>
        DEPOSIT
        WITHDRAW
        TRANSFER_DEBIT
        TRANSFER_CREDIT
    }

    class AccountRepository {
        <<interface>>
        +save(Account)
        +findById(UUID)
        +findByIdForUpdate(UUID)
        +findByUserId(UUID)
        +existsByAccountNumber(String)
    }

    class TransactionRepository {
        <<interface>>
        +save(Transaction)
        +findByAccountIdFiltered()
    }

    class IdempotencyLogRepository {
        <<interface>>
        +save(IdempotencyLog)
        +findByKey(String)
    }

    class AuthService {
        <<application_service>>
        +register(RegisterUserRequest)
        +login(LoginRequest)
    }

    class AccountService {
        <<application_service>>
        +createAccount(CreateAccountCommand)
        +listAccounts(UUID)
        +getAccount(UUID, UUID)
    }

    class TransactionService {
        <<application_service>>
        +deposit(DepositCommand)
        +withdraw(WithdrawCommand)
        +history()
    }

    class TransferService {
        <<application_service>>
        +transfer(TransferCommand)
    }

    User "1" --> "0..*" Account : owns
    Account "1" --> "0..*" Transaction : ledger
    Transaction "0..1" --> "1" Account : counterpart
    Transaction "0..1" --> "0..1" IdempotencyLog : replay guard
    Account --> AccountStatus
    Account --> CurrencyCode
    Transaction --> TransactionType
    AccountService --> AccountRepository
    TransactionService --> AccountRepository
    TransactionService --> TransactionRepository
    TransferService --> AccountRepository
    TransferService --> TransactionRepository
    TransferService --> IdempotencyLogRepository
    AuthService --> User
```
