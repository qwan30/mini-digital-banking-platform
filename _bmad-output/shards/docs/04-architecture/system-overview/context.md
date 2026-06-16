# Context

```mermaid
flowchart LR
    Guest["Guest"] --> Frontend["Next.js app"]
    Customer["Authenticated customer"] --> Frontend
    Frontend --> API["MiniBank API"]
    API --> Postgres["PostgreSQL"]
    API --> Logs["Application logs"]
    CI["GitHub Actions"] --> Build["Build, test, Docker image"]
```
