# Documentation And README Refresh Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Refresh the Mini Digital Banking Platform documentation and README so they match the current codebase, GitNexus scan, validation evidence, and the richer documentation style used by `D:\projects\hospital-management-system`.

**Architecture:** This is a documentation-only high-risk lane because it changes public project truth across product docs, API docs, validation docs, and README claims. The implementation must use source-derived evidence first, keep the existing source-of-truth hierarchy unchanged, and add `docs/reference/` only as an evidence/reference lane, not as a replacement for `docs/00-overview/master-roadmap.md` or `docs/00-overview/current-implementation-status.md`.

**Tech Stack:** Java 17, Spring Boot 3.3.5, Maven multi-module backend, PostgreSQL 15, Flyway, Next.js 16.2.4, React 19.2.4, TypeScript, Vitest, Playwright, Docker Compose, GitHub Actions, GitNexus.

---

## Scope Check

**Intake classification:** Maintenance request plus harness/documentation improvement.

**Lane:** High-risk documentation lane.

**Reason:** The refresh touches public contracts, validation evidence, architecture claims, API/UI truth, security/audit statements, and README portfolio positioning across multiple product domains.

**No behavior change:** Do not change Java, TypeScript, SQL migrations, workflow behavior, auth behavior, API response shape, UI routes, or Docker runtime behavior in this plan. Every edit is documentation, navigation, evidence, or README correction.

**HMS reference style learned:**

- Root README starts with badge/status framing, one-paragraph product value, status callout, documentation links, architecture decisions, technical challenges, diagrams, feature/business value table, verified metrics, module architecture, quick start, testing, documentation map, and security notes.
- `docs/README.md` has status/date, quick access, category-by-category document map, canonical rules, and maintenance rules.
- `docs/reference/` stores source-derived artifacts such as repository status, engineering metrics, GitNexus scan, evidence sheet, route inventory, and role/screen/API matrix.
- Strong claims are explicitly separated from missing or dated evidence.

**Current MiniBank evidence captured before planning:**

| Evidence | Current value |
| --- | --- |
| GitNexus repository | `mini-digital-banking-platform` |
| GitNexus indexed commit | `d855dc4b9618b0492582a60facefc99836bc576d` |
| GitNexus status | Up to date on 2026-06-16 |
| GitNexus graph | 1,509 files, 7,319 nodes, 11,674 edges, 161 clusters, 225 flows |
| Branch | `master` |
| HEAD short SHA | `d855dc4` |
| HEAD subject | `demo to update` |
| Remote | `https://github.com/thanhquan3010/mini-digital-banking-platform.git` |
| Backend modules | 5: `domain`, `infrastructure`, `application`, `controller`, `start` |
| Controller Java files | 20 under `app/backend/controller/src/main/java` |
| Method-level controller mappings | 15 |
| Flyway migrations | 7: `V1` through `V7` |
| Frontend pages | 11 `page.tsx` files |
| Frontend route/layout files | 14 `page.tsx`, `layout.tsx`, and `route.ts` files |
| Backend test files | 45 `*Test.java` and `*IT.java` files outside `target/` |
| Frontend test files | 13 `*.test.ts` and `*.test.tsx` files |
| Playwright specs | 4 files under `app/frontend/e2e` |
| GitHub workflows | 3: `ci.yml`, `docker.yml`, `frontend-ci.yml` |

**Current drift to correct:**

| Drift | Evidence | Correct documentation stance |
| --- | --- | --- |
| `docs/02-product/prd.md` release criteria still says backend full test, frontend lint/build, Docker smoke, OpenAPI, real-stack E2E are blocked or in progress. | `docs/00-overview/current-implementation-status.md` records these as passed on 2026-05-25. | Update PRD release criteria to verified-local for recorded gates, with hosted GitHub Actions still not observed. |
| `docs/01-business/brd.md` says admin/back-office is out of scope unless added later. | `AdminController`, `AdminServiceImpl`, admin tests, and docs show backend admin framework exists. | Update scope: backend admin user/account/status framework is in scope; admin frontend and audit-log read endpoint remain open. |
| `docs/08-ui-ux/screen-list.md` lists `src/app/(admin)/*` routes that do not exist in `app/frontend/src/app`. | Source route inventory has no `app/frontend/src/app/(admin)` directory. | Mark admin frontend screens as planned contract targets, not implemented runtime pages. |
| `app/backend/README.md` has stale Java-version and account-history endpoint wording. | `app/backend/pom.xml` compiles Java 17; `TransactionController` exposes `GET /api/v1/accounts/{id}/transactions`. | Correct backend README to Java 17 and current endpoint paths. |
| `app/frontend/README.md` overstates backend API coverage and points to stale design-doc paths. | Frontend client exposes customer workflows; backend refresh/logout/admin/audit-read coverage is not fully consumed by frontend; referenced paths are not current. | Reword as customer workflow frontend; admin UI and audit read remain pending. Link to `docs/08-ui-ux/`. |
| Root `README.md` is minimal compared with HMS style. | HMS root README uses portfolio-oriented docs, metrics, quick start, diagrams, and status. | Rewrite root README in that style with MiniBank-specific evidence and no invented production, adoption, or hosted CI claims. |

## File Structure

### Create

- `docs/reference/README.md` - reference lane index and maintenance rules.
- `docs/reference/repository-status.md` - Git state, GitNexus state, current metrics, release label, and validation snapshot.
- `docs/reference/engineering-metrics.md` - source-derived current-vs-evidence metrics.
- `docs/reference/gitnexus-codebase-scan.md` - GitNexus scan commands, graph findings, source anchors, and query list.

### Modify

- `README.md` - rewrite in HMS-inspired portfolio/readme structure with MiniBank content.
- `app/backend/README.md` - correct tech stack, endpoints, verification commands, and backend scope.
- `app/frontend/README.md` - correct implemented frontend scope, docs links, and validation commands.
- `docs/README.md` - add quick access/status, reference lane, canonical rules, and maintenance rules.
- `docs/00-overview/current-implementation-status.md` - add 2026-06-16 GitNexus/source refresh evidence while preserving 2026-05-25 pass evidence unless tests are rerun.
- `docs/00-overview/master-roadmap.md` - update `Last updated`, milestone wording, and remaining gaps to match current status.
- `docs/01-business/brd.md` - correct admin scope and known evidence boundaries.
- `docs/02-product/prd.md` - align release criteria with current implementation status.
- `docs/03-requirements/srs.md` - align requirement summary status and open questions with implemented refresh/logout/admin/audit writes.
- `docs/04-architecture/architecture.md` - add source-derived architecture metrics and GitNexus anchors without changing architecture direction.
- `docs/05-api/api-contract.md` - remove stale filter placeholder wording, clarify API-016 as planned, and align admin endpoints with source.
- `docs/05-api/api-ui-contract-matrix.md` - separate backend admin contract from missing frontend admin routes.
- `docs/08-ui-ux/screen-list.md` - correct implemented vs planned route inventory.
- `docs/09-testing/test-plan.md` - add exact current validation commands and evidence dating rule.
- `docs/TEST_MATRIX.md` - add reference to GitNexus/source refresh and keep test evidence dates explicit.
- `docs/HARNESS_BACKLOG.md` - add one proposed harness item for a repeatable docs evidence refresh script.

### Do Not Modify

- `app/backend/**/*.java`
- `app/frontend/src/**/*`
- `app/backend/infrastructure/src/main/resources/db/migration/*.sql`
- `.github/workflows/*.yml`
- `docker-compose.yml`
- `reference/microservice-fintech`
- `.codegraph/`
- `.gitnexus/`

## Task 1: Lock The Evidence Baseline

**Files:**
- Create: `docs/reference/README.md`
- Create: `docs/reference/repository-status.md`
- Create: `docs/reference/engineering-metrics.md`
- Create: `docs/reference/gitnexus-codebase-scan.md`
- Modify: `docs/HARNESS_BACKLOG.md`

