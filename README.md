# Mini Digital Banking Platform

Mini Digital Banking Platform is a Spring Boot and Next.js banking application
with a repository-level agent harness installed from
`hoangnb24/harness-experimental`.

The application is not a blank scaffold. It already contains backend modules,
frontend code, docs, tests, and known quality gates. Use the harness files to
keep product truth, implementation work, and validation evidence aligned.

## Start Here

| Area | Path |
| --- | --- |
| Agent operating guide | `AGENTS.md` |
| Documentation index | `docs/README.md` |
| Master roadmap | `docs/00-overview/master-roadmap.md` |
| Current implementation status | `docs/00-overview/current-implementation-status.md` |
| Harness workflow | `docs/HARNESS.md` |
| Feature intake | `docs/FEATURE_INTAKE.md` |
| Test matrix | `docs/TEST_MATRIX.md` |

## Project Structure

```text
app/
  backend/     Spring Boot modular monolith
  frontend/    Next.js React application
docs/          Product, architecture, API, UI, testing, and handover docs
scripts/       Utility scripts and harness script notes
```

## Installed Harness Files

The harness adds:

- `AGENTS.md` as the agent entrypoint.
- `docs/HARNESS.md` for the human-agent operating model.
- `docs/FEATURE_INTAKE.md` for tiny, normal, and high-risk work
  classification.
- `docs/TEST_MATRIX.md` for behavior-to-proof tracking.
- `docs/decisions/`, `docs/stories/`, and `docs/templates/` for durable
  decisions, story packets, and reusable workflow templates.

## Working Rule

Before changing code, read the current implementation status and the affected
contract docs. After changing behavior, update the relevant docs, story
evidence, and validation matrix in the same slice.
