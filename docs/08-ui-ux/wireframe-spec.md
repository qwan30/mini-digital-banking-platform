# Wireframe and Screen Behavior Specification

| Field | Value |
|---|---|
| Project | Mini Digital Banking Platform |
| Status | Draft target UI spec |
| Last updated | 2026-05-22 |

## UI Principles

- UI should support the banking business flow, not act as a marketing-only demo.
- Each screen must show clear loading, empty, success, validation, and API error states.
- Money values must be readable, VND-only in Phase 1, and never visually rounded in a misleading way.
- Transaction history should be labeled and treated as ledger history.
- Animations may improve feedback, but must not hide business state or validation errors.
- Mock examples are allowed in docs and component tests only when explicitly labeled.

## Global Components

| Component | Behavior |
|---|---|
| Auth guard | Redirect unauthenticated users to login; preserve intended route when practical |
| App shell | Provides navigation to dashboard, accounts, transfer, profile, and admin if authorized |
| Money input | Accepts positive decimal amount, formats VND display, prevents invalid submit |
| Status badge | Shows account/user status with accessible text, not color alone |
| Error banner | Shows user-safe API errors and correlation ID when available |
| Success toast/banner | Confirms completed money movement with amount and account reference |
| Ledger table/list | Displays immutable transaction rows newest first; no inline edit/delete |
| Confirm panel | Used for transfer and admin status actions before final submit |
| Empty state | Explains no data and offers the next valid action |
| Loading skeleton | Keeps layout stable while data loads |

## Core Screen Wireframes

### SCR-002 Login

```text
+--------------------------------------------------+
| MiniBank                                         |
| Email                                            |
| [______________________________________________] |
| Password                                         |
| [______________________________________________] |
| [Sign in]                  [Create account]      |
| Error / validation / session expired message     |
+--------------------------------------------------+
```

**Behavior**

- Submit calls `POST /auth/login`.
- Invalid credentials show a field-level or banner error.
- Successful login stores the chosen Phase 1 token/session model and routes to dashboard.
- Future refresh/session behavior must be invisible unless session expires.

### SCR-004 Dashboard

```text
+--------------------------------------------------+
| Header: user, status, logout                     |
| Account summary cards                            |
| [Checking] [Savings] [Current]                   |
| Quick actions: Deposit | Withdraw | Transfer     |
| Recent ledger entries                            |
+--------------------------------------------------+
```

**Behavior**

- Calls `GET /users/me` and `GET /accounts`.
- Shows empty account guidance if no accounts exist.
- Recent ledger must not imply editable transaction history.

### SCR-006 New Account

```text
+--------------------------------------------------+
| Create Account                                   |
| Type: ( ) Checking  ( ) Savings  ( ) Current     |
| Currency: VND                                    |
| [Create account]                                 |
+--------------------------------------------------+
```

**Behavior**

- Calls `POST /accounts`.
- Account type must be one of `CHECKING`, `SAVINGS`, `CURRENT`.
- Currency is fixed to `VND` in Phase 1.

### SCR-007 Account Detail and Ledger

```text
+--------------------------------------------------+
| Account number | Type | Status | Balance         |
| Actions: Deposit | Withdraw | Transfer           |
| Filters: Type | From | To                         |
| Ledger rows: date, type, amount, reference        |
+--------------------------------------------------+
```

**Behavior**

- Calls `GET /accounts/{id}` and `GET /accounts/{id}/transactions`.
- Treats transaction history as immutable ledger.
- Phase 1 expects list envelope. UI should not require server total counts.

### SCR-008 Deposit and SCR-009 Withdraw

```text
+--------------------------------------------------+
| Account context                                  |
| Amount                                           |
| [______________________________________________] |
| Review message                                   |
| [Submit] [Cancel]                                |
+--------------------------------------------------+
```

**Behavior**

- Deposit calls `POST /accounts/{id}/deposit`.
- Withdraw calls `POST /accounts/{id}/withdraw`.
- Invalid amount blocks submit.
- Withdraw must show insufficient balance errors clearly.
- If deposit/withdraw idempotency is added later, UI must generate and reuse keys for retry.

### SCR-010 Transfer

```text
+--------------------------------------------------+
| Step 1: Source account                           |
| Step 2: Destination account                      |
| Step 3: Amount                                   |
| Step 4: Review debit/credit summary              |
| [Confirm transfer]                               |
+--------------------------------------------------+
```

**Behavior**

- Calls `GET /accounts` and `POST /transactions/transfer`.
- Generates `X-Idempotency-Key` for submit and retry behavior.
- Self-transfer and insufficient balance errors must be user-safe and traceable.
- Success state shows transfer reference/correlation ID when available.

## Admin/Back-office Target Screens

### SCR-012 Admin Dashboard

```text
+--------------------------------------------------+
| Admin Dashboard                                  |
| Users summary | Accounts summary | Risk states   |
| Recent audit log entries                         |
+--------------------------------------------------+
```

**Behavior**

- Admin-only.
- Customer access returns forbidden and should not render admin data.
- Links to account review and audit log.

### SCR-013 Admin Account Review

```text
+--------------------------------------------------+
| Account search/filter                            |
| Account details                                  |
| Status action: ACTIVE / FROZEN / CLOSED          |
| Reason                                           |
| [Confirm status change]                          |
+--------------------------------------------------+
```

**Behavior**

- Admin can freeze/reactivate/close according to account lifecycle rules.
- Admin cannot manually edit balances.
- Every status action requires a reason and creates an audit log entry.

### SCR-014 Audit Log

```text
+--------------------------------------------------+
| Filters: actor, action, resource, date           |
| Audit rows: time, actor, action, resource, reason |
+--------------------------------------------------+
```

**Behavior**

- Admin-only.
- Used for interview/handover review of security and operational traceability.

## Responsive Targets

| Viewport | Requirement |
|---|---|
| Mobile | Single-column flow, sticky primary action only where it does not hide errors |
| Tablet | Two-column account summary where space allows |
| Desktop | Dense but readable banking dashboard; no marketing-style hero layout for protected app |

## Accessibility Targets

- Inputs have visible labels.
- Errors are associated with relevant fields.
- Focus order follows visual order.
- All buttons and links have accessible names.
- Statuses are not communicated by color alone.
- Keyboard user can complete login, account creation, transfer, and logout.

## Animation Guidance

- Use animation for state transition feedback, such as balance update, submit loading, or panel entrance.
- Keep animation under normal UI timing and never block access to result/error state.
- Do not animate ledger rows in ways that imply records are mutable.
