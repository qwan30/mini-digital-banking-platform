# Main Runtime Flow

```mermaid
flowchart LR
    Browser["Next.js frontend"] --> API["Spring Boot REST API"]
    API --> Controller["controller module"]
    Controller --> Application["application module"]
    Application --> Domain["domain module"]
    Application --> Infra["infrastructure adapters"]
    Infra --> DB["PostgreSQL"]
```
