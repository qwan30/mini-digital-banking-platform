# Security Checklist

| Field | Value |
|---|---|
| Project | Mini Digital Banking Platform |
| Status | Current implementation review |
| Last updated | 2026-05-22 |

## Phase 1 Target

This checklist defines demo-grade security for a local/interview banking project. It should be strong enough for technical review and handover, but it does not claim production banking compliance.

## Checklist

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

## Current Evidence Notes

- `AuthServiceImpl` uses `PasswordEncoder`; `SecurityConfig` provides BCrypt cost 10.
- `SecurityConfig` permits only register, login, health, and Swagger/OpenAPI routes without JWT.
- Ownership is enforced in account, transaction, and transfer application services.
- `CorrelationIdFilterTest`, `SecurityConfigTest`, `JwtAuthFilterTest`, and `GlobalExceptionHandlerTest` pass inside the controller module.
- Refresh/logout, admin role enforcement, rate limiting, and dedicated audit logging are target controls without implementation evidence.

## Audit-Significant Actions

| Area | Actions |
|---|---|
| Auth | Register, login success/failure where appropriate, refresh, logout |
| Account | Create account, freeze/reactivate/close account |
| Money movement | Deposit, withdraw, transfer, idempotent replay/conflict |
| Admin | User/account lookup, status changes, audit log access |
| Security | Unauthorized or forbidden access attempts where useful for review |

## Deferred Production Controls

| Control | Roadmap Placement |
|---|---|
| Managed cloud secret store | VPS/AWS roadmap |
| WAF or managed API gateway rate limiting | VPS/AWS roadmap |
| Full SIEM/log aggregation | Operations roadmap |
| Device/session management UI | Future product scope |
| Regulatory compliance mapping | Future regulated banking scope |
