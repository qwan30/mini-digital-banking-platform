# Transaction History Query Parameters

| Parameter | Type | Required | Notes |
|---|---|---:|---|
| `type` | enum | No | `DEPOSIT`, `WITHDRAW`, `TRANSFER_DEBIT`, `TRANSFER_CREDIT` |
| `from` | instant | No | Lower created-at bound |
| `to` | instant | No | Upper created-at bound |
| `page` | integer | No | Defaults to `0` |
| `size` | integer | No | Defaults to `20` |
