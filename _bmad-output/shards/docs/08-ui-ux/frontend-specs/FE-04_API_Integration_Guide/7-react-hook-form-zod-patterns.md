# 7. React Hook Form + Zod Patterns

## 7.1 Form Setup Pattern

```typescript
// Every form in this project follows this pattern:
import { useForm } from 'react-hook-form'
import { zodResolver } from '@hookform/resolvers/zod'
import { z } from 'zod'

const schema = z.object({ /* ... */ })
type FormData = z.infer<typeof schema>

export function MyForm() {
  const form = useForm<FormData>({
    resolver:      zodResolver(schema),
    defaultValues: { /* ... */ },
    mode:          'onChange',   // validate on each keystroke
  })

  const onSubmit = form.handleSubmit(async (data) => {
    try {
      await mutation.mutateAsync(data)
      toast.success('Done!')
      form.reset()
    } catch (error) {
      const parsed = parseApiError(error)
      if (parsed.code === 'VALIDATION_ERROR') {
        // Map API field errors to form
        parsed.details.forEach(({ field, message }) => {
          form.setError(field as keyof FormData, { message })
        })
      } else {
        // Set root-level error for <Alert>
        form.setError('root', { message: getUserMessage(parsed.code) })
      }
    }
  })

  return (
    <Form {...form}>
      <form onSubmit={onSubmit} className="space-y-4">
        {/* Fields */}
        {form.formState.errors.root && (
          <Alert variant="destructive">
            <AlertDescription>
              {form.formState.errors.root.message}
            </AlertDescription>
          </Alert>
        )}
        <Button
          type="submit"
          disabled={form.formState.isSubmitting || !form.formState.isValid}
          className="w-full"
        >
          {form.formState.isSubmitting
            ? <Loader2 className="h-4 w-4 animate-spin" />
            : 'Submit'
          }
        </Button>
      </form>
    </Form>
  )
}
```

## 7.2 All Zod Schemas

```typescript
// lib/schemas/auth.schema.ts
export const loginSchema = z.object({
  email:    z.string().email('Enter a valid email'),
  password: z.string().min(1, 'Password is required'),
})

export const registerSchema = z.object({
  fullName:        z.string().min(2, 'Name must be at least 2 characters').max(100),
  email:           z.string().email('Enter a valid email'),
  password:        z.string()
    .min(8,        'At least 8 characters')
    .regex(/[A-Z]/, 'Include an uppercase letter')
    .regex(/[0-9]/, 'Include a number'),
  confirmPassword: z.string(),
}).refine(d => d.password === d.confirmPassword, {
  message: 'Passwords do not match',
  path:    ['confirmPassword'],
})

// lib/schemas/transfer.schema.ts
export const transferSchema = z.object({
  fromAccountId: z.string().uuid('Select an account'),
  toAccountId:   z.string().min(1, 'Recipient account is required'),
  amount:        z.string()
    .min(1,       'Amount is required')
    .refine(v => {
      const n = parseFloat(v.replace(/,/g, ''))
      return !isNaN(n) && n > 0
    }, 'Amount must be greater than 0'),
  reference:     z.string().max(255).optional(),
}).refine(d => d.fromAccountId !== d.toAccountId, {
  message: "Can't transfer to the same account",
  path:    ['toAccountId'],
})

// lib/schemas/deposit.schema.ts
export const depositSchema = z.object({
  amount: z.string().refine(v => {
    const n = parseFloat(v.replace(/,/g, ''))
    return !isNaN(n) && n > 0
  }, 'Enter a valid amount greater than 0'),
})

// lib/schemas/withdraw.schema.ts (takes available balance as context)
export const withdrawSchema = (availableBalance: string) => z.object({
  amount: z.string().refine(v => {
    const n    = parseFloat(v.replace(/,/g, ''))
    const avail = parseFloat(availableBalance)
    return !isNaN(n) && n > 0 && n <= avail
  }, `Cannot exceed available balance of ${formatAmount(availableBalance)}`),
})
```

---
