# 3. Information Architecture

## Next.js App Router Structure

```
app/
├── (public)/
│   ├── login/
│   │   └── page.tsx           ← Login screen
│   └── register/
│       └── page.tsx           ← Register screen
│
├── (protected)/
│   ├── layout.tsx             ← Auth guard + sidebar layout
│   ├── dashboard/
│   │   └── page.tsx           ← Home: account cards + recent txns
│   ├── accounts/
│   │   ├── page.tsx           ← Account list
│   │   ├── new/
│   │   │   └── page.tsx       ← Create account
│   │   └── [accountId]/
│   │       └── page.tsx       ← Account detail + transaction table
│   ├── transfer/
│   │   └── page.tsx           ← Transfer multi-step flow
│   ├── deposit/
│   │   └── [accountId]/
│   │       └── page.tsx       ← Deposit flow
│   ├── withdraw/
│   │   └── [accountId]/
│   │       └── page.tsx       ← Withdraw flow
│   └── profile/
│       └── page.tsx           ← User profile
│
└── api/
    └── [...]/                 ← Next.js Route Handlers (optional BFF layer)
```

## Navigation Structure

```
Bottom Nav (Mobile)            Sidebar (Desktop)
─────────────────              ──────────────────
[Home]    [Transfer]           Dashboard
[Accounts][Profile]            Accounts
                               Transfer
                               Profile
```

---
