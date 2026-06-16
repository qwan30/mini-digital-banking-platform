# Slice 03 - Ledger And Money Invariants

Status: In Progress

Goal: Make transaction history an immutable ledger with clear balance invariants.

Source docs:
- [Business Rules](../../docs/01-business/business-rules.md)
- [End-To-End Business Flow](../../docs/07-flows/end-to-end-business-flow.md)
- [Sequence Diagrams](../../docs/07-flows/sequence-diagrams.md)
- [Activity Diagrams](../../docs/07-flows/activity-diagrams.md)
- [DB Schema](../../docs/06-database/db-schema.md)
- [Detailed Test Plan](../../docs/09-testing/detailed-test-plan.md)

Execution tasks:
- [x] Document ledger entries for deposit, withdraw, transfer debit, and transfer credit.
- [x] Confirm balances are derived from controlled money movement only.
- [x] Prohibit manual balance edits in docs and admin scope.
- [x] Add test expectations for insufficient funds, failed transfer, replay, and concurrency.

Done evidence:
- Ledger rules, database schema, API contract, and tests describe the same behavior.
- Current repo evidence: `transactions` ledger migration and backend domain/application/controller tests exist; full backend gate remains red in `start`.
- Diagram evidence: domain class, ERD, sequence, and activity diagrams cover ledger and money movement.
