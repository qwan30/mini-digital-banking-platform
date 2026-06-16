# Authorization

| Resource | Rule |
|---|---|
| Profile | Caller can access only `/users/me` for the JWT subject |
| Accounts | Caller can list/create/get only own accounts |
| Deposit/Withdraw | Caller must own the target account |
| Transfer | Caller must own the source account |
| Transaction history | Caller must own the account |
| Admin/back-office | Caller must have admin authority |
