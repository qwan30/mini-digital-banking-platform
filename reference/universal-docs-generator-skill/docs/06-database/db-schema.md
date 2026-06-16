# Database Schema

    > Project: {{PROJECT_NAME}}  
    > Version: {{VERSION}}  
    > Owner: {{OWNER}}  
    > Last updated: {{DATE}}  
    > Status: Draft / In Review / Approved


## Table Template
### Table: `{{table_name}}`

| Column | Type | Nullable | Default | Constraints | Description |
|---|---|---:|---|---|---|
| id | UUID/string | No | generated | PK | Primary key |
| created_at | datetime | No | now |  | Creation timestamp |
| updated_at | datetime | No | now |  | Last update timestamp |

## Relationships
| From Table | Relationship | To Table | Constraint |
|---|---|---|---|
| TBD | many-to-one | TBD | FK |

## Status Fields
Document allowed status values and transitions in `docs/07-flows/state-machine.md`.


    ---

    ## Change Log
    | Version | Date | Author | Change |
    |---|---|---|---|
    | 0.1 | {{DATE}} | {{AUTHOR}} | Initial draft |
