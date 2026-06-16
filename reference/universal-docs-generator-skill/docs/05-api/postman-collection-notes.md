# Postman Collection Notes

    > Project: {{PROJECT_NAME}}  
    > Version: {{VERSION}}  
    > Owner: {{OWNER}}  
    > Last updated: {{DATE}}  
    > Status: Draft / In Review / Approved


## Purpose
Use this document to describe how to use the API test collection.

## Collection Structure
- Auth
- Core Module APIs
- Admin APIs
- Negative test cases
- Regression smoke tests

## Environment Variables
| Variable | Example | Description |
|---|---|---|
| `base_url` | `http://localhost:3000/api` | API base URL |
| `access_token` | `ey...` | Auth token |

## How to Run
1. Import the collection.
2. Select environment.
3. Run Auth login request.
4. Run module requests.
5. Verify expected responses.


    ---

    ## Change Log
    | Version | Date | Author | Change |
    |---|---|---|---|
    | 0.1 | {{DATE}} | {{AUTHOR}} | Initial draft |
