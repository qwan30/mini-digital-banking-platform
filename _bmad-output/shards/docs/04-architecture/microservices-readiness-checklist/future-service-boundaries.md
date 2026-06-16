# Future Service Boundaries

| Service | Responsibility | Split Trigger |
|---|---|---|
| user-service | Registration, login/session lifecycle, user profile | Auth/session logic is stable and tested |
| account-service | Account lifecycle, account status, ownership | Account/admin framework is stable |
| transaction-service | Deposit, withdraw, transfer, ledger, idempotency | Financial invariants are proven under concurrency |
| notification-service | Async notification consumption | Kafka roadmap moves from concept to implementation |
| audit-service or audit module | Audit log access and retention | Audit volume or separation requirement appears |
