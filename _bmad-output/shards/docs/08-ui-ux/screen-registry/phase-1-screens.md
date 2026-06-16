# Phase 1 Screens

| Screen ID | Route | Auth | Primary Purpose | API Contract Source |
|---|---|---|---|---|
| SCR-001 | `/login` | Public | Sign in and create access session. | [API/UI Contract Matrix](../05-api/api-ui-contract-matrix.md) |
| SCR-002 | `/register` | Public | Register a demo customer. | [API/UI Contract Matrix](../05-api/api-ui-contract-matrix.md) |
| SCR-003 | `/dashboard` | Customer | Show account summary and recent ledger entries. | [API/UI Contract Matrix](../05-api/api-ui-contract-matrix.md) |
| SCR-004 | `/accounts/new` | Customer | Create checking, savings, or current account. | [API/UI Contract Matrix](../05-api/api-ui-contract-matrix.md) |
| SCR-005 | `/accounts/:id` | Customer | View account detail and immutable ledger history. | [API/UI Contract Matrix](../05-api/api-ui-contract-matrix.md) |
| SCR-006 | `/transfer` | Customer | Transfer funds with idempotency protection. | [API/UI Contract Matrix](../05-api/api-ui-contract-matrix.md) |
| SCR-007 | `/transactions` | Customer | Browse ledger transaction history. | [API/UI Contract Matrix](../05-api/api-ui-contract-matrix.md) |
| SCR-008 | `/profile` | Customer | View authenticated customer profile and session actions. | [API/UI Contract Matrix](../05-api/api-ui-contract-matrix.md) |
| SCR-012 | `/admin` | Admin | Back-office dashboard and review queue entry. | [API/UI Contract Matrix](../05-api/api-ui-contract-matrix.md) |
| SCR-013 | `/admin/accounts` | Admin | Review accounts and perform documented admin actions. | [API/UI Contract Matrix](../05-api/api-ui-contract-matrix.md) |
| SCR-014 | `/admin/audit-log` | Admin | Inspect audit-significant events. | [API/UI Contract Matrix](../05-api/api-ui-contract-matrix.md) |
