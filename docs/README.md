# Mini Digital Banking Platform Documentation

**Status refresh:** 2026-06-17.
**Validation baseline:** full local evidence remains dated 2026-05-25 unless a command table states otherwise.

This folder is the source-of-truth documentation set for the Mini Digital Banking Platform. It covers business intent, product scope, requirements, architecture, API contracts, database shape, UI behavior, testing evidence, deployment, operations, handover, and source-derived reference evidence.

## Quick Access

| Need | Start Here |
| --- | --- |
| Current implementation and validation status | [00-overview/current-implementation-status.md](00-overview/current-implementation-status.md) |
| A-Z roadmap and handover path | [00-overview/master-roadmap.md](00-overview/master-roadmap.md) |
| API contract | [05-api/api-contract.md](05-api/api-contract.md) |
| API/UI screen mapping | [05-api/api-ui-contract-matrix.md](05-api/api-ui-contract-matrix.md) |
| UI route inventory | [08-ui-ux/screen-list.md](08-ui-ux/screen-list.md) |
| Test strategy and evidence matrix | [09-testing/test-plan.md](09-testing/test-plan.md), [TEST_MATRIX.md](TEST_MATRIX.md) |
| GitNexus/source metrics | [reference/README.md](reference/README.md) |
| Harness workflow | [HARNESS.md](HARNESS.md), [FEATURE_INTAKE.md](FEATURE_INTAKE.md) |

## Documentation Map

| Area | Primary Document | Purpose |
| --- | --- | --- |
| Overview | [00-overview/documentation-index.md](00-overview/documentation-index.md) | Navigation, document control, diagrams, decisions, and roadmap |
| Master Roadmap | [00-overview/master-roadmap.md](00-overview/master-roadmap.md) | Source-of-truth roadmap for implementation, review, and handover |
| Current Status | [00-overview/current-implementation-status.md](00-overview/current-implementation-status.md) | Live implementation status, dated validation evidence, and known follow-ups |
| Business | [01-business/brd.md](01-business/brd.md) | Objectives, business requirements, scope, assumptions, and risks |
| Product | [02-product/prd.md](02-product/prd.md) | Product goals, personas, release criteria, and open questions |
| Requirements | [03-requirements/srs.md](03-requirements/srs.md) | Functional, non-functional, permission, and use-case requirement index |
| Architecture | [04-architecture/architecture.md](04-architecture/architecture.md) | Modular monolith design, quality decisions, and runtime flow |
| API | [05-api/api-contract.md](05-api/api-contract.md) | REST contract, headers, endpoints, validation rules, and current implementation status |
| Database | [06-database/db-schema.md](06-database/db-schema.md) | Flyway-backed schema, ERD, data dictionary, and persistence notes |
| Flows | [07-flows/end-to-end-business-flow.md](07-flows/end-to-end-business-flow.md) | Customer, account, money movement, and admin/audit flows |
| UI/UX | [08-ui-ux/screen-list.md](08-ui-ux/screen-list.md) | Implemented and planned screen inventory plus UI rules |
| Testing | [09-testing/test-plan.md](09-testing/test-plan.md) | Test levels, release gates, command set, and evidence rules |
| Deployment | [10-deployment/deployment-guide.md](10-deployment/deployment-guide.md) | Local, Docker Compose, CI/CD, and release checklist |
| Operations | [11-operations/operations-guide.md](11-operations/operations-guide.md) | Monitoring, troubleshooting, and support process |
| Handover | [12-handover/handover-document.md](12-handover/handover-document.md) | Final deliverables, known issues, onboarding, and future improvements |
| Reference | [reference/README.md](reference/README.md) | GitNexus scan, repository status, metrics, and source-derived evidence |

## Detailed References

- [00-overview/decision-log.md](00-overview/decision-log.md)
- [00-overview/current-implementation-status.md](00-overview/current-implementation-status.md)
- [00-overview/diagram-index.md](00-overview/diagram-index.md)
- [00-overview/gap-remediation-roadmap.md](00-overview/gap-remediation-roadmap.md)
- [01-business/business-rules.md](01-business/business-rules.md)
- [01-business/detailed-business-case-brd.md](01-business/detailed-business-case-brd.md)
- [02-product/detailed-product-requirements.md](02-product/detailed-product-requirements.md)
- [03-requirements/functional-requirements.md](03-requirements/functional-requirements.md)
- [03-requirements/non-functional-requirements.md](03-requirements/non-functional-requirements.md)
- [03-requirements/permissions-matrix.md](03-requirements/permissions-matrix.md)
- [03-requirements/use-case-diagram.md](03-requirements/use-case-diagram.md)
- [04-architecture/domain-class-diagram.md](04-architecture/domain-class-diagram.md)
- [04-architecture/security-architecture.md](04-architecture/security-architecture.md)
- [04-architecture/security-checklist.md](04-architecture/security-checklist.md)
- [04-architecture/microservices-readiness-checklist.md](04-architecture/microservices-readiness-checklist.md)
- [05-api/openapi.yaml](05-api/openapi.yaml)
- [05-api/postman/](05-api/postman/)
- [07-flows/sequence-diagrams.md](07-flows/sequence-diagrams.md)
- [07-flows/activity-diagrams.md](07-flows/activity-diagrams.md)
- [08-ui-ux/frontend-specs/](08-ui-ux/frontend-specs/)
- [08-ui-ux/wireframe-spec.md](08-ui-ux/wireframe-spec.md)
- [09-testing/detailed-test-plan.md](09-testing/detailed-test-plan.md)
- [09-testing/bug-log.md](09-testing/bug-log.md)
- [10-deployment/docker-compose-smoke-runbook.md](10-deployment/docker-compose-smoke-runbook.md)
- [10-deployment/branch-protection.md](10-deployment/branch-protection.md)
- [reference/repository-status.md](reference/repository-status.md)
- [reference/engineering-metrics.md](reference/engineering-metrics.md)
- [reference/gitnexus-codebase-scan.md](reference/gitnexus-codebase-scan.md)

## Source Of Truth Rules

- Treat [00-overview/master-roadmap.md](00-overview/master-roadmap.md) as the main implementation and handover roadmap.
- Treat [00-overview/current-implementation-status.md](00-overview/current-implementation-status.md) and [TEST_MATRIX.md](TEST_MATRIX.md) as the current evidence ledger.
- Treat [reference/](reference/) as supporting evidence, not a replacement source-of-truth hierarchy.
- Keep traceable IDs stable: `BO`, `BR`, `PG`, `F`, `US`, `FR`, `NFR`, `UC`, `BF`, `SCR`, `TS`, `TC`, `BUG`.
- Keep local validation, hosted CI evidence, and production claims separate.
- Do not expose credentials in docs. Use placeholder environment variable names.
- If source code and docs conflict, use source plus executable tests as the correction path and update the affected docs deliberately.

## Maintenance Rules

- Run the intake checklist in [FEATURE_INTAKE.md](FEATURE_INTAKE.md) before substantial docs or behavior changes.
- Update product truth, API/UI contracts, validation evidence, and reference metrics in the same change when behavior or source shape changes.
- Preserve dated evidence. Only change a pass date after rerunning the command in this workspace.
- Add missing repeatable workflow needs to [HARNESS_BACKLOG.md](HARNESS_BACKLOG.md) instead of changing the operating model ad hoc.
