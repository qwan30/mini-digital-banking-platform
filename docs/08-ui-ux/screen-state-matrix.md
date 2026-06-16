# Screen State Matrix

## Purpose

This matrix defines the required UI states for Phase 1 screens. It is used to keep screen specs, API behavior, accessibility checks, and E2E tests aligned.

## Required State Set

| State | Required Behavior |
|---|---|
| Default | Screen renders with available data and primary action enabled only when valid. |
| Loading | Data-fetching controls show non-blocking loading state or skeleton. |
| Empty | Empty accounts, transactions, or admin queues show clear next action. |
| Validation Error | Field-level error is shown before API submit when possible. |
| API Error | Server error is shown without losing user input. |
| Unauthorized | User is redirected or shown a session-required state. |
| Forbidden | Ownership or admin permission failure is shown as access denied. |
| Success | Completed action shows confirmation and refreshed data. |
| Disabled | Buttons cannot submit duplicate or invalid requests. |
| Session Expired | User can return to login without stale protected UI state. |

## Phase 1 Screen Coverage

| Screen | Default | Loading | Empty | Validation | API Error | Unauthorized | Success |
|---|---|---|---|---|---|---|---|
| Login | Required | Required | N/A | Required | Required | N/A | Required |
| Register | Required | Required | N/A | Required | Required | N/A | Required |
| Dashboard | Required | Required | Required | N/A | Required | Required | N/A |
| Account Create | Required | Required | N/A | Required | Required | Required | Required |
| Account Detail / Ledger | Required | Required | Required | N/A | Required | Required | N/A |
| Deposit / Withdraw | Required | Required | N/A | Required | Required | Required | Required |
| Transfer | Required | Required | N/A | Required | Required | Required | Required |
| Transactions | Required | Required | Required | N/A | Required | Required | N/A |
| Admin Dashboard | Required | Required | Required | N/A | Required | Required | N/A |
| Admin Account Review | Required | Required | Required | Required | Required | Required | Required |
| Admin Audit Log | Required | Required | Required | N/A | Required | Required | N/A |

## Test Alignment

- Unit or component tests should cover validation and disabled state behavior.
- E2E tests should cover successful business flow and at least one API error path.
- Real-stack E2E must use backend and database, not mocked network responses.
