import { apiClient } from './client'
import { ApiResponse } from '@/types/api.types'
import { Transaction, TransactionType } from '@/types/transaction.types'

export interface TransferRequest {
  fromAccountId: string
  toAccountId: string
  amount: string | number
}

export interface TransferResponse {
  transferId: string
  fromAccountId: string
  toAccountId: string
  amount: number
  senderBalanceAfter: number
  receiverBalanceAfter: number
  createdAt: string
}

export interface TransactionHistoryParams {
  type?: TransactionType
  from?: string
  to?: string
}

export const transactionApi = {
  transfer: async (body: TransferRequest, idempotencyKey: string): Promise<ApiResponse<TransferResponse>> => {
    const requestBody: TransferRequest = {
      fromAccountId: body.fromAccountId,
      toAccountId: body.toAccountId,
      amount: body.amount,
    }
    const response = await apiClient.post<ApiResponse<TransferResponse>>('/transactions/transfer', requestBody, {
      headers: { 'X-Idempotency-Key': idempotencyKey }
    })
    return response.data
  },

  getHistory: async (accountId: string, params: TransactionHistoryParams = {}): Promise<ApiResponse<Transaction[]>> => {
    const response = await apiClient.get<ApiResponse<Transaction[]>>(`/accounts/${accountId}/transactions`, { params })
    return response.data
  },

  getById: async (id: string): Promise<ApiResponse<Transaction>> => {
    const response = await apiClient.get<ApiResponse<Transaction>>(`/transactions/${id}`)
    return response.data
  }
}
