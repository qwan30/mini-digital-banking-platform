# Logging Guide

    > Project: {{PROJECT_NAME}}  
    > Version: {{VERSION}}  
    > Owner: {{OWNER}}  
    > Last updated: {{DATE}}  
    > Status: Draft / In Review / Approved


## Logging Principles
- Log enough context to debug issues.
- Do not log passwords, tokens, secrets, or sensitive data.
- Use structured logs when possible.

## Log Levels
| Level | Usage |
|---|---|
| DEBUG | Local/development diagnostics |
| INFO | Normal business/system events |
| WARN | Recoverable unexpected behavior |
| ERROR | Failed operation requiring attention |
| FATAL | System cannot continue |

## Required Log Fields
| Field | Description |
|---|---|
| timestamp | Event time |
| level | Log level |
| requestId | Correlation ID |
| userId | User ID if available |
| message | Human-readable message |


    ---

    ## Change Log
    | Version | Date | Author | Change |
    |---|---|---|---|
    | 0.1 | {{DATE}} | {{AUTHOR}} | Initial draft |
