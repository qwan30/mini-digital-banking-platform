# State Machines

## User Status

```mermaid
stateDiagram-v2
    [*] --> ACTIVE
    ACTIVE --> SUSPENDED: administrative action
    SUSPENDED --> ACTIVE: administrative action
```

| State | Meaning | Current API Mutation |
|---|---|---|
| `ACTIVE` | User can authenticate and use the platform | Register creates active user |
| `SUSPENDED` | User should be blocked from normal use | No public API in Phase 1 |

## Account Status

```mermaid
stateDiagram-v2
    [*] --> ACTIVE
    ACTIVE --> FROZEN: future admin risk action
    FROZEN --> ACTIVE: future admin restore action
    ACTIVE --> CLOSED: future account closure
    FROZEN --> CLOSED: future account closure
```

| State | Money Movement Allowed | Notes |
|---|---:|---|
| `ACTIVE` | Yes | Default for new accounts |
| `FROZEN` | No | Future admin/support scope |
| `CLOSED` | No | Future closure scope |

## Transaction Type

Transaction rows are immutable and do not transition state. Valid types are:

- `DEPOSIT`
- `WITHDRAW`
- `TRANSFER_DEBIT`
- `TRANSFER_CREDIT`

## Transfer Idempotency State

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

## Auth Session State

```mermaid
stateDiagram-v2
    [*] --> Anonymous
    Anonymous --> Registered: register succeeds
    Registered --> Authenticated: login succeeds
    Anonymous --> Authenticated: login succeeds
    Authenticated --> TokenExpired: access token expires
    TokenExpired --> Authenticated: target refresh/session succeeds
    TokenExpired --> Anonymous: target refresh/session fails
    Authenticated --> LoggedOut: target logout/session invalidation
    LoggedOut --> Anonymous
```

| State | Meaning | Current Implementation |
|---|---|---|
| `Anonymous` | No valid access token | Implemented |
| `Registered` | User record exists with hashed password | Implemented |
| `Authenticated` | JWT access token is accepted by backend | Implemented |
| `TokenExpired` | Access token is no longer accepted | JWT expiry exists; refresh flow is target work |
| `LoggedOut` | Session/token is invalidated by user action | Target work |
