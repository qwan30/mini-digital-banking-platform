# Permissions Matrix

| Action | Guest | Authenticated Customer | Admin/Back-office | Owner Constraint | Notes |
|---|---:|---:|---:|---:|---|
| Register | Yes | No | No | N/A | Public endpoint |
| Login | Yes | Yes | Yes | N/A | Public endpoint |
| Refresh/session lifecycle | No | Yes | Yes | Own session | Phase 1 target |
| Logout | No | Yes | Yes | Own session | Phase 1 target |
| View own profile | No | Yes | Yes | Own JWT subject | `/users/me` |
| Create account | No | Yes | No | Created for caller | Account type: `CHECKING`, `SAVINGS`, `CURRENT`; currency: `VND` |
| List own accounts | No | Yes | No | Caller only | Customer scope |
| View own account detail | No | Yes | No | Owner only | Foreign account returns forbidden |
| Deposit | No | Yes | No | Owner only | Positive amount required |
| Withdraw | No | Yes | No | Owner only | Sufficient balance required |
| Transfer | No | Yes | No | Sender must own source account | Idempotency key required |
| View own transaction history | No | Yes | No | Account owner only | Immutable ledger list |
| List users | No | No | Yes | N/A | Admin API target |
| List accounts across users | No | No | Yes | N/A | Admin API target |
| Freeze/reactivate/close account | No | No | Yes | N/A | Requires reason and audit log |
| Manually edit balance | No | No | No | N/A | Not allowed; use ledger-backed movements |
| View audit log | No | No | Yes | N/A | Admin API target |

## Role Notes

- Admin/back-office is part of the Phase 1 target framework and must be represented in docs, API contracts, UI wireframes, and tests.
- If implementation is split into a later story, docs must still keep the target permission model stable.
