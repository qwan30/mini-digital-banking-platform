# Account Status

```mermaid
stateDiagram-v2
    [*] --> ACTIVE
    ACTIVE --> FROZEN: future admin risk action
    FROZEN --> ACTIVE: future admin restore action
    ACTIVE --> CLOSED: future account closure
    FROZEN --> CLOSED: future account closure
```

| State | Money Movement Allowed | Notes |
|---|---:|---|
| `ACTIVE` | Yes | Default for new accounts |
| `FROZEN` | No | Future admin/support scope |
| `CLOSED` | No | Future closure scope |
