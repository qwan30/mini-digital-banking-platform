# API Overview

    > Project: {{PROJECT_NAME}}  
    > Version: {{VERSION}}  
    > Owner: {{OWNER}}  
    > Last updated: {{DATE}}  
    > Status: Draft / In Review / Approved


## API Style
- REST / GraphQL / gRPC / WebSocket / Hybrid

## Base URLs
| Environment | Base URL |
|---|---|
| Local | `http://localhost:3000/api` |
| Staging | TBD |
| Production | TBD |

## Authentication
Describe authentication mechanism and required headers.

```http
Authorization: Bearer <access_token>
Content-Type: application/json
```

## Common Response Format
```json
{
  "success": true,
  "data": {},
  "message": "OK",
  "errors": []
}
```


    ---

    ## Change Log
    | Version | Date | Author | Change |
    |---|---|---|---|
    | 0.1 | {{DATE}} | {{AUTHOR}} | Initial draft |