- [ ] **Step 1: Confirm the repo and dirty worktree before editing docs**

Run:

```powershell
git status --short
git rev-parse --abbrev-ref HEAD
git rev-parse --short HEAD
git log -1 --pretty=%s
npx.cmd gitnexus status
```

Expected:

```text
git status shows only pre-existing unrelated dirt plus the docs files you create during this plan.
Branch is master.
HEAD short SHA is d855dc4 unless new commits were made after this plan.
GitNexus status is up to date for mini-digital-banking-platform.
```

- [ ] **Step 2: Recompute source metrics**

Run:

```powershell
$backendModules = ([xml](Get-Content -Raw 'app/backend/pom.xml')).project.modules.module.Count
$controllerFiles = (Get-ChildItem -Recurse -File 'app/backend/controller/src/main/java' -Filter '*.java').Count
$mappings = (rg -n '@(GetMapping|PostMapping|PutMapping|PatchMapping|DeleteMapping)\b' app/backend/controller/src/main/java | Measure-Object).Count
$migrations = (Get-ChildItem -File 'app/backend/infrastructure/src/main/resources/db/migration' -Filter '*.sql').Count
$frontendPages = (Get-ChildItem -Recurse -File 'app/frontend/src/app' -Filter 'page.tsx').Count
$frontendRouteFiles = (Get-ChildItem -Recurse -File 'app/frontend/src/app' | Where-Object { $_.Name -in @('page.tsx','layout.tsx','route.ts') }).Count
$backendTests = (Get-ChildItem -Recurse -File 'app/backend' -Include '*Test.java','*IT.java' | Where-Object { $_.FullName -notmatch '\\target\\' }).Count
$frontendTests = (Get-ChildItem -Recurse -File 'app/frontend/src' -Include '*.test.ts','*.test.tsx' | Where-Object { $_.FullName -notmatch '\\node_modules\\' }).Count
$playwrightSpecs = (Get-ChildItem -Recurse -File 'app/frontend/e2e' -Filter '*.spec.ts').Count
$workflows = (Get-ChildItem -File '.github/workflows').Count
[pscustomobject]@{
  BackendModules=$backendModules
  ControllerFiles=$controllerFiles
  MethodMappings=$mappings
  FlywayMigrations=$migrations
  FrontendPages=$frontendPages
  FrontendRouteFiles=$frontendRouteFiles
  BackendTestFiles=$backendTests
  FrontendTestFiles=$frontendTests
  PlaywrightSpecs=$playwrightSpecs
  GithubWorkflows=$workflows
} | Format-List
```

Expected values if no source changed:

```text
BackendModules     : 5
ControllerFiles    : 20
MethodMappings     : 15
FlywayMigrations   : 7
FrontendPages      : 11
FrontendRouteFiles : 14
BackendTestFiles   : 45
FrontendTestFiles  : 13
PlaywrightSpecs    : 4
GithubWorkflows    : 3
```

- [ ] **Step 3: Run GitNexus source queries**

Run:

```powershell
npx.cmd gitnexus query "auth register login refresh logout JWT refresh token audit logging security config frontend auth client" -r mini-digital-banking-platform -g "Find auth/session documentation anchors" -c "Documentation refresh"
npx.cmd gitnexus query "account create list detail owner access account type VND account controller frontend account pages" -r mini-digital-banking-platform -g "Find account lifecycle anchors" -c "Documentation refresh"
npx.cmd gitnexus query "deposit withdraw transfer ledger idempotency transactions balance pessimistic locking audit" -r mini-digital-banking-platform -g "Find money movement anchors" -c "Documentation refresh"
npx.cmd gitnexus query "admin users accounts account status audit log role admin frontend admin pages" -r mini-digital-banking-platform -g "Find admin and audit anchors" -c "Documentation refresh"
```

Expected source anchors:

```text
AuthController, AuthServiceImpl, SecurityConfig, AuthControllerTest, AuthServiceImplTest
AccountController, AccountServiceImpl, AccountServiceImplTest, AccountTest
TransactionController, TransactionServiceImpl, TransferController, TransferServiceImpl, AccountJpaRepository.findByIdForUpdate, TransactionConcurrencyIT, TransferIdempotencyIT
AdminController, AdminServiceImpl, SecurityConfigTest, AdminControllerTest, AuditLogRepositoryIT, MigrationSmokeIT
```

- [ ] **Step 4: Create `docs/reference/README.md`**

Create this exact document:

```markdown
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
```

- [ ] **Step 5: Create `docs/reference/repository-status.md`**

Create this exact document, updating only the command output fields if Step 1 produced new values:

```markdown
# Repository Status

**Status refresh:** 2026-06-16.
**Scope:** Git state, GitNexus index state, source-derived metrics, release-readiness label, and validation evidence.

## Current Git State

| Check | Result |
| --- | --- |
| Branch | `master` |
| HEAD at refresh | `d855dc4` |
| HEAD subject at refresh | `demo to update` |
| Remote | `https://github.com/thanhquan3010/mini-digital-banking-platform.git` |
| Working tree at refresh | Existing unrelated dirt was present before this docs plan: `reference/microservice-fintech` and `.codegraph/`. Preserve unrelated local changes. |

## GitNexus State

| Check | Result |
| --- | --- |
| Repository | `D:\projects\mini-digital-banking-platform` |
| Indexed commit | `d855dc4b9618b0492582a60facefc99836bc576d` |
| Freshness | Up to date on 2026-06-16 |
| Indexed files | 1,509 |
| Graph nodes | 7,319 |
| Graph edges | 11,674 |
| Clusters | 161 |
| Execution flows | 225 |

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
| Hosted CI evidence | Workflow files exist; hosted run result must be checked on GitHub before claiming a remote green run. |
```

- [ ] **Step 6: Create `docs/reference/engineering-metrics.md`**

Create this exact document:

```markdown
# Engineering Metrics Reference

**Status:** source-derived metrics reference for the 2026-06-16 documentation refresh.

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
| GitNexus graph size | Current verified | `npx.cmd gitnexus status`, `npx.cmd gitnexus list` | 1,509 files, 7,319 nodes, 11,674 edges, 161 clusters, 225 flows |

## Maintenance

Update this file after controller, migration, frontend route, test, workflow, or GitNexus index changes.
```

- [ ] **Step 7: Create `docs/reference/gitnexus-codebase-scan.md`**

Create this exact document:

```markdown
# GitNexus Codebase Scan

**Status:** code-intelligence snapshot for committed `HEAD` plus source metrics refreshed on 2026-06-16.
**Primary source:** GitNexus index for `mini-digital-banking-platform`, verified with source, config, and test inventories.

## 1. GitNexus Index

| Field | Current value |
| --- | --- |
| Repository | `D:\projects\mini-digital-banking-platform` |
| Indexed commit | `d855dc4b9618b0492582a60facefc99836bc576d` |
| Index freshness | Up to date with current commit on 2026-06-16 |
| Indexed files | 1,509 |
| Graph nodes | 7,319 |
| Graph edges | 11,674 |
| Clusters | 161 |
| Execution flows | 225 |
| Embeddings | 0 |

## 2. Current Architecture Shape

The backend is a five-module Maven reactor:

```text
controller -> application -> domain
infrastructure -> domain
start -> domain + infrastructure + application + controller
```

Key runtime boundaries:

| Area | Current source of truth |
| --- | --- |
| Spring Boot composition root | `app/backend/start` |
| Domain model and repository ports | `app/backend/domain` |
| Use-case services | `app/backend/application` |
| JPA adapters and Flyway migrations | `app/backend/infrastructure` |
| REST controllers and security config | `app/backend/controller` |
| Canonical frontend | `app/frontend` |
| Local stack | `docker-compose.yml` |

