# Headers

| Header | Required | Applies To | Notes |
|---|---:|---|---|
| `Content-Type: application/json` | Yes | Requests with body | POST requests |
| `Authorization: Bearer <token>` | Yes | Protected endpoints | All except register/login |
| `X-Idempotency-Key` | Yes | `POST /transactions/transfer` | Prevents duplicate transfer execution. Deposit/withdraw idempotency is tracked as a hardening decision. |
| `X-Correlation-Id` | No | All endpoints | Echoed or generated for tracing |
