# 5. User Stories & Acceptance Criteria

> Format: `As a [persona], I want to [action] so that [benefit].`

---

## 5.1 Authentication

**US-001 — Register**
> As Alex, I want to create an account with my email and password so that I can access the banking platform.

Acceptance Criteria:
- Given valid email + password + name → 201 Created with `{ userId, email, createdAt }`
- Given duplicate email → 409 Conflict with `DUPLICATE_EMAIL` error code
- Given missing required field → 400 Bad Request with field-level validation errors
- Password is never returned in any response, ever

---

**US-002 — Login**
> As Alex, I want to log in and receive a token so that I can make authenticated API calls.

Acceptance Criteria:
- Given valid credentials → 200 OK with `{ accessToken, expiresIn: 3600 }`
- Given wrong password → 401 Unauthorized
- Given non-existent email → 401 Unauthorized (same error — no user enumeration)
- Token decodes to `{ sub: userId, role: "USER", exp: ... }`

---

## 5.2 Account Management

**US-003 — Create Account**
> As Alex, I want to open a wallet account so that I can store and move money.

Acceptance Criteria:
- Given authenticated user → 201 Created with `{ accountId, accountNumber, balance: 0.00, currency, status: "ACTIVE" }`
- Account number is system-generated, unique, format: `ACC-{8-char-uuid}`
- Unauthenticated request → 401

---

**US-004 — View Balances**
> As Alex, I want to see all my accounts and their balances so that I know my financial position.

Acceptance Criteria:
- GET /accounts returns only accounts belonging to the caller
- Balance reflects all committed transactions
- Response includes: accountId, accountNumber, balance, currency, status

---

## 5.3 Transactions

**US-005 — Deposit**
> As Alex, I want to deposit money into my account so that I can build my balance.

Acceptance Criteria:
- POST /accounts/{id}/deposit with `{ amount }` → 200 with updated balance
- Amount ≤ 0 → 400 `VALIDATION_ERROR`
- Amount with > 2 decimal places → 400 `VALIDATION_ERROR`
- Account not found → 404
- Account not ACTIVE → 422 `ACCOUNT_NOT_ACTIVE`
- A transaction record is persisted: type=DEPOSIT, balanceBefore, balanceAfter

---

**US-006 — Withdraw**
> As Alex, I want to withdraw money from my account so that I can use it outside the platform.

Acceptance Criteria:
- POST /accounts/{id}/withdraw with `{ amount }` → 200 with updated balance
- Insufficient balance → 422 `INSUFFICIENT_BALANCE`; balance unchanged
- Concurrently submitted withdrawals do not produce balance below zero

---

**US-007 — Transfer Money**
> As Alex, I want to transfer money to another user's account so that I can pay people.

Acceptance Criteria:
- POST /transactions/transfer with `{ fromAccountId, toAccountId, amount, idempotencyKey }` → 201
- Both accounts update atomically; no partial state on any failure
- Same `idempotencyKey` within 24h → 200 with original response (no double charge)
- Self-transfer → 400 `SELF_TRANSFER_NOT_ALLOWED`
- Sender balance insufficient → 422 `INSUFFICIENT_BALANCE`
- Either account not ACTIVE → 422 `ACCOUNT_NOT_ACTIVE`
- Two transfer records persisted: TRANSFER_DEBIT (sender), TRANSFER_CREDIT (receiver)

---

**US-008 — Transaction History**
> As Alex, I want to view the history of transactions on my account so that I can track my money.

Acceptance Criteria:
- GET /accounts/{id}/transactions → paginated list, default page size 20
- Only accessible by account owner → 403 if called by another user
- Each record shows: txId, type, amount, balanceBefore, balanceAfter, createdAt

---

## 5.4 Notification

**US-009 — Transfer Notification**
> As Alex (receiver), I want to be notified when someone sends me money so that I know immediately.

Acceptance Criteria:
- On successful transfer, a `TransferCompletedEvent` is published to Kafka topic `transfer-events`
- Notification-service consumes event and logs: `"NOTIFICATION: [receiver] received [amount] from [sender] — TX:[txId]"`
- Transfer API returns 201 even if Kafka is unreachable (non-blocking)

---

## 5.5 Observability

**US-010 — Request Tracing**
> As Jordan, I want every API call to produce a structured log line so that I can investigate any incident.

Acceptance Criteria:
- Every request logged with: timestamp, correlationId, method, path, status, durationMs
- CorrelationId is returned in response header `X-Correlation-Id`
- Errors logged with stack trace at ERROR level; normal calls at INFO

---