## 3. Graph Findings

GitNexus query and context passes show these central surfaces:

| Surface | Evidence |
| --- | --- |
| Authentication | `AuthController` exposes register, login, refresh, and logout. `AuthServiceImpl` owns token/session behavior. |
| Security | `SecurityConfig` protects `/api/v1/admin/**` with `ROLE_ADMIN` and configures JWT-based API access. |
| Accounts | `AccountController` exposes account create, list, and detail; `AccountServiceImpl` enforces ownership. |
| Money movement | `TransactionController` exposes deposit, withdraw, and history; `TransferController` exposes transfer with `X-Idempotency-Key`. |
| Ledger and locking | `TransactionServiceImpl`, `TransferServiceImpl`, and `AccountJpaRepository.findByIdForUpdate` are central to balance mutation. |
| Admin framework | `AdminController` exposes list users, list accounts, and account status change with reason. |
| Audit logging | `AuditServiceImpl`, `AuditLogRepositoryAdapter`, and `V7__create_audit_log.sql` support dedicated audit writes. |
| Frontend customer workflows | `app/frontend/src/app/(auth)`, `app/frontend/src/app/(protected)`, `accountApi`, `transactionApi`, and `TransferForm` cover customer banking routes. |
| Contract verification | `OpenApiContractTest` checks auth, account, transaction, transfer, admin, and error schemas. |

## 4. Verification Commands

```powershell
npx.cmd gitnexus status
npx.cmd gitnexus query "auth register login refresh logout JWT refresh token audit logging security config frontend auth client" -r mini-digital-banking-platform
npx.cmd gitnexus query "account create list detail owner access account type VND account controller frontend account pages" -r mini-digital-banking-platform
npx.cmd gitnexus query "deposit withdraw transfer ledger idempotency transactions balance pessimistic locking audit" -r mini-digital-banking-platform
npx.cmd gitnexus query "admin users accounts account status audit log role admin frontend admin pages" -r mini-digital-banking-platform
npx.cmd gitnexus context AuthController -r mini-digital-banking-platform -f app/backend/controller/src/main/java/com/minibank/controller/api/auth/AuthController.java --content
npx.cmd gitnexus context AccountController -r mini-digital-banking-platform -f app/backend/controller/src/main/java/com/minibank/controller/api/account/AccountController.java --content
npx.cmd gitnexus context TransactionController -r mini-digital-banking-platform -f app/backend/controller/src/main/java/com/minibank/controller/api/transaction/TransactionController.java --content
npx.cmd gitnexus context TransferController -r mini-digital-banking-platform -f app/backend/controller/src/main/java/com/minibank/controller/api/transfer/TransferController.java --content
npx.cmd gitnexus context AdminController -r mini-digital-banking-platform -f app/backend/controller/src/main/java/com/minibank/controller/api/admin/AdminController.java --content
```

## 5. Source Anchors

| Area | Primary anchors |
| --- | --- |
| Auth API | `app/backend/controller/src/main/java/com/minibank/controller/api/auth/AuthController.java` |
| Auth service | `app/backend/application/src/main/java/com/minibank/application/user/AuthServiceImpl.java` |
| Security | `app/backend/controller/src/main/java/com/minibank/controller/shared/config/SecurityConfig.java` |
| Accounts API | `app/backend/controller/src/main/java/com/minibank/controller/api/account/AccountController.java` |
| Money movement API | `app/backend/controller/src/main/java/com/minibank/controller/api/transaction/TransactionController.java`, `app/backend/controller/src/main/java/com/minibank/controller/api/transfer/TransferController.java` |
| Balance mutation services | `app/backend/application/src/main/java/com/minibank/application/transaction/TransactionServiceImpl.java`, `app/backend/application/src/main/java/com/minibank/application/transfer/TransferServiceImpl.java` |
| Pessimistic lock adapter | `app/backend/infrastructure/src/main/java/com/minibank/infrastructure/account/AccountJpaRepository.java` |
| Admin API | `app/backend/controller/src/main/java/com/minibank/controller/api/admin/AdminController.java` |
| Audit persistence | `app/backend/infrastructure/src/main/resources/db/migration/V7__create_audit_log.sql` |
| Frontend API clients | `app/frontend/src/api/auth.api.ts`, `app/frontend/src/api/account.api.ts`, `app/frontend/src/api/transaction.api.ts` |
| Frontend route inventory | `app/frontend/src/app/**/page.tsx` |
| Backend integration tests | `app/backend/start/src/test/java/com/minibank/start` |
| Frontend browser tests | `app/frontend/e2e` |
```

- [ ] **Step 8: Add harness backlog proposal**

Append this exact item under `## Items` in `docs/HARNESS_BACKLOG.md`:

```markdown
## Missing Harness Capability

### Title

Repeatable GitNexus-backed documentation evidence refresh.

### Discovered While

2026-06-16 documentation and README refresh planning.

### Current Pain

Source metrics, GitNexus index status, README claims, and validation evidence are refreshed manually across several docs. Manual refresh increases documentation drift risk.

### Suggested Improvement

Add a script that writes current source metrics and GitNexus status to a generated evidence file, then prints the docs that need review.

### Risk

normal

### Status

proposed
```

- [ ] **Step 9: Commit reference evidence docs**

Run:

```powershell
git add docs/reference/README.md docs/reference/repository-status.md docs/reference/engineering-metrics.md docs/reference/gitnexus-codebase-scan.md docs/HARNESS_BACKLOG.md
git commit -m "docs: add source-backed reference evidence"
```

Expected:

```text
A commit is created for the reference evidence docs and harness backlog proposal.
Unrelated pre-existing dirt remains untouched.
```

## Task 2: Align Source-Of-Truth Product Docs

**Files:**
- Modify: `docs/00-overview/current-implementation-status.md`
- Modify: `docs/00-overview/master-roadmap.md`
- Modify: `docs/01-business/brd.md`
- Modify: `docs/02-product/prd.md`
- Modify: `docs/03-requirements/srs.md`
- Modify: `docs/TEST_MATRIX.md`

- [ ] **Step 1: Update `docs/00-overview/current-implementation-status.md` header**

Change the header table to:

```markdown
| Field | Value |
|---|---|
| Project | Mini Digital Banking Platform |
| Scan date | 2026-06-16 |
| Scan source | Live repository code, GitNexus index, config, tests, generated reports, and dated validation docs |
| Scope | `app/backend`, `app/frontend`, `.github/workflows/`, `docker-compose.yml`, `docs/`, GitNexus repo `mini-digital-banking-platform` |
```

Add this row to `## Completed Areas`:

```markdown
| GitNexus code intelligence baseline | Repository is indexed and current at commit `d855dc4`; graph has 1,509 files, 7,319 nodes, 11,674 edges, 161 clusters, and 225 flows. | `npx.cmd gitnexus status`, `npx.cmd gitnexus list`, [../reference/gitnexus-codebase-scan.md](../reference/gitnexus-codebase-scan.md). |
```

Keep the 2026-05-25 pass dates for test gates unless the executor reruns those exact gates and records new output.

- [ ] **Step 2: Update incomplete/divergent areas in current status**

Ensure `## Incomplete Or Divergent Areas` contains these rows:

```markdown
| Area | Current State | Required Follow-Up |
|---|---|---|
| Backend currency hardening | Domain/application account creation enforces VND-only, but the database schema has no currency check constraint. | Decide whether to add a schema check or keep domain/API enforcement as Phase 1 scope. |
| Admin/back-office frontend and audit access | Backend admin user/account/status endpoints and audit writes exist; no `app/frontend/src/app/(admin)` pages exist, and a dedicated admin audit-log read endpoint remains planned. | Implement frontend admin alignment and admin audit-log endpoint after API contract is expanded. |
| Frontend refresh/logout client coverage | Backend refresh/logout endpoints exist; current `app/frontend/src/api/auth.api.ts` exposes login/register only. | Add frontend refresh/logout client coverage before claiming complete session lifecycle in the UI. |
| GitHub CI run evidence | CI workflow files exist, but no hosted GitHub Actions run was observed from this workspace. | Check the next PR/push run and archive the result if required for release evidence. |
```

