# Smoke Flow

| Step | Action | Expected Result |
|---|---|---|
| 1 | Register reviewer/demo user | User created and password not exposed |
| 2 | Login | JWT/session returned according to security contract |
| 3 | Create `CHECKING` account in `VND` | Account created with zero balance |
| 4 | Create `SAVINGS` or `CURRENT` account in `VND` | Second account available for transfer |
| 5 | Deposit to first account | Balance increases and ledger entry is created |
| 6 | Withdraw valid amount | Balance decreases and ledger entry is created |
| 7 | Transfer between accounts | Source debit and destination credit are recorded |
| 8 | Retry transfer with same idempotency key | No duplicate debit occurs |
| 9 | View transaction history | Immutable ledger list shows expected entries |
| 10 | Access another user's account if test data exists | API returns forbidden |
