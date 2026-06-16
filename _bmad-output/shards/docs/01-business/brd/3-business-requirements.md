# 3. Business Requirements

| BR ID | Requirement | Rationale | Priority |
|---|---|---|---|
| BR-001 | Users can register, log in, and access only their own banking resources | Basic digital banking identity boundary | Must Have |
| BR-002 | Customers can create and view accounts | Account lifecycle is the foundation for all money movement | Must Have |
| BR-003 | Customers can deposit and withdraw positive amounts | Core account balance operations | Must Have |
| BR-004 | Customers can transfer money between accounts exactly once per idempotency key | Prevent duplicate charges on retry | Must Have |
| BR-005 | Every transaction is recorded as an immutable ledger entry | Enables auditability and history views | Must Have |
| BR-006 | The system exposes a documented REST contract | Enables frontend and QA integration | Must Have |
| BR-007 | The system is locally runnable by developers | Lowers onboarding and review friction | Should Have |