- [ ] **Step 3: Update master roadmap metadata and milestones**

In `docs/00-overview/master-roadmap.md`, set:

```markdown
| Last updated | 2026-06-16 |
```

Update milestone rows to these statuses:

```markdown
| M1 | Modular monolith business core | Verified locally | Auth, accounts, ledger, deposit, withdraw, transfer, account type, VND domain/API enforcement, and ownership rules exist with recorded green backend evidence; database currency check remains optional hardening. |
| M2 | API/UI contract completion | Verified locally with follow-ups | Core API docs, OpenAPI, Postman, and frontend clients align for customer banking flows; frontend refresh/logout and admin UI coverage remain follow-ups. |
| M3 | Admin/back-office framework | In Progress | Backend admin user/account/status endpoints, permissions, and audit writes are implemented; frontend admin screens and admin audit-log read endpoint are not implemented. |
| M4 | Security baseline | In Progress | Password hashing, JWT, ownership, validation, safe errors, refresh/logout, admin role enforcement, audit writes, and correlation IDs have code/tests; rate limiting remains incomplete. |
| M5 | Frontend quality | Verified locally with scope limits | Customer frontend routes, unit tests, mocked E2E, accessibility, responsive checks, and real-stack evidence are recorded green; admin UI is not present. |
| M6 | Docker Compose demo release | Verified locally | Compose build/start, health checks, smoke script, and real-stack E2E passed on 2026-05-25; hosted CI and external deployment evidence remain separate. |
```

- [ ] **Step 4: Correct BRD scope**

In `docs/01-business/brd.md`, replace the `Out of Scope` admin bullet with:

```markdown
- Full admin/back-office frontend is out of current implemented UI scope. Backend admin user/account/status APIs and audit writes are in the current Phase 1 implementation; admin UI screens and audit-log read API remain follow-up scope.
```

Add this business requirement row after `BR-007`:

```markdown
| BR-008 | Admin users can inspect users/accounts and change account status with an auditable reason | Supports operational review and account lifecycle control | Should Have |
```

- [ ] **Step 5: Correct PRD release criteria**

In `docs/02-product/prd.md`, replace the `Release Criteria` table with:

```markdown
| ID | Criterion | Status |
|---|---|---|
| RC-001 | Backend build and tests pass locally | Verified: `mvn verify -q` passed on 2026-05-25 with 224 tests, 0 failures, 0 errors. |
| RC-002 | Frontend lint, type check, build, and tests pass locally | Verified: lint, TypeScript, unit tests, and build passed on 2026-05-25. |
| RC-003 | Docker Compose can start backend, frontend, and database | Verified locally: Docker Compose build/start, health checks, smoke script, and real-stack E2E passed on 2026-05-25. |
| RC-004 | API docs match current controllers | Verified for implemented auth/account/transaction/transfer/admin endpoints by `OpenApiContractTest`; admin audit-log read endpoint remains planned. |
| RC-005 | Test summary records pass/fail/blocked counts | Completed in current implementation status and test matrix. |
| RC-006 | OpenAPI/Swagger is complete enough for Phase 1 frontend and reviewer use | Verified for implemented Phase 1 contract. |
| RC-007 | API/UI contract matrix maps every critical screen to endpoints and states | Completed for customer workflows; admin UI screens remain planned targets. |
| RC-008 | Real-stack E2E runs against backend and database or records an accepted blocker | Verified locally on 2026-05-25. |
| RC-009 | Docker Compose smoke covers container health, API health, and full business flow | Verified locally on 2026-05-25. |
| RC-010 | Security checklist is reviewed and exceptions are documented | In Progress: JWT, refresh/logout, ownership, admin role checks, and audit writes are implemented; rate limiting remains incomplete. |
| RC-011 | Docs are complete enough for implementation, interview review, and handover | In Progress: this refresh aligns README, source-of-truth docs, and reference evidence with the current code. |
```

Replace open questions with:

```markdown
| ID | Question |
|---|---|
| OQ-P-001 | Should the demo include seeded demo users/accounts for repeatable UAT? |
| OQ-P-002 | Should transfer/deposit/withdraw all require idempotency or only transfer? |
| OQ-P-003 | Should the database add a VND check constraint to mirror domain/API enforcement? |
| OQ-P-004 | What minimum admin frontend scope is required before calling the admin/back-office feature complete? |
| OQ-P-005 | What exact login/register rate limit threshold should Phase 1 implement? |
```

- [ ] **Step 6: Align SRS summary**

In `docs/03-requirements/srs.md`, add this section after `## Functional Requirements Summary`:

```markdown
## Current Implementation Alignment

| Area | Current implementation stance |
|---|---|
| Auth | Register, login, refresh, and logout exist in the backend. The current frontend auth client exposes login/register; refresh/logout UI client coverage remains a follow-up. |
| Accounts | Account create/list/detail exist with ownership enforcement and account type support. |
| Money Movement | Deposit, withdraw, transaction history, and transfer exist. Transfer requires `X-Idempotency-Key`; deposit/withdraw idempotency remains outside current implementation. |
| Admin/Back-office | Backend admin user/account/status endpoints exist with admin role checks. Admin frontend screens and audit-log read endpoint remain planned. |
| Audit/Security | Dedicated audit writes exist for auth/session, money movement, and admin account status actions. |
| Platform | Docker Compose smoke, real-stack E2E, frontend gates, and backend verify have dated local pass evidence from 2026-05-25. |
```

- [ ] **Step 7: Update `docs/TEST_MATRIX.md`**

Add this row near the top of the matrix:

```markdown
| GitNexus/source evidence refresh | `docs/reference/gitnexus-codebase-scan.md`, `docs/reference/engineering-metrics.md` | n/a | n/a | n/a | yes | verified | GitNexus index is current on 2026-06-16 at `d855dc4`; source metrics are recorded in `docs/reference/engineering-metrics.md`. |
```

Revise the admin frontend/audit row to:

```markdown
| Admin user/account/status framework | `docs/05-api/api-contract.md`, `docs/01-business/business-rules.md` | yes | partial | no | no | verified backend / planned frontend | Backend admin service/controller/security tests prove list users, list accounts, required status-change reason, and customer 403/admin 200 route enforcement. Frontend admin screens and admin audit-log read API remain planned. |
```

- [ ] **Step 8: Commit product source-of-truth docs**

Run:

```powershell
git add docs/00-overview/current-implementation-status.md docs/00-overview/master-roadmap.md docs/01-business/brd.md docs/02-product/prd.md docs/03-requirements/srs.md docs/TEST_MATRIX.md
git commit -m "docs: align product truth with source evidence"
```

Expected:

```text
A commit is created for source-of-truth product and validation docs.
```

## Task 3: Align Architecture, API, UI, And Testing Docs

**Files:**
- Modify: `docs/04-architecture/architecture.md`
- Modify: `docs/05-api/api-contract.md`
- Modify: `docs/05-api/api-ui-contract-matrix.md`
- Modify: `docs/08-ui-ux/screen-list.md`
- Modify: `docs/09-testing/test-plan.md`

- [ ] **Step 1: Add architecture evidence block**

Append this section to `docs/04-architecture/architecture.md` before `## References`:

