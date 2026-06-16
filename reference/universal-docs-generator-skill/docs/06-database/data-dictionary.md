# Data Dictionary

    > Project: {{PROJECT_NAME}}  
    > Version: {{VERSION}}  
    > Owner: {{OWNER}}  
    > Last updated: {{DATE}}  
    > Status: Draft / In Review / Approved


## Entity Dictionary
### Entity: `{{EntityName}}`
| Field | Type | Description | Validation | Example |
|---|---|---|---|---|
| id | string/uuid | Unique identifier | Required | `uuid` |
| createdAt | datetime | Creation time | Required | `2026-01-01T00:00:00Z` |

## Enum Dictionary
| Enum | Values | Description |
|---|---|---|
| Status | DRAFT, ACTIVE, ARCHIVED | TBD |

## Sensitive Fields
| Field | Entity | Sensitivity | Protection |
|---|---|---|---|
| email | User | Personal Data | Access control |


    ---

    ## Change Log
    | Version | Date | Author | Change |
    |---|---|---|---|
    | 0.1 | {{DATE}} | {{AUTHOR}} | Initial draft |
