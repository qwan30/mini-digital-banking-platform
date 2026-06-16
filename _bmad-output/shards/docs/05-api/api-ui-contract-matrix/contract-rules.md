# Contract Rules

- This matrix maps screens to backend endpoints so UI, API, tests, and docs stay aligned.
- `Mock OK` means UI/component tests may mock data for fast feedback.
- `Real API Required` means release evidence must use the actual backend/database.
- Phase 1 transaction history uses `ApiResponse<List<TransactionResponse>>`; UI must not require server pagination metadata until the backend contract changes.
