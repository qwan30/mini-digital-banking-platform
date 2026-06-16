# Rollback Steps

1. Stop the current app container.
2. Redeploy the previous known-good image tag.
3. Verify health endpoint and smoke flows.
4. If schema migration is involved, assess whether rollback is backward-compatible.
5. Restore database backup only if data corruption is confirmed and approved.
