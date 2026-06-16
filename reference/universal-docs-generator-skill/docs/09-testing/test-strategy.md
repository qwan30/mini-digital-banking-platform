# Test Strategy

    > Project: {{PROJECT_NAME}}  
    > Version: {{VERSION}}  
    > Owner: {{OWNER}}  
    > Last updated: {{DATE}}  
    > Status: Draft / In Review / Approved


## Strategy Overview
Describe the overall approach to quality assurance.

## Test Pyramid
- Unit tests: High coverage for business logic
- Integration tests: API/service/database integration
- E2E tests: Critical user journeys only
- Manual tests: Exploratory, visual, usability, acceptance

## Automation Strategy
| Area | Automate? | Tool | Reason |
|---|---|---|---|
| Unit | Yes | TBD | Fast feedback |
| Integration | Yes | TBD | Detect module contract issues |
| E2E | Selective | TBD | Protect critical flows |
| Manual | Partially | Checklist | Human validation |

## Risk-based Testing
| Risk | Test Focus | Priority |
|---|---|---|
| Auth/permission bug | Auth and authorization tests | High |
| Payment/data loss | Integration and E2E tests | High |


    ---

    ## Change Log
    | Version | Date | Author | Change |
    |---|---|---|---|
    | 0.1 | {{DATE}} | {{AUTHOR}} | Initial draft |
