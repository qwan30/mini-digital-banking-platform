# 1. Global Conventions

## 1.1 Base URL

```
http://localhost:8080/api/v1          ← local dev
https://api.minibank.example.com/v1  ← production (Phase 3)
```

## 1.2 Authentication

All endpoints except `POST /auth/register` and `POST /auth/login` require:

```
Authorization: Bearer <access_token>
```

Missing or expired token → `401 UNAUTHORIZED`.

## 1.3 Standard Request Headers

| Header            | Required | Example                              | Notes                                   |
|-------------------|----------|--------------------------------------|-----------------------------------------|
| `Content-Type`    | Yes (body) | `application/json`                 | Required on POST/PUT/PATCH              |
| `Authorization`   | Protected | `Bearer eyJhbGc...`                 | JWT access token                        |
| `X-Idempotency-Key` | Conditional | `uuid-v4`                      | Required on `POST /transactions/transfer` |
| `X-Correlation-Id` | Optional | `req-abc123`                        | If not sent, server generates one       |

## 1.4 Standard Response Headers

| Header              | Always Present | Example              | Notes                                |
|---------------------|----------------|----------------------|--------------------------------------|
| `Content-Type`      | Yes            | `application/json`   |                                      |
| `X-Correlation-Id`  | Yes            | `req-abc123`         | Echo or server-generated             |
| `X-Request-Id`      | Yes            | `srv-uuid-v4`        | Server-side unique request ID        |

## 1.5 Standard Success Response Envelope

```json
{
  "data": { ... },
  "meta": {
    "requestId": "srv-abc123",
    "timestamp": "2026-05-01T10:00:00Z"
  }
}
```

For future paginated responses:

```json
{
  "data": [ ... ],
  "pagination": {
    "page": 0,
    "size": 20,
    "totalElements": 45,
    "totalPages": 3
  },
  "meta": {
    "requestId": "srv-abc123",
    "timestamp": "2026-05-01T10:00:00Z"
  }
}
```

Phase 1 transaction history does not require this pagination object. It returns a list envelope unless the API contract is changed deliberately.

## 1.6 Standard Error Response Envelope

```json
{
  "error": {
    "code": "INSUFFICIENT_BALANCE",
    "message": "Account balance is insufficient for this withdrawal.",
    "details": []
  },
  "meta": {
    "requestId": "srv-abc123",
    "timestamp": "2026-05-01T10:00:00Z"
  }
}
```

For validation errors, `details` is populated:

```json
{
  "error": {
    "code": "VALIDATION_ERROR",
    "message": "Request validation failed.",
    "details": [
      { "field": "amount",   "message": "must be greater than 0" },
      { "field": "currency", "message": "must not be blank" }
    ]
  },
  "meta": { ... }
}
```

## 1.7 HTTP Status Code Usage

| Status | Meaning                       | When Used                                              |
|--------|-------------------------------|--------------------------------------------------------|
| 200    | OK                            | GET success; idempotent duplicate transfer             |
| 201    | Created                       | New resource created (register, create account, transfer) |
| 400    | Bad Request                   | Validation failure, self-transfer, bad input           |
| 401    | Unauthorized                  | Missing/expired/invalid JWT                            |
| 403    | Forbidden                     | Authenticated but not authorized for resource          |
| 404    | Not Found                     | Resource does not exist                                |
| 409    | Conflict                      | Duplicate unique constraint (e.g. email)               |
| 422    | Unprocessable Entity          | Business rule violation (insufficient balance, etc.)   |
| 500    | Internal Server Error         | Unhandled exception                                    |

## 1.8 ID Formatting Convention

All resource IDs in request/response bodies are prefixed for readability:
- `usr_` — User IDs
- `acc_` — Account IDs
- `tx_` — Transaction IDs
- `txg_` — Transfer (group) IDs

> **Implementation note:** Prefixes are applied at the presentation layer via a formatter utility. Internally, IDs are stored as plain UUIDv4 strings without prefixes. The formatter strips prefixes on deserialization and adds them on serialization.

## 1.9 Monetary Amount Rules

- All amounts are `string` in requests/responses (avoids JSON float precision loss)
- Format: decimal string with exactly 2 decimal places — `"100.00"`, `"0.50"`
- Internally stored as `DECIMAL(19,4)`; BigDecimal used throughout Java code
- Never use `float` or `double` for money

---
