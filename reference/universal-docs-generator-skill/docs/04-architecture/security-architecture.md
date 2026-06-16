# Security Architecture

    > Project: {{PROJECT_NAME}}  
    > Version: {{VERSION}}  
    > Owner: {{OWNER}}  
    > Last updated: {{DATE}}  
    > Status: Draft / In Review / Approved


## Security Goals
- Protect user data
- Prevent unauthorized access
- Maintain auditability
- Secure external integrations

## Authentication
- Method: Session / JWT / OAuth / SSO / Other
- Token/session expiration: TBD
- Refresh flow: TBD

## Authorization
- Model: RBAC / ABAC / Ownership-based / Hybrid
- Permission source: `docs/03-requirements/permissions-matrix.md`

## Data Protection
| Data Type | Classification | Storage Protection | Transmission Protection |
|---|---|---|---|
| User data | Confidential | Encryption / access controls | HTTPS |

## Threats and Mitigations
| Threat | Mitigation | Owner |
|---|---|---|
| Broken access control | Server-side permission checks | Backend |
| Injection | Parameterized queries and validation | Backend |
| Sensitive data exposure | Encryption and logging hygiene | Backend/Ops |


    ---

    ## Change Log
    | Version | Date | Author | Change |
    |---|---|---|---|
    | 0.1 | {{DATE}} | {{AUTHOR}} | Initial draft |
