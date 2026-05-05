# Business Case & Business Requirements Document (BRD)
## Mini Digital Banking Platform

---

| Field       | Value                                        |
|-------------|----------------------------------------------|
| Project     | Mini Digital Banking Platform                |
| Project Code| MDBP-2026                                    |
| Version     | 1.0                                          |
| Status      | Draft Done                                   |
| Author      | [Author Name]                                  |
| Sponsor     | [Author Name] — Portfolio Owner                |
| Date        | 2026-05-01                                   |

---

## Document Control

| Version | Date       | Author      | Changes                              |
|---------|------------|-------------|--------------------------------------|
| 0.1     | 2026-05-01 | [Author Name] | Initial draft                        |
| 1.0     | 2026-05-01 | [Author Name] | Full BRD — all sections complete     |

### Sign-off Table

| Role              | Name        | Signature | Date       |
|-------------------|-------------|-----------|------------|
| Project Owner     | [Author Name] | —         | 2026-05-01 |
| Tech Lead         | [Author Name] | —         | 2026-05-01 |

---

## Table of Contents

1. [Executive Summary](#1-executive-summary)
2. [Business Goals & KPIs](#2-business-goals--kpis)
3. [Scope / Out-of-Scope](#3-scope--out-of-scope)
4. [Stakeholder & RACI](#4-stakeholder--raci)
5. [Business Requirements](#5-business-requirements)
6. [Cost, Benefit & ROI](#6-cost-benefit--roi)
7. [Risks & Assumptions](#7-risks--assumptions)
8. [Timeline & Milestones](#8-timeline--milestones)
9. [Open Questions](#9-open-questions)

---

## 1. Executive Summary

### 1.1 Business Problem

The fintech and digital banking industry increasingly demands backend engineers who can reason about **financial-grade system design** — not just CRUD applications. The gap between a typical CS graduate portfolio (todo apps, blog APIs) and what companies like GoTymeX expect (transaction consistency, idempotency, event-driven design, CI/CD discipline) is wide and rarely bridged in academic settings.

There is no publicly available, well-documented open-source reference project that demonstrates a **production-honest banking core** at intern/junior level — one that is simultaneously simple enough to build solo in 4–6 weeks, yet deep enough to sustain a 60-minute technical interview.

### 1.2 Business Objective

Build a **Mini Digital Banking Platform** that:

1. Demonstrates mastery of every technical requirement listed in the GoTymeX Backend Java Intern JD
2. Produces a defensible, interview-ready codebase with documented design decisions
3. Serves as a reusable portfolio artifact for fintech job applications beyond GoTymeX
4. Functions as a personal learning vehicle for production engineering practices

### 1.3 Success Metrics

| Metric                                                        | Target                         |
|---------------------------------------------------------------|--------------------------------|
| GoTymeX JD requirements covered by the project               | 100%                           |
| Technical interview questions answerable from project context | ≥ 10 distinct deep questions   |
| CI pipeline green on every merge                              | 100% builds passing            |
| Transfer atomicity under concurrent load test                 | 0 partial states               |
| Service layer test coverage                                   | ≥ 80%                          |
| Time-to-demo (local setup from README)                        | < 10 minutes                   |

### 1.4 Decision Needed

Approve the scope, architecture approach (Modular Monolith Phase 1 → Microservice Phase 2), and 6-week delivery timeline outlined in this document before development begins.

---

## 2. Business Goals & KPIs

| Goal ID | Business Goal                                                     | KPI                                                    | Baseline | Target           | Owner       |
|---------|-------------------------------------------------------------------|--------------------------------------------------------|----------|------------------|-------------|
| BG-01   | Pass GoTymeX technical screening                                  | Interview outcome                                      | No offer | Offer / Advanced | [Author Name] |
| BG-02   | Demonstrate financial transaction correctness                     | Zero partial-state transfers in concurrent test        | N/A      | 0 failures       | [Author Name] |
| BG-03   | Prove CI/CD and DevOps competency                                 | GitHub Actions pipeline pass rate                      | N/A      | 100%             | [Author Name] |
| BG-04   | Produce a reusable fintech portfolio artifact                     | GitHub stars / recruiter reach-outs (3 months post)   | 0        | ≥ 5 reach-outs   | [Author Name] |
| BG-05   | Build working knowledge of event-driven architecture             | Kafka producer/consumer implemented and documented     | N/A      | Phase 2 complete | [Author Name] |
| BG-06   | Establish engineering documentation habits (BRD/PRD/SRS/API/Arch) | Full doc set present in repo                          | 0 docs   | 5 core docs      | [Author Name] |

---

## 3. Scope / Out-of-Scope

### 3.1 In Scope

| Area                  | Description                                                                        |
|-----------------------|------------------------------------------------------------------------------------|
| User Management       | Registration, login with JWT, profile retrieval                                    |
| Account Management    | Create account (wallet), view balance, list accounts per user                      |
| Deposit               | Add funds to an account; validation; transaction record                            |
| Withdrawal            | Remove funds; insufficient balance check; transaction record                       |
| Transfer              | Atomic debit/credit between two accounts; idempotency; race condition safety       |
| Transaction History   | Paginated query per account; type filtering                                        |
| Async Notification    | Kafka event publish on transfer; notification-service consumer (Phase 2)           |
| CI/CD Pipeline        | GitHub Actions: test → build → Dockerize → image push                             |
| Documentation         | BRD, PRD, SRS, API Contract, System Architecture in repo                          |
| Containerization      | Docker + Docker Compose for local dev; Dockerfile for CI                           |
| Cloud Deployment      | AWS EC2 (app) + RDS (database) — Phase 3                                           |
| Observability         | Structured logging, correlationId, Spring Actuator health endpoint                 |

### 3.2 Out of Scope

| Area                           | Reason                                                                     |
|--------------------------------|----------------------------------------------------------------------------|
| Frontend / Mobile UI           | API-first; UI is a separate engineering concern                            |
| Multi-currency / FX conversion | Excessive domain complexity; not tested in backend interviews              |
| OAuth2 / Social login (Google) | JWT is sufficient to demonstrate auth patterns                             |
| KYC / Identity verification    | Regulatory domain; outside portfolio scope                                 |
| Loan / credit module           | Too complex for 6-week solo build; separate domain                         |
| Real email / SMS sending       | Simulated log output demonstrates the pattern without infra cost           |
| Admin backoffice               | No admin user stories in Phase 1                                           |
| GDPR / data erasure            | Compliance scope; not relevant for portfolio                               |
| PCI-DSS compliance             | Regulatory; portfolio project is not a real bank                           |
| Performance testing suite      | Basic concurrency correctness tested; full perf suite is Phase 3+          |

### 3.3 Assumptions & Constraints

| ID    | Type        | Statement                                                                         |
|-------|-------------|-----------------------------------------------------------------------------------|
| AS-01 | Assumption  | Single currency per account (VND or USD); no multi-currency transactions          |
| AS-02 | Assumption  | This is a portfolio project; it does not process real money                       |
| AS-03 | Assumption  | Developer has local Docker, Java 17+, and Git installed                           |
| AS-04 | Assumption  | GitHub free tier sufficient for Actions CI                                        |
| AS-05 | Constraint  | Java 17 + Spring Boot 3.x; no alternative JVM languages                           |
| AS-06 | Constraint  | PostgreSQL as primary database; MySQL acceptable fallback                         |
| AS-07 | Constraint  | All monetary arithmetic must use BigDecimal; float/double forbidden               |
| AS-08 | Constraint  | Phase 1 must ship as a single deployable JAR; no Kubernetes required             |

---

## 4. Stakeholder & RACI

| Stakeholder             | Role                        | Core Need                                                  | R | A | C | I |
|-------------------------|-----------------------------|------------------------------------------------------------|---|---|---|---|
| **[Author Name]**         | Developer / Project Owner   | Build, document, and defend the system in interviews       | R | A | — | — |
| **GoTymeX Interviewers**| Technical Evaluator         | Assess Java, Spring, SQL, system design, CI/CD competency  | — | — | C | I |
| **Mentor / Reviewer**   | Technical Advisor           | Code review, architecture feedback                         | — | — | C | I |
| **Future Employers**    | Portfolio Consumer          | Evaluate engineering maturity via GitHub repo              | — | — | — | I |
| **End User (Persona)**  | Fictional Banking Customer  | Represents the human whose money must never be lost        | — | — | C | — |

**RACI key:** R = Responsible, A = Accountable, C = Consulted, I = Informed

---

## 5. Business Requirements

| BR ID  | Business Requirement                                                                              | Priority | Acceptance / Measure                                                             | Owner       |
|--------|---------------------------------------------------------------------------------------------------|----------|----------------------------------------------------------------------------------|-------------|
| BR-001 | The system must allow a user to register and authenticate securely                               | Must     | JWT issued on login; password hashed; no plaintext ever stored or returned        | [Author Name] |
| BR-002 | The system must allow a user to hold one or more named accounts with a tracked balance           | Must     | Account created with balance=0; balance updates correctly after each transaction  | [Author Name] |
| BR-003 | The system must allow a user to deposit money into their own account                             | Must     | Balance increases by exact deposit amount; transaction record persisted           | [Author Name] |
| BR-004 | The system must allow a user to withdraw money, and reject the request if balance is insufficient | Must     | Successful withdraw decreases balance; insufficient balance returns error; no negative balance possible | [Author Name] |
| BR-005 | The system must allow a user to transfer money to another user atomically                        | Must     | Both balances update or neither does; no partial state on any failure             | [Author Name] |
| BR-006 | The system must prevent duplicate transfer requests from charging the sender twice               | Must     | Same idempotency key within 24h returns original response; balance unchanged      | [Author Name] |
| BR-007 | The system must maintain a complete, immutable transaction history per account                   | Must     | Transaction records are append-only; no delete/update on transaction table        | [Author Name] |
| BR-008 | The system must notify relevant parties when a transfer completes                                | Should   | Kafka event published on transfer success; notification-service logs receipt      | [Author Name] |
| BR-009 | The system must continue processing transfers even if the notification subsystem is unavailable  | Should   | Transfer API returns 201 when Kafka broker is down; no error surfaced to caller   | [Author Name] |
| BR-010 | The system must be fully deployable via a single command locally and via CI on every code push   | Must     | `docker compose up` starts all services; GitHub Actions runs on every PR         | [Author Name] |
| BR-011 | The system must produce traceable, structured logs for every API request                         | Must     | Every request has correlationId in log; structured JSON format                    | [Author Name] |
| BR-012 | The system must expose a health check endpoint for monitoring                                    | Must     | `GET /actuator/health` returns 200 with `{"status":"UP"}` when healthy            | [Author Name] |
| BR-013 | All API errors must follow a consistent, human-readable response format                          | Must     | Every 4xx/5xx includes: errorCode, message, details; no raw stack traces exposed | [Author Name] |
| BR-014 | The system must enforce that only the account owner can access or transact on their account      | Must     | Requests by non-owners return 403 FORBIDDEN                                       | [Author Name] |
| BR-015 | The codebase must have automated test coverage ≥ 80% on the service layer                       | Must     | JaCoCo report in CI shows ≥ 80%; build fails if gate not met                     | [Author Name] |

---

## 6. Cost, Benefit & ROI

### 6.1 Cost Estimate

| Type          | Item                                 | Estimate       | Notes                                      |
|---------------|--------------------------------------|----------------|--------------------------------------------|
| Time          | Phase 1 development                  | ~120 hours     | ~6 weeks, ~3–4 hours/day                  |
| Time          | Phase 2 (Kafka + microservice split) | ~60 hours      | Optional; 3 weeks additional              |
| Time          | Documentation (this set)             | ~20 hours      | BRD, PRD, SRS, API, Architecture          |
| Infrastructure| AWS EC2 t3.micro (Phase 3)           | ~$8–12 / month | Free tier eligible for first 12 months    |
| Infrastructure| AWS RDS db.t3.micro PostgreSQL       | ~$15 / month   | Free tier eligible for first 12 months    |
| Tools         | GitHub, Docker Hub, GitHub Actions   | $0             | Free tier sufficient                       |
| **Total**     |                                      | **~200 hours** | **~$0–27/month infra (or free tier)**      |

### 6.2 Benefit Estimate

| Benefit                                                 | Estimated Value                                          |
|---------------------------------------------------------|----------------------------------------------------------|
| GoTymeX internship — stipend                            | 6,000,000 VND/month gross + 730,000 meal allowance       |
| GoTymeX internship — market access (network, reference) | High; multi-country fintech with real production systems |
| Portfolio reuse across other fintech applications       | Multiplies ROI across every future application           |
| Skill acquisition (transaction systems, Kafka, AWS)    | Durable; relevant for 5–10 year career trajectory        |

### 6.3 ROI Decision

At ~200 hours of effort and near-zero infrastructure cost, the project produces a complete, interview-defensible portfolio artifact. If it contributes to a single internship offer, the ROI is strongly positive. The skills built are applicable across any fintech, payment, or banking backend role.

**Recommendation: Proceed.**

---

## 7. Risks & Assumptions

### 7.1 Risk Register

| Risk ID | Risk Description                                                                 | Probability | Impact | Mitigation Strategy                                                            |
|---------|----------------------------------------------------------------------------------|-------------|--------|--------------------------------------------------------------------------------|
| R-01    | Concurrent transfer race condition causes negative balance                       | Medium      | High   | Pessimistic DB lock (`SELECT FOR UPDATE`); integration test with concurrent threads |
| R-02    | Idempotency key collision causes incorrect replay                                | Low         | High   | Scope key per user + operation; document TTL and collision behavior in API contract |
| R-03    | Kafka unavailability causes transfer failures                                    | Medium      | High   | Publish outside `@Transactional`; try-catch on publish; transfer not coupled to notification |
| R-04    | BigDecimal rounding inconsistency across operations                              | Low         | Medium | Fix rounding mode globally (`HALF_EVEN`) in service layer; no rounding in controller |
| R-05    | JWT secret committed to source code                                              | Medium      | High   | Read from environment variable only; `.env` in `.gitignore`; CI secret in GitHub Secrets |
| R-06    | Test coverage drops below 80% as codebase grows                                 | Medium      | Medium | JaCoCo minimum gate in CI; build fails below threshold; enforced on every PR  |
| R-07    | DB schema drift between environments due to manual changes                       | Low         | Medium | Flyway versioned migrations; no manual schema changes allowed                  |
| R-08    | Phase 2 microservice split underestimated in complexity                          | Medium      | Low    | Phase 2 is bonus; Phase 1 monolith is the primary deliverable                 |
| R-09    | AWS costs exceed free tier during Phase 3                                        | Low         | Low    | Monitor with AWS Cost Explorer; set billing alerts; stop instances when not in use |

### 7.2 Assumption Register

| ID    | Assumption                                                                         | If Wrong...                                              |
|-------|------------------------------------------------------------------------------------|----------------------------------------------------------|
| AS-01 | Single currency per account; no FX required                                        | Add currency field to transfer; out of current scope     |
| AS-02 | No real money is processed; portfolio only                                          | Requires PCI-DSS, regulatory approval — out of scope     |
| AS-03 | Developer environment has Java 17, Docker, Git                                     | Setup time increases; add to README prerequisites       |
| AS-04 | GoTymeX evaluates based on GitHub repo + interview; no take-home test              | Adjust deliverable format if take-home test is required |
| AS-05 | Kafka is available as Docker image for Phase 2 local testing                        | Use Spring's in-memory test channel as fallback         |

---

## 8. Timeline & Milestones

### 8.1 Phase 1 — Modular Monolith (6 Weeks)

| Milestone | Description                                                           | Target      | Owner       | Status  |
|-----------|-----------------------------------------------------------------------|-------------|-------------|---------|
| M-01      | Project setup: Spring Boot, PostgreSQL, Flyway, Docker Compose        | Week 1      | [Author Name] | Planned |
| M-02      | User module: Register, Login, JWT auth                                | Week 1–2    | [Author Name] | Planned |
| M-03      | Account module: Create, List, Balance                                 | Week 2      | [Author Name] | Planned |
| M-04      | Transaction module: Deposit, Withdraw                                 | Week 3      | [Author Name] | Planned |
| M-05      | Transfer: Atomic, Idempotent, Race-safe                               | Week 3–4    | [Author Name] | Planned |
| M-06      | Cross-cutting: Exception handler, Logging, Validation, Actuator       | Week 4      | [Author Name] | Planned |
| M-07      | Unit tests (≥80% coverage), Integration tests (key flows)            | Week 5      | [Author Name] | Planned |
| M-08      | CI/CD: GitHub Actions pipeline + Docker image push                    | Week 5–6    | [Author Name] | Planned |
| M-09      | README, Postman collection, Architecture diagram                      | Week 6      | [Author Name] | Planned |
| **M-10**  | **Phase 1 complete — ready for GoTymeX submission**                  | **Week 6**  | [Author Name] | Planned |

### 8.2 Phase 2 — Microservices + Kafka (3 Weeks, Bonus)

| Milestone | Description                                                           | Target      | Owner       | Status  |
|-----------|-----------------------------------------------------------------------|-------------|-------------|---------|
| M-11      | Extract user-service, account-service, transaction-service            | Week 7–8    | [Author Name] | Planned |
| M-12      | Kafka producer (transaction-service) + consumer (notification-service)| Week 8      | [Author Name] | Planned |
| M-13      | Transactional Outbox pattern implementation                           | Week 9      | [Author Name] | Planned |

### 8.3 Phase 3 — Cloud Hardening (2 Weeks, Stretch)

| Milestone | Description                                                           | Target      | Owner       | Status  |
|-----------|-----------------------------------------------------------------------|-------------|-------------|---------|
| M-14      | AWS EC2 + RDS deployment; update README with live URL                 | Week 10     | [Author Name] | Planned |
| M-15      | Rate limiting (Bucket4j), Redis cache, Swagger/OpenAPI                | Week 11     | [Author Name] | Planned |

---

## 9. Open Questions

| ID    | Question                                                                         | Owner       | Target Date    | Status  |
|-------|----------------------------------------------------------------------------------|-------------|----------------|---------|
| OQ-01 | Does GoTymeX require a take-home test, or is GitHub repo + interview sufficient? | [Author Name] | Before apply   | Open    |
| OQ-02 | Should the README include a live demo URL (Phase 3 EC2), or is localhost enough? | [Author Name] | Week 6         | Open    |
| OQ-03 | Is multi-account per user (FR-011) required for Phase 1, or is 1 account enough?| [Author Name] | Week 2         | Open    |
| OQ-04 | What Kafka topic naming convention and partition count for Phase 2?              | [Author Name] | Phase 2 start  | Open    |
| OQ-05 | Should Swagger UI be included in Phase 1, or deferred to Phase 3?               | [Author Name] | Week 4         | Open    |

---

*BRD v1.0 — Mini Digital Banking Platform — GoTymeX Internship Portfolio*
