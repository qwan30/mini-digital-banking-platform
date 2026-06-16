# Non-Functional Requirements

| NFR ID | Category | Requirement | Target | Evidence |
|---|---|---|---|---|
| NFR-001 | Correctness | Balance mutation operations must be atomic. | No partial transfer state | Transaction service and integration tests |
| NFR-002 | Correctness | Monetary values must avoid floating point precision. | Use decimal types only | `BigDecimal`, `DECIMAL(19,4)` |
| NFR-003 | Security | Protected API endpoints require JWT authentication. | 100% protected except register/login | Spring Security filter chain |
| NFR-004 | Security | Users must only access their own accounts and transactions. | Enforced server-side | Service ownership checks |
| NFR-005 | Observability | Requests should be traceable by request/correlation IDs. | Correlation ID in logs/metadata | `CorrelationIdFilter`, `ApiMeta` |
| NFR-006 | Deployability | Local runtime should start with Docker Compose. | One command for stack | `docker-compose.yml` |
| NFR-007 | Maintainability | Domain logic should stay framework-independent. | No JPA/Spring in domain model | `app/backend/domain` |
| NFR-008 | Testability | Business logic should be testable without a running DB. | Unit tests for services/domain | `src/test/java` |
| NFR-009 | Handover | Documentation must be complete enough for implementation, review, interview explanation, and handover. | Master roadmap plus traceable docs | `00-overview/master-roadmap.md` |
| NFR-010 | Accessibility | Critical frontend flows must have labels, keyboard path, focus order, validation messaging, and contrast reviewed. | Checklist evidence recorded | `08-ui-ux/accessibility.md` |
| NFR-011 | Responsiveness | Critical frontend flows must work on desktop and mobile viewport sizes. | Viewport evidence recorded | UI/UX test evidence |
| NFR-012 | Security | Demo-grade security must include password hashing, JWT, refresh/session lifecycle, ownership checks, validation, secrets handling, rate-limit plan, and audit logs. | Security checklist green or exceptions accepted | `04-architecture/security-architecture.md` |
| NFR-013 | Observability | Audit-significant actions must be queryable separately from application logs. | Dedicated audit log design | Database/audit docs |
| NFR-014 | CI Reliability | Stable integration test failures must fail CI. | No hidden critical failures | `.github/workflows/ci.yml` |

## Open Questions

| ID | Question |
|---|---|
| OQ-NFR-001 | What exact latency target should be used for local and demo environments? |
| OQ-NFR-002 | What exact login/register rate limit threshold should Phase 1 enforce? |
| OQ-NFR-003 | What exact refresh-token/session storage model should Phase 1 use? |
