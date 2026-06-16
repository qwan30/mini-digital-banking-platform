# Slice 06 - Deposit And Withdraw Flow

Status: In Progress

Goal: Make basic money movement reliable before transfer complexity.

Source docs:
- [API Contract](../../docs/05-api/api-contract.md)
- [Business Rules](../../docs/01-business/business-rules.md)
- [Detailed Test Plan](../../docs/09-testing/detailed-test-plan.md)
- [Wireframe Spec](../../docs/08-ui-ux/wireframe-spec.md)

Execution tasks:
- [x] Confirm deposit and withdraw request/response shapes.
- [ ] Decide whether deposit and withdraw require idempotency keys in Phase 1.
- [x] Confirm validation for positive amount, active account, and sufficient funds.
- [ ] Align UI forms, API docs, and test cases.

Done evidence:
- Deposit and withdraw pass backend tests and are represented in UI/API docs.
- Current repo evidence: backend service/controller tests exist; frontend lint/build/E2E gates are not green.
