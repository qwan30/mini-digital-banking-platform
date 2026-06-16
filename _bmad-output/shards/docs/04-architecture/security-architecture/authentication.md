# Authentication

- Public endpoints: `POST /api/v1/auth/register`, `POST /api/v1/auth/login`.
- Protected endpoints require `Authorization: Bearer <jwt>`.
- JWT principal stores the user UUID used by controller methods through `Authentication.getName()`.
- Phase 1 target includes refresh-token or session lifecycle behavior. The exact token storage, rotation, and revocation model must be selected before security implementation.
