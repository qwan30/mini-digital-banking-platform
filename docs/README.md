# Mini Digital Banking Platform Documentation

This folder follows the structured documentation layout generated from the universal docs generator skill. Root-level docs are intentionally kept minimal: use this README plus the numbered folders below.

## Current Documentation Set

| Area | Start Here | Purpose |
|---|---|---|
| Overview | [00-overview/documentation-index.md](00-overview/documentation-index.md) | Navigation, status, document control |
| Master Roadmap | [00-overview/master-roadmap.md](00-overview/master-roadmap.md) | A-Z source-of-truth roadmap for implementation, review, and handover |
| Current Status | [00-overview/current-implementation-status.md](00-overview/current-implementation-status.md) | Live repo implementation status, quality gates, and BMAD slice status |
| Diagrams | [00-overview/diagram-index.md](00-overview/diagram-index.md) | Mermaid diagram coverage for use cases, class model, states, sequences, activities, ERD, and flows |
| Planning | [00-overview/gap-remediation-roadmap.md](00-overview/gap-remediation-roadmap.md) | Gap remediation roadmap, milestones, epics, and story/task plan |
| Business | [01-business/brd.md](01-business/brd.md) | Business objectives, scope, stakeholders, assumptions |
| Product | [02-product/prd.md](02-product/prd.md) | Product goals, feature list, release plan |
| Requirements | [03-requirements/srs.md](03-requirements/srs.md) | Functional, non-functional, permission, and use-case requirements |
| Architecture | [04-architecture/architecture.md](04-architecture/architecture.md) | Modular monolith design, modules, security, scalability |
| API | [05-api/api-contract.md](05-api/api-contract.md) | REST contract, auth, errors, OpenAPI pointer |
| Database | [06-database/db-schema.md](06-database/db-schema.md) | Flyway-backed schema, ERD, data dictionary |
| Flows | [07-flows/end-to-end-business-flow.md](07-flows/end-to-end-business-flow.md) | Core user and money movement flows |
| UI/UX | [08-ui-ux/screen-list.md](08-ui-ux/screen-list.md) | Frontend screen inventory and design rules |
| Testing | [09-testing/test-plan.md](09-testing/test-plan.md) | Test strategy, cases, traceability, summary |
| Deployment | [10-deployment/deployment-guide.md](10-deployment/deployment-guide.md) | Local, Docker, CI/CD, release checklist |
| Operations | [11-operations/operations-guide.md](11-operations/operations-guide.md) | Monitoring, troubleshooting, support process |
| Handover | [12-handover/handover-document.md](12-handover/handover-document.md) | Final deliverables, known issues, onboarding |

## Detailed References

The earlier flat documents were moved into their matching topic folders so the root stays clean:

- [00-overview/decision-log.md](00-overview/decision-log.md)
- [00-overview/master-roadmap.md](00-overview/master-roadmap.md)
- [00-overview/current-implementation-status.md](00-overview/current-implementation-status.md)
- [00-overview/diagram-index.md](00-overview/diagram-index.md)
- [00-overview/gap-remediation-roadmap.md](00-overview/gap-remediation-roadmap.md)
- [01-business/detailed-business-case-brd.md](01-business/detailed-business-case-brd.md)
- [02-product/detailed-product-requirements.md](02-product/detailed-product-requirements.md)
- [03-requirements/detailed-srs-requirements.md](03-requirements/detailed-srs-requirements.md)
- [03-requirements/use-case-diagram.md](03-requirements/use-case-diagram.md)
- [04-architecture/detailed-system-architecture-sdd.md](04-architecture/detailed-system-architecture-sdd.md)
- [04-architecture/domain-class-diagram.md](04-architecture/domain-class-diagram.md)
- [04-architecture/security-checklist.md](04-architecture/security-checklist.md)
- [04-architecture/microservices-readiness-checklist.md](04-architecture/microservices-readiness-checklist.md)
- [05-api/detailed-api-contract.md](05-api/detailed-api-contract.md)
- [05-api/api-ui-contract-matrix.md](05-api/api-ui-contract-matrix.md)
- [05-api/postman/](05-api/postman/)
- [07-flows/sequence-diagrams.md](07-flows/sequence-diagrams.md)
- [07-flows/activity-diagrams.md](07-flows/activity-diagrams.md)
- [08-ui-ux/frontend-specs/](08-ui-ux/frontend-specs/)
- [08-ui-ux/wireframe-spec.md](08-ui-ux/wireframe-spec.md)
- [09-testing/detailed-test-plan.md](09-testing/detailed-test-plan.md)
- [09-testing/bug-log.md](09-testing/bug-log.md)
- [10-deployment/detailed-deployment-cicd.md](10-deployment/detailed-deployment-cicd.md)
- [10-deployment/docker-compose-smoke-runbook.md](10-deployment/docker-compose-smoke-runbook.md)
- [10-deployment/branch-protection.md](10-deployment/branch-protection.md)

## Source of Truth Rules

- Use the new folder structure for new documentation work.
- Treat [00-overview/master-roadmap.md](00-overview/master-roadmap.md) as the main source of truth for implementation and handover flow.
- Keep traceable IDs stable: `BO`, `BR`, `PG`, `F`, `US`, `FR`, `NFR`, `UC`, `BF`, `SCR`, `TS`, `TC`, `BUG`.
- Mark missing information as `TBD`, `Assumption`, or `Open Question`.
- Do not expose credentials in docs. Use placeholder environment variable names.
- If source code and docs conflict, use the decision log to decide whether code should be updated to match docs or docs should be corrected.
