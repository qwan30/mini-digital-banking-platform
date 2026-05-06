import { apiClient } from './client'
import { ApiResponse, PaginatedResponse } from '@/types/api.types'
import { Transaction } from '@/types/transaction.types'

export interface TransferRequest {
  fromAccountId: string
  toAccountId: string
  amount: string
  reference?: string
}

export const transactionApi = {
  transfer: async (body: TransferRequest, idempotencyKey: string): Promise<ApiResponse<Transaction>> => {
    const response = await apiClient.post<ApiResponse<Transaction>>('/transactions/transfer', body, {
      headers: { 'X-Idempotency-Key': idempotencyKey }
    })
    return response.data
  },

  getHistory: async (accountId: string, params: { page?: number; size?: number; type?: string }): Promise<PaginatedResponse<Transaction>> => {
    const response = await apiClient.get<PaginatedResponse<Transaction>>(`/accounts/${accountId}/transactions`, { params })
    return response.data
  },

  getById: async (id: string): Promise<ApiResponse<Transaction>> => {
    const response = await apiClient.get<ApiResponse<Transaction>>(`/transactions/${id}`)
    return response.data
  }
}
