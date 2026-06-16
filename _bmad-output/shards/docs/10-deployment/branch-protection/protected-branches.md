# Protected Branches

## `main` / `master`
- **Purpose**: Production-ready code only
- **Rules**:
  - Require pull request reviews (minimum 1 approval)
  - Require status checks to pass: `CI — Build & Test`
  - Require branches to be up to date before merging
  - No direct pushes allowed
  - Include administrators in restrictions

## `staging`
- **Purpose**: Pre-production integration testing
- **Rules**:
  - Require pull request reviews (minimum 1 approval)
  - Require status checks to pass: `CI — Build & Test`
  - Allow merge commits only (no rebase/squash to maintain history)

## `develop`
- **Purpose**: Active development integration branch
- **Rules**:
  - Require status checks to pass: `CI — Build & Test`
  - Allow squash merging from feature branches
  - No force-push
