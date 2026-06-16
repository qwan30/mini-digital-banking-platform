# Documentation Index

| Field | Value |
|---|---|
| Project | Mini Digital Banking Platform |
| Version | 0.1.0 |
| Owner | TBD |
| Last updated | 2026-05-22 |
| Status | In Review |

## Purpose

This document is the entry point for the structured documentation system generated from the universal docs generator skill.

## Documentation Map

| Area | Folder | Main Documents | Primary Audience |
|---|---|---|---|
| Overview | `00-overview/` | master roadmap, current implementation status, diagram index, project context, document control, decision log, gap roadmap | All contributors |
| Business | `01-business/` | BRD, glossary, business rules | Stakeholders, product owner |
| Product | `02-product/` | PRD, feature list | Product owner, frontend/backend team |
| Requirements | `03-requirements/` | SRS, permissions, use cases | Engineers, QA |
| Architecture | `04-architecture/` | architecture, modules, security | Engineers, reviewers |
| API | `05-api/` | REST contract, errors, OpenAPI | Frontend, QA, integrators |
| Database | `06-database/` | schema, ERD, data dictionary | Backend, DB reviewer |
| Flows | `07-flows/` | user and transfer flows | Product, QA |
| UI/UX | `08-ui-ux/` | screens, validation, design system | Frontend, UX |
| Testing | `09-testing/` | plan, cases, RTM, summary | QA, engineers |
| Deployment | `10-deployment/` | Docker, env, CI/CD | DevOps, maintainers |
| Operations | `11-operations/` | support and troubleshooting | Maintainers |
| Handover | `12-handover/` | onboarding, known issues | New maintainers |

## Document Status Legend

| Status | Meaning |
|---|---|
| Draft | Content is still being shaped |
| In Review | Useful but needs stakeholder or engineer review |
| Approved | Accepted as source of truth |
| Deprecated | Kept only for historical reference |

## Planning Control

| Document | Purpose |
|---|---|
| [master-roadmap.md](master-roadmap.md) | A-Z source-of-truth roadmap for implementation, review, and handover |
| [current-implementation-status.md](current-implementation-status.md) | Live repo implementation status, quality gate evidence, and BMAD slice status |
| [diagram-index.md](diagram-index.md) | Mermaid diagram coverage across requirements, architecture, database, and flows |
| [decision-log.md](decision-log.md) | Current project decisions and open decisions |
| [gap-remediation-roadmap.md](gap-remediation-roadmap.md) | Milestone, epic, story, and task plan for resolving documentation and release gaps |

## New Contract and Readiness Docs

| Document | Purpose |
|---|---|
| [../05-api/api-ui-contract-matrix.md](../05-api/api-ui-contract-matrix.md) | Maps UI screens to API endpoints, mock policy, and real API evidence requirements |
| [../08-ui-ux/wireframe-spec.md](../08-ui-ux/wireframe-spec.md) | Screen wireframes, component behavior, states, accessibility, responsive, and animation guidance |
| [../04-architecture/security-checklist.md](../04-architecture/security-checklist.md) | Phase 1 security checklist for interview/demo review |
| [../04-architecture/microservices-readiness-checklist.md](../04-architecture/microservices-readiness-checklist.md) | Gate before microservices/Kafka work starts |
| [../10-deployment/docker-compose-smoke-runbook.md](../10-deployment/docker-compose-smoke-runbook.md) | Accepted Docker Compose demo smoke path |

## Diagram Coverage

| Diagram | File |
|---|---|
| Use case diagram | [../03-requirements/use-case-diagram.md](../03-requirements/use-case-diagram.md) |
| Domain class diagram | [../04-architecture/domain-class-diagram.md](../04-architecture/domain-class-diagram.md) |
| ERD | [../06-database/erd.md](../06-database/erd.md) |
| State machine diagrams | [../07-flows/state-machine.md](../07-flows/state-machine.md) |
| Sequence diagrams | [../07-flows/sequence-diagrams.md](../07-flows/sequence-diagrams.md) |
| Activity diagrams | [../07-flows/activity-diagrams.md](../07-flows/activity-diagrams.md) |
| User flow | [../07-flows/user-flow.md](../07-flows/user-flow.md) |

## Change Log

| Version | Date | Author | Change |
|---|---|---|---|
| 0.1 | 2026-05-21 | Codex | Added structured docs aligned to the universal generator skill |
| 0.2 | 2026-05-22 | Codex | Added decision log and gap remediation roadmap |
| 0.3 | 2026-05-22 | Codex | Added master roadmap, API/UI matrix, wireframe spec, security checklist, microservices gate, and Docker smoke runbook |
