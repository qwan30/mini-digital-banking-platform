# User Status

```mermaid
stateDiagram-v2
    [*] --> ACTIVE
    ACTIVE --> SUSPENDED: administrative action
    SUSPENDED --> ACTIVE: administrative action
```

| State | Meaning | Current API Mutation |
|---|---|---|
| `ACTIVE` | User can authenticate and use the platform | Register creates active user |
| `SUSPENDED` | User should be blocked from normal use | No public API in Phase 1 |
