# 4. Account Module

## POST /accounts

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

## GET /accounts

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

## GET /accounts/{accountId}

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

## POST /accounts/{accountId}/deposit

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

## POST /accounts/{accountId}/withdraw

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
