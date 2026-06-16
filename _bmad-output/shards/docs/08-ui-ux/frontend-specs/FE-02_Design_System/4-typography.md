# 4. Typography

## 4.1 Font Stack — Phase 1: Inter Only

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

## 4.2 Tailwind Typography Classes — Inter Hierarchy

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
