# Entity Relationship Diagram

    > Project: {{PROJECT_NAME}}  
    > Version: {{VERSION}}  
    > Owner: {{OWNER}}  
    > Last updated: {{DATE}}  
    > Status: Draft / In Review / Approved


## ERD
```mermaid
erDiagram
  USER ||--o{ SESSION : has
  USER {
    string id PK
    string email
    string name
    datetime created_at
  }
  SESSION {
    string id PK
    string user_id FK
    datetime expires_at
  }
```

## Notes
Replace this diagram with project-specific entities and relationships.


    ---

    ## Change Log
    | Version | Date | Author | Change |
    |---|---|---|---|
    | 0.1 | {{DATE}} | {{AUTHOR}} | Initial draft |
