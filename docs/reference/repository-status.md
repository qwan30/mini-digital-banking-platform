# Repository Status

**Status refresh:** 2026-06-17.
**Scope:** Git state, GitNexus index state, source-derived metrics, release-readiness label, and validation evidence.

## Current Git State

| Check | Result |
| --- | --- |
| Branch | `master` |
| HEAD at refresh | Current docs refresh branch head at validation time; verify with `git log -1 --oneline`. |
| HEAD subject at refresh | Documentation refresh commit sequence; verify with `git log -1 --pretty=%s`. |
| Remote | `https://github.com/thanhquan3010/mini-digital-banking-platform.git` |
| Working tree at refresh | Existing unrelated dirt was present before this docs execution: `reference/microservice-fintech` and `.codegraph/`. Preserve unrelated local changes. |

## GitNexus State

| Check | Result |
| --- | --- |
| Repository | `D:\projects\mini-digital-banking-platform` |
| Indexed commit | Current `HEAD` at the 2026-06-17 `npx.cmd gitnexus status` check |
| Freshness | Up to date on 2026-06-17 after `npx.cmd gitnexus analyze . --index-only` |
| Indexed files | 1,514 |
| Graph nodes | 7,437 |
| Graph edges | 11,833 |
| Clusters | 161 |
| Execution flows | 225 |
| Embeddings | 0 |

## Source-Derived Metrics

| Metric | Current value | Verification source |
| --- | ---: | --- |
| Backend Maven modules | 5 | `app/backend/pom.xml` |
| Controller Java files | 20 | `app/backend/controller/src/main/java` |
| Method-level controller mappings | 15 | `rg "@(GetMapping|PostMapping|PutMapping|PatchMapping|DeleteMapping)\b"` |
| Flyway migrations | 7 | `app/backend/infrastructure/src/main/resources/db/migration` |
| Frontend page files | 11 | `app/frontend/src/app/**/page.tsx` |
| Frontend page/layout/route files | 14 | `app/frontend/src/app` |
| Backend test files | 45 | `app/backend/**/*Test.java`, `app/backend/**/*IT.java` outside `target/` |
| Frontend unit/component test files | 13 | `app/frontend/src/**/*.test.ts`, `app/frontend/src/**/*.test.tsx` |
| Playwright specs | 4 | `app/frontend/e2e/*.spec.ts` |
| GitHub Actions workflows | 3 | `.github/workflows` |

## Release-Readiness Label

**Current label: Phase 1 local verification complete with documented follow-ups.**

The latest recorded full local pass is dated 2026-05-25 in `docs/00-overview/current-implementation-status.md`: backend `mvn verify`, frontend lint/type/unit/build, mocked Playwright, Docker Compose smoke, and real-stack Playwright passed. Hosted GitHub Actions run evidence was not observed from this workspace.

## Known Follow-Ups

| Follow-up | Current stance |
| --- | --- |
| Database currency hardening | Domain and application enforce VND-only; schema check constraint remains a hardening option. |
| Admin frontend | Backend admin user/account/status APIs exist; frontend admin pages are not present in `app/frontend/src/app`. |
| Audit-log read endpoint | Dedicated audit writes exist; admin audit-log read endpoint remains planned. |
| Frontend refresh/logout client | Backend supports refresh/logout; current frontend auth client exposes login/register. |
| Hosted CI evidence | Workflow files exist; hosted run result must be checked on GitHub before claiming a remote green run. |
