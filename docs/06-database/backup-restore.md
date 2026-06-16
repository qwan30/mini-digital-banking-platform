# Backup and Restore

## Current Scope

Production backup and restore are not yet implemented. This document records the expected process for a future hosted PostgreSQL environment.

## Local Backup Example

```bash
docker exec minibank-postgres pg_dump -U minibank minibank > minibank-backup.sql
```

## Local Restore Example

```bash
docker exec -i minibank-postgres psql -U minibank minibank < minibank-backup.sql
```

## Open Questions

| ID | Question |
|---|---|
| DB-OQ-001 | What RPO/RTO should the first hosted demo target require? |
| DB-OQ-002 | Should backups be encrypted and stored off-host for demo release? |

