# Slice 04 - Auth, Refresh Session, And Security Baseline

Status: In Progress

Goal: Reach a stable local/interview demo security baseline without production overclaiming.

Source docs:
- [Security Architecture](../../docs/04-architecture/security-architecture.md)
- [Security Checklist](../../docs/04-architecture/security-checklist.md)
- [API Contract](../../docs/05-api/api-contract.md)
- [Permissions Matrix](../../docs/03-requirements/permissions-matrix.md)

Execution tasks:
- [x] Confirm password hashing, JWT access token, validation, and ownership checks.
- [ ] Finalize refresh token/session lifecycle for Phase 1.
- [ ] Add logout/session invalidation expectations.
- [x] Keep production-grade items clearly deferred.

Done evidence:
- Security checklist has status for every Phase 1 item.
- Auth/session endpoints are reflected in API docs and tests.
- Current repo evidence: JWT/password/ownership/error/correlation controls are implemented; refresh/logout/admin/audit/rate-limit controls remain open.
