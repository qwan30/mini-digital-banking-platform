# Product Requirements Document

| Field | Value |
|---|---|
| Product | Mini Digital Banking Platform |
| Version | 0.1 |
| Status | In Review |

## Product Goals

| Goal ID | Goal | Success Signal |
|---|---|---|
| PG-001 | Provide a usable customer banking demo | Customer can register, create account, deposit, withdraw, transfer, and inspect history |
| PG-002 | Demonstrate backend correctness | Money movement behavior is covered by unit/integration tests |
| PG-003 | Demonstrate contract-driven frontend integration | Frontend calls the real API shape through typed clients and schemas |
| PG-004 | Keep onboarding short | New developer can understand architecture and run commands from docs |

## Personas

| Persona | Need |
|---|---|
| Customer | Manage accounts and move money safely |
| Backend Reviewer | Inspect transaction correctness, security, and modular boundaries |
| Frontend Reviewer | Verify workflow completeness and API contract alignment |
| Maintainer | Run, test, release, and troubleshoot the system |

## Release Criteria

| ID | Criterion | Status |
|---|---|---|
| RC-001 | Backend build and tests pass locally | In Progress: domain/application/controller pass; full `mvn test -B` fails in `start` |
| RC-002 | Frontend lint, type check, build, and tests pass locally | In Progress: Vitest passes; lint and build fail |
| RC-003 | Docker Compose can start backend, frontend, and database | Blocked: compose config passes; full smoke not verified |
| RC-004 | API docs match current controllers | In Progress: core controllers documented; target-only endpoints remain |
| RC-005 | Test summary records pass/fail/blocked counts | Completed |
| RC-006 | OpenAPI/Swagger is complete enough for Phase 1 frontend and reviewer use | In Progress |
| RC-007 | API/UI contract matrix maps every critical screen to endpoints and states | Completed for docs, not fully aligned to implementation |
| RC-008 | Real-stack E2E runs against backend and database or records an accepted blocker | Planned |
| RC-009 | Docker Compose smoke covers container health, API health, and full business flow | Blocked |
| RC-010 | Security checklist is reviewed and exceptions are documented | In Progress |
| RC-011 | Docs are complete enough for implementation, interview review, and handover | In Progress |

## Open Questions

| ID | Question |
|---|---|
| OQ-P-001 | Should the demo include seeded demo users/accounts for UAT? |
| OQ-P-002 | Should transfer/deposit/withdraw all require idempotency or only transfer? |
| OQ-P-003 | What minimum browser/device set should be supported for frontend release? |
| OQ-P-004 | What exact refresh-token/session lifecycle should Phase 1 implement? |
| OQ-P-005 | What exact login/register rate limit threshold should Phase 1 implement? |
