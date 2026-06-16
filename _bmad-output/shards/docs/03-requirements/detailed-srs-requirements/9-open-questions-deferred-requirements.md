# 9. Open Questions / Deferred Requirements

## 9.1 Deferred Requirements

| ID   | Requirement                                       | Reason Deferred                                  | Target Phase |
|------|---------------------------------------------------|--------------------------------------------------|--------------|
| DFR-01 | Token refresh endpoint                          | JWT expiry sufficient for demo; auth is not core focus | Phase 2  |
| DFR-02 | Admin panel / backoffice API                    | No admin user stories in Phase 1                  | Phase 2+   |
| DFR-03 | Multi-currency support and FX conversion        | Adds significant domain complexity; not in JD scope | Phase 3  |
| DFR-04 | Rate limiting (per user, per endpoint)          | Nice-to-have for GoTymeX; complex to tune well    | Phase 3    |
| DFR-05 | Transactional outbox pattern for Kafka publish  | Strong bonus; depends on Phase 2 Kafka baseline   | Phase 2    |
| DFR-06 | Redis cache for balance reads                   | Adds consistency complexity; defer until load is proven | Phase 3 |
| DFR-07 | Soft-delete and GDPR data erasure               | Not required for portfolio scope                   | Phase 3    |

## 9.2 Open Questions

| ID   | Question                                                              | Owner       | Target Date | Status  |
|------|-----------------------------------------------------------------------|-------------|-------------|---------|
| OQ-01 | Should account numbers follow a specific format (e.g. country prefix)? | You / Mentor | Before Phase 1 code | Open |
| OQ-02 | Is concurrent multi-account ownership per user needed in Phase 1?    | You         | Before FR-011 impl  | Open    |
| OQ-03 | Which Kafka topic naming convention to use?                           | You         | Phase 2 start       | Open    |
| OQ-04 | What AWS region for Phase 3 deployment?                               | You         | Phase 3 start       | Open    |

---
