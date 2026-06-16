# 3. API Client Architecture

```typescript
// api/auth.api.ts
export const authApi = {
  register: (body: RegisterRequest) =>
    apiClient.post<ApiResponse<RegisterResponse>>('/auth/register', body),
  login: (body: LoginRequest) =>
    apiClient.post<ApiResponse<LoginResponse>>('/auth/login', body),
}

// api/account.api.ts
export const accountApi = {
  create:   (currency: string) =>
    apiClient.post<ApiResponse<Account>>('/accounts', { currency }),
  list:     (status?: string) =>
    apiClient.get<ApiResponse<Account[]>>('/accounts', { params: { status } }),
  getById:  (id: string) =>
    apiClient.get<ApiResponse<Account>>(`/accounts/${id}`),
  deposit:  (id: string, amount: string, reference?: string) =>
    apiClient.post(`/accounts/${id}/deposit`, { amount, reference }),
  withdraw: (id: string, amount: string, reference?: string) =>
    apiClient.post(`/accounts/${id}/withdraw`, { amount, reference }),
}

// api/transaction.api.ts
export const transactionApi = {
  transfer: (body: TransferRequest, idempotencyKey: string) =>
    apiClient.post('/transactions/transfer', body, {
      headers: { 'X-Idempotency-Key': idempotencyKey },
    }),
  getHistory: (
    accountId: string,
    params: { page?: number; size?: number; type?: string }
  ) =>
    apiClient.get<PaginatedResponse<Transaction>>(
      `/accounts/${accountId}/transactions`,
      { params }
    ),
  getById: (id: string) =>
    apiClient.get<ApiResponse<Transaction>>(`/transactions/${id}`),
}
```

---
