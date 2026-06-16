# Migration Guide

    > Project: {{PROJECT_NAME}}  
    > Version: {{VERSION}}  
    > Owner: {{OWNER}}  
    > Last updated: {{DATE}}  
    > Status: Draft / In Review / Approved


## Migration Rules
- Every schema change must have a migration file.
- Migrations must be reversible when possible.
- Production migrations must be tested in staging.
- Data migrations must include backup/rollback instructions.

## Migration Checklist
- [ ] Migration created
- [ ] Migration tested locally
- [ ] Migration tested on staging
- [ ] Backward compatibility reviewed
- [ ] Rollback plan written
- [ ] Backup completed before production

## Migration Log
| Migration ID | Description | Author | Date | Status |
|---|---|---|---|---|
| 0001 | Initial schema | TBD | {{DATE}} | Planned |


    ---

    ## Change Log
    | Version | Date | Author | Change |
    |---|---|---|---|
    | 0.1 | {{DATE}} | {{AUTHOR}} | Initial draft |
