# Business Rules

| Field | Value |
|---|---|
| Project | Mini Digital Banking Platform |
| Status | In Review |

## Rules

| Rule ID | Rule | Related Requirement | Testable Outcome |
|---|---|---|---|
| BRULE-001 | A protected endpoint requires a valid JWT bearer token | FR-001, FR-002 | Missing or invalid token returns `401` |
| BRULE-002 | A user can access only accounts owned by that user | FR-006, FR-007 | Cross-user account access returns `403` |
| BRULE-003 | Account balance must never be negative | FR-009, FR-010, FR-011 | Withdrawal/transfer beyond balance returns `INSUFFICIENT_BALANCE` |
| BRULE-004 | Money amounts must be positive and represented with decimal precision, not floating point | NFR-002 | Invalid amount returns validation error |
| BRULE-005 | Transfer from an account to itself is not allowed | FR-011 | Self-transfer returns `SELF_TRANSFER_NOT_ALLOWED` |
| BRULE-006 | Transfer retries with the same `X-Idempotency-Key` must not double debit | FR-012 | Repeated request replays the original result or returns key reuse conflict |
| BRULE-007 | Each successful transfer creates linked debit and credit ledger entries | FR-011, FR-013 | Both entries share a correlation group ID |
| BRULE-008 | Transaction history is scoped to the authenticated owner | FR-013 | Unauthorized history request is rejected |
| BRULE-009 | Account statuses are restricted to `ACTIVE`, `FROZEN`, and `CLOSED` | FR-004, FR-024 | Database and domain reject invalid status |
| BRULE-010 | User statuses are restricted to `ACTIVE` and `SUSPENDED` | FR-001, FR-024 | Database and domain reject invalid status |
| BRULE-011 | Phase 1 account types are `CHECKING`, `SAVINGS`, and `CURRENT` | FR-004 | Account creation accepts only supported types |
| BRULE-012 | Phase 1 currency is `VND`; multi-currency is future roadmap | FR-004, NFR-002 | Account and money movement APIs reject unsupported currencies |
| BRULE-013 | Transaction history is an immutable ledger | FR-013, FR-026 | Existing ledger records are not updated or deleted through business flows |
| BRULE-014 | Admin/back-office actions require admin authority | FR-024, FR-025 | Customer JWT cannot perform admin-only actions |
| BRULE-015 | Admin users cannot manually edit account balances | FR-024, FR-026 | Balance changes require ledger-backed money movement |
| BRULE-016 | Audit-significant actions must be written to a dedicated audit log | FR-026 | Auth, account state, admin, and money movement actions produce audit records |

## Account Lifecycle

| State | Meaning | Allowed Customer Actions | Admin Actions |
|---|---|---|---|
| `ACTIVE` | Account can receive and send money | Deposit, withdraw, transfer, view history | Freeze or close according to rules |
| `FROZEN` | Account is restricted for risk/support reasons | View details and history only | Reactivate or close |
| `CLOSED` | Account is no longer usable | View historical records only | No mutation except approved audit annotation |

## Ledger Rules

- Ledger entries are append-only.
- Deposit creates one credit ledger entry.
- Withdraw creates one debit ledger entry.
- Transfer creates one debit entry for the source account and one credit entry for the destination account.
- Ledger entries must retain correlation metadata so linked transfer entries can be reviewed together.
- Reversal/refund behavior is not a Phase 1 mutation shortcut. If added later, it must be modeled as compensating ledger entries, not edits to existing rows.

## Review Notes

- Rule IDs intentionally differ from business requirement IDs so rules can be referenced by multiple requirements and tests.
- Banking compliance rules are marked out of scope until this project has a real regulatory target.
- Phase 1 security and auditability should be strong enough for interview/demo review, but not represented as licensed production banking compliance.
