# Local Reset

For local-only development data:

```bash
docker compose down -v
docker compose up -d postgres
```

Do not run destructive reset commands against a shared or production database.

