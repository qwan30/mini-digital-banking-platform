# Document Control

| Field | Value |
|---|---|
| Project | Mini Digital Banking Platform |
| Documentation Version | 0.1 |
| Last Updated | 2026-05-21 |
| Status | In Review |

## Ownership

| Role | Owner | Responsibility |
|---|---|---|
| Product Owner | TBD | Business scope, release acceptance |
| Tech Lead | TBD | Architecture, API, database, quality gates |
| QA Owner | TBD | Test strategy, RTM, release evidence |
| Maintainer | TBD | Deployment, operations, handover |

## Change Management

1. Update the structured document under `docs/<area>/`.
2. Preserve traceable IDs where possible.
3. Cross-link affected requirements, flows, APIs, database objects, and tests.
4. Mark unverified items as `Assumption`, `TBD`, or `Open Question`.
5. Keep legacy numbered docs for reference unless explicitly retired.

## Review Checklist

| Check | Required |
|---|---:|
| IDs are stable and unique | Yes |
| API docs match controller paths | Yes |
| Database docs match Flyway migrations | Yes |
| Requirements map to tests | Yes |
| Secrets are not exposed | Yes |
| Open questions are visible | Yes |

