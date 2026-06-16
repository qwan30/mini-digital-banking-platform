# User Flow Diagram

    > Project: {{PROJECT_NAME}}  
    > Version: {{VERSION}}  
    > Owner: {{OWNER}}  
    > Last updated: {{DATE}}  
    > Status: Draft / In Review / Approved


## Main User Flow Diagram
```mermaid
flowchart TD
  A[Landing Page] --> B{Authenticated?}
  B -->|No| C[Login/Register]
  B -->|Yes| D[Dashboard]
  D --> E[Core Feature]
  E --> F[Success State]
```

## Notes
Use this document for visual UX-level flows. Business rules and backend state transitions should be documented in `docs/07-flows/`.


    ---

    ## Change Log
    | Version | Date | Author | Change |
    |---|---|---|---|
    | 0.1 | {{DATE}} | {{AUTHOR}} | Initial draft |
