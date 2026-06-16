# 4. TypeScript Types

```typescript
// types/account.types.ts
export type AccountStatus = 'ACTIVE' | 'SUSPENDED' | 'CLOSED'

export interface Account {
  accountId:     string
  accountNumber: string
  userId:        string
  balance:       string   // ⚠️ Always string — never parseFloat for display
  currency:      string
  status:        AccountStatus
  createdAt:     string
}

// types/transaction.types.ts
export type TransactionType =
  | 'DEPOSIT'
  | 'WITHDRAW'
  | 'TRANSFER_DEBIT'
  | 'TRANSFER_CREDIT'

export interface Transaction {
  transactionId:        string
  type:                 TransactionType
  amount:               string  // ⚠️ Always string
  balanceBefore:        string
  balanceAfter:         string
  currency:             string
  counterpartAccountId?: string
  reference?:           string
  createdAt:            string
}

// types/api.types.ts
export interface ApiResponse<T> {
  data: T
  meta: { requestId: string; timestamp: string }
}

// Future contract only. Phase 1 transaction history uses ApiResponse<T[]> without pagination metadata.
export interface FuturePaginatedResponse<T> {
  data:       T[]
  pagination: { page: number; size: number; totalElements: number; totalPages: number }
  meta:       { requestId: string; timestamp: string }
}

export interface ApiError {
  error: {
    code:    string
    message: string
    details: Array<{ field: string; message: string }>
  }
  meta: { requestId: string; timestamp: string }
}
```

---
