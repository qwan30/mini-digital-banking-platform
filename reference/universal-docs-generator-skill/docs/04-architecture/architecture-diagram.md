# Architecture Diagram

    > Project: {{PROJECT_NAME}}  
    > Version: {{VERSION}}  
    > Owner: {{OWNER}}  
    > Last updated: {{DATE}}  
    > Status: Draft / In Review / Approved


## System Context Diagram
```mermaid
graph LR
  Visitor[Visitor] --> Web[Web App]
  Web --> API[Backend API]
  API --> DB[(Primary Database)]
  API --> Cache[(Cache)]
  API --> Queue[(Queue)]
  API --> Email[Email Provider]
```

## Container Diagram
```mermaid
graph TD
  Browser[Browser] --> Frontend[Frontend App]
  Frontend --> Backend[Backend API]
  Backend --> Database[(Database)]
  Backend --> Storage[(Object Storage)]
```

## Notes
Replace diagrams with project-specific architecture diagrams.


    ---

    ## Change Log
    | Version | Date | Author | Change |
    |---|---|---|---|
    | 0.1 | {{DATE}} | {{AUTHOR}} | Initial draft |
