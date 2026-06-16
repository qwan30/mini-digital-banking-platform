# Troubleshooting Guide

    > Project: {{PROJECT_NAME}}  
    > Version: {{VERSION}}  
    > Owner: {{OWNER}}  
    > Last updated: {{DATE}}  
    > Status: Draft / In Review / Approved


## Common Issues
| Issue | Symptoms | Possible Cause | Resolution |
|---|---|---|---|
| Login fails | User cannot log in | Invalid credentials/token issue | Check auth logs and token config |
| API slow | High latency | DB query/index issue | Check slow queries and metrics |
| Deployment failed | Build/deploy error | Config or dependency issue | Check pipeline logs |

## Troubleshooting Process
1. Confirm the issue and scope.
2. Check recent deployments or changes.
3. Check logs and metrics.
4. Reproduce in lower environment if possible.
5. Apply fix or rollback.
6. Document root cause.


    ---

    ## Change Log
    | Version | Date | Author | Change |
    |---|---|---|---|
    | 0.1 | {{DATE}} | {{AUTHOR}} | Initial draft |
