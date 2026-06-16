# 8. Error Handling

## 8.1 Error Parser

```typescript
// lib/error-messages.ts
import axios from 'axios'
import type { ApiError } from '@/types/api.types'

export interface ParsedError {
  code:    string
  message: string
  details: Array<{ field: string; message: string }>
  status:  number
}

export function parseApiError(error: unknown): ParsedError {
  if (axios.isAxiosError(error) && error.response) {
    const data = error.response.data as ApiError
    return {
      code:    data.error?.code    ?? 'UNKNOWN_ERROR',
      message: data.error?.message ?? 'An unexpected error occurred.',
      details: data.error?.details ?? [],
      status:  error.response.status,
    }
  }
  return {
    code: 'NETWORK_ERROR',
    message: 'No connection. Please check your network.',
    details: [],
    status: 0,
  }
}

export const ERROR_MESSAGES: Record<string, string> = {
  INSUFFICIENT_BALANCE:      "You don't have enough balance for this transaction.",
  ACCOUNT_NOT_ACTIVE:        "This account is currently unavailable.",
  SELF_TRANSFER_NOT_ALLOWED: "You can't transfer to the same account.",
  NOT_FOUND:                 "Account not found. Please check the number.",
  DUPLICATE_EMAIL:           "This email is already registered.",
  INVALID_CREDENTIALS:       "Email or password is incorrect.",
  UNAUTHORIZED:              "Your session has expired. Please sign in again.",
  FORBIDDEN:                 "You don't have access to this resource.",
  VALIDATION_ERROR:          "Please check your input and try again.",
  NETWORK_ERROR:             "Connection failed. Please check your network.",
  INTERNAL_ERROR:            "Something went wrong. Please try again.",
}

export function getUserMessage(code: string): string {
  return ERROR_MESSAGES[code] ?? ERROR_MESSAGES['INTERNAL_ERROR']
}
```

## 8.2 API Field Error → Form Error

```typescript
// Map API validation details to React Hook Form field errors
function setApiFieldErrors<T extends FieldValues>(
  form:    UseFormReturn<T>,
  details: Array<{ field: string; message: string }>
) {
  details.forEach(({ field, message }) => {
    form.setError(field as Path<T>, { type: 'server', message })
  })
}

// Usage in form submit:
} catch (error) {
  const parsed = parseApiError(error)
  if (parsed.code === 'VALIDATION_ERROR' && parsed.details.length > 0) {
    setApiFieldErrors(form, parsed.details)
  } else if (parsed.code === 'DUPLICATE_EMAIL') {
    form.setError('email', { message: getUserMessage('DUPLICATE_EMAIL') })
  } else {
    form.setError('root', { message: getUserMessage(parsed.code) })
  }
}
```

---
