# Overview

The backend is a multi-module Maven project:

```text
controller -> application -> domain
infrastructure -> domain
start -> all modules
```

The architecture keeps domain logic independent from Spring/JPA, while application services orchestrate use cases through domain repository ports. Infrastructure owns JPA entities, repositories, migrations, and event adapters. Controller owns REST endpoints, security filters, API response envelopes, and exception translation.
