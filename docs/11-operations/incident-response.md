# Incident Response

## Incident Categories

| ID | Category | Examples |
|---|---|---|
| INC-001 | Money correctness | Duplicate debit, missing credit, negative balance |
| INC-002 | Security | Unauthorized account access, JWT bypass |
| INC-003 | Availability | Backend or DB unavailable |
| INC-004 | Data migration | Flyway failure, invalid schema state |
| INC-005 | Frontend release | Critical user flow broken |

## First Response

1. Preserve logs, request IDs, and affected account IDs.
2. Stop further releases until severity is understood.
3. Reproduce in a controlled environment.
4. Check ledger rows, account balances, and idempotency log.
5. Patch with a regression test.
6. Update known issues and postmortem notes.