```markdown
## Source-Derived Architecture Metrics

| Metric | Current value | Source |
|---|---:|---|
| Backend Maven modules | 5 | `app/backend/pom.xml` |
| Controller Java files | 20 | `app/backend/controller/src/main/java` |
| Method-level controller mappings | 15 | Controller mapping annotations |
| Flyway migrations | 7 | `app/backend/infrastructure/src/main/resources/db/migration` |
| Frontend page files | 11 | `app/frontend/src/app/**/page.tsx` |
| GitNexus execution flows | 225 | `npx.cmd gitnexus status` on 2026-06-16 |

The `reference/` subtree is not part of the active banking runtime. Use `app/backend`, `app/frontend`, root Docker files, and `.github/workflows` for current implementation truth.
```

- [ ] **Step 2: Correct API admin filter wording**

In `docs/05-api/api-contract.md`, change these endpoint request cells:

```markdown
| API-013 | GET | `/admin/users` | Admin JWT | None in current implementation | `200 ApiResponse<List<AdminUserResponse>>` |
| API-014 | GET | `/admin/accounts` | Admin JWT | None in current implementation | `200 ApiResponse<List<AdminAccountResponse>>` |
| API-016 | GET | `/admin/audit-log` | Admin JWT | Planned filters, not implemented | `200 ApiResponse<List<AuditLogResponse>>` |
```

In `## Current Implementation Status`, use:

```markdown
| API-001 to API-015 | Implemented | Controllers exist for auth, user profile, accounts, deposit, withdraw, transaction history, transfer, refresh, logout, and admin user/account/status actions. |
| API-016 | Planned | Dedicated audit writes exist; admin audit-log read endpoint and response schema remain pending. |
| Frontend auth client | Partial | `app/frontend/src/api/auth.api.ts` exposes login/register; backend refresh/logout endpoints exist and need frontend client coverage before UI session lifecycle is complete. |
```

- [ ] **Step 3: Correct API/UI admin stance**

In `docs/05-api/api-ui-contract-matrix.md`, set:

```markdown
| Field | Value |
|---|---|
| Project | Mini Digital Banking Platform |
| Status | Customer backend/frontend contract aligned; backend admin contract implemented; admin frontend remains planned |
| Last updated | 2026-06-16 |
```

Replace admin rows with:

```markdown
| SCR-012 | Admin dashboard | Backend `GET /admin/users`, `GET /admin/accounts`; frontend route is not present in current source | Yes for future UI | Yes before admin UI release | Planned frontend route, unauthorized customer, admin summary, empty states |
| SCR-013 | Admin account review | Backend `GET /admin/accounts`, `PATCH /admin/accounts/{id}/status`; frontend route is not present in current source | Yes for future UI | Yes before admin UI release | Planned frontend route, filter, account detail, status change reason, success, forbidden |
| SCR-014 | Audit log | Planned backend `GET /admin/audit-log`; dedicated audit writes already exist; frontend route is not present in current source | Yes for future UI | Yes before admin UI release | Planned backend endpoint, planned frontend route, loading, filtered log list, empty, forbidden |
```

- [ ] **Step 4: Correct UI screen inventory**

In `docs/08-ui-ux/screen-list.md`, replace the admin route rows with:

```markdown
| SCR-012 | Planned: `src/app/(admin)/dashboard/page.tsx` is not present in current source | Admin/back-office dashboard target | F-015 |
| SCR-013 | Planned: `src/app/(admin)/accounts/page.tsx` is not present in current source | Admin account review and status action target | F-015 |
| SCR-014 | Planned: `src/app/(admin)/audit-log/page.tsx` is not present in current source | Audit log review target | F-016 |
```

Add this note after the table:

```markdown
Current source inventory on 2026-06-16 contains 11 `page.tsx` files and no `app/frontend/src/app/(admin)` route group. Admin frontend rows remain contract targets until implemented.
```

- [ ] **Step 5: Update testing plan evidence rules**

In `docs/09-testing/test-plan.md`, replace `## Test Levels` with:

```markdown
## Test Levels

| Level | Location | Command |
|---|---|---|
| Backend unit/controller | `app/backend` | `mvn test -pl domain,application,controller -q` |
| Backend integration/full verify | `app/backend` | `mvn verify -q` |
| Backend OpenAPI contract | `app/backend` | `mvn test -pl start -am "-Dtest=OpenApiContractTest" "-Dsurefire.failIfNoSpecifiedTests=false" -q` |
| Frontend unit | `app/frontend` | `npm.cmd test -- --run` |
| Frontend lint/type/build | `app/frontend` | `npm.cmd run lint`, `npx.cmd tsc --noEmit`, `npm.cmd run build` |
| Frontend mocked E2E | `app/frontend` | `npm.cmd run test:e2e` |
| Frontend real-stack E2E | `app/frontend` | `RUN_REAL_STACK_E2E=1 REAL_FRONTEND_BASE_URL=http://127.0.0.1:13000 REAL_API_BASE_URL=http://127.0.0.1:18080/api/v1 npm.cmd run test:e2e:real` |
| Docker Compose smoke | repository root | `docker compose -p minibankphase6 up --build -d`, then `docker run --rm --network minibankphase6_default ... sh /scripts/smoke-test.sh` |
| Documentation/source evidence | repository root | `npx.cmd gitnexus status`, metric commands in `docs/reference/engineering-metrics.md`, `git diff --check` |
```

Add this evidence rule:

```markdown
- Do not update a pass date unless the command was rerun in the current refresh. If a gate is not rerun, preserve the previous date and cite it as dated evidence.
```

- [ ] **Step 6: Commit architecture/API/UI/testing docs**

Run:

```powershell
git add docs/04-architecture/architecture.md docs/05-api/api-contract.md docs/05-api/api-ui-contract-matrix.md docs/08-ui-ux/screen-list.md docs/09-testing/test-plan.md
git commit -m "docs: correct architecture api ui and testing evidence"
```

Expected:

```text
A commit is created for architecture, API, UI, and testing documentation corrections.
```

## Task 4: Update Documentation Navigation

**Files:**
- Modify: `docs/README.md`

- [ ] **Step 1: Replace docs README header and quick access**

At the top of `docs/README.md`, use:

```markdown
# Mini Digital Banking Platform Documentation

**Status:** Documentation aligned with repository source evidence on 2026-06-16.
**Release stance:** Phase 1 local verification complete with documented follow-ups.
**Structure:** Numbered product documentation folders plus a source-derived `reference/` evidence lane.

Use this README as the documentation navigation entry point. Root-level docs stay minimal; detailed product, architecture, API, UI, testing, deployment, operations, and handover docs live in the numbered folders.

## Quick Access

| Resource | Link |
|---|---|
| Project README | [../README.md](../README.md) |
| Master Roadmap | [00-overview/master-roadmap.md](00-overview/master-roadmap.md) |
| Current Status | [00-overview/current-implementation-status.md](00-overview/current-implementation-status.md) |
| API Contract | [05-api/api-contract.md](05-api/api-contract.md) |
| API/UI Matrix | [05-api/api-ui-contract-matrix.md](05-api/api-ui-contract-matrix.md) |
| Test Matrix | [TEST_MATRIX.md](TEST_MATRIX.md) |
| Repository Status | [reference/repository-status.md](reference/repository-status.md) |
| Engineering Metrics | [reference/engineering-metrics.md](reference/engineering-metrics.md) |
| GitNexus Scan | [reference/gitnexus-codebase-scan.md](reference/gitnexus-codebase-scan.md) |
```

- [ ] **Step 2: Add reference category**

Add this row to `## Current Documentation Set`:

```markdown
| Reference Evidence | [reference/README.md](reference/README.md) | Source-derived Git, GitNexus, metrics, and evidence snapshots |
```

Add this section after `## Detailed References`:

```markdown
## Reference Evidence

- [reference/README.md](reference/README.md)
- [reference/repository-status.md](reference/repository-status.md)
- [reference/engineering-metrics.md](reference/engineering-metrics.md)
- [reference/gitnexus-codebase-scan.md](reference/gitnexus-codebase-scan.md)
```

