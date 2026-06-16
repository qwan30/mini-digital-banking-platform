# Core Screen Wireframes

## SCR-002 Login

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

## SCR-004 Dashboard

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

## SCR-006 New Account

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

## SCR-007 Account Detail and Ledger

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

## SCR-008 Deposit and SCR-009 Withdraw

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

## SCR-010 Transfer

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
