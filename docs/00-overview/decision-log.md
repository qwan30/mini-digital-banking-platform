# Decision Log

| Field | Value |
|---|---|
| Project | Mini Digital Banking Platform |
| Status | Active |
| Last updated | 2026-05-22 |

## Decisions

| ID | Decision | Rationale | Impact |
|---|---|---|---|
| DEC-001 | The project is an interview demo and local learning project, not a public production banking release. | The primary goal is to demonstrate banking business flow and engineering skill. | Docs must avoid production-readiness claims for Phase 1. |
| DEC-002 | Documentation should remain A-Z and include roadmap topics such as microservices, Kafka, VPS, AWS, operations, and higher security maturity. | The docs should explain the complete growth path from current monolith to advanced architecture. | Roadmap content stays, but it must be labeled by milestone. |
| DEC-003 | Execution must first harden the modular monolith before microservices work begins. | The monolith needs reliable business flow, tests, contracts, and Docker Compose evidence before service splitting. | Phase 1 release gates focus on modular monolith quality. |
| DEC-004 | Docker Compose is the first release target. VPS and AWS are later milestones. | The first review path should be local, repeatable, and low-friction. | Docker Compose smoke evidence is required before higher deployment work. |
| DEC-005 | Admin/back-office belongs in the Phase 1 framework, but should remain bounded. | Account/user management is important business context, but full operations tooling can be staged. | Requirements, permissions, state transitions, and future stories must include admin scope. |
| DEC-006 | Frontend quality includes accessibility, responsive behavior, and E2E business-flow evidence. | A banking demo should be usable and verifiable, not only visually present. | UI/UX docs and test summary need evidence for all three areas. |
| DEC-007 | Security target is stable demo-grade security, not full production banking security. | The project should be credible and safe for interview/local use without overclaiming. | JWT, password hashing, ownership checks, validation, env secrets, correlation IDs, and clear deferred production controls are required. |
| DEC-008 | Docs are the project source of truth and code should conform to docs. | The docs should guide implementation, review, interview explanation, and handover. | Docs must describe target behavior clearly, even when implementation is still pending. |
| DEC-009 | The primary documentation audience is all stakeholders: product, developer, reviewer, maintainer, and handover reader. | The project needs an A-Z path from business context to implementation and release evidence. | Docs need navigation, detail, traceability, and status markers. |
| DEC-010 | Phase 1 account types are `CHECKING`, `SAVINGS`, and `CURRENT`; Phase 1 currency is `VND` only. | Banking business flow should be realistic without introducing FX complexity early. | Multi-currency remains roadmap; account type behavior must be specified. |
| DEC-011 | Transaction history is an immutable ledger, not a casual activity feed. | Banking correctness depends on append-only financial records and auditability. | Transaction docs, database docs, tests, and UI labels must treat history as ledger evidence. |
| DEC-012 | Phase 1 admin/back-office scope includes docs, API contract, and UI/wireframe specification. | Operational account/user management should be planned from the start. | Admin implementation can be staged, but docs must be concrete and API/UI-aligned. |
| DEC-013 | Demo data or a guided demo setup path is required for reviewer speed. | Interview/review flows should be runnable without guessing setup data. | Seed strategy or Postman/manual setup must be documented. |
| DEC-014 | Notification/Kafka is roadmap only for Phase 1. | Phase 1 should focus on monolith correctness first. | Notification docs remain as future microservices/Kafka work. |
| DEC-015 | Swagger/OpenAPI should be complete in Phase 1. | API review and frontend alignment need executable contract documentation. | OpenAPI cannot remain summary-only for final Phase 1 docs. |
| DEC-016 | Phase 1 transaction history API returns a list envelope without pagination metadata unless the contract is later changed. | The current preferred API shape is a straightforward list of transactions. | UI specs must not require server total counts in Phase 1. |
| DEC-017 | Docs and tests must distinguish mock data from real API behavior. | Mocked UI checks are useful but cannot replace real backend/database evidence. | UI/E2E docs must label mocked, simulated, and real-stack paths. |
| DEC-018 | CI integration tests should fail the build when the suite is stable. | Release readiness should not hide broken integration behavior. | Non-blocking integration tests are temporary only and must be documented if still present. |
| DEC-019 | Docker Compose smoke testing must cover container health, API health, and a full business flow. | A demo is not ready if only containers start. | Smoke docs must include register/login/account/money movement verification. |
| DEC-020 | E2E release evidence must run against a real backend and database. | Mock-only E2E does not prove banking integration. | Real-stack Playwright or equivalent E2E becomes part of Phase 1 readiness. |
| DEC-021 | Refresh token or session management belongs in Phase 1 security scope. | Demo-grade security should still cover practical auth lifecycle behavior. | Security requirements and API docs must include the chosen session lifecycle. |
| DEC-022 | Audit logging requires a dedicated table in the target design. | Banking actions should be auditable beyond application logs. | Database, requirements, and operations docs must include audit log scope. |
| DEC-023 | A dedicated security checklist is required. | Security review should be explicit during interview and handover. | Add a checklist covering auth, authorization, secrets, validation, audit, and known non-goals. |
| DEC-024 | Microservices work can begin only after tests pass, Docker demo passes, API contract is stable, and the monolith operates reliably. | Service splitting before core stability would create distributed complexity too early. | Add a microservices readiness checklist. |
| DEC-025 | Kafka roadmap should explain concrete value and measurable improvement targets. | Kafka should not be included only as technology decoration. | Kafka roadmap must describe what improves, how it is measured, and what tradeoffs appear. |
| DEC-026 | VPS/AWS docs should stay high-level roadmap, not detailed Phase 1 deploy scripts. | The first target is Docker Compose, not public hosting. | Cloud docs should be clearly marked as future direction. |

## Open Decisions

| ID | Question | Default Direction | Needed Before |
|---|---|---|---|
| ODEC-001 | Should deposit and withdraw require `X-Idempotency-Key`, or only transfer? | Keep transfer mandatory now; evaluate all money-movement mutations during API hardening. | API/UI contract hardening |
| ODEC-002 | What exact rate limit policy should Phase 1 use for login/register? | Include rate-limit requirement; choose threshold during security implementation. | Security implementation |
| ODEC-003 | What exact refresh-token/session model should be used? | Include Phase 1 session management; choose cookie/header/storage strategy during API design. | Security implementation |

## References

- [gap-remediation-roadmap.md](gap-remediation-roadmap.md)
- [../02-product/prd.md](../02-product/prd.md)
- [../03-requirements/srs.md](../03-requirements/srs.md)
- [../04-architecture/architecture.md](../04-architecture/architecture.md)
- [../09-testing/test-summary-report.md](../09-testing/test-summary-report.md)
- [../12-handover/known-issues.md](../12-handover/known-issues.md)
