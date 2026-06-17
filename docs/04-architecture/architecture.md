# Architecture

| Field | Value |
|---|---|
| Style | Modular monolith with clean module boundaries |
| Backend | Spring Boot 3.3.x, Java 17 compile target |
| Frontend | Next.js 16, React 19, TypeScript |
| Database | PostgreSQL 15 with Flyway |
| Last updated | 2026-06-17 |

## Overview

The backend is a multi-module Maven project:

```text
controller -> application -> domain
infrastructure -> domain
start -> all modules
```

The architecture keeps domain logic independent from Spring/JPA, while application services orchestrate use cases through domain repository ports. Infrastructure owns JPA entities, repositories, migrations, and event adapters. Controller owns REST endpoints, security filters, API response envelopes, and exception translation.

## Source-Derived Architecture Metrics

| Metric | Current value | Source |
| --- | ---: | --- |
| Backend Maven modules | 5 | `app/backend/pom.xml` |
| Controller Java files | 20 | `app/backend/controller/src/main/java` |
| Method-level controller mappings | 15 | controller mapping scan |
| Flyway migrations | 7 | `app/backend/infrastructure/src/main/resources/db/migration` |
| Frontend page files | 11 | `app/frontend/src/app` |
| GitNexus graph | 7,437 nodes / 11,833 edges / 225 flows | [../reference/gitnexus-codebase-scan.md](../reference/gitnexus-codebase-scan.md) |

## Quality Attribute Decisions

| ID | Decision | Reason |
|---|---|---|
| ADR-001 | Use modular monolith for Phase 1 | Keeps deployment simple while preserving module boundaries |
| ADR-002 | Use PostgreSQL and Flyway | Provides transactional correctness and repeatable schema evolution |
| ADR-003 | Use `BigDecimal` and `DECIMAL(19,4)` for money | Avoids floating point rounding errors |
| ADR-004 | Use pessimistic locking for balance mutation paths | Reduces race-condition risk in transfers and withdrawals |
| ADR-005 | Use idempotency log for transfers | Protects clients from duplicate retry execution |
| ADR-006 | Use standard API envelopes | Simplifies frontend and QA expectations |

## Main Runtime Flow

```mermaid
flowchart LR
    Browser["Next.js frontend"] --> API["Spring Boot REST API"]
    API --> Controller["controller module"]
    Controller --> Application["application module"]
    Application --> Domain["domain module"]
    Application --> Infra["infrastructure adapters"]
    Infra --> DB["PostgreSQL"]
```

## References

- [system-overview.md](system-overview.md)
- [module-breakdown.md](module-breakdown.md)
- [domain-class-diagram.md](domain-class-diagram.md)
- [security-architecture.md](security-architecture.md)
- [../05-api/api-contract.md](../05-api/api-contract.md)
- [../06-database/db-schema.md](../06-database/db-schema.md)
- [../reference/gitnexus-codebase-scan.md](../reference/gitnexus-codebase-scan.md)
