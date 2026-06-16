# Diagram Index

| Field | Value |
|---|---|
| Project | Mini Digital Banking Platform |
| Status | Current diagram coverage |
| Last updated | 2026-05-22 |

## Purpose

This index lists the project diagrams used for implementation, review, and handover. Diagrams are written in Mermaid so they can stay versioned with the Markdown documentation.

## Coverage Matrix

| Diagram Type | Status | Primary File | Purpose |
|---|---|---|---|
| Use case diagram | Completed | [../03-requirements/use-case-diagram.md](../03-requirements/use-case-diagram.md) | Shows actors, system boundary, and core banking use cases. |
| Use case table | Completed | [../03-requirements/use-cases.md](../03-requirements/use-cases.md) | Defines use case IDs, actors, preconditions, and outcomes. |
| Domain class diagram | Completed | [../04-architecture/domain-class-diagram.md](../04-architecture/domain-class-diagram.md) | Shows domain aggregates, value objects, repository ports, and services. |
| System/module flow | Completed | [../04-architecture/architecture.md](../04-architecture/architecture.md) | Shows modular monolith runtime flow. |
| System overview | Completed | [../04-architecture/system-overview.md](../04-architecture/system-overview.md) | Shows frontend, backend, database, and future services context. |
| ERD | Completed | [../06-database/erd.md](../06-database/erd.md) | Shows current and target persistence relationships. |
| State machine | Completed | [../07-flows/state-machine.md](../07-flows/state-machine.md) | Shows user, account, transfer idempotency, and session states. |
| Sequence diagrams | Completed | [../07-flows/sequence-diagrams.md](../07-flows/sequence-diagrams.md) | Shows auth, account, deposit/withdraw, transfer, and transaction history interactions. |
| Activity diagrams | Completed | [../07-flows/activity-diagrams.md](../07-flows/activity-diagrams.md) | Shows step-by-step business activities and decisions. |
| User flow | Completed | [../07-flows/user-flow.md](../07-flows/user-flow.md) | Shows customer UI navigation flow. |

## Maintenance Rule

When implementation changes a flow, endpoint, entity, or state transition, update the matching diagram before updating generated BMAD shards.
