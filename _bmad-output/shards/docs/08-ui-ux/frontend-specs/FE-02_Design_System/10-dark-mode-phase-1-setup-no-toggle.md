# 10. Dark Mode — Phase 1: Setup, No Toggle

**Phase 1 Decision** (from FE-05): Setup `next-themes` infrastructure now; **do NOT expose dark mode toggle to users**. The system defaults to light mode. Phase 2 can reveal the toggle without code refactors.

## 10.1 Setup next-themes (Required)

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

## 10.2 Dark Mode CSS (Foundation Only)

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

## 10.3 Phase 2: Reveal the Toggle

When Phase 2 is ready:
1. Remove `defaultTheme="light"` to allow system preference.
2. Add a theme toggle button to the nav (shadcn `<DropdownMenu>` with Moon/Sun icons).
3. Test both light and dark surfaces with WCAG contrast checker.

**No code refactors needed** — Recharts, shadcn/ui, and Tailwind all adapt automatically via CSS variables.

---

*Design System v2.0 — Mini Digital Banking Platform*
