# 1. Project Setup

## 1.1 Create Next.js 16 App

```bash
npx create-next-app@latest mini-bank-fe \
  --typescript \
  --tailwind \
  --eslint \
  --app \
  --src-dir \
  --import-alias "@/*"
cd mini-bank-fe
```

## 1.2 Install All Dependencies

```bash
# Core stack
npm install \
  @tanstack/react-query@latest \
  @tanstack/react-table@latest \
  react-hook-form \
  @hookform/resolvers \
  zod \
  axios \
  next-themes \
  motion \
  recharts \
  zustand \
  sonner \
  lucide-react

# shadcn/ui init
npx shadcn@latest init

# shadcn/ui components
npx shadcn@latest add \
  button card input label form \
  select sheet dialog alert badge \
  skeleton separator sonner \
  avatar dropdown-menu \
  table pagination \
  date-picker
```

## 1.3 Project Structure

```
src/
├── app/
│   ├── (public)/
│   │   ├── login/page.tsx
│   │   └── register/page.tsx
│   ├── (protected)/
│   │   ├── layout.tsx          ← sidebar + auth check
│   │   ├── dashboard/page.tsx
│   │   ├── accounts/
│   │   │   ├── page.tsx
│   │   │   ├── new/page.tsx
│   │   │   └── [accountId]/page.tsx
│   │   ├── transfer/page.tsx
│   │   ├── deposit/[accountId]/page.tsx
│   │   └── withdraw/[accountId]/page.tsx
│   ├── globals.css
│   ├── layout.tsx              ← Providers wrapper
│   └── middleware.ts           ← auth guard
│
├── api/
│   ├── client.ts               ← axios instance + interceptors
│   ├── auth.api.ts
│   ├── account.api.ts
│   └── transaction.api.ts
│
├── hooks/
│   ├── useAccounts.ts          ← React Query hooks
│   ├── useTransactions.ts
│   └── useTransfer.ts
│
├── lib/
│   ├── animations.ts           ← Motion tokens
│   ├── error-messages.ts       ← API errorCode → user message
│   ├── format.ts               ← amount, date formatters
│   └── schemas/                ← all Zod schemas
│       ├── auth.schema.ts
│       ├── transfer.schema.ts
│       ├── deposit.schema.ts
│       └── withdraw.schema.ts
│
├── store/
│   └── auth.store.ts           ← Zustand auth store
│
├── types/
│   ├── api.types.ts
│   ├── account.types.ts
│   └── transaction.types.ts
│
└── components/
    ├── ui/                     ← shadcn/ui (auto-generated)
    ├── account-card.tsx
    ├── transactions-table.tsx
    ├── balance-chart.tsx
    ├── animated-balance.tsx
    ├── transfer-form.tsx
    └── page-transition.tsx
```

## 1.4 Environment Variables

```bash
# .env.local
NEXT_PUBLIC_API_BASE_URL=http://localhost:8080/api/v1

# .env.sit
NEXT_PUBLIC_API_BASE_URL=http://sit.minibank.example.com/api/v1

# .env.production
NEXT_PUBLIC_API_BASE_URL=https://api.minibank.example.com/v1
```

---
