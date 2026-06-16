# Database Flow

    > Project: {{PROJECT_NAME}}  
    > Version: {{VERSION}}  
    > Owner: {{OWNER}}  
    > Last updated: {{DATE}}  
    > Status: Draft / In Review / Approved


## Data Flow Overview
Describe how data is created, updated, read, archived, and deleted.

## Flow Template
### Flow: TBD
1. Actor performs action.
2. API validates request.
3. Service checks business rules.
4. Database transaction starts.
5. Main record is created/updated.
6. Related records are created/updated.
7. Event/notification is emitted if needed.
8. Transaction commits.

## Table Interaction Matrix
| Workflow | Tables Read | Tables Written | Transaction Required? |
|---|---|---|---|
| TBD | TBD | TBD | Yes/No |


    ---

    ## Change Log
    | Version | Date | Author | Change |
    |---|---|---|---|
    | 0.1 | {{DATE}} | {{AUTHOR}} | Initial draft |
