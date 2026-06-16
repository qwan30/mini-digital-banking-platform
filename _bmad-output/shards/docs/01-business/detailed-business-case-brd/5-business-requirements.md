# 5. Business Requirements

| BR ID  | Business Requirement                                                                              | Priority | Acceptance / Measure                                                             | Owner       |
|--------|---------------------------------------------------------------------------------------------------|----------|----------------------------------------------------------------------------------|-------------|
| BR-001 | The system must allow a user to register and authenticate securely                               | Must     | JWT issued on login; password hashed; no plaintext ever stored or returned        | [Author Name] |
| BR-002 | The system must allow a user to hold one or more named accounts with a tracked balance           | Must     | Account created with balance=0; balance updates correctly after each transaction  | [Author Name] |
| BR-003 | The system must allow a user to deposit money into their own account                             | Must     | Balance increases by exact deposit amount; transaction record persisted           | [Author Name] |
| BR-004 | The system must allow a user to withdraw money, and reject the request if balance is insufficient | Must     | Successful withdraw decreases balance; insufficient balance returns error; no negative balance possible | [Author Name] |
| BR-005 | The system must allow a user to transfer money to another user atomically                        | Must     | Both balances update or neither does; no partial state on any failure             | [Author Name] |
| BR-006 | The system must prevent duplicate transfer requests from charging the sender twice               | Must     | Same idempotency key within 24h returns original response; balance unchanged      | [Author Name] |
| BR-007 | The system must maintain a complete, immutable transaction history per account                   | Must     | Transaction records are append-only; no delete/update on transaction table        | [Author Name] |
| BR-008 | The system must notify relevant parties when a transfer completes                                | Should   | Kafka event published on transfer success; notification-service logs receipt      | [Author Name] |
| BR-009 | The system must continue processing transfers even if the notification subsystem is unavailable  | Should   | Transfer API returns 201 when Kafka broker is down; no error surfaced to caller   | [Author Name] |
| BR-010 | The system must be fully deployable via a single command locally and via CI on every code push   | Must     | `docker compose up` starts all services; GitHub Actions runs on every PR         | [Author Name] |
| BR-011 | The system must produce traceable, structured logs for every API request                         | Must     | Every request has correlationId in log; structured JSON format                    | [Author Name] |
| BR-012 | The system must expose a health check endpoint for monitoring                                    | Must     | `GET /actuator/health` returns 200 with `{"status":"UP"}` when healthy            | [Author Name] |
| BR-013 | All API errors must follow a consistent, human-readable response format                          | Must     | Every 4xx/5xx includes: errorCode, message, details; no raw stack traces exposed | [Author Name] |
| BR-014 | The system must enforce that only the account owner can access or transact on their account      | Must     | Requests by non-owners return 403 FORBIDDEN                                       | [Author Name] |
| BR-015 | The codebase must have automated test coverage ≥ 80% on the service layer                       | Must     | JaCoCo report in CI shows ≥ 80%; build fails if gate not met                     | [Author Name] |

---
