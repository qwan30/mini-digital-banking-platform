# Module API Template

    > Project: {{PROJECT_NAME}}  
    > Version: {{VERSION}}  
    > Owner: {{OWNER}}  
    > Last updated: {{DATE}}  
    > Status: Draft / In Review / Approved


## Module: {{MODULE_NAME}}

## Entity Summary
| Entity | Description |
|---|---|
| TBD | TBD |

## Endpoints
| Method | Path | Purpose | Auth | Permission |
|---|---|---|---|---|
| GET | `/{{module}}` | List records | Required | TBD |
| POST | `/{{module}}` | Create record | Required | TBD |
| GET | `/{{module}}/{id}` | Get detail | Required | TBD |
| PATCH | `/{{module}}/{id}` | Update record | Required | TBD |
| DELETE | `/{{module}}/{id}` | Delete record | Required | TBD |

## Business Rules
| Rule ID | Enforcement |
|---|---|
| BR-001 | TBD |

## Validation Rules
| Field | Rule | Error Code |
|---|---|---|
| TBD | Required | VALIDATION_ERROR |


    ---

    ## Change Log
    | Version | Date | Author | Change |
    |---|---|---|---|
    | 0.1 | {{DATE}} | {{AUTHOR}} | Initial draft |
