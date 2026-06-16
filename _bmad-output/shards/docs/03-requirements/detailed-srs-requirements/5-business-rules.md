# 5. Business Rules

| Rule ID | Rule                                                                                       | Applies To       | Exception                                        |
|---------|--------------------------------------------------------------------------------------------|------------------|--------------------------------------------------|
| BR-001  | A user must be authenticated to perform any account or transaction operation               | All modules      | Registration and Login endpoints are public       |
| BR-002  | A user may only access or transact on accounts they own                                    | Account, Txn     | None                                             |
| BR-003  | Account balance must never go below zero                                                   | Withdraw, Transfer | None                                            |
| BR-004  | Monetary amounts must be positive and have at most 2 decimal places                        | Deposit, Withdraw, Transfer | None                                  |
| BR-005  | A transfer between accounts requires both accounts to be ACTIVE                            | Transfer         | None                                             |
| BR-006  | An account cannot transfer money to itself                                                 | Transfer         | None                                             |
| BR-007  | Duplicate transfer requests with the same `idempotencyKey` within 24h return original result | Transfer      | If 24h has elapsed, treated as new request       |
| BR-008  | Transaction records are append-only; no modification after creation                       | Transaction      | None                                             |
| BR-009  | System-assigned account numbers must be unique across all users                            | Account creation | None                                             |
| BR-010  | JWT tokens expire in 3600 seconds; expired tokens are rejected                            | Auth             | Token refresh endpoint (Phase 2)                 |

---
