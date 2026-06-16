# 3. Functional Requirements

Priority legend: **Must** = P0 / **Should** = P1 / **Could** = P2 / **Won't** = out of scope for this phase.

## 3.1 Module: User Management

| FR ID  | Module | Requirement                                                              | Priority | Acceptance Criteria                                                                 | Owner    |
|--------|--------|--------------------------------------------------------------------------|----------|-------------------------------------------------------------------------------------|----------|
| FR-001 | User   | User can register with email, password, and full name                    | Must     | Registration returns 201 with userId; duplicate email returns 409                   | Backend  |
| FR-002 | User   | Password must be stored hashed (BCrypt, min cost 10)                     | Must     | Plain-text password never persisted; DB column shows hash                           | Backend  |
| FR-003 | User   | User can log in with email/password and receive a JWT access token       | Must     | Valid credentials return 200 + `accessToken`; invalid return 401                   | Backend  |
| FR-004 | User   | JWT token expires in 1 hour; token contains userId and role claims       | Must     | Token decoded shows `sub`, `role`, `exp`; expired token returns 401                | Backend  |
| FR-005 | User   | User can view their own profile (email, name, createdAt)                 | Should   | GET /users/me returns 200 with profile; no other user's data exposed               | Backend  |
| FR-006 | User   | User cannot access another user's data via profile endpoint              | Must     | Attempting GET /users/{otherId} returns 403                                         | Backend  |

---

## 3.2 Module: Account Management

| FR ID  | Module  | Requirement                                                              | Priority | Acceptance Criteria                                                                 | Owner    |
|--------|---------|--------------------------------------------------------------------------|----------|-------------------------------------------------------------------------------------|----------|
| FR-010 | Account | Authenticated user can create a new account (wallet)                     | Must     | Returns 201 with accountId, accountNumber, balance=0.00, currency                  | Backend  |
| FR-011 | Account | Each user may hold multiple accounts                                      | Should   | Second POST /accounts succeeds and creates independent account                      | Backend  |
| FR-012 | Account | Account number is system-generated, unique, non-guessable                | Must     | Format: `ACC-{UUID truncated}`; uniqueness enforced at DB level                    | Backend  |
| FR-013 | Account | User can retrieve their account list and balance                          | Must     | GET /accounts returns only accounts owned by caller; balance is accurate            | Backend  |
| FR-014 | Account | Account has status: ACTIVE / SUSPENDED / CLOSED                          | Should   | Default status on creation = ACTIVE; transactions rejected if not ACTIVE            | Backend  |

---

## 3.3 Module: Transaction

| FR ID  | Module      | Requirement                                                                        | Priority | Acceptance Criteria                                                                                         | Owner   |
|--------|-------------|------------------------------------------------------------------------------------|----------|-------------------------------------------------------------------------------------------------------------|---------|
| FR-020 | Transaction | User can deposit an amount into their own account                                   | Must     | POST /accounts/{id}/deposit with amount; balance increases by amount; transaction log created               | Backend |
| FR-021 | Transaction | Deposit amount must be > 0 and have max 2 decimal places                            | Must     | Amount ≤ 0 returns 400; more than 2dp returns 400                                                           | Backend |
| FR-022 | Transaction | User can withdraw an amount from their own account                                  | Must     | POST /accounts/{id}/withdraw; balance decreases; transaction log created                                    | Backend |
| FR-023 | Transaction | Withdraw is rejected if balance insufficient                                        | Must     | Returns 422 with `INSUFFICIENT_BALANCE` error code; balance unchanged                                      | Backend |
| FR-024 | Transaction | User can transfer money from one account to another                                 | Must     | POST /transactions/transfer; sender balance decreases, receiver increases atomically                        | Backend |
| FR-025 | Transaction | Transfer is atomic — both debit and credit either fully succeed or fully roll back  | Must     | Kill process mid-transfer in test; on recovery, neither balance is partially changed                        | Backend |
| FR-026 | Transaction | Transfer is idempotent via client-supplied `idempotencyKey`                         | Must     | Duplicate request with same key returns 200 with original response; no double charge                        | Backend |
| FR-027 | Transaction | Transfer fails if sender's account is not ACTIVE                                    | Must     | Returns 422 with `ACCOUNT_NOT_ACTIVE` error code                                                            | Backend |
| FR-028 | Transaction | Transfer fails if sender and receiver are the same account                          | Must     | Returns 400 with `SELF_TRANSFER_NOT_ALLOWED`                                                                | Backend |
| FR-029 | Transaction | All transactions (deposit/withdraw/transfer) are persisted with timestamp and type  | Must     | Transaction record exists with: txId, accountId, type, amount, balanceBefore, balanceAfter, createdAt      | Backend |
| FR-030 | Transaction | User can retrieve their transaction history for an account                          | Should   | GET /accounts/{id}/transactions; paginated; only accessible by account owner                                | Backend |

---

## 3.4 Module: Notification (Phase 2 / Async)

| FR ID  | Module       | Requirement                                                                    | Priority | Acceptance Criteria                                                          | Owner   |
|--------|--------------|--------------------------------------------------------------------------------|----------|------------------------------------------------------------------------------|---------|
| FR-040 | Notification | On successful transfer, a `TransferCompletedEvent` is published to Kafka       | Should   | Event contains: txId, senderId, receiverId, amount, timestamp                | Backend |
| FR-041 | Notification | Notification-service consumes the event and logs it (simulating email send)    | Should   | Log line visible: "NOTIFICATION: Transfer TX-{id} of {amount} processed"    | Backend |
| FR-042 | Notification | If Kafka is unavailable, transfer still completes (non-blocking publish)       | Should   | Transfer API returns 200 even when Kafka broker is down                      | Backend |

---

## 3.5 Cross-Cutting: API & Error Handling

| FR ID  | Module  | Requirement                                                                     | Priority | Acceptance Criteria                                                          | Owner   |
|--------|---------|---------------------------------------------------------------------------------|----------|------------------------------------------------------------------------------|---------|
| FR-050 | API     | All error responses follow a standard structure                                  | Must     | Every 4xx/5xx response includes: `timestamp`, `status`, `errorCode`, `message` | Backend |
| FR-051 | API     | All API inputs are validated before processing                                  | Must     | Missing required fields return 400 with field-level error details            | Backend |
| FR-052 | API     | All requests are logged with correlationId, method, path, status, duration      | Must     | Log line visible on every API call; correlationId traceable across log lines | Backend |
| FR-053 | API     | API documentation is available via Swagger/OpenAPI at `/api-docs`               | Could    | Accessible endpoint; all endpoints described with request/response schema    | Backend |

---
