# A-Z Handover Path

| Step | Reader Question | Primary Docs | Expected Output |
|---|---|---|---|
| A | What is this project and who is it for? | [project-context.md](project-context.md), [../01-business/brd.md](../01-business/brd.md) | Clear product/business context |
| B | What decisions govern the project? | [decision-log.md](decision-log.md) | Stable decisions and remaining open decisions |
| C | What must the system do? | [../03-requirements/srs.md](../03-requirements/srs.md), [../03-requirements/functional-requirements.md](../03-requirements/functional-requirements.md), [../03-requirements/use-case-diagram.md](../03-requirements/use-case-diagram.md) | Functional and non-functional target spec plus actor/use-case diagram |
| D | What banking rules matter? | [../01-business/business-rules.md](../01-business/business-rules.md), [../07-flows/end-to-end-business-flow.md](../07-flows/end-to-end-business-flow.md) | Account, ledger, money movement, and admin rules |
| E | How should the system be built? | [../04-architecture/architecture.md](../04-architecture/architecture.md), [../04-architecture/domain-class-diagram.md](../04-architecture/domain-class-diagram.md), [../04-architecture/security-architecture.md](../04-architecture/security-architecture.md) | Module, class, security, and future architecture guidance |
| F | What API should the frontend and tests use? | [../05-api/api-contract.md](../05-api/api-contract.md), [../05-api/api-ui-contract-matrix.md](../05-api/api-ui-contract-matrix.md), [../05-api/openapi.yaml](../05-api/openapi.yaml) | Executable API contract |
| G | What UI should exist? | [../08-ui-ux/screen-list.md](../08-ui-ux/screen-list.md), [../08-ui-ux/wireframe-spec.md](../08-ui-ux/wireframe-spec.md) | Screen inventory and detailed UI behavior |
| H | How do we prove quality? | [../09-testing/test-plan.md](../09-testing/test-plan.md), [../09-testing/test-summary-report.md](../09-testing/test-summary-report.md) | Test commands and evidence |
| I | How does the reviewer run it? | [../10-deployment/deployment-guide.md](../10-deployment/deployment-guide.md), [../12-handover/developer-onboarding.md](../12-handover/developer-onboarding.md) | Docker Compose demo path |
| J | What diagrams support review? | [diagram-index.md](diagram-index.md), [../07-flows/sequence-diagrams.md](../07-flows/sequence-diagrams.md), [../07-flows/activity-diagrams.md](../07-flows/activity-diagrams.md) | Complete Mermaid diagram map |
| K | What remains for future phases? | [gap-remediation-roadmap.md](gap-remediation-roadmap.md), [../12-handover/future-improvements.md](../12-handover/future-improvements.md) | Roadmap beyond Phase 1 |
