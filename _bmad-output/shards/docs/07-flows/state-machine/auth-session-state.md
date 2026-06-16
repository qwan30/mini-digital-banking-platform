# Auth Session State

```mermaid
stateDiagram-v2
    [*] --> Anonymous
    Anonymous --> Registered: register succeeds
    Registered --> Authenticated: login succeeds
    Anonymous --> Authenticated: login succeeds
    Authenticated --> TokenExpired: access token expires
    TokenExpired --> Authenticated: target refresh/session succeeds
    TokenExpired --> Anonymous: target refresh/session fails
    Authenticated --> LoggedOut: target logout/session invalidation
    LoggedOut --> Anonymous
```

| State | Meaning | Current Implementation |
|---|---|---|
| `Anonymous` | No valid access token | Implemented |
| `Registered` | User record exists with hashed password | Implemented |
| `Authenticated` | JWT access token is accepted by backend | Implemented |
| `TokenExpired` | Access token is no longer accepted | JWT expiry exists; refresh flow is target work |
| `LoggedOut` | Session/token is invalidated by user action | Target work |
