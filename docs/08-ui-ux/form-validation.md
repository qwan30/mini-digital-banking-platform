# Form Validation

| Form | Required Client Validation | Server Validation |
|---|---|---|
| Register | Email format, password, display fields | Duplicate email, request validation |
| Login | Email/password required | Invalid credentials |
| Create account | Optional currency format | Supported currency/default handling |
| Deposit | Amount required and positive | `DecimalMin("0.01")`, ownership |
| Withdraw | Amount required and positive | `DecimalMin("0.01")`, ownership, sufficient funds |
| Transfer | Source, destination, positive amount | UUIDs, ownership, self-transfer, idempotency |

## Error Handling

- Client validation errors should appear near fields.
- Server business errors should appear in the form or page alert area.
- Duplicate transfer retry behavior should be visible enough for QA to verify no double charge occurred.

