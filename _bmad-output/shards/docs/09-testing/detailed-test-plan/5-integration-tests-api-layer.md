# 5. Integration Tests — API Layer

Integration tests load the full Spring context and test against a real PostgreSQL container. Each test is isolated via `@Transactional` rollback or explicit data cleanup.

## 5.1 Auth API Integration Tests

| TC ID  | Test Case                                              | Method | Endpoint         | Expected Status | Expected Body / Assertion                                |
|--------|--------------------------------------------------------|--------|------------------|-----------------|----------------------------------------------------------|
| TC-100 | Register with valid input                              | POST   | `/auth/register` | 201             | Body contains `userId`, `email`; no `password` field     |
| TC-101 | Register with duplicate email                          | POST   | `/auth/register` | 409             | `errorCode = DUPLICATE_EMAIL`                            |
| TC-102 | Register with missing `email` field                    | POST   | `/auth/register` | 400             | `errorCode = VALIDATION_ERROR`; `details` lists `email`  |
| TC-103 | Register with weak password (< 8 chars)               | POST   | `/auth/register` | 400             | `errorCode = VALIDATION_ERROR`                           |
| TC-104 | Login with valid credentials                           | POST   | `/auth/login`    | 200             | `accessToken` non-null; `expiresIn = 3600`               |
| TC-105 | Login with wrong password                              | POST   | `/auth/login`    | 401             | `errorCode = INVALID_CREDENTIALS`                        |
| TC-106 | Login with non-existent email                          | POST   | `/auth/login`    | 401             | `errorCode = INVALID_CREDENTIALS` (same as TC-105)       |

T1.3.5 automated coverage maps the registration cases to `AuthServiceImplTest` for hashing, duplicate detection, email normalization, and response secrecy, plus `AuthControllerTest` for 201 envelope, 409 duplicate email, and 400 validation responses.

T1.3.7 automated coverage maps login cases to `AuthServiceImplTest` for valid credentials, wrong password, and unknown email without token issuance, plus `AuthControllerTest` for 200 token envelope, 401 invalid credentials, and 400 validation responses.

---

## 5.2 Account API Integration Tests

| TC ID  | Test Case                                              | Auth   | Method | Endpoint               | Expected Status | Assertion                                                |
|--------|--------------------------------------------------------|--------|--------|------------------------|-----------------|----------------------------------------------------------|
| TC-110 | Create account with valid currency                     | ✅     | POST   | `/accounts`            | 201             | `balance = "0.00"`, `status = "ACTIVE"`, unique `accountNumber` |
| TC-111 | Create account without auth token                      | ❌     | POST   | `/accounts`            | 401             | `errorCode = UNAUTHORIZED`                               |
| TC-112 | List accounts — returns only caller's accounts         | ✅     | GET    | `/accounts`            | 200             | Array; all items have `userId` matching caller           |
| TC-113 | Get account owned by caller                            | ✅     | GET    | `/accounts/{id}`       | 200             | Full account detail returned                             |
| TC-114 | Get account owned by another user                      | ✅     | GET    | `/accounts/{otherId}`  | 403             | `errorCode = FORBIDDEN`                                  |
| TC-115 | Get non-existent account                               | ✅     | GET    | `/accounts/{randomId}` | 404             | `errorCode = NOT_FOUND`                                  |

---

## 5.3 Transaction API Integration Tests — Deposit / Withdraw

| TC ID  | Test Case                                                    | Method | Endpoint                       | Expected Status | Assertion                                                  |
|--------|--------------------------------------------------------------|--------|--------------------------------|-----------------|------------------------------------------------------------|
| TC-120 | Deposit valid amount                                         | POST   | `/accounts/{id}/deposit`       | 200             | `balanceAfter = balanceBefore + amount`                    |
| TC-121 | Deposit zero amount                                          | POST   | `/accounts/{id}/deposit`       | 400             | `errorCode = VALIDATION_ERROR`; balance unchanged in DB    |
| TC-122 | Deposit to suspended account                                 | POST   | `/accounts/{id}/deposit`       | 422             | `errorCode = ACCOUNT_NOT_ACTIVE`                           |
| TC-123 | Deposit to another user's account                            | POST   | `/accounts/{otherId}/deposit`  | 403             | `errorCode = FORBIDDEN`                                    |
| TC-124 | Withdraw with sufficient balance                             | POST   | `/accounts/{id}/withdraw`      | 200             | `balanceAfter = balanceBefore - amount`                    |
| TC-125 | Withdraw with insufficient balance                           | POST   | `/accounts/{id}/withdraw`      | 422             | `errorCode = INSUFFICIENT_BALANCE`; balance unchanged in DB |
| TC-126 | Withdraw exact balance (boundary)                            | POST   | `/accounts/{id}/withdraw`      | 200             | `balanceAfter = "0.00"`                                    |
| TC-127 | Deposit creates transaction record in DB                     | POST   | `/accounts/{id}/deposit`       | 200             | Transaction record exists with correct type, amounts       |

---

## 5.4 Transfer API Integration Tests

| TC ID  | Test Case                                                        | Expected Status | Assertion                                                                  |
|--------|------------------------------------------------------------------|-----------------|----------------------------------------------------------------------------|
| TC-130 | Transfer valid amount between two active accounts                | 201             | Sender balance decreased; receiver balance increased; both by exact amount |
| TC-131 | Transfer — both debit and credit records created in DB           | 201             | Two transaction records: TRANSFER_DEBIT + TRANSFER_CREDIT                 |
| TC-132 | Transfer — sender's final balance = initialBalance - amount      | 201             | DB query confirms exact arithmetic                                          |
| TC-133 | Transfer — receiver's final balance = initialBalance + amount    | 201             | DB query confirms exact arithmetic                                          |
| TC-134 | Transfer with insufficient balance                               | 422             | `INSUFFICIENT_BALANCE`; both balances unchanged in DB                      |
| TC-135 | Transfer to self (same accountId)                                | 400             | `SELF_TRANSFER_NOT_ALLOWED`                                                |
| TC-136 | Transfer from suspended sender account                           | 422             | `ACCOUNT_NOT_ACTIVE`                                                       |
| TC-137 | Transfer to suspended receiver account                           | 422             | `ACCOUNT_NOT_ACTIVE`                                                       |
| TC-138 | Duplicate transfer — same idempotency key                        | 200             | Response body identical to original; balance not changed second time       |
| TC-139 | Transfer without idempotency key header                          | 400             | `VALIDATION_ERROR` — `X-Idempotency-Key` missing                          |
| TC-140 | Transfer from another user's account                             | 403             | `FORBIDDEN`                                                                |
| TC-141 | Transfer to non-existent receiver account                        | 404             | `NOT_FOUND`                                                                |

---

## 5.5 Transaction History Integration Tests

| TC ID  | Test Case                                                     | Expected Status | Assertion                                              |
|--------|---------------------------------------------------------------|-----------------|--------------------------------------------------------|
| TC-150 | List transactions for own account — returns ledger list envelope | 200             | Array non-empty; no server total counts required       |
| TC-151 | List transactions — optional `page`/`size` does not break list response | 200             | `data` remains an array of ledger entries              |
| TC-152 | List transactions with type filter `DEPOSIT`                  | 200             | All returned items have `type = "DEPOSIT"`             |
| TC-153 | List transactions for another user's account                  | 403             | `FORBIDDEN`                                            |
| TC-154 | Get single transaction by ID — owned by caller                | 200             | Full transaction detail returned                       |
| TC-155 | Get single transaction by ID — not owned by caller            | 403             | `FORBIDDEN`                                            |

---