- [ ] **Step 3: Update source-of-truth rules**

Replace `## Source of Truth Rules` with:

```markdown
## Source of Truth Rules

- Use the numbered folder structure for product documentation work.
- Treat [00-overview/master-roadmap.md](00-overview/master-roadmap.md) as the main source of truth for implementation and handover flow.
- Treat [00-overview/current-implementation-status.md](00-overview/current-implementation-status.md) and [TEST_MATRIX.md](TEST_MATRIX.md) as the validation and status control plane.
- Treat [reference/](reference/) as source-derived evidence, not a replacement for product docs.
- Keep traceable IDs stable: `BO`, `BR`, `PG`, `F`, `US`, `FR`, `NFR`, `UC`, `BF`, `SCR`, `TS`, `TC`, `BUG`.
- Mark missing information as `Open Question`, `Assumption`, or `Planned`; avoid unsupported completion claims.
- Do not expose credentials in docs. Use placeholder environment variable names such as `APP_JWT_SECRET`.
- If source code and docs conflict, use source plus executable tests to decide whether code should be updated to match docs or docs should be corrected.
```

- [ ] **Step 4: Commit docs navigation**

Run:

```powershell
git add docs/README.md
git commit -m "docs: update documentation navigation"
```

Expected:

```text
A commit is created for docs navigation.
```

## Task 5: Rewrite Root README In HMS-Inspired Style

**Files:**
- Modify: `README.md`

- [ ] **Step 1: Replace root README with the portfolio-style structure**

Use this exact structure and keep claims source-backed:

```markdown
# Mini Digital Banking Platform

[![Java 17](https://img.shields.io/badge/Java-17-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)](https://openjdk.org/)
[![Spring Boot 3.3.5](https://img.shields.io/badge/Spring_Boot-3.3.5-6DB33F?style=for-the-badge&logo=springboot&logoColor=white)](https://spring.io/projects/spring-boot)
[![PostgreSQL 15](https://img.shields.io/badge/PostgreSQL-15-316192?style=for-the-badge&logo=postgresql&logoColor=white)](https://www.postgresql.org/)
[![Next.js 16](https://img.shields.io/badge/Next.js-16-000000?style=for-the-badge&logo=nextdotjs&logoColor=white)](https://nextjs.org/)
[![React 19](https://img.shields.io/badge/React-19-61DAFB?style=for-the-badge&logo=react&logoColor=black)](https://react.dev/)
[![Playwright](https://img.shields.io/badge/Playwright-tested-45ba4b?style=for-the-badge&logo=playwright&logoColor=white)](https://playwright.dev/)
[![Docker](https://img.shields.io/badge/Docker-Compose-2496ED?style=for-the-badge&logo=docker&logoColor=white)](https://docker.com)
[![GitNexus](https://img.shields.io/badge/GitNexus-indexed-4B5563?style=for-the-badge)](docs/reference/gitnexus-codebase-scan.md)

Mini Digital Banking Platform is a full-stack banking demo that focuses on financial-grade engineering concerns in a compact system: account ownership, immutable ledger history, atomic balance mutation, transfer idempotency, refresh-token lifecycle, audit logging, API/UI contract alignment, Docker-based local runtime, and handover-ready validation evidence.

> **Status: Phase 1 local verification complete with documented follow-ups - refreshed 2026-06-16**
>
> The latest recorded full local pass is dated 2026-05-25: backend `mvn verify`, frontend lint/type/unit/build, mocked Playwright, Docker Compose smoke, and real-stack Playwright passed. Hosted GitHub Actions run evidence and external production usage are not claimed from this workspace.
>
> [Documentation Index](docs/README.md) | [Current Status](docs/00-overview/current-implementation-status.md) | [API Contract](docs/05-api/api-contract.md) | [GitNexus Scan](docs/reference/gitnexus-codebase-scan.md)

---

## Why This Project Exists

This project demonstrates the parts of a digital banking platform that are easy to underbuild in portfolio projects: money precision, double-entry-style ledger evidence, retry-safe transfers, ownership boundaries, session lifecycle, auditability, API contracts, and repeatable local verification.

It is not a licensed banking service, payment processor, compliance-certified platform, or production banking service. It is a local, reviewable engineering project.

## Key Architecture Decisions

| Decision | Rationale | Evidence |
|---|---|---|
| Modular monolith | Keeps deployment simple while preserving domain/application/infrastructure/controller boundaries. | [Architecture](docs/04-architecture/architecture.md) |
| PostgreSQL + Flyway | Gives durable relational storage and repeatable schema evolution for users, accounts, ledger rows, idempotency, refresh tokens, and audit logs. | [Database Schema](docs/06-database/db-schema.md) |
| BigDecimal money values | Avoids floating-point rounding errors in balances and transaction rows. | `Account`, `Transaction`, service tests |
| Pessimistic locking | Serializes balance mutations for withdraw and transfer paths. | `AccountJpaRepository.findByIdForUpdate` |
| Transfer idempotency key | Replays successful transfer responses for duplicate retry keys. | `TransferController`, `TransferServiceImpl`, `V4__create_idempotency_log.sql` |
| Standard API envelopes | Gives frontend clients predictable `ApiResponse<T>` behavior. | [API Contract](docs/05-api/api-contract.md) |

## Technical Challenges Solved

| Challenge | Solution | Implementation |
|---|---|---|
| Duplicate transfer retries | Required `X-Idempotency-Key` on transfer and persisted idempotency log. | `TransferController`, `TransferServiceImpl` |
| Concurrent balance mutation | Pessimistic row locking and deterministic transfer lock behavior. | `AccountJpaRepository`, `TransactionConcurrencyIT`, `TransferConcurrencyIT` |
| Ownership and role boundaries | JWT-derived user identity for customer resources; admin endpoints require `ROLE_ADMIN`. | `SecurityConfig`, account/admin tests |
| Immutable transaction history | Append-only transaction rows store before/after balances and transaction type. | `V3__create_transactions.sql`, `Transaction` |
| Session lifecycle | DB-backed refresh tokens rotate on refresh and revoke on logout. | `AuthServiceImpl`, `V6__create_refresh_tokens.sql` |
| Auditability | Dedicated audit log captures auth/session, money movement, and admin status actions. | `AuditServiceImpl`, `V7__create_audit_log.sql` |

## System Architecture

```mermaid
graph TB
    Browser["Next.js 16 / React 19 frontend"] --> API["Spring Boot REST API"]
    API --> Controller["controller module"]
    Controller --> Application["application module"]
    Application --> Domain["domain module"]
    Application --> Infrastructure["infrastructure adapters"]
    Infrastructure --> DB[("PostgreSQL 15")]
    Controller --> Security["Spring Security + JWT"]
    Application --> Audit["Audit service"]
```

## Banking Workflow

```mermaid
graph LR
    Register["Register / Login"] --> Account["Create VND account"]
    Account --> Deposit["Deposit"]
    Deposit --> Withdraw["Withdraw"]
    Deposit --> Transfer["Transfer with idempotency key"]
    Transfer --> History["Immutable transaction history"]
    Transfer --> Audit["Audit log entry"]
    Admin["Admin account status action"] --> Audit
