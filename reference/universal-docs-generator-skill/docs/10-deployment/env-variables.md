# Environment Variables

    > Project: {{PROJECT_NAME}}  
    > Version: {{VERSION}}  
    > Owner: {{OWNER}}  
    > Last updated: {{DATE}}  
    > Status: Draft / In Review / Approved


## Rules
- Never commit real secrets.
- Keep `.env.example` updated.
- Document every required variable.

## Variables
| Name | Required | Environment | Example | Description |
|---|---:|---|---|---|
| `DATABASE_URL` | Yes | All | `postgres://...` | Database connection string |
| `JWT_SECRET` | Yes | Backend | `change-me` | Token signing secret |
| `APP_URL` | Yes | Frontend/Backend | `http://localhost:3000` | Application URL |

## Secret Rotation
| Secret | Rotation Frequency | Owner | Notes |
|---|---|---|---|
| TBD | TBD | TBD | TBD |


    ---

    ## Change Log
    | Version | Date | Author | Change |
    |---|---|---|---|
    | 0.1 | {{DATE}} | {{AUTHOR}} | Initial draft |
