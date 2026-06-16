# Admin Flow

    > Project: {{PROJECT_NAME}}  
    > Version: {{VERSION}}  
    > Owner: {{OWNER}}  
    > Last updated: {{DATE}}  
    > Status: Draft / In Review / Approved


## Admin Flow Inventory
| Flow ID | Flow | Admin Action | System Effect | Audit Required? |
|---|---|---|---|---|
| AF-001 | Manage users | Update user status | User status changes | Yes |

## Admin Action Rules
- Admin actions must be permission-protected.
- Critical admin actions should be logged.
- Destructive actions should require confirmation.

## Flow Detail Template
### AF-001: Flow Name
1. Admin opens admin screen.
2. Admin selects record.
3. Admin performs action.
4. System validates permission.
5. System updates data and writes audit log.


    ---

    ## Change Log
    | Version | Date | Author | Change |
    |---|---|---|---|
    | 0.1 | {{DATE}} | {{AUTHOR}} | Initial draft |
