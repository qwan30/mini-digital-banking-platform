# Endpoint Groups

| Group | Base Path | Purpose |
|---|---|---|
| Auth | `/auth` | Register and login |
| Users | `/users` | Current user profile |
| Accounts | `/accounts` | Account creation, listing, detail |
| Account transactions | `/accounts/{id}` | Deposit, withdraw, transaction history |
| Transfers | `/transactions` | Idempotent account-to-account transfer |
