# Release Criteria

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