```

## Key Features And Business Value

| Domain | Technical implementation | Review value |
|---|---|---|
| Authentication | Register/login, JWT access token, rotating refresh token, logout revocation | Shows session lifecycle and safe API security basics |
| Accounts | Customer-owned accounts with account types and VND-only domain/API enforcement | Shows ownership boundaries and product rules |
| Money movement | Deposit, withdraw, transfer, balance checks, locking | Shows financial correctness focus |
| Ledger | Immutable transaction rows with before/after balances | Shows audit-friendly history |
| Idempotency | Transfer idempotency log and replay behavior | Shows retry-safe API design |
| Admin framework | Backend admin list users/accounts and account status change with required reason | Shows role-based operations baseline |
| Audit logging | Dedicated audit table and writes for security and money actions | Shows traceability |
| Validation evidence | Backend, frontend, Playwright, Docker smoke, real-stack E2E evidence recorded | Shows handover discipline |

## Verified Project Metrics

| Metric | Value | Source |
|---|---:|---|
| Backend Maven modules | 5 | `app/backend/pom.xml` |
| Controller Java files | 20 | `app/backend/controller/src/main/java` |
| Method-level API mappings | 15 | Controller mapping scan |
| Flyway migrations | 7 | `app/backend/infrastructure/src/main/resources/db/migration` |
| Frontend pages | 11 | `app/frontend/src/app` |
| Backend test files | 45 | Source inventory |
| Frontend unit/component tests | 13 files | Source inventory |
| Playwright specs | 4 | `app/frontend/e2e` |
| GitNexus graph | 7,319 nodes / 11,674 edges / 225 flows | [GitNexus Scan](docs/reference/gitnexus-codebase-scan.md) |

## Project Structure

```text
app/
  backend/
    domain/          domain model, value objects, repository ports
    application/     use cases and service orchestration
    infrastructure/  JPA adapters and Flyway migrations
    controller/      REST controllers, API envelopes, security config
    start/           Spring Boot entry point and integration tests
  frontend/
    src/app/         Next.js App Router routes
    src/api/         typed API clients
    src/components/  UI and banking workflow components
    e2e/             Playwright specs
docs/                source-of-truth docs, validation docs, and reference evidence
scripts/             smoke and utility scripts
```

## Quick Start

### Prerequisites

- Java 17+
- Node.js 20+
- Docker Desktop
- Maven 3.9+ or Maven wrapper where available

### Backend

```powershell
cd app/backend
mvn spring-boot:run -pl start -Dspring-boot.run.profiles=dev
```

API base URL: `http://localhost:8080/api/v1`

Swagger UI: `http://localhost:8080/swagger-ui.html`

### Frontend

```powershell
cd app/frontend
npm install
npm run dev
```

Frontend URL: `http://localhost:3000`

### Full Stack

```powershell
docker compose up --build
```

This starts PostgreSQL, the Spring Boot API, and the Next.js frontend.

## Testing And Quality

```powershell
# Backend unit/controller slice
cd app/backend
mvn test -pl domain,application,controller -q

# Backend full verify gate, including integration tests
cd app/backend
mvn verify -q

# Frontend lint, type, unit, and build
cd app/frontend
npm.cmd run lint
npx.cmd tsc --noEmit
npm.cmd test -- --run
npm.cmd run build

# Mocked browser flows
cd app/frontend
npm.cmd run test:e2e
```

Current dated evidence is recorded in [Current Implementation Status](docs/00-overview/current-implementation-status.md) and [Test Matrix](docs/TEST_MATRIX.md).

## Documentation

| Section | Content | Primary doc |
|---|---|---|
| Overview | Roadmap, current status, diagrams, decisions | [docs/00-overview/master-roadmap.md](docs/00-overview/master-roadmap.md) |
| Business | Business rules, objectives, glossary | [docs/01-business/brd.md](docs/01-business/brd.md) |
| Product | PRD, feature list, release criteria | [docs/02-product/prd.md](docs/02-product/prd.md) |
| Requirements | Functional and non-functional requirements | [docs/03-requirements/srs.md](docs/03-requirements/srs.md) |
| Architecture | Modular monolith and security architecture | [docs/04-architecture/architecture.md](docs/04-architecture/architecture.md) |
| API | REST contract, OpenAPI, API/UI matrix | [docs/05-api/api-contract.md](docs/05-api/api-contract.md) |
| Database | Flyway schema and data dictionary | [docs/06-database/db-schema.md](docs/06-database/db-schema.md) |
| Flows | Customer and money movement flows | [docs/07-flows/end-to-end-business-flow.md](docs/07-flows/end-to-end-business-flow.md) |
| UI/UX | Screen inventory and frontend behavior | [docs/08-ui-ux/screen-list.md](docs/08-ui-ux/screen-list.md) |
| Testing | Test strategy, cases, matrix, evidence | [docs/09-testing/test-plan.md](docs/09-testing/test-plan.md) |
| Deployment | Docker Compose and CI/CD guidance | [docs/10-deployment/deployment-guide.md](docs/10-deployment/deployment-guide.md) |
| Operations | Troubleshooting and operations guide | [docs/11-operations/operations-guide.md](docs/11-operations/operations-guide.md) |
| Handover | Onboarding, deliverables, known issues | [docs/12-handover/handover-document.md](docs/12-handover/handover-document.md) |
| Reference | GitNexus scan, metrics, repository status | [docs/reference/README.md](docs/reference/README.md) |

## Security And Correctness Notes

- Passwords are BCrypt hashed.
- Access tokens are JWT-based.
- Refresh tokens are DB-backed and rotate on refresh.
- Logout revokes the submitted refresh token.
- Customer resources derive identity from the JWT subject, not from request bodies.
- `/api/v1/admin/**` requires `ROLE_ADMIN`.
- Transfers require `X-Idempotency-Key`.
- Money values use decimal types.
- Transaction rows store before/after balances.
- Audit writes exist for auth/session, money movement, and admin account status actions.

## Current Follow-Ups

