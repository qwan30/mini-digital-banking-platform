# API Contract

    > Project: {{PROJECT_NAME}}  
    > Version: {{VERSION}}  
    > Owner: {{OWNER}}  
    > Last updated: {{DATE}}  
    > Status: Draft / In Review / Approved


## Contract Rules
- All API responses must use the common response format.
- Validation errors must return field-level details.
- All protected endpoints require authentication.
- Authorization must be enforced server-side.
- Pagination must be consistent across list endpoints.

## Endpoint Template
### `METHOD /resource/path`

**Purpose:** TBD

**Auth:** Public / Required / Admin only

**Request Params**
| Name | Type | Required | Description |
|---|---|---:|---|
| id | string | Yes | Resource ID |

**Request Body**
```json
{
  "field": "value"
}
```

**Success Response**
```json
{
  "success": true,
  "data": {},
  "message": "Success"
}
```

**Error Responses**
| Status | Code | Meaning |
|---:|---|---|
| 400 | VALIDATION_ERROR | Invalid input |
| 401 | UNAUTHORIZED | Missing/invalid auth |
| 403 | FORBIDDEN | Permission denied |
| 404 | NOT_FOUND | Resource not found |


    ---

    ## Change Log
    | Version | Date | Author | Change |
    |---|---|---|---|
    | 0.1 | {{DATE}} | {{AUTHOR}} | Initial draft |
