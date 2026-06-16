# Workflows

| Workflow | Path | Trigger | Purpose |
|---|---|---|---|
| Backend CI | `.github/workflows/ci.yml` | Push/PR to main branches | Maven build, tests, reports |
| Frontend CI | `.github/workflows/frontend-ci.yml` | Frontend path changes | npm ci, lint, type check, build, unit tests |
| Docker | `.github/workflows/docker.yml` | Push to main/master or tags | Build and push image to GHCR |
