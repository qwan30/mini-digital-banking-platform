# Slice 16 - Docker Compose Smoke Demo

Status: In Progress

Goal: Make Docker Compose the first reliable release target.

Source docs:
- [Docker Compose Smoke Runbook](../../docs/10-deployment/docker-compose-smoke-runbook.md)
- [Deployment Guide](../../docs/10-deployment/deployment-guide.md)
- [Environment Variables](../../docs/10-deployment/env-variables.md)
- [Handover Document](../../docs/12-handover/handover-document.md)

Execution tasks:
- [ ] Verify `docker compose up --build` starts PostgreSQL, backend, and frontend.
- [ ] Check container health, API health, and frontend reachability.
- [ ] Execute full business smoke flow.
- [x] Record evidence and blockers.

Done evidence:
- A reviewer can run the local demo from docs and complete the banking flow.
- Current repo evidence: `docker compose config --quiet` passes; full smoke is blocked by backend/frontend quality gates.
