# Pagination, Filtering, and Sorting

## Current List Endpoints

| Endpoint | Pagination | Filtering | Sorting |
|---|---|---|---|
| `GET /accounts` | Not exposed | Current user only | Backend-defined |
| `GET /accounts/{id}/transactions` | Query accepts `page`, `size`; Phase 1 response remains list envelope without total counts | `type`, `from`, `to` | Created time descending by repository/index intent |

## Transaction History Query Parameters

| Parameter | Type | Required | Notes |
|---|---|---:|---|
| `type` | enum | No | `DEPOSIT`, `WITHDRAW`, `TRANSFER_DEBIT`, `TRANSFER_CREDIT` |
| `from` | instant | No | Lower created-at bound |
| `to` | instant | No | Upper created-at bound |
| `page` | integer | No | Defaults to `0` |
| `size` | integer | No | Defaults to `20` |

## Phase 1 Decision

The Phase 1 contract returns `ApiResponse<List<TransactionResponse>>` for transaction history. UI must not require `totalElements`, `totalPages`, or other server pagination metadata unless the backend contract is deliberately changed.

## Future Option

If later clients need server total counts, update service/repository/controller/OpenAPI/frontend specs together to add a documented pagination metadata object.
