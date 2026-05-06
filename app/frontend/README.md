# Mini Digital Banking Platform — Frontend

A production-quality, mobile-first Next.js web app that consumes all Phase 1 backend APIs. Follows the Revolut-inspired design system defined in `DESIGN.md`.

---

## Tech Stack

| Layer | Technology |
|---|---|
| Framework | Next.js 16 (App Router) |
| Language | TypeScript 5 |
| UI | shadcn/ui (New York) · Tailwind CSS v4 |
| State | Zustand (auth) · TanStack Query (server state) |
| Forms | React Hook Form + Zod |
| Tables | TanStack Table |
| Charts | Recharts |
| Animations | Motion (Framer Motion) |
| Testing | Vitest + React Testing Library · Playwright |

---

## Getting Started

### Prerequisites

- Node.js ≥ 20
- Backend API running at `http://localhost:8080` (see `app/backend/README.md`)

### Setup

```bash
cd app/frontend
npm install
cp .env.example .env.local   # verify NEXT_PUBLIC_API_BASE_URL
```

### Development

```bash
npm run dev
```

Open [http://localhost:3000](http://localhost:3000).

### Build

```bash
npm run build
npm start
```

---

## Testing

### Unit & Component Tests

```bash
npm test              # watch mode
npx vitest run        # single run
```

### E2E Tests (Playwright)

```bash
npx playwright install --with-deps
npm run test:e2e
```

> E2E tests expect both the frontend dev server and backend to be running.

---

## Docker

### Build Image

```bash
docker build -t minibank-frontend .
```

### Run Container

```bash
docker run -p 3000:3000 \
  -e NEXT_PUBLIC_API_BASE_URL=http://host.docker.internal:8080/api/v1 \
  minibank-frontend
```

### Full Stack (from repo root)

```bash
docker compose up --build
```

This starts Postgres, the backend API, and the frontend together.

---

## Project Structure

```
src/
├── api/                    # Axios API modules
│   ├── client.ts           # Axios instance with interceptors
│   ├── auth.api.ts         # Auth endpoints
│   ├── account.api.ts      # Account endpoints
│   └── transaction.api.ts  # Transaction endpoints
├── app/
│   ├── (auth)/             # Public routes: login, register
│   ├── (protected)/        # Auth-guarded routes
│   │   ├── accounts/       # Account list & detail
│   │   ├── dashboard/      # Dashboard
│   │   ├── deposit/        # Deposit flow
│   │   ├── withdraw/       # Withdraw flow
│   │   ├── transfer/       # 3-step transfer flow
│   │   └── profile/        # User profile
│   ├── error.tsx           # Global error boundary
│   ├── not-found.tsx       # 404 page
│   ├── globals.css         # Design tokens & theme
│   └── layout.tsx          # Root layout
├── components/
│   ├── ui/                 # shadcn/ui primitives
│   ├── account-card.tsx    # Account summary card
│   ├── animated-balance.tsx
│   ├── balance-chart.tsx   # Recharts area chart
│   ├── page-transition.tsx # Route animation wrapper
│   ├── providers.tsx       # TanStack Query + Toaster
│   ├── transaction-detail.tsx
│   ├── transactions-table.tsx
│   └── transfer-form.tsx   # 3-step transfer form
├── hooks/
│   ├── useAccounts.ts      # Query hooks + mutations
│   ├── useTransactions.ts  # Transaction history hook
│   └── useTransfer.ts      # Transfer mutation + idempotency
├── lib/
│   ├── animations.ts       # Motion presets
│   ├── error-messages.ts   # Error code → user message
│   ├── format.ts           # Amount/date formatting
│   ├── schemas/            # Zod schemas
│   └── utils.ts            # cn() helper
├── store/
│   └── auth.store.ts       # Zustand auth state
└── types/                  # TypeScript type definitions
```

---

## Design System

All colors, fonts, spacing, and component variants follow `DESIGN.md`:

- **Colors:** Revolut dark palette with teal accent
- **Typography:** Plus Jakarta Sans (display), Inter (body), JetBrains Mono (amounts)
- **Buttons:** Pill-shaped, zero shadows
- **Dark mode:** Full support via `next-themes`

See `docs/UI/` for detailed wireframes and specifications.

---

## Scripts

| Script | Description |
|---|---|
| `npm run dev` | Start dev server (port 3000) |
| `npm run build` | Production build |
| `npm start` | Start production server |
| `npm run lint` | ESLint check |
| `npm test` | Vitest unit/component tests |
| `npm run test:e2e` | Playwright E2E tests |
