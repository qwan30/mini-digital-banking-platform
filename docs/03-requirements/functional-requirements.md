# Functional Requirements

| FR ID | Feature | Requirement | Priority | Evidence |
|---|---|---|---|---|
| FR-001 | F-001 | The system shall register a user with email, password, and profile data. | Must | `POST /api/v1/auth/register` |
| FR-002 | F-002 | The system shall authenticate a user and return a JWT token. | Must | `POST /api/v1/auth/login` |
| FR-003 | F-003 | The system shall return the authenticated user's profile. | Must | `GET /api/v1/users/me` |
| FR-004 | F-004 | The system shall create an account for the authenticated user. | Must | `POST /api/v1/accounts` |
| FR-005 | F-005 | The system shall list accounts owned by the authenticated user. | Must | `GET /api/v1/accounts` |
| FR-006 | F-006 | The system shall return details for one owned account. | Must | `GET /api/v1/accounts/{id}` |
| FR-007 | F-006 | The system shall reject access to accounts not owned by the caller. | Must | Account service ownership checks |
| FR-008 | F-007 | The system shall deposit a positive amount into an owned account. | Must | `POST /api/v1/accounts/{id}/deposit` |
| FR-009 | F-008 | The system shall withdraw a positive amount from an owned account if funds are sufficient. | Must | `POST /api/v1/accounts/{id}/withdraw` |
| FR-010 | F-008 | The system shall reject withdrawals that would make balance negative. | Must | `INSUFFICIENT_BALANCE` |
| FR-011 | F-009 | The system shall transfer a positive amount from one account to another. | Must | `POST /api/v1/transactions/transfer` |
| FR-012 | F-009 | The system shall require and enforce `X-Idempotency-Key` for transfers. | Must | `TransferController.transfer` |
| FR-013 | F-010 | The system shall return transaction history with optional `type`, `from`, `to`, `page`, and `size` filters. | Must | `GET /api/v1/accounts/{id}/transactions` |
| FR-014 | F-011 | The frontend shall support register and login flows. | Must | `(auth)/register`, `(auth)/login` |
| FR-015 | F-011 | The frontend shall show accounts, account detail, and profile screens. | Must | Protected Next.js routes |
| FR-016 | F-011 | The frontend shall support deposit, withdraw, and transfer forms. | Must | Protected money movement routes |
| FR-017 | F-011 | The frontend shall validate form inputs before submission. | Should | Zod schemas |
| FR-018 | F-011 | The frontend shall display loading, error, and success states. | Should | React Query, Sonner, UI components |
| FR-019 | F-012 | The backend shall expose health endpoints through Spring Actuator. | Should | `management.endpoints.web.exposure.include` |
| FR-020 | F-012 | The project shall provide Docker-based local startup. | Should | Root `docker-compose.yml` |
| FR-021 | F-012 | CI shall run backend and frontend quality gates. | Should | GitHub Actions workflows |
| FR-022 | F-013 | The system shall expose complete Phase 1 OpenAPI/Swagger documentation for implemented APIs. | Must | `GET /v3/api-docs`, Swagger UI |
| FR-023 | F-014 | The project shall provide demo setup data or a documented setup path for reviewer execution. | Must | Seed strategy, Postman, or runbook |
| FR-024 | F-015 | The system shall define admin/back-office capabilities for user/account review and account state management. | Must | Admin requirements, API contract, UI wireframe |
| FR-025 | F-015 | Admin-only APIs and screens shall be protected from customer access. | Must | Role/permission matrix, tests |
| FR-026 | F-016 | The system shall persist audit-significant actions to a dedicated audit log target design. | Must | Audit table migration/design |
| FR-027 | F-017 | The system shall support Phase 1 refresh-token or session lifecycle behavior. | Must | Auth/session API contract |
| FR-028 | F-018 | The frontend shall distinguish mocked UI checks from real API behavior in docs and tests. | Must | UI/API contract matrix, E2E plan |
| FR-029 | F-019 | Real-stack E2E shall verify core flows against backend and database. | Must | Playwright or equivalent E2E |
| FR-030 | F-020 | Docker Compose smoke testing shall verify container health, API health, and full business flow. | Must | Smoke test report/runbook |
