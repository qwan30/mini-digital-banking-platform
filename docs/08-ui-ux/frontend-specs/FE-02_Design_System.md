# Design System Specification
## Mini Digital Banking Platform — FE-DOC-02

---

| Field      | Value                                                    |
|------------|----------------------------------------------------------|
| Project    | Mini Digital Banking Platform                            |
| Version    | 2.0                                                      |
| Audience   | UI/UX Designer, Frontend Developer                       |
| Stack      | Tailwind CSS v4 · shadcn/ui · Motion · Recharts          |
| Date       | 2026-05-01                                               |

---

## Table of Contents

1. [Design Language](#1-design-language)
2. [Tailwind CSS v4 Token Setup](#2-tailwind-css-v4-token-setup)
3. [shadcn/ui Theme Configuration](#3-shadcnui-theme-configuration)
4. [Typography](#4-typography)
5. [Spacing & Grid](#5-spacing--grid)
6. [Component Library](#6-component-library)
7. [Motion & Animation](#7-motion--animation)
8. [Recharts Data Visualization](#8-recharts-data-visualization)
9. [Dark Mode](#9-dark-mode)

---

## 1. Design Language — Revolut-Inspired Fintech

**"Financial Confidence at Scale"** — Revolut's fintech aesthetic distilled into a design system that communicates "your money is in capable hands" through massive typography, generous whitespace, and disciplined restraint. This is banking confidence designed for the modern era.

| Attribute          | Direction                                                                    |
|--------------------|------------------------------------------------------------------------------|
| **Typography**     | Inter (all weights) at generous scale (136px–12px); fintech clarity over elaborate serif |
| **Color Strategy** | Near-black (#191c1f) + white binary; semantic colors reserved for product UI |
| **Buttons**        | Universal pill shape (9999px radius) with generous padding (14px 32px–34px)  |
| **Depth**          | Zero shadows — depth through color contrast and whitespace only             |
| **Density**        | Generous margins; data-rich TanStack transaction table balances form          |
| **Motion**         | Purposeful transitions; no gratuitous animation                              |

---

## 2. Tailwind CSS v4 Token Setup

Tailwind v4 replaces `tailwind.config.js` with **CSS-first configuration** via `@theme` in your global CSS file.

### 2.1 `app/globals.css` — Revolut Color System

```css
@import "tailwindcss";

@theme {
  /* Revolut Primary */
  --color-rui-dark:          #191c1f;   /* Primary dark, button bg, text */
  --color-rui-white:         #ffffff;   /* Pure white, light surfaces */
  --color-rui-light-surface: #f4f4f4;   /* Secondary button bg */

  /* Revolut Brand / Interactive */
  --color-rui-blue:         #494fdf;    /* Primary brand blue */
  --color-rui-action-blue:  #4f55f1;    /* Header accent */
  --color-rui-blue-text:    #376cd5;    /* Link blue */

  /* Semantic Colors */
  --color-rui-danger:       #e23b4a;    /* Error / destructive */
  --color-rui-deep-pink:    #e61e49;    /* Critical accent */
  --color-rui-warning:      #ec7e00;    /* Warning states */
  --color-rui-yellow:       #b09000;    /* Attention */
  --color-rui-teal:         #00a87e;    /* Success / positive */
  --color-rui-light-green:  #428619;    /* Secondary success */
  --color-rui-light-blue:   #007bc2;    /* Informational */
  --color-rui-brown:        #936d62;    /* Warm neutral accent */

  /* Neutral Scale */
  --color-rui-slate:        #505a63;    /* Secondary text */
  --color-rui-gray:         #8d969e;    /* Muted text */
  --color-rui-gray-tone:    #c9c9cd;    /* Borders / dividers */

  /* Font Families — Revolut aesthetic */
  --font-display: 'Aeonik Pro', 'Plus Jakarta Sans', system-ui, sans-serif;
  --font-body:    'Inter', 'DM Sans', system-ui, sans-serif;
  --font-mono:    'JetBrains Mono', 'Courier New', monospace;

  /* Border Radius */
  --radius-sm:   6px;
  --radius-md:   10px;
  --radius-lg:   14px;
  --radius-xl:   20px;
  --radius-pill: 9999px;  /* Universal button radius */
}

/* shadcn/ui CSS variable overrides — Revolut dark-first aesthetic */
:root {
  --background: 0 0% 100%;                 /* #ffffff */
  --foreground: 0 0% 10%;                  /* Near-black text #191c1f */
  --card: 0 0% 100%;
  --card-foreground: 0 0% 10%;
  --primary: 267 85% 59%;                  /* Revolut Blue #494fdf */
  --primary-foreground: 0 0% 100%;         /* White text on blue */
  --secondary: 0 0% 96%;                   /* Light surface #f4f4f4 */
  --secondary-foreground: 0 0% 10%;
  --muted: 0 0% 96%;
  --muted-foreground: 0 0% 55%;            /* Medium gray */
  --destructive: 358 82% 55%;              /* Danger red #e23b4a */
  --destructive-foreground: 0 0% 100%;
  --border: 0 0% 88%;                      /* Light border */
  --input: 0 0% 96%;
  --ring: 267 85% 59%;                     /* Revolut Blue focus ring */
  --radius: 0.625rem;
}

.dark {
  --background: 0 0% 10%;                  /* Deep dark #191c1f */
  --foreground: 0 0% 96%;                  /* Off-white text #f4f4f4 */
  --card: 0 0% 12%;
  --card-foreground: 0 0% 96%;
  --primary: 267 85% 65%;                  /* Lighter blue in dark */
  --primary-foreground: 0 0% 10%;
  --secondary: 0 0% 17%;
  --secondary-foreground: 0 0% 96%;
  --muted: 0 0% 20%;
  --muted-foreground: 0 0% 65%;
  --destructive: 358 82% 60%;
  --border: 0 0% 20%;
  --input: 0 0% 17%;
}

.amount {
  font-family: var(--font-mono);
  font-variant-numeric: tabular-nums;
  letter-spacing: -0.02em;
}

/* Revolut typography utility classes */
.display-mega {
  font-family: var(--font-display);
  font-size: 8.5rem;
  font-weight: 500;
  line-height: 1.00;
  letter-spacing: -2.72px;
}

.display-hero {
  font-family: var(--font-display);
  font-size: 5rem;
  font-weight: 500;
  line-height: 1.00;
  letter-spacing: -0.8px;
}

.heading-section {
  font-family: var(--font-display);
  font-size: 3rem;
  font-weight: 500;
  line-height: 1.21;
  letter-spacing: -0.48px;
}
```

### 2.2 Key v3 → v4 Changes

| Feature          | v3                          | v4                                  |
|------------------|-----------------------------|--------------------------------------|
| Config file      | `tailwind.config.js`        | CSS `@theme {}` in `globals.css`    |
| Custom colors    | `theme.extend.colors`       | `--color-*` in `@theme`             |
| Custom fonts     | `theme.extend.fontFamily`   | `--font-*` in `@theme`              |
| Container queries| Plugin required             | Built-in `@container`               |
| P3 colors        | Not supported               | `oklch()` supported                 |
| `@apply`         | ✅                          | ✅ unchanged                         |

---

## 3. shadcn/ui Theme Configuration

### 3.1 Installation

```bash
npx shadcn@latest init
# Select: Next.js · TypeScript · Tailwind CSS · CSS variables: yes · Style: New York
```

### 3.2 Components to Install

```bash
npx shadcn@latest add \
  button card input label form \
  select sheet dialog alert badge \
  skeleton separator sonner \
  avatar dropdown-menu \
  table pagination \
  date-picker
```

### 3.3 Component → Screen Mapping

| shadcn/ui Component | Used In                                                    |
|---------------------|------------------------------------------------------------|
| `<Button>`          | All CTAs, form submits, quick actions                      |
| `<Card>`            | Account cards, review step, transaction detail             |
| `<Input>`           | Login, register, transfer, deposit forms                   |
| `<Form>`            | Wraps all React Hook Form instances                        |
| `<FormField>`       | Each field with label + Zod error message                  |
| `<Select>`          | "From account" in transfer; type filter in history         |
| `<Sheet>`           | Transaction detail bottom sheet (mobile)                   |
| `<Dialog>`          | Transaction detail modal (desktop)                         |
| `<Alert>`           | API errors, SUSPENDED account warning                      |
| `<Badge>`           | Account status, transaction type                           |
| `<Skeleton>`        | All loading states                                         |
| `<Sonner>`          | Success/error toasts                                       |
| `<Avatar>`          | User initials in nav + profile                             |
| `<Table>`           | TanStack Table wrapper for transaction history             |
| `<Pagination>`      | Transaction history pages                                  |

---

## 4. Typography

### 4.1 Font Stack — Phase 1: Inter Only

**Phase 1 Decision** (from FE-05): Use **Inter** as the sole font stack. Aeonik Pro is a commercial/future upgrade if licensed. Do not attempt to import Aeonik Pro from Google Fonts—it is not available there.

| Role        | Font          | Weights | Key Use                                    | Install             |
|-------------|---------------|---------|---------------------------------------------|---------------------|
| Display     | Inter         | 600, 700| All headings (136px–20px); fintech clarity | `next/font/google`  |
| Body        | Inter         | 400, 600, 700 | Body text with positive tracking        | `next/font/google`  |
| Mono        | JetBrains Mono| 400, 500 | Amounts, account numbers                  | `next/font/google`  |

```typescript
// app/layout.tsx
import { Inter, JetBrains_Mono } from 'next/font/google'

const inter = Inter({
  subsets: ['latin'],
  variable: '--font-body',
  weight: ['400', '600', '700'],
  display: 'swap',  /* FOUT optimization */
})
const jetbrains = JetBrains_Mono({
  subsets: ['latin'],
  variable: '--font-mono',
  weight: ['400', '500'],
  display: 'swap',
})

export default function RootLayout({ children }) {
  return (
    <html lang="en" suppressHydrationWarning className={`${inter.variable} ${jetbrains.variable}`}>
      <body className="font-body">{children}</body>
    </html>
  )
}
```

### 4.2 Tailwind Typography Classes — Inter Hierarchy

**Phase 1 uses Inter for all display, headings, and body.** Typography scale remains generous; weight and size convey hierarchy instead of font family.

| Purpose           | Size    | Font   | Weight | Letter Spacing | Classes / Notes                          |
|-------------------|---------|--------|--------|----------------|------------------------------------------|
| Balance hero      | 136px   | Inter  | 700    | -0.04em        | `text-9xl font-bold leading-none`        |
| Page hero         | 80px    | Inter  | 700    | -0.01em        | `text-7xl font-bold leading-tight`       |
| Section heading   | 48px    | Inter  | 700    | 0              | `text-4xl font-bold leading-tight`       |
| Sub-heading       | 40px    | Inter  | 700    | 0              | `text-3xl font-bold leading-tight`       |
| Card title        | 32px    | Inter  | 700    | 0              | `text-2xl font-bold leading-tight`       |
| Nav / UI          | 20px    | Inter  | 600    | normal         | `text-lg font-semibold leading-snug`     |
| Body large        | 18px    | Inter  | 400    | -0.09px        | `text-lg tracking-tight`                 |
| Body text         | 16px    | Inter  | 400    | +0.24px        | `text-base tracking-wide`                |
| Body semibold     | 16px    | Inter  | 600    | +0.16px        | `text-base font-semibold tracking-wider` |
| Amount (mono)     | 16px    | Mono   | 600    | -0.02em        | `font-mono text-base font-semibold`      |
| Caption           | 12px    | Inter  | 500    | normal         | `text-xs font-medium`                    |

---

## 5. Spacing & Grid

Standard Tailwind spacing (4px base, unchanged in v4).

```typescript
// Responsive grid patterns
<div className="grid grid-cols-1 md:grid-cols-2 gap-4">        {/* accounts */}
<div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-4"> {/* features */}
<div className="flex min-h-screen">
  <aside className="hidden lg:flex w-60 flex-col border-r">   {/* sidebar */}
  <main className="flex-1 overflow-auto">
    <div className="max-w-5xl mx-auto px-4 py-6 lg:px-8">
```

---

## 6. Revolut Button System

All buttons use **pill shape (9999px radius)** with **generous padding**. No button shape variations — consistency is key.

### 6.1 Button Variants

**Primary Dark Pill**
```css
background: #191c1f;
color: #ffffff;
padding: 14px 32px;
border-radius: 9999px;
font-weight: 500;
line-height: 1.4;
```

**Secondary Light Pill**
```css
background: #f4f4f4;
color: #000000;
padding: 14px 34px;
border-radius: 9999px;
font-weight: 500;
```

**Outlined Pill**
```css
background: transparent;
color: #191c1f;
border: 2px solid #191c1f;
padding: 14px 32px;
border-radius: 9999px;
font-weight: 500;
```

**Ghost on Dark**
```css
background: rgba(244, 244, 244, 0.1);
color: #f4f4f4;
border: 2px solid #f4f4f4;
padding: 14px 32px;
border-radius: 9999px;
```

### 6.2 Button shadcn/ui Implementation

```typescript
// components/ui/button.tsx — extend with Revolut variants
import * as React from "react"
import { Slot } from "@radix-ui/react-slot"
import { cva, type VariantProps } from "class-variance-authority"
import { cn } from "@/lib/utils"

const buttonVariants = cva(
  "inline-flex items-center justify-center whitespace-nowrap text-base font-medium ring-offset-background transition-opacity focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-ring focus-visible:ring-offset-2 disabled:pointer-events-none disabled:opacity-50",
  {
    variants: {
      variant: {
        default:   "bg-[#191c1f] text-white hover:opacity-85 rounded-full",
        secondary: "bg-[#f4f4f4] text-black hover:opacity-85 rounded-full",
        outline:   "border-2 border-[#191c1f] bg-transparent text-[#191c1f] hover:bg-[#191c1f] hover:text-white rounded-full",
        ghost:     "bg-white/10 text-white border-2 border-white hover:bg-white/20 rounded-full",
        destructive: "bg-[#e23b4a] text-white hover:opacity-85 rounded-full",
      },
      size: {
        default: "px-8 py-3",      /* 14px 32px */
        sm:      "px-6 py-2 text-sm",
        lg:      "px-10 py-4",
        icon:    "h-10 w-10",
      },
    },
    defaultVariants: {
      variant: "default",
      size: "default",
    },
  }
)

export interface ButtonProps
  extends React.ButtonHTMLAttributes<HTMLButtonElement>,
    VariantProps<typeof buttonVariants> {
  asChild?: boolean
}

const Button = React.forwardRef<HTMLButtonElement, ButtonProps>(
  ({ className, variant, size, asChild = false, ...props }, ref) => {
    const Comp = asChild ? Slot : "button"
    return (
      <Comp className={cn(buttonVariants({ variant, size, className }))} ref={ref} {...props} />
    )
  }
)
Button.displayName = "Button"

export { Button, buttonVariants }
```

---

## 7. Component Library

### 7.1 Account Card

```typescript
import { Card, CardContent, CardHeader } from '@/components/ui/card'
import { Badge } from '@/components/ui/badge'
import { Button } from '@/components/ui/button'

export function AccountCard({ account }: { account: Account }) {
  return (
    <Card className="border-l-4 border-l-primary">
      <CardHeader className="pb-2 flex-row justify-between items-center">
        <span className="font-mono text-xs text-muted-foreground">
          {account.accountNumber}
        </span>
        <Badge variant={account.status === 'ACTIVE' ? 'default' : 'secondary'}>
          {account.status}
        </Badge>
      </CardHeader>
      <CardContent>
        <div className="font-mono text-3xl font-bold tracking-tight mb-1">
          {formatAmount(account.balance)}
        </div>
        <p className="text-xs text-muted-foreground mb-4">
          {account.currency} · Available balance
        </p>
        <div className="flex gap-2">
          <Button size="sm">Deposit</Button>
          <Button size="sm" variant="outline">Withdraw</Button>
          <Button size="sm" variant="outline">Transfer</Button>
        </div>
      </CardContent>
    </Card>
  )
}
```

### 7.2 Form Field (React Hook Form + shadcn/ui)

```typescript
// Standard pattern — used in ALL forms
<FormField
  control={form.control}
  name="amount"
  render={({ field }) => (
    <FormItem>
      <FormLabel>Amount (VND)</FormLabel>
      <FormControl>
        <Input
          {...field}
          placeholder="0"
          className="font-mono text-right"
          inputMode="numeric"
        />
      </FormControl>
      <FormDescription>
        Available: {formatAmount(account.balance)}
      </FormDescription>
      <FormMessage />  {/* Zod error auto-displayed here */}
    </FormItem>
  )}
/>
```

### 7.3 TanStack Table (Transaction History)

```typescript
import {
  useReactTable, getCoreRowModel, getSortedRowModel,
  getFilteredRowModel, getPaginationRowModel,
  type ColumnDef,
} from '@tanstack/react-table'

const columns: ColumnDef<Transaction>[] = [
  {
    accessorKey: 'type',
    header: 'Type',
    cell: ({ row }) => <TransactionTypeBadge type={row.original.type} />,
    filterFn: 'equals',
  },
  {
    accessorKey: 'amount',
    header: ({ column }) => (
      <Button variant="ghost" size="sm" onClick={() => column.toggleSorting()}>
        Amount <ArrowUpDown className="ml-1 h-3 w-3" />
      </Button>
    ),
    cell: ({ row }) => (
      <AmountCell amount={row.original.amount} type={row.original.type} />
    ),
    sortingFn: (a, b) =>
      parseFloat(a.original.amount) - parseFloat(b.original.amount),
  },
  {
    accessorKey: 'balanceAfter',
    header: 'Balance after',
    cell: ({ row }) => (
      <span className="font-mono text-xs text-muted-foreground">
        {formatAmount(row.original.balanceAfter)}
      </span>
    ),
  },
  {
    accessorKey: 'createdAt',
    header: ({ column }) => (
      <Button variant="ghost" size="sm" onClick={() => column.toggleSorting()}>
        Date <ArrowUpDown className="ml-1 h-3 w-3" />
      </Button>
    ),
    cell: ({ row }) => formatDate(row.original.createdAt),
    sortingFn: 'datetime',
  },
]
```

### 7.4 Skeleton Loading

```typescript
function DashboardSkeleton() {
  return (
    <div className="space-y-4">
      <Skeleton className="h-32 w-full rounded-lg" />
      <div className="grid grid-cols-2 gap-4">
        <Skeleton className="h-28 rounded-lg" />
        <Skeleton className="h-28 rounded-lg" />
      </div>
      {[...Array(5)].map((_, i) => (
        <div key={i} className="flex items-center gap-3">
          <Skeleton className="h-8 w-8 rounded-full" />
          <div className="flex-1 space-y-1">
            <Skeleton className="h-3 w-40" />
            <Skeleton className="h-2 w-24" />
          </div>
          <Skeleton className="h-3 w-20" />
        </div>
      ))}
    </div>
  )
}
```

### 7.5 Alert Variants

```typescript
// API error
<Alert variant="destructive">
  <AlertCircle className="h-4 w-4" />
  <AlertTitle>Transfer failed</AlertTitle>
  <AlertDescription>{getUserMessage(errorCode)}</AlertDescription>
</Alert>

// Suspended account
<Alert className="border-warning-600/30 bg-warning-50 text-warning-700">
  <TriangleAlert className="h-4 w-4" />
  <AlertTitle>Account suspended</AlertTitle>
  <AlertDescription>Transactions disabled on this account.</AlertDescription>
</Alert>
```

---

## 8. Motion & Animation

```bash
npm install motion
```

### 8.1 Animation Tokens

```typescript
// lib/animations.ts
export const fadeUp = {
  initial:    { opacity: 0, y: 12 },
  animate:    { opacity: 1, y: 0 },
  exit:       { opacity: 0, y: -8 },
  transition: { duration: 0.2, ease: [0.4, 0, 0.2, 1] },
}

export const stagger = (i: number) => ({
  initial:    { opacity: 0, y: 16 },
  animate:    { opacity: 1, y: 0 },
  transition: { duration: 0.2, delay: i * 0.06, ease: [0.4, 0, 0.2, 1] },
})

export const spring = { type: 'spring', stiffness: 300, damping: 30 }
```

### 8.2 Key Animation Patterns

**Account cards stagger:**
```typescript
import { motion } from 'motion/react'
{accounts.map((account, i) => (
  <motion.div key={account.accountId} {...stagger(i)}>
    <AccountCard account={account} />
  </motion.div>
))}
```

**Balance count-up:**
```typescript
import { useMotionValue, useTransform, animate } from 'motion/react'

function AnimatedBalance({ value }: { value: number }) {
  const count = useMotionValue(0)
  const display = useTransform(count, v =>
    Math.round(v).toLocaleString('vi-VN')
  )
  useEffect(() => {
    const controls = animate(count, value, { duration: 0.8, ease: 'easeOut' })
    return controls.stop
  }, [value])
  return <motion.span className="font-mono text-4xl font-bold">{display}</motion.span>
}
```

**Transfer success checkmark:**
```typescript
<motion.svg viewBox="0 0 50 50" className="w-14 h-14 text-primary">
  <motion.circle cx="25" cy="25" r="22"
    fill="none" stroke="currentColor" strokeWidth="2.5"
    initial={{ pathLength: 0 }} animate={{ pathLength: 1 }}
    transition={{ duration: 0.5, ease: 'easeOut' }}
  />
  <motion.path d="M14 25 L21 33 L36 17"
    fill="none" stroke="currentColor" strokeWidth="2.5"
    strokeLinecap="round" strokeLinejoin="round"
    initial={{ pathLength: 0 }} animate={{ pathLength: 1 }}
    transition={{ duration: 0.4, delay: 0.4, ease: 'easeOut' }}
  />
</motion.svg>
```

**Reduced motion:**
```typescript
import { useReducedMotion } from 'motion/react'

function AnimatedCard({ children }) {
  const shouldReduce = useReducedMotion()
  return (
    <motion.div
      initial={shouldReduce ? false : { opacity: 0, y: 12 }}
      animate={{ opacity: 1, y: 0 }}
    >
      {children}
    </motion.div>
  )
}
```

---

## 9. Recharts Data Visualization

### 9.1 Balance Trend (Dashboard — P1)

```typescript
import {
  AreaChart, Area, XAxis, YAxis,
  CartesianGrid, Tooltip, ResponsiveContainer
} from 'recharts'

export function BalanceChart({ data }: { data: BalanceDataPoint[] }) {
  return (
    <ResponsiveContainer width="100%" height={180}>
      <AreaChart data={data}>
        <defs>
          <linearGradient id="grad" x1="0" y1="0" x2="0" y2="1">
            <stop offset="5%"  stopColor="hsl(var(--primary))" stopOpacity={0.15} />
            <stop offset="95%" stopColor="hsl(var(--primary))" stopOpacity={0} />
          </linearGradient>
        </defs>
        <CartesianGrid strokeDasharray="3 3" stroke="hsl(var(--border))" />
        <XAxis dataKey="date"
          tick={{ fontSize: 11, fill: 'hsl(var(--muted-foreground))' }}
          tickLine={false} axisLine={false} />
        <YAxis
          tick={{ fontSize: 11, fill: 'hsl(var(--muted-foreground))' }}
          tickLine={false} axisLine={false}
          tickFormatter={v => `${(v/1000000).toFixed(1)}M`} />
        <Tooltip
          contentStyle={{
            background: 'hsl(var(--card))',
            border: '1px solid hsl(var(--border))',
            borderRadius: '8px', fontSize: 12,
          }}
          formatter={(v: number) => [formatAmount(v.toString()), 'Balance']}
        />
        <Area type="monotone" dataKey="balance"
          stroke="hsl(var(--primary))" strokeWidth={2}
          fill="url(#grad)" dot={false}
          activeDot={{ r: 4, fill: 'hsl(var(--primary))' }}
        />
      </AreaChart>
    </ResponsiveContainer>
  )
}
```

> **Note:** All Recharts colors use `hsl(var(--...))` CSS variables → auto-adapt to dark mode.

---

## 10. Dark Mode — Phase 1: Setup, No Toggle

**Phase 1 Decision** (from FE-05): Setup `next-themes` infrastructure now; **do NOT expose dark mode toggle to users**. The system defaults to light mode. Phase 2 can reveal the toggle without code refactors.

### 10.1 Setup next-themes (Required)

```typescript
// components/providers.tsx
import { ThemeProvider } from 'next-themes'

export function Providers({ children }: { children: React.ReactNode }) {
  return (
    <ThemeProvider attribute="class" defaultTheme="light" enableSystem disableTransitionOnChange>
      {children}
    </ThemeProvider>
  )
}
```

```typescript
// app/layout.tsx
import { Providers } from '@/components/providers'

export default function RootLayout({ children }) {
  return (
    <html lang="en" suppressHydrationWarning>
      <body>
        <Providers>{children}</Providers>
      </body>
    </html>
  )
}
```

### 10.2 Dark Mode CSS (Foundation Only)

Add dark mode colour pairs to `globals.css` using Tailwind's `dark:` prefix. These will be invisible to users in Phase 1 but will power Phase 2 toggle:

```css
/* Light mode (default) */
:root {
  --background: #ffffff;
  --foreground: #191c1f;
}

/* Dark mode (prepared for Phase 2, not exposed to users yet) */
@media (prefers-color-scheme: dark) {
  :root {
    --background: #0a0a0a;
    --foreground: #ffffff;
  }
}
```

### 10.3 Phase 2: Reveal the Toggle

When Phase 2 is ready:
1. Remove `defaultTheme="light"` to allow system preference.
2. Add a theme toggle button to the nav (shadcn `<DropdownMenu>` with Moon/Sun icons).
3. Test both light and dark surfaces with WCAG contrast checker.

**No code refactors needed** — Recharts, shadcn/ui, and Tailwind all adapt automatically via CSS variables.

---

*Design System v2.0 — Mini Digital Banking Platform*
