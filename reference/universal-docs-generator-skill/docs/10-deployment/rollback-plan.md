# Rollback Plan

    > Project: {{PROJECT_NAME}}  
    > Version: {{VERSION}}  
    > Owner: {{OWNER}}  
    > Last updated: {{DATE}}  
    > Status: Draft / In Review / Approved


## Rollback Triggers
- Critical production bug
- Data corruption risk
- Failed migration
- Error rate exceeds threshold
- Core workflow unavailable

## Rollback Steps
1. Announce rollback decision.
2. Stop new deployment traffic if applicable.
3. Revert application version.
4. Revert database migration if required and safe.
5. Restore backup if required.
6. Run smoke tests.
7. Monitor system.
8. Communicate status.

## Rollback Risks
| Risk | Mitigation |
|---|---|
| Data migration not reversible | Backup before migration |
| Users performed actions on new version | Define data reconciliation plan |


    ---

    ## Change Log
    | Version | Date | Author | Change |
    |---|---|---|---|
    | 0.1 | {{DATE}} | {{AUTHOR}} | Initial draft |
