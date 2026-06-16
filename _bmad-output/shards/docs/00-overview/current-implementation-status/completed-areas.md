# Completed Areas

| Area | Current State | Evidence |
|---|---|---|
| Documentation control | Structured docs, master roadmap, decision log, shard output, and micro execution slices exist. | `docs/`, `_bmad-output/shards/`, `_bmad-output/execution-slices/`; relative link check passes. |
| Diagram coverage | Mermaid diagrams exist for use cases, domain classes, ERD, state machines, sequences, activities, user flow, and architecture flow. | [diagram-index.md](diagram-index.md) |
| Backend modular monolith shape | Backend is split into `domain`, `application`, `infrastructure`, `controller`, and `start` Maven modules. | `app/backend/pom.xml` module list. |
| Auth basics | Register/login endpoints exist; passwords are BCrypt hashed; JWT access tokens are issued. | `AuthController`, `AuthServiceImpl`, `SecurityConfig`, auth tests. |
| Customer account basics | Create/list/detail account endpoints exist and enforce owner access on detail. | `AccountController`, `AccountServiceImpl`, account controller/application tests. |
| Money movement basics | Deposit, withdraw, and transfer services exist with positive-amount validation and balance checks. | `TransactionServiceImpl`, `TransferServiceImpl`, transaction/transfer tests. |
| Immutable ledger implementation | `transactions` table and domain model store append-only ledger entries with before/after balances. | `V3__create_transactions.sql`, `Transaction` domain model. |
| Transfer idempotency | `POST /transactions/transfer` requires `X-Idempotency-Key`; successful transfer responses are replayed for duplicate keys. | `TransferController`, `TransferServiceImpl`, `V4__create_idempotency_log.sql`, transfer tests. |
| Backend core test modules | Domain, application, and controller test modules pass together. | `mvn test -B -pl domain,application,controller`: 128 tests passed. |
| Frontend unit tests | Vitest unit/component tests pass. | `npm test -- --run`: 8 files, 59 tests passed. |
| Docker Compose syntax | Compose file is syntactically valid. | `docker compose config --quiet` exits 0 with obsolete `version` warning. |
