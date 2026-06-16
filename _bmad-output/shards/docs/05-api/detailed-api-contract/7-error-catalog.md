# 7. Error Catalog

Complete reference for all error codes the API can return. Use this as the specification for your `GlobalExceptionHandler`.

| Error Code                   | HTTP Status | Description                                                | Where Thrown                              |
|------------------------------|-------------|------------------------------------------------------------|-------------------------------------------|
| `VALIDATION_ERROR`           | 400         | One or more request fields failed validation               | All endpoints with request body           |
| `SELF_TRANSFER_NOT_ALLOWED`  | 400         | `fromAccountId` and `toAccountId` are identical            | POST /transactions/transfer               |
| `INVALID_CREDENTIALS`        | 401         | Email/password combination is wrong                        | POST /auth/login                          |
| `UNAUTHORIZED`               | 401         | JWT is missing, malformed, or expired                      | All protected endpoints                   |
| `FORBIDDEN`                  | 403         | Authenticated user does not own the requested resource     | Account and Transaction endpoints         |
| `NOT_FOUND`                  | 404         | Resource with the given ID does not exist                  | All endpoints with path params            |
| `DUPLICATE_EMAIL`            | 409         | Email is already registered                                | POST /auth/register                       |
| `INSUFFICIENT_BALANCE`       | 422         | Requested amount exceeds available balance                 | POST .../withdraw, POST .../transfer      |
| `ACCOUNT_NOT_ACTIVE`         | 422         | Account status is SUSPENDED or CLOSED                      | POST .../deposit, withdraw, transfer      |
| `IDEMPOTENT_REPLAY`          | 200         | *(Not an error)* Duplicate transfer request; original response replayed without re-execution | POST /transactions/transfer |
| `INTERNAL_ERROR`             | 500         | Unhandled server exception                                 | Any endpoint                              |

## Error Response Example — Validation

```json
{
  "error": {
    "code":    "VALIDATION_ERROR",
    "message": "Request validation failed.",
    "details": [
      { "field": "amount",   "message": "must be greater than 0" },
      { "field": "currency", "message": "must not be blank" }
    ]
  },
  "meta": {
    "requestId": "srv-uuid-001",
    "timestamp": "2026-05-01T10:00:00Z"
  }
}
```

## Error Response Example — Business Rule

```json
{
  "error": {
    "code":    "INSUFFICIENT_BALANCE",
    "message": "Account balance is insufficient. Available: 50000.00 VND, Requested: 100000.00 VND.",
    "details": []
  },
  "meta": {
    "requestId": "srv-uuid-002",
    "timestamp": "2026-05-01T10:20:00Z"
  }
}
```

---
