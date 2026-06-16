# 10. State Management

## 10.1 Architecture Summary

| Concern             | Tool                     | Why                                        |
|---------------------|--------------------------|--------------------------------------------|
| Server data / cache | TanStack Query           | Auto-cache, background refetch, pagination |
| Auth state          | Zustand                  | Lightweight, no boilerplate                |
| Form state          | React Hook Form          | Performant, controlled re-renders          |
| Validation          | Zod                      | Type-safe, reusable, maps to TS types      |
| Toasts              | Sonner (shadcn/ui)       | Built-in, works with RSC                  |
| Animation           | Motion                   | React 19 compatible, small bundle          |
| Charts              | Recharts                 | Simple API, CSS variable theming           |
| Dark mode           | next-themes              | Works with shadcn/ui CSS variables         |

## 10.2 Do Not Use

| Anti-pattern                          | Reason                                               |
|---------------------------------------|------------------------------------------------------|
| `localStorage` for JWT                | XSS vulnerable — use httpOnly cookie                 |
| `useState` for server data            | Use React Query instead                              |
| `parseFloat` for amount display       | Binary float rounding — use string formatting        |
| Custom validation logic in components | Use Zod schemas — single source of truth             |
| `redux` or `context` for server state | React Query covers this; avoid double-caching        |
| Direct `fetch()` in components        | Always go through `apiClient` for interceptors       |

---
