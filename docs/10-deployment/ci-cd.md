# CI/CD

## Workflows

| Workflow | Path | Trigger | Purpose |
|---|---|---|---|
| Backend CI | `.github/workflows/ci.yml` | Push/PR to main branches | Maven build, tests, reports |
| Frontend CI | `.github/workflows/frontend-ci.yml` | Frontend path changes | npm ci, lint, type check, build, unit tests |
| Docker | `.github/workflows/docker.yml` | Push to main/master or tags | Build and push image to GHCR |

## Review Notes

- Backend CI sets up PostgreSQL service.
- The integration test step currently contains `|| true`; review whether this should fail the workflow before release.
- Frontend CI runs `npm ci`, lint, type check, build, and Vitest. Current local evidence shows lint and production build are failing.
- Backend local evidence shows `mvn test -B -pl domain,application,controller` passes, while full `mvn test -B` fails in the `start` module.
- Docker workflow pushes to `ghcr.io/${{ github.repository }}`.
