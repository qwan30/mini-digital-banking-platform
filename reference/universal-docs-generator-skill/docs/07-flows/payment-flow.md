# Payment Flow

    > Project: {{PROJECT_NAME}}  
    > Version: {{VERSION}}  
    > Owner: {{OWNER}}  
    > Last updated: {{DATE}}  
    > Status: Draft / In Review / Approved


## Payment Scope
Use this document only if the project involves payment, invoices, credits, subscriptions, escrow, refund, or payout.

## Payment Flow Inventory
| Flow ID | Name | Actors | Payment Provider | Status |
|---|---|---|---|---|
| PAY-001 | TBD | User, System | TBD | Planned |

## Payment Status Machine
```mermaid
stateDiagram-v2
  [*] --> PENDING
  PENDING --> PAID: payment_success
  PENDING --> FAILED: payment_failed
  PAID --> REFUNDED: refund_success
```

## Risk Controls
- Idempotency keys for payment requests
- Webhook signature verification
- Audit logs for financial events
- Clear refund policy


    ---

    ## Change Log
    | Version | Date | Author | Change |
    |---|---|---|---|
    | 0.1 | {{DATE}} | {{AUTHOR}} | Initial draft |
