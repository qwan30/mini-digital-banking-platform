# Output Structure

The Gen Documentation Skill should generate this structure for a complete project.

```text
docs/
├── 00-overview/
│   ├── documentation-index.md
│   ├── project-context.md
│   └── document-control.md
├── 01-business/
│   ├── brd.md
│   ├── stakeholders.md
│   ├── scope.md
│   ├── glossary.md
│   ├── business-rules.md
│   └── acceptance-criteria.md
├── 02-product/
│   ├── prd.md
│   ├── feature-list.md
│   ├── product-roadmap.md
│   └── release-plan.md
├── 03-requirements/
│   ├── srs.md
│   ├── functional-requirements.md
│   ├── non-functional-requirements.md
│   ├── permissions-matrix.md
│   ├── use-cases.md
│   └── user-stories.md
├── 04-architecture/
│   ├── system-overview.md
│   ├── architecture.md
│   ├── architecture-diagram.md
│   ├── tech-stack.md
│   ├── module-breakdown.md
│   ├── service-boundaries.md
│   ├── security-architecture.md
│   ├── scalability.md
│   └── adr/
│       └── adr-template.md
├── 05-api/
│   ├── api-overview.md
│   ├── api-contract.md
│   ├── auth-api.md
│   ├── module-api-template.md
│   ├── error-codes.md
│   ├── pagination-filtering-sorting.md
│   ├── openapi.yaml
│   └── postman-collection-notes.md
├── 06-database/
│   ├── db-overview.md
│   ├── db-schema.md
│   ├── erd.md
│   ├── db-flow.md
│   ├── data-dictionary.md
│   ├── constraints.md
│   ├── indexes.md
│   ├── migration-guide.md
│   ├── seed-data.md
│   └── backup-restore.md
├── 07-flows/
│   ├── business-flow-overview.md
│   ├── end-to-end-business-flow.md
│   ├── user-flow.md
│   ├── state-machine.md
│   ├── notification-flow.md
│   ├── admin-flow.md
│   ├── payment-flow.md
│   ├── project-execution-flow.md
│   └── flow-template.md
├── 08-ui-ux/
│   ├── design-system.md
│   ├── ui-guidelines.md
│   ├── wireframes.md
│   ├── screen-list.md
│   ├── user-flow-diagram.md
│   ├── component-library.md
│   ├── form-validation.md
│   ├── responsive-design.md
│   ├── accessibility.md
│   └── empty-loading-error-states.md
├── 09-testing/
│   ├── test-plan.md
│   ├── test-strategy.md
│   ├── test-scenarios.md
│   ├── test-cases.md
│   ├── test-data.md
│   ├── unit-test-report.md
│   ├── integration-test-report.md
│   ├── e2e-test-report.md
│   ├── manual-test-checklist.md
│   ├── defect-report.md
│   ├── rtm.md
│   └── test-summary-report.md
├── 10-deployment/
│   ├── deployment-guide.md
│   ├── environment-setup.md
│   ├── env-variables.md
│   ├── ci-cd.md
│   ├── docker.md
│   ├── server-setup.md
│   ├── release-checklist.md
│   ├── rollback-plan.md
│   └── monitoring-logging.md
├── 11-operations/
│   ├── operations-guide.md
│   ├── admin-guide.md
│   ├── maintenance-guide.md
│   ├── troubleshooting.md
│   ├── logging-guide.md
│   ├── monitoring-guide.md
│   ├── incident-response.md
│   └── support-process.md
└── 12-handover/
    ├── handover-document.md
    ├── project-summary.md
    ├── known-issues.md
    ├── future-improvements.md
    ├── credentials-handover.md
    ├── repository-guide.md
    ├── developer-onboarding.md
    └── final-deliverables.md
```
