# Slice 05 - Account API And Ownership Rules

Status: In Progress

Goal: Make account endpoints safe, documented, and testable.

Source docs:
- [API Contract](../../docs/05-api/api-contract.md)
- [Detailed API Contract](../../docs/05-api/detailed-api-contract.md)
- [Permissions Matrix](../../docs/03-requirements/permissions-matrix.md)
- [RTM](../../docs/09-testing/rtm.md)

Execution tasks:
- [ ] Align account creation payload with account type and VND currency rules.
- [x] Confirm account list/detail endpoints reject foreign account access.
- [x] Document account status constraints and allowed actions.
- [x] Update tests for success, validation failure, and ownership failure.

Done evidence:
- Controller behavior, API contract, and UI data dependencies match.
- Current repo gap: backend account API lacks account type support and frontend account types diverge from backend response.
