# Permissions Matrix

    > Project: {{PROJECT_NAME}}  
    > Version: {{VERSION}}  
    > Owner: {{OWNER}}  
    > Last updated: {{DATE}}  
    > Status: Draft / In Review / Approved


## Role Definitions
| Role | Description |
|---|---|
| Admin | Full system management |
| User | Standard authenticated user |
| Guest | Unauthenticated visitor |

## Permissions
| Resource / Action | Guest | User | Admin | Notes |
|---|---:|---:|---:|---|
| View public content | Yes | Yes | Yes | TBD |
| Create own record | No | Yes | Yes | TBD |
| Update own record | No | Yes | Yes | TBD |
| Delete any record | No | No | Yes | TBD |

## Authorization Rules
- Backend must enforce all permissions.
- Frontend hiding a button is not sufficient security.
- Unauthorized requests return `403 Forbidden`.
- Unauthenticated requests return `401 Unauthorized`.


    ---

    ## Change Log
    | Version | Date | Author | Change |
    |---|---|---|---|
    | 0.1 | {{DATE}} | {{AUTHOR}} | Initial draft |
