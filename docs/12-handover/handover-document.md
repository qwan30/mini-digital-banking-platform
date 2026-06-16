# Handover Document

| Field | Value |
|---|---|
| Project | Mini Digital Banking Platform |
| Repository Root | `D:\projects\mini-digital-banking-platform` |
| Status | In Review |

## Deliverables

| Deliverable | Location |
|---|---|
| Backend source | `app/backend` |
| Frontend source | `app/frontend` |
| Database migrations | `app/backend/infrastructure/src/main/resources/db/migration` |
| CI workflows | `.github/workflows` |
| Docker stack | `docker-compose.yml`, `Dockerfile`, `app/frontend/Dockerfile` |
| Structured docs | `docs/00-overview` through `docs/12-handover` |
| Current implementation status | `docs/00-overview/current-implementation-status.md` |
| Detailed business/product/API/architecture/test/deployment docs | Topic folders under `docs/01-business` through `docs/10-deployment` |
| Detailed frontend specs | `docs/08-ui-ux/frontend-specs` |
| Postman collection | `docs/05-api/postman/MiniBank.postman_collection.json` |

## Onboarding Steps

1. Read [../00-overview/project-context.md](../00-overview/project-context.md).
2. Read [../04-architecture/architecture.md](../04-architecture/architecture.md).
3. Read [../05-api/api-contract.md](../05-api/api-contract.md).
4. Run backend and frontend commands from [../10-deployment/deployment-guide.md](../10-deployment/deployment-guide.md).
5. Execute tests from [../09-testing/test-plan.md](../09-testing/test-plan.md).
6. Review [../00-overview/current-implementation-status.md](../00-overview/current-implementation-status.md) and [known-issues.md](known-issues.md) before release work.

## Credentials Handover

No real credentials should be stored in this repository. Use environment variables documented in [../10-deployment/env-variables.md](../10-deployment/env-variables.md).
