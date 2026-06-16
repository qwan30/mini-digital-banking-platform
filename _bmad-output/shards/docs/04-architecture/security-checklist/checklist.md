# Checklist

| ID | Control | Required | Evidence Target | Status |
|---|---|---:|---|---|
| SEC-001 | Passwords are hashed and never returned by API | Yes | Auth tests, response schema | Completed |
| SEC-002 | Protected endpoints require JWT access token | Yes | Security config tests | Completed |
| SEC-003 | Refresh token or session lifecycle is implemented | Yes | Auth API contract and tests | Planned |
| SEC-004 | Logout/session invalidation behavior is defined | Yes | Auth/session tests | Planned |
| SEC-005 | Users can access only owned accounts and ledger records | Yes | Ownership tests | Completed |
| SEC-006 | Admin/back-office endpoints require admin role | Yes | Role/permission tests | Planned |
| SEC-007 | Request validation rejects invalid amounts, IDs, filters, and payloads | Yes | Controller/API tests | Completed |
| SEC-008 | Login/register rate limiting is defined | Yes | Config or documented exception | Planned |
| SEC-009 | Real secrets are not committed | Yes | Git/config review | Completed |
| SEC-010 | Correlation IDs are generated or propagated | Yes | Filter tests and API metadata | Completed |
| SEC-011 | Audit-significant actions write to dedicated audit log target | Yes | Audit table/API/service tests | Planned |
| SEC-012 | Errors are user-safe and do not expose sensitive internals | Yes | Exception handler tests | Completed |
