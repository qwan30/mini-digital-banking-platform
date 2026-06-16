# 4. User Flows

## 4.1 Registration Flow

```
/register
    │
    ├── React Hook Form + Zod validation (client-side, real-time)
    │       │
    │       ├── [Error: zod] field-level inline errors
    │       ├── [Error: 409 DUPLICATE_EMAIL] → inline error on email field
    │       └── [Success] → toast via shadcn/ui Sonner → redirect /login
```

## 4.2 Login Flow

```
/login
    │
    ├── React Hook Form + Zod
    │       │
    │       ├── [Error: 401] → shadcn/ui Alert "Email or password is incorrect"
    │       └── [Success] → store JWT → redirect /dashboard
```

## 4.3 Transfer Flow (Critical — Multi-Step)

```
STEP 1: /transfer — Fill form (React Hook Form + Zod)
    ├── shadcn/ui Select for "From" account
    ├── shadcn/ui Input for "To" account number
    ├── Amount Input (formatted with Intl.NumberFormat)
    ├── shadcn/ui Textarea for reference
    └── "Review" button (disabled until form.formState.isValid) →

STEP 2: Review — read-only summary card
    ├── shadcn/ui Card showing all transfer details
    ├── Balance after calculation shown
    ├── [Back] → preserve form state (React Hook Form keeps values)
    └── [Confirm & Send] with Motion loading animation →

STEP 3: Processing
    ├── Motion animate presence — full overlay
    ├── Idempotency key generated once per submit attempt
    └── →

STEP 4: Result
    ├── [Success] → Motion checkmark animation + confetti (optional)
    └── [Error] → shadcn/ui Alert with mapped error message
```

---
