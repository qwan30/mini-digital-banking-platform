# Engineering Metrics Reference

**Status:** source-derived metrics reference for the 2026-06-17 documentation refresh.

Use this file for README, portfolio, and review metrics only when the metric source is listed. Do not present targets, future work, or dated test results as freshly rerun evidence.

| Metric | Type | Source | Status |
| --- | --- | --- | --- |
| Backend Maven modules | Current verified | `app/backend/pom.xml` | 5 modules: `domain`, `infrastructure`, `application`, `controller`, `start` |
| Backend controller files | Current verified | `app/backend/controller/src/main/java` | 20 Java files |
| Backend method-level mappings | Current verified | `app/backend/controller/src/main/java` | 15 `@GetMapping`, `@PostMapping`, `@PutMapping`, `@PatchMapping`, and `@DeleteMapping` annotations |
| Flyway migrations | Current verified | `app/backend/infrastructure/src/main/resources/db/migration` | 7 migrations, `V1` through `V7` |
| Frontend pages | Current verified | `app/frontend/src/app` | 11 `page.tsx` files |
| Frontend route/layout/API route files | Current verified | `app/frontend/src/app` | 14 files named `page.tsx`, `layout.tsx`, or `route.ts` |
| Backend test files | Current verified | `app/backend` | 45 Java test files outside `target/` |
| Frontend unit/component test files | Current verified | `app/frontend/src` | 13 test files |
| Playwright specs | Current verified | `app/frontend/e2e` | 4 spec files |
| GitHub Actions workflows | Current verified | `.github/workflows` | 3 workflow files: `ci.yml`, `docker.yml`, `frontend-ci.yml` |
| Full backend verify gate | Dated evidence | `docs/00-overview/current-implementation-status.md` | Passed on 2026-05-25: 224 tests, 0 failures, 0 errors |
| Frontend unit gate | Dated evidence | `docs/00-overview/current-implementation-status.md` | Passed on 2026-05-25: 13 files, 69 tests |
| Mocked Playwright gate | Dated evidence | `docs/00-overview/current-implementation-status.md` | Passed on 2026-05-25: 9 tests |
| Docker Compose smoke | Dated evidence | `docs/00-overview/current-implementation-status.md` | Passed on 2026-05-25 with PostgreSQL, backend, and frontend healthy |
| GitNexus graph size | Current verified | `npx.cmd gitnexus status`, `mcp__gitnexus.list_repos` | 1,514 files, 7,437 nodes, 11,833 edges, 161 clusters, 225 flows |

## Maintenance

Update this file after controller, migration, frontend route, test, workflow, or GitNexus index changes.
