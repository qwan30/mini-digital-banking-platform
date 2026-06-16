# SCR-01 — Login (`/login`)

## Layout (Mobile 390px)

```
┌──────────────────────────────────────┐
│  48px top padding                    │
│  🏦 MiniBank  (font-display, bold)   │
│  32px gap                            │
│  Welcome back          text-2xl bold │
│  Sign in to continue   text-sm muted │
│  32px gap                            │
│                                      │
│  [shadcn/ui <Input> email]           │
│  16px gap                            │
│  [shadcn/ui <Input> password + 👁]   │
│                                      │
│  [shadcn/ui <Alert variant="destructive">]  ← 401 only
│                                      │
│  [shadcn/ui <Button> full-width lg]  │
│   "Sign In" or <Loader2 spin>        │
│                                      │
│  Don't have an account? Register →   │
└──────────────────────────────────────┘
```

## shadcn/ui Components

| Zone           | Component                    | Props / Notes                              |
|----------------|------------------------------|--------------------------------------------|
| Email field    | `<Input type="email">`       | Inside `<FormField>`, `autoFocus`           |
| Password field | `<Input type="password">`    | With show/hide `<Button variant="ghost">`  |
| Error banner   | `<Alert variant="destructive">` | Hidden until 401; `<AlertDescription>`  |
| Submit         | `<Button size="lg" className="w-full">` | Disabled when `isSubmitting`   |
| Loading icon   | `<Loader2 className="animate-spin h-4 w-4">` | Inside button during submit |

## Zod Schema

```typescript
const loginSchema = z.object({
  email:    z.string().email('Enter a valid email'),
  password: z.string().min(1, 'Password is required'),
})
```

## States

| State     | UI Change                                                         |
|-----------|-------------------------------------------------------------------|
| Initial   | Email auto-focused; button disabled                               |
| Typing    | Button enabled when both fields non-empty (`form.formState.isValid`) |
| Submitting| Button `disabled` + spinner; form pointer-events-none             |
| 401 Error | `<Alert>` visible; `form.setError('root', ...)` pattern           |
| Success   | `router.push('/dashboard')` — no visual transition                |

---
