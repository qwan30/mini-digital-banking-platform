# CI/CD Pipeline

    > Project: {{PROJECT_NAME}}  
    > Version: {{VERSION}}  
    > Owner: {{OWNER}}  
    > Last updated: {{DATE}}  
    > Status: Draft / In Review / Approved


## Pipeline Overview
```mermaid
graph LR
  A[Commit] --> B[Install]
  B --> C[Lint]
  C --> D[Test]
  D --> E[Build]
  E --> F[Deploy]
```

## Pipeline Stages
| Stage | Purpose | Required to Pass? |
|---|---|---:|
| Lint | Code quality | Yes |
| Unit test | Verify logic | Yes |
| Integration test | Verify integration | Yes/No |
| Build | Create deployable artifact | Yes |
| Deploy | Release to environment | Yes |

## Branch Rules
| Branch | Purpose | Deployment |
|---|---|---|
| main | Production-ready | Production |
| develop | Integration | Staging |
| feature/* | Feature work | None/Preview |


    ---

    ## Change Log
    | Version | Date | Author | Change |
    |---|---|---|---|
    | 0.1 | {{DATE}} | {{AUTHOR}} | Initial draft |
