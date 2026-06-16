# Appendix: File Structure After Foundation Sprint

```
src/
├── app/
│   ├── layout.tsx                   ← next-themes, providers, Inter font
│   ├── (public)/
│   │   ├── layout.tsx
│   │   ├── login/page.tsx           ← SCR-001
│   │   └── register/page.tsx        ← SCR-002
│   ├── (private)/
│   │   ├── layout.tsx               ← auth guard, app shell
│   │   ├── dashboard/page.tsx       ← SCR-003
│   │   ├── accounts/
│   │   │   ├── page.tsx             ← SCR-004
│   │   │   ├── new/page.tsx         ← SCR-005
│   │   │   └── [id]/page.tsx        ← SCR-006
│   │   ├── transfer/page.tsx        ← SCR-007
│   │   ├── deposit/page.tsx         ← SCR-008
│   │   ├── withdraw/page.tsx        ← SCR-009
│   │   └── profile/page.tsx         ← SCR-010
│   ├── (error)/
│   │   ├── error.tsx                ← Error Boundary
│   │   └── not-found.tsx            ← 404
│   └── admin/
│       ├── layout.tsx               ← admin guard
│       ├── users/page.tsx           ← SCR-012
│       ├── accounts/page.tsx        ← SCR-013
│       └── transactions/page.tsx    ← SCR-014
├── components/
│   ├── ui/                          ← shadcn/ui (auto-generated)
│   ├── app-shell.tsx
│   ├── error-banner.tsx
│   ├── success-alert.tsx
│   ├── money-input.tsx
│   ├── account-card.tsx
│   ├── transaction-row.tsx
│   ├── confirm-panel.tsx
│   ├── status-badge.tsx
│   ├── loading-skeleton.tsx
│   ├── form-section.tsx
│   ├── providers.tsx
│   └── index.ts                     ← export all
├── config/
│   ├── motion-tokens.ts
│   ├── color-tokens.ts
│   └── api-config.ts
├── lib/
│   ├── money.ts
│   ├── api-client.ts
│   └── auth.ts
├── hooks/
│   ├── useMotionConfig.ts
│   ├── useAuth.ts
│   └── useApi.ts
├── fixtures/
│   ├── accounts.ts
│   ├── transactions.ts
│   └── users.ts
├── types/
│   ├── models.ts                    ← Account, Transaction, User types
│   ├── api.ts                       ← API request/response types
│   └── index.ts
└── styles/
    └── globals.css                  ← Tailwind, colour tokens, motion
```

---
