# Story Backlog

This harness backlog routes active work to the existing project roadmap and
status docs. Do not duplicate every roadmap item here; create detailed story
packets only when a slice is selected for implementation.

## Source Backlogs

| Source | Purpose |
| --- | --- |
| `../00-overview/master-roadmap.md` | Main implementation and handover roadmap |
| `../00-overview/current-implementation-status.md` | Live implemented, incomplete, and failing areas |
| `../00-overview/gap-remediation-roadmap.md` | Gap remediation plan and milestones |
| `../09-testing/test-plan.md` | Validation strategy |
| `../TEST_MATRIX.md` | Behavior-to-proof summary |

## Candidate Epics

| Epic | Description | Status |
| --- | --- | --- |
| Backend full test gate | Fix the `start` module context load failure and restore `mvn test -B`. | in_progress |
| Account type contract | Add account type support across domain, DTOs, schema, API, tests, and frontend contract. | in_progress |
| Auth session lifecycle | Implement refresh/logout/session storage and update security docs/tests. | in_progress |
| API/UI contract alignment | Align frontend clients/types with backend envelopes or deliberately update backend contracts. | in_progress |
| Frontend quality gates | Fix lint, production build, mocked E2E, and later real-stack E2E. | in_progress |
| Admin and audit baseline | Implement admin endpoints/UI framework and dedicated audit log persistence. | planned |
| Docker Compose smoke | Run full stack health/API/business-flow smoke after build/test blockers are resolved. | in_progress |

## Story Packet Rule

When one candidate epic is selected, create a focused story file from
`../templates/story.md` and record validation evidence in `../TEST_MATRIX.md`.
