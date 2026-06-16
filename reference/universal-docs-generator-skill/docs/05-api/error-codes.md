# Error Codes

    > Project: {{PROJECT_NAME}}  
    > Version: {{VERSION}}  
    > Owner: {{OWNER}}  
    > Last updated: {{DATE}}  
    > Status: Draft / In Review / Approved


## Standard Error Format
```json
{
  "success": false,
  "message": "Validation failed",
  "errors": [
    {
      "code": "VALIDATION_ERROR",
      "field": "email",
      "message": "Email is required"
    }
  ]
}
```

## Error Code List
| HTTP Status | Error Code | Meaning | Suggested Client Behavior |
|---:|---|---|---|
| 400 | VALIDATION_ERROR | Invalid request input | Show field errors |
| 401 | UNAUTHORIZED | Auth required or invalid token | Redirect to login |
| 403 | FORBIDDEN | User lacks permission | Show access denied |
| 404 | NOT_FOUND | Resource does not exist | Show not found |
| 409 | CONFLICT | Duplicate or invalid state | Show conflict message |
| 422 | BUSINESS_RULE_VIOLATION | Rule prevents action | Show rule-specific message |
| 500 | INTERNAL_SERVER_ERROR | Unexpected server error | Show generic error |


    ---

    ## Change Log
    | Version | Date | Author | Change |
    |---|---|---|---|
    | 0.1 | {{DATE}} | {{AUTHOR}} | Initial draft |
