import { apiClient } from './client'
import { ApiResponse } from '@/types/api.types'
import { Transaction } from '@/types/transaction.types'

export type AccountType = 'CHECKING' | 'SAVINGS' | 'CURRENT'
export type AccountStatus = 'ACTIVE' | 'FROZEN' | 'CLOSED'

export interface CreateAccountRequest {
  accountType: AccountType
  currency: 'VND'
}

export interface AccountResponse {
  accountId: string
  userId?: string
  accountNumber: string
  accountType: AccountType
  balance: number
  currency: 'VND'
  status: AccountStatus
  createdAt: string
  updatedAt?: string
}

export const accountApi = {
  getAccounts: async (): Promise<AccountResponse[]> => {
    const response = await apiClient.get<ApiResponse<AccountResponse[]>>('/accounts')
    return response.data.data
  },

  getAccountDetails: async (accountId: string): Promise<AccountResponse> => {
    const response = await apiClient.get<ApiResponse<AccountResponse>>(`/accounts/${accountId}`)
    return response.data.data
  },

  createAccount: async (body: CreateAccountRequest): Promise<AccountResponse> => {
    const response = await apiClient.post<ApiResponse<AccountResponse>>('/accounts', body)
    return response.data.data
  },

  deposit: async (accountId: string, amount: string): Promise<Transaction> => {
    const response = await apiClient.post<ApiResponse<Transaction>>(`/accounts/${accountId}/deposit`, { amount })
    return response.data.data
  },

  withdraw: async (accountId: string, amount: string): Promise<Transaction> => {
    const response = await apiClient.post<ApiResponse<Transaction>>(`/accounts/${accountId}/withdraw`, { amount })
    return response.data.data
  }
}
