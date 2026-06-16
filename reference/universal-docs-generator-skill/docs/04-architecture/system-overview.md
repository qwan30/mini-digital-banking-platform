# System Overview

    > Project: {{PROJECT_NAME}}  
    > Version: {{VERSION}}  
    > Owner: {{OWNER}}  
    > Last updated: {{DATE}}  
    > Status: Draft / In Review / Approved


## High-level Description
Describe the system in 3–5 paragraphs.

## Context Diagram
```mermaid
graph LR
  User[User] --> App[Application]
  App --> API[Backend API]
  API --> DB[(Database)]
  API --> External[External Services]
```

## Main Modules
| Module | Responsibility | Owner |
|---|---|---|
| Auth | Authentication and authorization | TBD |
| Core | Main business workflows | TBD |
| Admin | Admin management | TBD |

## External Dependencies
| System | Purpose | Integration Type | Criticality |
|---|---|---|---|
| TBD | TBD | API/Webhook/File | High/Medium/Low |


    ---

    ## Change Log
    | Version | Date | Author | Change |
    |---|---|---|---|
    | 0.1 | {{DATE}} | {{AUTHOR}} | Initial draft |
