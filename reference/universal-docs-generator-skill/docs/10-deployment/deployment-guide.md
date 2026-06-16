# Deployment Guide

    > Project: {{PROJECT_NAME}}  
    > Version: {{VERSION}}  
    > Owner: {{OWNER}}  
    > Last updated: {{DATE}}  
    > Status: Draft / In Review / Approved


## Environments
| Environment | Purpose | URL | Owner |
|---|---|---|---|
| Local | Development | localhost | Developers |
| Staging | Testing/UAT | TBD | DevOps |
| Production | Live users | TBD | DevOps |

## Deployment Steps
1. Confirm release version.
2. Run tests.
3. Build application.
4. Apply database migrations.
5. Deploy backend.
6. Deploy frontend.
7. Run smoke tests.
8. Monitor logs and metrics.

## Post-deployment Verification
- [ ] App loads
- [ ] Login works
- [ ] Critical API works
- [ ] Database migration successful
- [ ] Error rate normal


    ---

    ## Change Log
    | Version | Date | Author | Change |
    |---|---|---|---|
    | 0.1 | {{DATE}} | {{AUTHOR}} | Initial draft |
