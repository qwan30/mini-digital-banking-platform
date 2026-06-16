# 1. Pre-Implementation Decisions

### 1.1 Dependencies: shadcn/ui (DO INSTALL), NOT MUI

**Decision**: Install and commit shadcn/ui components at the start. Do NOT default-install Material UI.

**Rationale**:
- Project stack is `Next.js + React + TypeScript + Tailwind v4 + shadcn/ui + Motion + TanStack Query + RHF/Zod`.
- shadcn/ui is a **code distribution system**, not a runtime CDN library. The `shadcn add` CLI copies component code into your project at development time, not runtime. You own the code and can customize it.
- MUI would add `@mui/material`, `@emotion/react`, `@emotion/styled`—additional bundle overhead, style conflicts with Tailwind, and cognitive load.
- For this project, you already chose **TanStack Table + shadcn Table**; mixing MUI is redundant.

**Action**: Run on day 1 of UI Foundation Sprint.

```bash
# Install core dependencies
npm install \
  @tanstack/react-query \
  @tanstack/react-table \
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

# Initialize shadcn/ui
npx shadcn@latest init

# Add component suite
npx shadcn@latest add \
  button card input label form \
  select sheet dialog alert badge \
  skeleton separator sonner \
  avatar dropdown-menu \
  table pagination \
  date-picker textarea tooltip popover calendar \
  alert-dialog progress checkbox radio-group tabs \
  breadcrumb scroll-area command
```

**Commit all to repo**: `components.json`, `tsconfig.json` updates, `globals.css`, all generated component code under `src/components/ui/`.

---

### 1.2 Font Stack: Chop the Aeonik Pro Contradiction

**Contradiction in docs**:
- FE-02 imports `Aeonik_Pro` as if from Google Fonts (`next/font/google`).
- `design-system.md` recommends **Inter Display / General Sans** as open-source alternatives.

**Decision**: Use **Inter as the sole font stack** for Phase 1 until Aeonik Pro is licensed.

**Rationale**:
- `design-system.md` is correct: Inter is open-source, available from Google Fonts, and is the declared fallback in the Revolut spec.
- Aeonik Pro is a commercial/proprietary font; importing it via `next/font/google` is incorrect. If you license it later, use `next/font/local`.
- Inter at weight 400 (body), 600 (headings), 700 (emphatic) covers all needs.

**Action in FE-02**:
```typescript
// src/app/layout.tsx
import { Inter } from 'next/font/google'

const inter = Inter({
  subsets: ['latin'],
  display: 'swap',
})

export default function RootLayout({
  children,
}: {
  children: React.ReactNode
}) {
  return (
    <html lang="en" suppressHydrationWarning>
      <body className={inter.className}>{children}</body>
    </html>
  )
}
```

---

### 1.3 Dark Mode: Chop the Scope Contradiction

**Contradiction in docs**:
- FE-02 says setup `next-themes` for dark mode support.
- `design-system.md` says dark mode toggle is out of scope Phase 1.

**Decision**: Setup `next-themes` infrastructure now, but **dark mode toggle is NOT exposed to users in Phase 1**. System defaults to light mode.

**Rationale**:
- Setting up `next-themes` now prevents costly refactors later (CSS, Tailwind dark: prefix adoption, modal accessibility).
- Hiding the toggle (removing from nav/settings) is trivial; infrastructure cost is upfront.
- Phase 2 can flip the toggle visible without code restructure.

**Action**:
1. Install and setup `next-themes` in `layout.tsx`.
2. Add `data-theme="light"` to `<html>` by default; never expose user toggle in Phase 1.
3. Add colour tokens for dark mode surfaces in `globals.css` (ready for Phase 2), but don't style screens in dark mode yet.

---
