# API Contract
## Mini Digital Banking Platform

---

| Field     | Value                                 |
|-----------|---------------------------------------|
| Project   | Mini Digital Banking Platform         |
| Version   | 1.0                                   |
| Base URL  | `http://localhost:8080/api/v1`        |
| Auth      | Bearer JWT (except public endpoints)  |
| Format    | JSON (`application/json`)             |
| Date      | 2026-05-01                            |

---

## Document Control

| Version | Date       | Author      | Changes                                     |
|---------|------------|-------------|---------------------------------------------|
| 0.1     | 2026-05-01 | [Author Name] | Initial draft                               |
| 1.0     | 2026-05-01 | [Author Name] | All endpoints defined — ready for Postman   |

---

## Table of Contents

1. [Global Conventions](#1-global-conventions)
2. [Authentication Module](#2-authentication-module)
3. [User Module](#3-user-module)
4. [Account Module](#4-account-module)
5. [Transaction Module](#5-transaction-module)
6. [Health & Observability](#6-health--observability)
7. [Error Catalog](#7-error-catalog)
8. [Changelog](#8-changelog)

---

## 1. Global Conventions

### 1.1 Base URL

```
http://localhost:8080/api/v1          ← local dev
https://api.minibank.example.com/v1  ← production (Phase 3)
```

### 1.2 Authentication

All endpoints except `POST /auth/register` and `POST /auth/login` require:

```
Authorization: Bearer <access_token>
```

Missing or expired token → `401 UNAUTHORIZED`.

### 1.3 Standard Request Headers

| Header            | Required | Example                              | Notes                                   |
|-------------------|----------|--------------------------------------|-----------------------------------------|
| `Content-Type`    | Yes (body) | `application/json`                 | Required on POST/PUT/PATCH              |
| `Authorization`   | Protected | `Bearer eyJhbGc...`                 | JWT access token                        |
| `X-Idempotency-Key` | Conditional | `uuid-v4`                      | Required on `POST /transactions/transfer` |
| `X-Correlation-Id` | Optional | `req-abc123`                        | If not sent, server generates one       |

### 1.4 Standard Response Headers

| Header              | Always Present | Example              | Notes                                |
|---------------------|----------------|----------------------|--------------------------------------|
| `Content-Type`      | Yes            | `application/json`   |                                      |
| `X-Correlation-Id`  | Yes            | `req-abc123`         | Echo or server-generated             |
| `X-Request-Id`      | Yes            | `srv-uuid-v4`        | Server-side unique request ID        |

### 1.5 Standard Success Response Envelope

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

### 1.6 Standard Error Response Envelope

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

### 1.7 HTTP Status Code Usage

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

### 1.8 ID Formatting Convention

All resource IDs in request/response bodies are prefixed for readability:
- `usr_` — User IDs
- `acc_` — Account IDs
- `tx_` — Transaction IDs
- `txg_` — Transfer (group) IDs

> **Implementation note:** Prefixes are applied at the presentation layer via a formatter utility. Internally, IDs are stored as plain UUIDv4 strings without prefixes. The formatter strips prefixes on deserialization and adds them on serialization.

### 1.9 Monetary Amount Rules

- All amounts are `string` in requests/responses (avoids JSON float precision loss)
- Format: decimal string with exactly 2 decimal places — `"100.00"`, `"0.50"`
- Internally stored as `DECIMAL(19,4)`; BigDecimal used throughout Java code
- Never use `float` or `double` for money

---

## 2. Authentication Module

### POST /auth/register

**Description:** Register a new user account. Public endpoint — no auth required.

**Request**

```
POST /api/v1/auth/register
Content-Type: application/json
```

```json
{
  "email":    "alex@example.com",
  "password": "Secure@1234",
  "fullName": "Alex Nguyen"
}
```

| Field      | Type   | Required | Constraints                                         |
|------------|--------|----------|-----------------------------------------------------|
| `email`    | string | Yes      | Valid email format; max 255 chars; unique            |
| `password` | string | Yes      | Min 8 chars; at least 1 uppercase, 1 digit          |
| `fullName` | string | Yes      | Min 2 chars; max 100 chars                          |

**Response — 201 Created**

```json
{
  "data": {
    "userId":    "usr_7f3a1b2c-...",
    "email":     "alex@example.com",
    "fullName":  "Alex Nguyen",
    "createdAt": "2026-05-01T10:00:00Z"
  },
  "meta": { "requestId": "srv-abc123", "timestamp": "2026-05-01T10:00:00Z" }
}
```

> ⚠️ `password` is **never** returned in any response.

**Error Responses**

| Status | Error Code         | Trigger                   |
|--------|--------------------|---------------------------|
| 400    | `VALIDATION_ERROR` | Missing field or bad format |
| 409    | `DUPLICATE_EMAIL`  | Email already registered  |

---

### POST /auth/login

**Description:** Authenticate and receive a JWT access token. Public endpoint.

**Request**

```
POST /api/v1/auth/login
Content-Type: application/json
```

```json
{
  "email":    "alex@example.com",
  "password": "Secure@1234"
}
```

| Field      | Type   | Required |
|------------|--------|----------|
| `email`    | string | Yes      |
| `password` | string | Yes      |

**Response — 200 OK**

```json
{
  "data": {
    "accessToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
    "tokenType":   "Bearer",
    "expiresIn":   3600
  },
  "meta": { "requestId": "srv-abc123", "timestamp": "2026-05-01T10:00:00Z" }
}
```

**JWT Payload (decoded)**

```json
{
  "sub":   "usr_7f3a1b2c-...",
  "email": "alex@example.com",
  "role":  "USER",
  "iat":   1746093600,
  "exp":   1746097200
}
```

**Error Responses**

| Status | Error Code            | Trigger                          |
|--------|-----------------------|----------------------------------|
| 400    | `VALIDATION_ERROR`    | Missing field                    |
| 401    | `INVALID_CREDENTIALS` | Wrong email or password          |

> 🔒 **Security note:** Both "wrong email" and "wrong password" return the same `INVALID_CREDENTIALS` error with identical response body and HTTP 401 status. This prevents user enumeration attacks. The implementation must not distinguish between non-existent email and wrong password.

---

## 3. User Module

### GET /users/me

**Description:** Retrieve the authenticated user's profile.

**Request**

```
GET /api/v1/users/me
Authorization: Bearer <token>
```

**Response — 200 OK**

```json
{
  "data": {
    "userId":    "usr_7f3a1b2c-...",
    "email":     "alex@example.com",
    "fullName":  "Alex Nguyen",
    "status":    "ACTIVE",
    "createdAt": "2026-05-01T10:00:00Z"
  },
  "meta": { ... }
}
```

**Error Responses**

| Status | Error Code      | Trigger                   |
|--------|-----------------|---------------------------|
| 401    | `UNAUTHORIZED`  | Missing or expired token  |

---

## 4. Account Module

### POST /accounts

**Description:** Create a new account (wallet) for the authenticated user.

**Request**

```
POST /api/v1/accounts
Authorization: Bearer <token>
Content-Type: application/json
```

```json
{
  "currency": "VND"
}
```

| Field      | Type   | Required | Constraints                       |
|------------|--------|----------|-----------------------------------|
| `currency` | string | Yes      | ISO 4217 code; e.g. `VND`, `USD` |

**Response — 201 Created**

```json
{
  "data": {
    "accountId":     "acc_9a2c4d1e-...",
    "accountNumber": "ACC-9A2C4D1E",
    "userId":        "usr_7f3a1b2c-...",
    "balance":       "0.00",
    "currency":      "VND",
    "status":        "ACTIVE",
    "createdAt":     "2026-05-01T10:01:00Z"
  },
  "meta": { ... }
}
```

**Error Responses**

| Status | Error Code         | Trigger                           |
|--------|--------------------|-----------------------------------|
| 400    | `VALIDATION_ERROR` | Missing or invalid `currency`     |
| 401    | `UNAUTHORIZED`     | Missing or expired token          |

---

### GET /accounts

**Description:** List all accounts owned by the authenticated user.

**Request**

```
GET /api/v1/accounts
Authorization: Bearer <token>
```

**Query Parameters**

| Param    | Type    | Required | Default | Description              |
|----------|---------|----------|---------|--------------------------|
| `status` | string  | No       | —       | Filter: ACTIVE / SUSPENDED / CLOSED |

**Response — 200 OK**

```json
{
  "data": [
    {
      "accountId":     "acc_9a2c4d1e-...",
      "accountNumber": "ACC-9A2C4D1E",
      "balance":       "1500000.00",
      "currency":      "VND",
      "status":        "ACTIVE",
      "createdAt":     "2026-05-01T10:01:00Z"
    }
  ],
  "meta": { ... }
}
```

**Error Responses**

| Status | Error Code     | Trigger                  |
|--------|----------------|--------------------------|
| 401    | `UNAUTHORIZED` | Missing or expired token |

---

### GET /accounts/{accountId}

**Description:** Get details of a single account. Only accessible by account owner.

**Request**

```
GET /api/v1/accounts/{accountId}
Authorization: Bearer <token>
```

**Path Parameters**

| Param       | Type   | Description     |
|-------------|--------|-----------------|
| `accountId` | string | Account UUID    |

**Response — 200 OK**

```json
{
  "data": {
    "accountId":     "acc_9a2c4d1e-...",
    "accountNumber": "ACC-9A2C4D1E",
    "userId":        "usr_7f3a1b2c-...",
    "balance":       "1500000.00",
    "currency":      "VND",
    "status":        "ACTIVE",
    "createdAt":     "2026-05-01T10:01:00Z"
  },
  "meta": { ... }
}
```

**Error Responses**

| Status | Error Code      | Trigger                             |
|--------|-----------------|-------------------------------------|
| 401    | `UNAUTHORIZED`  | Missing or expired token            |
| 403    | `FORBIDDEN`     | Account belongs to another user     |
| 404    | `NOT_FOUND`     | Account ID does not exist           |

---

### POST /accounts/{accountId}/deposit

**Description:** Deposit an amount into the specified account.

**Request**

```
POST /api/v1/accounts/{accountId}/deposit
Authorization: Bearer <token>
Content-Type: application/json
```

```json
{
  "amount":    "500000.00",
  "reference": "Salary May 2026"
}
```

| Field       | Type   | Required | Constraints                               |
|-------------|--------|----------|-------------------------------------------|
| `amount`    | string | Yes      | Numeric string; > 0; max 2 decimal places |
| `reference` | string | No       | Max 255 chars; memo / note                |

**Response — 200 OK**

```json
{
  "data": {
    "transactionId":   "tx_a1b2c3d4-...",
    "type":            "DEPOSIT",
    "accountId":       "acc_9a2c4d1e-...",
    "amount":          "500000.00",
    "balanceBefore":   "1000000.00",
    "balanceAfter":    "1500000.00",
    "currency":        "VND",
    "reference":       "Salary May 2026",
    "createdAt":       "2026-05-01T10:05:00Z"
  },
  "meta": { ... }
}
```

**Error Responses**

| Status | Error Code           | Trigger                                  |
|--------|----------------------|------------------------------------------|
| 400    | `VALIDATION_ERROR`   | Amount ≤ 0, more than 2dp, not numeric   |
| 401    | `UNAUTHORIZED`       | Missing or expired token                 |
| 403    | `FORBIDDEN`          | Account belongs to another user          |
| 404    | `NOT_FOUND`          | Account not found                        |
| 422    | `ACCOUNT_NOT_ACTIVE` | Account is SUSPENDED or CLOSED           |

---

### POST /accounts/{accountId}/withdraw

**Description:** Withdraw an amount from the specified account.

**Request**

```
POST /api/v1/accounts/{accountId}/withdraw
Authorization: Bearer <token>
Content-Type: application/json
```

```json
{
  "amount":    "200000.00",
  "reference": "ATM withdrawal"
}
```

| Field       | Type   | Required | Constraints                               |
|-------------|--------|----------|-------------------------------------------|
| `amount`    | string | Yes      | Numeric string; > 0; max 2 decimal places |
| `reference` | string | No       | Max 255 chars                             |

**Response — 200 OK**

```json
{
  "data": {
    "transactionId":   "tx_b2c3d4e5-...",
    "type":            "WITHDRAW",
    "accountId":       "acc_9a2c4d1e-...",
    "amount":          "200000.00",
    "balanceBefore":   "1500000.00",
    "balanceAfter":    "1300000.00",
    "currency":        "VND",
    "reference":       "ATM withdrawal",
    "createdAt":       "2026-05-01T10:10:00Z"
  },
  "meta": { ... }
}
```

**Error Responses**

| Status | Error Code              | Trigger                                  |
|--------|-------------------------|------------------------------------------|
| 400    | `VALIDATION_ERROR`      | Amount ≤ 0 or invalid format             |
| 401    | `UNAUTHORIZED`          | Missing or expired token                 |
| 403    | `FORBIDDEN`             | Account belongs to another user          |
| 404    | `NOT_FOUND`             | Account not found                        |
| 422    | `INSUFFICIENT_BALANCE`  | Amount exceeds available balance         |
| 422    | `ACCOUNT_NOT_ACTIVE`    | Account is SUSPENDED or CLOSED           |

---

## 5. Transaction Module

### POST /transactions/transfer

**Description:** Transfer money from one account to another. Atomic — both sides update or neither does.

> 🔑 **Idempotency required.** Always send `X-Idempotency-Key`. Duplicate requests with the same key within 24h return the original `200 OK` response without re-executing the transfer.

**Request**

```
POST /api/v1/transactions/transfer
Authorization: Bearer <token>
Content-Type: application/json
X-Idempotency-Key: 550e8400-e29b-41d4-a716-446655440000
```

```json
{
  "fromAccountId": "acc_9a2c4d1e-...",
  "toAccountId":   "acc_1b3e5f7a-...",
  "amount":        "100000.00",
  "reference":     "Dinner split"
}
```

| Field           | Type   | Required | Constraints                                      |
|-----------------|--------|----------|--------------------------------------------------|
| `fromAccountId` | string | Yes      | UUID; must belong to caller                      |
| `toAccountId`   | string | Yes      | UUID; must differ from `fromAccountId`           |
| `amount`        | string | Yes      | Numeric string; > 0; max 2 decimal places        |
| `reference`     | string | No       | Max 255 chars                                    |

**Response — 201 Created** (first call)

```json
{
  "data": {
    "transferId":      "txg_c3d4e5f6-...",
    "status":          "COMPLETED",
    "fromAccountId":   "acc_9a2c4d1e-...",
    "toAccountId":     "acc_1b3e5f7a-...",
    "amount":          "100000.00",
    "currency":        "VND",
    "reference":       "Dinner split",
    "idempotencyKey":  "550e8400-e29b-41d4-a716-446655440000",
    "senderBalanceAfter":   "1200000.00",
    "receiverBalanceAfter": "350000.00",
    "createdAt":       "2026-05-01T10:20:00Z"
  },
  "meta": { ... }
}
```

**Response — 200 OK** (duplicate idempotency key — no re-execution)

Same body as above, from the original response. No second debit occurs.

**Transaction Records Created (internal)**

Two records are written in the same DB transaction:

| transactionId   | accountId       | type              | amount       | counterpartAccountId |
|-----------------|-----------------|-------------------|--------------|----------------------|
| `tx_debit-...`  | fromAccountId   | `TRANSFER_DEBIT`  | `100000.00`  | toAccountId          |
| `tx_credit-...` | toAccountId     | `TRANSFER_CREDIT` | `100000.00`  | fromAccountId        |

**Error Responses**

| Status | Error Code                   | Trigger                                                   |
|--------|------------------------------|-----------------------------------------------------------|
| 400    | `VALIDATION_ERROR`           | Missing field, invalid amount                             |
| 400    | `SELF_TRANSFER_NOT_ALLOWED`  | `fromAccountId` equals `toAccountId`                     |
| 401    | `UNAUTHORIZED`               | Missing or expired token                                  |
| 403    | `FORBIDDEN`                  | `fromAccountId` does not belong to caller                 |
| 404    | `NOT_FOUND`                  | Either account does not exist                             |
| 422    | `INSUFFICIENT_BALANCE`       | Sender balance < amount                                   |
| 422    | `ACCOUNT_NOT_ACTIVE`         | Either account is SUSPENDED or CLOSED                     |

---

### GET /accounts/{accountId}/transactions

**Description:** Retrieve paginated transaction history for an account. Only accessible by account owner.

**Request**

```
GET /api/v1/accounts/{accountId}/transactions?page=0&size=20&type=TRANSFER_DEBIT
Authorization: Bearer <token>
```

**Path Parameters**

| Param       | Type   | Description  |
|-------------|--------|--------------|
| `accountId` | string | Account UUID |

**Query Parameters**

| Param  | Type    | Required | Default | Description                                                      |
|--------|---------|----------|---------|------------------------------------------------------------------|
| `page` | integer | No       | `0`     | Zero-based page number                                           |
| `size` | integer | No       | `20`    | Page size; max `100`                                             |
| `type` | string  | No       | —       | Filter: `DEPOSIT`, `WITHDRAW`, `TRANSFER_DEBIT`, `TRANSFER_CREDIT` |
| `from` | string  | No       | —       | ISO 8601 date range start: `2026-01-01T00:00:00Z`               |
| `to`   | string  | No       | —       | ISO 8601 date range end: `2026-12-31T23:59:59Z`                 |

**Response — 200 OK**

```json
{
  "data": [
    {
      "transactionId":        "tx_a1b2c3d4-...",
      "type":                 "TRANSFER_DEBIT",
      "amount":               "100000.00",
      "balanceBefore":        "1300000.00",
      "balanceAfter":         "1200000.00",
      "currency":             "VND",
      "counterpartAccountId": "acc_1b3e5f7a-...",
      "reference":            "Dinner split",
      "createdAt":            "2026-05-01T10:20:00Z"
    },
    {
      "transactionId":  "tx_b2c3d4e5-...",
      "type":           "DEPOSIT",
      "amount":         "500000.00",
      "balanceBefore":  "1000000.00",
      "balanceAfter":   "1500000.00",
      "currency":       "VND",
      "reference":      "Salary May 2026",
      "createdAt":      "2026-05-01T10:05:00Z"
    }
  ],
  "meta": { ... }
}
```

**Error Responses**

| Status | Error Code     | Trigger                               |
|--------|----------------|---------------------------------------|
| 401    | `UNAUTHORIZED` | Missing or expired token              |
| 403    | `FORBIDDEN`    | Account belongs to another user       |
| 404    | `NOT_FOUND`    | Account does not exist                |

---

### GET /transactions/{transactionId}

**Description:** Get a single transaction by ID. Caller must own the account referenced by the transaction.

**Request**

```
GET /api/v1/transactions/{transactionId}
Authorization: Bearer <token>
```

**Response — 200 OK**

```json
{
  "data": {
    "transactionId":        "tx_a1b2c3d4-...",
    "accountId":            "acc_9a2c4d1e-...",
    "type":                 "TRANSFER_DEBIT",
    "amount":               "100000.00",
    "balanceBefore":        "1300000.00",
    "balanceAfter":         "1200000.00",
    "currency":             "VND",
    "counterpartAccountId": "acc_1b3e5f7a-...",
    "reference":            "Dinner split",
    "createdAt":            "2026-05-01T10:20:00Z"
  },
  "meta": { ... }
}
```

**Error Responses**

| Status | Error Code     | Trigger                                      |
|--------|----------------|----------------------------------------------|
| 401    | `UNAUTHORIZED` | Missing or expired token                     |
| 403    | `FORBIDDEN`    | Transaction belongs to another user's account |
| 404    | `NOT_FOUND`    | Transaction ID does not exist                |

---

## 6. Health & Observability

### GET /actuator/health

**Description:** Application health check. Public — no auth required.

**Response — 200 OK**

```json
{
  "status": "UP",
  "components": {
    "db":          { "status": "UP" },
    "diskSpace":   { "status": "UP" }
  }
}
```

**Response — 503 Service Unavailable** (DB down)

```json
{
  "status": "DOWN",
  "components": {
    "db": { "status": "DOWN", "details": { "error": "Connection refused" } }
  }
}
```

---

### GET /actuator/info

**Description:** Application build info. Useful for verifying deployed version.

**Response — 200 OK**

```json
{
  "app": {
    "name":    "mini-digital-bank",
    "version": "1.0.0",
    "profile": "production"
  }
}
```

---

### GET /api-docs

**Description:** OpenAPI 3.0 specification (Swagger). Available when `springdoc-openapi` is on the classpath (Phase 3).

```
GET /api-docs          ← raw JSON spec
GET /swagger-ui.html   ← interactive Swagger UI
```

---

## 7. Error Catalog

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

### Error Response Example — Validation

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

### Error Response Example — Business Rule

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

## 8. Endpoint Summary

| Method | Path                                      | Auth | Description                      |
|--------|-------------------------------------------|------|----------------------------------|
| POST   | `/auth/register`                          | ❌   | Register new user                |
| POST   | `/auth/login`                             | ❌   | Login, receive JWT               |
| GET    | `/users/me`                               | ✅   | Get own profile                  |
| POST   | `/accounts`                               | ✅   | Create account                   |
| GET    | `/accounts`                               | ✅   | List own accounts                |
| GET    | `/accounts/{accountId}`                   | ✅   | Get account detail               |
| POST   | `/accounts/{accountId}/deposit`           | ✅   | Deposit into account             |
| POST   | `/accounts/{accountId}/withdraw`          | ✅   | Withdraw from account            |
| POST   | `/transactions/transfer`                  | ✅   | Transfer between accounts        |
| GET    | `/accounts/{accountId}/transactions`      | ✅   | List transaction history         |
| GET    | `/transactions/{transactionId}`           | ✅   | Get single transaction           |
| GET    | `/actuator/health`                        | ❌   | Health check                     |
| GET    | `/actuator/info`                          | ❌   | Build info                       |
| GET    | `/api-docs`                               | ❌   | OpenAPI spec (Phase 3)           |

Total: **14 endpoints** across 5 modules.

---

## Changelog

| Version | Date       | Change                                      |
|---------|------------|---------------------------------------------|
| 1.0     | 2026-05-01 | Initial version — all 14 endpoints defined  |

---

*API Contract v1.0 — Mini Digital Banking Platform — GoTymeX Internship Portfolio*
