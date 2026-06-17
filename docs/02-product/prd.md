# Product Requirements Document

| Field | Value |
| --- | --- |
| Product | Mini Digital Banking Platform |
| Version | 0.1 |
| Status | In Review |
| Last updated | 2026-06-16 |

## Product Goals

| Goal ID | Goal | Success Signal |
| --- | --- | --- |
| PG-001 | Provide a usable customer banking demo | Customer can register, create account, deposit, withdraw, transfer, and inspect history |
| PG-002 | Demonstrate backend correctness | Money movement behavior is covered by unit/integration tests |
| PG-003 | Demonstrate contract-driven frontend integration | Frontend calls the implemented customer API shape through typed clients and schemas |
| PG-004 | Keep onboarding short | New developer can understand architecture and run commands from docs |
| PG-005 | Show handover-ready evidence discipline | Test matrix, current status, and reference metrics separate source shape from dated validation |

## Personas

| Persona | Need |
| --- | --- |
| Customer | Manage accounts and move money safely |
| Backend Reviewer | Inspect transaction correctness, security, and modular boundaries |
| Frontend Reviewer | Verify workflow completeness and API contract alignment |
| Maintainer | Run, test, release, and troubleshoot the system |
| Admin Reviewer | Inspect backend admin status controls and planned back-office gaps |

## Release Criteria

| ID | Criterion | Status |
| --- | --- | --- |
| RC-001 | Backend build and tests pass locally | Verified-local: `mvn verify -q` passed on 2026-05-25 with 224 tests, 0 failures, 0 errors |
| RC-002 | Frontend lint, type check, build, and tests pass locally | Verified-local: lint, TypeScript, Vitest, and build passed on 2026-05-25 |
| RC-003 | Docker Compose can start backend, frontend, and database | Verified-local: Compose stack and smoke script passed on 2026-05-25 |
| RC-004 | API docs match current controllers | Verified-local: OpenAPI contract test and static API artifacts cover implemented auth/account/transaction/transfer/admin endpoints |
| RC-005 | Test summary records pass/fail/blocked counts | Completed |
| RC-006 | OpenAPI/Swagger is complete enough for Phase 1 frontend and reviewer use | Verified for implemented Phase 1 backend/frontend contract |
| RC-007 | API/UI contract matrix maps every critical screen to endpoints and states | Completed with implemented customer routes separated from planned admin routes |
| RC-008 | Real-stack E2E runs against backend and database or records an accepted blocker | Verified-local: real-stack Playwright passed on 2026-05-25 |
| RC-009 | Docker Compose smoke covers container health, API health, and full business flow | Verified-local: Docker smoke passed on 2026-05-25 |
| RC-010 | Security checklist is reviewed and exceptions are documented | In Progress: core auth/session/ownership/admin/audit controls exist; rate limiting remains incomplete |
| RC-011 | Docs are complete enough for implementation, interview review, and handover | In Progress: current docs and reference evidence are aligned to source; hosted CI evidence remains unobserved |

## Current Product Boundaries

| Area | Current stance |
| --- | --- |
| Customer banking workflow | Implemented and locally verified through backend/frontend/Docker evidence dated 2026-05-25 |
| Admin/back-office | Backend user/account/status framework exists; frontend admin routes and audit-log read API remain planned |
| Auditability | Dedicated audit writes exist for auth/session, money movement, and admin account status actions |
| Currency | VND-only domain/API behavior exists; database-level currency check remains optional hardening |
| Hosted CI | Workflow files exist; hosted GitHub Actions run status is not claimed from this workspace |

## Open Questions

| ID | Question |
| --- | --- |
| OQ-P-001 | Should the demo include seeded demo users/accounts for UAT? |
| OQ-P-002 | Should transfer/deposit/withdraw all require idempotency or only transfer? |
| OQ-P-003 | What minimum browser/device set should be supported for frontend release? |
| OQ-P-004 | Should frontend refresh/logout client coverage be added before admin UI work? |
| OQ-P-005 | What exact login/register rate limit threshold should Phase 1 implement? |
| OQ-P-006 | Should VND-only behavior be hardened with a database check constraint? |
