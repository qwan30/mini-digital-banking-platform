# State Machine

    > Project: {{PROJECT_NAME}}  
    > Version: {{VERSION}}  
    > Owner: {{OWNER}}  
    > Last updated: {{DATE}}  
    > Status: Draft / In Review / Approved


## Entity State Machines

### Entity: `{{EntityName}}`
| Current State | Event / Action | Next State | Actor | Guard / Rule |
|---|---|---|---|---|
| DRAFT | Publish | ACTIVE | Owner/Admin | Required fields valid |
| ACTIVE | Archive | ARCHIVED | Owner/Admin | No blocking dependency |

### Diagram
```mermaid
stateDiagram-v2
  [*] --> DRAFT
  DRAFT --> ACTIVE: publish
  ACTIVE --> ARCHIVED: archive
  ARCHIVED --> [*]
```

## Rules
- All status transitions must be validated server-side.
- Invalid transitions must return `409 CONFLICT` or `422 BUSINESS_RULE_VIOLATION`.
- Status changes should be auditable when business-critical.


    ---

    ## Change Log
    | Version | Date | Author | Change |
    |---|---|---|---|
    | 0.1 | {{DATE}} | {{AUTHOR}} | Initial draft |
