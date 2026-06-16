# 5. Transaction Module

## POST /transactions/transfer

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

## GET /accounts/{accountId}/transactions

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

## GET /transactions/{transactionId}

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
