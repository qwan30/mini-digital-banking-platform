# Module Breakdown

| Module | Path | Responsibility | Must Not Own |
|---|---|---|---|
| Domain | `app/backend/domain` | Entities, value objects, domain errors, repository ports, events | Spring MVC, JPA annotations, web DTOs |
| Application | `app/backend/application` | Use cases, commands, service interfaces and implementations | HTTP-specific concerns |
| Infrastructure | `app/backend/infrastructure` | JPA adapters, Flyway migrations, event publisher/listeners | Controller request/response handling |
| Controller | `app/backend/controller` | REST controllers, security, response envelopes, exception mapping | Database schema or domain mutation rules |
| Start | `app/backend/start` | Spring Boot entry point, app configuration, integration tests | Business logic |
| Frontend | `app/frontend` | Customer-facing UI, API client, schemas, hooks, E2E | Backend business rules |

## Dependency Rules

```text
domain: no project module dependency
application: depends on domain
infrastructure: depends on domain
controller: depends on application and domain as needed for enums/errors
start: composes all backend modules
```

