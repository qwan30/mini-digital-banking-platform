# Slice 02 - Business Domain And Account Lifecycle

Status: In Progress

Goal: Lock the Phase 1 banking domain rules before implementation changes.

Source docs:
- [BRD](../../docs/01-business/brd.md)
- [Business Rules](../../docs/01-business/business-rules.md)
- [Use Cases](../../docs/03-requirements/use-cases.md)
- [Use Case Diagram](../../docs/03-requirements/use-case-diagram.md)
- [State Machine](../../docs/07-flows/state-machine.md)

Execution tasks:
- [ ] Confirm account types are `CHECKING`, `SAVINGS`, and `CURRENT`.
- [ ] Confirm Phase 1 currency behavior is VND-only while future multi-currency remains roadmap.
- [x] Confirm account lifecycle states and transitions are documented for customer and admin actors.
- [ ] Add missing examples for account creation, activation, suspension, closure, and rejection.

Done evidence:
- Business rules and state-machine docs agree.
- Test cases can be written directly from the documented lifecycle.
- Current repo gap: backend does not store account type and does not enforce VND-only schema/code behavior.
- Diagram evidence: use case, activity, and state machine diagrams cover customer and target admin lifecycle.
