# Assumptions

| ID | Assumption |
|---|---|
| A-001 | This is a learning/portfolio banking platform, not a licensed production banking system. |
| A-002 | Phase 1 uses a modular monolith and PostgreSQL. Microservices, Kafka-first orchestration, and cloud deployment are future scope unless implemented later. |
| A-003 | Phase 1 supports `VND` only. Multi-currency remains future roadmap unless explicitly promoted. |
| A-004 | Phase 1 account types are `CHECKING`, `SAVINGS`, and `CURRENT`. |
| A-005 | Transaction history is treated as an immutable ledger for audit and review. |
