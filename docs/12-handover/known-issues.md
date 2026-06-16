# Known Issues

| Issue ID | Issue | Impact | Status | Suggested Next Step |
|---|---|---|---|---|
| KI-001 | Test summary counts are refreshed from live repo evidence | Release confidence has current evidence | Completed | Continue updating `09-testing/test-summary-report.md` after every verification run |
| KI-002 | Backend CI integration test step uses `|| true` | Integration failures may not fail CI | Completed | CI now runs blocking backend `mvn verify`; confirm hosted GitHub Actions on next push/PR |
| KI-003 | Production environment and secret management are not defined | Cannot claim production readiness | Open | Define hosting, secret store, backup, monitoring, and rollback process |
| KI-004 | Admin/back-office UI and audit read access are not complete | Backend admin framework exists; frontend/admin audit operations remain future scope | Open | Implement frontend admin screens and an audit-log read endpoint after API contract expansion |
| KI-005 | Accessibility checklist is not yet verified | UI release risk | Completed | Playwright accessibility checks pass; add manual audit only if release policy requires it |
| KI-006 | Refresh-token/session lifecycle is not finalized | Phase 1 security target is incomplete | Completed | Rotating DB-backed refresh/logout lifecycle is implemented and tested |
| KI-007 | Dedicated audit log table is target design but not yet verified | Auditability is incomplete | Completed | Audit domain/service/repository, Flyway V7, and audit write points are implemented and tested |
| KI-008 | Former full-backend start-module test failure | Full backend gate was not green | Completed | Full backend `mvn verify -q` passed on 2026-05-25 with 224 tests |
| KI-009 | Former frontend lint failure | Frontend CI/build readiness was blocked | Completed | `npm.cmd run lint` passed on 2026-05-25 |
| KI-010 | Former frontend production build TypeScript failure | Docker frontend image and production demo readiness were blocked | Completed | `npm.cmd run build` and Docker frontend build passed on 2026-05-25 |
| KI-011 | Former mocked Playwright E2E failure | UI business-flow confidence was blocked | Completed | `npm.cmd run test:e2e` passed 9 mocked Chromium tests on 2026-05-25 |
| KI-012 | Frontend API types diverge from backend API envelopes | API/UI contract implementation is inconsistent | Completed | Frontend clients/types align with backend envelopes and contract tests pass |
