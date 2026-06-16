# API Overview

| Field | Value |
|---|---|
| Base URL | `http://localhost:8080/api/v1` |
| Format | JSON |
| Auth | Bearer JWT except register/login |
| Source Controllers | `app/backend/controller/src/main/java/com/minibank/controller/api` |

## Endpoint Groups

| Group | Base Path | Purpose |
|---|---|---|
| Auth | `/auth` | Register and login |
| Users | `/users` | Current user profile |
| Accounts | `/accounts` | Account creation, listing, detail |
| Account transactions | `/accounts/{id}` | Deposit, withdraw, transaction history |
| Transfers | `/transactions` | Idempotent account-to-account transfer |

## Common Response Envelope

```json
{
  "data": {},
  "pagination": null,
  "meta": {
    "requestId": "uuid-or-correlation-id",
    "timestamp": "2026-05-21T00:00:00Z"
  }
}
```

Error responses use the `ApiError` envelope documented in [error-codes.md](error-codes.md).

