# Milestones

| Milestone | Scope | Target Status | Exit Criteria |
|---|---|---|---|
| M0 | Documentation source-of-truth setup | Completed | Master roadmap, decision log, gap roadmap, contract matrices, shard output, and micro execution slices exist |
| M1 | Modular monolith business core | In Progress | Auth, accounts, ledger, deposit, withdraw, transfer, and ownership exist; account type support, full backend start test, and VND-only enforcement remain incomplete |
| M2 | API/UI contract completion | In Progress | Core API docs, OpenAPI, Postman, and frontend clients exist; response shapes and frontend types still diverge |
| M3 | Admin/back-office framework | In Progress | Admin docs, API contracts, UI wireframes, permissions, and state transitions are specified; implementation is absent |
| M4 | Security baseline | In Progress | Password hashing, JWT, ownership, validation, safe errors, and correlation IDs have code/tests; refresh/logout, admin role enforcement, audit log, and rate limiting remain incomplete |
| M5 | Frontend quality | In Progress | Frontend routes, components, and unit tests exist; lint, build, mocked E2E, accessibility, responsive, and real-stack E2E evidence are not green |
| M6 | Docker Compose demo release | In Progress | Compose config is valid; full container health/API/full-flow smoke is not verified |
| M7 | Microservices readiness | Deferred | Monolith stable, tests pass, Docker demo passes, API contract stable, and readiness checklist is green |
| M8 | Kafka roadmap | Deferred | Kafka value, metrics, event model, and outbox plan are documented |
| M9 | VPS/AWS roadmap | Deferred | High-level deploy path, costs, secrets, backup, and rollback are documented without blocking Phase 1 |
