# Empty, Loading, and Error States

    > Project: {{PROJECT_NAME}}  
    > Version: {{VERSION}}  
    > Owner: {{OWNER}}  
    > Last updated: {{DATE}}  
    > Status: Draft / In Review / Approved


## State Guidelines
Every screen that fetches or mutates data should define:
- Empty state
- Loading state
- Error state
- Success state
- Permission denied state where applicable

## State Matrix
| Screen | Empty State | Loading State | Error State | Success State |
|---|---|---|---|---|
| TBD | TBD | TBD | TBD | TBD |

## Message Template
| State | Message | Action |
|---|---|---|
| Empty | No records found. | Create new / Clear filters |
| Error | Something went wrong. | Retry |
| Permission denied | You do not have access. | Go back |


    ---

    ## Change Log
    | Version | Date | Author | Change |
    |---|---|---|---|
    | 0.1 | {{DATE}} | {{AUTHOR}} | Initial draft |
