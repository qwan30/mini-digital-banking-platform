# Troubleshooting

## Backend Port Already in Use

```powershell
netstat -ano | findstr :8080
```

Stop the conflicting process or change the configured port.

## PostgreSQL Connection Refused

```bash
docker compose ps
docker compose up -d postgres
```

Verify `SPRING_DATASOURCE_URL`, username, and password.

## Flyway Migration Failure

For local-only reset:

```bash
docker compose down -v
docker compose up -d postgres
```

Do not delete volumes in shared or production-like environments.

## Frontend Cannot Reach API

Check:

- `NEXT_PUBLIC_API_BASE_URL`.
- Backend container health.
- Browser network tab for CORS or connection errors.

## Testcontainers Fails

Ensure Docker Desktop is running and the current user can start containers.

