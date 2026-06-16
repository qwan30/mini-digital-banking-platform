# Slice 12 - API/UI Contract Matrix And Frontend Types

Status: In Progress

Goal: Make each screen map to real endpoints and stable response shapes.

Source docs:
- [API/UI Contract Matrix](../../docs/05-api/api-ui-contract-matrix.md)
- [Frontend API Integration Guide](../../docs/08-ui-ux/frontend-specs/FE-04_API_Integration_Guide.md)
- [Screen Specs](../../docs/08-ui-ux/frontend-specs/FE-03_Screen_Specs.md)
- [Screen List](../../docs/08-ui-ux/screen-list.md)

Execution tasks:
- [x] Map every Phase 1 screen to endpoint, auth state, loading state, empty state, error state, and success state.
- [ ] Align frontend TypeScript types with documented response envelopes.
- [x] Mark mock-only data clearly and remove fake production assumptions.
- [x] Add missing contract rows for admin screens.

Done evidence:
- A frontend developer can implement screens from the matrix without inventing API behavior.
- Current repo gap: frontend auth/account/transaction clients diverge from backend envelopes and account model.
