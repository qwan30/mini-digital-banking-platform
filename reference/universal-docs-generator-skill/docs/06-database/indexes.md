# Database Indexes

    > Project: {{PROJECT_NAME}}  
    > Version: {{VERSION}}  
    > Owner: {{OWNER}}  
    > Last updated: {{DATE}}  
    > Status: Draft / In Review / Approved


## Index Strategy
Indexes should support common read patterns and avoid unnecessary write overhead.

## Index List
| Table | Columns | Type | Reason | Query Supported |
|---|---|---|---|---|
| users | email | unique | Login lookup | `WHERE email = ?` |
| TBD | TBD | normal/composite/unique | TBD | TBD |

## Slow Query Review
| Query | Current Issue | Proposed Index | Status |
|---|---|---|---|
| TBD | TBD | TBD | Planned |


    ---

    ## Change Log
    | Version | Date | Author | Change |
    |---|---|---|---|
    | 0.1 | {{DATE}} | {{AUTHOR}} | Initial draft |
