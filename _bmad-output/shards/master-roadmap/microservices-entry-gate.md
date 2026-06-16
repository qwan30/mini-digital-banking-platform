# Microservices Entry Gate

Microservices work must not begin until all conditions are met:

| Gate | Required Evidence |
|---|---|
| Monolith stability | Core business flow works reliably |
| Test confidence | Backend, frontend, integration, and real-stack E2E suites pass or have approved exceptions |
| Docker demo | Docker Compose business-flow smoke test passes |
| API stability | OpenAPI, Postman, UI contract matrix, and frontend clients agree |
| Operational clarity | Security baseline, audit, logs, and handover docs are current |
