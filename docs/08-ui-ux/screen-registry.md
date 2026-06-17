# Screen Registry

## Purpose

This registry is the canonical route and screen inventory for Phase 1 UI implementation. It keeps the screen list, API/UI contract matrix, and frontend screen specs aligned.

## Registry Rules

- Screen IDs use the `SCR-000` format.
- Every protected screen must declare auth requirement, primary endpoint dependencies, and real-vs-mock data status.
- Mock-only screens or data must be labeled explicitly and must not be treated as real API coverage.
- Admin/back-office screens are target screens for the Phase 1 framework. They must be labeled planned until route files exist under `app/frontend/src/app`.

## Phase 1 Screens

| Screen ID | Route | Auth | Primary Purpose | API Contract Source |
|---|---|---|---|---|
| SCR-001 | `/login` | Public | Sign in and create access session. | [API/UI Contract Matrix](../05-api/api-ui-contract-matrix.md) |
| SCR-002 | `/register` | Public | Register a demo customer. | [API/UI Contract Matrix](../05-api/api-ui-contract-matrix.md) |
| SCR-003 | `/dashboard` | Customer | Show account summary and recent ledger entries. | [API/UI Contract Matrix](../05-api/api-ui-contract-matrix.md) |
| SCR-004 | `/accounts/new` | Customer | Create checking, savings, or current account. | [API/UI Contract Matrix](../05-api/api-ui-contract-matrix.md) |
| SCR-005 | `/accounts/:id` | Customer | View account detail and immutable ledger history. | [API/UI Contract Matrix](../05-api/api-ui-contract-matrix.md) |
| SCR-006 | `/transfer` | Customer | Transfer funds with idempotency protection. | [API/UI Contract Matrix](../05-api/api-ui-contract-matrix.md) |
| SCR-007 | `/transactions` | Customer | Browse ledger transaction history. | [API/UI Contract Matrix](../05-api/api-ui-contract-matrix.md) |
| SCR-008 | `/profile` | Customer | View authenticated customer profile and session actions. | [API/UI Contract Matrix](../05-api/api-ui-contract-matrix.md) |
| SCR-012 | Planned `/admin` | Admin | Back-office dashboard and review queue entry; route not present in current source. | [API/UI Contract Matrix](../05-api/api-ui-contract-matrix.md) |
| SCR-013 | Planned `/admin/accounts` | Admin | Review accounts and perform documented admin actions; route not present in current source. | [API/UI Contract Matrix](../05-api/api-ui-contract-matrix.md) |
| SCR-014 | Planned `/admin/audit-log` | Admin | Inspect audit-significant events; route and audit-log read API are not present in current source. | [API/UI Contract Matrix](../05-api/api-ui-contract-matrix.md) |

## Current Source Inventory

The 2026-06-16 source refresh found customer-facing route files for auth, dashboard, accounts, deposit, withdraw, transfer, profile, and account history. It did not find an admin route group under `app/frontend/src/app`.

## Source References

- [Screen List](screen-list.md)
- [Wireframe Spec](wireframe-spec.md)
- [Screen State Matrix](screen-state-matrix.md)
- [FE-03 Screen Specs](frontend-specs/FE-03_Screen_Specs.md)
