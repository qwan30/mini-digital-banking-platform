# Flyway Migration Failure

For local-only reset:

```bash
docker compose down -v
docker compose up -d postgres
```

Do not delete volumes in shared or production-like environments.
