# Harness Architecture Entry Point

The project-specific architecture source of truth is
`docs/04-architecture/architecture.md`.

This file exists because the harness expects a stable `docs/ARCHITECTURE.md`
entrypoint. Keep it as a short routing document instead of duplicating the full
architecture package.

## Current Stack

| Area | Current Choice |
| --- | --- |
| Backend | Spring Boot 3.3.x, Java 17 compile target |
| Backend shape | Modular monolith |
| Modules | `domain`, `application`, `infrastructure`, `controller`, `start` |
| Frontend | Next.js 16, React 19, TypeScript |
| Database | PostgreSQL 15 with Flyway |

## Boundary Rule

Use the established backend dependency flow:

```text
controller -> application -> domain
infrastructure -> domain
start -> all modules
```

Domain logic stays framework independent. Application services orchestrate use
cases through domain ports. Infrastructure owns persistence and migrations.
Controller owns REST endpoints, security filters, response envelopes, and
exception translation.

## Before Architecture Changes

Read:

1. `docs/04-architecture/architecture.md`
2. `docs/04-architecture/module-breakdown.md`
3. `docs/04-architecture/domain-class-diagram.md`
4. `docs/04-architecture/security-architecture.md`
5. `docs/00-overview/decision-log.md`

Record architecture-impacting changes in `docs/decisions/` or the existing
decision log before treating them as settled.
