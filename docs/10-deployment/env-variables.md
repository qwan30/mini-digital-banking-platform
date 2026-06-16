# Environment Variables

## Backend

| Variable | Required | Example | Notes |
|---|---:|---|---|
| `SPRING_PROFILES_ACTIVE` | No | `dev` | Defaults to dev profile |
| `SPRING_DATASOURCE_URL` | Yes for container/custom DB | `jdbc:postgresql://postgres:5432/minibank` | Database URL |
| `SPRING_DATASOURCE_USERNAME` | Yes | `minibank` | Database user |
| `SPRING_DATASOURCE_PASSWORD` | Yes | `minibank` | Use secret storage outside local dev |
| `APP_JWT_SECRET` | Yes outside dev | base64 secret | Do not commit production value |
| `APP_JWT_EXPIRY_SECONDS` | No | `3600` | Token lifetime |

## Frontend

| Variable | Required | Example | Notes |
|---|---:|---|---|
| `NEXT_PUBLIC_API_BASE_URL` | Yes | `http://localhost:8080/api/v1` | Browser-visible API base URL |

