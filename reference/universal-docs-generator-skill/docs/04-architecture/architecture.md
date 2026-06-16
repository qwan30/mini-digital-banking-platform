# Architecture

    > Project: {{PROJECT_NAME}}  
    > Version: {{VERSION}}  
    > Owner: {{OWNER}}  
    > Last updated: {{DATE}}  
    > Status: Draft / In Review / Approved


## Architecture Style
- Monolith / Modular Monolith / Microservices / Serverless / Event-driven / Other

## Architecture Principles
- Keep business logic server-side
- Keep modules loosely coupled
- Enforce permissions at API layer
- Prefer explicit state transitions
- Document all external dependencies

## Logical Architecture
```mermaid
graph TD
  FE[Frontend] --> API[API Layer]
  API --> Service[Service Layer]
  Service --> Repo[Repository/Data Access]
  Repo --> DB[(Database)]
```

## Runtime View
Describe request lifecycle, authentication flow, caching, background jobs, and notification flow.

## Trade-offs
| Decision | Benefit | Cost / Risk |
|---|---|---|
| TBD | TBD | TBD |


    ---

    ## Change Log
    | Version | Date | Author | Change |
    |---|---|---|---|
    | 0.1 | {{DATE}} | {{AUTHOR}} | Initial draft |
