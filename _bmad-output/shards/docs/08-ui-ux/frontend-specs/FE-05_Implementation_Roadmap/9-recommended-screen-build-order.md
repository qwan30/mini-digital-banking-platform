# 9. Recommended Screen Build Order

1. **Login / Register** (2 days) — Foundation for all other screens. No API integration yet (use mock POST handler if needed).
2. **Dashboard** (2 days) — Hero view, empty state, quick actions.
3. **Account List & Create Account** (1.5 days) — Simple CRUD, no money movement.
4. **Account Detail** (1.5 days) — Transaction list, filters, pagination.
5. **Transfer** (2 days) — Confirmation, idempotency, error retry.
6. **Deposit & Withdraw** (1 day) — Simpler than transfer; reuse transfer patterns.
7. **Profile** (0.5 days) — Update settings, logout.
8. **Error Boundary & 404** (0.5 days) — Global error handling.
9. **Admin Screens** (2 days, P1) — User list, account list, transaction list.

**Total: ~13 days**, assuming 1 dev, starting after Foundation Sprint.

---
