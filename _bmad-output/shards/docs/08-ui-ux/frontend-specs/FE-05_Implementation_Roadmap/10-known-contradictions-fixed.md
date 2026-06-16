# 10. Known Contradictions Fixed

| Item | Old | New | Ref |
|---|---|---|---|
| Font | FE-02 imports Aeonik_Pro from Google; design-system recommends Inter Display. | Use Inter as sole font (open-source). Aeonik Pro is future if licensed. | § 1.2 |
| Dark Mode | FE-02 setup next-themes; design-system says out of scope. | Setup next-themes infrastructure; hide toggle in Phase 1; Phase 2 reveals it. | § 1.3 |
| Screen IDs | FE-01 uses SCR-01; screen-list.md uses SCR-001. | Unified in screen-registry.md (SCR-001 format). | § 2 |
| Money Precision | Docs say no parseFloat; examples use it. | Standardize via MoneyAmount type + utility. | § 4 |
| Accessibility | Checklist exists but all TBD. | Each screen must include Acceptance Criteria section (checkboxes). | § 5 |

---
