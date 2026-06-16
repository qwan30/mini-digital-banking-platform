# Dependency Rules

```text
domain: no project module dependency
application: depends on domain
infrastructure: depends on domain
controller: depends on application and domain as needed for enums/errors
start: composes all backend modules
```

