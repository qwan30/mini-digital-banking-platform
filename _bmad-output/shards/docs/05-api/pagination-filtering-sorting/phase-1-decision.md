# Phase 1 Decision

The Phase 1 contract returns `ApiResponse<List<TransactionResponse>>` for transaction history. UI must not require `totalElements`, `totalPages`, or other server pagination metadata unless the backend contract is deliberately changed.
