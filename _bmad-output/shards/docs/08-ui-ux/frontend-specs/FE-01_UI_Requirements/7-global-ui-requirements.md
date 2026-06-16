# 7. Global UI Requirements

## 7.1 Auth Guard (Next.js Middleware)

```typescript
// middleware.ts — runs on Edge Runtime
// Protected routes redirect to /login if no valid JWT
// /login and /register redirect to /dashboard if already authenticated
```

## 7.2 Loading States

All async operations must show loading. **Never show a blank screen.**

| Operation          | shadcn/ui Component                                  |
|--------------------|------------------------------------------------------|
| Page initial load  | `<Skeleton>` placeholders matching layout            |
| Form submit        | `<Button disabled>` + `<Loader2 className="animate-spin">` |
| Transfer confirm   | Motion full-screen overlay "Sending money..."        |
| Balance refresh    | React Query background refetch indicator             |

## 7.3 Toast / Notification

Use **shadcn/ui Sonner** (built-in toast system):

```typescript
import { toast } from 'sonner'

toast.success('500,000 VND deposited')
toast.error('Transfer failed — insufficient balance')
```

## 7.4 Form Validation Strategy

All forms use **React Hook Form + Zod**. Never write custom validation logic in components.

```typescript
// Validation errors shown via shadcn/ui <FormMessage>
// which reads from form.formState.errors automatically
```

## 7.5 Accessibility

- shadcn/ui components are ARIA-compliant by default (Radix UI primitives)
- Focus management in modals/sheets handled by Radix UI
- All custom inputs must include `<FormLabel>` (shadcn/ui)
- Touch targets: minimum 44×44px (shadcn/ui default buttons meet this)

---
