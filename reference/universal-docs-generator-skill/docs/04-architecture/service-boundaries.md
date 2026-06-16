# Service Boundaries

    > Project: {{PROJECT_NAME}}  
    > Version: {{VERSION}}  
    > Owner: {{OWNER}}  
    > Last updated: {{DATE}}  
    > Status: Draft / In Review / Approved


## Boundary Principles
- A service/module owns its data model and business rules.
- Cross-module communication must use explicit APIs/events.
- Avoid shared mutable state between services.

## Boundary Table
| Service/Module | Owns | Exposes | Consumes | Notes |
|---|---|---|---|---|
| Auth | Users, sessions | Auth APIs | Email service | TBD |
| TBD | TBD | TBD | TBD | TBD |

## Integration Patterns
- Synchronous REST/GraphQL: TBD
- Asynchronous events: TBD
- Scheduled jobs: TBD


    ---

    ## Change Log
    | Version | Date | Author | Change |
    |---|---|---|---|
    | 0.1 | {{DATE}} | {{AUTHOR}} | Initial draft |
