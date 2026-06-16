# Slice 07 - Transfer And Idempotency

Status: In Progress

Goal: Make transfer safe, replay-resistant, and ledger-consistent.

Source docs:
- [API Contract](../../docs/05-api/api-contract.md)
- [Business Rules](../../docs/01-business/business-rules.md)
- [End-To-End Business Flow](../../docs/07-flows/end-to-end-business-flow.md)
- [Detailed Test Plan](../../docs/09-testing/detailed-test-plan.md)

Execution tasks:
- [x] Keep transfer idempotency mandatory.
- [x] Document same-key same-payload replay behavior.
- [ ] Document same-key different-payload conflict behavior.
- [x] Verify debit and credit ledger entries are atomic.

Done evidence:
- Transfer tests cover success, insufficient funds, ownership, replay, conflict, and self-transfer.
- Current repo gap: duplicate-key replay exists; same-key different-payload conflict behavior is not implemented.
