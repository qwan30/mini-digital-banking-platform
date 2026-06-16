# Auth API

    > Project: {{PROJECT_NAME}}  
    > Version: {{VERSION}}  
    > Owner: {{OWNER}}  
    > Last updated: {{DATE}}  
    > Status: Draft / In Review / Approved


## Endpoints
| Method | Path | Purpose | Auth |
|---|---|---|---|
| POST | `/auth/register` | Register new account | Public |
| POST | `/auth/login` | Login | Public |
| POST | `/auth/logout` | Logout | Required |
| POST | `/auth/refresh` | Refresh token/session | Required |
| GET | `/auth/me` | Get current user | Required |

## Login Contract
### `POST /auth/login`

**Request**
```json
{
  "email": "user@example.com",
  "password": "********"
}
```

**Response**
```json
{
  "success": true,
  "data": {
    "user": {},
    "accessToken": "...",
    "refreshToken": "..."
  }
}
```


    ---

    ## Change Log
    | Version | Date | Author | Change |
    |---|---|---|---|
    | 0.1 | {{DATE}} | {{AUTHOR}} | Initial draft |
