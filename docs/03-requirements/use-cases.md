# Use Cases

See the actor/system-boundary diagram in [use-case-diagram.md](use-case-diagram.md).

| UC ID | Name | Primary Actor | Preconditions | Main Success Outcome |
|---|---|---|---|---|
| UC-001 | Register account | Guest | Email is not already used | User record is created |
| UC-002 | Login | Customer | User exists and credentials are valid | JWT token is returned |
| UC-003 | Create bank account | Customer | Authenticated | Active account with zero balance is created |
| UC-004 | Deposit funds | Customer | Owns active account | Balance increases and ledger row is recorded |
| UC-005 | Withdraw funds | Customer | Owns active account and has sufficient balance | Balance decreases and ledger row is recorded |
| UC-006 | Transfer funds | Customer | Owns active source account; idempotency key supplied | Source debit and destination credit are recorded exactly once |
| UC-007 | View transaction history | Customer | Owns the account | Filtered transaction list is returned |
| UC-008 | View own profile | Customer | Authenticated | Own profile is returned |
| UC-009 | Review users and accounts | Admin | Authenticated with admin role | User/account list is returned |
| UC-010 | Change account status | Admin | Authenticated with admin role and reason supplied | Account status changes and audit row is recorded |
| UC-011 | View audit log | Admin | Authenticated with admin role | Audit-significant actions are visible |
| UC-012 | Run local demo flow | Reviewer | Docker Compose stack is available | Reviewer can complete the documented business flow |
