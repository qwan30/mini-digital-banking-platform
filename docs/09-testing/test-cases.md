# Test Cases

| Test Case ID | Scenario ID | Title | Preconditions | Expected Result | Priority | Type | Status |
|---|---|---|---|---|---|---|---|
| TC-001 | TS-001 | Register unique user | API running | User is created, password hash is not exposed | Must | API | Passed |
| TC-002 | TS-001 | Reject duplicate email | Existing user | `DUPLICATE_EMAIL` | Must | API | Passed |
| TC-003 | TS-002 | Login valid credentials | Registered user | JWT token returned | Must | API | Passed |
| TC-004 | TS-002 | Reject invalid login | Registered user | `INVALID_CREDENTIALS` | Must | API | Passed |
| TC-005 | TS-003 | Create account | Authenticated user | Active zero-balance account created | Must | API | Passed |
| TC-006 | TS-003 | Reject foreign account read | Two users/accounts | `FORBIDDEN` | Must | API | Passed |
| TC-007 | TS-004 | Deposit positive amount | Owned active account | Balance increases and ledger row created | Must | API/Integration | Passed |
| TC-008 | TS-005 | Withdraw positive amount | Owned account with funds | Balance decreases and ledger row created | Must | API/Integration | Passed |
| TC-009 | TS-005 | Reject insufficient funds | Owned account low balance | `INSUFFICIENT_BALANCE` | Must | API/Integration | Passed |
| TC-010 | TS-006 | Transfer between accounts | Source has funds, idempotency key provided | Debit and credit rows created | Must | Integration/E2E | Passed |
| TC-011 | TS-006 | Replay same transfer key | Same payload and idempotency key | No duplicate debit | Must | Integration/E2E | Passed |
| TC-012 | TS-006 | Reject self-transfer | Same source/destination | `SELF_TRANSFER_NOT_ALLOWED` | Must | API | Passed |
| TC-013 | TS-007 | View transaction history | Owned account with ledger rows | Filtered list returned | Must | API/E2E | Passed |
| TC-014 | TS-008 | Frontend transfer form validation | Frontend running | Invalid amount blocks submit | Should | Frontend | Passed |
| TC-015 | TS-009 | Docker Compose smoke | Docker available | Frontend, backend, DB become reachable | Should | Smoke | Passed |
