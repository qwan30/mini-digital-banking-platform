# Slice 08 - Transaction History API And Ledger UI

Status: In Progress

Goal: Align transaction history as a ledger list, not an unproven paginated contract.

Source docs:
- [Pagination, Filtering, Sorting](../../docs/05-api/pagination-filtering-sorting.md)
- [API Contract](../../docs/05-api/api-contract.md)
- [API/UI Contract Matrix](../../docs/05-api/api-ui-contract-matrix.md)
- [Frontend UI Requirements](../../docs/08-ui-ux/frontend-specs/FE-01_UI_Requirements.md)

Execution tasks:
- [x] Use `ApiResponse<List<TransactionResponse>>` for Phase 1 transaction history.
- [ ] Remove conflicting server total-count expectations from UI and tests.
- [x] Keep local UI sorting/filtering expectations explicit.
- [x] Document future pagination as roadmap only.

Done evidence:
- Backend, API docs, UI docs, frontend types, and tests agree on transaction history shape.
- Current repo gap: backend returns a list envelope, but frontend `transaction.api.ts` still expects `PaginatedResponse<Transaction>`.
