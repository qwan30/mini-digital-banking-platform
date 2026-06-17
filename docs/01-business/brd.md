# Business Requirements Document

| Field | Value |
| --- | --- |
| Project | Mini Digital Banking Platform |
| Version | 0.1 |
| Status | In Review |
| Last updated | 2026-06-17 |

## 1. Executive Summary

The project provides a realistic mini banking platform that demonstrates financial-grade backend concerns in a compact implementation: account ownership, ledger integrity, atomic balance changes, idempotent transfers, API contracts, tests, CI workflow definitions, Docker-based local deployment, and a customer-facing frontend.

The project is a reviewable engineering demo. It does not claim licensed banking operation, production compliance, payment-network connectivity, or real customer use.

## 2. Business Objectives

| Objective ID | Objective | Success Metric | Priority |
| --- | --- | --- | --- |
| BO-001 | Demonstrate a credible fintech backend portfolio project | Reviewer can trace requirements to implemented code and tests | Must Have |
| BO-002 | Provide a runnable banking demo for local use | Backend, frontend, and PostgreSQL start from Docker Compose | Must Have |
| BO-003 | Show transaction correctness under failure and concurrency risk | Transfer, deposit, withdraw, and history tests exist and pass | Must Have |
| BO-004 | Keep documentation useful for handover and interview explanation | Docs explain architecture, API, DB, flows, tests, and known issues | Should Have |
| BO-005 | Show a baseline back-office control model | Admin account status APIs require admin role and reasoned status changes | Should Have |

## 3. Business Requirements

| BR ID | Requirement | Rationale | Priority |
| --- | --- | --- | --- |
| BR-001 | Users can register, log in, and access only their own banking resources | Basic digital banking identity boundary | Must Have |
| BR-002 | Customers can create and view accounts | Account lifecycle is the foundation for all money movement | Must Have |
| BR-003 | Customers can deposit and withdraw positive amounts | Core account balance operations | Must Have |
| BR-004 | Customers can transfer money between accounts exactly once per idempotency key | Prevent duplicate charges on retry | Must Have |
| BR-005 | Every transaction is recorded as an immutable ledger entry | Enables auditability and history views | Must Have |
| BR-006 | The system exposes a documented REST contract | Enables frontend and QA integration | Must Have |
| BR-007 | The system is locally runnable by developers | Lowers onboarding and review friction | Should Have |
| BR-008 | Admin users can inspect users/accounts and change account status with a reason | Establishes a back-office operations baseline | Should Have |
| BR-009 | Security, money movement, and admin status actions write audit records | Supports traceability and handover review | Should Have |

## 4. Scope

### In Scope

- Customer registration and login.
- JWT-protected profile and account APIs.
- DB-backed refresh token rotation and logout revocation.
- Account creation, list, and detail.
- Account types `CHECKING`, `SAVINGS`, and `CURRENT`.
- VND-only account currency behavior at the domain/API layer.
- Deposit, withdraw, transaction history, and transfer.
- Transfer idempotency through `X-Idempotency-Key`.
- PostgreSQL persistence with Flyway migrations.
- Dedicated audit writes for auth/session, money movement, and admin account status actions.
- Backend admin user/account listing and account status change APIs.
- Next.js frontend for implemented customer workflows.
- Unit, integration, frontend, Playwright, and Docker Compose validation evidence.
- Docker Compose local stack.

### Out of Scope

- Real bank integrations, payment networks, KYC, AML, chargebacks, and regulatory reporting.
- Production-grade fraud monitoring and licensed banking operations.
- Frontend admin screens in the current source.
- Dedicated admin audit-log read endpoint in the current source.
- Multi-currency FX conversion beyond the current VND-only Phase 1 behavior.
- Hosted production deployment or live customer operations claims.

## 5. Risks

| Risk ID | Risk | Impact | Mitigation |
| --- | --- | --- | --- |
| R-001 | Docs drift from implementation | High | Keep API/database docs tied to controllers, frontend clients, Flyway migrations, and GitNexus/source metrics |
| R-002 | Concurrency bugs in money movement | High | Maintain pessimistic locking and integration tests |
| R-003 | Local Docker dependency blocks verification | Medium | Document Docker requirement and provide unit-test commands |
| R-004 | Hosted CI evidence is assumed from workflow files | Medium | Require observed GitHub Actions run evidence before claiming remote green status |
| R-005 | Admin scope is overstated | Medium | Separate implemented backend admin APIs from planned frontend admin/audit-read capabilities |

## 6. Assumptions

- This document describes the current repo state as of the 2026-06-17 source documentation refresh.
- Financial compliance statements require human/legal review and are not asserted here.
- Existing detailed numbered docs remain useful references, while `docs/README.md`, this folder structure, current implementation status, and the test matrix are the navigation layer.
