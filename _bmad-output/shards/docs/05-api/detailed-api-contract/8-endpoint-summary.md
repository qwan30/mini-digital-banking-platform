# 8. Endpoint Summary

| Method | Path                                      | Auth | Description                      |
|--------|-------------------------------------------|------|----------------------------------|
| POST   | `/auth/register`                          | ❌   | Register new user                |
| POST   | `/auth/login`                             | ❌   | Login, receive JWT               |
| GET    | `/users/me`                               | ✅   | Get own profile                  |
| POST   | `/accounts`                               | ✅   | Create account                   |
| GET    | `/accounts`                               | ✅   | List own accounts                |
| GET    | `/accounts/{accountId}`                   | ✅   | Get account detail               |
| POST   | `/accounts/{accountId}/deposit`           | ✅   | Deposit into account             |
| POST   | `/accounts/{accountId}/withdraw`          | ✅   | Withdraw from account            |
| POST   | `/transactions/transfer`                  | ✅   | Transfer between accounts        |
| GET    | `/accounts/{accountId}/transactions`      | ✅   | List transaction history         |
| GET    | `/transactions/{transactionId}`           | ✅   | Get single transaction           |
| GET    | `/actuator/health`                        | ❌   | Health check                     |
| GET    | `/actuator/info`                          | ❌   | Build info                       |
| GET    | `/api-docs`                               | ❌   | OpenAPI spec (Phase 3)           |

Total: **14 endpoints** across 5 modules.

---
