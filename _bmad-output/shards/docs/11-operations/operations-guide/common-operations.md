# Common Operations

| Operation | Command |
|---|---|
| Start stack | `docker compose up --build` |
| Stop stack | `docker compose down` |
| Reset local DB | `docker compose down -v` then `docker compose up -d postgres` |
| Backend tests | `cd app/backend && mvn verify` |
| Frontend tests | `cd app/frontend && npm run test` |
