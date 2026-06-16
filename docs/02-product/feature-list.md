# Feature List

| Feature ID | Feature | Description | Related Requirements | Current Evidence |
|---|---|---|---|---|
| F-001 | Registration | Create a new user account | FR-001 | `AuthController.register` |
| F-002 | Login | Authenticate and receive JWT | FR-002 | `AuthController.login` |
| F-003 | Current Profile | View authenticated user profile | FR-003 | `UserController.me` |
| F-004 | Account Creation | Create an account with optional currency | FR-004 | `AccountController.create` |
| F-005 | Account List | List owned accounts | FR-005 | `AccountController.list` |
| F-006 | Account Detail | View one owned account | FR-006 | `AccountController.getById` |
| F-007 | Deposit | Add funds to an owned account | FR-008 | `TransactionController.deposit` |
| F-008 | Withdraw | Remove funds from an owned account | FR-009 | `TransactionController.withdraw` |
| F-009 | Transfer | Move funds between accounts with idempotency | FR-011, FR-012 | `TransferController.transfer` |
| F-010 | Transaction History | View filtered account transaction history | FR-013 | `TransactionController.history` |
| F-011 | Frontend Dashboard | Customer UI for accounts and money movement | FR-014 | `app/frontend/src/app` |
| F-012 | CI and Docker | Build, test, and run project stack | NFR-006 | `.github/workflows`, `docker-compose.yml` |

