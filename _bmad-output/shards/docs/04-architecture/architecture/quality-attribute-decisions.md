# Quality Attribute Decisions

| ID | Decision | Reason |
|---|---|---|
| ADR-001 | Use modular monolith for Phase 1 | Keeps deployment simple while preserving module boundaries |
| ADR-002 | Use PostgreSQL and Flyway | Provides transactional correctness and repeatable schema evolution |
| ADR-003 | Use `BigDecimal` and `DECIMAL(19,4)` for money | Avoids floating point rounding errors |
| ADR-004 | Use pessimistic locking for balance mutation paths | Reduces race-condition risk in transfers and withdrawals |
| ADR-005 | Use idempotency log for transfers | Protects clients from duplicate retry execution |
| ADR-006 | Use standard API envelopes | Simplifies frontend and QA expectations |