| Area | Status |
|---|---|
| Database currency check | Domain/API enforce VND; schema check constraint remains optional hardening. |
| Admin frontend | Backend admin framework exists; frontend admin pages are not present. |
| Audit-log read endpoint | Audit writes exist; admin read API remains planned. |
| Frontend refresh/logout client | Backend supports refresh/logout; current frontend auth client exposes login/register. |
| Hosted CI evidence | Workflow files exist; hosted run status has not been verified from this workspace. |
```

- [ ] **Step 2: Verify README links**

Run:

```powershell
$links = @(
  'docs/README.md',
  'docs/00-overview/current-implementation-status.md',
  'docs/05-api/api-contract.md',
  'docs/reference/gitnexus-codebase-scan.md',
  'docs/reference/README.md',
  'docs/TEST_MATRIX.md'
)
foreach ($link in $links) {
  if (-not (Test-Path -LiteralPath $link)) { throw "Missing README link target: $link" }
}
```

Expected:

```text
No missing README link target errors.
```

- [ ] **Step 3: Commit root README**

Run:

```powershell
git add README.md
git commit -m "docs: rewrite root readme with source-backed status"
```

Expected:

```text
A commit is created for the root README rewrite.
```

## Task 6: Correct Backend And Frontend READMEs

**Files:**
- Modify: `app/backend/README.md`
- Modify: `app/frontend/README.md`

- [ ] **Step 1: Correct backend README tech stack and API table**

In `app/backend/README.md`, replace the opening sentence with:

```markdown
A modular monolith REST API for digital banking operations built with Spring Boot 3.3.5, Java 17, and PostgreSQL 15.
```

Replace prerequisites with:

```markdown
- Java 17+
- Docker Desktop for PostgreSQL and Testcontainers-backed integration tests
- Maven 3.9+ or Maven wrapper where available
```

Replace the API overview table with:

```markdown
| Method | Endpoint | Auth | Description |
|--------|----------|------|-------------|
| POST | `/api/v1/auth/register` | Public | Register a customer user |
| POST | `/api/v1/auth/login` | Public | Login and receive access/refresh tokens |
| POST | `/api/v1/auth/refresh` | Public refresh token | Rotate refresh token and receive a fresh token pair |
| POST | `/api/v1/auth/logout` | Public refresh token | Revoke submitted refresh token |
| GET | `/api/v1/users/me` | JWT | Get current user profile |
| POST | `/api/v1/accounts` | JWT | Create account |
| GET | `/api/v1/accounts` | JWT | List owned accounts |
| GET | `/api/v1/accounts/{id}` | JWT | Get owned account details |
| POST | `/api/v1/accounts/{id}/deposit` | JWT | Deposit funds |
| POST | `/api/v1/accounts/{id}/withdraw` | JWT | Withdraw funds |
| GET | `/api/v1/accounts/{id}/transactions` | JWT | Transaction history |
| POST | `/api/v1/transactions/transfer` | JWT + idempotency | Transfer funds |
| GET | `/api/v1/admin/users` | Admin JWT | List users |
| GET | `/api/v1/admin/accounts` | Admin JWT | List accounts |
| PATCH | `/api/v1/admin/accounts/{accountId}/status` | Admin JWT | Change account status with reason |
```

- [ ] **Step 2: Correct frontend README scope**

In `app/frontend/README.md`, replace the opening paragraph with:

```markdown
A customer-facing Next.js web app for Mini Digital Banking Platform. The current frontend covers public auth, protected customer dashboard, accounts, deposit, withdraw, transfer, profile, transaction history, unit/component tests, and Playwright browser checks. Backend admin APIs exist, but frontend admin routes are not present in current source.
```

Replace design references with:

```markdown
UI behavior, screen inventory, and contract rules are documented under `docs/08-ui-ux/`.
```

Remove overbroad claims that the frontend consumes every Phase 1 backend API. Use:

```markdown
The frontend consumes the customer-facing Phase 1 API shape through typed clients in `src/api/`. Backend refresh/logout endpoints exist; current frontend auth client coverage is login/register.
```

- [ ] **Step 3: Commit app READMEs**

Run:

```powershell
git add app/backend/README.md app/frontend/README.md
git commit -m "docs: align app readmes with current implementation"
```

Expected:

```text
A commit is created for backend and frontend README corrections.
```

## Task 7: Validate Documentation Claims

**Files:**
- Read: all modified docs and READMEs
- Modify only if validation finds a documentation inconsistency caused by this plan

- [ ] **Step 1: Run drift phrase scan**

Run:

```powershell
$stale = @(
  ('Java 2' + '1'),
  ('/api/v1/accounts/\{id\}/hist' + 'ory'),
  ('DESIGN' + '\.md'),
  ('docs' + '/UI'),
  ('filters T' + '[BD][BD]'),
  ('frontend admin screens ' + 'exist'),
  ('Production ' + 'Ready'),
  ('real ' + 'bank'),
  (('hosted ' + 'CI.*') + ('pass' + 'ed'))
)
rg -n ($stale -join '|') README.md app/backend/README.md app/frontend/README.md docs
```

Expected:

```text
No matches for stale Java/API/design/filter/admin/production/hosted-CI claims introduced by this refresh.
If an unclaimed production-readiness label appears only inside historical/decision context, reword it unless the sentence clearly says it is not claimed.
```

- [ ] **Step 2: Run Markdown and whitespace checks**

Run:

```powershell
git diff --check
```

Expected:

```text
No whitespace errors.
Line-ending warnings are acceptable only if Git reports them for pre-existing files without blocking the command.
```

- [ ] **Step 3: Verify key docs links**

Run:

```powershell
$targets = @(
  'docs/reference/README.md',
  'docs/reference/repository-status.md',
  'docs/reference/engineering-metrics.md',
  'docs/reference/gitnexus-codebase-scan.md',
  'docs/00-overview/current-implementation-status.md',
  'docs/00-overview/master-roadmap.md',
  'docs/05-api/api-contract.md',
  'docs/05-api/api-ui-contract-matrix.md',
  'docs/08-ui-ux/screen-list.md',
  'docs/09-testing/test-plan.md',
  'docs/TEST_MATRIX.md'
)
foreach ($target in $targets) {
  if (-not (Test-Path -LiteralPath $target)) { throw "Missing docs target: $target" }
}
```

Expected:

```text
No missing docs target errors.
```

- [ ] **Step 4: Run source evidence checks**

Run:

```powershell
npx.cmd gitnexus status
npx.cmd gitnexus context TransferController -r mini-digital-banking-platform -f app/backend/controller/src/main/java/com/minibank/controller/api/transfer/TransferController.java
npx.cmd gitnexus context AdminController -r mini-digital-banking-platform -f app/backend/controller/src/main/java/com/minibank/controller/api/admin/AdminController.java
```

Expected:

```text
GitNexus is up to date.
TransferController shows POST /api/v1/transactions/transfer with X-Idempotency-Key.
AdminController shows GET /admin/users, GET /admin/accounts, and PATCH /admin/accounts/{accountId}/status.
```

- [ ] **Step 5: Choose validation gate for fresh pass claims**

If the executor wants to change any pass date from 2026-05-25 to the implementation date, run the affected commands first:

```powershell
cd app/backend
mvn verify -q
cd ..\frontend
npm.cmd run lint
npx.cmd tsc --noEmit
npm.cmd test -- --run
npm.cmd run build
npm.cmd run test:e2e
```

Expected:

```text
Only update docs to a fresh pass date for commands that actually passed in this execution.
If Docker or browser runtime blocks a gate, keep the older dated evidence and record the blocker in `docs/reference/repository-status.md`.
```

- [ ] **Step 6: Commit validation corrections**

Run:

```powershell
git status --short
git add README.md app/backend/README.md app/frontend/README.md docs
git commit -m "docs: validate documentation refresh"
```

Expected:

```text
If no files changed after validation, Git reports nothing to commit.
If validation corrections were made, a final validation commit is created.
```

## Task 8: Final Review And Handoff

**Files:**
- Read: `git log --oneline -n 8`
- Read: `git status --short`
- Read: `docs/reference/repository-status.md`

- [ ] **Step 1: Review final status**

Run:

```powershell
git status --short
git log --oneline -n 8
```

Expected:

```text
Working tree contains no documentation refresh changes outside intended files.
Unrelated pre-existing dirt remains untouched if it was present before execution.
Recent commits show separate docs commits for reference evidence, product truth, architecture/API/UI/testing docs, docs navigation, root README, and app READMEs.
```

- [ ] **Step 2: Run GitNexus change detection**

Run:

```powershell
npx.cmd gitnexus detect-changes --scope all -r mini-digital-banking-platform
```

Expected:

```text
GitNexus reports documentation/reference/README changes only.
No Java, TypeScript, SQL migration, or workflow execution flow should be affected.
```

- [ ] **Step 3: Final response content**

Use this final response structure:

```markdown
Implemented the documentation refresh plan.

Changed:
- Added source-derived reference docs under `docs/reference/`.
- Aligned product, API, UI, testing, and validation docs with the current source and dated evidence.
- Rewrote the root README in the HMS-inspired style with MiniBank-specific metrics and status.
- Corrected backend/frontend app READMEs where they were stale.

Verified:
- `npx.cmd gitnexus status` passed for `mini-digital-banking-platform`.
- `git diff --check` passed.
- Link target check passed.
- Fresh test gates: list only commands that were actually rerun and passed.

Not attempted:
- No Java, TypeScript, SQL, Docker, or workflow behavior changes.
- No hosted GitHub Actions status was claimed unless checked during execution.
- No production/adoption/compliance claims were added.
```

## Self-Review

**Spec coverage:** The plan covers the user request to read the codebase with GitNexus, learn documentation/README style from HMS, update documentation to fit this project, keep code status aligned with docs, and rewrite the README in the same style with MiniBank-specific content.

**Risk controls:** The plan keeps source-of-truth hierarchy intact, treats `docs/reference/` as evidence, preserves unrelated dirty worktree changes, and forbids behavior edits.

**Validation:** The plan includes GitNexus status/context checks, source metric recomputation, drift phrase scan, link target check, `git diff --check`, optional fresh test gate reruns, and GitNexus change detection.
