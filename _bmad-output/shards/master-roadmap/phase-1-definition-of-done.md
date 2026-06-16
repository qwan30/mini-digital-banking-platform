# Phase 1 Definition of Done

- Docs describe the target behavior from business rules through handover.
- Backend modular monolith implements the documented Phase 1 banking flow.
- Account types include `CHECKING`, `SAVINGS`, and `CURRENT`.
- Phase 1 currency behavior is `VND` only; multi-currency remains future roadmap.
- Transaction history is treated as an immutable ledger.
- Admin/back-office has documented API/UI framework and permissions.
- Swagger/OpenAPI is complete enough for review and frontend integration.
- API/UI contract matrix maps each screen to endpoints and states.
- Mocked UI checks and real API behavior are clearly separated.
- Tests and release evidence are recorded after execution.
- CI integration tests are blocking once stable, or explicitly documented as temporary non-blocking.
- Docker Compose smoke test verifies containers, API health, and full business flow.
- Real-stack E2E runs against backend and database.
- Security checklist covers JWT, refresh/session lifecycle, password hashing, ownership, validation, secrets, rate limiting, and audit logs.
