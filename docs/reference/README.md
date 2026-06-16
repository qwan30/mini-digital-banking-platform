# Reference Documents

This folder stores source-derived evidence that supports the main documentation set. These files are not a new source-of-truth hierarchy; they support `docs/00-overview/master-roadmap.md`, `docs/00-overview/current-implementation-status.md`, and `docs/TEST_MATRIX.md`.

## Documents

| Document | Purpose |
| --- | --- |
| [repository-status.md](repository-status.md) | Git state, GitNexus state, release label, and validation snapshot |
| [engineering-metrics.md](engineering-metrics.md) | Source-derived current metrics and dated validation metrics |
| [gitnexus-codebase-scan.md](gitnexus-codebase-scan.md) | GitNexus graph scan, queries, and code anchors |

## Maintenance Rules

- Refresh these files after route, API, migration, test, workflow, or README claim changes.
- Separate current source counts from dated validation results.
- Do not present local Docker, local tests, or generated demo data as hosted production evidence.
- When source and docs conflict, use source plus executable tests as the correction path and update the affected source-of-truth docs.
