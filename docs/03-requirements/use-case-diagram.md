# Use Case Diagram

| Field | Value |
|---|---|
| Scope | Phase 1 modular monolith target |
| Diagram Type | Mermaid flowchart used as a UML-style use case diagram |
| Source Requirements | [use-cases.md](use-cases.md), [functional-requirements.md](functional-requirements.md), [permissions-matrix.md](permissions-matrix.md) |

## System Use Cases

```mermaid
flowchart LR
    Guest["Actor: Guest"]
    Customer["Actor: Customer"]
    Admin["Actor: Admin / Back-office"]
    Reviewer["Actor: Reviewer"]

    subgraph System["Mini Digital Banking Platform"]
        UC001(("UC-001 Register account"))
        UC002(("UC-002 Login"))
        UC003(("UC-003 Create bank account"))
        UC004(("UC-004 Deposit funds"))
        UC005(("UC-005 Withdraw funds"))
        UC006(("UC-006 Transfer funds"))
        UC007(("UC-007 View transaction history"))
        UC008(("UC-008 View own profile"))
        UC009(("UC-009 Review users and accounts"))
        UC010(("UC-010 Change account status"))
        UC011(("UC-011 View audit log"))
        UC012(("UC-012 Run local demo flow"))
    end

    Guest --> UC001
    Guest --> UC002
    Customer --> UC002
    Customer --> UC003
    Customer --> UC004
    Customer --> UC005
    Customer --> UC006
    Customer --> UC007
    Customer --> UC008
    Admin --> UC009
    Admin --> UC010
    Admin --> UC011
    Reviewer --> UC012

    UC004 -. "includes ownership check" .-> UC007
    UC005 -. "includes ownership and funds check" .-> UC007
    UC006 -. "includes idempotency check" .-> UC007
    UC010 -. "requires reason" .-> UC011
```

## Notes

- Customer use cases are the implementation priority for the Phase 1 local demo.
- Admin/back-office use cases are part of the Phase 1 framework and remain implementation work unless backed by code and tests.
- Reviewer use case represents the Docker Compose and evidence-driven demo path.
