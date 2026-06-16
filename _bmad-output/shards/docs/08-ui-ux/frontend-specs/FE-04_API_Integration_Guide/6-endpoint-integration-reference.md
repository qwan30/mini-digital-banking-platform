# 6. Endpoint Integration Reference

| Action          | Hook / Mutation             | Query Key Invalidated On Success       |
|-----------------|-----------------------------|----------------------------------------|
| Register        | `authApi.register()`        | —                                      |
| Login           | `authApi.login()`           | —                                      |
| List accounts   | `useAccounts()`             | —                                      |
| Get account     | `useAccount(id)`            | —                                      |
| Create account  | `useMutation → accountApi.create` | `accountKeys.all()`             |
| Deposit         | `useDeposit()`              | `accountKeys.all()`, `byId`, `history` |
| Withdraw        | `useWithdraw()`             | `accountKeys.all()`, `byId`            |
| Transfer        | `useTransfer()`             | `accountKeys.all()`                    |
| Txn history     | `useTransactionHistory()`   | —                                      |
| Get transaction | `useQuery → transactionApi.getById` | —                            |

---
