# Branch Protection Rules

## Protected Branches

### `main` / `master`
- **Purpose**: Production-ready code only
- **Rules**:
  - Require pull request reviews (minimum 1 approval)
  - Require status checks to pass: `CI — Build & Test`
  - Require branches to be up to date before merging
  - No direct pushes allowed
  - Include administrators in restrictions

### `staging`
- **Purpose**: Pre-production integration testing
- **Rules**:
  - Require pull request reviews (minimum 1 approval)
  - Require status checks to pass: `CI — Build & Test`
  - Allow merge commits only (no rebase/squash to maintain history)

### `develop`
- **Purpose**: Active development integration branch
- **Rules**:
  - Require status checks to pass: `CI — Build & Test`
  - Allow squash merging from feature branches
  - No force-push

## Branch Naming Convention

| Pattern | Purpose | Example |
|---------|---------|---------|
| `feature/*` | New features | `feature/transaction-history` |
| `bugfix/*` | Bug fixes | `bugfix/duplicate-controller` |
| `hotfix/*` | Production fixes | `hotfix/balance-precision` |
| `release/*` | Release prep | `release/1.0.0` |

## Merge Strategy

1. Feature → `develop`: Squash merge
2. `develop` → `staging`: Merge commit
3. `staging` → `main`: Merge commit
4. Hotfix → `main`: Merge commit (then cherry-pick to `develop`)

## Setup in GitHub

Go to **Settings → Branches → Add rule** for each protected branch and configure the rules above.
