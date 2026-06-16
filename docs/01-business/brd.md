# Business Requirements Document

| Field | Value |
|---|---|
| Project | Mini Digital Banking Platform |
| Version | 0.1 |
| Status | In Review |
| Last updated | 2026-05-21 |

## 1. Executive Summary

The project provides a realistic mini banking platform that demonstrates financial-grade backend concerns in a compact implementation: account ownership, ledger integrity, atomic balance changes, idempotent transfers, API contracts, tests, CI, Docker-based local deployment, and a frontend client.

## 2. Business Objectives

| Objective ID | Objective | Success Metric | Priority |
|---|---|---|---|
| BO-001 | Demonstrate a credible fintech backend portfolio project | Reviewer can trace requirements to implemented code and tests | Must Have |
| BO-002 | Provide a runnable banking demo for local use | Backend, frontend, and PostgreSQL start from Docker Compose | Must Have |
| BO-003 | Show transaction correctness under failure and concurrency risk | Transfer, deposit, withdraw, and history tests exist and pass | Must Have |
| BO-004 | Keep documentation useful for handover and interview explanation | Docs explain architecture, API, DB, flows, tests, and known issues | Should Have |

## 3. Business Requirements

| BR ID | Requirement | Rationale | Priority |
|---|---|---|---|
| BR-001 | Users can register, log in, and access only their own banking resources | Basic digital banking identity boundary | Must Have |
| BR-002 | Customers can create and view accounts | Account lifecycle is the foundation for all money movement | Must Have |
| BR-003 | Customers can deposit and withdraw positive amounts | Core account balance operations | Must Have |
| BR-004 | Customers can transfer money between accounts exactly once per idempotency key | Prevent duplicate charges on retry | Must Have |
| BR-005 | Every transaction is recorded as an immutable ledger entry | Enables auditability and history views | Must Have |
| BR-006 | The system exposes a documented REST contract | Enables frontend and QA integration | Must Have |
| BR-007 | The system is locally runnable by developers | Lowers onboarding and review friction | Should Have |

## 4. Scope

### In Scope

- Customer registration and login.
- JWT-protected profile and account APIs.
- Account creation, list, and detail.
- Deposit, withdraw, transaction history, and transfer.
- PostgreSQL persistence with Flyway migrations.
- Next.js frontend for customer workflows.
- Unit, integration, and frontend tests.
- Docker Compose local stack.

### Out of Scope

- Real bank integrations, payment networks, KYC, AML, chargebacks, and regulatory reporting.
- Production-grade fraud monitoring and licensed banking operations.
- Admin/back-office tooling unless explicitly added later.
- Multi-currency FX conversion beyond storing an account currency code.

## 5. Risks

| Risk ID | Risk | Impact | Mitigation |
|---|---|---|---|
| R-001 | Docs drift from implementation | High | Keep API/database docs tied to controllers and Flyway migrations |
| R-002 | Concurrency bugs in money movement | High | Maintain pessimistic locking and integration tests |
| R-003 | Local Docker dependency blocks verification | Medium | Document Docker requirement and provide unit-test commands |
| R-004 | CI integration test step hides failures if allowed to continue | Medium | Review workflow behavior before production release |

## 6. Assumptions

- This document describes the current repo state as of 2026-05-21.
- Financial compliance statements require human/legal review and are not asserted here.
- Existing legacy numbered docs are useful detailed references but the structured docs are the navigation layer going forward.

