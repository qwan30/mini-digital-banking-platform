# Error Codes

| Code | HTTP | Meaning | Typical Cause |
|---|---:|---|---|
| `VALIDATION_ERROR` | 400 | Request payload, path, or query validation failed | Invalid JSON or amount below minimum |
| `SELF_TRANSFER_NOT_ALLOWED` | 400 | Sender and receiver account are the same | Transfer source equals destination |
| `INVALID_CREDENTIALS` | 401 | Login failed | Wrong email/password |
| `UNAUTHORIZED` | 401 | Authentication missing or invalid | Missing/expired JWT |
| `FORBIDDEN` | 403 | Caller is authenticated but not allowed | Accessing another user's account |
| `NOT_FOUND` | 404 | Resource does not exist | Unknown account/user |
| `DUPLICATE_EMAIL` | 409 | Email already registered | Registering existing email |
| `IDEMPOTENCY_KEY_REUSED` | 409 | Same key reused for different payload | Conflicting retry request |
| `INSUFFICIENT_BALANCE` | 422 | Balance is not enough | Withdraw/transfer too high |
| `ACCOUNT_NOT_ACTIVE` | 422 | Account status blocks operation | Frozen or closed account |
| `IDEMPOTENT_REPLAY` | 200 | Original result replayed for duplicate safe retry | Same transfer retry |
| `INTERNAL_ERROR` | 500 | Unexpected server failure | Unhandled exception |

