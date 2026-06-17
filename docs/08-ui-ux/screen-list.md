# Screen List

| Screen ID | Route / File | Purpose | Related Feature |
|---|---|---|---|
| SCR-001 | `src/app/page.tsx` | Public landing/root route | F-011 |
| SCR-002 | `src/app/(auth)/login/page.tsx` | Login form | F-002 |
| SCR-003 | `src/app/(auth)/register/page.tsx` | Registration form | F-001 |
| SCR-004 | `src/app/dashboard/page.tsx` | Dashboard route | F-011 |
| SCR-005 | `src/app/(protected)/accounts/page.tsx` | Account list | F-005 |
| SCR-006 | `src/app/(protected)/accounts/new/page.tsx` | New account form | F-004 |
| SCR-007 | `src/app/(protected)/accounts/[accountId]/page.tsx` | Account detail and history | F-006, F-010 |
| SCR-008 | `src/app/(protected)/deposit/[accountId]/page.tsx` | Deposit form | F-007 |
| SCR-009 | `src/app/(protected)/withdraw/[accountId]/page.tsx` | Withdraw form | F-008 |
| SCR-010 | `src/app/(protected)/transfer/page.tsx` | Transfer form | F-009 |
| SCR-011 | `src/app/(protected)/profile/page.tsx` | Profile view | F-003 |
| SCR-012 | Planned: `src/app/(admin)/dashboard/page.tsx` is not present in current source | Admin/back-office dashboard target | F-015 |
| SCR-013 | Planned: `src/app/(admin)/accounts/page.tsx` is not present in current source | Admin account review and status action target | F-015 |
| SCR-014 | Planned: `src/app/(admin)/audit-log/page.tsx` is not present in current source | Audit log review target | F-016 |

## Current Source Inventory

The 2026-06-16 source refresh found 11 `page.tsx` files under `app/frontend/src/app` and no `app/frontend/src/app/(admin)` route group. Admin rows remain contract targets until implemented.

## UI Contract Rules

- Forms should validate with Zod schemas before API submission.
- Protected routes require auth state.
- Money fields must preserve decimal precision and avoid unsafe numeric formatting.
- Error states must expose server error messages in user-safe language.
- Screen behavior must align with [../05-api/api-ui-contract-matrix.md](../05-api/api-ui-contract-matrix.md).
- Wireframes and component behavior are specified in [wireframe-spec.md](wireframe-spec.md).
- Mocked UI examples must be labeled separately from real API behavior.
