# Slice 11 - OpenAPI, Swagger, And Postman Contract

Status: In Progress

Goal: Make executable API artifacts match the intended Phase 1 contract.

Source docs:
- [API Contract](../../docs/05-api/api-contract.md)
- [Detailed API Contract](../../docs/05-api/detailed-api-contract.md)
- [Postman Collection Notes](../../docs/05-api/postman-collection-notes.md)
- [Docker Compose Smoke Runbook](../../docs/10-deployment/docker-compose-smoke-runbook.md)

Execution tasks:
- [ ] Expand OpenAPI for auth, session, account, transaction, transfer, and admin endpoints.
- [ ] Include response envelopes, validation errors, auth errors, and ownership errors.
- [x] Distinguish mock examples from real API behavior.
- [ ] Validate Postman flow against Docker Compose backend.

Done evidence:
- Swagger/OpenAPI and Postman can be used for review without route guessing.
- Current repo gap: `openapi.yaml` has core paths but minimal schemas and no refresh/logout/admin/audit schemas.
