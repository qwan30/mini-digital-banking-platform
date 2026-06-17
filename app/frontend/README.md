# Mini Digital Banking Platform Frontend

A customer-facing Next.js web app for Mini Digital Banking Platform. The current frontend covers public auth, protected customer dashboard, accounts, deposit, withdraw, transfer, profile, transaction history, unit/component tests, and Playwright browser checks. Backend admin APIs exist, but frontend admin routes are not present in current source.

UI behavior, screen inventory, and contract rules are documented under `docs/08-ui-ux/`.

## Tech Stack

| Layer | Technology |
| --- | --- |
| Framework | Next.js 16.2.4 App Router |
| Language | TypeScript 5 |
| UI | Tailwind CSS v4, shadcn/base UI primitives, lucide-react |
| State | Zustand auth store, TanStack Query server state |
| Forms | React Hook Form and Zod |
| Tables | TanStack Table |
| Charts | Recharts |
| Animations | Motion |
| Testing | Vitest, React Testing Library, Playwright |

## API Scope

The frontend consumes the customer-facing Phase 1 API shape through typed clients in `src/api/`. Backend refresh/logout endpoints exist; current frontend auth client coverage is login/register.

| Client | Current coverage |
| --- | --- |
| `src/api/auth.api.ts` | Login and register |
| `src/api/account.api.ts` | List/create/detail accounts, deposit, withdraw |
| `src/api/transaction.api.ts` | Transaction history and transfer with `X-Idempotency-Key` |
| `src/api/client.ts` | Axios base URL, bearer token attachment, correlation ID |

## Getting Started

### Prerequisites

- Node.js 20+
- Backend API running at `http://localhost:8080/api/v1`

### Setup

```powershell
cd app/frontend
npm install
```

Set `NEXT_PUBLIC_API_BASE_URL` when you need a non-default backend URL.

### Development

```powershell
npm run dev
```

Open `http://localhost:3000`.

### Build

```powershell
npm run build
npm start
```

## Testing

```powershell
# Unit and component tests
npm.cmd test -- --run

# Lint, type check, and production build
npm.cmd run lint
npx.cmd tsc --noEmit
npm.cmd run build

# Mocked Playwright flows
npm.cmd run test:e2e

# Real-stack Playwright, when Docker/backend/frontend are running as documented
npm.cmd run test:e2e:real
```

## Docker

```powershell
# Full stack from repository root
docker compose up --build
```

This starts PostgreSQL, the backend API, and the frontend together.

## Current Route Inventory

| Route file | Purpose |
| --- | --- |
| `src/app/page.tsx` | Public root route |
| `src/app/(auth)/login/page.tsx` | Login |
| `src/app/(auth)/register/page.tsx` | Registration |
| `src/app/dashboard/page.tsx` | Customer dashboard |
| `src/app/(protected)/accounts/page.tsx` | Account list |
| `src/app/(protected)/accounts/new/page.tsx` | New account form |
| `src/app/(protected)/accounts/[accountId]/page.tsx` | Account detail and history |
| `src/app/(protected)/deposit/[accountId]/page.tsx` | Deposit |
| `src/app/(protected)/withdraw/[accountId]/page.tsx` | Withdraw |
| `src/app/(protected)/transfer/page.tsx` | Transfer |
| `src/app/(protected)/profile/page.tsx` | Profile |

There is no `src/app/(admin)` route group in current source.

## Project Structure

```text
src/
  api/          typed API clients and Axios setup
  app/          Next.js App Router routes
  components/   UI primitives and banking workflow components
  hooks/        TanStack Query hooks for accounts, transactions, and transfer
  lib/          schemas, formatting, error handling, and utilities
  store/        Zustand auth state
  types/        shared TypeScript models
e2e/            Playwright specs
```

## Scripts

| Script | Description |
| --- | --- |
| `npm run dev` | Start dev server |
| `npm run build` | Production build |
| `npm start` | Start production server |
| `npm run lint` | ESLint check |
| `npm test` | Vitest watch mode |
| `npm run test:e2e` | Playwright E2E tests |
| `npm run test:e2e:real` | Real-stack Playwright config |
