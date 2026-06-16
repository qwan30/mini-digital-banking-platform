# Slice 15 - Real Backend And Database E2E

Status: Planned

Goal: Ensure E2E tests prove the real stack, not only mocked UI behavior.

Source docs:
- [Test Plan](../../docs/09-testing/test-plan.md)
- [Detailed Test Plan](../../docs/09-testing/detailed-test-plan.md)
- [End-To-End Business Flow](../../docs/07-flows/end-to-end-business-flow.md)
- [Docker Compose Smoke Runbook](../../docs/10-deployment/docker-compose-smoke-runbook.md)

Execution tasks:
- [ ] Define real-stack E2E setup using backend and database.
- [ ] Cover register, login, create account, deposit, withdraw, transfer, and ledger history.
- [ ] Define test data setup and cleanup.
- [ ] Separate mocked E2E from real-stack E2E in docs.

Done evidence:
- Test summary records real backend/database E2E pass/fail/blockers.
- Current repo gap: current Playwright suite is mocked and failing; real-stack E2E is not implemented.
