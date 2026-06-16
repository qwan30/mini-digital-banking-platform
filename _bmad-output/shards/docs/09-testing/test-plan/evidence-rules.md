# Evidence Rules

- Test results should be updated after each meaningful execution, not only at final release.
- Mocked frontend tests must be labeled separately from real-stack E2E.
- Release E2E must use real backend and database.
- CI integration tests should fail the build once stable. Temporary non-blocking behavior must be listed in known issues with a removal plan.
- Docker Compose smoke evidence must cover container health, API health, and at least one full business flow.
