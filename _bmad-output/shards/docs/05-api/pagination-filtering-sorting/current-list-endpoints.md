# Current List Endpoints

| Endpoint | Pagination | Filtering | Sorting |
|---|---|---|---|
| `GET /accounts` | Not exposed | Current user only | Backend-defined |
| `GET /accounts/{id}/transactions` | Query accepts `page`, `size`; Phase 1 response remains list envelope without total counts | `type`, `from`, `to` | Created time descending by repository/index intent |
