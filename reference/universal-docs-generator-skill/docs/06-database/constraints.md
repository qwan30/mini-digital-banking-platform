# Database Constraints

    > Project: {{PROJECT_NAME}}  
    > Version: {{VERSION}}  
    > Owner: {{OWNER}}  
    > Last updated: {{DATE}}  
    > Status: Draft / In Review / Approved


## Primary Keys
| Table | Primary Key | Notes |
|---|---|---|
| TBD | id | TBD |

## Foreign Keys
| Table | Column | References | On Delete | Notes |
|---|---|---|---|---|
| TBD | user_id | users.id | RESTRICT/CASCADE/SET NULL | TBD |

## Unique Constraints
| Table | Columns | Reason |
|---|---|---|
| users | email | Prevent duplicate accounts |

## Check Constraints
| Table | Constraint | Reason |
|---|---|---|
| TBD | amount >= 0 | Prevent negative amount |


    ---

    ## Change Log
    | Version | Date | Author | Change |
    |---|---|---|---|
    | 0.1 | {{DATE}} | {{AUTHOR}} | Initial draft |
