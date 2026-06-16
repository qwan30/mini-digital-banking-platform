# User Stories

| Story ID | Actor | Story | Acceptance Criteria |
|---|---|---|---|
| US-001 | Guest | As a guest, I want to register so that I can use the banking platform. | Email must be unique; invalid data returns field errors |
| US-002 | Customer | As a customer, I want to log in so that I can access my accounts. | Valid credentials return a token; invalid credentials return `401` |
| US-003 | Customer | As a customer, I want to create an account so that I can hold funds. | Account starts active with zero balance |
| US-004 | Customer | As a customer, I want to deposit funds so that my account balance increases. | Positive amount creates a deposit transaction |
| US-005 | Customer | As a customer, I want to withdraw funds so that I can reduce my balance. | Insufficient funds are rejected |
| US-006 | Customer | As a customer, I want to transfer money safely so that retries do not duplicate charges. | Same idempotency key does not double debit |
| US-007 | Customer | As a customer, I want to see transaction history so that I can audit activity. | Only owned account history is visible |

