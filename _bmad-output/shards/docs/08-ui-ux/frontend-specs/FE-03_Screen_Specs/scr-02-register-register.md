# SCR-02 — Register (`/register`)

## Layout (Mobile)

```
┌──────────────────────────────────────┐
│  🏦 MiniBank                         │
│  Create your account   text-2xl bold │
│  Start banking in minutes  text-sm   │
│                                      │
│  [<Input> Full Name]                 │
│  [<Input> Email]    ← 409 inline err │
│  [<Input> Password]                  │
│   ▓▓▓▓▓▓░░ Strength bar (Motion)    │
│  [<Input> Confirm Password]          │
│   ✗ Passwords don't match (Zod)      │
│                                      │
│  [<Button> Create Account]           │
│  Already have an account? Sign in    │
└──────────────────────────────────────┘
```

## Zod Schema

```typescript
const registerSchema = z.object({
  fullName:        z.string().min(2, 'Name must be at least 2 characters'),
  email:           z.string().email('Enter a valid email'),
  password:        z.string()
    .min(8, 'At least 8 characters')
    .regex(/[A-Z]/, 'Include an uppercase letter')
    .regex(/[0-9]/, 'Include a number'),
  confirmPassword: z.string(),
}).refine(d => d.password === d.confirmPassword, {
  message: 'Passwords do not match',
  path: ['confirmPassword'],
})
```

## Password Strength Bar

```typescript
// Driven by React Hook Form watch('password')
// Motion animate width change
function PasswordStrength({ password }: { password: string }) {
  const strength = getStrength(password) // 0 | 1 | 2
  const widths  = ['33%', '66%', '100%']
  const colors  = ['bg-danger-500', 'bg-warning-500', 'bg-success-600']
  const labels  = ['Weak', 'Medium', 'Strong']

  return (
    <div className="space-y-1">
      <div className="h-1.5 bg-secondary rounded-full overflow-hidden">
        <motion.div
          className={cn('h-full rounded-full', colors[strength])}
          animate={{ width: widths[strength] }}
          transition={{ duration: 0.3 }}
        />
      </div>
      <p className="text-xs text-muted-foreground">{labels[strength]}</p>
    </div>
  )
}
```

---
