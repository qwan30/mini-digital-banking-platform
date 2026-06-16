# Appendix B — Error Code Catalog

| Error Code                  | HTTP Status | Trigger                                               |
|-----------------------------|-------------|-------------------------------------------------------|
| `VALIDATION_ERROR`          | 400         | Missing or invalid request field                      |
| `DUPLICATE_EMAIL`           | 409         | Email already registered                              |
| `INVALID_CREDENTIALS`       | 401         | Wrong email/password on login                         |
| `UNAUTHORIZED`              | 401         | Missing or expired JWT                                |
| `FORBIDDEN`                 | 403         | Accessing another user's resource                     |
| `ACCOUNT_NOT_FOUND`         | 404         | Account ID does not exist                             |
| `ACCOUNT_NOT_ACTIVE`        | 422         | Transaction on suspended/closed account               |
| `INSUFFICIENT_BALANCE`      | 422         | Withdraw or transfer amount exceeds available balance |
| `SELF_TRANSFER_NOT_ALLOWED` | 400         | Sender and receiver account are the same              |
| `IDEMPOTENCY_CONFLICT`      | 200         | Duplicate request with same idempotency key           |
| `INTERNAL_ERROR`            | 500         | Unhandled server error                                |

---

*SRS v1.0 — Mini Digital Banking Platform — GoTymeX Internship Portfolio*
